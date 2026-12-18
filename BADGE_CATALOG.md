# Verification badge artwork — first-stage source audit

Last checked: 2026-12-18

This file records what the first-party sources actually establish. A help-page screenshot or an example profile is **not** automatically a downloadable, reusable badge asset. Nothing is marked ready for the APK unless the exact image is available, its transparent pixels can be checked, and its use in a third-party keyboard/sticker product is permitted.

## Source audit

| Picker entry | First-party source and confirmed meaning | Artwork finding | Release decision |
|---|---|---|---|
| X — Blue Check | [X profile labels](https://help.x.com/en/rules-and-policies/profile-labels): active Premium / eligible subscription indicator; not necessarily identity verification. | Official page shows an example profile image, not a standalone transparent badge file. | Not packaged; obtain approved standalone asset/use permission. |
| X — Gold Check | [X profile labels](https://help.x.com/en/rules-and-policies/profile-labels): official organization through Premium Business. | Official page shows an example image, not a standalone transparent badge file. | Not packaged; obtain approved standalone asset/use permission. |
| X — Grey Check | [X grey checkmark](https://help.x.com/en/using-x/grey-checkmark): government or multilateral organization / official. | Official page shows an example profile image, not a standalone transparent badge file. | Not packaged; obtain approved standalone asset/use permission. |
| Facebook — Facebook Verified | [Meta announcement](https://about.fb.com/news/2026/07/introducing-facebook-verified/): free selfie-based personal-profile verification, phased availability; not for Pages or ProMode accounts. | Official article describes the badge and shows product examples; no standalone transparent export located. | Not packaged; exact asset/use permission still needed. |
| Facebook — Meta Verified | [Meta Verified](https://www.meta.com/meta-verified/): subscription verification for eligible creator/business profiles. | Meta page exposes a badge-icon image, but a standalone official image does not by itself grant third-party redistribution rights. | Candidate reference only; permission/reuse terms must be confirmed. |
| Instagram — Meta Verified | [Meta Verified](https://www.meta.com/meta-verified/): eligible verified creator/business profile badge. | Same Meta badge family as above; no separate Instagram-specific transparent asset confirmed. | Candidate reference only; permission/reuse terms must be confirmed. |
| WhatsApp — Meta Verified Business | [Meta Verified for businesses](https://business.facebook.com/business/tools/meta-verified-for-business): subscribed WhatsApp business assets can display a verified badge in the business profile, chat header and channel. | Official page describes where the badge appears; no standalone transparent badge export located. | Not packaged; exact asset/use permission still needed. |
| TikTok — Verified | [TikTok Newsroom](https://newsroom.tiktok.com/how-to-tell-if-an-account-is-verified-on-tiktok): blue check beside the account name; TikTok applies it. | Programme explanation found; no authorized standalone transparent asset confirmed. | Not packaged. |
| YouTube — Verified channel | [YouTube Help](https://support.google.com/youtube/answer/3046484): check beside a verified channel name. | Help page uses UI examples; no authorized standalone transparent asset confirmed. | Not packaged. |
| Snapchat — Snap Star | [Snapchat Support](https://help.snapchat.com/hc/en-us/articles/7012369735316-What-is-a-Snap-Star): Snap Star is indicated by a star. Snapchat+ subscriber star is a different label. | Official description confirms the star distinction; no standalone transparent Snap Star asset confirmed. | Not packaged; do not substitute the Snapchat+ star. |
| LinkedIn — Verified | [Verified on LinkedIn branding guidelines](https://learn.microsoft.com/en-us/linkedin/consumer/integrations/verified-on-linkedin/branding-ux-guidelines): visual assets must be used as provided; the guidelines prohibit unauthorized reproduction or modified/custom marks and are for API partner integrations. | An official partner asset kit is referenced, but this project is not confirmed as an authorized LinkedIn API partner. | Excluded from distributable artwork unless LinkedIn authorizes this use. |
| Roblox — Verified Badge | [Roblox Verified Badge FAQ](https://en.help.roblox.com/hc/en-us/articles/7997207259156-Verified-Badge-FAQ): Roblox grants the mark to eligible notable/authentic creators, developers, groups and figures. | The help article embeds an official image attachment. Roblox also warns that selling or spoofing the badge can cause loss of eligibility. | Reference only; do not package for message insertion without Roblox permission. |
| Discord — Verified Server | [Discord Verified Server FAQ](https://support.discord.com/hc/en-us/articles/360001107231-Discord-Verified-Server-Program-FAQ): current programme is for eligible game servers; the former broader programme has been discontinued. | Official support articles show badge examples, not a standalone reusable asset. | Not packaged; label must say game-server badge only. |
| Pinterest — Verified Merchant | [Pinterest Help](https://help.pinterest.com/): programme reference identified, but a current first-party standalone badge asset and reuse terms have not been confirmed. | Exact current transparent asset not confirmed. | Not packaged. |
| Telegram — Verified channel/group/bot | [Telegram verification guidelines](https://telegram.org/verify): verification applies to official channels, groups and bots, not personal user accounts. | Programme reference found; no authorized standalone transparent asset confirmed. | Not packaged. |
| Twitch — Verified | [Twitch Help](https://help.twitch.tv/): programme reference identified; exact current first-party asset and reuse terms not confirmed. | No standalone transparent asset confirmed. | Not packaged. |
| Kick — Verified | [Kick Help](https://help.kick.com/): programme reference identified; exact current first-party asset and reuse terms not confirmed. | No standalone transparent asset confirmed. | Not packaged. |

## Non-negotiable artwork checks

- Use only the exact, current platform artwork supplied for permitted third-party use.
- Preserve the source artwork's original silhouette, colours, proportions and transparent pixels. No redraws, recolouring, borders, shadows, glows, cards or extra background colours.
- Do not turn a platform's UI screenshot into a fake standalone badge.
- Do not use a platform logo, generic checkmark, emoji or approximation as a substitute.
- Keep every platform and every distinct variant separately labelled and separately stored.
- A sticker/image in this keyboard must never be presented as proof that the sender or any account is verified. A keyboard cannot grant, transfer or confirm platform verification.
- If a platform's terms do not permit this use, keep that entry as an informational reference only and do not enable insertion.

## Stage-one status

The official source audit is underway. Several official pages and visual references have been located, including the Meta badge-icon reference and Roblox's embedded image. However, a page showing an image is not the same as permission to redistribute it in a third-party keyboard. The current repository still contains **no approved final badge artwork**. The picker must remain clearly marked as incomplete until those checks pass.

## Stage-two gate

After the artwork is cleared and packaged, integrate each file as an individual image, connect the correct picker entry to the matching image, support Android 9+ insertion with a safe fallback for older Android versions, and inspect the original image at both picker and inserted sizes. Do not mark the feature complete until those tests pass.
