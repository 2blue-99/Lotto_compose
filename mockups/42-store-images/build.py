# 행운로또 2.0 스토어 이미지 시안 만들기: raw/ 의 앱 화면 → out/ 의 PNG
# 실행: python mockups/42-store-images/build.py   (문구는 SHOTS · HERO, 색은 THEMES 를 고친다)
import math, os, random, subprocess, sys
from concurrent.futures import ThreadPoolExecutor
H = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(H, "out")
CHROME = r"C:\Program Files\Google\Chrome\Application\chrome.exe"
FONT = "../../../presentation/src/main/res/font/"
HERO = ("조금 더,", "특별한 추첨", "행운로또")      # 1번 메인
FEATURE = ("특별한 추첨", "행운로또")     # 그래픽 이미지
SHOTS = [  # 번호, 앱 화면, 첫째 줄, 둘째 줄(강조), 추첨 결과 상자(그림, 왼쪽, 위) 또는 None
    (2, "lucky2.png", "나만의 키워드로", "행운 추첨", ("result-lucky.png", 448, 1508)),
    (3, "gosu.png", "통계에 기반한", "고수 추첨", None),
    (4, "map.png", "행운 가득한", "1등 판매점 지도", None),
]
THEMES = {
    "A": dict(bg="#F1FAF4", ink="#171C1A", em="#009540",
              frame="#2B332F", shadow="rgba(15,80,48,.26)", glass="#4DB383"),
}
LEAF = "M0,0 C-3,-6 -17,-9 -17,-21 C-17,-29 -7,-32 0,-24 C7,-32 17,-29 17,-21 C17,-9 3,-6 0,0Z"

def clover(x, y, s, rot, fill, op=1, stem=None):
    leaves = "".join(f'<path transform="rotate({a}) translate(0 -1.8) scale(.97)" d="{LEAF}" fill="{fill}"/>' for a in (45, 135, 225, 315))
    st = f'<path d="M0,15 q4,11 16,19" stroke="{stem or fill}" stroke-width="5" stroke-linecap="round" fill="none"/>'
    return f'<g transform="translate({x} {y}) rotate({rot}) scale({s})" opacity="{op}">{st}{leaves}</g>'

def group(n): return 0 if n <= 10 else 1 if n <= 20 else 2 if n <= 30 else 3 if n <= 40 else 4
COL = ["#F7B500", "#4FB6E8", "#F7615E", "#A3A8AD", "#9ECB2E"]
DEFS = "<defs>" + "".join(
    f'<radialGradient id="b{i}" cx=".34" cy=".26" r=".85"><stop offset="0" stop-color="#fff" stop-opacity=".75"/><stop offset=".28" stop-color="{c}"/><stop offset=".72" stop-color="{c}"/><stop offset="1" stop-color="{c}" stop-opacity=".82"/></radialGradient>'
    for i, c in enumerate(COL)) + '<radialGradient id="glass" cx=".35" cy=".25" r=".9"><stop offset="0" stop-color="#fff"/><stop offset=".7" stop-color="#F4F8F6"/><stop offset="1" stop-color="#DCE9E2"/></radialGradient></defs>'

def ball(x, y, r, n, rot=0):
    return (f'<g transform="translate({x:.1f} {y:.1f})"><circle r="{r}" fill="{COL[group(n)]}"/><circle r="{r}" fill="url(#b{group(n)})"/>'
            f'<text transform="rotate({rot})" y="{r*.35:.1f}" text-anchor="middle" font-size="{r*.96:.0f}" font-weight="800" fill="#fff" letter-spacing="-1">{n}</text></g>')

def pack(R, r, seed=7):
    """통 안에 공 45개를 쌓는다. 몇 개는 위로 튀어 오른 모습"""
    rnd = random.Random(seed); p = [[rnd.uniform(-R*.6, R*.6), rnd.uniform(-R*.6, R*.6)] for _ in range(45)]
    up = {6: (-.42, -.50), 17: (.10, -.66), 24: (.48, -.42), 41: (-.08, -.30), 9: (-.66, -.14)}
    for it in range(1500):
        for i, q in enumerate(p):
            if i + 1 in up: q[0], q[1] = up[i+1][0]*R, up[i+1][1]*R
            else: q[1] += 1.2
        for _ in range(4):
            for i in range(45):
                for j in range(i):
                    dx, dy = p[i][0]-p[j][0], p[i][1]-p[j][1]; d = math.hypot(dx, dy) or .1
                    if d < 2*r:
                        k = (2*r-d)/2/d; p[i][0] += dx*k; p[i][1] += dy*k; p[j][0] -= dx*k; p[j][1] -= dy*k
            for q in p:
                d = math.hypot(*q)
                if d > R-r-5: q[0] *= (R-r-5)/d; q[1] *= (R-r-5)/d
    return p
PACK = pack(340, 42)

