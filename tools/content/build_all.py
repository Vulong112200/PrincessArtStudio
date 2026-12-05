r"""Build all bundled content from tools/content/*.csv.

Usage:  tools\.venv\Scripts\python tools\content\build_all.py [--force] [--theme princess,ocean] [--only id1,id2]

Outputs into app/src/main/assets/ (see docs/ASSET_GUIDELINES.md) and review sheets into build/content/.
Downloads Noto Emoji SVGs on first use into third_party/noto-emoji/svg/ (cached, committed).
"""
import argparse
import csv
import io
import re
import sys
import time
import urllib.error
import urllib.request
from pathlib import Path

import numpy as np
import resvg_py
from scipy import ndimage
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, str(Path(__file__).parent))
from segment import _lab, line_rgba, segment  # noqa: E402
from scenes import H as SCENE_H, SCENES, W as SCENE_W  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
TOOLS = ROOT / "tools" / "content"
ASSETS = ROOT / "app" / "src" / "main" / "assets"
NOTO = ROOT / "third_party" / "noto-emoji" / "svg"
ART = TOOLS / "art"
OUT_REVIEW = ROOT / "build" / "content"
NOTO_URL = "https://raw.githubusercontent.com/googlefonts/noto-emoji/main/2D/svg/emoji_u{}.svg"

PAGE_SINGLE = 1000          # output size of single-object pages
SCENE_SCALE = 1.3          # objects in scenes are drawn this much bigger than listed
DECOR_L = 22                # regions darker than this (Lab L*) stay pre-painted (eyes, noses)

UI_ICONS = {
    "draw": "noto:1f58d", "color": "noto:1f3a8", "fashion": "noto:1f457", "gallery": "noto:1f5bc",
    "crown": "noto:1f451", "sparkles": "noto:2728", "brush": "noto:1f58c", "pencil": "noto:270f",
    "rainbow": "noto:1f308", "glitter": "noto:2728", "sponge": "noto:1f9fd", "star": "noto:2b50",
    "abc": "noto:1f524", "numbers": "noto:1f522", "shapes": "noto:1f537", "vietnam": "noto:1fab7",
    "bulb": "noto:1f4a1", "wand": "noto:1fa84", "trophy": "noto:1f3c6", "palette": "noto:1f3a8",
    "home": "noto:1f3e0", "frame": "noto:1f5bc", "lessons": "noto:1f469_200d_1f3a8", "sticker": "noto:1f496",
    "paper": "noto:1f4c4", "dice": "noto:1f3b2", "camera": "noto:1f4f8", "dress": "noto:1f457",
    "hair": "noto:1f487_200d_2640", "shoes": "noto:1f460", "accessory": "noto:1f451", "background": "noto:1f3de",
    "haircolor": "noto:1f3a8",
}

used_sources = {}  # file -> (url, author, license)


# ---------- sources ----------

def noto_path(code: str) -> Path:
    p = NOTO / f"emoji_u{code}.svg"
    if not p.exists():
        NOTO.mkdir(parents=True, exist_ok=True)
        url = NOTO_URL.format(code)
        print("  download", url)
        for attempt in range(4):
            try:
                with urllib.request.urlopen(url, timeout=30) as r:
                    p.write_bytes(r.read())
                break
            except urllib.error.HTTPError:
                raise
            except OSError:
                if attempt == 3:
                    raise
                time.sleep(3 * (attempt + 1))
    used_sources[f"noto-emoji/svg/{p.name}"] = (NOTO_URL.format(code), "Google (Noto Emoji)", "Apache-2.0")
    return p


def src_svg(src: str) -> str | None:
    kind, _, ref = src.partition(":")
    if kind == "noto":
        return noto_path(ref).read_text(encoding="utf-8")
    if kind == "art":
        p = ART / ref
        if not p.exists():
            print(f"  ! missing art {ref} (skipped)")
            return None
        used_sources[f"tools/content/art/{ref}"] = ("(project)", "Princess Art Studio", "project-original")
        return p.read_text(encoding="utf-8")
    raise ValueError(src)


