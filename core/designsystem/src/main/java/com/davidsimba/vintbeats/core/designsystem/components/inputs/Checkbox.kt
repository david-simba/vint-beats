package com.davidsimba.vintbeats.core.designsystem.components.inputs

import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import androidx.compose.material3.Checkbox as MaterialCheckbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    MaterialCheckbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        colors = CheckboxDefaults.colors(
            checkedColor = VintTheme.colors.accentLight,
            uncheckedColor = VintTheme.colors.muted,
            checkmarkColor = VintTheme.colors.ink
        )
    )
}
