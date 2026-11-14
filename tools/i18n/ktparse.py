# 코틀린 소스에서 문자열 글자(literal)를 정확히 뽑는다. ${...} 안에 중첩된 따옴표 글자, 주석, 원시 글자, 문자 글자를 처리한다.
import re

def parse(text):
    """[(줄번호, 템플릿 문자열(자리표시자 \x00))] 를 돌려준다. 중첩된 글자는 따로 하나씩 더 나온다. 원시(\"\"\") 글자는 건너뛴다."""
    n = len(text); out = []
    line_starts = [0] + [m.end() for m in re.finditer("\n", text)]
    import bisect
    def line_of(i): return bisect.bisect_right(line_starts, i)

    def string(i):
        """text[i] == '"' (여는 따옴표). (다음 위치, 템플릿) 반환."""
        j = i + 1; buf = []
        while j < n:
            c = text[j]
            if c == "\\":
                buf.append(text[j:j + 2]); j += 2; continue
            if c == '"':
                tpl = "".join(buf); out.append((line_of(i), tpl)); return j + 1, tpl
            if c == "\n":  # 닫히지 않은 글자(깨진 소스). 중단.
                return j, "".join(buf)
            if c == "$" and text[j + 1:j + 2] == "{":
                j += 2; depth = 1
                while j < n and depth:
                    d = text[j]
                    if d == '"':
                        if text.startswith('"""', j):
                            k = text.find('"""', j + 3); j = n if k < 0 else k + 3; continue
                        j, _ = string(j); continue
                    if d == "'":
                        j += 4 if text[j + 1:j + 2] == "\\" else 3; continue
                    if d == "{": depth += 1
                    elif d == "}": depth -= 1
                    j += 1
                buf.append("\x00"); continue
            if c == "$" and re.match(r"[A-Za-z_]", text[j + 1:j + 2] or " "):
                m = re.match(r"\$[A-Za-z_]\w*", text[j:]); buf.append("\x00"); j += m.end(); continue
            buf.append(c); j += 1
        return j, "".join(buf)

    i = 0
    while i < n:
        c = text[i]
        if c == "/" and text[i + 1:i + 2] == "/":
            k = text.find("\n", i); i = n if k < 0 else k; continue
        if c == "/" and text[i + 1:i + 2] == "*":
            k = text.find("*/", i + 2); i = n if k < 0 else k + 2; continue
        if c == '"':
            if text.startswith('"""', i):
                k = text.find('"""', i + 3); i = n if k < 0 else k + 3; continue
            i, _ = string(i); continue
        if c == "'":
            i += 4 if text[i + 1:i + 2] == "\\" else 3; continue
        i += 1
    return out
