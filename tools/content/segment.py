"""Turn a colored illustration into a coloring page: line art + region label map + hint colors.

Approach (ADR-003): segment the colored render by color, so every visible color patch becomes a
fillable region and the borders between patches become the outline. Similar shades (Noto's soft
shading, gradients) are merged first so we do not draw lines through shading.
"""
import numpy as np
from PIL import Image
from scipy import ndimage

LINE_RGB = (0x4A, 0x3B, 0x5C)


def _lab(rgb):
    """sRGB uint8 (...,3) -> CIE Lab float (...,3)."""
    c = rgb.astype(np.float32) / 255.0
    c = np.where(c > 0.04045, ((c + 0.055) / 1.055) ** 2.4, c / 12.92)
    m = np.array([[0.4124, 0.3576, 0.1805], [0.2126, 0.7152, 0.0722], [0.0193, 0.1192, 0.9505]], np.float32)
    xyz = c @ m.T / np.array([0.9505, 1.0, 1.089], np.float32)
    f = np.where(xyz > 0.008856, np.cbrt(xyz), 7.787 * xyz + 16 / 116)
    return np.stack([116 * f[..., 1] - 16, 500 * (f[..., 0] - f[..., 1]), 200 * (f[..., 1] - f[..., 2])], -1)


def segment(rgba: Image.Image, merge_de=14.0, min_area_frac=0.0015, line_frac=0.008, max_regions=250):
    """Returns (line_alpha uint8 HxW, labels uint8 HxW, hints {label: (r,g,b)}).

    rgba should be rendered at 2x the final size; outputs are at half resolution.
    merge_de: Lab distance under which two palette colors count as the same patch.
    min_area_frac: regions smaller than this fraction of the image are folded into neighbours.
    line_frac: outline thickness as a fraction of the image width.
    """
    a = np.asarray(rgba.convert("RGBA"))
    h, w = a.shape[:2]
    inside = a[..., 3] > 127
    rgb = a[..., :3]

    # 1. palette quantization, then merge perceptually close palette entries
    q = Image.fromarray(rgb).quantize(colors=48, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
    idx = np.asarray(q)
    pal = np.array(q.getpalette()[: 48 * 3], np.uint8).reshape(-1, 3)
    counts = np.bincount(idx[inside], minlength=len(pal))
    lab = _lab(pal)
    order = np.argsort(-counts)
    group = np.arange(len(pal))
    for i_pos, i in enumerate(order):
        if counts[i] == 0 or group[i] != i:
            continue
        for j in order[i_pos + 1:]:
            if group[j] == j and counts[j] and np.linalg.norm(lab[i] - lab[j]) < merge_de:
                group[j] = i
    cls = group[idx]
    cls[~inside] = -1

    # 2. connected components per color class
    regions = np.zeros((h, w), np.int32)
    n = 0
    for c in np.unique(cls[inside]):
        lab_c, k = ndimage.label(cls == c)
        on = lab_c > 0
        regions[on] = lab_c[on] + n
        n += k

    # dark details (eyes, nostrils) are never folded away: they become pre-painted decor later
    pal_dark = lab[group][:, 0] < 22
    dark_px = np.zeros((h, w), bool)
    dark_px[inside] = pal_dark[idx[inside]]

    # 3. fold small regions into the neighbour they share the longest border with (repeat until stable)
    min_area = int(min_area_frac * h * w)
    for _ in range(6):
        areas = np.bincount(regions.ravel(), minlength=n + 1)
        small = [r for r in range(1, n + 1) if 0 < areas[r] < min_area]
        if not small:
            break
        boxes = ndimage.find_objects(regions)
        for r in sorted(small, key=lambda r: areas[r]):
            sl = boxes[r - 1]
            if sl is None:
                continue
            # work inside the region's bounding box (+2px) instead of the whole image
            y0, y1 = max(sl[0].start - 2, 0), min(sl[0].stop + 2, h)
            x0, x1 = max(sl[1].start - 2, 0), min(sl[1].stop + 2, w)
            sub = regions[y0:y1, x0:x1]
            m = sub == r
            if not m.any() or dark_px[y0:y1, x0:x1][m].mean() > 0.5:
                continue
            ring = ndimage.binary_dilation(m, iterations=2) & ~m
            neigh = sub[ring]
            neigh = neigh[(neigh > 0) & (neigh != r)]
            sub[m] = np.bincount(neigh).argmax() if len(neigh) else 0  # isolated speck -> line

    # 4. outline = borders between different regions + silhouette edge, thickened
    edge = np.zeros((h, w), bool)
    edge[:, 1:] |= regions[:, 1:] != regions[:, :-1]
    edge[1:, :] |= regions[1:, :] != regions[:-1, :]
    radius = max(1, int(line_frac * w / 2))
    yy, xx = np.ogrid[-radius:radius + 1, -radius:radius + 1]
    disk = xx * xx + yy * yy <= radius * radius
    line = ndimage.binary_dilation(edge, structure=disk)

    # 5. final regions: components of non-line inside pixels, relabelled 1..N
    fill = (regions > 0) & ~line
    final, k = ndimage.label(fill)
    areas = np.bincount(final.ravel())
    dark_area = np.bincount(final.ravel(), weights=dark_px.ravel(), minlength=k + 1)
    keep = [r for r in range(1, k + 1)
            if areas[r] >= min_area * 0.5 or (areas[r] >= 60 and dark_area[r] > areas[r] * 0.5)]
    keep = sorted(keep, key=lambda r: -areas[r])[:max_regions]
    relabel = np.zeros(k + 1, np.int32)
    for new, r in enumerate(keep, 1):
        relabel[r] = new
    final = relabel[final]
    # tiny islands cut off by the outline join the nearest kept region (so nothing is uncolourable
    # and no blobs of line appear); islands far from any region become line
    dropped = fill & (final == 0)
    if dropped.any() and keep:
        dist, (iy, ix) = ndimage.distance_transform_edt(final == 0, return_indices=True)
        near = dropped & (dist <= radius * 3)
        final[near] = final[iy[near], ix[near]]
        line |= dropped & ~near

    hints = {}
    for r, sl in enumerate(ndimage.find_objects(final), 1):
        if sl is None:
            continue
        px = rgb[sl][final[sl] == r]
        hints[r] = tuple(int(v) for v in np.median(px, axis=0))

    # 6. downsample: smooth line alpha, nearest labels
    line_img = Image.fromarray((line * 255).astype(np.uint8)).resize((w // 2, h // 2), Image.Resampling.LANCZOS)
    lab_img = Image.fromarray(final.astype(np.uint8)).resize((w // 2, h // 2), Image.Resampling.NEAREST)
    line_a = np.asarray(line_img)
    labels = np.asarray(lab_img).copy()
    labels[line_a > 140] = 0
    return line_a, labels, hints


def line_rgba(line_a):
    h, w = line_a.shape
    out = np.zeros((h, w, 4), np.uint8)
    out[..., :3] = LINE_RGB
    out[..., 3] = line_a
    return Image.fromarray(out, "RGBA")


def preview(line_a, labels, hints, colored=True):
    """Composite for review: hint colors (or white) under the outline."""
    h, w = labels.shape
    img = np.full((h, w, 3), 255, np.uint8)
    if colored:
        for r, c in hints.items():
            img[labels == r] = c
    base = Image.fromarray(img).convert("RGBA")
    return Image.alpha_composite(base, line_rgba(line_a))
