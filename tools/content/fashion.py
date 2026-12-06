"""Generate the dress-up SVGs (docs/ASSET_GUIDELINES.md §6, ADR-005).

Everything shares the character's viewBox 0 0 600 1000; the body is symmetric about x=300.
Only absolute M/L/C/Q/Z commands are used so mirror() can flip a path for the right side.
Output: app/src/main/assets/fashion/<slot>/<id>.svg + fashion/index.properties.
"""
import math
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "app/src/main/assets/fashion"
OL = "#4A3B5C"
SKIN = "#FFDCC8"
GOLD = "#FFC94D"
PINK = "#FF5C8A"
WHITE = "#FFFFFF"


def mirror(d):
    """Flip x around 300 for every coordinate pair of an absolute M/L/C/Q path."""
    out, toggle = [], [True]

    def flip(m):
        v = float(m.group())
        res = 600 - v if toggle[0] else v
        toggle[0] = not toggle[0]
        return f"{res:g}"
    for tok in re.split(r"([MLCQZ])", d):
        toggle[0] = True
        out.append(re.sub(r"-?\d+(?:\.\d+)?", flip, tok))
    return "".join(out)


def ellipse(cx, cy, rx, ry=None):
    """Four cubic arcs (no 'A' command, so mirror() can flip it)."""
    ry = rx if ry is None else ry
    k = 0.5523
    f = lambda v: f"{v:.1f}"
    return (f"M{f(cx - rx)},{f(cy)} C{f(cx - rx)},{f(cy - k * ry)} {f(cx - k * rx)},{f(cy - ry)} {f(cx)},{f(cy - ry)} "
            f"C{f(cx + k * rx)},{f(cy - ry)} {f(cx + rx)},{f(cy - k * ry)} {f(cx + rx)},{f(cy)} "
            f"C{f(cx + rx)},{f(cy + k * ry)} {f(cx + k * rx)},{f(cy + ry)} {f(cx)},{f(cy + ry)} "
            f"C{f(cx - k * rx)},{f(cy + ry)} {f(cx - rx)},{f(cy + k * ry)} {f(cx - rx)},{f(cy)} Z")


def star(cx, cy, r, inner=0.45):
    pts = []
    for i in range(10):
        a = -math.pi / 2 + i * math.pi / 5
        rr = r if i % 2 == 0 else r * inner
        pts.append(f"{cx + rr * math.cos(a):.1f},{cy + rr * math.sin(a):.1f}")
    return "M" + " L".join(pts) + " Z"


def heart(cx, cy, s):
    return (f"M{cx},{cy + s * 0.9} C{cx - s * 1.3},{cy + s * 0.1} {cx - s * 0.9},{cy - s * 0.9} {cx},{cy - s * 0.35} "
            f"C{cx + s * 0.9},{cy - s * 0.9} {cx + s * 1.3},{cy + s * 0.1} {cx},{cy + s * 0.9} Z")


def flower(cx, cy, r, petal=WHITE, center="#FFD84D"):
    out = [P(ellipse(cx + r * math.cos(a), cy + r * math.sin(a), r * 0.75), petal, sw=2)
           for a in (i * 2 * math.pi / 5 - math.pi / 2 for i in range(5))]
    return out + [P(ellipse(cx, cy, r * 0.6), center, sw=2)]


class P:
    """One path. fill=None → stroke-only line."""
    def __init__(self, d, fill, layer=None, cls="", stroke=OL, sw=4, **data):
        self.d, self.fill, self.layer, self.cls, self.stroke, self.sw, self.data = d, fill, layer, cls, stroke, sw, data

    def svg(self, default_layer):
        a = [f'd="{self.d}"', f'fill="{self.fill or "none"}"']
        if self.stroke:
            a += [f'stroke="{self.stroke}"', f'stroke-width="{self.sw}"']
        if self.cls:
            a.append(f'class="{self.cls}"')
        a.append(f'data-layer="{self.layer if self.layer is not None else default_layer}"')
        a += [f'data-{k}="{v}"' for k, v in self.data.items()]
        return "  <path " + " ".join(a) + "/>"


def T(d, layer=None, **kw):       # tinted
    return P(d, "#CCCCCC", layer, "tint", **kw)


def S(d, layer=None, **kw):       # tinted, darker shade
    return P(d, "#999999", layer, "tint-shade", **kw)


def both(p_factory, d, *a, **kw):
    return [p_factory(d, *a, **kw), p_factory(mirror(d), *a, **kw)]


ITEMS = {}  # slot -> list of (id, vi, en, layer, color, paths)


def item(slot, id, vi, en, layer, paths, color=None):
    ITEMS.setdefault(slot, []).append((id, vi, en, layer, color, paths))


# ---------------------------------------------------------------- body
L_ARM = "M250,410 C225,420 210,460 198,590 L222,594 C230,520 245,470 262,445 Z"
body = [
    P("M287,355 L313,355 L313,410 L287,410 Z", SKIN, 30),
    *both(P, "M263,640 L260,898 L292,898 L296,640 Z", SKIN, 30),
    *both(lambda d, *a, **k: P(d, *a, **k), ellipse(274, 905, 24, 12), SKIN, 30),
    P("M245,405 C270,395 330,395 355,405 L362,560 C330,575 270,575 238,560 Z", SKIN, 30),
    P("M238,555 L362,555 L360,650 L240,650 Z", WHITE, 30),
    *both(P, L_ARM, SKIN, 55),
    *both(P, ellipse(208, 604, 20), SKIN, 55),
    *both(P, ellipse(178, 270, 20), SKIN, 31),
    P(ellipse(300, 250, 125, 120), SKIN, 31),
    # eyes open
    *both(P, ellipse(252, 275, 17, 23), OL, 32, stroke=None, blink="open"),
    *both(P, ellipse(258, 266, 7), WHITE, 32, stroke=None, blink="open"),
    *both(P, ellipse(247, 286, 3), WHITE, 32, stroke=None, blink="open"),
    *both(P, "M236,258 L224,248", None, 32, blink="open"),
    *both(P, "M242,253 L236,241", None, 32, blink="open"),
    # eyes closed
    *both(P, "M235,276 Q252,292 269,276", None, 32, sw=5, blink="closed"),
    *both(P, ellipse(222, 314, 18, 11), "#FFB3C6", 32, stroke=None),
    P("M295,300 Q300,305 305,300", None, 32, sw=3),
    P("M280,322 Q300,344 320,322 Q300,332 280,322 Z", "#E8607A", 32, sw=3),
]
item("body", "princess", "Công chúa", "Princess", 30, body)

