package com.davidsimba.vintbeats.core.designsystem.components.buttons

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(Radius.xl),
        colors = ButtonDefaults.buttonColors(
            containerColor = VintTheme.colors.accentLight,
            contentColor = VintTheme.colors.ink,
            disabledContainerColor = VintTheme.colors.accentLight.copy(alpha = 0.3f),
            disabledContentColor = VintTheme.colors.ink.copy(alpha = 0.4f)
        ),
        modifier = modifier
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            fontSize = TextSize.md
        )
    }
}
