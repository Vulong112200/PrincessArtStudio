r"""Backgrounds (drawing paper), tracing cards and lesson thumbnails.

Usage:  tools\.venv\Scripts\python tools\content\build_extras.py
Run after build_all.py (it reuses its helpers and Noto cache).
"""
import csv
import re
import shutil
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont
from scipy import ndimage

sys.path.insert(0, str(Path(__file__).parent))
import build_all as B  # noqa: E402
from scenes import SCENES  # noqa: E402

FONT = B.ROOT / "app" / "src" / "main" / "res" / "font" / "baloo2.ttf"
BG_W, BG_H = 1600, 1000
TRACE = 1000
GUIDE_FILL = (233, 217, 255, 255)
GUIDE_LINE = (160, 124, 240, 255)

BACKGROUNDS = [  # id, scene, vi, en
    ("castle", "castle", "Lâu đài", "Castle"), ("unicorn", "unicorn", "Xứ sở kỳ lân", "Unicorn land"),
    ("stage", "stage", "Sân khấu", "Stage"), ("sea", "sea", "Đáy biển", "Under the sea"),
    ("garden", "garden", "Khu vườn", "Garden"), ("farm", "farm", "Nông trại", "Farm"),
    ("jungle", "jungle", "Rừng xanh", "Jungle"), ("space", "space", "Vũ trụ", "Space"),
    ("city", "city", "Phố phường", "City"), ("trungthu", "trungthu", "Đêm Trung Thu", "Mid-Autumn night"),
    ("birthday", "birthday", "Sinh nhật", "Birthday"), ("sweets", "sweets", "Tiệc bánh", "Sweet party"),
    ("pets", "pets", "Nhà thú cưng", "Pet house"),
]

VI_LETTERS = [  # id, glyph, word vi, word en, sticker
    ("a", "Aa", "Áo", "Dress", "princess/dress"), ("aw", "Ăă", "Ăn bánh", "Eat cake", "sweets/cake"),
    ("aa", "Ââ", "Ấm trà", "Teapot", "princess/teapot"), ("b", "Bb", "Con bò", "Cow", "farm/cow"),
    ("c", "Cc", "Con cá", "Fish", "ocean/fish"), ("d", "Dd", "Con dê", "Goat", "farm/goat"),
    ("dd", "Đđ", "Đèn lồng", "Lantern", "vietnam/lantern"), ("e", "Ee", "Chim én", "Swallow", "garden/bird"),
    ("ee", "Êê", "Con ếch", "Frog", "princess/frog"), ("g", "Gg", "Con gà", "Chicken", "farm/chicken"),
    ("h", "Hh", "Bông hoa", "Flower", "garden/tulip"), ("i", "Ii", "Heo ỉn", "Piglet", "farm/pig"),
    ("k", "Kk", "Cái kẹo", "Candy", "sweets/candy"), ("l", "Ll", "Quả lê", "Pear", "fruits/pear"),
    ("m", "Mm", "Con mèo", "Cat", "pets/cat"), ("n", "Nn", "Cây nấm", "Mushroom", "magic/mushroom"),
    ("o", "Oo", "Con ong", "Bee", "garden/bee"), ("oo", "Ôô", "Ô tô", "Car", "vehicles/car"),
    ("ow", "Ơơ", "Quả ớt", "Chili", "fruits/chili"), ("p", "Pp", "Tô phở", "Pho", "vietnam/pho"),
    ("q", "Qq", "Quả táo", "Apple", "fruits/apple"), ("r", "Rr", "Con rùa", "Turtle", "ocean/turtle"),
    ("s", "Ss", "Ngôi sao", "Star", "popstar/star"), ("t", "Tt", "Con thỏ", "Rabbit", "pets/rabbit"),
    ("u", "Uu", "Đôi ủng", "Boots", "princess/boots"), ("uw", "Ưư", "Điều ước", "Wish", "space/shootingstar"),
    ("v", "Vv", "Con voi", "Elephant", "jungle/elephant"), ("x", "Xx", "Xe đạp", "Bicycle", "vehicles/bicycle"),
    ("y", "Yy", "Yêu thương", "Love", "popstar/heart"),
]
EN_LETTERS = [
    ("a", "Apple", "Quả táo", "fruits/apple"), ("b", "Butterfly", "Bươm bướm", "garden/butterfly"),
    ("c", "Cat", "Con mèo", "pets/cat"), ("d", "Dog", "Con chó", "pets/dog"),
    ("e", "Elephant", "Con voi", "jungle/elephant"), ("f", "Fish", "Con cá", "ocean/fish"),
    ("g", "Giraffe", "Hươu cao cổ", "jungle/giraffe"), ("h", "Heart", "Trái tim", "popstar/heart"),
    ("i", "Ice cream", "Cây kem", "sweets/icecream"), ("j", "Jellyfish", "Con sứa", "ocean/jellyfish"),
    ("k", "Kite", "Con diều", "happydays/kite"), ("l", "Lion", "Sư tử", "jungle/lion"),
    ("m", "Monkey", "Con khỉ", "jungle/monkey"), ("n", "Note", "Nốt nhạc", "popstar/note"),
    ("o", "Octopus", "Bạch tuộc", "ocean/octopus"), ("p", "Panda", "Gấu trúc", "jungle/panda"),
    ("q", "Queen", "Nữ hoàng", "princess/crown"), ("r", "Rabbit", "Con thỏ", "pets/rabbit"),
    ("s", "Star", "Ngôi sao", "popstar/star"), ("t", "Turtle", "Con rùa", "ocean/turtle"),
    ("u", "Unicorn", "Kỳ lân", "magic/unicorn"), ("v", "Violin", "Đàn vi-ô-lông", "popstar/violin"),
    ("w", "Whale", "Cá voi", "ocean/whale"), ("x", "Xmas tree", "Cây thông Noel", "happydays/tree"),
    ("y", "Yo-yo", "Con yo-yo", "happydays/yoyo"), ("z", "Zebra", "Ngựa vằn", "jungle/zebra"),
]
NUM_WORDS = [("Số không", "Zero"), ("Số một", "One"), ("Số hai", "Two"), ("Số ba", "Three"), ("Số bốn", "Four"),
             ("Số năm", "Five"), ("Số sáu", "Six"), ("Số bảy", "Seven"), ("Số tám", "Eight"), ("Số chín", "Nine"), ("Số mười", "Ten")]
