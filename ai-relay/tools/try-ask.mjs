// 중계 서버에 질문 하나를 보내 답을 화면에 보여 준다(앱 없이 시험).
// 사용: node tools/try-ask.mjs "하늘은 왜 파래?" [학년코드] [주소]
//   주소를 비우면 http://127.0.0.1:8787 (서버 PC 안에서 시험)
//   Funnel 주소(https://....ts.net)를 넣으면 밖에서 들어오는 길까지 시험
import { readFileSync } from 'node:fs';
import { randomUUID } from 'node:crypto';
import { loadConfig, ROOT, abs } from '../src/config.mjs';
import { resolve } from 'node:path';

const [question = '하늘은 왜 파래요?', grade = 'E34', base] = process.argv.slice(2);
const cfg = loadConfig(resolve(ROOT, 'config.json'));
const key = process.env.LABBEAN_KEY ?? readFileSync(abs(cfg.secretKeyFile), 'utf8').trim();
const url = (base ?? `http://127.0.0.1:${cfg.port}`).replace(/\/$/, '');

const t0 = Date.now();
const res = await fetch(`${url}/v1/ask`, {
  method: 'POST',
  headers: { 'content-type': 'application/json', 'x-labbean-key': key, 'x-labbean-install': randomUUID() },
  body: JSON.stringify({ question, grade, mascot: 'auto', lang: 'ko' }),
});
console.log(`HTTP ${res.status}  (${url})`);
if (!res.headers.get('content-type')?.includes('ndjson')) {
  console.log(await res.text());
  process.exit(1);
}
const dec = new TextDecoder();
let buf = '';
let first = 0;
for await (const chunk of res.body) {
  buf += dec.decode(chunk, { stream: true });
  let i;
  while ((i = buf.indexOf('\n')) >= 0) {
    const l = JSON.parse(buf.slice(0, i));
    buf = buf.slice(i + 1);
    if (l.type === 'meta') console.log(`마스코트: ${l.mascot}`);
    if (l.type === 'queued') console.log(`(앞에 ${l.position}개 질문이 기다리는 중)`);
    if (l.type === 'delta') {
      if (!first) first = Date.now() - t0;
      process.stdout.write(l.text);
    }
    if (l.type === 'replace') console.log(`\n[바뀐 답] ${l.text}`);
    if (l.type === 'error') console.log(`\n[오류] ${l.code}: ${l.message}`);
    if (l.type === 'done') console.log(`\n\n끝(${l.reason}) · 첫 글자 ${(first / 1000).toFixed(1)}초 · 전체 ${((Date.now() - t0) / 1000).toFixed(1)}초 · 오늘 남은 질문 ${l.remaining}`);
  }
}
