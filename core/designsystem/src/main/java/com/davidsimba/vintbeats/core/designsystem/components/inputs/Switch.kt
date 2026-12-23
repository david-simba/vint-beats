package com.davidsimba.vintbeats.core.designsystem.components.inputs

import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import androidx.compose.material3.Switch as MaterialSwitch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    MaterialSwitch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = VintTheme.colors.ink,
            checkedTrackColor = VintTheme.colors.accentLight,
            uncheckedThumbColor = VintTheme.colors.muted,
            uncheckedTrackColor = VintTheme.colors.mutedDeep,
            uncheckedBorderColor = VintTheme.colors.mutedDeep,
        ),
    )
}
