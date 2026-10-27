# -*- coding: utf-8 -*-
"""사실표 -> 문항 생성기. python3 gen_facts.py  (같은 폴더의 facts_data.py를 읽는다)"""
import json, random, sys, os
from collections import Counter
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import facts_data as D

rng = random.Random(11)
EXCL = set(frozenset(p) for p in D.EXCLUDE)


def _derive_excl():
    """이름 짝으로 적힌 제외 규칙을, 그 이름들의 설명 문장 짝에도 적용한다."""
    tables = [(D.TOOLS, 3), (D.ENERGY, 3), (D.TRAIT, 3)]
    for txt, n in tables:
        rs = [l.split("|") for l in txt.strip().splitlines() if l.strip()]
        m = {}
        for r in rs:
            key, val = (r[1], r[0]) if txt is D.TRAIT else (r[0], r[1])
            m[key] = val
        for p in list(EXCL):
            a, b = tuple(p)
            if a in m and b in m:
                EXCL.add(frozenset((m[a], m[b])))
_derive_excl()
OUT = []
SEEN = {}
CNT = Counter()
SUBJ = {"물리": "phy", "화학": "che", "생물": "bio", "지구과학": "ear", "탐구·측정": "inq"}
GRADE = {"K": "유치부", "E": "초등전", "L": "초등후"}


def overlap(a, b):
    """보기끼리 한쪽이 다른 쪽을 포함하거나 같은 낱말을 공유하면 둘 다 맞는 말이 될 수 있으므로 서로 못 섞게 한다."""
    if a in b or b in a:
        return True
    ta = set(a.replace("나", " ").replace("이나", " ").split()); tb = set(b.replace("나", " ").replace("이나", " ").split())
    return len(ta & tb) > 0 and min(len(a), len(b)) > 2 and kindcheck(a, b)


def kindcheck(a, b):
    # 여러 낱말로 된 보기(재료 목록 등)에만 낱말 공유 규칙을 쓴다
    return (" " in a or " " in b) and len(a.split()) <= 4 and ("나" in a or "나" in b)


def rows(txt, n):
    out = []
    for l in txt.strip().splitlines():
        if not l.strip():
            continue
        f = l.split("|")
        assert len(f) == n, l
        out.append(f)
    return out


def add(tier, subj, unit, q, ans, wrongs, expl, kind, card=None, extra=0):
    """tier K/E/L. wrongs 후보에서 필요한 수만큼 무작위로 고른다."""
    need = (2 if tier == "K" else 3) - extra
    wrongs = [w for w in dict.fromkeys(wrongs) if w != ans and not overlap(w, ans) and frozenset((w, ans)) not in EXCL]
    if len(wrongs) < need:
        return
    key = (tier == "K", q)
    if key in SEEN:
        prev = SEEN[key]
        if tier != "K" and GRADE[tier] != prev["grade"] and GRADE[tier] not in prev.get("also_grades", []):
            prev.setdefault("also_grades", []).append(GRADE[tier])   # 같은 문항을 다른 학년에도 쓴다(중복 생성 안 함)
        return
    ws = rng.sample(wrongs, need)
    CNT[(tier, subj)] += 1
    n = CNT[(tier, subj)]
    it = {"id": f"fact_{tier.lower()}_{SUBJ[subj]}_{n:04d}", "grade": GRADE[tier], "subject": subj, "unit": unit,
          "format": "card" if card else "concept", "hands_on": bool(card),
          "method": card or {"materials": [], "steps": [], "safety": ""},
          "question": q, "choices": ws + [ans], "answer": None, "explanation": expl, "kind": kind,
          "curriculum": "2022", "achievement_check": "pending", "fact_check": "table_verified", "status": "draft"}
    if tier == "K":
        it["read_aloud"] = True
    SEEN[key] = it
    OUT.append(it)


def josa(word, a, b):
    """받침 있으면 a, 없으면 b (은/는, 이/가, 을/를, 으로/로 용). 으로/로는 ㄹ받침이면 '로'."""
    ch = word[-1]
    if ")" == ch:
        ch = word[-2]
    code = ord(ch) - 0xAC00
    has = 0 <= code < 11172 and code % 28 != 0
    if ch.isdigit():
        has = ch in "013678"  # 영 일 삼 육 칠 팔
    if a == "으로" and has and code % 28 == 8:
        has = False
    return word + (a if has else b)


# ---------- 동물 ----------
animals = [(r[0], r[1], r[2], r[3], r[4], r[5]) for r in rows(D.ANIMALS, 6)]
CLASSES = ["포유류", "조류", "어류", "파충류", "양서류", "곤충"]
for name, cls, hab, cov, birth, tiers in animals:
    for t in tiers:
        if t == "K":
            continue
        add(t, "생물", "동물의 분류", f"{josa(name,'은','는')} 어떤 무리의 동물일까요?", cls, [c for c in CLASSES if c != cls],
            f"{josa(name,'은','는')} {cls}예요.", "animal_class")
