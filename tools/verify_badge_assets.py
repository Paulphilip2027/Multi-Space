#!/usr/bin/env python3
"""Check the 17 catalogue stickers for complete, structurally valid transparent PNGs.

Run from the repository root:
    python3 tools/verify_badge_assets.py

This validates PNG structure and alpha support, not artwork authenticity. Each
image must still be visually compared with its cited platform reference.
"""
from pathlib import Path
import struct
import sys
import zlib

ROOT = Path(__file__).resolve().parents[1]
ASSET_DIR = ROOT / "app" / "src" / "main" / "assets" / "badges"
EXPECTED = (
    "x_blue.png", "x_gold.png", "x_grey.png",
    "facebook_verified.png", "facebook_meta_verified.png",
    "instagram_meta_verified.png", "tiktok_verified.png",
    "youtube_verified.png", "whatsapp_meta_verified_business.png",
    "snapchat_snap_star.png", "linkedin_verified.png",
    "roblox_verified.png", "discord_verified_server.png",
    "pinterest_verified_merchant.png", "telegram_verified.png",
    "twitch_verified.png", "kick_verified.png",
)
PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"
LEGAL_DEPTHS = {
    0: (1, 2, 4, 8, 16),
    2: (8, 16),
    3: (1, 2, 4, 8),
    4: (8, 16),
    6: (8, 16),
}


def inspect_png(path: Path) -> str | None:
    try:
        data = path.read_bytes()
    except OSError as exc:
        return str(exc)
    if not data.startswith(PNG_SIGNATURE):
        return "not a PNG file"

    offset = len(PNG_SIGNATURE)
    chunk_index = 0
    saw_idat = False
    idat_ended = False
    alpha_capable = False
    width = height = 0

    while offset + 12 <= len(data):
        length = struct.unpack(">I", data[offset:offset + 4])[0]
        if length > 0x7FFFFFFF:
            return "PNG chunk exceeds the specification's maximum length"
        kind = data[offset + 4:offset + 8]
        end = offset + 12 + length
        if end > len(data):
            return "truncated PNG chunk"
        payload = data[offset + 8:offset + 8 + length]
        stored_crc = struct.unpack(">I", data[offset + 8 + length:end])[0]
        actual_crc = zlib.crc32(kind + payload) & 0xFFFFFFFF
        if stored_crc != actual_crc:
            return f"CRC mismatch in {kind.decode('ascii', 'replace')} chunk"

        if chunk_index == 0 and kind != b"IHDR":
            return "IHDR must be the first PNG chunk"

        if kind == b"IHDR":
            if chunk_index != 0 or length != 13:
                return "invalid or duplicate IHDR chunk"
            width, height, depth, color_type, compression, filtering, interlace = struct.unpack(">IIBBBBB", payload)
            if width < 24 or height < 24 or width > 2048 or height > 2048:
                return f"unexpected dimensions {width}x{height}"
            if color_type not in LEGAL_DEPTHS or depth not in LEGAL_DEPTHS[color_type]:
                return "invalid PNG bit-depth and color-type combination"
            if compression != 0 or filtering != 0 or interlace not in (0, 1):
                return "unsupported or invalid IHDR method values"
            alpha_capable = color_type in (4, 6)

        elif kind == b"IDAT":
            if idat_ended:
                return "IDAT chunks must be consecutive"
            saw_idat = True

        else:
            if saw_idat and kind != b"IEND":
                idat_ended = True
            if kind == b"tRNS":
                if saw_idat:
                    return "tRNS must appear before IDAT"
                alpha_capable = True
            if kind == b"IEND":
                if length != 0:
                    return "IEND chunk must be empty"
                if not saw_idat:
                    return "missing IDAT image data"
                if end != len(data):
                    return "unexpected data after IEND"
                if not alpha_capable:
                    return "PNG has no alpha channel/transparency chunk"
                return None

        offset = end
        chunk_index += 1

    if offset != len(data):
        return "truncated PNG chunk"
    return "missing complete IHDR, IDAT, or IEND chunk"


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
    print("\nAll files are complete, structurally valid alpha-capable PNGs.")
    print("Visual authenticity still requires a separate review.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
