"""초등전 사실표 문항 중 1~2학년 수준 종류를 3지선다 초등저 문항으로 만든다."""
import json, random, collections
rng = random.Random(12)
KIND_AREA = {}
for k in 'animal_cover animal_birth diet_fwd legs move trait habitat_env habitat_env_rev eats eaten_by food_part food_part_rev plant_trait dispersal animal_habitat sound_fwd'.split(): KIND_AREA[k] = '2슬01-04'
for k in 'body_fn body_rev'.split(): KIND_AREA[k] = '2슬01-02'
for k in 'season weather_item weather_item_rev'.split(): KIND_AREA[k] = '2슬03-02'
for k in 'float float_rev sink_rev magnet magnet_rev magnet_rev2 dissolve dissolve_rev dissolve_rev2 obj_material light_src light_nosrc'.split(): KIND_AREA[k] = '2슬04-01'
for k in 'tool_use tool_use_rev'.split(): KIND_AREA[k] = '2슬04-03'
for k in 'safe_ok safe_bad'.split(): KIND_AREA[k] = '2슬01-01'
SUB = {'물리': 'phy', '화학': 'che', '생물': 'bio', '지구과학': 'ear', '탐구·측정': 'inq'}
facts = json.load(open('/home/claude/facts/facts_questions.json', encoding='utf-8'))
skip_q = {x['question'] for x in facts if x['grade'] == '유치부'}
skip_q |= {x['question'] for x in json.load(open('/home/claude/kids/low.json', encoding='utf-8'))}
skip_q |= {x['question'] for x in json.load(open('/home/claude/kids/kinder.json', encoding='utf-8'))}
out = []; cnt = collections.Counter(); seen = set(); kc = collections.Counter(); CAP = {'animal_birth': 20}
for x in facts:
    if x['grade'] != '초등전' or x['kind'] not in KIND_AREA or x['question'] in skip_q or x['question'] in seen: continue
    if kc[x['kind']] >= CAP.get(x['kind'], 999): continue
    kc[x['kind']] += 1; seen.add(x['question'])
    a = x['choices'][x['answer']]; w = [c for i, c in enumerate(x['choices']) if i != x['answer']]
    if len(w) > 2:
        # 정답보다 짧은 오답만 남는 일을 줄이려고, 정답 길이에 가장 가까운 오답 2개를 남긴다
        w = sorted(w, key=lambda c: (abs(len(c) - len(a)), rng.random()))[:2]
    cnt[x['subject']] += 1
    it = {k: v for k, v in x.items() if k not in ('also_grades',)}
    it.update(id=f"fact_p_{SUB[x['subject']]}_{cnt[x['subject']]:04d}", grade='초등저', choices=w + [a], answer=None,
              area_hint=KIND_AREA[x['kind']], read_aloud=True, derived_from=x['id'])
    out.append(it)
# 정답 위치 균형
order = []
while len(order) < len(out):
    b = [0, 1, 2]; rng.shuffle(b); order += b
for it, p in zip(out, order):
    a = it['choices'].pop(); r = it['choices'][:]; rng.shuffle(r)
    it['choices'] = r[:p] + [a] + r[p:]; it['answer'] = p
    assert len(set(it['choices'])) == 3
json.dump(out, open('facts_low.json', 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
m = lambda x: len(x['choices'][x['answer']]) - max(len(y) for i, y in enumerate(x['choices']) if i != x['answer'])
print(len(out), dict(cnt), collections.Counter(x['area_hint'] for x in out))
print('최장%', round(100 * sum(m(x) > 0 for x in out) / len(out)), '3자↑', sum(m(x) >= 3 for x in out), '위치', collections.Counter(x['answer'] for x in out))