# 반대 방향: 이 무리에 속하는 동물은?
for cls in CLASSES:
    members = [a for a in animals if a[1] == cls]
    others = [a for a in animals if a[1] != cls]
    for tier in "EL":
        pool = [a for a in members if tier in a[5]]
        for m in pool:
            wrongs = [o[0] for o in rng.sample([o for o in others if tier in o[5]], 6)]
            add(tier, "생물", "동물의 분류", f"다음 중 {cls}에 속하는 동물은?", m[0], wrongs, f"{m[0]}은(는) {cls}예요.", "animal_class_rev")
# 번식
for name, cls, hab, cov, birth, tiers in animals:
    if birth == "-":
        continue
    for t in tiers:
        if t == "K":
            continue
        ans = "알을 낳아요" if birth == "알" else "새끼를 낳아 젖을 먹여요"
        add(t, "생물", "동물의 번식", f"{josa(name,'은','는')} 어떻게 새끼를 얻을까요?", ans,
            ["알을 낳아요" if birth != "알" else "새끼를 낳아 젖을 먹여요", "씨앗을 만들어 퍼뜨려요", "몸이 둘로 갈라져 새로 생겨요", "꽃가루로 번식해요"],
            f"{name}은(는) {ans}.", "animal_birth")
# 겉모습
COV = ["털", "깃털", "비늘", "딱딱한 등딱지", "축축한 피부"]
for name, cls, hab, cov, birth, tiers in animals:
    if cov == "-":
        continue
    for t in tiers:
        label = {"털": "털", "깃털": "깃털", "비늘": "비늘", "딱딱한 등딱지": "딱딱한 등딱지", "축축한 피부": "축축한 피부"}[cov]
        wr = [c for c in COV if c != cov]
        add(t, "생물", "동물의 몸", f"{josa(name,'은','는')} 몸이 무엇으로 덮여 있을까요?", label, wr,
            f"{josa(name,'은','는')} {label}로 덮여 있어요." if label != "털" else f"{josa(name,'은','는')} 털로 덮여 있어요.", "animal_cover")
# 사는 곳
HABS = ["땅 위", "물속", "하늘", "땅속"]
for name, cls, hab, cov, birth, tiers in animals:
    if hab == "-":
        continue
    for t in tiers:
        add(t, "생물", "동물의 사는 곳", f"{josa(name,'은','는')} 주로 어디에서 지내거나 움직일까요?", hab, [h for h in HABS if h != hab],
            f"{josa(name,'은','는')} 주로 {hab}에서 지내거나 움직여요.", "animal_habitat")
# 곤충 구별
insects = [a[0] for a in animals if a[1] == "곤충"]
for nm, why in [tuple(r) for r in rows(D.NOT_INSECT, 2)]:
    for tier in "EL":
        add(tier, "생물", "곤충", "다음 중 곤충이 아닌 동물은?", nm, rng.sample(insects, 4), f"{nm}은(는) 곤충이 아니에요. {why}.", "not_insect")
for ins in insects:
    for tier in "EL":
        add(tier, "생물", "곤충", f"다음 중 곤충인 것은?", ins, [r[0] for r in rows(D.NOT_INSECT, 2)], f"{ins}은(는) 몸이 머리·가슴·배로 나뉘고 다리가 6개인 곤충이에요.", "is_insect")
# 먹이
diets = rows(D.DIET, 3)
for lab in ["초식", "육식", "잡식"]:
    for nm, d, tiers in diets:
        if d != lab:
            continue
        others = [x[0] for x in diets if x[1] != lab]
        for t in tiers:
            if t == "K":
                continue
            add(t, "생물", "먹이", f"다음 중 {lab} 동물은?", nm, others, f"{josa(nm,'은','는')} {lab} 동물이에요.", "diet")
for nm, d, tiers in diets:
    for t in tiers:
        if t == "K":
            continue
        add(t, "생물", "먹이", f"{josa(nm,'은','는')} 주로 무엇을 먹을까요?", {"초식": "풀이나 식물", "육식": "다른 동물", "잡식": "식물과 동물 모두"}[d],
            [x for x in ["풀이나 식물", "다른 동물", "식물과 동물 모두", "흙과 돌"] if x != {"초식": "풀이나 식물", "육식": "다른 동물", "잡식": "식물과 동물 모두"}[d]],
            f"{josa(nm,'은','는')} {d} 동물이에요.", "diet_fwd")
# 다리 수
legs = rows(D.LEGS, 3)
for nm, n, tiers in legs:
    for t in tiers:
        add(t, "생물", "동물의 몸", f"{josa(nm,'의','의')} 다리는 몇 개일까요?" if False else f"{nm}의 다리는 몇 개일까요?", f"{n}개", [f"{k}개" for k in [0, 2, 4, 6, 8] if str(k) != n],
            f"{nm}의 다리는 {n}개예요.", "legs")
# 울음소리
sounds = rows(D.SOUNDS, 2)
for nm, snd in sounds:
    add("K", "물리", "소리", f"{josa(nm,'은','는')} 어떤 소리로 울까요?", snd, [s[1] for s in sounds if s[1] != snd and s[0] != nm], f"{nm}은(는) {snd} 하고 울어요.", "sound_fwd")
    add("K", "물리", "소리", f"'{snd}' 하고 우는 동물은 무엇일까요?", nm, [s[0] for s in sounds if s[1] != snd], f"{snd}은(는) {nm}의 울음소리예요.", "sound_rev")
