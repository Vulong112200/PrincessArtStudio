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
             ("night", "braid", "star", "sneakers", ["wings"])]
    sheet = Image.new("RGBA", (300 * 4, 500 * 2), "white")
    for i, look in enumerate(looks):
        sheet.paste(outfit(*look), ((i % 4) * 300, (i // 4) * 500))
    out = ROOT / "build/content/fashion.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(out)
    print("preview", out)


if __name__ == "__main__":
    write()
    preview()
