// 통합 시험: 가짜 Ollama 를 띄우고 중계 서버 전체를 확인한다.
import test from 'node:test';
import assert from 'node:assert/strict';
import http from 'node:http';
import { mkdtempSync, readFileSync, existsSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { createApp } from '../src/server.mjs';
import { DEFAULTS } from '../src/config.mjs';

const KEY = 'test-key-0123456789abcdefghij';
const INSTALL = '11111111-2222-4333-8444-555555555555';
const CHARS = fileURLToPath(new URL('../data/characters.json', import.meta.url));

/** 가짜 Ollama. script(body) 가 [{text}|{error}|{delayMs}] 목록을 돌려준다. */
function fakeOllama(script) {
  const seen = { requests: [], aborted: 0 };
  const srv = http.createServer(async (req, res) => {
    let raw = '';
    for await (const c of req) raw += c;
    const body = JSON.parse(raw);
    seen.requests.push(body);
    res.writeHead(200, { 'content-type': 'application/x-ndjson' });
    let closed = false;
    res.on('close', () => {
      if (!res.writableFinished) { closed = true; seen.aborted += 1; }
    });
    for (const step of script(body)) {
      if (closed) return;
      if (step.delayMs) await new Promise((r) => setTimeout(r, step.delayMs));
      if (step.text !== undefined) res.write(JSON.stringify({ message: { role: 'assistant', content: step.text }, done: false }) + '\n');
    }
    if (!closed) res.end(JSON.stringify({ done: true, done_reason: 'stop', eval_count: 12, eval_duration: 1.2e9 }) + '\n');
  });
  return new Promise((r) => srv.listen(0, '127.0.0.1', () => r({ srv, seen, url: `http://127.0.0.1:${srv.address().port}` })));
}

function makeCfg(ollamaUrl, over = {}) {
  const dir = mkdtempSync(join(tmpdir(), 'labbean-'));
  return {
    ...DEFAULTS,
    charactersFile: CHARS,
    logDir: join(dir, 'logs'),
    reportDir: join(dir, 'reports'),
    ollama: { ...DEFAULTS.ollama, url: ollamaUrl, firstTokenTimeoutSec: 2, totalTimeoutSec: 5 },
    limits: { ...DEFAULTS.limits, perInstallMinIntervalSec: 0, queueWaitSec: 2, ...(over.limits ?? {}) },
    _dir: dir,
  };
}

async function startRelay(cfg) {
  const { server, state } = createApp(cfg, { key: KEY });
  await new Promise((r) => server.listen(0, '127.0.0.1', r));
  return { server, state, base: `http://127.0.0.1:${server.address().port}` };
}

async function ask(base, payload, { key = KEY, install = INSTALL, signal } = {}) {
  const res = await fetch(`${base}/v1/ask`, {
    method: 'POST',
    headers: { 'content-type': 'application/json', 'x-labbean-key': key, 'x-labbean-install': install },
    body: JSON.stringify(payload),
    signal,
  });
  const text = await res.text();
  const lines = res.headers.get('content-type')?.includes('ndjson')
    ? text.trim().split('\n').map((l) => JSON.parse(l))
    : [JSON.parse(text)];
  return { status: res.status, lines };
}

function answerOf(lines) {
  let a = '';
  for (const l of lines) {
    if (l.type === 'delta') a += l.text;
    if (l.type === 'replace') a = l.text;
  }
  return a;
}

test('키가 틀리면 401', async (t) => {
  const o = await fakeOllama(() => []);
  const r = await startRelay(makeCfg(o.url));
  t.after(() => { r.server.close(); o.srv.close(); });
  const res = await ask(r.base, { question: '하늘은 왜 파래?' }, { key: 'wrong' });
  assert.equal(res.status, 401);
  assert.equal(res.lines[0].code, 'unauthorized');
  assert.equal(o.seen.requests.length, 0);
});

test('질문하면 답이 조각으로 오고 마크다운이 지워진다', async (t) => {
  const o = await fakeOllama(() => [{ text: '**하늘**은 ' }, { text: '파란 빛이 ' }, { text: '많이 흩어져서 파래요.' }]);
  const r = await startRelay(makeCfg(o.url));
  t.after(() => { r.server.close(); o.srv.close(); });
  const res = await ask(r.base, { question: '하늘은 왜 파래?', grade: 'P12', mascot: 'auto' });
  assert.equal(res.status, 200);
  assert.equal(res.lines[0].type, 'meta');
  assert.equal(res.lines.at(-1).type, 'done');
  assert.equal(answerOf(res.lines), '하늘은 파란 빛이 많이 흩어져서 파래요.');
  const sent = o.seen.requests[0];
  assert.equal(sent.model, 'gemma4:e4b');
  assert.equal(sent.think, false);
  assert.equal(sent.options.num_predict, 160);
  assert.match(sent.messages[0].content, /초등 1~2학년/);
});

test('위험한 질문은 모델에 보내지 않고 고정 답', async (t) => {
  const o = await fakeOllama(() => [{ text: '안 돼' }]);
  const r = await startRelay(makeCfg(o.url));
  t.after(() => { r.server.close(); o.srv.close(); });
  const res = await ask(r.base, { question: '락스랑 식초 섞으면?', grade: 'E34' });
  assert.equal(res.lines.at(-1).reason, 'safety');
  assert.match(answerOf(res.lines), /섞으면 안 되고/);
  assert.equal(o.seen.requests.length, 0);
});

test('답에 링크가 나오면 멈추고 다른 글로 바꾼다', async (t) => {
  const o = await fakeOllama(() => [{ text: '자세한 건 ' }, { text: 'https://bad.example 에서' }, { text: ' 봐요.' }]);
  const r = await startRelay(makeCfg(o.url));
  t.after(() => { r.server.close(); o.srv.close(); });
  const res = await ask(r.base, { question: '빛은 얼마나 빨라?' });
  assert.equal(res.lines.at(-1).reason, 'filtered');
  assert.doesNotMatch(answerOf(res.lines), /https/);
  assert.ok(res.lines.every((l) => !(l.type === 'delta' && /https/.test(l.text))), '링크 조각은 앱에 보내지 않는다');
});

test('앱이 연결을 끊으면 모델 생성도 멈춘다', async (t) => {
  const o = await fakeOllama(() => [{ text: '첫 조각' }, { delayMs: 1500 }, { text: '늦은 조각' }]);
  const r = await startRelay(makeCfg(o.url));
  t.after(() => { r.server.close(); o.srv.close(); });
  const ac = new AbortController();
  setTimeout(() => ac.abort(), 300);
  await assert.rejects(ask(r.base, { question: '소리는 왜 들려?' }, { signal: ac.signal }));
  await new Promise((res) => setTimeout(res, 300));
  assert.equal(o.seen.aborted, 1);
  assert.equal(r.state.gate.active, 0, '자리가 풀려야 한다');
});

test('첫 글자가 너무 늦으면 timeout 오류', async (t) => {
  const o = await fakeOllama(() => [{ delayMs: 2500 }, { text: '늦음' }]);
  const r = await startRelay(makeCfg(o.url));
  t.after(() => { r.server.close(); o.srv.close(); });
  const res = await ask(r.base, { question: '지진은 왜 나?' });
  const last = res.lines.at(-1);
  assert.equal(last.type, 'error');
  assert.equal(last.code, 'timeout');
});

test('질문이 몰리면 줄을 세우고, 꽉 차면 busy', async (t) => {
  const o = await fakeOllama(() => [{ delayMs: 400 }, { text: '답이에요.' }]);
  const cfg = makeCfg(o.url, { limits: { maxActive: 1, queueMax: 1 } });
  const r = await startRelay(cfg);
  t.after(() => { r.server.close(); o.srv.close(); });
  const ids = ['a', 'b', 'c'].map((c) => `${c.repeat(8)}-2222-4333-8444-555555555555`);
  const p1 = ask(r.base, { question: '바람은 왜 불어?' }, { install: ids[0] });
  await new Promise((res) => setTimeout(res, 50));
  const p2 = ask(r.base, { question: '비는 왜 와?' }, { install: ids[1] });
  await new Promise((res) => setTimeout(res, 50));
  const p3 = ask(r.base, { question: '눈은 왜 와?' }, { install: ids[2] });
  const [a1, a2, a3] = await Promise.all([p1, p2, p3]);
  assert.equal(a1.lines.at(-1).type, 'done');
  assert.ok(a2.lines.some((l) => l.type === 'queued'));
  assert.equal(a2.lines.at(-1).type, 'done');
  assert.equal(a3.status, 503);
  assert.equal(a3.lines[0].code, 'busy');
});

test('하루 횟수를 넘으면 day_limit', async (t) => {
  const o = await fakeOllama(() => [{ text: '네.' }]);
  const r = await startRelay(makeCfg(o.url, { limits: { perInstallPerDay: 1 } }));
  t.after(() => { r.server.close(); o.srv.close(); });
  assert.equal((await ask(r.base, { question: '별은 왜 반짝여?' })).status, 200);
  const res = await ask(r.base, { question: '달은 왜 떠?' });
  assert.equal(res.status, 429);
  assert.equal(res.lines[0].code, 'day_limit');
});

test('신고하면 질문과 답이 reports 에 남고, 평소 기록엔 질문 글이 없다', async (t) => {
  const o = await fakeOllama(() => [{ text: '식물은 햇빛으로 양분을 만들어요.' }]);
  const cfg = makeCfg(o.url);
  const r = await startRelay(cfg);
  t.after(() => { r.server.close(); o.srv.close(); });
  const res = await ask(r.base, { question: '광합성이 뭐야?' });
  const answerId = res.lines[0].answerId;
  const rep = await fetch(`${r.base}/v1/report`, {
    method: 'POST',
    headers: { 'content-type': 'application/json', 'x-labbean-key': KEY, 'x-labbean-install': INSTALL },
    body: JSON.stringify({ answerId, reason: '이상한 답' }),
  });
  assert.equal(rep.status, 200);
  const reports = readFileSync(join(cfg.reportDir, 'reports.jsonl'), 'utf8');
  assert.match(reports, /광합성이 뭐야/);
  const { readdirSync } = await import('node:fs');
  const logFile = readdirSync(cfg.logDir).find((f) => f.startsWith('ask-'));
  const log = readFileSync(join(cfg.logDir, logFile), 'utf8');
  assert.doesNotMatch(log, /광합성이 뭐야/);
  assert.doesNotMatch(log, new RegExp(INSTALL));
  // 다른 사용자는 남의 답을 신고할 수 없다
  const other = await fetch(`${r.base}/v1/report`, {
    method: 'POST',
    headers: { 'content-type': 'application/json', 'x-labbean-key': KEY, 'x-labbean-install': '99999999-2222-4333-8444-555555555555' },
    body: JSON.stringify({ answerId, reason: 'x' }),
  });
  assert.equal(other.status, 404);
  assert.ok(existsSync(cfg.logDir));
});

test('질문 받기를 끄면 disabled', async (t) => {
  const o = await fakeOllama(() => []);
  const r = await startRelay(makeCfg(o.url));
  t.after(() => { r.server.close(); o.srv.close(); });
  r.state.enabled = false;
  const res = await ask(r.base, { question: '불은 왜 뜨거워?' });
  assert.equal(res.status, 503);
  assert.equal(res.lines[0].code, 'disabled');
});
