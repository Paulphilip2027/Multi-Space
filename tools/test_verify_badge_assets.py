"""Unit tests for the badge PNG structure validator."""
import importlib.util
from pathlib import Path
import struct
import tempfile
import unittest
import zlib

SPEC = importlib.util.spec_from_file_location(
    "verify_badge_assets",
    Path(__file__).with_name("verify_badge_assets.py"),
)
validator = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(validator)


def chunk(kind, payload):
    crc = zlib.crc32(kind + payload) & 0xFFFFFFFF
    return struct.pack(">I", len(payload)) + kind + payload + struct.pack(">I", crc)


def sample_png(color_type=6, include_idat=True):
    signature = validator.PNG_SIGNATURE
    ihdr = struct.pack(">IIBBBBB", 32, 32, 8, color_type, 0, 0, 0)
    data = signature + chunk(b"IHDR", ihdr)
    if include_idat:
        # A compressed scanline is enough for the structural validator.
        data += chunk(b"IDAT", zlib.compress(b"\\x00" + b"\\x00" * (32 * (4 if color_type == 6 else 3))))
    return data + chunk(b"IEND", b"")


class PngValidatorTests(unittest.TestCase):
    def inspect(self, content):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "sample.png"
            path.write_bytes(content)
            return validator.inspect_png(path)

    def test_accepts_transparent_rgba_png_structure(self):
        self.assertIsNone(self.inspect(sample_png()))

    def test_accepts_transparency_chunk(self):
        ihdr = struct.pack(">IIBBBBB", 32, 32, 8, 2, 0, 0, 0)
        data = validator.PNG_SIGNATURE + chunk(b"IHDR", ihdr)
        data += chunk(b"tRNS", b"\\x00\\x00\\x00\\x00\\x00\\x00")
        data += chunk(b"IDAT", zlib.compress(b"\\x00" + b"\\x00" * (32 * 3)))
        data += chunk(b"IEND", b"")
        self.assertIsNone(self.inspect(data))

    def test_rejects_corrupt_crc(self):
        data = bytearray(sample_png())
        data[29] ^= 0x01
        self.assertIn("CRC mismatch", self.inspect(bytes(data)))

    def test_rejects_png_without_alpha(self):
        self.assertIn("no alpha", self.inspect(sample_png(color_type=2)))

    def test_rejects_missing_image_data(self):
        self.assertIn("missing IDAT", self.inspect(sample_png(include_idat=False)))

    def test_rejects_truncated_chunk(self):
        self.assertIn("truncated", self.inspect(sample_png()[:-5]))


if __name__ == "__main__":
    unittest.main()
