#!/usr/bin/env python3
"""번역 도구 (클로드가 코딩 / 제미나이가 번역 / 클로드가 검수).

사용 (저장소 루트에서):
  python tools/i18n/i18n_tool.py batches  <set> [size]   # _sheets/tr/<set>.src.tsv -> 번역 묶음(입력) 파일
  python tools/i18n/i18n_tool.py check    <batch_in> <batch_out>   # 제미나이가 돌려준 번역 검수
  python tools/i18n/i18n_tool.py accept   <batch_in> <batch_out>   # 검수 통과한 줄만 data/en/dict/<set>.json 에 합침
  python tools/i18n/i18n_tool.py status                  # 세트별 번역 진행률

파일 형식: 한 줄 = "번호<TAB>문장". 줄바꿈은 \\n, 탭은 \\t, 역슬래시는 \\\\ 로 적혀 있다(그대로 유지).
사전 파일: data/en/dict/<set>.json = {"한글 원문": "English"}  (앱의 L.t 가 읽는 모양)
"""
import sys, os, re, json, io, glob

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8")
ROOT = os.getcwd()
TR = os.path.join(ROOT, "_sheets", "tr")
BATCH = os.path.join(ROOT, "_sheets", "tr", "batches")
DICT = os.path.join(ROOT, "data", "en", "dict")
HANGUL = re.compile(r"[가-힣]")
# 번역해도 그대로 남아야 하는 조각: {0} {1} ${x} %s %d 줄바꿈 이모지
TOKEN = re.compile(r"\{\d+\}|\$\{[^}]*\}|\$[A-Za-z_]\w*|%\d*\$?[sdf]|\\n|\\t|[\U0001F000-\U0001FAFF☀-➿⬀-⯿]️?")
GLOSSARY = os.path.join(ROOT, "tools", "i18n", "glossary.tsv")


def unesc(s):
    return s.replace("\\n", "\n").replace("\\t", "\t").replace("\\\\", "\\")


def read_tsv(path):
    rows = {}
    with open(path, encoding="utf-8-sig") as f:
        for ln, line in enumerate(f, 1):
            line = line.rstrip("\r\n")
            if not line.strip():
                continue
            if "\t" not in line:
                rows[("bad", ln)] = line
                continue
            k, v = line.split("\t", 1)
            rows[k.strip()] = v
    return rows


def load_glossary():
    g = []
    if os.path.exists(GLOSSARY):
        for line in open(GLOSSARY, encoding="utf-8"):
            if line.startswith("#") or "\t" not in line:
                continue
            ko, en = line.rstrip("\n").split("\t")[:2]
            g.append((ko, en))
    return g


def cmd_batches(name, size=400):
    src = os.path.join(TR, name + ".src.tsv")
    rows = [l.rstrip("\n") for l in open(src, encoding="utf-8") if l.strip()]
    done = set()
    dp = os.path.join(DICT, name + ".json")
    if os.path.exists(dp):
        done = set(json.load(open(dp, encoding="utf-8")).keys())
    todo = [r for r in rows if unesc(r.split("\t", 1)[1]) not in done]
    os.makedirs(BATCH, exist_ok=True)
    n = 0
    for p in range(0, len(todo), size):
        n += 1
        out = os.path.join(BATCH, "%s_%03d.in.tsv" % (name, n))
        with open(out, "w", encoding="utf-8", newline="\n") as w:
            w.write("\n".join(todo[p:p + size]) + "\n")
    print("%s: %d줄 중 번역할 것 %d줄 -> 묶음 %d개 (%s)" % (name, len(rows), len(todo), n, BATCH))


