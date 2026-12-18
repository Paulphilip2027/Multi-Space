#!/usr/bin/env python3
"""Check that every catalogue sticker is packaged as a valid alpha-capable PNG.

Run from the repository root:
    python3 tools/verify_badge_assets.py

This checks file presence and PNG structure only. It cannot establish that artwork
is authentic; every image still needs visual comparison with its cited reference.
"""
from pathlib import Path
import struct
import sys

ROOT = Path(__file__).resolve().parents[1]
ASSET_DIR = ROOT / "app" / "src" / "main" / "assets" / "badges"
EXPECTED = (
    "x_blue.png",
    "x_gold.png",
    "x_grey.png",
    "facebook_verified.png",
    "facebook_meta_verified.png",
    "instagram_meta_verified.png",
    "tiktok_verified.png",
    "youtube_verified.png",
    "whatsapp_meta_verified_business.png",
    "snapchat_snap_star.png",
    "linkedin_verified.png",
    "roblox_verified.png",
    "discord_verified_server.png",
    "pinterest_verified_merchant.png",
    "telegram_verified.png",
    "twitch_verified.png",
    "kick_verified.png",
)
PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"


def inspect_png(path: Path) -> str | None:
    try:
        data = path.read_bytes()
    except OSError as exc:
        return str(exc)
    if not data.startswith(PNG_SIGNATURE):
        return "not a PNG file"

    offset = len(PNG_SIGNATURE)
    saw_ihdr = False
    alpha_capable = False
    saw_iend = False
    width = height = 0

    while offset + 12 <= len(data):
        length = struct.unpack(">I", data[offset:offset + 4])[0]
        kind = data[offset + 4:offset + 8]
        end = offset + 12 + length
        if end > len(data):
            return "truncated PNG chunk"
        payload = data[offset + 8:offset + 8 + length]

        if kind == b"IHDR":
            if saw_ihdr or length != 13:
                return "invalid IHDR chunk"
            width, height, bit_depth, color_type, _, _, _ = struct.unpack(">IIBBBBB", payload)
            saw_ihdr = True
            if width < 24 or height < 24 or width > 2048 or height > 2048:
                return f"unexpected dimensions {width}x{height}"
            if color_type in (4, 6):
                alpha_capable = True
        elif kind == b"tRNS":
            alpha_capable = True
        elif kind == b"IEND":
            saw_iend = True
            break
        offset = end

    if not saw_ihdr or not saw_iend:
        return "missing IHDR or IEND chunk"
    if not alpha_capable:
        return "PNG has no alpha channel/transparency chunk"
    return None


def main() -> int:
    missing = []
    invalid = []
    for filename in EXPECTED:
        path = ASSET_DIR / filename
        if not path.is_file():
            missing.append(filename)
            continue
        error = inspect_png(path)
        if error:
            invalid.append((filename, error))

    print(f"Expected sticker assets: {len(EXPECTED)}")
    print(f"Found: {len(EXPECTED) - len(missing)}")
    if missing:
        print("\nMissing files:")
        for filename in missing:
            print(f"  - {filename}")
    if invalid:
        print("\nInvalid files:")
        for filename, error in invalid:
            print(f"  - {filename}: {error}")
    if missing or invalid:
        print("\nAsset check FAILED. Do not mark the badge feature complete.")
        return 1
    print("\nAll files are valid alpha-capable PNGs. Visual authenticity still needs review.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
