# PoswalNoor Brand Kit v2

Refines `PoswalNoor_Design_Package` (BRANDKIT.md, DESIGN.md) and the approved concept board. Nothing in v1 was deleted; this file records what changed and why. Files are in the same folder tree as this README.

## 1. What changed from v1, and why

| Area | v1 said | v2 says | Reason |
| --- | --- | --- | --- |
| Light theme secondary text | Slate Grey `#8B96A5` | Ink 600 `#536174` | Slate on Soft Ivory is 2.66:1, fails 4.5:1 |
| Light theme actions | Muted Teal `#6C9B98` | Deep Teal `#164E52` (filled button, white text 9.35:1), link text `#2F6F6B` | Muted Teal on ivory is 2.75:1, white on it is 2.75:1 |
| Gold on light surfaces | Champagne Gold `#D6B979` | Text/icons with meaning: `#80590B` (5.6:1 on ivory, 5.1:1 on surfaceVariant). Pure decoration: `#C6A765` | `#D6B979` on ivory is 1.68:1 |
| Secondary text on Deep Teal (dark) | Slate Grey | `#C3CCD6` (5.76:1) | Slate on `#164E52` is 3.12:1 |
| Dark primary text | Pure white `#FFFFFF` | Warm White `#F2EFE6` (15.0:1) | Softer for long Quran/Hadith reading; icons on teal can stay white |
| Themes | DESIGN.md 7.14 lists Light, Dark, System; section 14 says exactly two | Exactly two: Light and Dark. First launch follows the device mode, then the user's choice is stored | The kit contradicted itself |
| Glass effect | Used on cards and nav | Only on the bottom bar and the next-prayer summary card, real blur only on Android 12+ (API 31+), solid translucent fill below that or when the user reduces transparency | Blur costs performance; app supports minSdk 24 |
| Launcher icon | Direction only | Adaptive icon layers, monochrome layer, legacy PNGs, Play Store 512 icon included | Needed for build |

## 2. Colour tokens (verified)

Brand colours are unchanged: Midnight Navy `#101B2D`, Deep Navy `#142238`, Deep Teal `#164E52`, Muted Teal `#6C9B98`, Soft Ivory `#F5F1E8`, Champagne Gold `#D6B979`, Warm White `#FFFFFF`, Slate Grey `#8B96A5`. Full theme tokens are in `tokens/tokens.json` and `android/compose/Color.kt`.

### Dark
| Pair | Ratio | Result |
| --- | --- | --- |
| onBackground #F2EFE6 on background #101B2D | 15.01:1 | Pass (needs 4.5) |
| onSurfaceSecondary #8B96A5 on background #101B2D | 5.76:1 | Pass (needs 4.5) |
| onSurfaceSecondary #8B96A5 on surface #142238 | 5.32:1 | Pass (needs 4.5) |
| onBackground #F2EFE6 on surfaceTeal #164E52 | 8.13:1 | Pass (needs 4.5) |
| onTealSecondary #C3CCD6 on surfaceTeal #164E52 | 5.76:1 | Pass (needs 4.5) |
| primary #83B4AE on background #101B2D | 7.48:1 | Pass (needs 4.5) |
| onPrimary #101B2D on primary #83B4AE | 7.48:1 | Pass (needs 4.5) |
| gold #D6B979 on background #101B2D | 9.1:1 | Pass (needs 4.5) |
| onGold #101B2D on gold #D6B979 | 9.1:1 | Pass (needs 4.5) |
| error #F2B8B5 on background #101B2D | 10.11:1 | Pass (needs 4.5) |
| outline #667A9E on background #101B2D | 3.98:1 | Pass (needs 3.0) |
| outline #667A9E on surface #142238 | 3.68:1 | Pass (needs 3.0) |
| outline #667A9E on surfaceHigh #1B2C45 | 3.24:1 | Pass (needs 3.0) |
| onSurfaceSecondary #8B96A5 on surfaceHigh #1B2C45 | 4.69:1 | Pass (needs 4.5) |
| onBackground #F2EFE6 on surfaceHigh #1B2C45 | 12.24:1 | Pass (needs 4.5) |
| onTertiaryContainer #D6B979 on tertiaryContainer #3D3217 | 6.64:1 | Pass (needs 4.5) |
| inverseOnSurface #101B2D on inverseSurface #F2EFE6 | 15.01:1 | Pass (needs 4.5) |
| inversePrimary #164E52 on inverseSurface #F2EFE6 | 8.13:1 | Pass (needs 4.5) |
| gold #D6B979 on surfaceHigh #1B2C45 | 7.42:1 | Pass (needs 4.5) |
| gold #D6B979 on surfaceTeal #164E52 | 4.93:1 | Pass (needs 4.5) |

