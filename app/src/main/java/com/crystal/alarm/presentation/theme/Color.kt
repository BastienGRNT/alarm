package com.crystal.alarm.presentation.theme

import androidx.compose.ui.graphics.Color

/**
 * Ink, paper and one bright yellow. Text on yellow is always [OnAccent].
 * [Success] is blue on purpose: green and red are hard to tell apart for the user.
 */
object CrystalColors {
    val Background = Color(0xFF141414)
    val Surface = Color(0xFF1F1F1E)
    val SurfaceHigh = Color(0xFF2E2E2B)
    val Stroke = Color(0xFF363633)

    val Text = Color(0xFFF5F5F3)
    val TextMuted = Color(0xFFA8A8A2)
    val TextFaint = Color(0xFF6B6B65)

    val Accent = Color(0xFFFFC21A)
    val OnAccent = Color(0xFF141414)
    val Ice = Color(0xFFA3BCFF)

    val Danger = Color(0xFFFF8F85)
    val Success = Color(0xFFA3BCFF)
    val Warning = Color(0xFFFFC21A)
}
