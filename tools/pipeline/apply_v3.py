import json, collections, sys
sys.path.insert(0, '.')
from areas import AREAS
from classify import UNCERTAIN
d = json.load(open('classified.json', encoding='utf-8'))
kids = []; mid = []
for x in d:
    a = x.get('achievement_area')
    gn = x.pop('grades_new', x['grades'])
    x['grades'] = gn; x['grade'] = gn[0]
    if a in AREAS:
        x['achievement_area'] = f"{a} {AREAS[a]}" if a not in ('중등', '탐구') else AREAS[a]
    elif a == '생활':
        x['achievement_area'] = '생활 과학(교육과정 직접 연계 없음)'
    x['achievement_check'] = 'area_matched_2022' if (a and (a.startswith('4과') or a.startswith('6과') or a.startswith('2슬'))) else ('nuri' if x['grade'] == '유치부' else 'n/a')
    if a in UNCERTAIN: x['achievement_note'] = UNCERTAIN[a]
    if 'BTB' in x['question']: x['achievement_note'] = 'BTB 용액이 초등 교과서에 나오는지 확인 필요'
    (mid if gn == ['중등후보'] else kids).append(x)
for x in mid: x['grade'] = '중등후보'; x['grades'] = ['중등후보']
# 최종 자동 검사
ids = [x['id'] for x in kids + mid]; assert len(set(ids)) == len(ids)
for x in kids:
    assert 0 <= x['answer'] < len(x['choices']) and len(set(x['choices'])) == len(x['choices']), x['id']
    if x['format'] == 'card': assert x['method']['steps'] and x['method']['safety'], x['id']
json.dump(kids, open('/home/claude/question_bank_kids_v3.json', 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
json.dump(mid, open('/home/claude/middle_candidates_from_kids.json', 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
c = collections.Counter(g for x in kids for g in x['grades'])
print('어린이', len(kids), dict(c), '중등후보', len(mid))
cov = {}
for g, pre in [('초등저', '2슬'), ('초등전', '4과'), ('초등후', '6과')]:
    sub = [x for x in kids if g in x['grades']]
    cnt = collections.Counter(x['achievement_area'].split()[0] for x in sub)
    cov[g] = {k: cnt.get(k, 0) for k in AREAS if k.startswith(pre)}
    cov[g]['탐구·생활'] = sum(v for k, v in cnt.items() if not k.startswith(pre))
    cov[g]['실험카드%'] = round(100 * sum(x['format'] == 'card' for x in sub) / len(sub))
    nch = 3 if g == '초등저' else 4
    four = [x for x in sub if len(x['choices']) == nch]
    cov[g]['정답최장%'] = round(100 * sum(1 for x in four if len(x['choices'][x['answer']]) > max(len(c) for i, c in enumerate(x['choices']) if i != x['answer'])) / len(four))
json.dump(cov, open('coverage.json', 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
for g, v in cov.items(): print(g, v)
