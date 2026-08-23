package com.gtavi.companion.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object GTAVIGradients {

    /** Main brand gradient: pink → purple → cyan (left-to-right) */
    val brandHorizontal: Brush
        get() = Brush.horizontalGradient(
            colors = listOf(NeonPink, ElectricPurple, CyanAccent)
        )

    /** Vertical variant for hero banners */
    val brandVertical: Brush
        get() = Brush.verticalGradient(
            colors = listOf(NeonPink, ElectricPurple, CyanAccent)
        )

    /** Diagonal 45° for cards */
    val brandDiagonal: Brush
        get() = Brush.linearGradient(
            colors = listOf(NeonPink, ElectricPurple, CyanAccent),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )

    /** Coin gold shimmer */
    val coinGold: Brush
        get() = Brush.horizontalGradient(
            colors = listOf(CoinGoldDim, CoinGold, CoinGoldDim)
        )

    /** Surface card radial highlight */
    val cardRadial: Brush
        get() = Brush.radialGradient(
            colors = listOf(SurfaceBright, Surface),
            radius = 600f
        )

    /** Scrim overlay for locked content */
    val lockScrim: Brush
        get() = Brush.verticalGradient(
            colors = listOf(Color.Transparent, ScrimDark)
        )

    /** Correct answer glow */
    val correctGlow: Brush
        get() = Brush.horizontalGradient(
            colors = listOf(CorrectGreen.copy(alpha = 0.3f), CorrectGreen, CorrectGreen.copy(alpha = 0.3f))
        )

    /** Wrong answer glow */
    val wrongGlow: Brush
        get() = Brush.horizontalGradient(
            colors = listOf(WrongRed.copy(alpha = 0.3f), WrongRed, WrongRed.copy(alpha = 0.3f))
        )

    fun promoCard(accentHex: String): Brush {
        val color = runCatching { Color(android.graphics.Color.parseColor(accentHex)) }
            .getOrDefault(NeonPink)
        return Brush.linearGradient(
            colors = listOf(color.copy(alpha = 0.8f), Surface),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    }
}