for nm, snd in sounds:
    add("E", "물리", "소리", f"동물과 울음소리를 짝지을 때 {nm}에 어울리는 소리는?", snd, [s[1] for s in sounds if s[1] != snd and s[0] != nm], f"{nm}은(는) {snd} 하고 울어요.", "sound_fwd")
# 몸집 비교
SZ = D.SIZES
for _ in range(80):
    pick = rng.sample(SZ, 3)
    pick.sort(key=lambda x: -x[1])
    if pick[0][1] - pick[1][1] < 10:
        continue
    add("K", "탐구·측정", "크기 비교", f"다음 중 몸집이 가장 큰 동물은?", pick[0][0], [p[0] for p in pick[1:]], f"{pick[0][0]}이(가) 가장 커요.", "size")
for _ in range(80):
    pick = rng.sample(SZ, 4)
    pick.sort(key=lambda x: x[1])
    if pick[1][1] - pick[0][1] < 10:
        continue
    add("K", "탐구·측정", "크기 비교", f"다음 중 몸집이 가장 작은 동물은?", pick[0][0], [p[0] for p in pick[1:]], f"{pick[0][0]}이(가) 가장 작아요.", "size")
for _ in range(100):
    pick = rng.sample(SZ, 4)
    pick.sort(key=lambda x: -x[1])
    if pick[0][1] - pick[1][1] < 10 or pick[2][1] - pick[3][1] < 5:
        continue
    add("E", "탐구·측정", "크기 비교", f"다음 동물을 큰 것부터 차례로 놓을 때 첫 번째와 마지막은?", f"{pick[0][0]} → {pick[3][0]}",
        [f"{pick[3][0]} → {pick[0][0]}", f"{pick[1][0]} → {pick[2][0]}", f"{pick[2][0]} → {pick[1][0]}"], f"가장 큰 동물은 {pick[0][0]}, 가장 작은 동물은 {pick[3][0]}이에요.", "size_order")

# ---------- 식물 ----------
parts = ["뿌리", "줄기", "잎", "꽃", "열매", "씨"]
for food, part in rows(D.FOOD_PARTS, 2):
    for t in "EL":
        add(t, "생물", "식물의 구조", f"{josa(food,'은','는')} 식물의 어느 부분을 먹는 것일까요?", part, [p for p in parts if p != part], f"{josa(food,'은','는')} 식물의 {josa(part,'을','를')} 먹어요.", "food_part")
fp = rows(D.FOOD_PARTS, 2)
for part in parts:
    same = [f for f, p in fp if p == part]
    others = [f for f, p in fp if p != part]
    for f in same:
        for t in "EL":
            add(t, "생물", "식물의 구조", f"다음 중 식물의 {josa(part,'을','를')} 먹는 것은?", f, rng.sample(others, 5), f"{josa(f,'은','는')} {josa(part,'을','를')} 먹는 식물이에요.", "food_part_rev")
pf = rows(D.PART_FUNCS, 3)
for part, fn, tiers in pf:
    for t in tiers:
        add(t, "생물", "식물의 구조", f"식물의 {part}가 하는 일로 알맞은 것은?", fn, [f for p, f, _ in pf if p != part], f"{part}는 {fn}.", "part_func")
        add(t, "생물", "식물의 구조", f"'{fn}' 이 일을 하는 식물의 부분은?", part, [p for p in parts if p != part], f"{part}는 {fn}.", "part_func_rev")
DIS = ["바람에 날려서", "동물의 털에 붙어서", "열매가 터져서 튕겨 나가서", "물에 떠서", "동물이 열매를 먹고 배설해서"]
for pl, how in rows(D.DISPERSAL, 2):
    for t in "EL":
        add(t, "생물", "씨 퍼뜨리기", f"{josa(pl,'은','는')} 씨를 어떻게 퍼뜨릴까요?", how, [d for d in DIS if d != how], f"{josa(pl,'은','는')} 씨를 {how} 퍼뜨려요.", "dispersal")
for how in DIS:
    for pl in [p for p, h in rows(D.DISPERSAL, 2) if h == how]:
        add("E", "생물", "씨 퍼뜨리기", f"씨를 {how} 퍼뜨리는 식물은?", pl, [p for p, h in rows(D.DISPERSAL, 2) if h != how], f"{josa(pl,'은','는')} 씨를 {how} 퍼뜨려요.", "dispersal_rev")

# ---------- 물질 성질 (실험 카드) ----------
MAT = rows(D.MATERIAL, 7)
SAFE_W = "실험한 물건은 입에 넣지 않아요."
def card(mats, steps, safety=SAFE_W):
    return {"materials": mats, "steps": steps, "safety": safety}
