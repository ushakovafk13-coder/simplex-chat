#!/usr/bin/env python3
"""Draw ТЕНЬ marks in place of SimpleX logos. The letters are rectilinear, so no font is needed."""
import pathlib
from PIL import Image, ImageDraw

REPO = pathlib.Path(__file__).resolve().parents[2]
MP = REPO / "apps/multiplatform"
IMG = MP / "common/src/commonMain/moko-resources/images"
RES = MP / "android/src/main/res"

LIGHT_INK = (217, 220, 224, 255)   # launcher foreground, #D9DCE0
DARK_INK = (31, 34, 38, 255)       # graphite
BG = (20, 22, 25, 255)

# glyphs on a 10x14 grid, stroke 2
GLYPHS = {
    "Т": [(0, 0, 10, 2), (4, 0, 6, 14)],
    "Е": [(0, 0, 2, 14), (0, 0, 10, 2), (0, 6, 8, 8), (0, 12, 10, 14)],
    "Н": [(0, 0, 2, 14), (8, 0, 10, 14), (0, 6, 10, 8)],
    "Ь": [(0, 0, 2, 14), (0, 6, 9, 8), (0, 12, 9, 14), (8, 6, 10, 14)],
}

def draw_text(d, text, x, y, unit, ink, gap=4):
    for ch in text:
        for (a, b, c, e) in GLYPHS[ch]:
            d.rectangle([x + a * unit, y + b * unit, x + c * unit - 1, y + e * unit - 1], fill=ink)
        x += (10 + gap) * unit

def wordmark(path, size, ink):
    w, h = size
    im = Image.new("RGBA", size, (0, 0, 0, 0))
    unit = h * 0.8 / 14
    unit = min(unit, w / (4 * 10 + 3 * 4) * 0.95)
    unit = int(unit)
    tw, th = (4 * 10 + 3 * 4) * unit, 14 * unit
    draw_text(ImageDraw.Draw(im), "ТЕНЬ", (w - tw) // 2, (h - th) // 2, unit, ink)
    im.save(path)

def mark(path, side, ink, bg=None, scale=0.5):
    im = Image.new("RGBA", (side, side), bg or (0, 0, 0, 0))
    unit = max(1, int(side * scale / 14))
    tw, th = 10 * unit, 14 * unit
    draw_text(ImageDraw.Draw(im), "Т", (side - tw) // 2, (side - th) // 2, unit, ink)
    im.save(path)

wordmark(IMG / "logo@4x.png", (768, 189), DARK_INK)
wordmark(IMG / "logo_light@4x.png", (768, 190), LIGHT_INK)
mark(IMG / "ic_simplex_light@4x.png", 300, LIGHT_INK, BG)
mark(IMG / "ic_simplex_dark@4x.png", 180, LIGHT_INK, (40, 44, 50, 255))
for dens, side in {"mdpi": 24, "hdpi": 36, "xhdpi": 48, "xxhdpi": 72, "xxxhdpi": 96}.items():
    for name in ("ntf_icon", "ntf_service_icon"):
        mark(RES / f"drawable-{dens}" / f"{name}.png", side, (255, 255, 255, 255), scale=0.75)
for name, ink in (("logo.png", DARK_INK), ("logo_light.png", LIGHT_INK)):
    wordmark(RES / "drawable" / name, Image.open(RES / "drawable" / name).size, ink)
mark(RES / "drawable-hdpi" / "icon.png", 784, LIGHT_INK, (43, 46, 51, 255))
# centre of QR codes: drawn at 1.5x the white circle, so the letter stays small
qr = MP / "common/src/androidMain/res/drawable/icon_foreground_android_common.png"
mark(qr, Image.open(qr).size[0], DARK_INK, scale=0.36)
