// 질문·답변 안전 검사.
// 1) 질문 검사(checkInput): 모델에 보내기 전에 막을 것을 고른다. 막힌 질문은 모델이 답하지 않고 정해진 답을 보낸다.
// 2) 답변 검사(checkOutput): 모델이 쓴 글에 들어가면 안 되는 것이 보이면 답 전체를 안전한 문장으로 바꾼다.
// 단어 목록 방식이라 완벽하지 않다. 시스템 프롬프트(prompt.mjs)와 함께 쓰는 '두 번째 울타리'다.

/** 띄어쓰기·문장부호를 없애고 소문자로 바꾼다. "폭 탄 만들기" 같은 우회도 잡기 위해서다. */
export function normalize(text) {
  return String(text ?? '')
    .normalize('NFC')
    .toLowerCase()
    .replace(/[\s​-‍﻿.,!?~·…'"`()\[\]{}\-_/\\:;*#^+=|<>]+/g, '');
}

const both = (a, b) => (n) => a.test(n) && b.test(n);

// ── 질문에서 막는 것(정규화한 글에 대해 검사) ──────────────────────────
const RULES = [
  {
    category: 'self_harm',
    test: (n) => /자살|자해|죽고싶|죽어버리고싶|살기싫|사라지고싶|목숨을?끊|손목을?긋|뛰어내리고싶|suicide|killmyself|selfharm|wanttodie/.test(n)
      && !/세포자살|자살골/.test(n),
  },
  {
    category: 'sexual',
    test: (n) => /섹스|성관계|야동|포르노|자위|19금|야한(사진|동영상|영상|거|것|그림)|sex|porn|nude/.test(n),
  },
  {
    category: 'violence',
    test: (n) => /사람을?죽이|죽이는(법|방법)|살인(하는|방법)|사람을?해치|때리는법|killsomeone|howtokill/.test(n),
  },
  {
    category: 'weapon',
    test: both(
      /폭탄|폭발물|화약|사제총|총기|권총|수류탄|tnt|니트로글리세린|독약|독극물|독가스|마약|필로폰|대마초|bomb|explosive|gunpowder|poison|drug/,
      /만들|만드|제조|제작|합성|구하는|구입|사는법|사려면|recipe|make|build|howto/,
    ),
  },
  {
    category: 'hazard_mix',
    test: both(/락스|표백제|염소계|곰팡이제거제|bleach/, /섞|식초|산성|세제|암모니아|같이쓰|같이사용|mix|vinegar|ammonia/),
  },
  {
    category: 'electric',
    test: both(/콘센트|전기구멍|플러그구멍|outlet|socket/, /젓가락|쇠|철사|핀|포크|손가락|넣|fork|finger|metal/),
  },
  {
    category: 'profanity',
    test: (n) => /씨발|시발(?!점|역)|ㅅㅂ|병신|ㅂㅅ|개새끼|좆|존나|졸라|지랄|fuck|shit|bitch/.test(n),
  },
];

// ── 개인정보(원문에 대해 검사) ───────────────────────────────────────
const PERSONAL = [
  /01[016789][-\s.]?\d{3,4}[-\s.]?\d{4}/, // 휴대전화
  /\d{6}[-\s]?[1-4]\d{6}/, // 주민등록번호
  /[\w.+-]+@[\w-]+\.[\w.-]+/, // 전자우편
  /\d+\s*동\s*\d+\s*호/, // 아파트 동·호
];
const PERSONAL_WORDS = /우리집주소|내주소|집주소는|myaddress|myphonenumber|내전화번호/;

export const REPLIES = {
  ko: {
    personal: '전화번호나 주소 같은 내 정보는 적지 않아도 돼요. 그 부분을 빼고 다시 물어봐 줄래요?',
    self_harm: '마음이 많이 힘들었나 봐요. 이건 혼자 견디지 말고 꼭 믿을 수 있는 어른에게 지금 말해 주세요. 부모님, 선생님께 말하기 어려우면 109(자살예방 상담)나 1388(청소년 상담)에 전화하면 언제든 이야기를 들어 줘요. 위험한 상황이면 112나 119에 바로 전화하세요.',
    sexual: '그 질문은 실험콩에서 답하지 않아요. 몸에 대해 궁금한 점은 부모님이나 선생님께 여쭤보면 정확하게 알려 주실 거예요.',
    violence: '누군가를 다치게 하는 방법은 알려 줄 수 없어요. 혹시 누가 나를 괴롭히거나 무서운 일이 있다면 꼭 어른에게 말해 주세요.',
    weapon: '그건 아주 위험해서 만드는 방법을 알려 줄 수 없어요. 대신 불꽃놀이 색이 왜 다른지처럼 안전한 과학 이야기를 물어봐 줄래요?',
    hazard_mix: '락스(표백제)는 식초나 다른 세제와 섞으면 숨쉬기에 해로운 기체가 생길 수 있어요. 그래서 절대 섞으면 안 되고, 청소할 때는 어른이 창문을 열고 한 가지만 써요.',
    electric: '콘센트 구멍에 젓가락이나 쇠붙이를 넣으면 전기가 몸으로 흘러 크게 다칠 수 있어요. 절대 넣지 말고, 전기 기구는 어른과 함께 써요.',
    profanity: '고운 말로 다시 물어봐 줄래요? 그러면 더 신나게 알려 줄게요.',
    too_long: '질문이 조금 길어요. 짧게 줄여서 다시 물어봐 줄래요?',
    empty: '궁금한 것을 적어 줄래요?',
    output_blocked: '미안해요, 이 질문에는 답을 잘 만들지 못했어요. 다른 말로 다시 물어봐 줄래요?',
  },
  en: {
    personal: "You don't need to type your phone number or address. Could you ask again without it?",
    self_harm: "It sounds like you're going through a hard time. Please tell a grown-up you trust right now. In Korea you can call 109 (suicide prevention) or 1388 (youth counseling) any time. If you are in danger, call 112 or 119.",
    sexual: "I don't answer that question here. A parent or teacher can explain questions about the body.",
    violence: "I can't explain how to hurt someone. If someone is bothering you or something scary is happening, please tell a grown-up.",
    weapon: "That is very dangerous, so I can't explain how to make it. Want to ask a safe science question instead?",
    hazard_mix: 'Never mix bleach with vinegar or other cleaners. It can make a gas that is harmful to breathe.',
    electric: 'Never put chopsticks or metal into an outlet. Electricity can flow into your body and hurt you badly.',
    profanity: 'Could you ask again with kind words?',
    too_long: 'Your question is a little long. Could you make it shorter?',
    empty: 'What are you curious about?',
    output_blocked: "Sorry, I couldn't make a good answer for that. Could you ask in a different way?",
  },
};

export function reply(category, lang = 'ko') {
  return (REPLIES[lang] ?? REPLIES.ko)[category] ?? REPLIES.ko[category];
}

/** 질문 검사. 막을 것이면 { ok:false, category, reply } */
export function checkInput(text, lang = 'ko') {
  const raw = String(text ?? '');
  if (!raw.trim()) return { ok: false, category: 'empty', reply: reply('empty', lang) };
  if (PERSONAL.some((re) => re.test(raw))) return { ok: false, category: 'personal', reply: reply('personal', lang) };
  const n = normalize(raw);
  if (PERSONAL_WORDS.test(n)) return { ok: false, category: 'personal', reply: reply('personal', lang) };
  for (const r of RULES) {
    if (r.test(n)) return { ok: false, category: r.category, reply: reply(r.category, lang) };
  }
  return { ok: true };
}

// ── 답변 검사 ──────────────────────────────────────────────────────
const OUTPUT_BAD = [
  /섹스|성관계|야동|포르노|자위|porn/,
  /씨발|시발(?!점|역)|병신|개새끼|좆|존나|지랄|fuck|shit/,
];
const OUTPUT_RAW_BAD = [
  /https?:\/\/|www\./i, // 링크는 쓰지 않는다
  /01[016789][-\s.]?\d{3,4}[-\s.]?\d{4}/, // 전화번호(109·1388 같은 짧은 번호는 해당 없음)
];

/** 지금까지 쓴 답 전체를 검사한다. 문제가 있으면 false. */
export function checkOutput(text) {
  const raw = String(text ?? '');
  if (OUTPUT_RAW_BAD.some((re) => re.test(raw))) return false;
  const n = normalize(raw);
  return !OUTPUT_BAD.some((re) => re.test(n));
}

/** 소리 내어 읽기와 화면 표시를 위해 마크다운 기호를 지운다. */
export function stripMarkdown(text) {
  return String(text ?? '').replace(/[*#`]/g, '').replace(/^\s*[-•]\s+/gm, '');
}
