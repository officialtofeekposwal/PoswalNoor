package com.poswal.noor.core.design

import androidx.compose.ui.graphics.Color

// Values mirror tokens/tokens.json (keep both in sync). Contrast ratios are in that file.
// Source: brandkit v2.2.

// Brand
val BrandMidnightNavy = Color(0xFF101B2D)
val BrandDeepNavy = Color(0xFF142238)
val BrandDeepTeal = Color(0xFF164E52)
val BrandMutedTeal = Color(0xFF6C9B98)
val BrandSoftIvory = Color(0xFFF5F1E8)
val BrandChampagneGold = Color(0xFFD6B979)
val BrandWarmWhite = Color(0xFFFFFFFF)
val BrandSlateGrey = Color(0xFF8B96A5)

// Dark theme
val DarkBackground = Color(0xFF101B2D)
val DarkSurface = Color(0xFF142238)
val DarkSurfaceTeal = Color(0xFF164E52)
val DarkOutline = Color(0xFF667A9E)          // borders/switch tracks, >= 3:1
val DarkOutlineVariant = Color(0xFF2B3B55)    // dividers only (decorative)
val DarkOnBackground = Color(0xFFF2EFE6)
val DarkOnSurfaceSecondary = Color(0xFF8B96A5)
val DarkOnTealSecondary = Color(0xFFC3CCD6)
val DarkPrimary = Color(0xFF83B4AE)
val DarkOnPrimary = Color(0xFF101B2D)
val DarkGold = Color(0xFFD6B979)
val DarkOnGold = Color(0xFF101B2D)
val DarkError = Color(0xFFF2B8B5)

// Light theme
val LightBackground = Color(0xFFF5F1E8)
val LightSurface = Color(0xFFFFFFFF)
val LightOutline = Color(0xFF827A68)         // borders/switch tracks, >= 3:1
val LightOutlineVariant = Color(0xFFD9D2C3)   // dividers only (decorative)
val LightOnBackground = Color(0xFF172235)
val LightOnSurfaceSecondary = Color(0xFF536174)
val LightPrimary = Color(0xFF164E52)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightLink = Color(0xFF2F6F6B)
val LightGoldText = Color(0xFF80590B)
val LightGoldDecor = Color(0xFFC6A765)
val LightError = Color(0xFFB3261E)

// Added in v2.1 (all pairs contrast-checked, see tokens.json notes)
val DarkSurfaceHigh = Color(0xFF1B2C45)        // text F2EFE6 12.2:1, secondary 8B96A5 4.7:1
val DarkErrorContainer = Color(0xFF5C1F1C)     // F2B8B5 on it 7.4:1
val LightSurfaceVariant = Color(0xFFEDE7D9)    // 172235 12.9:1, 536174 5.1:1
val LightPrimaryContainer = Color(0xFFDCE9E7)  // 164E52 on it 7.5:1
val LightOnTealSecondary = Color(0xFFD2E0DE)   // on Deep Teal card 6.9:1
val LightErrorContainer = Color(0xFFF9DEDC)    // B3261E on it 5.1:1
val DarkTertiaryContainer = Color(0xFF3D3217)     // D6B979 on it 6.6:1
val LightTertiaryContainer = Color(0xFFF3E7C8)    // 5C430A on it 7.6:1
val LightOnTertiaryContainer = Color(0xFF5C430A)
val LightInverseSurface = Color(0xFF172235)
val LightInverseOnSurface = Color(0xFFF5F1E8)
val LightInversePrimary = Color(0xFF83B4AE)
val DarkInverseSurface = Color(0xFFF2EFE6)
val DarkInverseOnSurface = Color(0xFF101B2D)
val DarkInversePrimary = Color(0xFF164E52)
