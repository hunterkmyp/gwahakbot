"""한글 마스터 추출 + 번역 누락 검사.

  python tools/i18n/master.py extract          # _sheets/tr/<세트>.src.tsv 를 다시 만든다(코드 한글 + 데이터 한글 전부)
  python tools/i18n/master.py coverage [lang]  # 세트별 번역률 표. 100%가 아니면 종료코드 1
  python tools/i18n/master.py concat           # 문장을 이어 붙인 코드(번역이 잘리는 곳) 목록
저장소 루트에서 실행한다.
"""
import json, re, glob, io, sys, os
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8")
KO = re.compile(r"[\uac00-\ud7a3]")
A = "app/src/main/assets/"
def rd(p): return open(p, encoding="utf-8-sig").read()

def strings(o, keep, path=""):
    if isinstance(o, dict):
        for k, v in o.items(): yield from strings(v, keep, path + "." + k)
    elif isinstance(o, list):
        for v in o: yield from strings(v, keep, path + "[]")
    elif isinstance(o, str) and KO.search(o) and keep(path): yield o

DATA = {
 "dialogue": ("data/dialogue.json", lambda p: p.startswith(".characters.")),
 "spacequiz": (A + "space_quiz.json", lambda p: True),
 "qitems": (A + "question_items.json", lambda p: True),
 "chars": ("data/characters.json", lambda p: re.search(r"name_ko|field|summary|sample|traits|subject|title", p) is not None),
 "config": ("data/app_config.json", lambda p: True),
 "curr": ("data/curriculum_map.json", lambda p: True),
 "photos": ("data/en/real_photos.json", lambda p: re.search(r"name|cat|lines|caption|g1|g2|sup", p) is not None),
}
for g in ["K", "P12", "E34", "E56"]: DATA["q_" + g] = ("data/questions/%s.json" % g, lambda p: not re.search(r"review_note", p))
for g in ["M13", "H1", "H23", "AD"]: DATA["q_" + g] = (A + "data/questions/%s.json" % g, lambda p: not re.search(r"review_note", p))
for d in ["animal", "insect", "plant", "mineral", "nature"]: DATA["dex_" + d] = ("data/dex/%s.json" % d, lambda p: not re.search(r"author|license", p))

LIT = re.compile(r'"((?:[^"\\\n]|\\.)*)"')
SKIP_LINE = re.compile(r'\b(Log\.[a-z]|println|throw |error\(|require\(|check\(|assert)')
PARTICLES = {"이", "가", "과", "와", "은", "는", "을", "를"}
SKIP_FILE = ("L.kt", "ToolIcons.kt")
# 따옴표가 중첩된 템플릿(${if (x) "가" else "나"})이나 정규식 조각은 한 글자열로 못 뽑는다. 따로 모아 코드를 고친다.
BROKEN = re.compile(r"\$\{[^}]*$|^[)}\]]|\}\}|s\*|\\\\d|\(d\+\)|^gwahakbot_|\(\?:")
NESTED = []
ESC = {"n": "\n", "t": "\t", '"': '"', "\\": "\\", "$": "$", "'": "'"}
def unesc(s):
    s = re.sub(r"\\u([0-9a-fA-F]{4})", lambda m: chr(int(m.group(1), 16)), s)
    return re.sub(r"\\(.)", lambda m: ESC.get(m.group(1), m.group(1)), s)
def norm(s):
    k = [0]
    def rep(m):
        r = "{%d}" % k[0]; k[0] += 1; return r
    return re.sub(r"\$\{[^}]*\}|\$[A-Za-z_]\w*", rep, s)

def kotlin_literals():
    """(파일, 줄, 정규화된 원문) 목록. 주석·로그·테스트·정규식 제외. 중첩 따옴표 글자도 정확히 뽑는다."""
    import ktparse
    out = []
    for f in glob.glob("app/src/main/java/**/*.kt", recursive=True):
        if os.path.basename(f) in SKIP_FILE: continue
        text = open(f, encoding="utf-8-sig").read(); lines = text.split("\n")
        for ln, tpl in ktparse.parse(text):
            if not KO.search(tpl): continue
            if SKIP_LINE.search(lines[ln - 1]): continue
            s = unesc(tpl)
            k = [0]
            def rep(m):
                r = "{%d}" % k[0]; k[0] += 1; return r
            s = re.sub("\x00", rep, s)
            if s in PARTICLES or s.startswith("gwahakbot_") or re.search(r"\\[sd]|\(\?:", s): continue
            out.append((f.replace("\\", "/"), ln, s))
    return out

