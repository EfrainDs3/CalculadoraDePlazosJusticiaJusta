"""Checks real QR decoding, safe URLs and the unpublished configuration."""
import json
from pathlib import Path
import tempfile
import unittest
import cv2
from build_download import build, read_config


class DownloadPageTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.config = self.root / "brand.json"

    def write(self, page="https://juridica.example/descargar/", apk="https://juridica.example/app.apk", brand="Marca de prueba"):
        self.config.write_text(json.dumps(dict(brandName=brand, publicPageUrl=page, apkUrl=apk)), encoding="utf-8")

    def test_qr_decodes_to_the_page_and_not_the_apk(self):
        self.write()
        output = self.root / "page"
        config = build(self.config, output)
        image = cv2.imread(str(output / "qr.png"))
        decoded, _, _ = cv2.QRCodeDetector().detectAndDecode(image)
        self.assertEqual(config["publicPageUrl"], decoded)
        self.assertNotEqual(config["apkUrl"], decoded)
        self.assertTrue((output / "qr.svg").exists())

    def test_pending_domain_has_no_fake_qr(self):
        self.write(page="", apk="")
        output = self.root / "page"
        build(self.config, output)
        self.assertFalse((output / "qr.png").exists())
        self.assertIn('"apkUrl": ""', (output / "config.js").read_text())

    def test_rebuild_removes_obsolete_qr(self):
        self.write()
        output = self.root / "page"
        build(self.config, output)
        self.write(page="", apk="")
        build(self.config, output)
        self.assertFalse((output / "qr.png").exists())

    def test_rejects_unsafe_and_incomplete_urls(self):
        for page in ("javascript:alert(1)", "http://ejemplo.pe/", "https://", "https://user:password@ejemplo.pe/", "https://ejemplo.pe/a b"):
            self.write(page=page)
            with self.assertRaises(ValueError):
                read_config(self.config)

    def test_brand_is_written_as_data(self):
        self.write(brand="Estudio <Legal> & Asociados")
        output = self.root / "page"
        build(self.config, output)
        self.assertIn("\\u003cLegal>", (output / "config.js").read_text())


if __name__ == "__main__":
    unittest.main()
