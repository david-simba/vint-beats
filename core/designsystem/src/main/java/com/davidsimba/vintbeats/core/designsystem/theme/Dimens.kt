package com.davidsimba.vintbeats.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Escala de espaciado de toda la app: paddings, separaciones y huecos entre elementos.
 * No se usan números sueltos; si falta un paso, se añade aquí y no en cada pantalla.
 */
object Spacing {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
}

/** Escala de esquinas redondeadas. Para círculos y pastillas se usa `CircleShape`. */
object Radius {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 28.dp
}

/** Escala de tamaños de texto. Cada estilo podrá cambiar la letra, pero los pasos son los mismos. */
object TextSize {
    val xs: TextUnit = 11.sp
    val sm: TextUnit = 12.sp
    /** Títulos de tarjetas (playlists, álbumes, artistas, accesos rápidos). */
    val card: TextUnit = 13.sp
    val md: TextUnit = 14.sp
    val lg: TextUnit = 16.sp
    val xl: TextUnit = 20.sp
    val xxl: TextUnit = 24.sp
    val xxxl: TextUnit = 28.sp
}

/** Las mismas esquinas para los componentes de Material (diálogos, hojas, chips…). */
val VintShapes = Shapes(
    extraSmall = RoundedCornerShape(Radius.xs),
    small = RoundedCornerShape(Radius.sm),
    medium = RoundedCornerShape(Radius.md),
    large = RoundedCornerShape(Radius.lg),
    extraLarge = RoundedCornerShape(Radius.xxl),
)
