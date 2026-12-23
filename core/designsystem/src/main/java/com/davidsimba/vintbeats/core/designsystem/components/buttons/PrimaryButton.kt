package com.davidsimba.vintbeats.core.designsystem.components.buttons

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
import com.davidsimba.vintbeats.core.designsystem.theme.VintageRedLight
import com.davidsimba.vintbeats.core.designsystem.theme.VintageWhite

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
            containerColor = VintageRedLight,
            contentColor = VintageWhite,
            disabledContainerColor = VintageRedLight.copy(alpha = 0.3f),
            disabledContentColor = VintageWhite.copy(alpha = 0.4f)
        ),
        modifier = modifier
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}
