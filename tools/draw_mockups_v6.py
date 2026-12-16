#!/usr/bin/env python3
"""MangDrive mockup v6 — Material 3 Expressive, drawn with PIL.

Regenerate: python3 tools/draw_mockups_v6.py
Outputs docs/mockups/mangdrive-mockup-v6-*.png (versioned names, anti-cache).
"""
import math
import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "docs", "mockups")
os.makedirs(OUT, exist_ok=True)

W, H = 540, 1170
BG = (239, 242, 228)
SURFACE = (251, 252, 245)
CONTAINER = (231, 235, 216)
PRIMARY = (63, 98, 18)
ON_PRIMARY = (255, 255, 255)
P_CONTAINER = (215, 234, 189)
ON_P_CONTAINER = (34, 54, 10)
S_CONTAINER = (226, 232, 207)
SECONDARY = (84, 104, 62)          # secondary role: selected nav label/icon
SURFACE_BRIGHT = (255, 255, 250)   # surfaceContainerLowest / brightest
SURFACE_CONTAINER = (238, 242, 226)  # surfaceContainer
SURFACE_HIGH = (231, 236, 214)     # surfaceContainerHigh
TEXT = (25, 29, 19)
MUTED = (104, 112, 92)
OUTLINE = (201, 210, 180)
LIME = (200, 230, 160)

FDIR = "/usr/share/fonts/truetype/noto"
def font(size, bold=False, medium=False):
    name = "NotoSans-Bold.ttf" if bold else "NotoSans-Medium.ttf" if medium else "NotoSans-Regular.ttf"
    return ImageFont.truetype(os.path.join(FDIR, name), size)

def rr(d, box, r, fill=None, outline=None, width=1):
    d.rounded_rectangle(box, radius=r, fill=fill, outline=outline, width=width)

def text(d, xy, s, size=16, fill=TEXT, bold=False, medium=False, anchor="la"):
    d.text(xy, s, font=font(size, bold, medium), fill=fill, anchor=anchor)

def tw(d, s, size=16, bold=False, medium=False):
    return d.textlength(s, font=font(size, bold, medium))

def scallop(d, cx, cy, r, fill):
    """Expressive flower/scalloped container."""
    for i in range(12):
        a = math.radians(i * 30)
        px, py = cx + math.cos(a) * r * 0.78, cy + math.sin(a) * r * 0.78
        pr = r * 0.42
        d.ellipse([px - pr, py - pr, px + pr, py + pr], fill=fill)
    d.ellipse([cx - r * 0.82, cy - r * 0.82, cx + r * 0.82, cy + r * 0.82], fill=fill)

def chip(d, x, y, label, fill=S_CONTAINER, fg=ON_P_CONTAINER, size=13, icon=None):
    w = tw(d, label, size, medium=True) + (44 if icon else 26)
    rr(d, [x, y, x + w, y + 34], 10, fill=fill)
    tx = x + 13
    if icon:
        icon(d, x + 20, y + 17, 8, fg)
        tx = x + 34
    text(d, (tx, y + 17), label, size, fg, medium=True, anchor="lm")
    return x + w

# ---- minimal line icons (cx, cy, r, color) ----
def i_folder(d, cx, cy, r, c):
    d.rounded_rectangle([cx - r, cy - r * 0.95, cx - r * 0.15, cy - r * 0.55], radius=3, fill=c)
    d.rounded_rectangle([cx - r, cy - r * 0.75, cx + r, cy + r * 0.8], radius=4, fill=c)

def i_image(d, cx, cy, r, c):
    d.rounded_rectangle([cx - r, cy - r * 0.8, cx + r, cy + r * 0.8], radius=4, outline=c, width=3)
    d.ellipse([cx - r * 0.55, cy - r * 0.5, cx - r * 0.15, cy - r * 0.1], fill=c)
    d.polygon([(cx - r * 0.8, cy + r * 0.6), (cx - r * 0.1, cy - r * 0.05),
               (cx + r * 0.35, cy + r * 0.35), (cx + r * 0.6, cy + r * 0.1),
               (cx + r * 0.8, cy + r * 0.6)], fill=c)

def i_play(d, cx, cy, r, c):
    d.polygon([(cx - r * 0.6, cy - r * 0.85), (cx - r * 0.6, cy + r * 0.85),
               (cx + r * 0.9, cy)], fill=c)

def i_doc(d, cx, cy, r, c):
    d.rounded_rectangle([cx - r * 0.7, cy - r, cx + r * 0.7, cy + r], radius=4, outline=c, width=3)
    for i, yy in enumerate((-0.35, 0.05, 0.45)):
        d.line([cx - r * 0.35, cy + r * yy, cx + r * (0.35 if i < 2 else 0.1), cy + r * yy], fill=c, width=3)

def i_music(d, cx, cy, r, c):
    d.line([cx + r * 0.55, cy - r, cx + r * 0.55, cy + r * 0.45], fill=c, width=4)
    d.line([cx + r * 0.55, cy - r, cx - r * 0.45, cy - r * 0.7], fill=c, width=4)
    d.line([cx - r * 0.45, cy - r * 0.7, cx - r * 0.45, cy + r * 0.7], fill=c, width=4)
    d.ellipse([cx - r * 0.95, cy + r * 0.35, cx - r * 0.1, cy + r], fill=c)
    d.ellipse([cx + r * 0.05, cy + r * 0.1, cx + r * 0.9, cy + r * 0.75], fill=c)

def i_archive(d, cx, cy, r, c):
    d.rounded_rectangle([cx - r * 0.85, cy - r * 0.9, cx + r * 0.85, cy + r * 0.9], radius=4, outline=c, width=3)
    d.line([cx - r * 0.85, cy - r * 0.35, cx + r * 0.85, cy - r * 0.35], fill=c, width=3)
    d.rounded_rectangle([cx - r * 0.3, cy + r * 0.05, cx + r * 0.3, cy + r * 0.4], radius=3, fill=c)

def i_search(d, cx, cy, r, c):
    d.ellipse([cx - r, cy - r, cx + r * 0.55, cy + r * 0.55], outline=c, width=4)
    d.line([cx + r * 0.4, cy + r * 0.4, cx + r, cy + r], fill=c, width=4)

