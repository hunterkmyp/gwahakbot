// 실험콩 질문 중계 서버.
// 앱 → (Tailscale Funnel, HTTPS) → 이 서버(127.0.0.1:8787) → Ollama(127.0.0.1:11434)
// Ollama 는 밖으로 열지 않는다. 이 서버만 Funnel 로 연다.
//
// 길(경로)
//   GET  /v1/health  서버 상태(키 필요)
//   POST /v1/ask     질문 → 답을 한 줄씩(NDJSON) 보낸다
//   POST /v1/report  앱의 '신고' 버튼
//
// /v1/ask 가 보내는 줄
//   {"type":"meta","answerId":"...","mascot":"photy"}
//   {"type":"queued","position":1}            앞에 기다리는 질문이 있을 때
//   {"type":"delta","text":"..."}             답 조각(이어 붙인다)
//   {"type":"replace","text":"..."}           지금까지 받은 답을 이 글로 바꾼다
//   {"type":"done","reason":"stop","remaining":29}
//   {"type":"error","code":"timeout","message":"..."}
import http from 'node:http';
import { readFileSync, statSync } from 'node:fs';
import { randomUUID, timingSafeEqual, createHash } from 'node:crypto';
import { resolve } from 'node:path';
import { pathToFileURL } from 'node:url';

import { ROOT, abs, loadConfig, loadOrCreateKey } from './config.mjs';
import { checkInput, checkOutput, stripMarkdown, reply } from './safety.mjs';
import { GRADE_RULES, DEFAULT_GRADE, gradeRule, MASCOT_IDS, pickMascot, personaOf, buildMessages } from './prompt.mjs';
import { RateLimiter, Gate, BusyError } from './limits.mjs';
import { streamChat, listModels, ModelError } from './ollama.mjs';
import { Logger } from './log.mjs';

const UUID_RE = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

/** 앱 화면에 보여 줄 오류 문구(한국어). 앱도 같은 code 로 자기 문구를 쓸 수 있다. */
export const ERROR_TEXT = {
  unauthorized: '앱이 서버에 접속할 수 없어요. 앱을 최신으로 바꿔 주세요.',
  disabled: '지금은 질문하기를 잠시 쉬고 있어요. 나중에 다시 물어봐 줄래요?',
  bad_request: '질문을 보내지 못했어요. 다시 해 볼래요?',
  rate_limited: '조금만 쉬었다가 다시 물어봐 줄래요?',
  day_limit: '오늘 질문은 여기까지예요. 내일 또 물어봐 줄래요?',
  busy: '지금 질문이 많아요. 잠시 뒤에 다시 물어봐 줄래요?',
  timeout: '생각하는 데 너무 오래 걸렸어요. 다시 물어봐 줄래요?',
  model_error: '지금은 답을 만들 수 없어요. 잠시 뒤에 다시 해 볼래요?',
  not_found: '찾을 수 없어요.',
};

function sha(s) {
  return createHash('sha256').update(String(s)).digest();
}

function keyOk(given, key) {
  if (!given) return false;
  return timingSafeEqual(sha(given), sha(key));
}

function sendJson(res, status, obj, extraHeaders = {}) {
  if (res.headersSent) return;
  res.writeHead(status, {
    'content-type': 'application/json; charset=utf-8',
    'cache-control': 'no-store',
    ...extraHeaders,
  });
  res.end(JSON.stringify(obj));
}

function sendError(res, status, code, retryAfterSec) {
  const extra = retryAfterSec ? { 'retry-after': String(retryAfterSec) } : {};
  sendJson(res, status, { type: 'error', code, message: ERROR_TEXT[code] ?? code, retryAfterSec }, extra);
}

function readBody(req, maxBytes) {
  return new Promise((resolveBody, reject) => {
    let size = 0;
    const chunks = [];
    req.on('data', (c) => {
      size += c.length;
      if (size > maxBytes) {
        reject(new Error('too_big'));
        req.destroy();
        return;
      }
      chunks.push(c);
    });
    req.on('end', () => resolveBody(Buffer.concat(chunks).toString('utf8')));
    req.on('error', reject);
  });
}

