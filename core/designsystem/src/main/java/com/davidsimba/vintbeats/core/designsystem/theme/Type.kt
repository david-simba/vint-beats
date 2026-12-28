package com.davidsimba.vintbeats.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.core.designsystem.R

val SoraFontFamily = FontFamily(
    Font(R.font.manrope_extralight, FontWeight.ExtraLight),
    Font(R.font.manrope_light, FontWeight.Light),
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold),
)

/** Exo 2, la letra del estilo Futuristic. Es una fuente variable: un solo archivo con todos los pesos. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val ExoFontFamily = FontFamily(
    listOf(
        FontWeight.ExtraLight to 200, FontWeight.Light to 300, FontWeight.Normal to 400, FontWeight.Medium to 500,
        FontWeight.SemiBold to 600, FontWeight.Bold to 700, FontWeight.ExtraBold to 800,
    ).map { (weight, value) ->
        Font(R.font.exo2_variable, weight, variationSettings = FontVariation.Settings(FontVariation.weight(value)))
    },
)

/** Orbitron, la letra de los títulos del estilo Futuristic. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val OrbitronFontFamily = FontFamily(
    listOf(
        FontWeight.Normal to 400, FontWeight.Medium to 500, FontWeight.SemiBold to 600,
        FontWeight.Bold to 700, FontWeight.ExtraBold to 800,
    ).map { (weight, value) ->
        Font(R.font.orbitron_variable, weight, variationSettings = FontVariation.Settings(FontVariation.weight(value)))
    },
)

val VintBeatsTypography = vintTypography(SoraFontFamily)

/** La misma escala de Material con la letra del estilo. */
fun vintTypography(family: FontFamily) = Typography(
    displayLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 57.sp),
    displayMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 45.sp),
    displaySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 36.sp),
    headlineLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 32.sp),
    headlineMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 28.sp),
    headlineSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 24.sp),
    titleLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    titleMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 11.sp),
)