def render(svg_text: str, w: int, h: int) -> Image.Image:
    return Image.open(io.BytesIO(bytes(resvg_py.svg_to_bytes(svg_string=svg_text, width=w, height=h)))).convert("RGBA")


_obj_counter = [0]


def nested(svg_text: str, x, y, size) -> str:
    """Embed a whole SVG as a nested <svg> at (x,y,size), with ids made unique."""
    _obj_counter[0] += 1
    pre = f"o{_obj_counter[0]}_"
    # inline DOCTYPE entities (Illustrator puts namespace URIs in them), the doctype is dropped by nesting
    for name, value in re.findall(r'<!ENTITY\s+(\w+)\s+"([^"]*)"', svg_text):
        svg_text = svg_text.replace(f"&{name};", value)
    root = re.search(r"<svg\b[^>]*>", svg_text, re.S)
    vb = re.search(r'viewBox="([^"]+)"', root.group(0)).group(1)
    inner = svg_text[root.end(): svg_text.rfind("</svg>")]
    inner = re.sub(r'\bid="([^"]+)"', lambda m: f'id="{pre}{m.group(1)}"', inner)
    inner = re.sub(r"url\(#([^)]+)\)", lambda m: f"url(#{pre}{m.group(1)})", inner)
    inner = re.sub(r'href="#([^"]+)"', lambda m: f'href="#{pre}{m.group(1)}"', inner)
    # keep the source's namespace declarations (Illustrator exports use prefixes like i:)
    ns = " ".join(m for m in re.findall(r'xmlns:\w+="[^"]*"', root.group(0)) if not m.startswith("xmlns:xlink"))
    return f'<svg x="{x}" y="{y}" width="{size}" height="{size}" viewBox="{vb}" xmlns:xlink="http://www.w3.org/1999/xlink" {ns}>{inner}</svg>'


def svg_doc(body: str, w, h) -> str:
    return (f'<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" '
            f'width="{w}" height="{h}" viewBox="0 0 {w} {h}">{body}</svg>')


# ---------- coloring pages ----------

def finish_page(line_a, labels, hints, owner=None):
    """Bake very dark regions into the line art, compact labels, compute per-region owner object."""
    h, w = labels.shape
    line_img = line_rgba(line_a)
    keep, decor = [], []
    for r, c in hints.items():
        dark = _lab(np.array([c], np.uint8))[0][0] < DECOR_L
        area = (labels == r).sum()
        small = area < 0.015 * h * w  # big dark areas (a shoe's inside) stay colourable
        tiny = area < 80              # too small for any finger: pre-paint it whatever its color
        (decor if (dark and small) or tiny else keep).append(r)
    if decor:
        arr = np.asarray(line_img).copy()
        for r in decor:
            m = labels == r
            arr[m, :3] = hints[r]
            arr[m, 3] = 255
        line_img = Image.alpha_composite(Image.fromarray(arr, "RGBA"), line_rgba(line_a))
    remap = np.zeros(256, np.uint8)
    new_hints, objs, centers = {}, {}, {}
    boxes = ndimage.find_objects(labels)
    for new, r in enumerate(sorted(keep, key=lambda r: -(labels == r).sum()), 1):
        remap[r] = new
        new_hints[new] = hints[r]
        # most "inside" point of the region: where a color dot / hint goes
        sl = boxes[r - 1]
        d = ndimage.distance_transform_edt(np.pad(labels[sl] == r, 1))[1:-1, 1:-1]
        cy, cx = np.unravel_index(int(d.argmax()), d.shape)
        centers[new] = (sl[1].start + cx, sl[0].start + cy, float(d.max()))
        if owner is not None:
            o = owner[labels == r]
            objs[new] = int(np.bincount(o).argmax())
    return line_img, remap[labels], new_hints, objs, centers


LETTER_FONT = ROOT / "app" / "src" / "main" / "res" / "font" / "baloo2.ttf"
LETTER_COLORS = ["#FF8FB8", "#C8B6FF", "#8FD3FF", "#98F5E1", "#FFD93D", "#FF9F43"]