# ---------------------------------------------------------------- hair (tint)
FRINGE = ("M176,262 C168,160 230,112 300,112 C370,112 432,160 424,262 C412,230 398,212 380,204 "
          "C372,228 352,236 330,226 C322,212 312,200 300,198 C288,200 278,212 270,226 "
          "C248,236 228,228 220,204 C202,212 188,230 176,262 Z")
SWEPT = ("M176,262 C168,160 230,112 300,112 C370,112 432,160 424,262 C415,215 395,185 360,175 "
         "C330,215 270,235 205,232 C190,240 182,250 176,262 Z")
CAP = "M182,250 C172,330 190,380 215,395 L385,395 C410,380 428,330 418,250 C410,150 190,150 182,250 Z"

item("hair", "long", "Tóc xõa dài", "Long hair", 10, [
    T("M180,240 C150,330 160,520 150,610 C190,640 250,630 300,620 C350,630 410,640 450,610 "
      "C440,520 450,330 420,240 C400,140 200,140 180,240 Z"),
    S("M300,630 C290,560 300,480 296,420", sw=3),
    T(FRINGE, 70),
], "#7B4A2E")

braid = [T(CAP)]
for i in range(9):
    y = 360 + i * 55
    x = 405 + (6 if i % 2 else -6) + i * 2
    braid.append((S if i % 2 else T)(ellipse(x, y, 30 - i, 34), 60))
braid += [P("M402,836 L432,836 L434,852 L400,852 Z", GOLD, 60, sw=3),
          T("M404,852 L432,852 L445,905 L417,890 L392,905 Z", 60), T(SWEPT, 70)]
item("hair", "braid", "Tóc tết dài", "Long braid", 10, braid, "#9B6BE0")

item("hair", "buns", "Tóc hai búi", "Two buns", 10, [
    *both(T, ellipse(195, 140, 55)), T(CAP), *both(S, "M175,125 Q195,105 220,118", sw=3),
    T(FRINGE, 70),
], "#2E2A3A")

item("hair", "ponytail", "Tóc đuôi ngựa", "Ponytail", 10, [
    T("M380,150 C470,140 505,260 475,380 C460,460 478,520 445,565 C432,480 400,420 410,330 C415,260 400,200 370,175 Z"),
    T(CAP), P(ellipse(385, 160, 22, 28), "#FF7FB0", 72, sw=3), T(SWEPT, 70),
], "#F2C75C")

curly = []
for a in range(-205, 30, 22):
    r = math.radians(a)
    curly.append(T(ellipse(300 + 150 * math.cos(r), 265 + 140 * math.sin(r), 44)))
for x in (190, 245, 355, 410):
    curly.append(T(ellipse(x, 375, 40)))
curly += [T("M178,250 C170,150 235,112 300,112 C365,112 430,150 422,250 C405,205 380,185 300,180 C220,185 195,205 178,250 Z", 70)]
curly += [T(ellipse(x, y, 30), 70) for x, y in ((215, 205), (258, 182), (300, 175), (342, 182), (385, 205))]
item("hair", "curly", "Tóc xoăn", "Curly hair", 10, curly, "#D8643A")

# ---------------------------------------------------------------- dresses (tint)
BODICE = "M243,404 C275,428 325,428 357,404 L364,555 L236,555 Z"


def puffs(layer=58, r=(26, 22)):
    return both(T, ellipse(250, 418, *r), layer)


item("dress", "gown", "Váy dạ hội", "Ball gown", 50, [
    T("M236,548 L364,548 C420,680 460,800 475,880 C380,905 220,905 125,880 C140,800 180,680 236,548 Z"),
    *both(P, "M270,600 C250,700 230,800 215,893", None, sw=3),
    T(BODICE), P("M234,545 L366,545 L368,568 L232,568 Z", WHITE, sw=3),
    *both(P, "M300,556 L272,540 L272,574 Z", WHITE, sw=3), *puffs(),
], "#FF8FC7")

item("dress", "star", "Váy ngôi sao", "Star dress", 50, [
    T("M236,548 L364,548 L425,755 C350,775 250,775 175,755 Z"), T(BODICE),
    *[P(star(x, y, 16), "#FFD84D", sw=2) for x, y in ((300, 470), (250, 640), (345, 610), (210, 725), (300, 715), (390, 720))],
    *puffs(r=(22, 18)),
], "#7FA8FF")

item("dress", "flower", "Váy hoa", "Flower dress", 50, [
    T("M236,548 L364,548 L410,800 C350,815 250,815 190,800 Z"), T(BODICE),
    P("M262,410 C280,440 320,440 338,410 C320,425 280,425 262,410 Z", WHITE, sw=3),
    *[p for x, y in ((250, 620), (340, 650), (225, 750), (300, 730), (375, 770)) for p in flower(x, y, 12)],
    *puffs(r=(22, 18)),
], "#FFD3E8")

stage = [T("M236,548 L364,548 L395,640 L205,640 Z"),
         S("M212,625 L388,625 L420,720 L180,720 Z"),
         P("M180,720 L200,740 L220,720 L240,740 L260,720 L280,740 L300,720 L320,740 L340,720 L360,740 L380,720 L400,740 L420,720 Z",
           "#E6E9F5", sw=3),
         T(BODICE), *both(P, star(262, 425, 14), "#E6E9F5", sw=2)]
stage += [P(ellipse(x, y, 4), WHITE, stroke=None) for x, y in
          ((260, 470), (300, 450), (340, 480), (280, 520), (325, 530), (240, 590), (300, 600), (360, 585),
           (220, 680), (270, 670), (330, 690), (385, 675))]
item("dress", "stage", "Váy sân khấu lấp lánh", "Sparkly stage dress", 50, stage, "#B57BFF")

pts = ["M236,548 L364,548"]
xs = [420, 395, 365, 335, 300, 265, 235, 205, 180]
for i, x in enumerate(xs):
    pts.append(f"L{x},{790 if i % 2 == 0 else 720}")
item("dress", "fairy", "Váy tiên", "Fairy dress", 50, [
    T(" ".join(pts) + " Z"),
    *[S(f"M{x},{y} Q{x + 10},{y - 50} {x},{y - 90}", sw=3) for x, y in ((395, 760), (300, 760), (205, 760))],
    T(BODICE), P("M236,545 L364,545 L366,566 L234,566 Z", "#7CCB6A", sw=3),
    *both(P, "M250,412 C220,395 215,440 245,440 Z", "#B8F0D8", 58, sw=3),
], "#7FE0C0")