def i_check(d, cx, cy, r, c):
    d.line([cx - r, cy, cx - r * 0.3, cy + r * 0.75, cx + r, cy - r * 0.8], fill=c, width=4, joint="curve")

def i_chev(d, cx, cy, r, c):
    d.line([cx - r * 0.4, cy - r, cx + r * 0.5, cy, cx - r * 0.4, cy + r], fill=c, width=4, joint="curve")

def i_back(d, cx, cy, r, c):
    d.line([cx + r, cy, cx - r, cy], fill=c, width=4)
    d.line([cx - r * 0.2, cy - r * 0.8, cx - r, cy, cx - r * 0.2, cy + r * 0.8], fill=c, width=4, joint="curve")

def i_download(d, cx, cy, r, c):
    d.line([cx, cy - r, cx, cy + r * 0.55], fill=c, width=4)
    d.line([cx - r * 0.6, cy, cx, cy + r * 0.65, cx + r * 0.6, cy], fill=c, width=4, joint="curve")
    d.line([cx - r * 0.85, cy + r, cx + r * 0.85, cy + r], fill=c, width=4)

def i_upload(d, cx, cy, r, c):
    d.line([cx, cy + r * 0.55, cx, cy - r], fill=c, width=4)
    d.line([cx - r * 0.6, cy - r * 0.35, cx, cy - r, cx + r * 0.6, cy - r * 0.35], fill=c, width=4, joint="curve")
    d.line([cx - r * 0.85, cy + r, cx + r * 0.85, cy + r], fill=c, width=4)

def i_share(d, cx, cy, r, c):
    for px, py in [(cx - r * 0.7, cy), (cx + r * 0.7, cy - r * 0.8), (cx + r * 0.7, cy + r * 0.8)]:
        d.ellipse([px - r * 0.38, py - r * 0.38, px + r * 0.38, py + r * 0.38], outline=c, width=3)
    d.line([cx - r * 0.4, cy - r * 0.2, cx + r * 0.4, cy - r * 0.6], fill=c, width=3)
    d.line([cx - r * 0.4, cy + r * 0.2, cx + r * 0.4, cy + r * 0.6], fill=c, width=3)

def i_trash(d, cx, cy, r, c):
    d.line([cx - r, cy - r * 0.7, cx + r, cy - r * 0.7], fill=c, width=4)
    d.rounded_rectangle([cx - r * 0.7, cy - r * 0.45, cx + r * 0.7, cy + r], radius=4, outline=c, width=3)
    d.line([cx - r * 0.35, cy - r, cx + r * 0.35, cy - r], fill=c, width=4)

def i_move(d, cx, cy, r, c):
    i_folder(d, cx, cy, r, c)
    d.line([cx - r * 0.45, cy + r * 0.15, cx + r * 0.45, cy + r * 0.15], fill=SURFACE, width=4)
    d.line([cx + r * 0.1, cy - r * 0.15, cx + r * 0.5, cy + r * 0.15, cx + r * 0.1, cy + r * 0.45], fill=SURFACE, width=4, joint="curve")

def i_pause(d, cx, cy, r, c):
    d.rounded_rectangle([cx - r * 0.65, cy - r, cx - r * 0.15, cy + r], radius=3, fill=c)
    d.rounded_rectangle([cx + r * 0.15, cy - r, cx + r * 0.65, cy + r], radius=3, fill=c)

def i_heart(d, cx, cy, r, c):
    d.pieslice([cx - r, cy - r * 0.9, cx, cy + r * 0.1], 180, 360, fill=c)
    d.pieslice([cx, cy - r * 0.9, cx + r, cy + r * 0.1], 180, 360, fill=c)
    d.polygon([(cx - r, cy - r * 0.35), (cx + r, cy - r * 0.35), (cx, cy + r)], fill=c)

def i_swap(d, cx, cy, r, c):
    d.line([cx - r, cy - r * 0.45, cx + r * 0.6, cy - r * 0.45], fill=c, width=4)
    d.line([cx + r * 0.15, cy - r * 0.9, cx + r * 0.65, cy - r * 0.45, cx + r * 0.15, cy], fill=c, width=4, joint="curve")
    d.line([cx + r, cy + r * 0.45, cx - r * 0.6, cy + r * 0.45], fill=c, width=4)
    d.line([cx - r * 0.15, cy, cx - r * 0.65, cy + r * 0.45, cx - r * 0.15, cy + r * 0.9], fill=c, width=4, joint="curve")

def i_dots(d, cx, cy, r, c):
    for yy in (-0.75, 0, 0.75):
        d.ellipse([cx - r * 0.32, cy + r * yy - r * 0.32, cx + r * 0.32, cy + r * yy + r * 0.32], fill=c)

def i_grid(d, cx, cy, r, c):
    for dx in (-1, 0.15):
        for dy in (-1, 0.15):
            d.rounded_rectangle([cx + r * dx, cy + r * dy, cx + r * (dx + 0.85), cy + r * (dy + 0.85)], radius=3, fill=c)

def i_palette(d, cx, cy, r, c):
    d.ellipse([cx - r, cy - r, cx + r, cy + r], outline=c, width=3)
    for px, py in [(-0.45, -0.35), (0.1, -0.55), (0.55, -0.1), (-0.15, 0.25)]:
        d.ellipse([cx + r * px - 4, cy + r * py - 4, cx + r * px + 4, cy + r * py + 4], fill=c)

def i_shield(d, cx, cy, r, c):
    d.polygon([(cx, cy - r), (cx + r * 0.85, cy - r * 0.6), (cx + r * 0.85, cy + r * 0.25),
               (cx, cy + r), (cx - r * 0.85, cy + r * 0.25), (cx - r * 0.85, cy - r * 0.6)], outline=c, width=3)
    i_check(d, cx, cy, r * 0.45, c)

def i_info(d, cx, cy, r, c):
    d.ellipse([cx - r, cy - r, cx + r, cy + r], outline=c, width=3)
    d.ellipse([cx - 3, cy - r * 0.55, cx + 3, cy - r * 0.55 + 6], fill=c)
    d.line([cx, cy - r * 0.15, cx, cy + r * 0.55], fill=c, width=4)

