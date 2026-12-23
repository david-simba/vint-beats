package com.davidsimba.vintbeats.feature.home.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Composable
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import kotlin.math.absoluteValue
import com.davidsimba.vintbeats.core.designsystem.theme.VintageBlue
import com.davidsimba.vintbeats.core.designsystem.theme.VintageBlueDeep
import com.davidsimba.vintbeats.core.designsystem.theme.VintageGreen
import com.davidsimba.vintbeats.core.designsystem.theme.VintageGreenDeep
import com.davidsimba.vintbeats.core.designsystem.theme.VintageOrange
import com.davidsimba.vintbeats.core.designsystem.theme.VintageOrangeDeep

internal val accentColors: List<Color>
    @Composable @ReadOnlyComposable get() = listOf(VintTheme.colors.accent, VintageOrange, VintageGreen, VintageBlue)
internal val accentDeepColors: List<Color>
    @Composable @ReadOnlyComposable get() = listOf(VintTheme.colors.accentDeep, VintageOrangeDeep, VintageGreenDeep, VintageBlueDeep)

@Composable
internal fun accentColorFor(id: String) = accentColors[id.hashCode().absoluteValue % accentColors.size]
@Composable
internal fun accentDeepColorFor(id: String) = accentDeepColors[id.hashCode().absoluteValue % accentDeepColors.size]