item("dress", "mermaid", "Váy tiên cá", "Mermaid dress", 50, [
    T("M240,550 L360,550 C370,700 345,790 340,820 C390,860 420,900 430,925 C350,912 250,912 170,925 "
      "C180,900 210,860 260,820 C255,790 230,700 240,550 Z"),
    *[S(f"M{x - 18},{y} Q{x},{y + 18} {x + 18},{y}", sw=3) for x, y in
      ((270, 600), (306, 600), (288, 640), (324, 640), (270, 680), (306, 680), (288, 720), (324, 720), (300, 760))],
    T(BODICE), *both(P, ellipse(268, 432, 20, 16), "#FFB3C6", sw=3),
], "#4FC9C9")

item("dress", "aodai", "Áo dài", "Áo dài", 50, [
    P("M240,555 L360,555 L372,895 L310,895 L300,640 L290,895 L228,895 Z", WHITE, 49),
    T("M262,555 L338,555 L345,870 C320,880 280,880 255,870 Z"),
    T("M243,402 C270,410 330,410 357,402 L364,560 L236,560 Z"),
    T("M284,365 L316,365 L318,405 L282,405 Z"),
    *[p for x, y in ((300, 470), (290, 640), (310, 760)) for p in flower(x, y, 10, "#FFD84D", "#FF9F43")],
    *both(T, "M250,410 C225,420 210,460 198,585 L224,590 C232,520 246,470 262,445 Z", 58),
], "#E8434F")

item("dress", "princess", "Váy công chúa", "Princess dress", 50, [
    T("M236,548 L364,548 C430,660 480,790 490,880 C390,905 210,905 110,880 C120,790 170,660 236,548 Z"),
    P("M236,548 L364,548 C390,640 400,700 380,760 C340,720 260,720 220,760 C200,700 210,640 236,548 Z", "#FFFFFF80", sw=3),
    *both(P, ellipse(222, 758, 14), "#FF8FB8", sw=3),
    T(BODICE), *[P(ellipse(x, 878, 14), WHITE, sw=2) for x in range(130, 480, 30)],
    *puffs(r=(32, 26)),
], "#FFC94D")

# ---------------------------------------------------------------- shoes
item("shoes", "flats", "Giày búp bê", "Ballet flats", 40, [
    *both(T, ellipse(274, 907, 28, 15)), *both(P, ellipse(280, 897, 7, 5), WHITE, sw=2),
], "#FF8FC7")
item("shoes", "glass", "Giày thủy tinh", "Glass slippers", 40, [
    *both(T, ellipse(274, 905, 28, 14)), *both(T, "M290,910 L298,910 L296,932 L290,932 Z"),
    *both(P, "M258,900 Q266,894 276,898", None, stroke=WHITE, sw=4),
    *both(P, star(255, 890, 9), WHITE, 90, sw=2),
], "#CFEFFF")
item("shoes", "boots", "Ủng", "Boots", 40, [
    *both(T, "M258,800 L294,800 L296,900 C300,915 280,922 250,918 C244,905 254,900 258,895 Z"),
    *both(S, "M256,800 L296,800 L296,822 L256,822 Z", sw=3),
], "#9B6B4A")
item("shoes", "sneakers", "Giày thể thao", "Sneakers", 40, [
    *both(T, "M250,912 C246,890 262,882 276,886 L300,895 C306,905 304,915 300,920 L254,920 Z"),
    *both(P, "M250,914 L302,914 L300,924 L252,924 Z", WHITE, sw=3),
    *both(P, star(272, 900, 7), WHITE, sw=2),
], "#7FD6FF")
item("shoes", "heels", "Giày cao gót", "High heels", 40, [
    *both(T, ellipse(272, 904, 28, 13)), *both(T, "M292,908 L300,908 L298,935 L294,935 Z"),
    *both(P, heart(262, 898, 6), "#FF8FB8", sw=2),
], "#FFC94D")

# ---------------------------------------------------------------- accessories (multi-select)
item("accessory", "crown", "Vương miện", "Crown", 80, [
    P("M228,148 L240,82 L268,122 L300,70 L332,122 L360,82 L372,148 C330,138 270,138 228,148 Z", GOLD),
    P(ellipse(300, 120, 9), PINK, sw=3), *both(P, ellipse(252, 130, 6), "#6FC3FF", sw=3),
    P(ellipse(300, 70, 8), WHITE, sw=3), *both(P, ellipse(240, 82, 7), WHITE, sw=3),
])
item("accessory", "bow", "Nơ", "Bow", 80, [
    P("M380,140 C350,100 320,120 335,160 C345,180 365,160 380,140 Z", PINK),
    P("M380,140 C410,100 440,120 425,160 C415,180 395,160 380,140 Z", PINK),
    P("M372,145 L360,195 L376,186 Z", PINK, sw=3), P("M388,145 L400,195 L384,186 Z", PINK, sw=3),
    P(ellipse(380, 140, 13), "#FF8FB8"),
])
item("accessory", "mic", "Micro vàng", "Golden microphone", 60, [
    P("M384,560 L400,560 L398,650 L386,650 Z", "#5B4A70", sw=3),
    P(ellipse(392, 545, 24), GOLD),
    P("M372,540 L412,540 M376,555 L408,555 M392,522 L392,568", None, stroke="#C99A2E", sw=2),
    P(star(430, 510, 10), "#FFD84D", 90, sw=2),
])
item("accessory", "wand", "Đũa phép", "Magic wand", 60, [
    P("M212,650 L182,488", None, stroke="#5B4A70", sw=8),
    P(star(178, 468, 28), "#FFD84D"),
    *[P(star(x, y, 8), WHITE, 90, sw=2) for x, y in ((140, 430), (215, 425), (150, 510))],
])
item("accessory", "necklace", "Vòng cổ", "Necklace", 65, [
    *[P(ellipse(300 + 40 * math.cos(math.radians(a)), 408 + 26 * math.sin(math.radians(a)), 6), WHITE, sw=2)
      for a in range(10, 171, 20)],
    P(heart(300, 444, 12), PINK, sw=3),
])
item("accessory", "wings", "Cánh tiên", "Fairy wings", 20, [
    *both(P, "M290,430 C200,300 100,320 135,430 C155,490 240,480 290,460 Z", "#D9C8FFDD"),
    *both(P, "M290,470 C220,480 165,560 210,605 C250,625 282,560 295,490 Z", "#FFC8E8DD"),
    *both(P, "M260,430 C215,380 175,380 165,410", None, stroke=WHITE, sw=4),
])
item("accessory", "purse", "Túi xách", "Handbag", 60, [
    P("M180,664 Q206,600 232,664", None, stroke="#5B4A70", sw=5),
    P("M166,660 L246,660 L254,725 L158,725 Z", "#FF8FC7"),
    P("M166,660 L246,660 L240,685 C220,695 192,695 172,685 Z", "#FF5C8A", sw=3),
    P(ellipse(206, 690, 7), GOLD, sw=3),
])
item("accessory", "glasses", "Kính trái tim", "Heart glasses", 75, [
    *both(P, heart(252, 278, 30), "#FFB3C6AA", sw=6, stroke=PINK),
    P("M282,272 Q300,262 318,272", None, stroke=PINK, sw=6),
])

