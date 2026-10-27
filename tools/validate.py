#!/usr/bin/env python3
"""data 폴더 전체를 서로 맞는지 검사한다. 사용: python3 -I validate.py <data 폴더>"""
import json, os, re, sys, collections

def main(d):
    errs, info = [], []
    L = lambda f: json.load(open(os.path.join(d, f), encoding="utf-8"))
    cfg, chars, dia, cmap, reg = L("app_config.json"), L("characters.json"), L("dialogue.json"), L("curriculum_map.json"), L("id_registry.json")
    cids = [c["id"] for c in chars["characters"]]
    if len(cids) != 10 or len(set(cids)) != 10: errs.append("마스코트는 서로 다른 10명이어야 함")
    for c in chars["characters"]:
        for e, f in c["expressions"].items():
            if f != f"{c['id']}_{e}.webp": errs.append(f"표정 파일 이름 규칙 위반: {f}")
    if set(dia["characters"]) != set(cids): errs.append("대사 파일의 캐릭터 목록이 다름")
    for cid, cats in dia["characters"].items():
        for cat, n in dia["categories"].items():
            if len(cats.get(cat, [])) != n: errs.append(f"대사 수 {cid}.{cat}={len(cats.get(cat, []))}")
    all_ids = collections.Counter()
    for g in cfg["grades"]:
        q = L(g["file"])
        qs = q["questions"]
        placed = collections.Counter()
        for ch in q["chapters"]:
            if ch["mascot"] not in cids: errs.append(f"{ch['id']} 마스코트 없음 {ch['mascot']}")
            for st in ch["stages"]:
                if not st: errs.append(f"{ch['id']} 빈 스테이지")
                for i in st: placed[i] += 1
            for i in ch["practice"]: placed[i] += 1
        for i, x in qs.items():
            all_ids[i] += 1
            if placed[i] != 1: errs.append(f"{i}: 단원 배치 {placed[i]}번")
            ch = x["choices"]
            if not (3 <= len(ch) <= 4): errs.append(f"{i}: 보기 {len(ch)}개")
            if len(set(ch)) != len(ch): errs.append(f"{i}: 보기 중복")
            if not (0 <= x["answer"] < len(ch)): errs.append(f"{i}: 정답 번호")
            if x["adult_needed"] and not x["hands_on"]: errs.append(f"{i}: 손 실험이 아닌데 보호자 표시")
            if x["format"] == "card" and not (x.get("method", {}).get("steps") and x["method"].get("safety")): errs.append(f"{i}: 실험 카드 방법·안전 누락")
            if not x["explanation"]: errs.append(f"{i}: 해설 없음")
        for i in placed:
            if i not in qs: errs.append(f"{i}: 단원에는 있는데 문항이 없음")
        main_n = sum(len(s) for c in q["chapters"] for s in c["stages"])
        info.append(f"{g['name']}: 문항 {len(qs)} (본 경로 {main_n}, 연습 {len(qs)-main_n}), 단원 {len(q['chapters'])}, "
                    f"스테이지 {sum(len(c['stages']) for c in q['chapters'])}, 보호자 동반 {sum(x['adult_needed'] for x in qs.values())}")
    for g in cfg["grades"]:
        for i, x in L(g["file"])["questions"].items():
            if "same_as" in x and x["same_as"] not in all_ids: errs.append(f"{i}: same_as 대상 {x['same_as']} 없음")
    dup = [i for i, n in all_ids.items() if n > 1]
    if dup: errs.append(f"학년 사이 ID 중복 {dup[:5]}")
    if set(reg["ids"].values()) < set(all_ids): errs.append("등록부에 없는 ID가 있음")
    wr = cfg.get("weekly_ranking", {})
    if "xp" in cfg or cfg.get("rewards", {}).get("xp", {}).get("enabled"): errs.append("경험치(XP) 순위 설정이 남아 있음")
    if not wr.get("virtual_only"): errs.append("주간 순위는 가상 마스코트만 써야 함(virtual_only)")
    mem = wr.get("members", [])
    if sorted(m["id"] for m in mem) != sorted(cids * 2): errs.append("탐험대 가상 친구는 마스코트 10명을 각 2번씩 써야 함(20명)")
    if len({m["key"] for m in mem}) != len(mem): errs.append("탐험대 친구 key가 겹침")
    if len(wr.get("name_pool", [])) < len(mem): errs.append("탐험대 앞말 풀이 친구 수보다 적음")
    if cfg.get("real_ranking", {}).get("enabled"): errs.append("1단계에서는 실제 사람 순위를 켜면 안 됨")
    if not wr.get("disclaimer") or "가상" not in wr["disclaimer"]: errs.append("탐험대 안내 문구에 '가상' 표시가 없음")
    if wr.get("spread") and not (0.5 <= wr["spread"][0] <= wr["spread"][1] <= 1.5): errs.append("탐험대 흔들림 범위가 너무 큼")
    if len({m["base"] for m in mem}) != len(mem): errs.append("탐험대 기준 점수가 겹침")
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__))))
    import weekly_rank
    if weekly_rank.self_test(wr) is not True: errs.append("탐험대 순위 자체 시험 실패")
    try:
        saved = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "ranking_vectors.json"), encoding="utf-8"))["cases"]
        if saved != weekly_rank.vectors(wr): errs.append("ranking_vectors.json이 오래됨: weekly_rank.py --vectors로 다시 만들 것")
    except FileNotFoundError:
        errs.append("ranking_vectors.json 없음")
    for s in info: print(s)
    print("검사 결과:", "통과" if not errs else f"오류 {len(errs)}건")
    for e in errs[:50]: print("  -", e)
    sys.exit(1 if errs else 0)

if __name__ == "__main__":
    main(sys.argv[1])