### Light
| Pair | Ratio | Result |
| --- | --- | --- |
| onBackground #172235 on background #F5F1E8 | 14.15:1 | Pass (needs 4.5) |
| onBackground #172235 on surface #FFFFFF | 15.95:1 | Pass (needs 4.5) |
| onSurfaceSecondary #536174 on background #F5F1E8 | 5.59:1 | Pass (needs 4.5) |
| onSurfaceSecondary #536174 on surface #FFFFFF | 6.31:1 | Pass (needs 4.5) |
| onPrimary #FFFFFF on primary #164E52 | 9.35:1 | Pass (needs 4.5) |
| link #2F6F6B on background #F5F1E8 | 5.16:1 | Pass (needs 4.5) |
| goldText #80590B on background #F5F1E8 | 5.56:1 | Pass (needs 4.5) |
| goldText #80590B on surface #FFFFFF | 6.27:1 | Pass (needs 4.5) |
| error #B3261E on background #F5F1E8 | 5.8:1 | Pass (needs 4.5) |
| goldText #80590B on surfaceVariant #EDE7D9 | 5.08:1 | Pass (needs 4.5) |
| goldText #80590B on primaryContainer #DCE9E7 | 5.03:1 | Pass (needs 4.5) |
| onTealSecondary #D2E0DE on primary(teal card) #164E52 | 6.88:1 | Pass (needs 4.5) |
| onSurfaceSecondary #536174 on surfaceVariant #EDE7D9 | 5.12:1 | Pass (needs 4.5) |
| outline #827A68 on background #F5F1E8 | 3.78:1 | Pass (needs 3.0) |
| outline #827A68 on surfaceVariant #EDE7D9 | 3.45:1 | Pass (needs 3.0) |
| onTertiaryContainer #5C430A on tertiaryContainer #F3E7C8 | 7.55:1 | Pass (needs 4.5) |
| inverseOnSurface #F5F1E8 on inverseSurface #172235 | 14.15:1 | Pass (needs 4.5) |
| inversePrimary #83B4AE on inverseSurface #172235 | 6.92:1 | Pass (needs 4.5) |

Ratios use the WCAG 2.x relative-luminance formula. Large text (18sp bold or 24sp) needs 3:1; everything above passes the stricter 4.5:1.

Usage balance stays 60/25/10/5 (neutral / surfaces / teal / gold). Gold never carries long text.

## 3. Logo

- `logo/emblem_gold_detailed.svg`: large use (splash, store graphics, social). Has minaret spires and balconies.
- `logo/emblem_gold_simplified.svg`, `emblem_mono_black.svg`, `emblem_mono_white.svg`: icons and small sizes. Spires and balconies removed so it stays legible at 24-48 px (see `preview/brand_board.png`).
- `logo/app_icon_tile_rounded.svg` and `app_icon_tile_square.svg`: icon on the navy to teal tile.
- The emblem is an original drawing following the v1 direction (crescent, dome, two minarets, open book). It is flat gold, no glow, bevel or shadow. Clear space: at least the crescent height on all sides.
- **Wordmark:** not finalized. The board uses Lora only as a preview. Candidates: Lora, Cormorant Garamond, Playfair Display. Check each font's licence before shipping and convert the final wordmark to outlines.

## 4. Android icon

Copy `android/res/` into `app/src/main/res/`.
- `mipmap-anydpi-v26/ic_launcher.xml` (and `_round`) point to background, foreground and monochrome vector drawables (themed icon on Android 13+).
- Foreground is scaled so the artwork fits the 66dp safe circle (checked on the board).
- `mipmap-*/ic_launcher.png` are for Android 7.x (minSdk 24 has no adaptive icons).
- `playstore/play_store_icon_512.png` is the full-bleed 512 icon for Play Console.
- Not tested: these XML files were not built in Android Studio. Import them once and look at the result before release.