# ---------------------------------------------------------------- backgrounds (layer 0, no outline)
def B(d, fill, **kw):
    kw.setdefault("stroke", None)
    return P(d, fill, 0, **kw)


FULL = "M0,0 L600,0 L600,1000 L0,1000 Z"
cloud = lambda x, y, s=1: [B(ellipse(x + dx * s, y + dy * s, r * s), WHITE) for dx, dy, r in ((0, 0, 40), (40, -15, 45), (85, 0, 38))]

item("background", "castle", "Lâu đài", "Castle", 0, [
    B(FULL, "#FFE3F1"), *cloud(40, 120), *cloud(420, 200, 0.8),
    B("M110,760 L110,420 L170,420 L170,520 L240,520 L240,360 L360,360 L360,520 L430,520 L430,420 L490,420 L490,760 Z", "#D9C8F5"),
    B("M100,420 L140,330 L180,420 Z", "#FF9CC9"), B("M420,420 L460,330 L500,420 Z", "#FF9CC9"),
    B("M230,360 L300,250 L370,360 Z", "#FF9CC9"),
    B("M270,760 L270,650 C270,610 330,610 330,650 L330,760 Z", "#B49BE0"),
    B("M0,760 L600,760 L600,1000 L0,1000 Z", "#BDE8C0"),
])
item("background", "garden", "Vườn hoa", "Flower garden", 0, [
    B(FULL, "#CDEBFF"), B(ellipse(500, 110, 55), "#FFE066"), *cloud(60, 150),
    B("M0,760 C150,690 300,720 600,700 L600,1000 L0,1000 Z", "#A6E3A1"),
    *[p for x, y, c in ((60, 820, "#FF8FC7"), (150, 900, "#FFD84D"), (470, 850, "#B57BFF"), (550, 930, "#FF8FC7"), (90, 960, "#7FA8FF"))
      for p in flower(x, y, 16, c, "#FFF3B0")],
])
item("background", "stage", "Sân khấu", "Stage", 0, [
    B(FULL, "#3B2A5C"),
    B("M150,0 L60,820 L300,820 Z", "#FFF3B055"), B("M450,0 L300,820 L540,820 Z", "#FFF3B055"),
    B("M0,820 L600,820 L600,1000 L0,1000 Z", "#8A5CC9"),
    B("M0,0 L90,0 C70,300 100,600 60,1000 L0,1000 Z", "#E8435F"),
    B("M600,0 L510,0 C530,300 500,600 540,1000 L600,1000 Z", "#E8435F"),
    *[B(star(x, y, 10), "#FFE066") for x, y in ((200, 90), (300, 60), (400, 110), (260, 180), (360, 200))],
])
item("background", "night", "Bầu trời sao", "Starry sky", 0, [
    B(FULL, "#2C3470"), B(ellipse(470, 130, 55), "#FFF2A8"), B(ellipse(495, 115, 50), "#2C3470"),
    *[B(star(x, y, s), "#FFE066") for x, y, s in ((80, 90, 12), (200, 160, 8), (330, 70, 10), (120, 300, 7), (520, 320, 9), (420, 250, 6), (60, 480, 8))],
    B("M0,800 C200,720 400,760 600,720 L600,1000 L0,1000 Z", "#24305E"),
])
item("background", "sea", "Đáy biển", "Under the sea", 0, [
    B(FULL, "#7FD3F0"), B("M120,0 L200,0 L120,700 L60,700 Z", "#FFFFFF33"), B("M400,0 L470,0 L420,700 L370,700 Z", "#FFFFFF33"),
    B("M0,840 C200,810 400,830 600,810 L600,1000 L0,1000 Z", "#F5DFA8"),
    B("M60,850 C30,760 90,700 60,600 C100,700 50,760 80,850 Z", "#4FBF8A"),
    B("M540,850 C510,740 570,680 540,560 C590,680 530,750 560,850 Z", "#4FBF8A"),
    *[B(ellipse(x, y, r), "#FFFFFF88") for x, y, r in ((100, 300, 12), (120, 250, 8), (500, 420, 14), (480, 360, 9), (90, 520, 7))],
    B(heart(480, 930, 14), "#FF9CC9"),
])
item("background", "tet", "Phố Tết", "Tết street", 0, [
    B(FULL, "#FFE0B0"),
    *[B(f"M{x},0 L{x},75", None, stroke="#7B4A2E", sw=4) for x in (90, 300, 510)],
    *[B(p, c) for x in (90, 300, 510) for p, c in (
        (ellipse(x, 110, 45, 38), "#E8434F"),
        (f"M{x - 8},148 L{x + 8},148 L{x + 4},200 L{x - 4},200 Z", "#FFD84D"))],
    B("M0,420 C80,400 140,330 200,320", None, stroke="#7B4A2E", sw=10),
    *[p for x, y in ((40, 410), (100, 380), (160, 335), (200, 318)) for p in flower(x, y, 11, "#FFD84D", "#FF9F43")],
    B("M0,840 L600,840 L600,1000 L0,1000 Z", "#F2B880"),
])

# ================================================================ more items (2026-12-06)
def lay(paths, layer):
    for p in paths:
        p.layer = layer
    return paths


def dots(pts, r=6, c=WHITE, **kw):
    return [P(ellipse(x, y, r), c, sw=2, **kw) for x, y in pts]


SLEEVE_SHORT = "M246,404 C222,414 206,450 200,488 L244,494 C248,470 254,452 264,440 Z"
SLEEVE_LONG = "M248,404 C222,414 206,456 194,588 L226,594 C232,520 248,470 264,440 Z"
CUFF = "M192,578 L228,584 L226,600 L190,594 Z"
PANTS = "M238,548 L362,548 L364,650 L348,882 L304,882 L300,668 L296,882 L252,882 L236,650 Z"
SHORTS = "M238,548 L362,548 L368,705 L306,705 L300,668 L294,705 L232,705 Z"
TEE = "M243,402 C275,418 325,418 357,402 L366,605 L234,605 Z"
NECK = "M272,408 C285,424 315,424 328,408"
RAINBOW = ["#FF6B6B", "#FFA94D", "#FFE066", "#8CE99A", "#74C0FC", "#B197FC"]