def sets():
    res = {}
    for name, (f, keep) in DATA.items():
        data = json.loads(rd(f)); seen = {}
        for s in strings(data, keep): seen.setdefault(s, len(seen))
        if name == "qitems":
            for k in data.get("info", {}).keys(): seen.setdefault(k, len(seen))
        res[name] = list(seen)
    # dex_extra = 도감 서식지·분포(assets/data/dex/extra.tsv 넷째 칸)
    ex = {}
    for l in open(A + "data/dex/extra.tsv", encoding="utf-8-sig"):
        c = l.rstrip("\r\n").split("\t")
        if len(c) >= 4 and KO.search(c[3]): ex.setdefault(c[3].strip(), 1)
    res["dex_extra"] = list(ex)
    # ui1 = 1차로 모은 코드 속 글자(data/en/ui_strings.json 의 원문 목록, 고정). ui2/spacecode = 그 뒤에 새로 발견된 코드 글자.
    ui1 = list(json.loads(rd("data/en/ui_strings.json")).keys())
    res["ui1"] = ui1; have = set(ui1)
    ui, space = {}, {}
    for f, i, s in kotlin_literals():
        if s in have: continue
        (space if "/space/" in f else ui).setdefault(s, 1)
    res["ui2"] = list(ui); res["spacecode"] = list(space)
    return res

def nested():
    kotlin_literals()
    for f, i, l in NESTED: print("%s:%d: %s" % (f.split("/java/")[-1], i, l))
    print("손으로 고칠 곳", len(NESTED))

def esc(s): return s.replace("\\", "\\\\").replace("\n", "\\n").replace("\t", "\\t")

def extract():
    os.makedirs("_sheets/tr", exist_ok=True)
    for name, lines in sets().items():
        # ui2 는 이미 서버컴에 보낸 묶음과 번호가 같도록 순서를 유지한다
        with open("_sheets/tr/%s.src.tsv" % name, "w", encoding="utf-8", newline="\n") as w:
            for i, s in enumerate(lines): w.write("%s_%04d\t%s\n" % (name, i + 1, esc(s)) if name in ("ui1", "ui2", "spacecode") else "%d\t%s\n" % (i, esc(s)))
        print("%-10s %6d줄" % (name, len(lines)))

def known(lang):
    ks = {}
    for p in [("data/%s/ui_strings.json" % lang)] + sorted(glob.glob("data/%s/dict/*.json" % lang)):
        if os.path.exists(p):
            for k, v in json.loads(rd(p)).items():
                if v: ks[k] = 1
    return ks

def coverage(lang):
    ks = known(lang); bad = 0; tot = 0; done = 0
    print("%-10s %7s %7s %6s" % ("세트", "전체", "번역됨", "%"))
    for name, lines in sets().items():
        n = len(lines); d = sum(1 for s in lines if s in ks)
        tot += n; done += d
        print("%-10s %7d %7d %5.1f%%" % (name, n, d, 100.0 * d / max(n, 1)))
        if d < n: bad += 1
    print("%-10s %7d %7d %5.1f%%" % ("합계", tot, done, 100.0 * done / max(tot, 1)))
    return 1 if bad else 0

def concat():
    pat = re.compile(r'("(?:[^"\\\n]|\\.)*[\uac00-\ud7a3](?:[^"\\\n]|\\.)*"\s*\+)|(\+\s*"(?:[^"\\\n]|\\.)*[\uac00-\ud7a3](?:[^"\\\n]|\\.)*")')
    n = 0
    for f in glob.glob("app/src/main/java/**/*.kt", recursive=True):
        for i, l in enumerate(open(f, encoding="utf-8-sig"), 1):
            if l.strip().startswith("//") or SKIP_LINE.search(l): continue
            if pat.search(l):
                n += 1; print("%s:%d: %s" % (f.replace("\\", "/").split("/java/")[-1], i, l.strip()[:110]))
    print("이어붙인 곳", n)

if __name__ == "__main__":
    c = sys.argv[1] if len(sys.argv) > 1 else "coverage"
    if c == "extract": extract()
    elif c == "coverage": sys.exit(coverage(sys.argv[2] if len(sys.argv) > 2 else "en"))
    elif c == "concat": concat()
    elif c == "nested": nested()
