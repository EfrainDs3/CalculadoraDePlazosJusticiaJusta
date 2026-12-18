"""Prepare Android and web artwork from the two supplied AlgoritmIA originals."""
from pathlib import Path

import cv2
import numpy as np
from PIL import Image, ImageDraw


ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app/src/main/res"
DRAWABLE = RES / "drawable-nodpi"
PLUM = "#1E0B1A"


def save_wordmarks():
    original = np.array(Image.open(ROOT / "branding/algoritmia-logo.png").convert("RGBA"))
    # The supplied lockup places the two lines of lettering to the right of the symbol.
    columns = np.arange(original.shape[1])
    for suffix, lettering, initials in (
        ("light", (30, 11, 26), (164, 0, 166)),
        ("dark", (251, 247, 242), (255, 209, 54)),
    ):
        pixels = original.copy()
        pixels[:, columns >= 201, :3] = lettering
        pixels[:, columns >= 376, :3] = initials
        logo = Image.fromarray(pixels)
        logo.crop(logo.getchannel("A").getbbox()).save(DRAWABLE / f"algoritmia_logo_{suffix}.png")


def extract_symbol():
    original = Image.open(ROOT / "branding/algoritmia-symbol.jpeg").convert("RGB")
    red = np.array(original)[:, :, 0]
    # Only the outer gold rims are needed to separate the three pieces from the backdrop.
    contours, _ = cv2.findContours((red > 160).astype("uint8"), cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
    mask = np.zeros_like(red)
    pieces = [contour for contour in contours if cv2.contourArea(contour) > 1000]
    if len(pieces) != 3:
        raise ValueError("Expected three parts in the supplied symbol")
    cv2.drawContours(mask, pieces, -1, 255, cv2.FILLED, lineType=cv2.LINE_AA)
    original.putalpha(Image.fromarray(mask))
    return original.crop(original.getchannel("A").getbbox())


def save_icons(symbol):
    side = 512
    adaptive = Image.new("RGBA", (side, side))
    mark = symbol.copy()
    mark.thumbnail((int(side * .52), int(side * .52)), Image.Resampling.LANCZOS)
    adaptive.alpha_composite(mark, ((side - mark.width) // 2, (side - mark.height) // 2))
    adaptive.save(DRAWABLE / "algoritmia_foreground.png", optimize=True)

    icon = Image.new("RGBA", (side, side))
    ImageDraw.Draw(icon).rounded_rectangle((0, 0, side - 1, side - 1), radius=105, fill=PLUM)
    symbol.thumbnail((345, 345), Image.Resampling.LANCZOS)
    icon.alpha_composite(symbol, ((side - symbol.width) // 2, (side - symbol.height) // 2))
    icon.save(ROOT / "app/src/main/ic_launcher-playstore.png")
    for density, size in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)):
        icon.resize((size, size), Image.Resampling.LANCZOS).save(RES / f"mipmap-{density}/ic_launcher.png")


if __name__ == "__main__":
    save_wordmarks()
    save_icons(extract_symbol())