def i_user(d, cx, cy, r, c):
    d.ellipse([cx - r * 0.45, cy - r, cx + r * 0.45, cy - r * 0.1], fill=c)
    d.pieslice([cx - r, cy - r * 0.15, cx + r, cy + r * 1.5], 180, 360, fill=c)

def i_sun(d, cx, cy, r, c):
    d.ellipse([cx - r * 0.5, cy - r * 0.5, cx + r * 0.5, cy + r * 0.5], fill=c)
    for i in range(8):
        a = math.radians(i * 45)
        d.line([cx + math.cos(a) * r * 0.75, cy + math.sin(a) * r * 0.75,
                cx + math.cos(a) * r, cy + math.sin(a) * r], fill=c, width=3)

def i_moon(d, cx, cy, r, c):
    d.pieslice([cx - r, cy - r, cx + r, cy + r], 90, 270, fill=c)
    d.ellipse([cx - r * 0.25, cy - r * 0.82, cx + r * 1.1, cy + r * 0.82], fill=BG)

def i_cloud(d, cx, cy, r, c):
    d.ellipse([cx - r, cy - r * 0.35, cx + r * 0.1, cy + r * 0.75], fill=c)
    d.ellipse([cx - r * 0.45, cy - r * 0.95, cx + r * 0.75, cy + r * 0.55], fill=c)
    d.ellipse([cx + r * 0.15, cy - r * 0.3, cx + r, cy + r * 0.75], fill=c)
    d.rectangle([cx - r * 0.8, cy + r * 0.3, cx + r * 0.85, cy + r * 0.75], fill=c)

def i_sort(d, cx, cy, r, c):
    for i, wdt in enumerate((1.0, 0.7, 0.4)):
        yy = cy + r * (-0.7 + i * 0.7)
        d.line([cx - r, yy, cx - r + 2 * r * wdt, yy], fill=c, width=4)

def i_clock(d, cx, cy, r, c):
    d.ellipse([cx - r, cy - r, cx + r, cy + r], outline=c, width=3)
    d.line([cx, cy, cx, cy - r * 0.6], fill=c, width=3)
    d.line([cx, cy, cx + r * 0.45, cy + r * 0.2], fill=c, width=3)

def status_bar(d, dark=False):
    c = TEXT
    text(d, (28, 16), "16:05", 15, c, medium=True)
    # signal / wifi / battery glyphs
    for i in range(4):
        d.rounded_rectangle([W - 118 + i * 9, 30 - i * 4, W - 112 + i * 9, 32], radius=2, fill=c)
    d.arc([W - 78, 14, W - 52, 40], 215, 325, fill=c, width=3)
    d.ellipse([W - 68, 28, W - 62, 34], fill=c)
    rr(d, [W - 44, 17, W - 16, 32], 5, outline=c, width=2)
    rr(d, [W - 41, 20, W - 24, 29], 3, fill=c)

def bottom_nav(d, active):
    """Neat symmetric wavy nav: two humps, centre scoop cradling the upload FAB.
    Edge is a single cosine (period = half width), so it is perfectly symmetric."""
    items = [("Berkas", i_folder), ("Transfer", i_swap), ("Favorit", i_heart), ("Lainnya", i_dots)]
    top = H - 108
    amp = 11
    pts = []
    for x in range(0, W + 1, 4):
        y = top + amp * math.cos(4 * math.pi * x / W)
        pts.append((x, y))
    d.polygon(pts + [(W, H), (0, H)], fill=SURFACE)
    # centre upload FAB seated in the dip, with a clean background ring
    cx, cy, r = W // 2, top - 14, 40
    d.ellipse([cx - r - 7, cy - r - 7, cx + r + 7, cy + r + 7], fill=BG)
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=LIME)
    d.line([cx - 15, cy, cx + 15, cy], fill=ON_P_CONTAINER, width=6)
    d.line([cx, cy - 15, cx, cy + 15], fill=ON_P_CONTAINER, width=6)
    text(d, (cx, H - 44), "Unggah", 13, MUTED, anchor="ma")
    pos = [82, 180, W - 180, W - 82]
    for i, ((label, icon), x) in enumerate(zip(items, pos)):
        if i == active:
            rr(d, [x - 38, H - 92, x + 38, H - 56], 18, fill=P_CONTAINER)
            icon(d, x, H - 74, 13, SECONDARY)  # filled icon, secondary role
            text(d, (x, H - 44), label, 13, SECONDARY, bold=True, anchor="ma")
        else:
            # outlined icon treatment: pale fill + muted stroke feel
            icon(d, x, H - 74, 13, (168, 176, 152))
            text(d, (x, H - 44), label, 13, MUTED, medium=True, anchor="ma")

def fab(d):
    pass  # upload action is the centre FAB of the wavy nav

def title(d, s, y=64, back=False):
    if back:
        d.ellipse([24, y - 6, 76, y + 46], fill=PRIMARY)
        i_back(d, 50, y + 20, 13, ON_PRIMARY)
        text(d, (92, y + 20), s, 33, TEXT, bold=True, anchor="lm")
    else:
        text(d, (28, y + 20), s, 36, TEXT, bold=True, anchor="lm")

def switch(d, x, y, on=True):
    rr(d, [x, y, x + 62, y + 36], 18, fill=PRIMARY if on else CONTAINER)
    if on:
        d.ellipse([x + 30, y + 4, x + 58, y + 32], fill=ON_PRIMARY)
        i_check(d, x + 44, y + 18, 7, PRIMARY)
    else:
        d.ellipse([x + 4, y + 4, x + 32, y + 32], fill=MUTED)

def wavy_progress(d, x, y, w, frac, color=PRIMARY, track=CONTAINER):
    d.line([x, y, x + w, y], fill=track, width=7)
    pts = []
    for i in range(int(w * frac) + 1):
        pts.append((x + i, y + math.sin(i / 11.0) * 5))
    if len(pts) > 1:
        d.line(pts, fill=color, width=7, joint="curve")
    ex = x + w * frac
    d.ellipse([ex - 5, y - 5, ex + 5, y + 5], fill=color)

def screen():
    img = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(img)
    status_bar(d)
    return img, d