for nm, fl, mg, cd, tr, ds, tiers in MAT:
    for t in tiers:
        if fl != "-":
            ans = "물 위에 떠요" if fl == "Y" else "물속으로 가라앉아요"
            wr = ["물속으로 가라앉아요" if fl == "Y" else "물 위에 떠요", "물에 녹아 사라져요", "물에 닿자마자 불이 나요"]
            add(t, "물리", "뜨고 가라앉기", f"{josa(nm,'을','를')} 물에 넣으면 어떻게 될까요?", ans, wr,
                f"{josa(nm,'은','는')} 물에 {'떠요' if fl=='Y' else '가라앉아요'}.", "float",
                card(["물이 담긴 수조", nm], ["수조에 물을 담아요", f"{josa(nm,'을','를')} 물 위에 살짝 올려요", "뜨는지 가라앉는지 관찰해요"]))
        if mg != "-":
            ans = "자석에 붙어요" if mg == "Y" else "자석에 붙지 않아요"
            wr = ["자석에 붙지 않아요" if mg == "Y" else "자석에 붙어요", "자석을 가까이 하면 녹아요", "자석을 가까이 하면 불꽃이 나요"]
            add(t, "물리", "자석", f"{josa(nm,'을','를')} 자석에 가까이 가져가면 어떻게 될까요?", ans, wr,
                f"{josa(nm,'은','는')} {'철로 되어 있어 자석에 붙어요' if mg=='Y' else '자석에 붙지 않아요'}.", "magnet",
                card(["막대자석", nm], [f"{josa(nm,'을','를')} 책상 위에 놓아요", "자석을 천천히 가까이 대요", "붙는지 안 붙는지 관찰해요"], "자석을 입에 넣지 않아요."))
        if cd != "-" and t != "K":
            ans = "전구에 불이 켜져요" if cd == "Y" else "전구에 불이 켜지지 않아요"
            wr = ["전구에 불이 켜지지 않아요" if cd == "Y" else "전구에 불이 켜져요", "전구가 얼어붙어요", "전구가 녹아내려요"]
            add(t, "물리", "전기 통하는 물체", f"전지와 전구가 연결된 회로의 중간에 {josa(nm,'을','를')} 끼우면 어떻게 될까요?", ans, wr,
                f"{josa(nm,'은','는')} 전기가 {'잘 통해요' if cd=='Y' else '통하지 않아요'}.", "conduct",
                card(["건전지", "전구", "전선", nm], ["건전지와 전구를 전선으로 이어요", "회로 중간에 물체를 끼워요", "전구가 켜지는지 관찰해요"], "전선을 오래 연결해 두지 않아요."))
        if tr != "-" and t != "K":
            ans = {"투명": "뒤가 잘 보여요", "반투명": "뒤가 흐릿하게 보여요", "불투명": "뒤가 보이지 않아요"}[tr]
            wr = [x for x in ["뒤가 잘 보여요", "뒤가 흐릿하게 보여요", "뒤가 보이지 않아요", "뒤가 거꾸로 보여요"] if x != ans]
            add(t, "물리", "빛과 물체", f"{josa(nm,'을','를')} 눈 앞에 대고 반대편의 물체를 보면 어떻게 보일까요?", ans, wr,
                f"{josa(nm,'은','는')} {tr}한 물체예요.", "transparency",
                card(["손전등", nm, "벽"], ["방을 어둡게 해요", f"{josa(nm,'의','의')} 뒤쪽에서 손전등을 비춰요", "벽에 닿는 빛과 뒤쪽 모습을 관찰해요"], "손전등을 눈에 비추지 않아요."))
        if ds != "-" and t != "K":
            ans = "녹아서 보이지 않게 돼요" if ds == "Y" else "녹지 않고 남거나 가라앉아요"
            wr = ["녹지 않고 남거나 가라앉아요" if ds == "Y" else "녹아서 보이지 않게 돼요", "물이 얼어요", "불꽃이 생겨요"]
            add(t, "화학", "용해", f"{josa(nm,'을','를')} 물에 넣고 저으면 어떻게 될까요?", ans, wr,
                f"{josa(nm,'은','는')} 물에 {'잘 녹아요' if ds=='Y' else '녹지 않아요'}.", "dissolve",
                card(["컵", "물", "숟가락", nm], ["컵에 물을 담아요", f"{josa(nm,'을','를')} 넣고 저어요", "변화를 관찰해요"]))
# 반대 방향 묶음 문항
def split(prop_idx, yes):
    return [m for m in MAT if m[prop_idx] == yes]
