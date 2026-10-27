"""제미나이 2x2 그림을 네 장으로 나눠 520px WebP로 저장한다. 오른쪽 아래 반짝이 표시는 지운다.
사용: python3 -I split_grid.py <grid.png> <out_dir> <id_tl> <id_tr> <id_bl> <id_br>  (건너뛸 칸은 -)"""
import sys, cv2, numpy as np
from PIL import Image
src, out = sys.argv[1], sys.argv[2]
ids = sys.argv[3:7]
img = cv2.imread(src, cv2.IMREAD_COLOR)
h, w = img.shape[:2]
# 반짝이: 제미나이가 그림 오른쪽 아래(가로·세로 약 94.5% 자리)에 넣는 표시를 원 모양으로 지운다
mask = np.zeros((h, w), np.uint8)
cv2.circle(mask, (int(w * 0.945), int(h * 0.945)), int(w * 0.034), 255, -1)
img = cv2.inpaint(img, mask, 15, cv2.INPAINT_TELEA)
hw, hh = w // 2, h // 2
boxes = [(0, 0), (hw, 0), (0, hh), (hw, hh)]
for qid, (bx, by) in zip(ids, boxes):
    if qid == '-':
        continue
    m = int(hw * 0.012)  # 칸 경계가 섞이지 않게 가장자리를 조금 잘라 낸다
    tile = img[by + m: by + hh - m, bx + m: bx + hw - m]
    tile = cv2.cvtColor(tile, cv2.COLOR_BGR2RGB)
    Image.fromarray(tile).resize((520, 520), Image.LANCZOS).save(f"{out}/{qid}.webp", "WEBP", quality=80, method=6)
    print('saved', qid)
