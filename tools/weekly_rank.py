#!/usr/bin/env python3
"""이번 주 탐험대 순위 계산.

가상 친구 20명(마스코트 10명을 두 번씩, 이름 앞말은 다르게)과 아이 본인을 한 줄로 세운다.
서버·계정·연락처가 없고, 아이를 알아볼 값을 저장하지 않는다.
같은 입력이면 항상 같은 결과가 나온다.

사용 (저장소 최상위 폴더에서):
  python3 -I tools/weekly_rank.py --vectors tools/ranking_vectors.json   # 시험 값 다시 만들기
  python3 -I tools/weekly_rank.py --test                                 # 자체 시험
"""
import datetime, json, sys
from zoneinfo import ZoneInfo

SEOUL = ZoneInfo("Asia/Seoul")


def fnv1a(text):
    """FNV-1a 32비트 해시. 언어와 상관없이 같은 값이 나오도록 직접 구현했다(Kotlin에도 같은 식)."""
    h = 0x811C9DC5
    for b in text.encode("utf-8"):
        h = ((h ^ b) * 0x01000193) & 0xFFFFFFFF
    return h


def week_start(when):
    """서울 시간 기준으로 그 날이 속한 주의 월요일(YYYY-MM-DD)."""
    local = when.astimezone(SEOUL)
    monday = local.date() - datetime.timedelta(days=local.weekday())
    return monday.isoformat()


def friend_names(seed, cfg):
    """가상 친구 이름표. 앞말은 기기마다 한 번 뽑은 seed로 섞어서, 같은 기기에서는 항상 같은 이름이다.

    앞말이 겹치지 않게 앞에서부터 쓴다. 예: '꿈을 꾸는' + '볼트' → '꿈을 꾸는 볼트'.
    """
    pool = sorted(cfg["name_pool"], key=lambda p: (fnv1a(f"{seed}|{p}"), p))
    names = {}
    for i, m in enumerate(cfg["members"]):
        names[m["key"]] = f"{pool[i]} {m['name_ko']}"
    return names


def virtual_score(member, week, spread):
    """가상 친구의 이번 주 점수. 기준값(base)에 주마다 다른 흔들림(spread 범위)을 준다."""
    u = (fnv1a(f"{week}|{member['key']}") % 1000) / 999.0
    lo, hi = spread
    return round(member["base"] * (lo + (hi - lo) * u))


def rank(my_score, week, cfg):
    """아이 점수를 넣으면 전체 순서와 아이의 등수를 돌려준다.

    같은 점수면 아이가 앞에 선다(격려 목적). 아이 점수가 0이면 등수를 보여 주지 않는다.
    """
    members = [{"key": m["key"], "id": m["id"], "virtual": True,
                "score": virtual_score(m, week, cfg["spread"])} for m in cfg["members"]]
    rows = members + [{"key": "me", "id": "me", "virtual": False, "score": my_score}]
    # 점수 높은 순, 같으면 아이(virtual False)가 먼저, 그다음 key 순
    rows.sort(key=lambda r: (-r["score"], r["virtual"], r["key"]))
    if my_score <= 0:
        return {"week": week, "rows": rows, "place": None, "gap_to_above": None}
    place = next(i for i, r in enumerate(rows) if not r["virtual"]) + 1
    above = rows[place - 2] if place > 1 else None
    gap = above["score"] - my_score if above else 0
    return {"week": week, "rows": rows, "place": place, "gap_to_above": gap}


def load_cfg(path="data/app_config.json"):
    return json.load(open(path, encoding="utf-8"))["weekly_ranking"]


def vectors(cfg):
    """Kotlin 시험에도 쓰는 기준 값. 주와 아이 점수를 바꿔 가며 기대 결과를 적는다."""
    out = []
    for week in ["2026-10-19", "2026-10-26"]:
        for my in [0, 1, 40, 60, 110, 200]:
            r = rank(my, week, cfg)
            out.append({"week": week, "my_score": my,
                        "expected": {"place": r["place"], "gap_to_above": r["gap_to_above"],
                                     "order": [[x["key"], x["score"]] for x in r["rows"]]}})
    return out


def self_test(cfg):
    fails = []

    def check(name, ok):
        if not ok:
            fails.append(name)

    # 주 경계: 일요일 23:59 서울 → 지난주, 월요일 00:00 서울 → 새 주
    check("일요일 밤은 지난주", week_start(datetime.datetime(2026, 10, 25, 23, 59, tzinfo=SEOUL)) == "2026-10-19")
    check("월요일 0시는 새 주", week_start(datetime.datetime(2026, 10, 26, 0, 0, tzinfo=SEOUL)) == "2026-10-26")
    # UTC로 들어와도 서울 기준 (2026-10-25 15:00 UTC = 10-26 00:00 서울)
    check("UTC 입력도 서울 기준", week_start(datetime.datetime(2026, 10, 25, 15, 0, tzinfo=datetime.timezone.utc)) == "2026-10-26")
    # 결정성
    check("같은 입력 같은 결과", rank(60, "2026-10-19", cfg) == rank(60, "2026-10-19", cfg))
    # 흔들림 범위
    lo, hi = cfg["spread"]
    for m in cfg["members"]:
        for w in ["2026-10-19", "2026-10-26", "2027-01-04"]:
            s = virtual_score(m, w, cfg["spread"])
            check(f"흔들림 범위 {m['key']} {w}", m["base"] * lo - 1 <= s <= m["base"] * hi + 1)
    # 0점은 등수 없음
    check("0점은 등수 없음", rank(0, "2026-10-19", cfg)["place"] is None)
    # 같은 점수면 아이가 앞
    tie_score = rank(0, "2026-10-19", cfg)["rows"][0]["score"]
    r2 = rank(tie_score, "2026-10-19", cfg)
    check("같은 점수면 아이가 앞", r2["rows"][0]["key"] == "me" and r2["place"] == 1)
    check("1등이면 간격 0", r2["gap_to_above"] == 0)
    # 등수와 간격
    r3 = rank(40, "2026-10-19", cfg)
    if r3["place"] and r3["place"] > 1:
        above = r3["rows"][r3["place"] - 2]["score"]
        check("간격 계산", above - 40 == r3["gap_to_above"])
    # 이름표: 20명 모두 다르고, 마스코트 이름으로 끝나고, 같은 seed면 같음
    names = friend_names("test-seed", cfg)
    check("가상 친구 이름 20개가 모두 다름", len(set(names.values())) == len(cfg["members"]))
    check("이름은 마스코트 이름으로 끝남", all(n.endswith(m["name_ko"]) for n, m in zip(names.values(), cfg["members"])))
    check("같은 seed는 같은 이름", friend_names("test-seed", cfg) == names)
    check("앞말 풀이 친구 수보다 많음", len(cfg["name_pool"]) >= len(cfg["members"]))

    if fails:
        print("자체 시험 실패:", fails)
        return False
    print("자체 시험 통과 (주 경계, 결정성, 흔들림, 0점, 동점, 간격, 이름표)")
    return True


def main(argv):
    cfg = load_cfg()
    if "--vectors" in argv:
        path = argv[argv.index("--vectors") + 1]
        json.dump({"note": "Kotlin 시험과 같은 기준 값. tools/weekly_rank.py로 만들었음.",
                   "cases": vectors(cfg)}, open(path, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
        print("시험 값 저장:", path)
        return 0
    if "--test" in argv:
        return 0 if self_test(cfg) else 1
    print("사용: --vectors <파일> 또는 --test")
    return 2


if __name__ == "__main__":
    sys.exit(main(sys.argv))
