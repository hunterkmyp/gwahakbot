#!/usr/bin/env python3
"""제미나이가 만든 마스코트 PNG(약 2400×1792, 5MB, 회색 배경)를 앱용 WebP로 바꾼다.

1) 네 모서리에서 시작해 배경색과 밝은 회색 그림자를 지운다. 캐릭터 안에 갇힌 배경 덩어리(다리 사이, 고리 안쪽)도 지운다.
   눈 흰자처럼 배경보다 밝은 흰색은 남긴다.
2) 가장자리를 1~2px 부드럽게 한다.
3) 캐릭터만 남게 잘라 정사각형 512px 안에 가운데 맞춤.
4) 투명 배경 WebP(품질 85)로 저장.

사용: python3 -I convert_images.py <원본 폴더> <출력 폴더> [--size 512] [--tol 28] [--no-shadow]
파일 이름은 <캐릭터>_<표정>.png 이어야 하고, 결과는 <캐릭터>_<표정>.webp 가 된다.
"""
import argparse, os, sys
from collections import deque
from PIL import Image, ImageFilter


def remove_bg(im, tol, shadow=True, holes=True):
    """바깥과 이어진 배경·회색 그림자를 지우고, 캐릭터 안에 갇힌 배경색 덩어리(다리 사이, 고리 안쪽)도 지운다."""
    im = im.convert("RGBA")
    w, h = im.size
    bgc = im.getpixel((8, 8))
    im.paste(bgc, (int(w * 0.90), int(h * 0.90), w, h))  # 제미나이 반짝이 표시 지우기
    small = im.resize((w // 2, h // 2), Image.BILINEAR)  # 속도를 위해 절반 크기에서 배경을 찾는다
    sw, sh = small.size
    px = small.load()
    corners = [px[2, 2], px[sw - 3, 2], px[2, sh - 3], px[sw - 3, sh - 3]]
    bg = tuple(sum(c[i] for c in corners) // 4 for i in range(3))

    def near_bg(c, t):
        return abs(c[0] - bg[0]) + abs(c[1] - bg[1]) + abs(c[2] - bg[2]) <= t * 3

    def grey_shadow(c):  # 채도가 낮고 밝은 회색 = 바닥 그림자
        return max(c[:3]) - min(c[:3]) <= 14 and sum(c[:3]) >= 165 * 3

    seen = bytearray(sw * sh)
    mask = Image.new("L", (sw, sh), 255)
    mp = mask.load()
    # 1) 바깥에서 이어진 배경과 그림자
    q = deque()
    for x, y in [(0, 0), (sw - 1, 0), (0, sh - 1), (sw - 1, sh - 1)]:
        q.append((x, y)); seen[y * sw + x] = 1
    while q:
        x, y = q.popleft()
        c = px[x, y]
        if not (near_bg(c, tol) or (shadow and grey_shadow(c))):
            continue
        mp[x, y] = 0
        for nx, ny in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if 0 <= nx < sw and 0 <= ny < sh and not seen[ny * sw + nx]:
                seen[ny * sw + nx] = 1
                q.append((nx, ny))
    # 2) 갇힌 배경 덩어리: 배경색과 아주 가깝고 일정 크기 이상이며,
    #    캐릭터의 맨 위 22%(안테나 고리 안쪽)나 맨 아래 30%(다리 사이)에 있는 것만 지운다.
    #    얼굴 높이에 있는 덩어리는 눈 흰자일 수 있으므로 남긴다.
    minsize = sw * sh // 2000
    box = mask.point(lambda a: 255 - a).getbbox() and Image.eval(mask, lambda a: a).getbbox()
    top, bottom = (box[1], box[3]) if box else (0, sh)
    hgt = max(1, bottom - top)
    visited = bytearray(sw * sh)
    for y0 in range(sh):
        for x0 in range(sw):
            i0 = y0 * sw + x0
            if visited[i0] or mp[x0, y0] == 0 or not near_bg(px[x0, y0], 9):
                continue
            region, q = [], deque([(x0, y0)]); visited[i0] = 1
            while q:
                x, y = q.popleft(); region.append((x, y))
                for nx, ny in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                    j = ny * sw + nx
                    if 0 <= nx < sw and 0 <= ny < sh and not visited[j] and mp[nx, ny] != 0 and near_bg(px[nx, ny], 9):
                        visited[j] = 1; q.append((nx, ny))
            cy = sum(p[1] for p in region) / len(region)
            rel = (cy - top) / hgt
            if holes and len(region) >= minsize and (rel <= 0.22 or rel >= 0.70):
                for x, y in region:
                    mp[x, y] = 0
    mask = mask.filter(ImageFilter.MinFilter(3)).filter(ImageFilter.GaussianBlur(1.2)).resize((w, h), Image.BILINEAR)
    im.putalpha(mask)
    return im, bg


def fit(im, size):
    box = im.getchannel("A").point(lambda a: 255 if a > 16 else 0).getbbox()
    if not box:
        raise ValueError("캐릭터를 찾지 못함")
    im = im.crop(box)
    pad = int(max(im.size) * 0.06)
    side = max(im.size) + pad * 2
    canvas = Image.new("RGBA", (side, side), (0, 0, 0, 0))
    canvas.paste(im, ((side - im.width) // 2, side - im.height - pad), im)  # 발이 아래쪽에 오도록
    return canvas.resize((size, size), Image.LANCZOS)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("src"); ap.add_argument("dst")
    ap.add_argument("--size", type=int, default=512); ap.add_argument("--keep-holes", action="store_true", help="갇힌 배경 덩어리를 지우지 않는다(눈 흰자가 지워질 때)"); ap.add_argument("--no-shadow", action="store_true", help="그림자 지우기를 끈다(은색·흰색 몸 부분이 지워질 때)"); ap.add_argument("--tol", type=int, default=28)
    a = ap.parse_args()
    os.makedirs(a.dst, exist_ok=True)
    for f in sorted(os.listdir(a.src)):
        if not f.lower().endswith(".png"):
            continue
        name = os.path.splitext(f)[0]
        im, bg = remove_bg(Image.open(os.path.join(a.src, f)), a.tol, not a.no_shadow, not a.keep_holes)
        out = fit(im, a.size)
        p = os.path.join(a.dst, name + ".webp")
        out.save(p, "WEBP", quality=85, method=6)
        print(f"{f} → {os.path.basename(p)} {os.path.getsize(p)//1024}KB (배경색 {bg})")


if __name__ == "__main__":
    main()