for t in "KEL":
    pool = [m for m in MAT if t in m[6]]
    yes = [m for m in pool if m[1] == "Y"]; no = [m for m in pool if m[1] == "N"]
    for m in yes:
        add(t, "물리", "뜨고 가라앉기", "다음 중 물에 뜨는 물체는?", m[0], [x[0] for x in rng.sample(no, 3)], f"{m[0]}은(는) 물에 떠요.", "float_rev",
            card(["물이 담긴 수조"] + [m[0]], ["수조에 물을 담아요", "물체를 하나씩 물 위에 올려요", "뜨는 것을 골라요"]))
    for m in no:
        add(t, "물리", "뜨고 가라앉기", "다음 중 물에 가라앉는 물체는?", m[0], [x[0] for x in rng.sample(yes, 3)], f"{m[0]}은(는) 물에 가라앉아요.", "sink_rev",
            card(["물이 담긴 수조", m[0]], ["수조에 물을 담아요", "물체를 하나씩 물에 넣어요", "가라앉는 것을 골라요"]))
    yes = [m for m in pool if m[2] == "Y"]; no = [m for m in pool if m[2] == "N"]
    for m in yes:
        add(t, "물리", "자석", "다음 중 자석에 붙는 물체는?", m[0], [x[0] for x in rng.sample(no, 3)], f"{m[0]}은(는) 철로 되어 있어 자석에 붙어요.", "magnet_rev",
            card(["막대자석", m[0]], ["물체를 하나씩 놓아요", "자석을 가까이 대요", "붙는 것을 골라요"], "자석을 입에 넣지 않아요."))
    for m in no:
        if len(yes) >= 3:
            add(t, "물리", "자석", "다음 중 자석에 붙지 않는 물체는?", m[0], [x[0] for x in rng.sample(yes, 3)], f"{m[0]}은(는) 자석에 붙지 않아요.", "magnet_rev2",
                card(["막대자석", m[0]], ["물체를 하나씩 놓아요", "자석을 가까이 대요", "붙지 않는 것을 골라요"], "자석을 입에 넣지 않아요."))
    if t != "K":
        yes = [m for m in pool if m[3] == "Y"]; no = [m for m in pool if m[3] == "N"]
        for m in yes:
            add(t, "물리", "전기 통하는 물체", "다음 중 전기가 통하는 물체는?", m[0], [x[0] for x in rng.sample(no, 3)], f"{m[0]}은(는) 전기가 통해요.", "conduct_rev",
                card(["건전지", "전구", "전선", m[0]], ["회로를 만들어요", "물체를 중간에 끼워요", "불이 켜지는지 봐요"], "전선을 오래 연결해 두지 않아요."))
        for m in no:
            add(t, "물리", "전기 통하는 물체", "다음 중 전기가 통하지 않는 물체는?", m[0], [x[0] for x in rng.sample(yes, 3)], f"{m[0]}은(는) 전기가 통하지 않아요.", "conduct_rev2",
                card(["건전지", "전구", "전선", m[0]], ["회로를 만들어요", "물체를 중간에 끼워요", "불이 켜지지 않는 것을 골라요"], "전선을 오래 연결해 두지 않아요."))
        yes = [m for m in pool if m[5] == "Y"]; no = [m for m in pool if m[5] == "N"]
        for m in yes:
            add(t, "화학", "용해", "다음 중 물에 녹는 것은?", m[0], [x[0] for x in rng.sample(no, 3)], f"{m[0]}은(는) 물에 녹아요.", "dissolve_rev",
                card(["컵", "물", "숟가락", m[0]], ["컵에 물을 담아요", "하나씩 넣고 저어요", "녹는 것을 골라요"]))
        for m in no:
            add(t, "화학", "용해", "다음 중 물에 녹지 않는 것은?", m[0], [x[0] for x in rng.sample(yes, 3)], f"{m[0]}은(는) 물에 녹지 않아요.", "dissolve_rev2",
                card(["컵", "물", "숟가락", m[0]], ["컵에 물을 담아요", "하나씩 넣고 저어요", "녹지 않는 것을 골라요"]))

# ---------- 계절/날씨/천체 ----------
SEAS = ["봄", "여름", "가을", "겨울"]
for feat, s, tiers in rows(D.SEASON, 3):
    for t in tiers:
        add(t, "지구과학", "계절", f"{feat}은(는) 언제일까요?" if False else f"'{feat}'은 어느 계절일까요?", s, [x for x in SEAS if x != s], f"{s}에는 {feat.replace('계절','').strip()} 특징이 있어요.", "season")
WI = rows(D.WEATHER_ITEM, 2)
for w, item in WI:
    for t in "KE":
        add(t, "지구과학", "날씨", f"{w} 필요한 물건은 무엇일까요?", item, [i for ww, i in WI if ww != w], f"{w}에는 {josa(item,'이','가')} 필요해요.", "weather_item")
for w in sorted(set(x[0] for x in WI)):
    for t in "KE":
        for item in [i for ww, i in WI if ww == w]:
            add(t, "지구과학", "날씨", f"{josa(item,'은','는')} 어떤 날 쓰면 좋을까요?", w, [x for x in sorted(set(x[0] for x in WI)) if x != w], f"{josa(item,'은','는')} {w}에 쓰면 좋아요.", "weather_item_rev")
PL = rows(D.PLANET, 2)
for nm, feat in PL:
    for t in "EL":
        add(t, "지구과학", "태양계", f"'{feat.replace('이에요','').replace('요','')}'에 해당하는 행성은?" if False else f"다음 설명에 해당하는 행성은? {feat}", nm, [p for p, _ in PL if p != nm], f"{nm}: {feat}", "planet")
        add(t, "지구과학", "태양계", f"{josa(nm,'은','는')} 어떤 행성일까요?", feat, [f for p, f in PL if p != nm], f"{nm}: {feat}", "planet_fwd")

# ---------- 몸/영양/도구 ----------
BODYR = rows(D.BODY, 3)
for organ, fn, tiers in BODYR:
    for t in tiers:
        add(t, "생물", "우리 몸", f"{josa(organ,'은','는')} 우리 몸에서 어떤 일을 할까요?", fn, [f for o, f, tt in BODYR if o != organ and t in tt], f"{organ}: {fn}", "body_fn")
        add(t, "생물", "우리 몸", f"'{fn.replace('요','')}'. 이 일을 하는 기관은?" if False else f"다음 일을 하는 기관은? {fn}", organ, [o for o, f, tt in BODYR if o != organ and t in tt], f"{organ}: {fn}", "body_rev")
