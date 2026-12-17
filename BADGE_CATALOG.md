# Verification badge catalogue and asset acceptance rules

Last reviewed: 2026-12-17

This catalogue is the source-of-truth checklist for the keyboard badge picker. A platform name or a similar-looking symbol is not sufficient: every selectable entry must use its platform's actual badge artwork, with a transparent export and no added frame, glow, background, or decoration.

## Confirmed platform badge variants

| Picker label | What the mark represents | Official reference | Artwork status |
|---|---|---|---|
| X — Blue Check | Eligible active X Premium / X Subscription account; not proof of identity | https://help.x.com/en/rules-and-policies/profile-labels | Source confirmed; exact asset not packaged |
| X — Gold Check | Official organization through Premium Business | https://help.x.com/en/rules-and-policies/profile-labels | Source confirmed; exact asset not packaged |
| X — Grey Check | Government or multilateral organization / official | https://help.x.com/en/using-x/grey-checkmark | Source confirmed; exact asset not packaged |
| Facebook — Facebook Verified | Free selfie-verified personal profile badge (availability is phased) | https://about.fb.com/news/2026/07/introducing-facebook-verified/ | Source confirmed; exact asset not packaged |
| Facebook — Meta Verified | Meta Verified profile badge for eligible creators/businesses | https://www.meta.com/meta-verified/ | Source confirmed; exact asset not packaged |
| Instagram — Meta Verified | Meta Verified profile badge | https://www.meta.com/meta-verified/ | Source confirmed; exact asset not packaged |
| TikTok — Verified | Platform-applied blue verification check | https://newsroom.tiktok.com/ | Official programme reference identified; exact asset not packaged |
| YouTube — Verified channel | Channel verification badge | https://support.google.com/youtube/answer/3046484 | Official help reference identified; exact asset not packaged |
| Snapchat — Snap Star | Public figure / creator verification; not Snapchat+ subscriber star | https://help.snapchat.com/ | Official help reference identified; exact asset not packaged |
| LinkedIn — Verified | Profile verification indicator | https://news.linkedin.com/ | Official programme reference identified; exact asset not packaged |
| Roblox — Verified Badge | Notable and authentic creator, developer, group or figure | https://en.help.roblox.com/hc/en-us/articles/7997207259156-Verified-Badge-FAQ | Source confirmed; exact asset not packaged |
| Discord — Verified Server | Official verified server indicator; Partner status is separate | https://support.discord.com/ | Official help reference identified; exact asset not packaged |
| Pinterest — Verified Merchant | Merchant verification mark; Recommended Merchant is a separate programme | https://help.pinterest.com/ | Official help reference identified; exact asset not packaged |
| Telegram — Verified channel/group/bot | Verification applies to official channels, groups and bots, not personal user profiles | https://telegram.org/faq | Official programme reference identified; exact asset not packaged |
| Twitch — Verified | Twitch verified user indicator | https://help.twitch.tv/ | Official programme reference identified; exact asset not packaged |
| Kick — Verified | Kick verified streamer indicator | https://help.kick.com/ | Official programme reference identified; exact asset not packaged |

## Explicit exclusions / do not mislabel

- X affiliation badge: an organization profile image used to show affiliation, not a fourth checkmark colour.
- Snapchat+ star: subscriber indicator, not Snap Star verification.
- Discord Partner mark: partnership status, not Verified Server status.
- Pinterest Recommended Merchant star: separate from Verified Merchant.
- Roblox Talent Hub identity-verification mark: separate from the public Verified Badge.
- A platform logo, generic blue tick, emoji, or hand-drawn approximation is not an acceptable replacement for official badge artwork.
- Spotify and Reddit are not included as selectable verified-badge entries until a current first-party source and exact current badge artwork are confirmed.

## Implementation acceptance checklist

For each row to become selectable in the production picker:

1. Obtain the current badge artwork from a first-party platform source or an authorized official asset package.
2. Preserve its exact silhouette, internal mark, colours, and proportions. Do not redraw from memory or substitute a Unicode character.
3. Store the asset locally in the app so the picker works offline.
4. Export only the badge pixels on transparency. No outer card, square, border, shadow, or glow.
5. Show the exact platform + variant label in the picker.
6. Insert/share the corresponding asset for the selected row (never reuse another row's asset).
7. Verify the PNG alpha channel and inspect the rendered output at picker and inserted sizes.
8. Keep Android 9+ compatibility; use a fallback where platform APIs require a newer Android version.

**Current release gate:** the existing generic Canvas-drawn badge previews are prototypes only. They must not be represented as exact official platform badges or shipped as final selectable badge artwork. The badge feature is not complete until the artwork and insertion checks above pass.