def letter_page(spec: str, seed: int) -> Image.Image | None:
    """'letter:<glyph>|<src>[|<count>]' → big outlined glyph on the left, picture (or <count> copies) on the right."""
    glyph, src, *count = spec.split("|")
    n = int(count[0]) if count else 1
    t = src_svg(src)
    if t is None:
        return None
    w, h = SCENE_W, SCENE_H
    if n == 1:
        boxes = [(760, 230, 560)]
    else:
        cols = 2 if n <= 4 else 3 if n <= 9 else 4
        rows = -(-n // cols)
        cell = min(780 / cols, 860 / rows)
        boxes = [(560 + (i % cols) * cell + cell * 0.08 + (780 - cols * cell) / 2,
                  70 + (i // cols) * cell + cell * 0.08 + (860 - rows * cell) / 2, cell * 0.84) for i in range(n)]
    pic = render(svg_doc("".join(nested(t, x, y, s) for x, y, s in boxes), w, h), w * 2, h * 2)
    img = Image.new("RGBA", (w * 2, h * 2), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    size = 1500
    f = ImageFont.truetype(str(LETTER_FONT), size)
    try:
        f.set_variation_by_axes([800])
    except Exception:
        pass
    box_w = 1300 if n == 1 else 1000
    l, tp, r, b = d.textbbox((0, 0), glyph, font=f)
    k = min(box_w / (r - l), 1600 / (b - tp))
    f = f.font_variant(size=int(size * k))
    l, tp, r, b = d.textbbox((0, 0), glyph, font=f)
    cx = (100 + box_w / 2)
    d.text((cx - (r - l) / 2 - l, h - (b - tp) / 2 - tp), glyph, font=f,
           fill=LETTER_COLORS[seed % len(LETTER_COLORS)], stroke_width=14, stroke_fill="#4A3B5C")
    return Image.alpha_composite(img, pic)


def build_page(row, force):
    theme, pid, src = row["theme"], row["id"], row["src"]
    out = ASSETS / "coloring" / theme / pid
    if out.joinpath("page.properties").exists() and not force:
        return read_level(out)
    owner = None
    obj_labels = []
    if src.startswith("scene:"):
        bgs, objs = SCENES[src[6:]]
        parts, alone = [], []
        for shape, vi, en in bgs:
            parts.append(shape); alone.append(shape); obj_labels.append((vi, en))
        for osrc, x, y, size, vi, en in objs:
            t = src_svg(osrc)
            if t is None:
                continue
            big = size * SCENE_SCALE  # grow around the centre, keep inside the canvas
            x = min(max(x - (big - size) / 2, 0), SCENE_W - big)
            y = min(max(y - (big - size) / 2, 0), SCENE_H - big)
            n = nested(t, x, y, big)
            parts.append(n); alone.append(n); obj_labels.append((vi, en))
        w, h = SCENE_W, SCENE_H
        colored = render(svg_doc("".join(parts), w, h), w * 2, h * 2)
        # owner map: topmost object covering each pixel (drawn in order)
        owner_full = np.zeros((h, w), np.int32)
        for i, part in enumerate(alone):
            a = np.asarray(render(svg_doc(part, w, h), w, h))[..., 3] > 127
            owner_full[a] = i
        owner = owner_full
    elif src.startswith("letter:"):
        colored = letter_page(src[7:], len(pid))
        if colored is None:
            return None
        w, h = SCENE_W, SCENE_H
    else:
        try:
            t = src_svg(src)
        except OSError as e:
            print(f"  ! {src}: {e} (skipped)")
            return None
        if t is None:
            return None
        w = h = PAGE_SINGLE
        colored = render(t, w * 2, h * 2)
    if owner is None:
        line_a, labels, hints = segment(colored)
    else:
        line_a, labels, hints = segment(colored, min_area_frac=0.0008, line_frac=0.0055)
    line_img, labels, hints, objs, centers = finish_page(line_a, labels, hints, owner)
    n = len(hints)
    level = 1 if n <= 8 else 2 if n <= 20 else 3
    out.mkdir(parents=True, exist_ok=True)
    line_img.save(out / "line.webp", lossless=True, quality=100, method=6)
    Image.fromarray(labels, "L").save(out / "labels.png", optimize=True)
    thumb = colored.copy()
    thumb.thumbnail((320, 320), Image.Resampling.LANCZOS)
    thumb.save(out / "thumb.webp", quality=88)
    props = {"vi": row["vi"], "en": row["en"], "theme": theme, "level": level,
             "fact.vi": row["fact_vi"], "fact.en": row["fact_en"], "width": w, "height": h, "regions": n}
    for r, c in hints.items():
        props[f"region.{r}.hint"] = "#%02X%02X%02X" % c
        cx, cy, rad = centers[r]
        props[f"region.{r}.center"] = f"{cx},{cy},{rad:.0f}"
    for r, o in objs.items():
        props[f"region.{r}.obj"] = o
    for i, (vi, en) in enumerate(obj_labels):
        props[f"obj.{i}.vi"], props[f"obj.{i}.en"] = vi, en
    write_props(out / "page.properties", props)
    review = Image.alpha_composite(Image.new("RGBA", line_img.size, "white"), line_img)
    review.save(OUT_REVIEW / "pages" / f"{theme}__{pid}.png")
    print(f"  page {theme}/{pid}: {n} regions, level {level}")
    return level


def read_level(out: Path):
    for line in out.joinpath("page.properties").read_text(encoding="utf-8").splitlines():
        if line.startswith("level="):
            return int(line[6:])
    return 1


def write_props(path: Path, props: dict):
    """Java .properties, UTF-8 (the app loads it with a UTF-8 Reader)."""
    def esc(s):
        return str(s).replace("\\", "\\\\").replace("\n", "\\n").replace("=", "\\=").replace(":", "\\:")
    path.write_text("".join(f"{k}={esc(v)}\n" for k, v in props.items()), encoding="utf-8")


# ---------- small images ----------

def icon(src: str, size: int, dest: Path):
    try:
        t = src_svg(src)
    except OSError as e:  # 404 / network: report and continue
        print(f"  ! {src}: {e}")
        return False
    if t is None:
        return False
    dest.parent.mkdir(parents=True, exist_ok=True)
    render(t, size, size).save(dest, quality=90, method=6)
    return True


def contact_sheet(theme: str, items):
    tiles = []
    font = ImageFont.load_default(18)
    for pid, level in items:
        p = OUT_REVIEW / "pages" / f"{theme}__{pid}.png"
        if not p.exists():
            continue
        im = Image.open(p).convert("RGB")
        im.thumbnail((260, 200))
        tile = Image.new("RGB", (270, 230), "white")
        tile.paste(im, ((270 - im.width) // 2, 4))
        ImageDraw.Draw(tile).text((6, 206), f"{pid} {'*' * level}", fill=(74, 59, 92), font=font)
        tiles.append(tile)
    if not tiles:
        return
    cols = 6
    sheet = Image.new("RGB", (cols * 270, ((len(tiles) + cols - 1) // cols) * 230), (240, 240, 240))
    for i, t in enumerate(tiles):
        sheet.paste(t, ((i % cols) * 270, (i // cols) * 230))
    sheet.save(OUT_REVIEW / f"sheet_{theme}.png")


# ---------- main ----------

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--force", action="store_true")
    ap.add_argument("--theme", default="")
    ap.add_argument("--only", default="")
    args = ap.parse_args()
    themes_filter = set(filter(None, args.theme.split(",")))
    only = set(filter(None, args.only.split(",")))
    (OUT_REVIEW / "pages").mkdir(parents=True, exist_ok=True)

    themes = list(csv.DictReader(open(TOOLS / "themes.csv", encoding="utf-8")))
    rows = list(csv.DictReader(open(TOOLS / "labels.csv", encoding="utf-8")))

    # themes + icons
    tp = {"order": ",".join(t["id"] for t in themes)}
    for t in themes:
        tp[f"{t['id']}.vi"], tp[f"{t['id']}.en"] = t["vi"], t["en"]
        icon(t["icon"], 192, ASSETS / "themes" / f"{t['id']}.webp")
    (ASSETS / "content").mkdir(parents=True, exist_ok=True)
    write_props(ASSETS / "content" / "themes.properties", tp)
    for name, src in UI_ICONS.items():
        dest = ASSETS / "ui" / f"{name}.webp"
        if not dest.exists() or args.force:
            icon(src, 256, dest)

    # pages + stickers
    index, stickers, by_theme = {}, {}, {}
    for row in rows:
        theme, pid, use = row["theme"], row["id"], row["use"]
        selected = (not themes_filter or theme in themes_filter) and (not only or pid in only)
        if "page" in use:
            level = build_page(row, args.force and selected) if selected else (
                read_level(ASSETS / "coloring" / theme / pid) if (ASSETS / "coloring" / theme / pid / "page.properties").exists() else None)
            if level is not None:
                key = f"{theme}/{pid}"
                index[f"{key}.vi"], index[f"{key}.en"], index[f"{key}.level"] = row["vi"], row["en"], level
                by_theme.setdefault(theme, []).append((pid, level))
        if "sticker" in use:
            dest = ASSETS / "stickers" / theme / f"{pid}.webp"
            if (not dest.exists() or (args.force and selected)) and not icon(row["src"], 256, dest):
                continue
            if row["src"].startswith("noto:"):
                noto_path(row["src"][5:])  # record source
            stickers[f"{theme}/{pid}.vi"], stickers[f"{theme}/{pid}.en"] = row["vi"], row["en"]

    (ASSETS / "coloring").mkdir(parents=True, exist_ok=True)
    write_props(ASSETS / "coloring" / "index.properties", index)
    (ASSETS / "stickers").mkdir(parents=True, exist_ok=True)
    write_props(ASSETS / "stickers" / "stickers.properties", stickers)
    for theme, items in by_theme.items():
        if not themes_filter or theme in themes_filter:
            contact_sheet(theme, items)

    # make sure every Noto file on disk that we ship is recorded
    for p in sorted(NOTO.glob("*.svg")):
        code = p.stem.removeprefix("emoji_u")
        used_sources.setdefault(f"noto-emoji/svg/{p.name}", (NOTO_URL.format(code), "Google (Noto Emoji)", "Apache-2.0"))
    write_sources()
    print(f"done: {len(index) // 3} pages, {len(stickers) // 2} stickers")


def write_sources():
    rows = [("fonts/Baloo2.ttf", "https://github.com/google/fonts/tree/main/ofl/baloo2", "The Baloo 2 Project Authors (Ek Type)", "OFL-1.1")]
    extra = ROOT / "third_party" / "extra_sources.csv"  # hand-maintained rows (sounds, backgrounds...)
    if extra.exists():
        rows += [tuple(r) for r in list(csv.reader(open(extra, encoding="utf-8")))[1:]]
    rows += [(f, *v) for f, v in sorted(used_sources.items())]
    with open(ROOT / "third_party" / "SOURCES.csv", "w", newline="", encoding="utf-8") as fh:
        wr = csv.writer(fh)
        wr.writerow(["file", "url", "author", "license"])
        wr.writerows(rows)
    lic = {}
    for f, url, author, license_ in rows:
        lic.setdefault((author, license_), []).append(f)
    md = ["# Credits & Licenses\n", "Princess Art Studio works fully offline and contains no ads or tracking.\n"]
    for (author, license_), files in lic.items():
        md.append(f"\n## {author} — {license_}\n{len(files)} file(s)\n")
    md.append("\nNoto Emoji images: Copyright Google LLC, Apache License 2.0 (https://www.apache.org/licenses/LICENSE-2.0). "
              "Baloo 2 font: SIL Open Font License 1.1. Kenney assets: CC0 1.0. "
              "Pictures were converted into coloring pages by this project.\n")
    (ASSETS / "LICENSES.md").write_text("".join(md), encoding="utf-8")


if __name__ == "__main__":
    main()
