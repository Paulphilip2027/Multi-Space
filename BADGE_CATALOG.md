# Verification badge sticker catalogue

Last reviewed: 2026-12-18

## Purpose of this feature

This catalogue is for **decorative keyboard stickers only**. A user selects a sticker and inserts its image into a message, just like any other sticker.

- There is no connection to any social platform.
- The keyboard does not verify accounts, check identity, grant verification, or change account status.
- A sticker is only an image and must never be described as proof that a sender or account is verified.
- The user's design requirement is to match each platform's visible badge as closely as possible: exact silhouette, internal check/star, original colours, and original proportions. No added colour, outer frame, glow, shadow, background, or decoration.
- Each platform and each distinct badge variant must have its own separately labelled sticker image. Do not reuse one badge image for another platform.

## Sticker reference catalogue

The links below are first-party references for identifying the correct current badge appearance and meaning. They are visual references, not platform integrations.

| Sticker name | Visual reference / badge distinction |
|---|---|
| X — Blue Check | [X profile labels](https://help.x.com/en/rules-and-policies/profile-labels) |
| X — Gold Check | [X profile labels](https://help.x.com/en/rules-and-policies/profile-labels) |
| X — Grey Check | [X grey checkmark](https://help.x.com/en/using-x/grey-checkmark) |
| Facebook — Facebook Verified | [Meta announcement](https://about.fb.com/news/2026/07/introducing-facebook-verified/) |
| Facebook — Meta Verified | [Meta Verified](https://www.meta.com/meta-verified/) |
| Instagram — Meta Verified | [Meta Verified](https://www.meta.com/meta-verified/) |
| WhatsApp — Meta Verified Business | [Meta Verified for businesses](https://business.facebook.com/business/tools/meta-verified-for-business) |
| TikTok — Verified | [TikTok verified badge explanation](https://newsroom.tiktok.com/how-to-tell-if-an-account-is-verified-on-tiktok) |
| YouTube — Verified Channel | [YouTube channel verification](https://support.google.com/youtube/answer/3046484) |
| Snapchat — Snap Star | [Snap Star explanation](https://help.snapchat.com/hc/en-us/articles/7012369735316-What-is-a-Snap-Star) |
| LinkedIn — Verified | [LinkedIn verification programme](https://news.linkedin.com/) |
| Roblox — Verified Badge | [Roblox Verified Badge FAQ](https://en.help.roblox.com/hc/en-us/articles/7997207259156-Verified-Badge-FAQ) · [official badge image](https://en.help.roblox.com/hc/article_attachments/41933934939156) |
| Discord — Verified Game Server | [Discord Verified Server FAQ](https://support.discord.com/hc/en-us/articles/360001107231-Discord-Verified-Server-Program-FAQ) |
| Pinterest — Verified Merchant | [Pinterest Help](https://help.pinterest.com/) |
| Telegram — Verified Channel / Group / Bot | [Telegram verification guidelines](https://telegram.org/verify) |
| Twitch — Verified | [Twitch Help](https://help.twitch.tv/) |
| Kick — Verified | [Kick Help](https://help.kick.com/) |

## Important distinctions

- X affiliation marks are not extra checkmark colours.
- Snapchat+ subscriber star is not Snap Star.
- Discord Partner is not Verified Server.
- Pinterest Recommended Merchant is not Verified Merchant.
- Roblox Talent Hub identity-verification mark is not the public Verified Badge.
- Telegram verification applies to channels, groups and bots, not personal user profiles.
- Discord's current Verified Server programme is for eligible game servers.

## Artwork acceptance checklist

1. Use the exact current visual reference for the named platform and variant; do not substitute a generic checkmark, emoji, or platform logo.
2. Preserve the badge's original outline, internal symbol, colours, and proportions. Never recolour, stretch, distort, or decorate it.
3. Keep only the badge image itself on a transparent background.
4. Keep each sticker as a separate local asset so the picker works offline.
5. Show the platform and variant name beside its own preview.
6. Insert the matching image only; never substitute a different platform's art.
7. Check transparent pixels and inspect the sticker in the picker and after insertion.
8. On Android 9+, insert through the receiving app's supported rich-image input; if the field does not accept image content, show a clear explanation. Add a clipboard/share fallback only after its permission and compatibility behaviour is implemented and tested.
9. Make clear in the picker that these are decorative stickers and do not confer verification.

## Asset validation

After all 17 original PNG files have been added to `app/src/main/assets/badges/`, run `python3 tools/verify_badge_assets.py` from the repository root. The checker verifies the expected filenames, PNG structure, sensible dimensions, and an alpha/transparency channel. It does **not** prove that the artwork is authentic or visually accurate; compare every file against its cited source before release.

## Current implementation status

- The picker catalogue, explanatory labels, and proportional local-image preview loader are in the app.
- Official visual references have been checked for Roblox, Meta Verified, TikTok, and YouTube. The Meta page exposes a standalone badge SVG; Roblox's help page exposes its badge image directly. These are reference discoveries, not yet packaged assets.
- Final individual sticker image files have **not yet been packaged**.
- The Android rich-content insertion path is now implemented for receiving fields that explicitly advertise `image/png` support (Android API 25+). It stages a packaged asset in app cache and submits it through `InputConnection.commitContent` with a read-grant flag.
- The 17 sticker asset filenames are now mapped to their own catalogue entries, but the actual image files have **not yet been packaged**. The picker therefore still reports missing original artwork rather than inserting a substitute.
- Apps that do not advertise image support are given a clear message; a clipboard/share fallback has not yet been implemented.
- The picker currently displays an artwork-pending state for each missing asset and does not silently substitute a generic icon.
- The next stage is to obtain and package verified artwork, then test insertion in real receiving apps and add a fallback where it can be done reliably.
- Do not mark this feature complete or release it as working until the image assets and insertion path have both been tested.
