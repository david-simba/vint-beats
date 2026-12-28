package com.davidsimba.vintbeats.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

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

/** Un estilo completo de la app: colores y letra. Las formas del reproductor vendrán después. */
@Immutable
data class VintStyle(
    val id: String,
    val colors: VintColors,
    val fontFamily: FontFamily,
    /** Letra de los títulos grandes. */
    val displayFontFamily: FontFamily,
    /** Qué diseño del reproductor se dibuja. */
    val playerLayout: PlayerLayoutKind,
)

enum class PlayerLayoutKind { Classic, Futuristic }

val VintStyleVint = VintStyle(
    id = "vint",
    fontFamily = SoraFontFamily,
    displayFontFamily = SoraFontFamily,
    playerLayout = PlayerLayoutKind.Classic,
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

/** Frío y tecnológico, como el estilo Futurista de la web: azul noche con acento cian. */
val VintStyleFuturistic = VintStyle(
    id = "futuristic",
    fontFamily = ExoFontFamily,
    displayFontFamily = OrbitronFontFamily,
    playerLayout = PlayerLayoutKind.Futuristic,
    colors = VintColors(
        page = Color(0xFF05080F),
        surface = Color(0xFF0B1424),
        raised = Color(0xFF12203A),
        outline = Color(0xFF1E3A5F),
        ink = Color(0xFFE6F7FF),
        muted = Color(0xFF7F9BB8),
        mutedDeep = Color(0xFF566F8A),
        soft = Color(0xFFB7D3E8),
        danger = Color(0xFFFF5C7A),
        accent = Color(0xFF22D3EE),
        accentLight = Color(0xFF67E8F9),
        accentDeep = Color(0xFF0E7490),
        onAccent = Color(0xFF02131A),
        gradientTop = Color(0xFF0A1530),
        gradientBottom = Color(0xFF05080F),
    ),
)

/** Estilos que se pueden elegir en Perfil; el primero es el de siempre. */
val VintStyles = listOf(VintStyleVint, VintStyleFuturistic)

fun vintStyleById(id: String?): VintStyle = VintStyles.firstOrNull { it.id == id } ?: VintStyleVint

val LocalVintStyle = staticCompositionLocalOf { VintStyleVint }

object VintTheme {
    val displayFont: FontFamily
        @Composable @ReadOnlyComposable get() = LocalVintStyle.current.displayFontFamily

    val playerLayout: PlayerLayoutKind
        @Composable @ReadOnlyComposable get() = LocalVintStyle.current.playerLayout

    val colors: VintColors
        @Composable @ReadOnlyComposable get() = LocalVintStyle.current.colors
}
