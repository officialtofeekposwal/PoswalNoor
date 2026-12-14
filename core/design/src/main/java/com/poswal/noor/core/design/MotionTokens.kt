package com.poswal.noor.core.design

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing

/** Single place for all durations and easings. Values come from docs/PLAN.md. */
object MotionTokens {
    const val FEEDBACK_MS = 100
    const val ENTER_MS = 250
    const val EXIT_MS = 200
    const val SCREEN_MS = 300
    const val HERO_MS = 400
    const val STAGGER_MS = 30
    const val STAGGER_MAX_ITEMS = 6
    const val RING_MS = 250

    val Standard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val Decelerate: Easing = CubicBezierEasing(0f, 0f, 0f, 1f)
    val Accelerate: Easing = CubicBezierEasing(0.3f, 0f, 1f, 1f)
    val Linear: Easing = LinearEasing

    /** Returns 0 when the user has turned motion off. */
    fun duration(millis: Int, reduceMotion: Boolean): Int = if (reduceMotion) 0 else millis
}