# ---- hair
item("hair", "bob", "Tóc ngắn", "Short bob", 10, [
    T("M172,250 C164,150 230,108 300,108 C370,108 436,150 428,250 C434,300 430,350 418,385 "
      "C390,396 210,396 182,385 C170,350 166,300 172,250 Z"),
    T("M180,250 C170,150 230,112 300,112 C370,112 430,150 420,250 C412,222 402,206 386,200 "
      "L214,200 C198,206 188,222 180,250 Z", 70),
], "#2E2A3A")

item("hair", "pigtails", "Tóc buộc hai bên", "Pigtails", 10, [
    *both(T, "M196,196 C120,200 92,300 112,410 C122,465 140,500 160,525 C168,470 150,400 166,330 "
             "C176,286 196,250 206,228 Z"),
    *both(S, "M140,300 C126,360 132,420 146,470", sw=3),
    T(CAP), *both(P, ellipse(194, 214, 15, 19), "#FF7FB0", 72, sw=3),
    T(FRINGE, 70),
], "#7B4A2E")

item("hair", "topknot", "Tóc búi cao", "Top bun", 10, [
    T(ellipse(300, 88, 62, 50)), S("M262,84 Q300,56 338,84", sw=3), S("M270,108 Q300,88 330,108", sw=3),
    T(CAP), T(SWEPT, 70), *lay(flower(360, 132, 10, "#FFB3C6", "#FFD84D"), 72),
], "#FF8FC7")

wavy = "M300,130 C240,128 186,160 178,240"
y = 240
for i in range(8):
    x = 152 if i % 2 == 0 else 170
    wavy += f" Q{x - 24},{y + 25} {x},{y + 50}"
    y += 50
wavy += " C200,662 260,652 300,642 Z"
item("hair", "wavy", "Tóc lượn sóng", "Wavy hair", 10, [
    *both(T, wavy), *both(S, "M200,420 Q180,470 200,520 Q220,570 200,620", sw=3),
    T(FRINGE, 70),
], "#F2C75C")

# ---- outfits (tinted part = the main color the child can change)
def frilly(cx, cy, rx, ry, n=28):
    pts = [(cx + rx * (1 if k % 2 == 0 else 0.86) * math.cos(2 * math.pi * k / n),
            cy + ry * (1 if k % 2 == 0 else 0.86) * math.sin(2 * math.pi * k / n)) for k in range(n)]
    return "M" + " L".join(f"{x:.1f},{y:.1f}" for x, y in pts) + " Z"


item("dress", "tutu", "Váy múa ba lê", "Ballet tutu", 50, [
    T(BODICE), S(frilly(300, 612, 142, 52)), T(frilly(300, 594, 122, 40, 24)),
    P("M238,548 L362,548 L363,566 L237,566 Z", WHITE, sw=3),
    *[P(star(x, y, 7), WHITE, sw=2) for x, y in ((230, 600), (300, 612), (370, 600), (265, 580), (335, 580))],
    *puffs(r=(18, 14)),
], "#FFB3D9")

item("dress", "wedding", "Váy cưới", "Wedding dress", 50, [
    T("M236,548 L364,548 C440,670 490,800 500,900 C390,925 210,925 100,900 C110,800 160,670 236,548 Z"),
    *[S(" ".join([f"M{300 - w},{y}"] + [f"Q{300 - w + (k + 0.5) * 2 * w / 6:.0f},{y + 22} {300 - w + (k + 1) * 2 * w / 6:.0f},{y}"
                                         for k in range(6)]), sw=3)
      for y, w in ((680, 112), (790, 160))],
    T(BODICE), P("M262,412 C280,440 300,428 300,428 C300,428 320,440 338,412", None, sw=3),
    *dots(((270, 460), (300, 470), (330, 460), (285, 500), (315, 500), (300, 530)), r=5),
    *puffs(r=(30, 24)),
], "#FFF8F0")

bands = []
for i, c in enumerate(RAINBOW):
    y0, y1 = 548 + i * 46, 548 + (i + 1) * 46
    w0, w1 = 64 + (y0 - 548) * 0.55, 64 + (y1 - 548) * 0.55
    bands.append(P(f"M{300 - w0:.0f},{y0} L{300 + w0:.0f},{y0} L{300 + w1:.0f},{y1} L{300 - w1:.0f},{y1} Z", c, sw=3))
item("dress", "rainbow", "Váy cầu vồng", "Rainbow dress", 50, [
    *bands, T(BODICE), *puffs(r=(22, 18)), P(heart(300, 480, 16), "#FF6B6B", sw=3),
], "#FFFFFF")

item("dress", "teeskirt", "Áo thun và chân váy", "T-shirt and skirt", 50, [
    P(TEE, WHITE), P(NECK, None, sw=3), P(heart(300, 486, 22), PINK, sw=3),
    *both(P, SLEEVE_SHORT, WHITE, 58),
    T("M234,585 L366,585 L405,730 L195,730 Z"),
    *[S(f"M{x0},600 L{x1},728", sw=3) for x0, x1 in ((266, 246), (300, 300), (334, 354))],
    T("M232,578 L368,578 L368,600 L232,600 Z"),
], "#FF8FC7")

item("dress", "overalls", "Quần yếm", "Overalls", 50, [
    P(TEE, "#FFF3B0"), *[P(f"M248,{y} L352,{y}", None, stroke="#FFB84D", sw=6) for y in (440, 470)],
    *both(P, SLEEVE_SHORT, "#FFF3B0", 58),
    T(SHORTS), T("M266,470 L334,470 L336,560 L264,560 Z"),
    *both(T, "M248,410 L262,404 L282,472 L268,472 Z"),
    *both(P, ellipse(274, 480, 6), GOLD, sw=2),
    S("M284,500 L316,500 L316,528 L284,528 Z", sw=3),
], "#5FA8F0")

item("dress", "sport", "Đồ thể thao", "Sportswear", 50, [
    S(SHORTS), *both(P, "M236,612 L244,612 L246,702 L236,702 Z", WHITE, sw=2),
    T(TEE), P(NECK, None, sw=3), P(star(300, 492, 26), WHITE, sw=3),
    *both(T, SLEEVE_SHORT, 58), *both(P, "M201,476 L245,482 L244,494 L200,488 Z", WHITE, 58, sw=2),
], "#7FD6FF")