NU = rows(D.NUTRIENT, 2)
NUS = ["탄수화물", "단백질", "지방", "비타민"]
for fd, n in NU:
    for t in "EL":
        add(t, "생물", "영양소", f"{josa(fd,'에는','에는')} 특히 많이 들어 있는 영양소는?" if False else f"{fd}에 특히 많이 들어 있는 영양소는?", n, [x for x in NUS if x != n], f"{fd}에는 {n}이(가) 많아요.", "nutrient")
for n in NUS:
    for fd in [f for f, nn in NU if nn == n]:
        for t in "EL":
            add(t, "생물", "영양소", f"다음 중 {n}이(가) 많이 든 음식은?", fd, rng.sample([f for f, nn in NU if nn != n], 4), f"{fd}에는 {n}이(가) 많아요.", "nutrient_rev")
INS = rows(D.INSTRUMENT, 3)
for tool, what, tiers in INS:
    for t in tiers:
        add(t, "탐구·측정", "측정 도구", f"다음 중 {josa(tool,'으로','로')} 잴 수 있는 것은?", what, [w for _, w, tt in INS if w != what], f"{tool}: {josa(what,'을','를')} 재는 도구예요.", "instrument")
        add(t, "탐구·측정", "측정 도구", f"{josa(what,'을','를')} 재는 도구로 알맞은 것은?", tool, [x for x, _, tt in INS if x != tool], f"{what}은(는) {josa(tool,'으로','로')} 재요.", "instrument_rev")

# ---------- 한살이 ----------
for nm, steps, tiers in D.CYCLES:
    for t in tiers:
        order = " → ".join(steps)
        wr = []
        for _ in range(12):
            s = steps[:]
            i = rng.randrange(len(s) - 1)
            s[i], s[i + 1] = s[i + 1], s[i]
            wr.append(" → ".join(s))
        add(t, "생물", "한살이", f"{nm}의 한살이 순서가 맞는 것은?", order, wr, f"{nm}의 한살이: {order}", "cycle")

# ---------- 물건과 재료 ----------
for obj, mat, wrong, tiers in rows(D.OBJ_MATERIAL, 4):
    for t in tiers:
        add(t, "화학", "물질의 성질", f"{josa(obj,'을','를')} 만드는 데 가장 알맞은 재료는?", mat, wrong.split(","), f"{obj}에는 {josa(mat,'이','가')} 알맞아요.", "obj_material")
# ---------- 사는 곳 ----------
HB = rows(D.HABITAT, 3)
for nm, env, tiers in HB:
    for t in tiers:
        add(t, "생물", "생물과 환경", f"{josa(nm,'은','는')} 주로 어떤 곳에서 살까요?", env, [h for h in D.HABITAT_POOL if h != env], f"{josa(nm,'은','는')} {env}에서 살아요.", "habitat_env")
for env in D.HABITAT_POOL:
    for nm, e, tiers in HB:
        if e != env:
            continue
        for t in tiers:
            add(t, "생물", "생물과 환경", f"다음 중 {env}에서 사는 생물은?", nm, [x[0] for x in rng.sample([y for y in HB if y[1] != env and t in y[2]], 4)], f"{josa(nm,'은','는')} {env}에서 살아요.", "habitat_env_rev")
# ---------- 먹이 관계 ----------
for eater, food, w_eater, w_food, tiers in rows(D.EATS, 5):
    for t in tiers:
        add(t, "생물", "먹이 관계", f"{josa(eater,'은','는')} 무엇을 먹을까요?", food, w_food.split(","), f"{josa(eater,'은','는')} {josa(food,'을','를')} 먹어요.", "eats")
        add(t, "생물", "먹이 관계", f"{josa(food,'을','를')} 먹는 동물은?", eater, w_eater.split(","), f"{josa(eater,'은','는')} {josa(food,'을','를')} 먹어요.", "eaten_by")
# ---------- 물질의 상태 ----------
ST = rows(D.STATE, 3)
for nm, st, tiers in ST:
    for t in tiers:
        if t == "K":
            continue
        add(t, "화학", "물질의 상태", f"{josa(nm,'은','는')} 고체·액체·기체 중 무엇일까요?", st, [x for x in ["고체", "액체", "기체"] if x != st], f"{josa(nm,'은','는')} {st}예요.", "state", extra=1)
for lab in ["고체", "액체", "기체"]:
    for nm, st, tiers in ST:
        if st != lab:
            continue
        for t in tiers:
            add(t, "화학", "물질의 상태", f"다음 중 {lab}인 것은?", nm, [x[0] for x in rng.sample([y for y in ST if y[1] != lab and t in y[2]], 3)], f"{josa(nm,'은','는')} {lab}예요.", "state_rev")
# ---------- 상태 변화 용어 ----------
for ph, term, tiers in rows(D.CHANGE, 3):
    for t in tiers:
        add(t, "화학", "상태 변화", f"'{ph}'을 무엇이라고 할까요?", term, [x for x in D.CHANGE_POOL if x != term], f"{ph}: {term}.", "change_term")