/** 길이 제한으로 끊긴 답은 마지막 문장 끝까지만 남긴다. */
export function trimToSentence(text) {
  const t = text.trimEnd();
  const cut = Math.max(...['.', '!', '?', '…', '。'].map((c) => t.lastIndexOf(c)));
  return cut >= 0 ? t.slice(0, cut + 1) : t;
}

function loadPersonas(cfg, root) {
  try {
    const j = JSON.parse(readFileSync(abs(cfg.charactersFile, root), 'utf8'));
    const map = new Map();
    for (const c of j.characters ?? []) map.set(c.id, personaOf(c));
    return map;
  } catch (e) {
    console.error('[경고] 캐릭터 파일을 읽지 못해 기본 말투로 답합니다:', e.message);
    return new Map();
  }
}

/**
 * 서버를 만든다(시험할 때는 fetchImpl·clock 을 바꿔 넣는다).
 * @returns {{server: http.Server, state: object}}
 */
export function createApp(cfg, { key, root = ROOT, fetchImpl = fetch, clock = () => Date.now(), configFile } = {}) {
  const personas = loadPersonas(cfg, root);
  const limiter = new RateLimiter(cfg.limits, clock);
  const gate = new Gate(cfg.limits);
  const logger = new Logger({
    logDir: abs(cfg.logDir, root),
    reportDir: abs(cfg.reportDir, root),
    logQuestionText: cfg.logQuestionText,
  });
  const recent = new Map(); // answerId -> 기록(신고용, 최근 500개·24시간)
  const reportsToday = new Map(); // installId -> { day, count }
  const state = { enabled: cfg.enabled, personas, gate, limiter, recent };

  // config.json 의 enabled 값만 10초마다 다시 읽는다(서버를 끄지 않고 질문하기를 멈출 수 있게).
  let mtime = 0;
  const watcher = configFile
    ? setInterval(() => {
        try {
          const m = statSync(configFile).mtimeMs;
          if (m !== mtime) {
            mtime = m;
            const next = loadConfig(configFile).enabled !== false;
            if (next !== state.enabled) console.log(`[설정] 질문 받기: ${next ? '켜짐' : '꺼짐'}`);
            state.enabled = next;
          }
        } catch {
          /* 파일을 고치는 중일 수 있다 */
        }
      }, 10_000)
    : null;
  watcher?.unref();

  function remember(id, rec) {
    recent.set(id, rec);
    if (recent.size > 500) recent.delete(recent.keys().next().value);
  }

  async function handleAsk(req, res, installId) {
    if (!state.enabled) return sendError(res, 503, 'disabled');
    let body;
    try {
      body = JSON.parse(await readBody(req, cfg.limits.maxBodyBytes));
    } catch {
      return sendError(res, 400, 'bad_request');
    }
    const question = String(body.question ?? '').replace(/\s+/g, ' ').trim();
    const grade = GRADE_RULES[body.grade] ? body.grade : DEFAULT_GRADE;
    const lang = body.lang === 'en' ? 'en' : 'ko';
    const g = gradeRule(grade);
    let mascot = MASCOT_IDS.includes(body.mascot) ? body.mascot : pickMascot(question);
    if (!personas.has(mascot) && personas.size) mascot = 'photy';

    const lim = limiter.take(installId);
    if (!lim.ok) {
      const code = lim.reason === 'install_day' ? 'day_limit' : lim.reason === 'global_hour' ? 'busy' : 'rate_limited';
      return sendError(res, 429, code, lim.retryAfterSec);
    }
    if (gate.active >= gate.maxActive && gate.waiting >= gate.queueMax) {
      limiter.refund(installId);
      return sendError(res, 503, 'busy', 30);
    }

    const answerId = randomUUID();
    const started = clock();
    const ctrl = new AbortController();
    let finished = false;
    res.on('close', () => {
      if (!finished) ctrl.abort();
    });

    res.writeHead(200, {
      'content-type': 'application/x-ndjson; charset=utf-8',
      'cache-control': 'no-store',
      'x-accel-buffering': 'no',
    });
    const line = (obj) => {
      if (!res.writableEnded) res.write(JSON.stringify(obj) + '\n');
    };
    const end = (rec) => {
      finished = true;
      if (!res.writableEnded) res.end();
      logger.ask({ installId, grade, mascot, question, ms: clock() - started, ...rec });
    };

    line({ type: 'meta', answerId, mascot });

    // 1) 미리 정한 답으로 처리하는 질문(너무 긴 질문, 위험한 질문, 개인정보)
    let fixed = null;
    if (question.length > g.maxChars) fixed = { category: 'too_long', reply: reply('too_long', lang) };
    else {
      const chk = checkInput(question, lang);
      if (!chk.ok) fixed = chk;
    }
    if (fixed) {
      line({ type: 'delta', text: fixed.reply });
      line({ type: 'done', reason: 'safety', category: fixed.category, remaining: lim.remaining });
      remember(answerId, { installId, grade, mascot, question, answer: fixed.reply, t: clock() });
      return end({ answer: fixed.reply, result: `safety:${fixed.category}` });
    }

    // 2) 모델 차례 기다리기
    let release;
    try {
      if (gate.active >= gate.maxActive) line({ type: 'queued', position: gate.waiting + 1 });
      release = await gate.acquire(ctrl.signal);
    } catch (e) {
      limiter.refund(installId);
      if (e instanceof BusyError && e.reason === 'cancelled') return end({ result: 'cancelled_in_queue' });
      line({ type: 'error', code: 'busy', message: ERROR_TEXT.busy });
      return end({ result: 'queue_timeout' });
    }

    // 3) 모델로 답 만들기
    let answer = '';
    let blocked = false;
    try {
      const persona = personas.get(mascot) ?? null;
      const stats = await streamChat({
        cfg: cfg.ollama,
        messages: buildMessages({ question, grade, persona, lang }),
        numPredict: g.numPredict,
        signal: ctrl.signal,
        fetchImpl,
        onDelta: (piece) => {
          const clean = piece.replace(/[*#`]/g, '');
          const next = answer + clean;
          if (!checkOutput(next)) {
            blocked = true;
            return false;
          }
          answer = next;
          if (clean) line({ type: 'delta', text: clean });
          return true;
        },
      });
      let reason = stats.doneReason;
      if (blocked) {
        answer = reply('output_blocked', lang);
        line({ type: 'replace', text: answer });
        reason = 'filtered';
      } else {
        const tidy = stripMarkdown(stats.doneReason === 'length' ? trimToSentence(answer) : answer).trim();
        if (tidy !== answer) {
          answer = tidy;
          line({ type: 'replace', text: answer });
        }
        if (!answer) {
          answer = reply('output_blocked', lang);
          line({ type: 'replace', text: answer });
          reason = 'empty';
        }
      }
      line({ type: 'done', reason, remaining: lim.remaining });
      remember(answerId, { installId, grade, mascot, question, answer, t: clock() });
      end({ answer, result: reason, evalCount: stats.evalCount, evalMs: stats.evalMs });
    } catch (e) {
      const code = e instanceof ModelError ? e.code : 'model_error';
      if (code !== 'cancelled') {
        limiter.refund(installId);
        console.error(`[모델 오류] ${code}: ${e.message}`);
        line({ type: 'error', code, message: ERROR_TEXT[code] ?? ERROR_TEXT.model_error });
      }
      end({ answer, result: code });
    } finally {
      release();
    }
  }

  async function handleReport(req, res, installId) {
    let body;
    try {
      body = JSON.parse(await readBody(req, cfg.limits.maxBodyBytes));
    } catch {
      return sendError(res, 400, 'bad_request');
    }
    const rec = recent.get(String(body.answerId ?? ''));
    if (!rec || rec.installId !== installId) return sendError(res, 404, 'not_found');
    const day = new Date(clock() + 9 * 3600e3).toISOString().slice(0, 10);
    const r = reportsToday.get(installId);
    const count = r && r.day === day ? r.count : 0;
    if (count >= 20) return sendError(res, 429, 'rate_limited');
    reportsToday.set(installId, { day, count: count + 1 });
    logger.report({
      installId,
      answerId: body.answerId,
      reason: String(body.reason ?? '').slice(0, 200),
      grade: rec.grade,
      mascot: rec.mascot,
      question: rec.question,
      answer: rec.answer,
    });
    return sendJson(res, 200, { ok: true });
  }

  const server = http.createServer(async (req, res) => {
    try {
      const url = new URL(req.url, 'http://x');
      if (!keyOk(req.headers['x-labbean-key'], key)) return sendError(res, 401, 'unauthorized');
      if (req.method === 'GET' && url.pathname === '/v1/health') {
        return sendJson(res, 200, {
          ok: true,
          enabled: state.enabled,
          model: cfg.ollama.model,
          active: gate.active,
          waiting: gate.waiting,
        });
      }
      const installId = String(req.headers['x-labbean-install'] ?? '');
      if (!UUID_RE.test(installId)) return sendError(res, 400, 'bad_request');
      if (req.method === 'POST' && url.pathname === '/v1/ask') return await handleAsk(req, res, installId);
      if (req.method === 'POST' && url.pathname === '/v1/report') return await handleReport(req, res, installId);
      return sendError(res, 404, 'not_found');
    } catch (e) {
      console.error('[서버 오류]', e);
      if (!res.headersSent) sendError(res, 500, 'model_error');
      else res.end();
    }
  });
  server.requestTimeout = 0; // 답을 기다리는 긴 연결을 끊지 않는다(모델 쪽 시간 제한이 따로 있다)
  server.headersTimeout = 15_000;
  server.on('close', () => watcher && clearInterval(watcher));
  return { server, state };
}

async function main() {
  const configFile = resolve(ROOT, 'config.json');
  const cfg = loadConfig(configFile);
  const { key, created } = loadOrCreateKey(cfg);
  const { server } = createApp(cfg, { key, configFile });

  server.listen(cfg.port, cfg.host, async () => {
    console.log('==============================================');
    console.log(' 실험콩 질문 중계 서버');
    console.log(` 주소: http://${cfg.host}:${cfg.port}`);
    console.log(` 모델: ${cfg.ollama.model} (${cfg.ollama.url})`);
    console.log(` 질문 받기: ${cfg.enabled ? '켜짐' : '꺼짐'}`);
    if (created) {
      console.log('----------------------------------------------');
      console.log(' 새 접속 키를 만들었습니다. 아래 줄을 메인 PC의');
      console.log(' gwahakbot\\local.properties 에 넣어야 앱이 접속합니다.');
      console.log(`   labbean.ask.key=${key}`);
      console.log(` (키는 ${abs(cfg.secretKeyFile)} 에도 저장됨)`);
    }
    console.log('==============================================');
    try {
      const names = await listModels(cfg.ollama);
      const want = cfg.ollama.model.includes(':') ? cfg.ollama.model : `${cfg.ollama.model}:latest`;
      if (!names.includes(want)) {
        console.log(`[경고] Ollama 에 ${cfg.ollama.model} 모델이 없습니다. 명령: ollama pull ${cfg.ollama.model}`);
      } else {
        console.log('[확인] Ollama 연결과 모델 확인 완료');
      }
    } catch (e) {
      console.log(`[경고] Ollama 에 연결하지 못했습니다(${e.message}). Ollama 가 켜져 있는지 확인하세요.`);
    }
  });

  const shutdown = () => {
    console.log('\n서버를 끕니다.');
    server.close(() => process.exit(0));
    setTimeout(() => process.exit(0), 3000).unref();
  };
  process.on('SIGINT', shutdown);
  process.on('SIGTERM', shutdown);
}

if (import.meta.url === pathToFileURL(process.argv[1] ?? '').href) {
  main();
}