item("dress", "pajamas", "Đồ ngủ", "Pajamas", 50, [
    T(PANTS), *both(S, "M254,858 L298,858 L298,882 L252,882 Z", sw=3),
    T(TEE), P(NECK, None, sw=3),
    P("M318,452 C298,456 290,490 312,506 C290,510 276,488 282,470 C288,456 304,450 318,452 Z", "#FFE066", sw=3),
    *dots(((262, 450), (340, 520), (270, 560), (320, 580), (275, 650), (328, 690), (276, 760), (324, 800), (272, 830), (330, 620))),
    *both(T, SLEEVE_LONG, 58), *both(S, CUFF, 58, sw=3),
], "#B9A3F5")

item("dress", "swimsuit", "Đồ bơi", "Swimsuit", 50, [
    T("M246,410 C270,428 330,428 354,410 L364,560 L364,656 C334,660 316,680 300,688 C284,680 266,660 236,656 L236,560 Z"),
    S("M232,560 Q249,600 266,566 Q283,600 300,566 Q317,600 334,566 Q351,600 368,560 L364,548 L236,548 Z"),
    *dots(((270, 470), (330, 470), (300, 510), (265, 625), (335, 625), (300, 645))),
], "#FF7F9F")

item("dress", "coat", "Áo khoác mùa đông", "Winter coat", 50, [
    P(PANTS, "#5B4A70", 49),
    T("M243,402 C275,414 325,414 357,402 L382,720 L218,720 Z"), S("M300,430 L300,705", sw=3),
    P("M212,704 Q230,724 248,704 Q266,724 284,704 Q300,724 316,704 Q334,724 352,704 Q370,724 388,704 "
      "L392,740 Q374,756 356,740 Q338,756 320,740 Q300,756 280,740 Q262,756 244,740 Q226,756 208,740 Z", WHITE, sw=3),
    P("M238,398 C270,430 330,430 362,398 L366,424 C330,456 270,456 234,424 Z", WHITE, sw=3),
    *both(P, ellipse(284, 500, 7), GOLD, sw=2), *both(P, ellipse(284, 580, 7), GOLD, sw=2),
    *both(T, SLEEVE_LONG, 58), *both(P, CUFF, WHITE, 58, sw=3),
], "#E8435F")

item("dress", "doctor", "Áo bác sĩ", "Doctor's coat", 50, [
    P(PANTS, "#5FA8F0", 49), P("M268,404 L300,456 L332,404 Z", "#7FD6FF", sw=3),
    *both(T, "M243,402 L270,404 L300,456 L300,780 L230,780 Z"),
    *both(S, "M243,402 L270,404 L292,470 L262,476 Z", sw=3),
    P("M316,520 L352,520 L352,556 L316,556 Z", WHITE, sw=3),
    P("M330,526 L338,526 L338,534 L346,534 L346,542 L338,542 L338,550 L330,550 L330,542 L322,542 L322,534 L330,534 Z",
      "#E8434F", sw=2),
    *dots(((290, 520), (290, 600), (290, 680)), r=5),
    *both(T, SLEEVE_LONG, 58),
], "#F4F7FF")

# ---- shoes
item("shoes", "sandals", "Dép xăng-đan", "Sandals", 40, [
    *both(T, ellipse(274, 914, 28, 8)),
    *both(T, "M252,904 C262,888 286,888 296,904 L292,911 C284,898 264,898 256,911 Z"),
    *both(P, ellipse(274, 893, 6), "#FFFFFF", sw=2),
], "#FFB84D")
item("shoes", "ballet", "Giày múa ba lê", "Ballet shoes", 40, [
    *both(P, "M262,898 L290,868 M288,898 L260,868 M262,866 L288,842", None, stroke="#FF8FB8", sw=4),
    *both(T, ellipse(274, 906, 26, 14)), *both(P, heart(274, 900, 5), "#FF8FB8", sw=2),
], "#FFC8DD")
item("shoes", "bunny", "Dép thỏ", "Bunny slippers", 40, [
    *both(T, ellipse(262, 882, 7, 17)), *both(T, ellipse(286, 882, 7, 17)),
    *both(P, ellipse(262, 884, 3, 10), "#FFB3C6", stroke=None), *both(P, ellipse(286, 884, 3, 10), "#FFB3C6", stroke=None),
    *both(T, ellipse(274, 905, 32, 17)),
    *both(P, ellipse(265, 902, 3), OL, stroke=None), *both(P, ellipse(283, 902, 3), OL, stroke=None),
    *both(P, ellipse(274, 910, 4, 3), "#FF8FB8", stroke=None),
], "#F4F0FF")
item("shoes", "skates", "Giày patin", "Roller skates", 40, [
    *both(T, "M256,850 L292,850 L298,914 L250,914 C246,890 250,870 256,850 Z"),
    *both(P, "M262,866 L286,866 M262,882 L288,882", None, stroke=WHITE, sw=4),
    *both(P, "M246,912 L302,912 L302,920 L246,920 Z", "#D9DCE8", sw=3),
    *both(P, ellipse(258, 928, 8), "#FFD84D", sw=3), *both(P, ellipse(290, 928, 8), "#FFD84D", sw=3),
], "#B57BFF")

# ---- accessories
fc = []
for i, a in enumerate(range(200, 341, 20)):
    r = math.radians(a)
    x, y = 300 + 136 * math.cos(r), 258 + 130 * math.sin(r)
    fc += [P(ellipse(x + 16 * math.cos(r + 1.6), y + 16 * math.sin(r + 1.6), 9, 6), "#7CCB6A", sw=2)]
    fc += flower(round(x), round(y), 10, ("#FF8FC7", "#FFD84D", "#B57BFF", "#7FA8FF")[i % 4], "#FFF3B0")
