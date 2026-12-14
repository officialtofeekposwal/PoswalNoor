# Design system

Source: `brandkit/BRANDKIT_v2.md` and `brandkit/tokens/tokens.json`. Code: `:core:design`.

- Keep `tokens.json` and `Color.kt` in step.
- On the teal card use `onSurfaceTeal` and `onSurfaceTealSecondary`; for `SourceLine` pass `onTealCard = true`.
- `outline` is for borders and controls (3:1). `outlineVariant` is for dividers only.
- Text contrast at least 4.5:1. Touch targets at least 48dp.
- Durations and easings come from `MotionTokens`. Animate only transform, alpha and colour.
