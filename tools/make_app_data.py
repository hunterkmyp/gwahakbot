#!/usr/bin/env python3
"""문항은행(question_bank_kids_v3.json) → 앱이 읽는 학년별 파일.

만드는 것
- data/questions/<학년코드>.json : 단원(챕터) → 스테이지(본 경로) + 연습 문제
- data/id_registry.json          : 문항 ID 고정 등록부 (한 번 준 ID는 바꾸지 않음)
- data/curriculum_map.json       : 학년·단원·마스코트 연결표

사용: python3 -I make_app_data.py <문항은행.json> <출력 data 폴더>
"""
import json, os, re, sys, collections

GRADES = [  # (이름, 코드, 스테이지 문항 수, 보기 수)
    ("유치부", "K", 5, 3),
    ("초등저", "P12", 5, 3),
    ("초등전", "E34", 8, 4),
    ("초등후", "E56", 8, 4),
]
MASCOTS = ["photy", "elec", "celly", "vault", "boyle", "luna", "clou", "pi", "force", "echo"]

# 영역 → 안내 마스코트
AREA_MASCOT = {
    # 초3~4
    "4과01": "force", "4과02": "celly", "4과03": "photy", "4과04": "celly", "4과05": "boyle", "4과06": "vault",
    "4과07": "echo", "4과08": "celly", "4과09": "elec", "4과10": "clou", "4과11": "vault", "4과12": "celly",
    "4과13": "luna", "4과14": "celly", "4과15": "boyle", "4과16": "clou",
    # 초5~6
    "6과01": "vault", "6과02": "photy", "6과03": "boyle", "6과04": "celly", "6과05": "boyle", "6과06": "clou",
    "6과07": "photy", "6과08": "force", "6과09": "boyle", "6과10": "force", "6과11": "photy", "6과12": "luna",
    "6과13": "luna", "6과14": "boyle", "6과15": "elec", "6과16": "pi",
    # 초1~2 (슬기로운 생활)
    "2슬01-01": "pi", "2슬01-02": "celly", "2슬01-04": "celly", "2슬02-04": "luna", "2슬03-01": "photy",
    "2슬03-02": "clou", "2슬03-03": "vault", "2슬03-04": "clou", "2슬04-01": "force", "2슬04-03": "pi", "2슬04-04": "pi",
    # 공통
    "탐구": "pi", "생활": "echo",
}
# 유치부: 단원 이름 → 마스코트 (없으면 과목 기본값)
K_UNIT_MASCOT = {  # 유치부 단원 → 마스코트 (단원 이름을 하나씩 직접 정함)
    "photy": ["그림자", "빛", "빛과 광원", "빛의 반사", "색", "색깔 섞기", "해와 온도", "식물", "식물의 구조", "식물의 특징", "풀", "한살이"],
    "echo": ["소리", "악기와 소리"],
    "elec": ["자석", "전기", "전기 안전"],
    "clou": ["구름", "날씨", "바람", "물", "물의 상태", "얼음", "계절", "자연 현상"],
    "luna": ["하늘", "해와 달", "지구"],
    "vault": ["돌", "흙", "땅", "바다"],
    "force": ["힘", "밀기", "굴러가는 공", "비탈길", "마찰", "움직임", "무게", "풍선", "공기"],
    "pi": ["측정", "측정 도구", "세기", "수 세기", "비교", "크기 비교", "분류", "순서", "기록", "관찰", "도구", "과학 도구", "실험 안전", "안전"],
    "boyle": ["녹는 것", "물과 섞기", "섞기", "물질", "물질의 상태", "물질의 성질", "딱딱한 것", "딱딱함", "뜨거움", "열", "젖는 것", "젖음",
              "뜨고 가라앉기", "비눗물", "비눗방울", "빵", "쌀", "요리"],
    "celly": ["동물", "동물의 몸", "동물의 사는 곳", "동물의 움직임", "동물의 특징", "먹이 관계", "생물과 환경", "몸", "우리 몸", "냄새", "맛"],
}
K_UNIT_INDEX = {u: m for m, us in K_UNIT_MASCOT.items() for u in us}
SUBJ_MASCOT = {"물리": "force", "화학": "boyle", "생물": "celly", "지구과학": "vault", "탐구·측정": "pi"}
K_CHAPTER_TITLE = {"photy": "빛과 식물", "echo": "소리 놀이", "elec": "자석과 전기", "clou": "물과 날씨",
                   "luna": "하늘과 우주", "vault": "돌과 흙", "force": "밀고 당기기", "pi": "재고 세고 나누기",
                   "boyle": "섞고 녹이기", "celly": "동물과 우리 몸"}