# ---------------- Mang, the mascot (flat vector character) ----------------
def character(d, cx, cy, s=1.0, pose="wave", palette=None):
    """Original flat-vector mascot: a sprout-capped cloud courier holding files.
    cy is the vertical centre; s=1.0 is roughly 210px tall."""
    pal = palette or {}
    body = pal.get("body", (150, 204, 108))
    body_dark = pal.get("body_dark", (110, 168, 74))
    belly = pal.get("belly", (247, 250, 232))
    cap = pal.get("cap", (245, 176, 65))
    cheek = (250, 183, 160)
    ink = (34, 44, 26)
    def X(v): return cx + v * s
    def Y(v): return cy + v * s
    def R(v): return v * s
    # ground shadow
    d.ellipse([X(-62), Y(88), X(62), Y(108)], fill=pal.get("shadow", (214, 224, 192)))
    # feet / shoes
    d.ellipse([X(-52), Y(78), X(-8), Y(100)], fill=cap)
    d.ellipse([X(10), Y(78), X(54), Y(100)], fill=cap)
    # arms behind body for wave (right arm raised)
    if pose == "wave":
        d.line([X(52), Y(6), X(88), Y(-52)], fill=body_dark, width=max(3, int(R(17))))
        d.ellipse([X(76), Y(-72), X(104), Y(-44)], fill=body)
        for dx, dy in [(92, -84), (104, -72), (106, -56)]:
            d.line([X(90), Y(-58), X(dx), Y(dy)], fill=body_dark, width=max(2, int(R(6))))
    # body: cloud blob
    d.ellipse([X(-72), Y(-58), X(72), Y(92)], fill=body)
    d.ellipse([X(-78), Y(-6), X(-18), Y(66)], fill=body)
    d.ellipse([X(20), Y(-14), X(80), Y(62)], fill=body)
    d.ellipse([X(-44), Y(-84), X(48), Y(6)], fill=body)
    # belly
    d.ellipse([X(-40), Y(18), X(40), Y(88)], fill=belly)
    # left arm
    if pose == "hold":
        d.line([X(-56), Y(22), X(-30), Y(52)], fill=body_dark, width=max(3, int(R(16))))
        d.line([X(56), Y(22), X(30), Y(52)], fill=body_dark, width=max(3, int(R(16))))
    elif pose == "sleep":
        d.line([X(-58), Y(18), X(-74), Y(58)], fill=body_dark, width=max(3, int(R(16))))
        d.line([X(58), Y(18), X(74), Y(58)], fill=body_dark, width=max(3, int(R(16))))
    else:
        d.line([X(-56), Y(16), X(-84), Y(48)], fill=body_dark, width=max(3, int(R(16))))
        d.ellipse([X(-96), Y(40), X(-70), Y(66)], fill=body)
    # cap + sprout leaf
    d.pieslice([X(-56), Y(-104), X(56), Y(-30)], 180, 360, fill=cap)
    d.rounded_rectangle([X(-64), Y(-74), X(70), Y(-52)], radius=max(1, int(R(6))), fill=pal.get("cap_dark", (232, 154, 44)))
    # sprout: two small leaves on the cap
    d.ellipse([X(-4), Y(-122), X(24), Y(-98)], fill=body_dark)
    d.ellipse([X(-26), Y(-116), X(2), Y(-94)], fill=body)
    d.line([X(-2), Y(-100), X(-2), Y(-88)], fill=(63, 98, 18), width=max(2, int(R(5))))
    # face
    if pose == "sleep":
        d.arc([X(-40), Y(-34), X(-14), Y(-12)], 15, 165, fill=ink, width=max(2, int(R(5))))
        d.arc([X(14), Y(-34), X(40), Y(-12)], 15, 165, fill=ink, width=max(2, int(R(5))))
        d.ellipse([X(-7), Y(-4), X(7), Y(10)], outline=ink, width=max(2, int(R(4))))
        text(d, (X(66), Y(-92)), "z", int(R(30)), MUTED, bold=True)
        text(d, (X(88), Y(-118)), "z", int(R(40)), MUTED, bold=True)
    else:
        for ex in (-27, 27):
            d.ellipse([X(ex - 8), Y(-38), X(ex + 8), Y(-12)], fill=ink)
            d.ellipse([X(ex - 3), Y(-34), X(ex + 4), Y(-26)], fill=(255, 255, 255))
        d.arc([X(-16), Y(-24), X(16), Y(8)], 20, 160, fill=ink, width=max(2, int(R(5))))
    d.ellipse([X(-56), Y(-16), X(-32), Y(2)], fill=cheek)
    d.ellipse([X(32), Y(-16), X(56), Y(2)], fill=cheek)
    # held document / heart
    if pose == "hold":
        rr(d, [X(-34), Y(30), X(34), Y(92)], int(R(8)), fill=(255, 255, 255), outline=OUTLINE, width=max(1, int(R(3))))
        d.polygon([(X(16), Y(30)), (X(34), Y(48)), (X(16), Y(48))], fill=S_CONTAINER)
        i_image(d, cx, Y(56), R(13), PRIMARY)
        d.line([X(-20), Y(76), X(20), Y(76)], fill=OUTLINE, width=max(2, int(R(5))))
        d.ellipse([X(-44), Y(48), X(-20), Y(72)], fill=body)
        d.ellipse([X(20), Y(48), X(44), Y(72)], fill=body)
    if pose == "heart":
        i_heart(d, cx, Y(52), R(26), (216, 84, 110))
        d.line([X(-56), Y(22), X(-28), Y(50)], fill=body_dark, width=max(3, int(R(16))))
        d.line([X(56), Y(22), X(28), Y(50)], fill=body_dark, width=max(3, int(R(16))))
    if pose == "wave":
        # paper plane, a nod to Telegram without using its logo
        px, py = X(-104), Y(-66)
        d.polygon([(px, py), (px + R(46), py - R(16)), (px + R(14), py + R(22)), (px + R(8), py + R(4))], fill=(64, 156, 214))
        d.line([px - R(26), py + R(18), px - R(6), py + R(12)], fill=OUTLINE, width=max(2, int(R(4))))
        d.line([px - R(38), py + R(34), px - R(12), py + R(26)], fill=OUTLINE, width=max(2, int(R(4))))