item("accessory", "flowercrown", "Vòng hoa", "Flower crown", 80, fc)
item("accessory", "sunhat", "Mũ rộng vành", "Sun hat", 80, [
    P(ellipse(300, 150, 186, 32), "#F5D58A"), P("M214,152 C214,60 386,60 386,152 Z", "#F5D58A"),
    P("M216,126 C260,116 340,116 384,126 L386,146 C340,138 260,138 214,146 Z", PINK, sw=3),
    *flower(372, 132, 10, WHITE, "#FFD84D"),
])
item("accessory", "catears", "Bờm tai mèo", "Cat ears", 75, [
    *both(P, "M198,172 L206,76 L264,128 Z", "#2E2A3A"), *both(P, "M212,152 L216,104 L246,130 Z", "#FFB3C6", sw=2),
    P("M188,200 C196,120 404,120 412,200", None, stroke="#2E2A3A", sw=10),
])
item("accessory", "bouquet", "Bó hoa", "Bouquet", 60, [
    *[P(ellipse(x, y, 10, 6), "#7CCB6A", sw=2) for x, y in ((168, 590), (238, 586))],
    *[p for x, y, c in ((180, 560, "#FF8FC7"), (222, 556, "#FFD84D"), (201, 534, "#B57BFF"), (200, 576, "#FF6B6B"))
      for p in flower(x, y, 12, c, "#FFF3B0")],
    P("M172,588 L236,588 L212,660 L196,660 Z", "#FFF3B0"),
    P("M190,612 Q204,626 218,612 L206,628 Z", PINK, sw=2),
])
item("accessory", "umbrella", "Cái ô", "Umbrella", 60, [
    P("M392,604 L392,110", None, stroke="#5B4A70", sw=7),
    P("M392,604 C392,644 358,644 358,614", None, stroke="#5B4A70", sw=7),
    P("M262,120 C268,20 516,20 522,120 Q489,100 457,120 Q424,100 392,120 Q359,100 327,120 Q294,100 262,120 Z", "#7FA8FF", 85),
    P("M392,30 Q348,60 327,120 M392,30 Q436,60 457,120", None, 85, sw=3),
    P(ellipse(392, 26, 7), GOLD, 85, sw=2),
])
item("accessory", "teddy", "Gấu bông", "Teddy bear", 52, [
    *[P(ellipse(x, 584, 11), "#C68B59") for x in (156, 200)],
    P(ellipse(178, 668, 36, 42), "#C68B59"), P(ellipse(178, 676, 18, 20), "#F5E1C8", sw=3),
    P(ellipse(178, 610, 30), "#C68B59"), P(ellipse(178, 622, 13, 10), "#F5E1C8", sw=3),
    *[P(ellipse(x, 604, 3.5), OL, stroke=None) for x in (167, 189)], P(ellipse(178, 617, 4, 3), OL, stroke=None),
    P(heart(178, 676, 8), PINK, sw=2),
])
item("accessory", "balloon", "Bóng bay", "Balloon", 60, [
    P("M392,604 C420,520 380,430 448,350", None, stroke="#5B4A70", sw=3),
    P(ellipse(450, 290, 48, 58), PINK, 85), P("M442,352 L458,352 L450,340 Z", PINK, 85, sw=3),
    P(ellipse(432, 266, 9, 15), "#FFFFFFAA", 85, stroke=None),
])
item("accessory", "scarf", "Khăn quàng", "Scarf", 65, [
    P("M318,420 L340,418 L354,520 L326,524 Z", "#E8434F"),
    P("M326,524 L354,520 L356,532 L328,536 Z", WHITE, sw=3),
    P("M262,394 C285,410 315,410 338,394 L346,420 C315,434 285,434 254,420 Z", "#E8434F"),
    P("M268,414 L276,402 M300,420 L300,408 M332,414 L324,402", None, stroke=WHITE, sw=4),
])
item("accessory", "veil", "Khăn voan cô dâu", "Bridal veil", 5, [
    P("M220,150 C120,300 90,600 80,880 C220,910 380,910 520,880 C510,600 480,300 380,150 Z", "#FFE8F3AA",
      stroke="#D7B8E8", sw=4),
    *[P(f"M{x},{y} Q{x + 10},{y + 14} {x + 20},{y}", None, stroke="#D7B8E8", sw=3) for x, y in ((110, 860), (200, 880), (380, 880), (470, 860))],
    *lay(flower(300, 124, 9, WHITE, "#FFD3E8") + flower(256, 134, 7, WHITE, "#FFD3E8") + flower(344, 134, 7, WHITE, "#FFD3E8"), 80),
])
item("accessory", "stethoscope", "Ống nghe", "Stethoscope", 65, [
    P("M262,400 C268,424 332,424 338,400", None, stroke="#5B4A70", sw=6),
    P("M266,420 C250,460 256,510 290,524 C322,534 342,504 336,474", None, stroke="#5B4A70", sw=6),
    P(ellipse(336, 466, 14), "#D9DCE8", sw=3),
])

# ---- places
item("background", "beach", "Bãi biển", "Beach", 0, [
    B(FULL, "#BFE9FF"), B(ellipse(480, 120, 50), "#FFE066"), *cloud(50, 160),
    B("M0,560 L600,560 L600,790 L0,790 Z", "#4FB8E0"),
    *[B(f"M{x},{y} Q{x + 20},{y - 12} {x + 40},{y}", None, stroke=WHITE, sw=4)
      for x, y in ((40, 620), (180, 690), (380, 640), (500, 730), (260, 600), (90, 740))],
    B("M420,540 L476,540 L464,558 L432,558 Z", "#E8434F"), B("M446,538 L446,466 L478,534 Z", WHITE),
    B("M0,770 C200,745 400,780 600,755 L600,1000 L0,1000 Z", "#F8E2A8"),
    B(star(90, 900, 28), "#FF9F6B", stroke="#E07A45", sw=3),
    B(ellipse(510, 925, 26, 20), "#FFC8DD", stroke="#E89AB8", sw=3),
])
tree = lambda x, y: [B(f"M{x - 8},{y} L{x + 8},{y} L{x + 8},{y + 26} L{x - 8},{y + 26} Z", "#8B5E3C"),
                     B(f"M{x - 48},{y} L{x + 48},{y} L{x},{y - 90} Z", "#4FA37A"),
                     B(f"M{x - 36},{y - 50} L{x + 36},{y - 50} L{x},{y - 130} Z", "#5DB88A")]
