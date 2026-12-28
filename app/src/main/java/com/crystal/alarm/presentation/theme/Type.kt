package com.crystal.alarm.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.crystal.alarm.R

/** Tabular figures so digits don't jiggle while counting down. */
private const val TABULAR = "tnum"

private val Bricolage = FontFamily(Font(R.font.bricolage_semibold, FontWeight.SemiBold), Font(R.font.bricolage_bold, FontWeight.Bold))
private val Inter = FontFamily(
    Font(R.font.inter_regular),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
)

object CrystalType {
    val Hero = TextStyle(
        fontSize = 96.sp,
        lineHeight = 100.sp,
        fontFamily = Bricolage,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-4).sp,
        fontFeatureSettings = TABULAR,
    )
    val Display = TextStyle(
        fontSize = 56.sp,
        lineHeight = 60.sp,
        fontFamily = Bricolage,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-2).sp,
        fontFeatureSettings = TABULAR,
    )
    val Title = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontFamily = Bricolage, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
    val Body = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontFamily = Inter, fontWeight = FontWeight.Normal)
    val BodyStrong = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontFamily = Inter, fontWeight = FontWeight.SemiBold)
    val Label = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontFamily = Inter, fontWeight = FontWeight.Medium)
    val Caption = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontFamily = Inter, fontWeight = FontWeight.Normal)
    val Overline = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontFamily = Inter, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
}

internal val CrystalTypography = Typography(
    displayLarge = CrystalType.Hero,
    displayMedium = CrystalType.Display,
    titleLarge = CrystalType.Title,
    bodyLarge = CrystalType.Body,
    labelLarge = CrystalType.Label,
    bodySmall = CrystalType.Caption,
)
