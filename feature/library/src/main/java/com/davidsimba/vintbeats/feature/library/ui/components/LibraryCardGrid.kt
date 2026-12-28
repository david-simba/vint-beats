package com.davidsimba.vintbeats.feature.library.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.core.designsystem.components.image.CoverMosaic
import com.davidsimba.vintbeats.core.designsystem.components.layout.ImageShape

/** Celda de la vista en cuadrícula: mismos textos y radios que la fila de lista. */
@Composable
internal fun LibraryCardGrid(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    imageUrl: String? = null,
    imageUrls: List<String> = emptyList(),
    imageShape: ImageShape = ImageShape.Square,
) {
    val clipShape = if (imageShape == ImageShape.Circle) CircleShape else RoundedCornerShape(Radius.sm)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(clipShape)
                .background(LibraryCardColor),
            contentAlignment = Alignment.Center,
        ) {
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (imageUrls.isNotEmpty()) {
                CoverMosaic(covers = imageUrls, modifier = Modifier.fillMaxSize())
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = LibrarySecondary,
                    modifier = Modifier.size(36.dp),
                )
            }
        }
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = title,
            color = LibraryPrimary,
            fontSize = TextSize.card,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            color = LibrarySecondary,
            fontSize = TextSize.sm,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