NUM_PICS = ["", "fruits/apple", "popstar/star", "garden/butterfly", "ocean/fish", "fruits/strawberry",
            "sweets/cupcake", "garden/ladybug", "happydays/balloon", "pets/paw", "popstar/heart"]
SHAPES = [("circle", "Hình tròn", "Circle"), ("square", "Hình vuông", "Square"), ("triangle", "Hình tam giác", "Triangle"),
          ("rectangle", "Hình chữ nhật", "Rectangle"), ("star", "Ngôi sao", "Star"), ("heart", "Trái tim", "Heart"),
          ("diamond", "Hình thoi", "Diamond"), ("oval", "Hình bầu dục", "Oval")]


def backgrounds():
    props = {"order": ",".join(b[0] for b in BACKGROUNDS)}
    out = B.ASSETS / "backgrounds"
    out.mkdir(parents=True, exist_ok=True)
    for bid, scene, vi, en in BACKGROUNDS:
        bgs, objs = SCENES[scene]
        parts = [s for s, _, _ in bgs]
        for src, x, y, size, _, _ in objs:
            t = B.src_svg(src)
            if t:
                parts.append(B.nested(t, x, y, size * B.SCENE_SCALE))
        doc = B.svg_doc("".join(parts), 1400, 1000).replace('viewBox="0 0 1400 1000"', 'viewBox="0 0 1400 1000" preserveAspectRatio="xMidYMid slice"')
        im = B.render(doc, BG_W, BG_H)
        # wash out so the child's drawing stays the star
        white = Image.new("RGBA", im.size, (255, 255, 255, 255))
        Image.blend(im, white, 0.45).convert("RGB").save(out / f"{bid}.webp", quality=80, method=6)
        props[f"{bid}.vi"], props[f"{bid}.en"] = vi, en
    B.write_props(out / "backgrounds.properties", props)
    print(f"backgrounds: {len(BACKGROUNDS)}")


def font(size):
    f = ImageFont.truetype(str(FONT), size)
    try:
        f.set_variation_by_axes([800])
    except Exception:
        pass
    return f


def glyph_mask(text):
    img = Image.new("L", (TRACE, TRACE), 0)
    d = ImageDraw.Draw(img)
    size = 760 if len(text) == 1 else 560
    f = font(size)
    while True:
        l, t, r, b = d.textbbox((0, 0), text, font=f)
        if r - l < TRACE * 0.86 and b - t < TRACE * 0.8:
            break
        size -= 20
        f = font(size)
    d.text(((TRACE - (r - l)) / 2 - l, (TRACE - (b - t)) / 2 - t), text, font=f, fill=255)
    return np.asarray(img) > 127