def drum(cx, cy, s, t):
    rnd = random.Random(3)
    balls = "".join(ball(x, y, 42, i+1, rnd.uniform(-28, 28)) for i, (x, y) in enumerate(PACK))
    return (f'<g transform="translate({cx} {cy}) scale({s})"><rect x="-70" y="330" width="140" height="66" rx="18" fill="{t["glass"]}"/><rect x="-200" y="390" width="400" height="34" rx="17" fill="{t["glass"]}"/>'
            f'<circle r="348" fill="url(#glass)" stroke="{t["glass"]}" stroke-width="12"/>{balls}'
            f'</g>')

def slip(x, y, w, h, rot, word, nums, r):
    """뜯어낸 용지 위에 키워드와 번호 여섯 개"""
    n = 26; st = w/n
    top = "".join(f" a{st/2:.2f},{st/2:.2f} 0 0 0 {st:.2f},0" for _ in range(n)); bot = "".join(f" a{st/2:.2f},{st/2:.2f} 0 0 0 {-st:.2f},0" for _ in range(n))
    m = w*.07; gap = (w-2*m-2*r)/5
    balls = "".join(ball(m+r+gap*i, h*.66, r, v) for i, v in enumerate(nums))
    return (f'<g transform="translate({x} {y}) rotate({rot} {w/2} {h/2})" filter="url(#sh)"><path d="M0,0{top} V{h}{bot} Z" fill="#FFFEF8"/>'
            f'<text x="{w/2}" y="{h*.30:.0f}" text-anchor="middle" font-size="{r*1.06:.0f}" font-weight="800" fill="#171C1A" letter-spacing="-1.5">{word}</text>'
            f'<path d="M50,{h*.40:.0f} H{w-50}" stroke="#D9DFC9" stroke-width="3" stroke-dasharray="10 8"/>{balls}</g>')
SH = '<filter id="sh" x="-80%" y="-80%" width="260%" height="280%"><feDropShadow dx="0" dy="18" stdDeviation="20" flood-color="#0B3D24" flood-opacity=".28"/></filter>'

def page(w, h, t, body, css=""):
    faces = "".join(f'@font-face{{font-family:P;font-weight:{k};src:url("{FONT}pretendard_{v}.ttf")}}' for k, v in ((500, "medium"), (600, "semi_bold"), (700, "bold"), (800, "extra_bold")))
    return f'''<!doctype html><html lang="ko"><meta charset="utf-8"><style>{faces}
*{{box-sizing:border-box;margin:0}}html,body{{width:{w}px;height:{h}px;overflow:hidden}}body{{position:relative;font-family:P;background:{t["bg"]};color:{t["ink"]}}}
svg{{position:absolute;left:0;top:0;overflow:visible}}svg text{{font-family:P}}h1{{position:absolute;font-weight:500;letter-spacing:-.03em;line-height:1.2}}h1 em{{display:block;font-style:normal;font-weight:700;letter-spacing:-.035em;color:{t["em"]}}}{css}</style><body>{body}</body></html>'''

def hero(t):
    """메인 — 실제 앱 화면 두 개를 겹쳐 보여 준다. 폰은 [추첨 시작] 버튼이 잘려 안 보일 만큼 내린다"""
    return page(1080, 1920, t, f'''<h1><i>{HERO[0]}</i><b>{HERO[1]}</b><em>{HERO[2]}</em></h1>
<div class="ph r"><img src="../raw/gosu.png"></div><div class="ph l"><img src="../raw/lucky.png"></div>''',
    f'''h1{{top:212px;left:90px}}h1 i,h1 b,h1 em{{display:block}}h1 i,h1 b{{font-style:normal;font-weight:500;font-size:112px;line-height:1.2}}h1 em{{font-size:166px;line-height:1.17;margin:10px 0 0 -5px}}
.ph{{position:absolute;width:620px;height:1333px;border-radius:74px;padding:16px;background:{t["frame"]};box-shadow:0 36px 70px {t["shadow"]},0 8px 22px rgba(0,0,0,.18)}}.ph img{{display:block;width:588px;height:1274px;border-radius:59px}}
.l{{left:58px;top:850px;transform:rotate(-5deg)}}.r{{left:482px;top:960px;transform:rotate(6deg)}}''')

def shot(t, img, a, b, res=None):
    """앱 화면 하나. res 가 있으면 실제 추첨 결과 한 게임을 흰 상자에 담아 폰 오른쪽 밖으로 나오게 얹는다"""
    box = f'<div class="r" style="left:{res[1]}px;top:{res[2]}px"><img src="../raw/{res[0]}"></div>' if res else ""
    return page(1080, 1920, t, f'<h1>{a}<em>{b}</em></h1><div class="p"><img src="../raw/{img}"></div>{box}',
                f'''h1{{top:112px;left:0;right:0;text-align:center;font-size:88px}}h1 em{{font-size:112px;margin-top:6px}}
.p{{position:absolute;left:175px;top:450px;width:730px;height:1560px;border-radius:84px;padding:20px;background:{t["frame"]};box-shadow:0 40px 80px {t["shadow"]},0 10px 26px rgba(0,0,0,.16)}}.p img{{display:block;width:690px;height:1495px;border-radius:64px}}
.r{{position:absolute;padding:36px;border-radius:30px;background:#FDFDFB;box-shadow:0 26px 54px rgba(15,80,48,.30),0 6px 16px rgba(0,0,0,.14)}}.r img{{display:block;width:536px}}''')

