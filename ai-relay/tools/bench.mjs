// 속도 재기: 중계 서버를 거치지 않고 Ollama 에 바로 학년별 질문을 보내
// 첫 글자까지 걸린 시간, 전체 시간, 초당 토큰 수를 잰다.
// 사용: node tools/bench.mjs        (모델은 config.json 의 ollama.model)
import { loadConfig } from '../src/config.mjs';
import { buildMessages, gradeRule, personaOf } from '../src/prompt.mjs';
import { streamChat } from '../src/ollama.mjs';
import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { ROOT, abs } from '../src/config.mjs';

const cfg = loadConfig(resolve(ROOT, 'config.json'));
const chars = JSON.parse(readFileSync(abs(cfg.charactersFile), 'utf8')).characters;
const persona = (id) => personaOf(chars.find((c) => c.id === id));

const CASES = [
  { grade: 'K', mascot: 'photy', q: '무지개는 왜 생겨요?' },
  { grade: 'P12', mascot: 'luna', q: '달은 왜 모양이 바뀌어요?' },
  { grade: 'E34', mascot: 'elec', q: '자석은 왜 쇠를 끌어당겨요?' },
  { grade: 'E56', mascot: 'celly', q: '식물은 물을 어떻게 잎까지 올려요?' },
  { grade: 'M13', mascot: 'force', q: '달리던 버스가 갑자기 서면 왜 몸이 앞으로 쏠려요?' },
];

console.log(`모델: ${cfg.ollama.model}  (첫 질문은 모델을 불러오느라 더 오래 걸릴 수 있음)\n`);
for (const c of CASES) {
  const t0 = Date.now();
  let first = 0;
  let text = '';
  try {
    const s = await streamChat({
      cfg: cfg.ollama,
      messages: buildMessages({ question: c.q, grade: c.grade, persona: persona(c.mascot) }),
      numPredict: gradeRule(c.grade).numPredict,
      onDelta: (p) => {
        if (!first) first = Date.now() - t0;
        text += p;
      },
    });
    const total = Date.now() - t0;
    const tps = s.evalMs ? (s.evalCount / (s.evalMs / 1000)).toFixed(1) : '?';
    console.log(`[${c.grade}/${c.mascot}] ${c.q}`);
    console.log(`  첫 글자 ${(first / 1000).toFixed(1)}초 · 전체 ${(total / 1000).toFixed(1)}초 · ${s.evalCount}토큰 · 초당 ${tps}토큰 · 모델 불러오기 ${(s.loadMs / 1000).toFixed(1)}초`);
    console.log(`  답: ${text.trim().replace(/\s+/g, ' ')}\n`);
  } catch (e) {
    console.log(`[${c.grade}] 실패: ${e.code ?? ''} ${e.message}\n`);
  }
}
