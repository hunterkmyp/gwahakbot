#!/usr/bin/env python3
"""compact txt -> 과학봇 문항 JSON. 사용: python3 build_kids.py <grade> <prefix> <in.txt> <out.json> [seed]"""
import json, random, sys
from collections import Counter

SUBJ = {"물": ("물리", "phy"), "화": ("화학", "che"), "생": ("생물", "bio"), "지": ("지구과학", "ear"), "탐": ("탐구·측정", "inq")}

def main():
    grade, prefix, src, out = sys.argv[1:5]
    rng = random.Random(int(sys.argv[5]) if len(sys.argv) > 5 else 7)
    rows = [l.rstrip("\n") for l in open(src, encoding="utf-8") if l.strip() and not l.startswith("#")]
    items, errs, cnt = [], [], Counter()
    k3 = grade in ("유치부", "초등저")
    pos_wanted = []
    for ln, l in enumerate(rows, 1):
        f = [x.strip() for x in l.split("|")]
        f += [""] * (14 - len(f))
        s, unit, fmt, hand, q, ans, w1, w2, w3, ex, mat, steps, safe, area = f[:14]
        if s not in SUBJ: errs.append(f"{ln}: 과목 {s}"); continue
        wrong = [w for w in (w1, w2, w3) if w]
        need = 2 if k3 else 3
        if len(wrong) != need: errs.append(f"{ln}: 오답 {len(wrong)}개 ({q[:15]})"); continue
        ch = wrong + [ans]
        if len(set(ch)) != len(ch): errs.append(f"{ln}: 보기 중복"); continue
        if fmt == "card" and not (mat and steps and safe): errs.append(f"{ln}: card인데 준비물/방법/안전 누락"); continue
        import re as _re
        if fmt != "card" and not area and _re.fullmatch(r"[46]과\d\d|2슬\d\d-\d\d", safe or ""):
            area, safe = safe, ""
        sub, code = SUBJ[s]
        cnt[sub] += 1
        n = cnt[sub]
        it = {"id": f"{prefix}_{code}_{n:04d}", "grade": grade, "subject": sub, "unit": unit, "format": fmt,
              "hands_on": hand == "Y"}
        if fmt == "card":
            it["method"] = {"materials": [x for x in mat.split("/") if x], "steps": [x for x in steps.split("/") if x], "safety": safe}
        else:
            it["method"] = {"materials": [], "steps": [], "safety": ""}
        it.update({"question": q, "choices": ch, "answer": None, "explanation": ex,
                   "curriculum": "2022", "achievement_check": "pending", "fact_check": "claude_reviewed", "status": "draft"})
        if k3: it["read_aloud"] = True
        if area: it["area_hint"] = area
        items.append(it)
    # 정답 위치 균형(과목별로 0..n-1 블록 섞기)
    nch = 3 if k3 else 4
    bysub = {}
    for it in items: bysub.setdefault(it["subject"], []).append(it)
    for sub, lst in bysub.items():
        order = []
        while len(order) < len(lst):
            b = list(range(nch)); rng.shuffle(b); order += b
        for it, p in zip(lst, order):
            correct = it["choices"].pop()  # 마지막이 정답
            rest = it["choices"][:]; rng.shuffle(rest)
            it["choices"] = rest[:p] + [correct] + rest[p:]
            it["answer"] = p
    # 정답이 가장 긴 보기인 비율
    longest = sum(1 for it in items if len(it["choices"][it["answer"]]) > max(len(c) for i, c in enumerate(it["choices"]) if i != it["answer"]))
    ids = [i["id"] for i in items]
    qs = [i["question"] for i in items]
    if len(set(qs)) != len(qs): errs.append("질문 중복: " + str([q for q, c in Counter(qs).items() if c > 1][:3]))
    json.dump(items, open(out, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    pos = Counter(i["answer"] for i in items)
    print(f"{grade}: {len(items)}문항 | 과목별 {dict(cnt)} | 정답위치 {dict(sorted(pos.items()))} | 정답이 가장 긴 보기 {longest}/{len(items)} ({100*longest//max(1,len(items))}%) | 실험카드 {sum(1 for i in items if i['format']=='card')}")
    for e in errs: print("  !", e)
    sys.exit(1 if errs else 0)
main()