def feature(t):
    """그래픽 이미지 — 왼쪽에 문구, 오른쪽에 앱 아이콘"""
    s = 300/72*.7
    return page(1024, 500, t, f'''<h1>{FEATURE[0]}<em>{FEATURE[1]}</em></h1>
<div class="i"><svg width="300" height="300">{clover(150, 150-4*s, s, 0, "#1E9E62", 1, "#147A4A")}</svg></div>''',
                '''h1{top:150px;left:78px;font-size:60px}h1 em{display:block;font-size:104px;line-height:1.2}
.i{position:absolute;left:640px;top:100px;width:300px;height:300px;border-radius:68px;background:#DDF3E6;box-shadow:0 24px 50px rgba(15,80,48,.22),0 4px 12px rgba(0,0,0,.08)}''')

def icon():
    t = dict(bg="#DDF3E6", ink="#000", em="#000")
    s = 512/72*.7
    return page(512, 512, t, f'<svg width="512" height="512">{clover(256, 256-4*s, s, 0, "#1E9E62", 1, "#147A4A")}</svg>')

def render(name, w, h, html):
    f = os.path.join(OUT, name+".html"); open(f, "w", encoding="utf-8").write(html)
    png = os.path.join(OUT, name+".png")
    subprocess.run([CHROME, "--headless=new", "--hide-scrollbars", "--force-device-scale-factor=1", "--virtual-time-budget=4000", "--allow-file-access-from-files",
                    f"--user-data-dir={os.path.join(os.environ['TEMP'], 'store-'+name)}", f"--window-size={w},{h}", f"--screenshot={png}", "file:///"+f.replace("\\", "/")], capture_output=True, timeout=90)
    from PIL import Image
    im = Image.open(png).convert("RGB"); assert im.size == (w, h), im.size; im.save(png); os.remove(f)

if __name__ == "__main__":
    jobs = [("icon-512", 512, 512, icon())]
    for k, t in THEMES.items():
        jobs += [(f"{k}-feature", 1024, 500, feature(t)), (f"{k}-1", 1080, 1920, hero(t))]
        jobs += [(f"{k}-{n}", 1080, 1920, shot(t, i, a, b, r)) for n, i, a, b, r in SHOTS if os.path.exists(os.path.join(H, "raw", i))]
    with ThreadPoolExecutor(4) as ex: list(ex.map(lambda j: render(*j), jobs))
    print("ok", len(jobs))

    # 네 장을 안에 담은 보기용 페이지(브라우저 창은 옆 파일을 불러오지 못해 이미지를 넣는다)
    import base64, io
    from PIL import Image
    NAMES = ["1. 메인", "2. 행운 추첨", "3. 고수 추첨", "4. 1등 판매점 지도"]
    def b64(p):
        b = io.BytesIO(); Image.open(p).resize((648, 1152), Image.LANCZOS).save(b, "JPEG", quality=88); return base64.b64encode(b.getvalue()).decode()
    def one(name, title, css):
        return f'<h2>{title}</h2><img alt="{title}" style="display:block;width:100%;margin-top:14px;{css}" src="data:image/png;base64,{base64.b64encode(open(os.path.join(OUT, name+".png"), "rb").read()).decode()}">'
    def sec(k, title, desc):
        return f"<h2>{title}</h2><p>{desc}</p><div class=g>" + "".join(f'<figure><img alt="{n}" src="data:image/jpeg;base64,{b64(os.path.join(OUT, f"{k}-{i}.png"))}"><figcaption>{n}</figcaption></figure>' for i, n in enumerate(NAMES, 1)) + "</div>"
    open(os.path.join(H, "..", "42-store-images.html"), "w", encoding="utf-8").write('''<!doctype html><html lang="ko"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>42 · 플레이스토어 홍보 이미지</title>
    <style>*{box-sizing:border-box;margin:0}body{font-family:Pretendard,"Malgun Gothic",sans-serif;color:#171C1A;background:#F3F5F4;padding:24px 16px 48px;line-height:1.5}h1{font-size:22px}h2{font-size:19px;margin:28px 0 2px}p{color:#3E4743;font-size:15px}
    .g{display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:14px;max-width:1200px;padding-top:14px}figure img{display:block;width:100%;border-radius:12px;box-shadow:0 4px 16px rgba(16,46,32,.16)}figcaption{font-size:15px;padding-top:8px;text-align:center}</style>
    <h1>플레이스토어 홍보 이미지</h1><p>2026-12-14에 A안(밝은 바탕)으로 확정하고, 2026-12-16에 2번에 추첨 결과 상자를 넣었습니다(0041).</p>''' + sec("A", "스크린샷 네 장 (1080 × 1920)", "스토어에 이 순서대로 올립니다.") + one("A-feature", "그래픽 이미지 (1024 × 500)", "max-width:640px") + one("icon-512", "앱 아이콘 (512 × 512)", "max-width:160px;border-radius:22%") + "</html>")