# ---------------- 01 Berkas ----------------
def s01():
    img, d = screen()
    title(d, "MangDrive")
    d.ellipse([W - 84, 58, W - 28, 114], fill=P_CONTAINER)
    text(d, (W - 56, 86), "A", 24, ON_P_CONTAINER, bold=True, anchor="mm")
    rr(d, [24, 130, W - 24, 196], 33, fill=SURFACE_HIGH)
    i_search(d, 62, 163, 13, MUTED)
    text(d, (92, 163), "Cari berkas atau folder…", 17, MUTED, anchor="lm")
    # storage summary
    rr(d, [24, 210, W - 24, 336], 30, fill=SURFACE_BRIGHT)
    scallop(d, 76, 262, 30, P_CONTAINER)
    i_cloud(d, 76, 264, 16, PRIMARY)
    text(d, (124, 238), "Penyimpanan Telegram", 19, TEXT, bold=True)
    text(d, (124, 268), "48,2 GB terpakai · tanpa batas total", 15, MUTED)
    x = chip(d, 124, 292, "1.284 berkas", icon=i_doc)
    chip(d, x + 10, 292, "6 folder", icon=i_folder)
    character(d, W - 88, 276, 0.52, "hold")
    text(d, (28, 366), "Folder", 20, TEXT, bold=True)
    text(d, (W - 28, 366), "Urutkan", 15, PRIMARY, medium=True, anchor="ra")
    folders = [
        ("Saved Messages", "Pesan tersimpan · folder utama", "412 berkas", "18,4 GB", True),
        ("Backup Foto", "Channel privat", "638 berkas", "21,7 GB", False),
        ("Dokumen Kerja", "Channel privat", "96 berkas", "2,1 GB", False),
        ("Arsip APK & ISO", "Channel privat", "57 berkas", "5,6 GB", False),
        ("Musik & Podcast", "Channel privat", "81 berkas", "0,4 GB", False),
    ]
    y = 402
    for name, sub, cnt, size, pinned in folders:
        rr(d, [24, y, W - 24, y + 102], 28, fill=P_CONTAINER if pinned else SURFACE)
        scallop(d, 78, y + 51, 28, SURFACE if pinned else P_CONTAINER)
        i_folder(d, 78, y + 53, 15, PRIMARY)
        text(d, (128, y + 18), name, 19, TEXT, bold=True)
        text(d, (128, y + 46), sub, 14, MUTED)
        x = chip(d, 128, y + 64, cnt, fill=SURFACE if pinned else S_CONTAINER)
        chip(d, x + 10, y + 64, size, fill=SURFACE if pinned else S_CONTAINER)
        i_chev(d, W - 58, y + 51, 11, MUTED)
        y += 114
    fab(d)
    bottom_nav(d, 0)
    return img

# ---------------- 02 Isi folder ----------------
def thumb(d, x, y, w, h, kind, label, badge):
    rr(d, [x, y, x + w, y + h], 22, fill=SURFACE)
    palettes = [(196, 222, 160), (250, 214, 165), (178, 205, 235), (235, 190, 210), (190, 230, 215), (240, 225, 170)]
    c = palettes[hash(label) % len(palettes)]
    rr(d, [x + 8, y + 8, x + w - 8, y + h - 58], 16, fill=c)
    # simple landscape shapes inside thumbnail
    d.ellipse([x + w - 52, y + 22, x + w - 24, y + 50], fill=(255, 248, 220))
    d.polygon([(x + 14, y + h - 66), (x + w * 0.45, y + 52), (x + w * 0.72, y + h - 66)], fill=(120, 160, 90))
    d.polygon([(x + w * 0.4, y + h - 66), (x + w * 0.75, y + 66), (x + w - 14, y + h - 66)], fill=(90, 135, 70))
    if kind == "video":
        d.ellipse([x + w / 2 - 24, y + (h - 58) / 2 - 16, x + w / 2 + 24, y + (h - 58) / 2 + 32], fill=(25, 29, 19))
        i_play(d, x + w / 2 + 2, y + (h - 58) / 2 + 8, 11, ON_PRIMARY)
    if badge:
        bw = tw(d, badge, 12, medium=True) + 18
        rr(d, [x + w - bw - 16, y + h - 92, x + w - 16, y + h - 66], 8, fill=(25, 29, 19))
        text(d, (x + w - 16 - bw / 2, y + h - 79), badge, 12, ON_PRIMARY, medium=True, anchor="mm")
    text(d, (x + 14, y + h - 44), label, 14, TEXT, medium=True)
    text(d, (x + 14, y + h - 22), "12 Des 2026", 12, MUTED)

