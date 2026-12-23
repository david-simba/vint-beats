package com.davidsimba.vintbeats.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Colores con significado. Las pantallas piden `VintTheme.colors.accent`, nunca un valor concreto. */
@Immutable
data class VintColors(
    /** Fondo de pantalla. */
    val page: Color,
    /** Tarjetas y paneles sobre el fondo. */
    val surface: Color,
    /** Elementos elevados sobre una tarjeta: chips, campos, iconos en recuadro. */
    val raised: Color,
    /** Bordes y separadores. */
    val outline: Color,
    /** Texto e iconos principales. */
    val ink: Color,
    /** Texto secundario. */
    val muted: Color,
    /** Texto terciario, iconos apagados. */
    val mutedDeep: Color,
    /** Texto secundario más claro: etiquetas y subtítulos que deben leerse bien. */
    val soft: Color,
    /** Errores y acciones destructivas. */
    val danger: Color,
    val accent: Color,
    val accentLight: Color,
    val accentDeep: Color,
    /** Texto e iconos sobre el color de acento. */
    val onAccent: Color,
    /** Degradado del fondo: de arriba a abajo. */
    val gradientTop: Color,
    val gradientBottom: Color,
) {
    val pageGradient: Brush get() = Brush.verticalGradient(listOf(gradientTop, gradientBottom))
}

/** Un estilo completo de la app. Hoy solo lleva colores; después, letra y formas. */
@Immutable
data class VintStyle(val id: String, val colors: VintColors)

val VintStyleVint = VintStyle(
    id = "vint",
    colors = VintColors(
        page = Color(0xFF0E0E10),
        surface = Color(0xFF1C1C1F),
        raised = Color(0xFF27272A),
        outline = Color(0xFF3F3F46),
        ink = Color(0xFFF4F4F5),
        muted = Color(0xFFA1A1AA),
        mutedDeep = Color(0xFF71717A),
        soft = Color(0xFFD4D4D8),
        danger = Color(0xFFE5484D),
        accent = Color(0xFFCC4444),
        accentLight = Color(0xFFE87070),
        accentDeep = Color(0xFFAA2828),
        onAccent = Color(0xFFFFFFFF),
        gradientTop = Color(0xFF1C1C1C),
        gradientBottom = Color(0xFF0D0D0D),
    ),
)

val LocalVintStyle = staticCompositionLocalOf { VintStyleVint }

object VintTheme {
    val colors: VintColors
        @Composable @ReadOnlyComposable get() = LocalVintStyle.current.colors
}
