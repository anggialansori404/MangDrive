#!/usr/bin/env python3
"""MangDrive v4 review sheets: wavy nav variants + dynamic-color Mang.

Run: python3 tools/draw_wavy_dynamic_v4.py
Outputs docs/mockups/mangdrive-mockup-v4-wavy-variants.png and
docs/mockups/mangdrive-mockup-v4-dynamic-color.png
"""
import importlib.util
import math
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
spec = importlib.util.spec_from_file_location("v4", os.path.join(ROOT, "tools", "draw_mockups_v4.py"))
v = importlib.util.module_from_spec(spec)
spec.loader.exec_module(v)

W, H = v.W, v.H
ITEMS = [("Berkas", v.i_folder), ("Transfer", v.i_swap), ("Favorit", v.i_heart), ("Lainnya", v.i_dots)]
POS = [82, 180, W - 180, W - 82]


def base():
    img = v.s01()
    d = ImageDraw.Draw(img)
    d.rectangle([0, H - 220, W, H], fill=v.BG)
    return img, d


def nav_items(d, active=0):
    for i, ((label, icon), x) in enumerate(zip(ITEMS, POS)):
        if i == active:
            v.rr(d, [x - 38, H - 92, x + 38, H - 56], 18, fill=v.P_CONTAINER)
        icon(d, x, H - 74, 13, v.PRIMARY if i == active else v.MUTED)
        v.text(d, (x, H - 44), label, 13, v.TEXT if i == active else v.MUTED,
               medium=(i == active), anchor="ma")
    v.text(d, (W // 2, H - 44), "Unggah", 13, v.MUTED, anchor="ma")


def centre_fab(d, cy, r=40, ring=True):
    cx = W // 2
    if ring:
        d.ellipse([cx - r - 7, cy - r - 7, cx + r + 7, cy + r + 7], fill=v.BG)
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=v.LIME)
    d.line([cx - 15, cy, cx + 15, cy], fill=v.ON_P_CONTAINER, width=6)
    d.line([cx, cy - 15, cx, cy + 15], fill=v.ON_P_CONTAINER, width=6)


def edge_polygon(d, fn, top):
    pts = [(x, fn(x, top)) for x in range(0, W + 1, 4)]
    d.polygon(pts + [(W, H), (0, H)], fill=v.SURFACE)


def w1():
    """Double-hump cosine (v3, neatened)."""
    img, d = base()
    top = H - 108
    edge_polygon(d, lambda x, t: t + 11 * math.cos(4 * math.pi * x / W), top)
    centre_fab(d, top - 14)
    nav_items(d)
    return img


def w2():
    """Single deep scoop: flat bar, only the centre dips for the FAB."""
    img, d = base()
    top = H - 104
    def fn(x, t):
        dist = abs(x - W / 2)
        if dist >= 92:
            return t
        return t + 34 * (0.5 + 0.5 * math.cos(math.pi * dist / 92)) ** 1.2
    edge_polygon(d, fn, top)
    centre_fab(d, top - 10)
    nav_items(d)
    return img


def w3():
    """One flowing wave crest, left low to right high, FAB riding the trough."""
    img, d = base()
    top = H - 108
    edge_polygon(d, lambda x, t: t + 13 * math.sin(2 * math.pi * x / W - math.pi / 2) + 6, top)
    centre_fab(d, top - 6)
    nav_items(d)
    return img


def w4():
    """Scalloped cloud edge, echoing Mang's scalloped icon holders."""
    img, d = base()
    top = H - 100
    d.rectangle([0, top, W, H], fill=v.SURFACE)
    n = 9
    r = W / n / 2
    for i in range(n):
        cx = r + i * 2 * r
        d.ellipse([cx - r, top - r * 0.72, cx + r, top + r * 0.72], fill=v.SURFACE)
    centre_fab(d, top - 22)
    nav_items(d)
    return img


def w5():
    """Raised centre dome: the bar itself swells up around the FAB."""
    img, d = base()
    top = H - 100
    def fn(x, t):
        dist = abs(x - W / 2)
        return t - 46 * math.exp(-(dist / 86) ** 2) + 5 * math.cos(4 * math.pi * x / W)
    edge_polygon(d, fn, top)
    centre_fab(d, top - 40, ring=False)
    nav_items(d)
    return img


def sheet(variants, out, cols=3):
    sw, sh, pad, label_h = W // 2, H // 2, 18, 56
    rows = math.ceil(len(variants) / cols)
    img = Image.new("RGB", (cols * sw + (cols + 1) * pad, rows * (sh + label_h) + (rows + 1) * pad),
                    (228, 232, 214))
    d = ImageDraw.Draw(img)
    for i, (label, im) in enumerate(variants):
        x = pad + (i % cols) * (sw + pad)
        y = pad + (i // cols) * (sh + label_h + pad)
        v.text(d, (x + sw // 2, y + 10), label, 19, v.TEXT, bold=True, anchor="ma")
        img.paste(im.resize((sw, sh), Image.LANCZOS), (x, y + label_h))
    img.save(out)
    print("wrote", out)


# ---- dynamic color: Mang follows the seed scheme ----
SEEDS = [
    ("Moss (default)", (91, 140, 30), dict(body=(150, 204, 108), body_dark=(110, 168, 74),
     cap=(245, 176, 65), cap_dark=(232, 154, 44), belly=(247, 250, 232), shadow=(214, 224, 192))),
    ("Sky", (30, 136, 229), dict(body=(132, 192, 242), body_dark=(82, 150, 214),
     cap=(255, 183, 77), cap_dark=(240, 160, 50), belly=(240, 248, 255), shadow=(205, 224, 240))),
    ("Violet", (124, 77, 255), dict(body=(190, 166, 250), body_dark=(148, 114, 230),
     cap=(255, 171, 196), cap_dark=(240, 140, 175), belly=(248, 244, 255), shadow=(224, 214, 244))),
    ("Magenta", (216, 27, 154), dict(body=(247, 162, 206), body_dark=(222, 110, 170),
     cap=(128, 220, 196), cap_dark=(96, 196, 170), belly=(255, 242, 248), shadow=(242, 214, 228))),
    ("Amber", (224, 138, 0), dict(body=(251, 206, 122), body_dark=(233, 166, 64),
     cap=(110, 200, 160), cap_dark=(84, 178, 138), belly=(255, 250, 238), shadow=(240, 226, 198))),
    ("Teal", (0, 137, 123), dict(body=(122, 216, 201), body_dark=(68, 180, 164),
     cap=(251, 191, 92), cap_dark=(238, 168, 62), belly=(238, 252, 249), shadow=(204, 232, 224))),
]


def dynamic_sheet(out):
    cols, rows, pad = 3, 2, 18
    cw, chh = 360, 430
    img = Image.new("RGB", (cols * cw + (cols + 1) * pad, rows * chh + (rows + 1) * pad),
                    (228, 232, 214))
    d = ImageDraw.Draw(img)
    for i, (name, seed, pal) in enumerate(SEEDS):
        x = pad + (i % cols) * (cw + pad)
        y = pad + (i // cols) * (chh + pad)
        tint = tuple(int(c + (255 - c) * 0.82) for c in seed)
        v.rr(d, [x, y, x + cw, y + chh], 32, fill=tint)
        v.scallop(d, x + cw // 2, y + 196, 128, tuple(int(c + (255 - c) * 0.62) for c in seed))
        v.character(d, x + cw // 2, y + 206, 1.12, "wave", palette=pal)
        d.ellipse([x + 28, y + 28, x + 76, y + 76], fill=seed)
        v.text(d, (x + 92, y + 52), name, 24, v.TEXT, bold=True, anchor="lm")
        v.text(d, (x + cw // 2, y + chh - 44), "body = primaryContainer · cap = tertiary",
               15, v.MUTED, anchor="ma")
    img.save(out)
    print("wrote", out)


if __name__ == "__main__":
    out_dir = os.path.join(ROOT, "docs", "mockups")
    sheet([
        ("W1 · Double-hump (v3)", w1()),
        ("W2 · Single scoop", w2()),
        ("W3 · Flowing wave", w3()),
        ("W4 · Scalloped cloud", w4()),
        ("W5 · Centre dome", w5()),
    ], os.path.join(out_dir, "mangdrive-mockup-v4-wavy-variants.png"))
    dynamic_sheet(os.path.join(out_dir, "mangdrive-mockup-v4-dynamic-color.png"))