# ---------- 에너지 전환 ----------
EN = rows(D.ENERGY, 3)
for tool, conv, tiers in EN:
    for t in tiers:
        add(t, "물리", "에너지 전환", f"{josa(tool,'은','는')} 에너지를 어떻게 바꿀까요?", conv, [c for tl, c, tt in EN if tl != tool], f"{josa(tool,'은','는')} {conv}.", "energy")
        add(t, "물리", "에너지 전환", f"'{conv.replace('요','')}'는(은) 어느 것일까요?" if False else f"다음 중 {conv.replace('바꿔요','바꾸는 것')}은?", tool, [tl for tl, c, tt in EN if tl != tool], f"{tool}: {conv}.", "energy_rev")
# ---------- 현상의 원인 ----------
for ph, cause, tiers in rows(D.CAUSE, 3):
    for t in tiers:
        add(t, "지구과학" if "달" in ph or "밀물" in ph or "낮과" in ph or "계절" in ph else "물리", "자연 현상", f"{ph}은 무엇일까요?", cause, [c for c in D.CAUSE_POOL if c != cause], f"{ph}: {cause}", "cause")
# ---------- 안전 ----------
OKS = rows(D.SAFE_OK, 2); BDS = rows(D.SAFE_BAD, 2)
for ok, tiers in OKS:
    for t in tiers:
        add(t, "탐구·측정", "실험 안전", "다음 중 안전하게 실험하는 행동은?", ok, [b for b, tt in BDS if t in tt], f"안전한 행동: {ok}.", "safe_ok")
for bd, tiers in BDS:
    for t in tiers:
        add(t, "탐구·측정", "실험 안전", "다음 중 위험하거나 해서는 안 되는 행동은?", bd, [o for o, tt in OKS if t in tt], f"해서는 안 되는 행동: {bd}.", "safe_bad")
# ---------- 유치부 세기 (덧셈·뺄셈) ----------
THINGS = [("사과", "개"), ("구슬", "개"), ("블록", "개"), ("풍선", "개"), ("공", "개"), ("꽃", "송이"), ("연필", "자루"), ("과자", "개"), ("별", "개"), ("나뭇잎", "장")]
_combos = [(o, a, b) for o in THINGS for a in range(1, 8) for b in range(1, 6)]
rng.shuffle(_combos)
_nadd = _nsub = 0
for (obj, cnt), a, b in _combos:
    if True:
        if True:
            if a + b <= 10 and _nadd < 40:
                _nadd += 1
                ans = a + b
                add("K", "탐구·측정", "세기", f"{obj}이(가) {a}{cnt} 있어요. {josa(str(b)+cnt,'을','를')} 더 놓으면 모두 몇 {cnt}일까요?".replace(f"{obj}이(가)", josa(obj,'이','가')), f"{ans}{cnt}", [f"{ans+d}{cnt}" for d in (-2, -1, 1, 2) if ans + d > 0], f"{josa(str(a),'과','와')} {josa(str(b),'을','를')} 더하면 {josa(str(ans),'이에요','예요')}.", "k_add")
            if a > b and _nsub < 40:
                _nsub += 1
                ans = a - b
                add("K", "탐구·측정", "세기", f"{obj}이(가) {a}{cnt} 있어요. {josa(str(b)+cnt,'을','를')} 가져가면 몇 {josa(cnt,'이','가')} 남을까요?".replace(f"{obj}이(가)", josa(obj,'이','가')), f"{ans}{cnt}", [f"{ans+d}{cnt}" for d in (-2, -1, 1, 2) if ans + d >= 0], f"{a}에서 {josa(str(b),'을','를')} 빼면 {josa(str(ans),'이에요','예요')}.", "k_sub")

# ---------- 과학 도구 ----------
TL = rows(D.TOOLS, 3)
for tool, use, tiers in TL:
    for t in tiers:
        add(t, "탐구·측정", "과학 도구", f"{josa(tool,'은','는')} 어디에 쓰는 도구일까요?", use, [u for tl, u, tt in TL if tl != tool and t in tt], f"{tool}: {use}.", "tool_use")
        add(t, "탐구·측정", "과학 도구", f"'{use}' 이 일에 쓰는 도구는?", tool, [tl for tl, u, tt in TL if tl != tool and t in tt and u != use], f"{tool}: {use}.", "tool_use_rev")
# ---------- 에너지원 ----------
ES = rows(D.ENERGY_SRC, 3)
for lab in sorted(set(x[1] for x in ES)):
    for nm, c, tiers in ES:
        if c != lab:
            continue
        for t in tiers:
            add(t, "물리", "에너지 자원", f"다음 중 '{lab}'인 것은?", nm, [x[0] for x in ES if x[1] != lab], f"{josa(nm,'은','는')} {lab}예요.", "energy_src")
for nm, c, tiers in ES:
    for t in tiers:
        add(t, "물리", "에너지 자원", f"{josa(nm,'은','는')} 어떤 에너지일까요?", c, [x for x in sorted(set(y[1] for y in ES)) if x != c], f"{josa(nm,'은','는')} {c}예요.", "energy_src_fwd", extra=1)
