package com.poswal.noor.core.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastTest {
    private fun ratio(a: Color, b: Color): Float {
        val high = maxOf(a.luminance(), b.luminance())
        val low = minOf(a.luminance(), b.luminance())
        return (high + 0.05f) / (low + 0.05f)
    }

    private fun check(minimum: Float, vararg pairs: Pair<Color, Color>) {
        pairs.forEach { (fg, bg) -> assertTrue("$fg on $bg is ${ratio(fg, bg)}", ratio(fg, bg) >= minimum) }
    }

    @Test
    fun textPairsPass() = check(
        4.5f,
        LightOnBackground to LightBackground,
        LightOnSurfaceSecondary to LightSurfaceVariant,
        LightGoldText to LightPrimaryContainer,
        LightOnTealSecondary to LightPrimary,
        DarkOnBackground to DarkBackground,
        DarkOnSurfaceSecondary to DarkSurfaceHigh,
        DarkOnTealSecondary to DarkSurfaceTeal
    )

    @Test
    fun selectedAyahCardOnSurfaceAndSourceLinePass() {
        val lightOnSurface = ratio(LightOnBackground, LightSurfaceVariant)
        val lightSourceLine = ratio(LightOnSurfaceSecondary, LightSurfaceVariant)
        val darkOnSurface = ratio(DarkOnBackground, DarkSurfaceHigh)
        val darkSourceLine = ratio(DarkOnSurfaceSecondary, DarkSurfaceHigh)
        println(
            "CONTRAST_MEASUREMENTS: lightOnSurface=$lightOnSurface, " +
                "lightSourceLine=$lightSourceLine, darkOnSurface=$darkOnSurface, darkSourceLine=$darkSourceLine"
        )
        check(
            4.5f,
            LightOnBackground to LightSurfaceVariant,
            LightOnSurfaceSecondary to LightSurfaceVariant,
            DarkOnBackground to DarkSurfaceHigh,
            DarkOnSurfaceSecondary to DarkSurfaceHigh
        )
    }

    @Test
    fun dailyAyahCardOnSurfaceAndSourceLinePass() {
        val lightOnSurface = ratio(LightOnBackground, LightSurface)
        val lightSourceLine = ratio(LightOnSurfaceSecondary, LightSurface)
        val darkOnSurface = ratio(DarkOnBackground, DarkSurface)
        val darkSourceLine = ratio(DarkOnSurfaceSecondary, DarkSurface)
        println(
            "DAILY_CARD_CONTRAST: lightOnSurface=$lightOnSurface, " +
                "lightSourceLine=$lightSourceLine, darkOnSurface=$darkOnSurface, darkSourceLine=$darkSourceLine"
        )
        check(
            4.5f,
            LightOnBackground to LightSurface,
            LightOnSurfaceSecondary to LightSurface,
            DarkOnBackground to DarkSurface,
            DarkOnSurfaceSecondary to DarkSurface
        )
    }

    @Test
    fun outlinesPass() = check(
        3.0f,
        LightOutline to LightSurfaceVariant,
        DarkOutline to DarkSurfaceHigh
    )
}
