package com.davidsimba.vintbeats.core.designsystem.components.feedback

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog as MaterialAlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AlertDialog(
    title: String,
    message: String? = null,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmColor: Color = VintTheme.colors.accentLight,
) {
    MaterialAlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VintTheme.colors.raised,
        shape = RoundedCornerShape(Radius.lg),
        title = {
            Text(
                text = title,
                color = VintTheme.colors.ink,
                fontSize = TextSize.lg,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = message?.let {
            {
                Text(text = it, color = VintTheme.colors.muted, fontSize = TextSize.md)
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = confirmLabel, color = confirmColor, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = dismissLabel, color = VintTheme.colors.ink.copy(alpha = 0.5f))
            }
        },
    )
}
