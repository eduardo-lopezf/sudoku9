"""Dibuja para los documentos los parches de los ocho dan añadidos en la 2.37 y los de shin gi tai y sōke, que no están en la app, con el estilo de GradeView.java. Requiere macOS y Pillow.

Uso: python3 tools/make_patches.py [carpeta]   (por defecto, docs/grados)
Con --all añade godan y jūgodan, para comparar con los que ya existían.
"""
import glob
import math
import os
import sys
import unicodedata

from PIL import Image, ImageDraw, ImageFont

RED, BLACK, WHITE = "#DB2F2F", "#111214", "#FFFFFF"
ORANGE, GREEN, BLUE = "#F5961E", "#07451F", "#2FA8DC"
GOLD = "#F0BE3A"
SHIDOSHI, SHIHAN = (RED, BLACK, WHITE), (ORANGE, GREEN, BLUE)
HONOR, HEAD = (RED, GOLD, GOLD), (GOLD, "#A31919", "#A31919")
# Archivo, kanji, nombre, colores (fondo, texto, borde) y estrellas doradas.
NEW = [("rokudan", "六段", "rokudan", SHIDOSHI, 1), ("nanadan", "七段", "nanadan", SHIDOSHI, 2),
       ("hachidan", "八段", "hachidan", SHIDOSHI, 3), ("kudan", "九段", "kudan", SHIDOSHI, 4),
       ("juichidan", "十一段", "jūichidan", SHIHAN, 1), ("junidan", "十二段", "jūnidan", SHIHAN, 2),
       ("jusandan", "十三段", "jūsandan", SHIHAN, 3), ("juyondan", "十四段", "jūyondan", SHIHAN, 4),
       ("shingitai", "心技体", "shin gi tai", HONOR, 0), ("soke", "宗家", "sōke", HEAD, 0)]
OLD = [("godan", "五段", "godan", SHIDOSHI, 0), ("jugodan", "十五段", "jūgodan", SHIHAN, 5)]
S = 12  # Se dibuja a 12 píxeles por unidad y se reduce a 3: 360 × 432.


def font(folder, name, style, size):
    for path in glob.glob(folder + "/*.tt[cf]"):
        if name not in unicodedata.normalize("NFC", os.path.basename(path)):
            continue
        for i in range(20):
            try:
                f = ImageFont.truetype(path, round(size * S), index=i)
            except OSError:
                break
            if f.getname()[1] == style and "Pr6N" not in f.getname()[0]:
                return f
    sys.exit(f"Falta la letra {name} {style}")


def patch(kanji, name, colors, stars):
    back, ink, edge = colors
    im = Image.new("RGBA", (120 * S, 144 * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    for r, c in ((58.5, "#8A8F96"), (57, edge), (51, back)):
        d.ellipse([(60 - r) * S, (84 - r) * S, (60 + r) * S, (84 + r) * S], fill=c)
    big = font("/System/Library/Fonts", "明朝", "W6", 29 if len(kanji) > 2 else 39)
    if colors is SHIDOSHI:
        d.text((60 * S, 90 * S), kanji, WHITE, big, anchor="ms", stroke_width=2 * S, stroke_fill=WHITE)
    d.text((60 * S, 90 * S), kanji, ink, big, anchor="ms")
    d.text((60 * S, 113 * S), name, ink, font("/System/Library/Fonts", "HelveticaNeue", "Medium", 15), anchor="ms",
           stroke_width=S // 12, stroke_fill=ink)
    for i in range(stars):
        a = math.radians((i - (stars - 1) / 2) * 16)
        x, y = 60 + 68 * math.sin(a), 84 - 68 * math.cos(a)
        p = []
        for j in range(10):
            b, r = -math.pi / 2 + j * math.pi / 5, 3.2 if j % 2 else 7.5
            p.append(((x + r * math.cos(b)) * S, (y + r * math.sin(b)) * S))
        d.polygon(p, fill=GOLD)
        d.line(p + p[:2], fill="#96700F", width=round(.8 * S), joint="curve")
    return im.resize((360, 432), Image.LANCZOS)


if __name__ == "__main__":
    args = [a for a in sys.argv[1:] if a != "--all"]
    out = args[0] if args else os.path.join(os.path.dirname(__file__), "..", "docs", "grados")
    os.makedirs(out, exist_ok=True)
    for file, *spec in NEW + (OLD if "--all" in sys.argv else []):
        patch(*spec).save(os.path.join(out, file + ".png"), optimize=True)