# 보호자와 함께 해야 하는 실험 (초3 이상은 낱말로 판단, 유치부·초등저 손 실험은 모두)
RISK = re.compile(r"칼|뜨거|끓|불|촛|초를|양초|성냥|라이터|가스|전기|콘센트|건전지|전지|토스터|다리미|냉동|유리|깨지|"
                  r"식초|세제|표백|약품|알코올|에탄올|드라이아이스|바늘|압정|못|이쑤시개|송곳|구멍|높은 곳|사다리|햇빛을 모|돋보기로")


def area_code(a):
    if not a:
        return "생활"
    if a.startswith("탐구"):
        return "탐구"
    if a.startswith("생활"):
        return "생활"
    if a.startswith("누리"):
        return "누리"
    return a.split()[0]


def area_title(a):
    if a.startswith("탐구"):
        return "탐구 실험실"
    if a.startswith("생활"):
        return "생활 속 과학"
    return a.split(" ", 1)[1] if " " in a else a


def k_mascot(x):
    if x["unit"] not in K_UNIT_INDEX:
        print(f"  ! 유치부 단원 '{x['unit']}'의 마스코트가 정해지지 않아 과목 기본값을 씀")
    return K_UNIT_INDEX.get(x["unit"], SUBJ_MASCOT.get(x["subject"], "pi"))


def adult_needed(x, gcode):
    if not x.get("hands_on"):
        return False
    if gcode in ("K", "P12"):
        return True
    m = x.get("method") or {}
    text = " ".join(m.get("materials", []) + m.get("steps", []) + [m.get("safety", "")])
    return bool(RISK.search(text)) or "어른" in text


def interleave(hand):
    """실험 카드와 개념 문항이 한 스테이지에 고루 섞이게 순서를 바꾼다(각각의 원래 순서는 유지)."""
    cards = [x for x in hand if x["format"] == "card"]
    others = [x for x in hand if x["format"] != "card"]
    out = []
    while cards or others:
        if cards and (not others or len(cards) / max(1, len(cards) + len(others)) >= 0.5 or len(out) % 2 == 0):
            out.append(cards.pop(0))
        else:
            out.append(others.pop(0))
    return out


