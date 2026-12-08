"""Trace native Android launcher vectors from the supplied brand symbol; keep PNG unchanged."""
from pathlib import Path
import cv2
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]


def trace(mask):
    contours, _ = cv2.findContours(mask.astype("uint8"), cv2.RETR_LIST, cv2.CHAIN_APPROX_SIMPLE)
    paths = []
    for contour in contours:
        if cv2.contourArea(contour) < .6:
            continue
        points = cv2.approxPolyDP(contour, .45, True).reshape(-1, 2)
        coordinates = [(23 + float(x) * 62 / 305, 33 + float(y) * 62 / 305) for x, y in points]
        paths.append("M" + " L".join(f"{x:.2f},{y:.2f}" for x, y in coordinates) + " Z")
    return " ".join(paths)


def vector(paths, background=False):
    text = '<?xml version="1.0" encoding="utf-8"?>\n'
    text += '<!-- Traced from the supplied Justicia Justa symbol; original PNG retained in branding/. -->\n'
    text += '<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">\n'
    if background:
        text += '    <path android:fillColor="#FFFFFF" android:pathData="M0,0 H108 V108 H0 Z" />\n'
    for path, color in paths:
        text += f'    <path android:fillColor="{color}" android:fillType="evenOdd" android:pathData="{path}" />\n'
    return text + '</vector>\n'


def main():
    image = np.array(Image.open(ROOT / "branding/justicia-justa-logo.png").convert("RGBA"))[441:649, 119:424]
    red, green, blue, alpha = (image[:, :, index] for index in range(4))
    y, x = np.indices(alpha.shape)
    # Separate the pyramid from the nearby J, while preserving its widening lower steps.
    opaque = (alpha > 80) & (green > 40) & (blue > 40) & (red < 100) & (x <= 185 + .72 * y)
    masks = [(opaque & (green < 120), "#007071"),
             (opaque & (green >= 120) & (green < 160), "#00999A"),
             (opaque & (green >= 160), "#00B4B1")]
    colored = [(trace(mask), color) for mask, color in masks]
    drawable = ROOT / "app/src/main/res/drawable"
    (drawable / "justicia_symbol.xml").write_text(vector(colored), encoding="utf-8")
    (drawable / "justicia_symbol_monochrome.xml").write_text(vector([(trace(opaque), "#000000")]), encoding="utf-8")
    (drawable / "justicia_launcher_legacy.xml").write_text(vector(colored, True), encoding="utf-8")
    print("Native launcher vectors prepared; original PNG unchanged.")


if __name__ == "__main__":
    main()