def s02():
    img, d = screen()
    title(d, "Backup Foto", back=True)
    i_grid(d, W - 70, 84, 13, TEXT)
    i_dots(d, W - 36, 84, 11, TEXT)
    x = 24
    for i, lab in enumerate(["Semua", "Foto", "Video", "Dokumen"]):
        x = chip(d, x, 140, lab, fill=PRIMARY if i == 0 else S_CONTAINER,
                 fg=ON_PRIMARY if i == 0 else ON_P_CONTAINER, size=15) + 12
    text(d, (28, 212), "638 berkas · 21,7 GB", 15, MUTED)
    text(d, (W - 28, 212), "Terbaru dulu", 15, PRIMARY, medium=True, anchor="ra")
    items = [("foto", "IMG_20261212.jpg", ""), ("video", "VID_gerbang.mp4", "0:42"),
             ("foto", "IMG_keluarga.jpg", ""), ("foto", "IMG_20261210.jpg", ""),
             ("video", "VID_persib.mp4", "2:17"), ("foto", "IMG_sawah.jpg", ""),
             ("foto", "IMG_20261208.jpg", ""), ("foto", "IMG_kopi.jpg", ""),
             ("video", "VID_hujan.mp4", "1:05"), ("foto", "IMG_20261205.jpg", ""),
             ("foto", "IMG_bandung.jpg", ""), ("video", "VID_malam.mp4", "0:31")]
    cw, chh, gap = 156, 174, 12
    for i, (kind, label, badge) in enumerate(items):
        x = 24 + (i % 3) * (cw + gap)
        y = 246 + (i // 3) * (chh + gap)
        thumb(d, x, y, cw, chh, kind, label[:16], badge)
    fab(d)
    bottom_nav(d, 0)
    return img

# ---------------- 03 Transfer ----------------
def s03():
    img, d = screen()
    title(d, "Transfer")
    x = chip(d, 24, 132, "2 aktif", fill=PRIMARY, fg=ON_PRIMARY, size=15, icon=i_swap)
    chip(d, x + 12, 132, "14 selesai hari ini", size=15, icon=i_check)
    character(d, W - 72, 148, 0.42, "wave")
    text(d, (28, 206), "Sedang berjalan", 20, TEXT, bold=True)
    # upload card
    rr(d, [24, 246, W - 24, 416], 30, fill=SURFACE)
    scallop(d, 78, 300, 30, P_CONTAINER)
    i_upload(d, 78, 300, 15, PRIMARY)
    text(d, (128, 268), "backup-laptop-2026.zip", 18, TEXT, bold=True)
    text(d, (128, 298), "Ke Saved Messages · 1,42 GB", 14, MUTED)
    d.ellipse([W - 92, 266, W - 44, 314], fill=S_CONTAINER)
    i_pause(d, W - 68, 290, 11, PRIMARY)
    wavy_progress(d, 48, 356, W - 150, 0.68)
    text(d, (W - 48, 356), "68%", 17, TEXT, bold=True, anchor="rm")
    text(d, (48, 384), "8,4 MB/dtk · sisa ±54 dtk", 14, MUTED)
    # download card
    rr(d, [24, 436, W - 24, 606], 30, fill=SURFACE)
    scallop(d, 78, 490, 30, S_CONTAINER)
    i_download(d, 78, 490, 15, PRIMARY)
    text(d, (128, 458), "VID_persib_full.mp4", 18, TEXT, bold=True)
    text(d, (128, 488), "Dari Backup Foto · 842 MB", 14, MUTED)
    d.ellipse([W - 92, 456, W - 44, 504], fill=S_CONTAINER)
    i_pause(d, W - 68, 480, 11, PRIMARY)
    wavy_progress(d, 48, 546, W - 150, 0.23)
    text(d, (W - 48, 546), "23%", 17, TEXT, bold=True, anchor="rm")
    text(d, (48, 574), "5,1 MB/dtk · sisa ±2 mnt", 14, MUTED)
    text(d, (28, 646), "Selesai", 20, TEXT, bold=True)
    done = [("laporan-desember.pdf", "Dokumen Kerja · 4,2 MB", i_doc),
            ("IMG_keluarga.jpg", "Backup Foto · 6,8 MB", i_image)]
    y = 686
    for name, sub, icon in done:
        rr(d, [24, y, W - 24, y + 96], 28, fill=SURFACE)
        scallop(d, 74, y + 48, 27, P_CONTAINER)
        icon(d, 74, y + 48, 14, PRIMARY)
        text(d, (120, y + 24), name, 17, TEXT, bold=True)
        text(d, (120, y + 54), sub, 14, MUTED)
        chip(d, W - 150, y + 31, "Selesai", icon=i_check)
        y += 108
    text(d, (28, y + 2), "Antrean", 20, TEXT, bold=True)
    rr(d, [24, y + 38, W - 24, y + 134], 28, fill=SURFACE)
    scallop(d, 74, y + 86, 27, S_CONTAINER)
    i_archive(d, 74, y + 86, 14, PRIMARY)
    text(d, (120, y + 60), "arsip-proyek-2025.7z", 17, TEXT, bold=True)
    text(d, (120, y + 90), "Ke Arsip APK & ISO · 1,9 GB", 14, MUTED)
    chip(d, W - 168, y + 69, "Menunggu", icon=i_clock)
    bottom_nav(d, 1)
    return img

# ---------------- 04 Detail berkas (sheet) ----------------
def s04():
    img = s01()
    img2 = Image.blend(img, Image.new("RGB", (W, H), (30, 34, 24)), 0.45)
    d = ImageDraw.Draw(img2)
    rr(d, [0, 300, W, H + 40], 36, fill=SURFACE)
    rr(d, [W / 2 - 28, 322, W / 2 + 28, 330], 4, fill=OUTLINE)
    # preview
    rr(d, [24, 356, W - 24, 640], 28, fill=(196, 222, 160))
    d.ellipse([W - 150, 392, W - 84, 458], fill=(255, 248, 220))
    d.polygon([(24, 640), (210, 470), (360, 640)], fill=(120, 160, 90))
    d.polygon([(220, 640), (400, 500), (W - 24, 640)], fill=(90, 135, 70))
    text(d, (28, 668), "IMG_keluarga.jpg", 24, TEXT, bold=True)
    text(d, (28, 704), "Backup Foto · diunggah 12 Des 2026, 19:42", 15, MUTED)
    x = chip(d, 28, 736, "6,8 MB", icon=i_doc)
    x = chip(d, x + 10, 736, "4032 × 3024", icon=i_image) + 10
    chip(d, x, 736, "JPEG")
    actions = [("Unduh", i_download, True), ("Bagikan", i_share, False),
               ("Pindah", i_move, False), ("Hapus", i_trash, False)]
    bw = (W - 48 - 36) / 4
    for i, (lab, icon, primary) in enumerate(actions):
        x = 24 + i * (bw + 12)
        rr(d, [x, 800, x + bw, 892], 24, fill=PRIMARY if primary else S_CONTAINER)
        icon(d, x + bw / 2, 836, 14, ON_PRIMARY if primary else PRIMARY)
        text(d, (x + bw / 2, 866), lab, 14, ON_PRIMARY if primary else ON_P_CONTAINER,
             medium=True, anchor="ma")
    rows = [("Lokasi", "Channel Backup Foto"), ("ID pesan Telegram", "#48213"),
            ("Tersimpan offline", "Belum")]
    y = 928
    for k, v in rows:
        text(d, (28, y), k, 15, MUTED)
        text(d, (W - 28, y), v, 15, TEXT, medium=True, anchor="ra")
        y += 44
    return img2

# ---------------- 05 Lainnya ----------------
def menu_row(d, y, icon, name, sub, h=92):
    rr(d, [24, y, W - 24, y + h], 28, fill=SURFACE)
    scallop(d, 76, y + h / 2, 28, P_CONTAINER)
    icon(d, 76, y + h / 2, 14, PRIMARY)
    text(d, (124, y + 22), name, 18, TEXT, bold=True)
    text(d, (124, y + 52), sub, 14, MUTED)
    i_chev(d, W - 58, y + h / 2, 11, MUTED)
    return y + h + 12

def s05():
    img, d = screen()
    title(d, "Lainnya")
    rr(d, [24, 132, W - 24, 252], 30, fill=SURFACE)
    d.ellipse([48, 154, 124, 230], fill=P_CONTAINER)
    text(d, (86, 192), "A", 34, ON_P_CONTAINER, bold=True, anchor="mm")
    text(d, (148, 160), "Anggi Al Ansori", 20, TEXT, bold=True)
    text(d, (148, 192), "+62 812-••••-••90 · @anggialansori", 14, MUTED)
    chip(d, 148, 212, "Terhubung", icon=i_check)
    character(d, W - 84, 196, 0.5, "wave")
    y = 272
    y = menu_row(d, y, i_palette, "Tampilan", "Tema, skema warna")
    y = menu_row(d, y, i_user, "Akun Telegram", "Sesi, folder channel, keluar")
    y = menu_row(d, y, i_cloud, "Penyimpanan & cache", "48,2 GB di Telegram · cache 312 MB")
    y = menu_row(d, y, i_shield, "Keamanan", "Kunci aplikasi, sidik jari")
    y = menu_row(d, y, i_heart, "Dukung pengembang", "Terima kasih (˶ᵔᵕᵔ˶)")
    y = menu_row(d, y, i_doc, "Bahasa", "Bahasa Indonesia")
    y = menu_row(d, y, i_info, "Tentang MangDrive", "Versi 0.1.0 · lisensi GPL-3.0")
    bottom_nav(d, 3)
    return img

# ---------------- 06 Tampilan ----------------
def nav_preview(d, x, y, w, h, style):
    """Mini navbar preview inside a rounded tile (appearance picker)."""
    rr(d, [x, y, x + w, y + h], 16, fill=(231, 235, 216))
    top = y + h - 30
    cx = x + w / 2
    if style == "floating":
        rr(d, [x + 8, top - 4, x + w - 8, y + h - 6], 13, fill=SURFACE, outline=OUTLINE, width=1)
        rr(d, [x + 12, top, x + 44, y + h - 10], 9, fill=P_CONTAINER)
        for dx in (-18, 0, 18):
            d.ellipse([cx + dx + 8, top + 7, cx + dx + 14, top + 13], fill=MUTED)
        return
    if style == "standar":
        # flexible navigation bar: shorter than baseline (M3 Expressive)
        d.rectangle([x + 4, top + 8, x + w - 4, y + h - 4], fill=SURFACE)
    elif style == "scallop":
        d.rectangle([x + 4, top + 4, x + w - 4, y + h - 4], fill=SURFACE)
        n = 7; r = (w - 8) / n / 2
        for i in range(n):
            ccx = x + 4 + r + i * 2 * r
            d.ellipse([ccx - r, top + 4 - r * 0.7, ccx + r, top + 4 + r * 0.7], fill=SURFACE)
    else:
        pts = []
        for px in range(int(x + 4), int(x + w - 4) + 1, 3):
            t = (px - x) / w
            if style == "double":
                yy = top + 4 * math.cos(4 * math.pi * t)
            elif style == "scoop":
                dist = abs(t - 0.5)
                yy = top + (12 * (0.5 + 0.5 * math.cos(math.pi * dist / 0.22)) if dist < 0.22 else 0)
            elif style == "flowing":
                yy = top + 5 * math.sin(2 * math.pi * t - math.pi / 2) + 2
            elif style == "dome":
                yy = top - 16 * math.exp(-((t - 0.5) / 0.18) ** 2) + 2
            pts.append((px, yy))
        d.polygon(pts + [(x + w - 4, y + h - 4), (x + 4, y + h - 4)], fill=SURFACE)
    # centre FAB + side dots (standar keeps corner FAB)
    if style == "standar":
        rr(d, [x + w - 30, top - 26, x + w - 8, top - 4], 7, fill=LIME)
        for dx in (-38, -14, 10, 30):
            d.ellipse([cx + dx - 3, top + 10, cx + dx + 3, top + 16], fill=MUTED)
    else:
        d.ellipse([cx - 12, top - 22, cx + 12, top + 2], fill=LIME)
        d.line([cx - 5, top - 10, cx + 5, top - 10], fill=ON_P_CONTAINER, width=3)
        d.line([cx, top - 15, cx, top - 5], fill=ON_P_CONTAINER, width=3)
        for dx in (-40, -22, 22, 40):
            d.ellipse([cx + dx - 3, top + 10, cx + dx + 3, top + 16], fill=MUTED)


def s06():
    img, d = screen()
    title(d, "Tampilan", back=True)
    # Tema aplikasi
    rr(d, [24, 140, W - 24, 292], 30, fill=SURFACE)
    scallop(d, 76, 182, 24, P_CONTAINER)
    i_sun(d, 76, 182, 12, PRIMARY)
    text(d, (118, 182), "Tema aplikasi", 19, TEXT, bold=True, anchor="lm")
    segs = [("Sistem", i_info), ("Terang", i_sun), ("Gelap", i_moon)]
    bw = (W - 48 - 32 - 24) / 3
    for i, (lab, icon) in enumerate(segs):
        x = 40 + i * (bw + 12)
        sel = i == 1
        rr(d, [x, 216, x + bw, 272], 28, fill=PRIMARY if sel else S_CONTAINER)
        icon(d, x + 32, 244, 11, ON_PRIMARY if sel else MUTED)
        text(d, (x + 52, 244), lab, 16, ON_PRIMARY if sel else TEXT, medium=True, anchor="lm")
    # Skema warna
    rr(d, [24, 312, W - 24, 488], 30, fill=SURFACE)
    scallop(d, 76, 356, 24, P_CONTAINER)
    i_palette(d, 76, 356, 12, PRIMARY)
    text(d, (118, 344), "Skema warna", 19, TEXT, bold=True)
    text(d, (118, 372), "Pilih warna dasar (seed) · Mang ikut berubah", 14, MUTED)
    character(d, W - 76, 360, 0.36, "heart")
    seeds = [(91, 140, 30), (30, 136, 229), (124, 77, 255), (216, 27, 154), (224, 138, 0), (0, 137, 123)]
    for i, c in enumerate(seeds):
        cx = 76 + i * 78
        d.ellipse([cx - 28, 404, cx + 28, 460], fill=c)
        if i == 0:
            d.ellipse([cx - 36, 396, cx + 36, 468], outline=PRIMARY, width=4)
            i_check(d, cx, 432, 12, ON_PRIMARY)
    # Gaya navbar (baru di v5)
    rr(d, [24, 508, W - 24, 852], 30, fill=SURFACE)
    scallop(d, 76, 552, 24, P_CONTAINER)
    i_swap(d, 76, 552, 12, PRIMARY)
    text(d, (118, 540), "Gaya navbar", 19, TEXT, bold=True)
    text(d, (118, 568), "Bentuk navigasi bawah, bebas diganti", 14, MUTED)
    styles = [("Standar flex", "standar"), ("Double-hump", "double"), ("Scoop", "scoop"),
              ("Flowing", "flowing"), ("Scalloped", "scallop"), ("Dome", "dome"),
              ("Floating pill", "floating")]
    tw, th = 112, 78
    for i, (lab, style) in enumerate(styles):
        col, row = i % 4, i // 4
        x = 42 + col * (tw + 12)
        y = 592 + row * (th + 30)
        sel = style == "double"
        if sel:
            rr(d, [x - 4, y - 4, x + tw + 4, y + th + 4], 20, outline=PRIMARY, width=4)
        nav_preview(d, x, y, tw, th, style)
        if sel:
            d.ellipse([x + tw - 26, y + 8, x + tw - 4, y + 30], fill=PRIMARY)
            i_check(d, x + tw - 15, y + 19, 7, ON_PRIMARY)
        text(d, (x + tw / 2, y + th + 8), lab, 14, TEXT if sel else MUTED,
             medium=sel, anchor="ma")
    # Tema hitam pekat (sebagian, layar bisa digeser)
    rr(d, [24, 876, W - 24, 978], 30, fill=SURFACE)
    scallop(d, 76, 927, 24, S_CONTAINER)
    i_moon(d, 76, 927, 12, PRIMARY)
    text(d, (118, 905), "Tema hitam pekat", 18, TEXT, bold=True)
    text(d, (118, 935), "Hitam murni untuk layar OLED", 14, MUTED)
    switch(d, W - 110, 909, on=False)
    bottom_nav(d, 3)
    return img


# ---------------- 07 Masuk ----------------
def field(d, y, label, value, helper=None):
    rr(d, [24, y, W - 24, y + 84], 20, fill=SURFACE, outline=OUTLINE, width=2)
    text(d, (48, y + 14), label, 13, PRIMARY, medium=True)
    text(d, (48, y + 42), value, 19, TEXT)
    if helper:
        text(d, (28, y + 96), helper, 13, MUTED)
    return y + (128 if helper else 108)

def s07():
    img, d = screen()
    scallop(d, W / 2, 196, 118, P_CONTAINER)
    character(d, W / 2, 204, 1.02, "wave")
    text(d, (W / 2, 330), "MangDrive", 40, TEXT, bold=True, anchor="ma")
    text(d, (W / 2, 386), "Drive pribadi dari akun Telegram kamu", 17, MUTED, anchor="ma")
    y = 446
    y = field(d, y, "API ID", "12345678", "Dari my.telegram.org → API development tools")
    y = field(d, y, "API Hash", "••••••••••••••••••••••••••••••••")
    y = field(d, y, "Nomor telepon", "+62 812-3456-7890")
    rr(d, [24, y + 8, W - 24, y + 92], 42, fill=PRIMARY)
    text(d, (W / 2, y + 50), "Kirim kode masuk", 19, ON_PRIMARY, bold=True, anchor="mm")
    text(d, (W / 2, y + 124), "Kode dikirim lewat aplikasi Telegram.", 14, MUTED, anchor="ma")
    text(d, (W / 2, y + 152), "Kredensial hanya tersimpan di perangkat ini.", 14, MUTED, anchor="ma")
    chip(d, W / 2 - 132, H - 120, "Bukan afiliasi Telegram", fill=S_CONTAINER, icon=i_info)
    return img


# ---------------- 08 Favorit (empty state) ----------------
def s08():
    img, d = screen()
    title(d, "Favorit")
    scallop(d, W / 2, 430, 168, P_CONTAINER)
    character(d, W / 2, 446, 1.35, "sleep")
    text(d, (W / 2, 672), "Belum ada favorit", 28, TEXT, bold=True, anchor="ma")
    text(d, (W / 2, 720), "Tandai berkas dengan hati supaya", 17, MUTED, anchor="ma")
    text(d, (W / 2, 748), "cepat ditemukan di sini. Mang menunggu.", 17, MUTED, anchor="ma")
    rr(d, [110, 812, W - 110, 892], 40, fill=PRIMARY)
    i_folder(d, 178, 852, 13, ON_PRIMARY)
    text(d, (206, 852), "Jelajahi berkas", 19, ON_PRIMARY, bold=True, anchor="lm")
    bottom_nav(d, 2)
    return img

SCREENS = [("01-berkas", s01), ("02-isi-folder", s02), ("03-transfer", s03),
           ("04-detail-berkas", s04), ("05-lainnya", s05), ("06-tampilan", s06),
           ("07-masuk", s07), ("08-favorit-kosong", s08)]

if __name__ == "__main__":
    imgs = []
    for name, fn in SCREENS:
        im = fn()
        path = os.path.join(OUT, f"mangdrive-mockup-v6-{name}.png")
        im.save(path)
        imgs.append(im)
        print("wrote", path)
    # contact sheet 4 + 3
    cols, rows, pad = 4, 2, 18
    sw, sh = W // 2, H // 2
    sheet = Image.new("RGB", (cols * sw + (cols + 1) * pad, rows * sh + (rows + 1) * pad), (228, 232, 214))
    for i, im in enumerate(imgs):
        small = im.resize((sw, sh), Image.LANCZOS)
        x = pad + (i % cols) * (sw + pad)
        y = pad + (i // cols) * (sh + pad)
        sheet.paste(small, (x, y))
    path = os.path.join(OUT, "mangdrive-mockup-v6-sheet.png")
    sheet.save(path)
    print("wrote", path)
