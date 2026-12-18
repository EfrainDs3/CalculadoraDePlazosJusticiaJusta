"""Build the portable landing page and generate its QR from the shared brand configuration."""
from pathlib import Path
from urllib.parse import urlparse
import argparse
import json
import shutil

ROOT = Path(__file__).resolve().parents[1]


def read_config(path, preview=False):
    config = json.loads(Path(path).read_text(encoding="utf-8"))
    if not isinstance(config.get("brandName"), str) or not config["brandName"].strip():
        raise ValueError("brandName debe ser un nombre no vacío.")
    for key in ("publicPageUrl", "apkUrl"):
        value = config.get(key)
        if not isinstance(value, str):
            raise ValueError(f"{key} debe ser una cadena (vacía mientras esté pendiente).")
        if value:
            parsed = urlparse(value)
            local = preview and parsed.scheme == "http" and parsed.hostname in ("localhost", "127.0.0.1")
            if not ((parsed.scheme == "https" and parsed.hostname) or local) or parsed.username or parsed.password:
                raise ValueError(f"{key} debe ser una URL pública HTTPS sin credenciales.")
            if any(char.isspace() for char in value):
                raise ValueError(f"{key} contiene espacios.")
    return config


def build(config_path, output, preview=False):
    config = read_config(config_path, preview)
    output = Path(output)
    output.mkdir(parents=True, exist_ok=True)
    for name in ("index.html", "styles.css", "page.js"):
        shutil.copyfile(ROOT / "web/download" / name, output / name)
    shutil.copyfile(ROOT / "LICENSE", output / "LICENSE.txt")
    android = ROOT / "app/src/main"
    shutil.copyfile(android / "res/drawable-nodpi/algoritmia_logo_light.png", output / "logo.png")
    shutil.copyfile(android / "res/mipmap-xhdpi/ic_launcher.png", output / "icon.png")
    fonts = output / "fonts"
    fonts.mkdir(exist_ok=True)
    for font in (android / "res/font").glob("*.ttf"):
        shutil.copyfile(font, fonts / font.name)
    for license_file in (android / "assets/licenses").glob("*-OFL.txt"):
        shutil.copyfile(license_file, fonts / license_file.name)
    # Escaping '<' also makes this safe if embedded in a script tag by the host CMS.
    payload = json.dumps(config, ensure_ascii=True).replace("<", "\\u003c")
    (output / "config.js").write_text("window.DOWNLOAD_CONFIG = " + payload + ";\n", encoding="utf-8")
    for name in ("qr.png", "qr.svg"):
        (output / name).unlink(missing_ok=True)
    if config["publicPageUrl"]:
        import qrcode
        import qrcode.image.svg
        qr = qrcode.QRCode(error_correction=qrcode.constants.ERROR_CORRECT_M, box_size=10, border=4)
        qr.add_data(config["publicPageUrl"])
        qr.make(fit=True)
        qr.make_image(fill_color="black", back_color="white").save(output / "qr.png")
        qr.make_image(image_factory=qrcode.image.svg.SvgPathImage).save(output / "qr.svg")
    return config


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--config", type=Path, default=ROOT / "config/brand.json")
    parser.add_argument("--output", type=Path, default=ROOT / "web/download/dist")
    parser.add_argument("--preview", action="store_true", help="Permite HTTP solo en localhost para pruebas.")
    args = parser.parse_args()
    config = build(args.config, args.output, args.preview)
    print(f"Página preparada en {args.output.resolve()}")
    print("QR generado para: " + config["publicPageUrl"] if config["publicPageUrl"] else
          "QR pendiente: configura publicPageUrl con la URL real y vuelve a ejecutar este comando.")
