# 지도 화면의 실제 판매점 이름 · 주소를 지어낸 것으로 바꾼다: raw/map-real.png(커밋하지 않음) → raw/map.png
import os, sys
from PIL import Image, ImageDraw, ImageFont
H = os.path.dirname(os.path.abspath(__file__)); F = os.path.join(H, "../../presentation/src/main/res/font/pretendard_%s.ttf")
STORES = [("솔뫼들복권", "서울 행운구 네잎로 7"), ("봄여울로또", "서울 행운구 클로버길 45"), ("글바람복권방", "서울 초록구 새싹로 21")]
def fit(weight, text, width):  # 실제 글자 폭과 같아지는 크기를 찾는다
    return min((ImageFont.truetype(F % weight, s/2) for s in range(50, 110)), key=lambda f: abs(f.getlength(text)-width))
im = Image.open(sys.argv[1]).convert("RGB"); d = ImageDraw.Draw(im)
nf, af = fit("bold", "일등명당로또방", 281), fit("regular", "서울 서대문구 통일로 457", 407)
for i, (n, a) in enumerate(STORES):
    y = 1290 + 320*i
    d.rectangle((80, y+140, 1000, y+275), fill="#fff")
    d.text((89, y+176), n, font=nf, fill="#171C1A", anchor="lm"); d.text((90, y+242), a, font=af, fill="#3E4743", anchor="lm")
im.save(os.path.join(H, "raw/map.png")); print(nf.size, af.size)