def check_rows(inrows, outrows):
    good, bad = {}, []
    for k, v in outrows.items():
        if isinstance(k, tuple):
            bad.append((str(k[1]), "탭 구분이 없는 줄: " + v[:40]))
    gl = load_glossary()
    for k, ko in inrows.items():
        if isinstance(k, tuple):
            continue
        if k not in outrows:
            bad.append((k, "번역 줄이 없음"))
            continue
        en = outrows[k].strip()
        if not en:
            bad.append((k, "빈 번역"))
            continue
        if HANGUL.search(en):
            bad.append((k, "한글이 남아 있음"))
            continue
        kt, et = sorted(TOKEN.findall(ko)), sorted(TOKEN.findall(en))
        if kt != et:
            bad.append((k, "자리표시/이모지/줄바꿈 불일치 %s -> %s" % (kt, et)))
            continue
        if len(unesc(ko)) >= 6 and len(en) > 4 * len(ko) + 40:
            bad.append((k, "번역이 지나치게 김 (%d/%d)" % (len(en), len(ko))))
            continue
        if len(ko) >= 12 and len(en) < 0.25 * len(ko):
            bad.append((k, "번역이 지나치게 짧음 (문장 누락 의심)"))
            continue
        miss = [(a, b) for a, b in gl if a in ko and b.lower() not in en.lower()]
        if miss:
            bad.append((k, "용어집 불일치: " + ", ".join("%s→%s" % m for m in miss[:3])))
            continue
        good[k] = en
    for k in outrows:
        if not isinstance(k, tuple) and k not in inrows:
            bad.append((k, "입력에 없는 번호"))
    return good, bad


def cmd_check(inp, outp, accept=False):
    inrows, outrows = read_tsv(inp), read_tsv(outp)
    good, bad = check_rows(inrows, outrows)
    name = re.sub(r"_\d+\.in\.tsv$", "", os.path.basename(inp))
    print("입력 %d줄 / 통과 %d / 문제 %d" % (len([k for k in inrows if not isinstance(k, tuple)]), len(good), len(bad)))
    if bad:
        base = re.sub(r"\.out\.tsv$|\.tsv$", "", outp)
        redo, rep = base + ".redo.tsv", base + ".report.txt"
        with open(redo, "w", encoding="utf-8", newline="\n") as w:
            for k, why in bad:
                if k in inrows:
                    w.write("%s\t%s\n" % (k, inrows[k]))
        with open(rep, "w", encoding="utf-8", newline="\n") as w:
            for k, why in bad:
                w.write("%s\t%s\n" % (k, why))
        print("다시 번역할 줄:", redo)
        print("문제 목록:", rep)
        for k, why in bad[:15]:
            print("  ", k, why)
    if accept:
        os.makedirs(DICT, exist_ok=True)
        dp = os.path.join(DICT, name + ".json")
        d = json.load(open(dp, encoding="utf-8")) if os.path.exists(dp) else {}
        for k, en in good.items():
            d[unesc(inrows[k])] = unesc(en)
        with open(dp, "w", encoding="utf-8", newline="\n") as w:
            json.dump(d, w, ensure_ascii=False, indent=0)
        print("사전에 %d문장 추가 -> %s (총 %d)" % (len(good), dp, len(d)))


def cmd_status():
    tot = done = 0
    for src in sorted(glob.glob(os.path.join(TR, "*.src.tsv"))):
        name = os.path.basename(src)[:-8]
        n = sum(1 for l in open(src, encoding="utf-8") if l.strip())
        dp = os.path.join(DICT, name + ".json")
        d = len(json.load(open(dp, encoding="utf-8"))) if os.path.exists(dp) else 0
        tot += n
        done += min(d, n)
        print("%-12s %6d / %6d  %5.1f%%" % (name, d, n, 100.0 * d / max(n, 1)))
    print("합계 %d / %d  %.1f%%" % (done, tot, 100.0 * done / max(tot, 1)))


if __name__ == "__main__":
    a = sys.argv[1:]
    if not a:
        print(__doc__)
    elif a[0] == "batches":
        cmd_batches(a[1], int(a[2]) if len(a) > 2 else 400)
    elif a[0] == "check":
        cmd_check(a[1], a[2])
    elif a[0] == "accept":
        cmd_check(a[1], a[2], accept=True)
    elif a[0] == "status":
        cmd_status()
    else:
        print(__doc__)
