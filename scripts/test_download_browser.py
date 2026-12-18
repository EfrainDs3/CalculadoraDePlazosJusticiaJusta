"""Visual and functional QA of the unconfigured and configured page using local Edge."""
from functools import partial
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from pathlib import Path
import hashlib
import json
import shutil
import tempfile
import threading
from playwright.sync_api import sync_playwright
from build_download import ROOT, build


class QuietHandler(SimpleHTTPRequestHandler):
    def log_message(self, format, *args):
        pass


def main():
    apk_dir = ROOT / "app/build/outputs/apk/debug"
    metadata = apk_dir / "output-metadata.json"
    if not metadata.exists():
        raise RuntimeError("Compila primero :app:assembleDebug para probar una descarga real.")
    apk = apk_dir / json.loads(metadata.read_text(encoding="utf-8"))["elements"][0]["outputFile"]
    if not apk.exists():
        raise RuntimeError("Compila primero :app:assembleDebug para probar una descarga real.")
    screenshots = ROOT / ".qa/web"
    screenshots.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as temporary:
        root = Path(temporary)
        server = ThreadingHTTPServer(("127.0.0.1", 0), partial(QuietHandler, directory=str(root)))
        base = f"http://127.0.0.1:{server.server_port}"
        thread = threading.Thread(target=server.serve_forever, daemon=True)
        thread.start()
        try:
            pending = build(ROOT / "config/brand.json", root / "pending")
            configured = root / "brand.json"
            configured.write_text(json.dumps(dict(brandName="Marca de prueba", appName=apk.stem,
                publicPageUrl=base + "/ready/", apkUrl=base + "/ready/calculadora.apk")), encoding="utf-8")
            build(configured, root / "ready", preview=True)
            shutil.copyfile(apk, root / "ready/calculadora.apk")
            with sync_playwright() as playwright:
                browser = playwright.chromium.launch(channel="msedge", headless=True)
                errors = []
                page = browser.new_page(accept_downloads=True)
                page.on("pageerror", lambda error: errors.append(str(error)))
                page.on("console", lambda message: errors.append(message.text) if message.type == "error" else None)
                for mode in ("pending", "ready"):
                    for width in (390, 768, 1440):
                        page.set_viewport_size({"width": width, "height": 900})
                        page.goto(base + f"/{mode}/", wait_until="networkidle")
                        brand = pending["brandName"] if mode == "pending" else "Marca de prueba"
                        logo = page.locator("header img")
                        assert logo.get_attribute("alt") == brand
                        assert logo.evaluate("img => img.complete && img.naturalWidth > 0")
                        assert brand in page.title()
                        assert page.evaluate("""["600 24px Fraunces", "16px Manrope", '500 12px "JetBrains Mono"']
                            .every(font => document.fonts.check(font))""")
                        assert page.locator("h1").inner_text() == "Calculadora de\nplazos procesales"
                        assert page.evaluate("document.documentElement.scrollWidth <= window.innerWidth"), (mode, width)
                        assert page.locator("#download").inner_text() == "Descargar para Android"
                        if mode == "pending":
                            assert page.locator("#download").get_attribute("aria-disabled") == "true"
                            assert page.locator("#download").get_attribute("href") is None
                            assert not page.locator("#qr").is_visible()
                        else:
                            assert page.locator("#download").get_attribute("href") == base + "/ready/calculadora.apk"
                            assert page.locator("#qr").is_visible()
                            assert page.locator("#qr").evaluate("image => image.complete && image.naturalWidth > 0")
                            assert page.locator("#public-url").get_attribute("href") == base + "/ready/"
                        page.screenshot(path=str(screenshots / f"{mode}-{width}.png"), full_page=True)
                with page.expect_download() as event:
                    page.locator("#download").click()
                downloaded = root / "downloaded.apk"
                assert event.value.suggested_filename == apk.name
                event.value.save_as(downloaded)
                assert hashlib.sha256(downloaded.read_bytes()).digest() == hashlib.sha256(apk.read_bytes()).digest()
                assert not errors, errors
                browser.close()
            print("PASS: página pendiente y configurada, 390/768/1440 px, sin desbordes ni errores JS; descarga APK íntegra.")
        finally:
            server.shutdown()
            server.server_close()


if __name__ == "__main__":
    main()
