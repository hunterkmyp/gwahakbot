#!/usr/bin/env python3
"""tools/dialogue_src/<id>.txt → data/dialogue.json (검사 포함).

원본 형식: '## 항목' 줄 아래에 대사 한 줄씩.
검사: 항목별 개수, 같은 캐릭터 안 중복, 길이, 말투(존댓말·합니다체 캐릭터의 반말 섞임).
사용: python3 -I build_dialogue.py <dialogue_src 폴더> <data/dialogue.json>
"""
import json, os, re, sys

CATS = {"greeting": 30, "correct": 30, "wrong": 30, "touch": 30, "visit": 30, "gift": 30,
        "stage_clear": 10, "review_start": 10, "reminder": 10}
ORDER = ["photy", "elec", "celly", "vault", "boyle", "luna", "clou", "pi", "force", "echo"]
POLITE = {"celly", "luna"}      # 존댓말
FORMAL = {"pi"}                 # 합니다체
MAX_LEN = 32                    # 말풍선 한 줄 기준(글자)
BANNED = ["사랑해", "콘센트는", "안 보고 싶어", "바보", "멍청"]  # 아이에게 쓰지 않을 말

# 검토 후 고친 대사 (원본 → 수정)
FIX = {
    "선물 고마워! 사랑해!": "선물 고마워! 너무 좋아!",
    "우와, 실험실 멋진데? 콘센트는 어디야?": "우와, 실험실 멋진데? 전구는 어디 있어?",
    "괜찮아요. 넌 반짝이는 탐험가예요.": "괜찮아요. 반짝이는 탐험가잖아요.",
    "흥, 나 안 보고 싶어? 와 줘!": "흥, 나 심심해! 같이 놀자!",
    "어머, 장난꾸러기.": "어머, 장난꾸러기네요.",
    "안녕하십니까. 오늘은 무엇을 재 볼까요?": "안녕하십니까. 오늘은 무엇을 재 보겠습니까?",
}


def ok_polite(line):
    s = re.sub(r"[\s.!?~…]+$", "", line)
    return bool(re.search(r"(요|죠|세요|까요|에요|예요|어머|후후|히|네|반짝|톡톡)$", s)) or len(s) <= 6


def ok_formal(line):
    s = re.sub(r"[\s.!?~…]+$", "", line)
    return bool(re.search(r"(니다|니까|십시오|시오|합시다|봅시다|갑시다|입니까|습니까|군요|시군요|기록|좋음|없음|인사함|후후|반갑습니다)$", s)) \
        or s.endswith("다") or "측정 결과" in s


def main(src, out):
    data = {"version": 2, "categories": CATS,
            "no_repeat": {"recent_keep": 10, "rule": "캐릭터·항목별로 최근 10개 번호를 저장하고 그 밖에서 무작위로 고른다. 다 쓰면 목록을 비운다. 진도와 함께 저장한다."},
            "characters": {}}
    problems, warns = [], []
    for cid in ORDER:
        cur, d = None, {}
        for raw in open(os.path.join(src, f"{cid}.txt"), encoding="utf-8"):
            line = raw.strip()
            if not line:
                continue
            if line.startswith("## "):
                cur = line[3:].strip(); d[cur] = []; continue
            line = FIX.get(line, line)
            d[cur].append(line)
        for cat, n in CATS.items():
            lines = d.get(cat, [])
            if len(lines) != n:
                problems.append(f"{cid}.{cat}: {len(lines)}줄 (필요 {n})")
            dup = {l for l in lines if lines.count(l) > 1}
            if dup:
                problems.append(f"{cid}.{cat}: 중복 {dup}")
            for l in lines:
                if len(l) > MAX_LEN:
                    warns.append(f"길이 {len(l)} {cid}.{cat}: {l}")
                if any(b in l for b in BANNED):
                    problems.append(f"금지어 {cid}.{cat}: {l}")
                if cid in POLITE and not ok_polite(l):
                    warns.append(f"말투 확인 {cid}.{cat}: {l}")
                if cid in FORMAL and not ok_formal(l):
                    warns.append(f"말투 확인 {cid}.{cat}: {l}")
        extra = set(d) - set(CATS)
        if extra:
            problems.append(f"{cid}: 모르는 항목 {extra}")
        data["characters"][cid] = {c: d.get(c, []) for c in CATS}
    json.dump(data, open(out, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    total = sum(len(v) for c in data["characters"].values() for v in c.values())
    print(f"대사 {total}줄 ({len(ORDER)}명 × {sum(CATS.values())}줄)")
    for w in warns:
        print("  주의:", w)
    for p in problems:
        print("  오류:", p)
    sys.exit(1 if problems else 0)


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