# ---------- 간단한 기계 ----------
for tool, p, tiers in rows(D.SIMPLE_MACHINE, 3):
    for t in tiers:
        add(t, "물리", "간단한 기계", f"{josa(tool,'은','는')} 어떤 원리를 이용한 도구일까요?" if "장치" not in tool else f"{tool}는 어떤 원리를 이용했을까요?", p, [x for x in D.SM_POOL if x != p], f"{tool}: {josa(p,'을','를')} 이용해요.", "machine", extra=1)
# ---------- 악기 ----------
for nm, kind, tiers in rows(D.INSTRUMENT_MUSIC, 3):
    for t in tiers:
        add(t, "물리", "악기와 소리", f"{josa(nm,'은','는')} 어떻게 소리를 내는 악기일까요?", kind, [k for k in D.IM_POOL if k != kind], f"{nm}: {kind}.", "music", extra=1)
# ---------- 광원 ----------
LI = rows(D.LIGHT, 3)
for nm, c, tiers in LI:
    for t in tiers:
        if c == D.LIGHT_Y:
            add(t, "물리", "빛과 광원", "다음 중 스스로 빛을 내는 물체는?", nm, [x[0] for x in LI if x[1] != D.LIGHT_Y], f"{josa(nm,'은','는')} 스스로 빛을 내는 광원이에요.", "light_src")
        else:
            add(t, "물리", "빛과 광원", "다음 중 스스로 빛을 내지 못하는 물체는?", nm, [x[0] for x in LI if x[1] == D.LIGHT_Y], f"{josa(nm,'은','는')} 스스로 빛을 내지 못해요.", "light_nosrc")
# ---------- 지구 ----------
for o in D.OCEAN:
    for t in "EL":
        add(t, "지구과학", "지구의 바다와 땅", "다음 중 5대양에 속하는 것은?", o, D.NOT_OCEAN, f"{josa(o,'은','는')} 5대양 중 하나예요.", "ocean")
for o in D.NOT_OCEAN:
    for t in "EL":
        add(t, "지구과학", "지구의 바다와 땅", "다음 중 5대양에 속하지 않는 것은?", o, D.OCEAN, f"{josa(o,'은','는')} 5대양이 아니에요.", "not_ocean")
for c in D.CONT:
    for t in "EL":
        add(t, "지구과학", "지구의 바다와 땅", "다음 중 대륙에 속하는 것은?", c, D.NOT_CONT, f"{josa(c,'은','는')} 대륙이에요.", "cont")
for c in D.NOT_CONT:
    for t in "EL":
        add(t, "지구과학", "지구의 바다와 땅", "다음 중 대륙이 아닌 것은?", c, D.CONT, f"{josa(c,'은','는')} 대륙이 아니에요.", "not_cont")
# ---------- 암석 ----------
RK = rows(D.ROCK, 2)
for nm, k in RK:
    add("L", "지구과학", "암석", f"{josa(nm,'은','는')} 어떤 암석일까요?", k, [x for x in ["화성암", "퇴적암", "변성암"] if x != k], f"{josa(nm,'은','는')} {k}이에요.", "rock", extra=1)
for k in ["화성암", "퇴적암", "변성암"]:
    for nm, kk in RK:
        if kk == k:
            add("L", "지구과학", "암석", f"다음 중 {k}인 것은?", nm, [x[0] for x in RK if x[1] != k], f"{josa(nm,'은','는')} {k}이에요.", "rock_rev")
# ---------- 움직이는 방법 ----------
MVR = rows(D.MOVE, 3)
for nm, how, tiers in MVR:
    for t in tiers:
        add(t, "생물", "동물의 움직임", f"{josa(nm,'은','는')} 어떻게 움직일까요?", how, [h for h in D.MV_POOL if h != how and not overlap(h, how)], f"{josa(nm,'은','는')} {how} 움직여요.", "move")
# ---------- 특징으로 동물/식물 찾기 ----------
for tr, an, tiers in rows(D.TRAIT, 3):
    for t in tiers:
        add(t, "생물", "동물의 특징", f"{josa(tr,'은','는')} 무엇일까요?", an, [x for x in D.TRAIT_POOL if x != an], f"{tr}: {an}.", "trait")
for tr, pl, tiers in rows(D.PLANT_TRAIT, 3):
    for t in tiers:
        add(t, "생물", "식물의 특징", f"{josa(tr,'은','는')} 무엇일까요?", pl, [x for x in D.PT_POOL if x != pl], f"{tr}: {pl}.", "plant_trait")

# ---------- 정답 위치 균형 + 저장 ----------
byk = {}
for it in OUT:
    byk.setdefault((it["grade"], it["subject"], len(it["choices"])), []).append(it)
for k, lst in byk.items():
    nch = len(lst[0]["choices"])
    order = []
    while len(order) < len(lst):
        b = list(range(nch)); rng.shuffle(b); order += b
    for it, p in zip(lst, order):
        c = it["choices"].pop()
        rest = it["choices"][:]; rng.shuffle(rest)
        it["choices"] = rest[:p] + [c] + rest[p:]
        it["answer"] = p
for it in OUT:
    assert len(set(it["choices"])) == len(it["choices"]), it
json.dump(OUT, open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "facts_questions.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
c = Counter(i["grade"] for i in OUT)
print(len(OUT), dict(c))
print(Counter((i["grade"], i["kind"]) for i in OUT).most_common(8))
print("card:", sum(i["format"] == "card" for i in OUT))