## 5. Typography

| Use | Font | Note |
| --- | --- | --- |
| English UI | Inter | Check licence before bundling (expected SIL OFL, not verified here) |
| Quran Arabic | Quranic Naskh/Uthmani face | Not chosen. Test shaping and diacritics first |
| Urdu | Noto Nastaliq Urdu | Heavy file, count it in the size budget |
| Hindi | Noto Sans Devanagari | |
| Brand wordmark | Serif, see section 3 | Brand moments only |

Rules from v1 still apply: no decorative faces for reading, never alter Arabic diacritics, Arabic and translation sizes are separate user settings.

## 6. Home background artwork

The approved Light Home scene must match `Light_Theme_Reference.png`, but that file is only 142 x 208 px, a cropped phone screenshot. It cannot be used as the asset. Needed from you:
- The original high-resolution artwork (at least 1080 x 1350) for the Light Home, and a Dark Home version if you want the night scene from the concept board.
- Ship as WebP in `drawable-nodpi`, aim for about 200 KB or less per image.
- Confirm you can use the artwork commercially if it came from an image generator (check that tool's terms).

## 7. Alignment with the development plan

| Brand image / kit | Plan decision |
| --- | --- |
| Bottom nav Home, Qibla, Library, More (board) | Plan tabs are Home, Quran, Hadith, Library, More, added by release (v1.0 has Home, Quran, More). Follow the kit's DESIGN.md |
| 6 quick-access tiles on Home | Max 4 icons from v1.1, none in v1.0 |
| 4 onboarding screens | 3 screens: language and welcome, location with auto prayer method, alerts |
| Universal search, "Recommended for you", popular content | Later than v1.2, only with real data |
| Person in prayer silhouette on onboarding | Optional. Some users prefer no human figures in religious imagery, so keep an abstract mosque version ready |
| Library categories such as Fiqh, History | Show a category only if IslamHouse returns items for the chosen language |

## 8. Still open

- Final wordmark font and its licence.
- Quran Arabic font choice and licence.
- High-resolution Home artwork (and rights).
- Vector logo masters by a designer if you want a hand-refined emblem (this one is generated from code).
- Social avatar and cover artwork.

## 9. v2.1 fix (Theme.kt)
A reviewer pass found two real bugs in v2 and both are fixed:
- Text on the teal summary card had no colour. Added `onSurfaceTeal` and `onSurfaceTealSecondary` to `PoswalExtras` (Dark: F2EFE6 8.1:1 and C3CCD6 5.8:1; Light: FFFFFF 9.4:1 and D2E0DE 6.9:1). Use `onSurfaceTealSecondary` for SourceLine on the teal card, not `sourceLine` (Slate on teal is only 3.1:1).
- Many Material 3 slots were unset, so default purple could appear (for example on a navigation bar). All surface, container, secondary, tertiary and error slots are now set; new pairs checked at 4.5:1 or better.
Still not compiled in Android Studio. The kit also expects Noto Sans for UI in the plan while the brand image says Inter: decide one (see open items).

## 10. v2.2 fixes (second review)
A second reviewer found six more issues; each was recalculated and confirmed before fixing:
- `outline` was 1.3 to 1.5:1, too faint for borders and switch tracks (needs 3:1). Now Light `#827A68` and Dark `#667A9E`. The old faint colours are `outlineVariant`, for dividers only.
- Light gold text failed on `surfaceVariant` (4.36) and `primaryContainer` (4.31). `goldText` changed from `#8A6410` to `#80590B` (5.0 to 6.3:1 on all light surfaces).
- Added `inverseSurface`, `inverseOnSurface`, `inversePrimary` (snackbar), `tertiaryContainer`, `onTertiaryContainer`, `surfaceDim`, `surfaceBright`.
- `tokens.json` now matches `Color.kt` and has 19 more contrast checks, all passing.
Still not compiled in Android Studio.
