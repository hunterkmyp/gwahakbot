import json, io, sys, os
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8")
R = os.getcwd()
ko = json.load(open(R + r"\data\characters.json", encoding="utf-8-sig"))["characters"]
en = {c["id"]: c for c in json.load(open(R + r"\data\en\characters.json", encoding="utf-8-sig"))["characters"]}
rows = [("# 용어집: 한글<TAB>영어. 번역에 한글 용어가 나오면 영어 용어(대소문자 무시)가 들어 있어야 검수 통과.", "")]
for c in ko:
    e = en.get(c["id"], {})
    nm = e.get("name_en") or c.get("name_en") or ""
    if not nm:
        print("NO EN NAME", c["id"], c["name_ko"]); continue
    rows.append((c["name_ko"], nm))
    print(c["id"], c["name_ko"], "->", nm, "|", c.get("field"), "->", e.get("field"))
fixed = [("쿠키", "cookie"), ("발도장", "paw print")]
for a, b in fixed: rows.append((a, b))
with open(R + r"\tools\i18n\glossary.tsv", "w", encoding="utf-8", newline="\n") as w:
    for a, b in rows: w.write(a + ("\t" + b if b else "") + "\n")