def shape_mask(kind):
    img = Image.new("L", (TRACE, TRACE), 0)
    d = ImageDraw.Draw(img)
    c, r = TRACE / 2, 340
    if kind == "circle":
        d.ellipse((c - r, c - r, c + r, c + r), fill=255)
    elif kind == "square":
        d.rectangle((c - 300, c - 300, c + 300, c + 300), fill=255)
    elif kind == "rectangle":
        d.rectangle((c - 400, c - 230, c + 400, c + 230), fill=255)
    elif kind == "triangle":
        d.polygon([(c, c - 360), (c + 400, c + 300), (c - 400, c + 300)], fill=255)
    elif kind == "diamond":
        d.polygon([(c, c - 400), (c + 280, c), (c, c + 400), (c - 280, c)], fill=255)
    elif kind == "oval":
        d.ellipse((c - 420, c - 260, c + 420, c + 260), fill=255)
    elif kind == "star":
        pts = []
        for i in range(10):
            a = np.pi / 2 + i * np.pi / 5
            rr = 420 if i % 2 == 0 else 180
            pts.append((c + rr * np.cos(a), c - rr * np.sin(a) + 30))
        d.polygon(pts, fill=255)
    elif kind == "heart":
        t = np.linspace(0, 2 * np.pi, 200)
        x = 16 * np.sin(t) ** 3
        y = 13 * np.cos(t) - 5 * np.cos(2 * t) - 2 * np.cos(3 * t) - np.cos(4 * t)
        d.polygon([(c + 22 * a, c - 22 * b - 20) for a, b in zip(x, y)], fill=255)
    return np.asarray(img) > 127


def guide_image(mask):
    """Light fill with a dashed lavender outline."""
    out = np.zeros((TRACE, TRACE, 4), np.uint8)
    out[mask] = GUIDE_FILL
    edge = mask & ~ndimage.binary_erosion(mask, iterations=10)
    yy, xx = np.mgrid[0:TRACE, 0:TRACE]
    dashes = ((xx // 22 + yy // 22) % 2) == 0
    out[edge & dashes] = GUIDE_LINE
    return Image.fromarray(out, "RGBA")


def tracing():
    out = B.ASSETS / "tracing"
    if out.exists():
        shutil.rmtree(out)
    props = {}
    sets = {
        "vi": [(i, g, wv, we, pic, 0) for i, g, wv, we, pic in VI_LETTERS],
        "en": [(i, i.upper() + i, f"{word[0]} — {word}", vi, pic, 0) for i, word, vi, pic in EN_LETTERS],
        "num": [(str(n), str(n), NUM_WORDS[n][0], NUM_WORDS[n][1], NUM_PICS[n], n) for n in range(11)],
        "shape": [(k, "", vi, en, "", 0) for k, vi, en in SHAPES],
    }
    for set_id, cards in sets.items():
        (out / set_id).mkdir(parents=True, exist_ok=True)
        props[f"{set_id}.order"] = ",".join(c[0] for c in cards)
        for cid, glyph, wvi, wen, pic, count in cards:
            mask = shape_mask(cid) if set_id == "shape" else glyph_mask(glyph)
            guide_image(mask).save(out / set_id / f"{cid}.webp", lossless=True, method=6)
            small = Image.fromarray((mask * 255).astype(np.uint8)).resize((100, 100), Image.Resampling.BOX)
            small.point(lambda v: 255 if v > 160 else 0).save(out / set_id / f"{cid}.png", optimize=True)
            k = f"{set_id}/{cid}"
            props[f"{k}.glyph"] = glyph
            if set_id == "en":  # English word big, Vietnamese meaning small
                props[f"{k}.vi"], props[f"{k}.en"] = wvi.split(" — ")[1], wen
            else:
                props[f"{k}.vi"], props[f"{k}.en"] = wvi, wen
            props[f"{k}.pic"] = pic
            if count:
                props[f"{k}.count"] = count
    B.write_props(out / "tracing.properties", props)
    print(f"tracing: {sum(len(c) for c in sets.values())} cards")


LESSON_STYLE = "path{fill:none;stroke:#4A3B5C;stroke-width:40;stroke-linecap:round;stroke-linejoin:round}"


def lessons():
    src = B.TOOLS / "lessons"
    out = B.ASSETS / "lessons"
    out.mkdir(parents=True, exist_ok=True)
    rows = list(csv.DictReader(open(src / "lessons.csv", encoding="utf-8")))
    props = {"order": ",".join(r["id"] for r in rows if (src / f"{r['id']}.svg").exists())}
    for r in rows:
        f = src / f"{r['id']}.svg"
        if not f.exists():
            print("  ! missing lesson", r["id"])
            continue
        text = f.read_text(encoding="utf-8")
        steps = {int(s) for s in re.findall(r'data-step="(\d+)"', text)}
        assert steps == set(range(1, len(steps) + 1)), f"{r['id']}: steps {steps}"
        shutil.copy(f, out / f.name)
        import resvg_py, io  # noqa: E401
        png = resvg_py.svg_to_bytes(svg_string=text, width=480, height=300, style_sheet=LESSON_STYLE)
        Image.open(io.BytesIO(bytes(png))).save(out / f"{r['id']}.webp", quality=90)
        props[f"{r['id']}.vi"], props[f"{r['id']}.en"] = r["vi"], r["en"]
    B.write_props(out / "lessons.properties", props)
    print(f"lessons: {props['order'].count(',') + 1 if props['order'] else 0}")


if __name__ == "__main__":
    what = set(sys.argv[1:]) or {"backgrounds", "tracing", "lessons"}
    if "backgrounds" in what:
        backgrounds()
    if "tracing" in what:
        tracing()
    if "lessons" in what:
        lessons()
