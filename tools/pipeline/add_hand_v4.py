#!/usr/bin/env python3
"""손 문항 추가분(extra/*.txt) → 문항은행 v3에 합쳐 question_bank_kids_v4.json 을 만든다.

줄 형식 (| 로 나눔, # 로 시작하는 줄은 무시):
  단원ID | 과목 | 세부단원 | 문제 | 정답;오답1;오답2[;오답3] | 해설
  카드(실험)는 끝에 | 준비물,준비물 | 단계/단계/단계 | 안전  을 더 붙인다.
정답은 항상 첫 번째로 적고, 이 도구가 보기 순서를 섞는다(같은 입력이면 같은 결과).
사용: python3 -I add_hand_v4.py <v3 은행.json> <extra 폴더> <curriculum_map.json> <출력 v4.json>
"""
import json, os, random, sys, glob, importlib.util

def k_units():
    here = os.path.dirname(os.path.abspath(__file__))
    spec = importlib.util.spec_from_file_location("mad", os.path.join(here, "..", "make_app_data.py"))
    m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m)
    return m.K_UNIT_MASCOT

def main(bank_path, extra_dir, cmap_path, out_path):
    KU = k_units()
    bank = json.load(open(bank_path, encoding="utf-8"))
    cmap = json.load(open(cmap_path, encoding="utf-8"))
    chap = {}
    for g in cmap["grades"]:
        for c in g["chapters"]:
            chap[c["id"]] = (g["grade"], g["code"], c["area"], c["title"], c["mascot"])
    area_full = {}
    for x in bank:
        if x["source"] == "hand":
            a = x["achievement_area"]
            area_full.setdefault((x["grade"], a.split()[0] if not a.startswith(("탐구", "생활", "누리")) else a[:2]), a)
    have = {(x["grade"], x["question"]) for x in bank}
    new, errs = [], []
    counters = {}
    for fn in sorted(glob.glob(os.path.join(extra_dir, "*.txt"))):
        for ln, line in enumerate(open(fn, encoding="utf-8"), 1):
            line = line.strip()
            if not line or line.startswith("#"):
                continue
            p = [s.strip() for s in line.split("|")]
            where = f"{os.path.basename(fn)}:{ln}"
            if len(p) not in (6, 9):
                errs.append(f"{where} 칸 수 {len(p)}"); continue
            cid, subj, unit, q, ch, ex = p[:6]
            if cid not in chap:
                errs.append(f"{where} 알 수 없는 단원 {cid}"); continue
            grade, gcode, area, title, mascot = chap[cid]
            if gcode == "K":
                lst = KU[mascot]
                if unit not in lst:
                    unit = next((u for u in lst if u in unit), lst[0])
            choices = [s.strip() for s in ch.split(";")]
            n = 3 if gcode in ("K", "P12") else 4
            if len(choices) != n or len(set(choices)) != n or "" in choices:
                errs.append(f"{where} 보기 {len(choices)}개/중복"); continue
            if (grade, q) in have:
                errs.append(f"{where} 이미 있는 문제"); continue
            have.add((grade, q))
            counters[gcode] = counters.get(gcode, 0) + 1
            rnd = random.Random(f"{gcode}{counters[gcode]}{q}")
            correct = choices[0]
            rnd.shuffle(choices)
            if gcode == "K":
                aa = "누리과정(자연탐구)"
            elif area in ("탐구", "생활"):
                aa = area_full[(grade, area)]
            else:
                aa = area_full[(grade, area)]
            x = {"id": f"kid_{gcode.lower()}_n{counters[gcode]:04d}", "grade": grade, "subject": subj, "unit": unit,
                 "format": "card" if len(p) == 9 else "concept", "hands_on": len(p) == 9,
                 "method": {"materials": [], "steps": [], "safety": ""}, "question": q, "choices": choices,
                 "answer": choices.index(correct), "explanation": ex, "curriculum": "2022",
                 "achievement_check": "nuri" if gcode == "K" else "area_matched_2022",
                 "fact_check": "claude_written_v4", "status": "draft", "read_aloud": gcode in ("K", "P12"),
                 "source": "hand", "grades": [grade], "achievement_area": aa}
            if len(p) == 9:
                mats = [s.strip() for s in p[6].split(",") if s.strip()]
                steps = [s.strip() for s in p[7].split("/") if s.strip()]
                if not mats or len(steps) < 2 or not p[8]:
                    errs.append(f"{where} 카드 정보 부족"); continue
                x["method"] = {"materials": mats, "steps": steps, "safety": p[8]}
            new.append(x)
    if errs:
        print("오류 %d건" % len(errs)); print("\n".join(errs[:60]))
    out = bank + new
    json.dump(out, open(out_path, "w", encoding="utf-8"), ensure_ascii=False, separators=(",", ":"))
    print("추가", len(new), "→ 총", len(out))

if __name__ == "__main__":
    main(*sys.argv[1:5])