def main(bank_path, out_dir):
    bank = json.load(open(bank_path, encoding="utf-8"))
    reg_path = os.path.join(out_dir, "id_registry.json")
    reg = json.load(open(reg_path, encoding="utf-8")) if os.path.exists(reg_path) else {"version": 1, "next": {}, "ids": {}}
    used = set(reg["ids"].values())
    os.makedirs(os.path.join(out_dir, "questions"), exist_ok=True)
    cmap = {"version": 1, "grades": []}
    report = []
    for gname, gcode, ssize, nch in GRADES:
        items = [x for x in bank if x["grade"] == gname]
        dropped = [x for x in items if len(x["choices"]) < 3]  # 보기 2개짜리는 찍어도 반은 맞으므로 쓰지 않는다
        items = [x for x in items if len(x["choices"]) >= 3]
        for x in dropped:
            print(f"  제외(보기 2개): {gname} {x['id']} {x['question']}")
        # ID 고정: 학년|질문 문장으로 찾고, 없으면 기존 ID를 쓰되 겹치면 새 번호
        for x in items:
            key = f"{gname}|{x['question']}"
            if key in reg["ids"]:
                x["_id"] = reg["ids"][key]
                continue
            nid = x["id"]
            if nid in used:
                n = reg["next"].get(gcode, 1)
                while f"{gcode.lower()}_{n:05d}" in used:
                    n += 1
                nid = f"{gcode.lower()}_{n:05d}"
                reg["next"][gcode] = n + 1
            reg["ids"][key] = nid
            used.add(nid)
            x["_id"] = nid
        # 단원 묶기
        groups = collections.OrderedDict()
        if gcode == "K":
            for m in MASCOTS:
                groups[m] = []
            for x in items:
                groups[k_mascot(x)].append(x)
            chapter_defs = [(m, K_CHAPTER_TITLE[m], m, "누리과정(자연탐구)") for m in MASCOTS if groups[m]]
        else:
            for x in items:
                groups.setdefault(area_code(x["achievement_area"]), []).append(x)
            codes = sorted([c for c in groups if c not in ("탐구", "생활")])
            chapter_defs = []
            for c in codes:
                t = area_title(next(x["achievement_area"] for x in groups[c]))
                chapter_defs.append((c, t, AREA_MASCOT[c], c))
            # 탐구·생활은 사이사이에 끼워 넣는다(3단원마다 한 번)
            extra = [c for c in ("탐구", "생활") if c in groups]
            merged = []
            for i, d in enumerate(chapter_defs, 1):
                merged.append(d)
                if i % 3 == 0 and extra:
                    c = extra.pop(0)
                    merged.append((c, "탐구 실험실" if c == "탐구" else "생활 속 과학", AREA_MASCOT[c], c))
            for c in extra:
                merged.append((c, "탐구 실험실" if c == "탐구" else "생활 속 과학", AREA_MASCOT[c], c))
            chapter_defs = merged
        chapters, qout = [], {}
        for i, (key, title, mascot, area) in enumerate(chapter_defs, 1):
            cid = f"{gcode}_c{i:02d}"
            g = groups[key]
            hand = interleave([x for x in g if x["source"] == "hand"])
            practice = [x for x in g if x["source"] != "hand"]
            # 손 문항이 너무 적은 단원은 사실표 문항으로 본 경로를 채운다(최소 1스테이지)
            while len(hand) < ssize and practice:
                hand.append(practice.pop(0))
            # 스테이지 수를 정하고(올림), 문항을 고르게 나눈다. 어떤 스테이지도 ssize를 넘지 않는다.
            n_st = -(-len(hand) // ssize) if hand else 0
            stages, pos = [], 0
            if n_st:
                base_n, extra_n = divmod(len(hand), n_st)
                for k in range(n_st):
                    size = base_n + (1 if k < extra_n else 0)
                    stages.append([x["_id"] for x in hand[pos:pos + size]]); pos += size
            chapters.append({"id": cid, "title": title, "area": area, "mascot": mascot,
                             "stages": stages, "practice": [x["_id"] for x in practice]})
            for x in g:
                q = {"id": x["_id"], "chapter": cid, "subject": x["subject"], "unit": x["unit"], "format": x["format"],
                     "hands_on": bool(x.get("hands_on")), "adult_needed": adult_needed(x, gcode),
                     "read_aloud": gcode in ("K", "P12"),
                     "question": x["question"], "choices": x["choices"], "answer": x["answer"],
                     "explanation": x["explanation"], "kind": {"hand": "main", "fact_table": "fact", "template": "calc"}[x["source"]]}
                if x["format"] == "card":
                    q["method"] = x["method"]
                if x.get("derived_from"):
                    q["same_as"] = x["derived_from"]  # 초3~4에 있는 같은 질문(4지선다판)의 ID
                if x.get("achievement_note"):
                    q["review_note"] = x["achievement_note"]
                assert len(q["choices"]) in (3, 4) and 0 <= q["answer"] < len(q["choices"]), q["id"]
                qout[q["id"]] = q
        data = {"version": 1, "grade": gname, "grade_code": gcode, "stage_size": ssize, "choices": nch,
                "chapters": chapters, "questions": qout}
        json.dump(data, open(os.path.join(out_dir, "questions", f"{gcode}.json"), "w", encoding="utf-8"),
                  ensure_ascii=False, separators=(",", ":"))
        cmap["grades"].append({"grade": gname, "code": gcode, "stage_size": ssize, "file": f"questions/{gcode}.json",
                               "chapters": [{k: c[k] for k in ("id", "title", "area", "mascot")} | {"stages": len(c["stages"]), "practice": len(c["practice"])} for c in chapters]})
        nst = sum(len(c["stages"]) for c in chapters)
        report.append((gname, len(items), len(chapters), nst, sum(len(c["practice"]) for c in chapters),
                       sum(q["adult_needed"] for q in qout.values())))
    json.dump(reg, open(reg_path, "w", encoding="utf-8"), ensure_ascii=False, indent=0)
    json.dump(cmap, open(os.path.join(out_dir, "curriculum_map.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print("학년 | 문항 | 단원 | 본 경로 스테이지 | 연습 문제 | 보호자 동반 실험")
    for r in report:
        print(" | ".join(map(str, r)))


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
