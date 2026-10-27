#!/usr/bin/env python3
"""과학봇 계산형 문항 생성기.
사용: python3 generate_questions.py [--seed 1] [--out generated_questions.json] [--report verification_report.txt]
정답은 템플릿의 answer 식(분수 연산, 오차 없음)으로 계산하고 inverse 식으로 거꾸로 검산한다.
"""
import argparse, itertools, json, random, sys
from collections import Counter
from fractions import Fraction

SAFE = {"__builtins__": {}, "min": min, "max": max, "abs": abs, "True": True, "False": False}
SUBJ_CODE = {"물리": "phy", "화학": "che", "생물": "bio", "지구과학": "ear", "탐구·측정": "inq"}


def fr(v):
    return Fraction(str(v))


def fmt(x):
    if isinstance(x, str):
        return x
    x = Fraction(x)
    if x.denominator == 1:
        return str(x.numerator)
    s = f"{float(x):.2f}".rstrip("0").rstrip(".")
    return s


def two_dec(x):
    return (Fraction(x) * 100).denominator == 1


def expand_params(params):
    """dict 값을 가진 파라미터는 name_key 형태로 펼친다."""
    names = list(params)
    for combo in itertools.product(*[params[n] for n in names]):
        env = {}
        for n, v in zip(names, combo):
            if isinstance(v, dict):
                for k, vv in v.items():
                    env[f"{n}_{k}"] = vv if isinstance(vv, str) else fr(vv)
            else:
                env[n] = fr(v)
        yield env


def ev(expr, env):
    return eval(expr, SAFE, dict(env))


def build(tpl, rng, serial_start):
    cands = []
    for env in expand_params(tpl["params"]):
        env = dict(env)
        for k, ex in tpl.get("derived", {}).items():
            env[k] = ev(ex, env)
        try:
            if not ev(tpl["constraint"], env):
                continue
            ans = ev(tpl["answer"], env)
        except ZeroDivisionError:
            continue
        if not two_dec(ans):
            continue
        lo, hi = tpl["answer_range"]
        if not (fr(lo) <= ans <= fr(hi)):
            continue
        cands.append((env, ans))
    rng.shuffle(cands)
    out, problems = [], []
    positions = []
    seen_q = set()
    for env, ans in cands:
        if len(out) >= tpl["count"]:
            break
        # 거꾸로 검산
        e2 = dict(env); e2["ans"] = ans
        if not ev(tpl["inverse"], e2):
            problems.append(f"inverse 실패 {env}")
            continue
        # 오답 후보
        pool = []
        for ex in tpl["distractors"]:
            try:
                pool.append(ev(ex, env))
            except ZeroDivisionError:
                pass
        pool += [ans * 2, ans / 2, ans * Fraction(3, 2), ans * Fraction(4, 5), ans * 10, ans / 10]
        ds = []
        for d in pool:
            if d > 0 and d != ans and two_dec(d) and d not in ds:
                ds.append(d)
            if len(ds) == 3:
                break
        if len(ds) < 3:
            problems.append(f"오답 부족 {env}")
            continue
        disp = {k: (fmt(v) if not isinstance(v, str) else v) for k, v in env.items()}
        unit = tpl["answer_unit"].format(**disp)
        disp["ans"] = fmt(ans)
        q = tpl["question"].format(**disp)
        if q in seen_q:
            continue
        seen_q.add(q)
        target = len(out) % 4 if len(out) < 4 else None
        out.append({"env": env, "ans": ans, "ds": ds, "unit": unit, "q": q,
                    "exp": tpl["explanation"].format(**disp)})
    # 정답 위치 균형: 4개씩 묶음마다 0~3을 한 번씩 섞어 배정
    order = []
    while len(order) < len(out):
        blk = [0, 1, 2, 3]; rng.shuffle(blk); order += blk
    items = []
    code = SUBJ_CODE[tpl["subject"]]
    for i, o in enumerate(out):
        pos = order[i]
        rest = o["ds"][:]; rng.shuffle(rest)
        vals = rest[:pos] + [o["ans"]] + rest[pos:]
        choices = [f"{fmt(v)} {o['unit']}" for v in vals]
        items.append({
            "id": f"gen_{code}_{tpl['id']}_{i+1:04d}",
            "grade": tpl["grade"], "subject": tpl["subject"], "unit": tpl["unit"],
            "format": "concept", "hands_on": False, "generated": True,
            "question": o["q"], "choices": choices, "answer": pos, "explanation": o["exp"],
            "curriculum": "2022", "achievement_check": "pending",
            "fact_check": "code_verified", "status": "draft"})
    return items, problems, len(cands)


def verify(items):
    """생성 결과를 다시 읽어 형식·중복·정답 위치를 점검한다."""
    errs = []
    for it in items:
        ch = it["choices"]
        if len(set(ch)) != len(ch):
            errs.append(f"{it['id']}: 보기 중복")
        if not (0 <= it["answer"] < len(ch)):
            errs.append(f"{it['id']}: 정답 위치 오류")
        if len(ch) != 4:
            errs.append(f"{it['id']}: 보기 수 {len(ch)}")
    ids = [it["id"] for it in items]
    if len(set(ids)) != len(ids):
        errs.append("ID 중복")
    qs = [it["question"] for it in items]
    if len(set(qs)) != len(qs):
        errs.append("문항 본문 중복")
    return errs


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--templates", default="question_templates.json")
    ap.add_argument("--seed", type=int, default=1)
    ap.add_argument("--out", default="generated_questions.json")
    ap.add_argument("--report", default="verification_report.txt")
    a = ap.parse_args()
    rng = random.Random(a.seed)
    tpls = json.load(open(a.templates, encoding="utf-8"))["templates"]
    allitems, lines, bad = [], [], 0
    for t in tpls:
        items, problems, ncand = build(t, rng, 0)
        pos = Counter(i["answer"] for i in items)
        bad += len(problems)
        lines.append(f"[{t['id']}] 후보 {ncand}개 중 {len(items)}문항 | 정답 위치 {dict(sorted(pos.items()))} | 검산 실패 {len(problems)}")
        lines += [f"   ! {p}" for p in problems[:3]]
        if len(items) < t["count"]:
            lines.append(f"   (참고: 가능한 조합이 {len(items)}개뿐이라 목표 {t['count']}개에 못 미침)")
        allitems += items
    errs = verify(allitems)
    pos_all = Counter(i["answer"] for i in allitems)
    lines.append("")
    lines.append(f"총 {len(allitems)}문항 | 전체 정답 위치 {dict(sorted(pos_all.items()))}")
    lines.append(f"형식 오류 {len(errs)}건, 검산 실패 {bad}건")
    lines += [f"   ! {e}" for e in errs[:10]]
    json.dump(allitems, open(a.out, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    open(a.report, "w", encoding="utf-8").write("\n".join(lines) + "\n")
    print("\n".join(lines))
    sys.exit(1 if (errs or bad) else 0)


if __name__ == "__main__":
    main()