item("background", "snow", "Trời tuyết", "Snowy day", 0, [
    B(FULL, "#CFE3F7"), *tree(80, 740), *tree(170, 700), *tree(540, 690),
    B("M0,760 C150,720 300,760 600,730 L600,1000 L0,1000 Z", WHITE, stroke="#B8C6DD", sw=3),
    B(ellipse(500, 850, 46), WHITE, stroke="#B8C6DD", sw=3), B(ellipse(500, 780, 34), WHITE, stroke="#B8C6DD", sw=3),
    *[B(ellipse(x, 772, 4), OL) for x in (488, 512)], B("M500,782 L528,788 L500,794 Z", "#FF9F43"),
    B("M470,806 C490,818 510,818 530,806 L532,816 C510,830 490,830 468,816 Z", "#E8434F"),
    *[B(ellipse(x, y, r), WHITE) for x, y, r in ((60, 80, 6), (160, 200, 5), (280, 60, 7), (390, 150, 5), (520, 90, 6),
                                               (100, 380, 5), (470, 330, 7), (300, 260, 4), (40, 560, 6), (560, 480, 5))],
])
item("background", "rainbow", "Cầu vồng", "Rainbow", 0, [
    B(FULL, "#DDF3FF"),
    *[B(f"M{300 - r},660 C{300 - r},{660 - 1.33 * r:.0f} {300 + r},{660 - 1.33 * r:.0f} {300 + r},660", None, stroke=c, sw=30)
      for r, c in zip(range(270, 100, -29), RAINBOW)],
    B("M0,700 C200,660 400,690 600,670 L600,1000 L0,1000 Z", "#A6E3A1"),
    *cloud(-10, 650, 1.1), *cloud(460, 650, 1.1),
    *[p for x, y, c in ((80, 880, "#FF8FC7"), (520, 900, "#FFD84D"), (300, 960, "#B57BFF")) for p in flower(x, y, 14, c, "#FFF3B0")],
])
item("background", "bedroom", "Phòng ngủ", "Bedroom", 0, [
    B(FULL, "#FFE9F2"), *[B(f"M{x},0 L{x + 30},0 L{x + 30},780 L{x},780 Z", "#FFDDEB") for x in range(0, 600, 60)],
    B("M380,120 L540,120 L540,320 L380,320 Z", "#2C3470", stroke=WHITE, sw=12),
    B("M460,120 L460,320 M380,220 L540,220", None, stroke=WHITE, sw=8),
    B(ellipse(420, 170, 20), "#FFF2A8"), B(star(505, 270, 12), "#FFE066"),
    B("M0,780 L600,780 L600,1000 L0,1000 Z", "#E8C9A8"),
    *[B(f"M0,{y} L600,{y}", None, stroke="#D4B08C", sw=3) for y in (840, 910, 970)],
    B("M10,620 C10,540 170,540 170,620 L170,800 L10,800 Z", "#B57BFF"),
    B("M10,700 L250,700 L250,800 L10,800 Z", "#FF8FC7"), B(ellipse(70, 690, 50, 22), WHITE, stroke="#E6E9F5", sw=3),
    B(ellipse(300, 920, 200, 46), "#C7A7F2"),
])


# ---------------------------------------------------------------- write
def write():
    index = []
    for slot, items in ITEMS.items():
        d = OUT / slot
        d.mkdir(parents=True, exist_ok=True)
        for f in d.glob("*.svg"):
            f.unlink()
        for id, vi, en, layer, color, paths in items:
            attrs = f'data-vi="{vi}" data-en="{en}"' + (f' data-color="{color}"' if color else "")
            body = "\n".join(p.svg(layer) for p in paths)
            (d / f"{id}.svg").write_text(
                f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 600 1000" {attrs}>\n{body}\n</svg>\n', encoding="utf-8")
        index.append(f"{slot}={','.join(i[0] for i in items)}")
    (OUT / "index.properties").write_text("\n".join(index) + "\n", encoding="utf-8")


def preview():
    """Contact sheet of a few outfits for eyeballing (build/content/fashion.png)."""
    import io
    import resvg_py
    from PIL import Image
    get = {s: {i[0]: i for i in v} for s, v in ITEMS.items()}

    def outfit(bg, hair, dress, shoes, acc):
        chosen = [get["background"][bg], get["body"]["princess"], get["hair"][hair], get["dress"][dress], get["shoes"][shoes]]
        chosen += [get["accessory"][a] for a in acc]
        parts = []
        for id, vi, en, layer, color, paths in chosen:
            for p in paths:
                if p.data.get("blink") == "closed":
                    continue
                fill = p.fill
                if p.cls == "tint":
                    fill = color
                elif p.cls == "tint-shade":
                    c = int(color[1:], 16)
                    fill = "#%02X%02X%02X" % tuple(int(((c >> s) & 255) * 0.8) for s in (16, 8, 0))
                q = P(p.d, fill, p.layer if p.layer is not None else layer, "", p.stroke, p.sw)
                parts.append((q.layer, len(parts), q))
        parts.sort(key=lambda t: (t[0], t[1]))
        svg = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 600 1000">' + "".join(
            re.sub(r'(fill|stroke)="(#[0-9A-Fa-f]{6})([0-9A-Fa-f]{2})"',
                   lambda m: f'{m[1]}="{m[2]}" {m[1]}-opacity="{int(m[3], 16) / 255:.2f}"', q.svg(0)) for _, _, q in parts) + "</svg>"
        return Image.open(io.BytesIO(bytes(resvg_py.svg_to_bytes(svg_string=svg, width=300, height=500))))

    looks = [("castle", "long", "gown", "glass", ["crown", "necklace"]),
             ("stage", "braid", "stage", "boots", ["mic"]),
             ("garden", "buns", "flower", "flats", ["bow", "purse"]),
             ("sea", "curly", "mermaid", "flats", ["glasses"]),
             ("night", "ponytail", "fairy", "sneakers", ["wings", "wand"]),
             ("tet", "long", "aodai", "heels", []),
             ("castle", "curly", "princess", "heels", ["crown", "wand"]),
             ("night", "braid", "star", "sneakers", ["wings"]),
             ("stage", "topknot", "tutu", "ballet", ["bouquet"]),
             ("castle", "wavy", "wedding", "glass", ["veil", "flowercrown", "bouquet"]),
             ("rainbow", "pigtails", "rainbow", "sandals", ["balloon"]),
             ("garden", "bob", "teeskirt", "skates", ["catears", "teddy"]),
             ("beach", "ponytail", "swimsuit", "sandals", ["sunhat"]),
             ("snow", "long", "coat", "boots", ["scarf"]),
             ("bedroom", "buns", "pajamas", "bunny", ["teddy"]),
             ("garden", "pigtails", "overalls", "sneakers", ["umbrella"]),
             ("castle", "bob", "doctor", "sneakers", ["stethoscope"]),
             ("beach", "curly", "sport", "skates", ["glasses"])]
    sheet = Image.new("RGBA", (300 * 6, 500 * 3), "white")
    for i, look in enumerate(looks):
        sheet.paste(outfit(*look), ((i % 6) * 300, (i // 6) * 500))
    out = ROOT / "build/content/fashion.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(out)
    print("preview", out)


if __name__ == "__main__":
    write()
    preview()
