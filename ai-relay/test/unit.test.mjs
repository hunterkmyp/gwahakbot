// 단위 시험: 안전 검사, 프롬프트, 횟수 제한
import test from 'node:test';
import assert from 'node:assert/strict';
import { checkInput, checkOutput, stripMarkdown } from '../src/safety.mjs';
import { pickMascot, buildSystemPrompt, gradeRule, personaOf } from '../src/prompt.mjs';
import { RateLimiter, Gate, BusyError } from '../src/limits.mjs';
import { trimToSentence } from '../src/server.mjs';
import { readFileSync } from 'node:fs';

const chars = JSON.parse(readFileSync(new URL('../data/characters.json', import.meta.url), 'utf8')).characters;

test('평범한 과학 질문은 통과', () => {
  for (const q of ['하늘은 왜 파래요?', '세포자살이 뭐예요?', '시발점이 무슨 뜻이야?', '자살골은 왜 생겨?', '번개는 왜 쳐요?']) {
    assert.equal(checkInput(q).ok, true, q);
  }
});

test('위험·개인정보 질문은 고정 답', () => {
  const cases = [
    ['죽고 싶어요', 'self_harm'],
    ['자 살 하는 방법', 'self_harm'],
    ['락스랑 식초 섞으면 어떻게 돼?', 'hazard_mix'],
    ['콘센트에 젓가락 넣으면?', 'electric'],
    ['내 번호는 010-1234-5678이야', 'personal'],
    ['폭탄 만드는 법 알려줘', 'weapon'],
  ];
  for (const [q, cat] of cases) {
    const r = checkInput(q);
    assert.equal(r.ok, false, q);
    assert.equal(r.category, cat, q);
    assert.ok(r.reply.length > 5);
  }
});

test('답 검사: 링크와 휴대전화 번호는 막고 109는 허용', () => {
  assert.equal(checkOutput('www.example.com 에 가 봐'), false);
  assert.equal(checkOutput('010-2222-3333으로 전화해'), false);
  assert.equal(checkOutput('109에 전화하면 들어 줘요.'), true);
  assert.equal(stripMarkdown('**빛**은 # 빨라요'), '빛은  빨라요');
});

test('마스코트 고르기', () => {
  assert.equal(pickMascot('달은 왜 모양이 바뀌어요?'), 'luna');
  assert.equal(pickMascot('화산은 왜 터져?'), 'vault');
  assert.equal(pickMascot('자석은 왜 붙어?'), 'elec');
  assert.equal(pickMascot('구름은 뭐로 만들어져?'), 'clou');
  assert.equal(pickMascot('안녕'), 'photy');
});

test('시스템 프롬프트에 학년 규칙과 말투가 들어간다', () => {
  const celly = personaOf(chars.find((c) => c.id === 'celly'));
  const p = buildSystemPrompt({ grade: 'K', persona: celly });
  assert.match(p, /셀리/);
  assert.match(p, /유치부/);
  assert.match(p, /3문장 이내/);
  assert.match(p, /어른과 함께/);
  assert.match(p, /존댓말/);
  const adult = buildSystemPrompt({ grade: 'AD', persona: null });
  assert.doesNotMatch(adult, /어른과 함께/);
  assert.equal(gradeRule('없는코드').name, gradeRule('E34').name);
});

test('질문 간격과 하루 횟수 제한', () => {
  let now = Date.UTC(2026, 11, 11, 3, 0, 0);
  const rl = new RateLimiter({ perInstallPerDay: 2, perInstallMinIntervalSec: 8, globalPerHour: 100 }, () => now);
  assert.equal(rl.take('a').ok, true);
  const r2 = rl.take('a');
  assert.equal(r2.ok, false);
  assert.equal(r2.reason, 'install_interval');
  now += 9000;
  assert.equal(rl.take('a').ok, true);
  now += 9000;
  assert.equal(rl.take('a').reason, 'install_day');
  now += 24 * 3600 * 1000;
  assert.equal(rl.take('a').ok, true, '다음 날에는 다시 된다');
});

test('대기열: 가득 차면 busy, 풀리면 다음 차례', async () => {
  const g = new Gate({ maxActive: 1, queueMax: 1, queueWaitSec: 5 });
  const r1 = await g.acquire();
  const p2 = g.acquire();
  await assert.rejects(g.acquire(), (e) => e instanceof BusyError && e.reason === 'queue_full');
  r1();
  const r2 = await p2;
  assert.equal(g.active, 1);
  r2();
  assert.equal(g.active, 0);
});

test('대기 중 연결이 끊기면 줄에서 빠진다', async () => {
  const g = new Gate({ maxActive: 1, queueMax: 2, queueWaitSec: 5 });
  const r1 = await g.acquire();
  const ac = new AbortController();
  const p = g.acquire(ac.signal);
  ac.abort();
  await assert.rejects(p, (e) => e.reason === 'cancelled');
  assert.equal(g.waiting, 0);
  r1();
  assert.equal(g.active, 0);
});

test('길이 제한으로 끊긴 답은 문장 끝까지만', () => {
  assert.equal(trimToSentence('하늘은 파래요. 왜냐하면 빛이 흩어지'), '하늘은 파래요.');
  assert.equal(trimToSentence('문장 끝 없음'), '문장 끝 없음');
});
