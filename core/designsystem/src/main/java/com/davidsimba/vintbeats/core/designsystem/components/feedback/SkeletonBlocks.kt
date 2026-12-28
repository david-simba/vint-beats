package com.davidsimba.vintbeats.core.designsystem.components.feedback

import androidx.compose.foundation.layout.fillMaxSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Composable
fun SkeletonBlock(
    brush: Brush,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(Radius.sm),
) {
    Box(modifier = modifier.clip(shape).background(brush))
}

@Composable
fun TrackRowSkeleton(brush: Brush, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.xl, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        SkeletonBlock(brush, Modifier.size(54.dp), RoundedCornerShape(Radius.sm))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            SkeletonBlock(brush, Modifier.fillMaxWidth(0.6f).height(13.dp), RoundedCornerShape(Radius.xs))
            SkeletonBlock(brush, Modifier.fillMaxWidth(0.4f).height(11.dp), RoundedCornerShape(Radius.xs))
        }
    }
}

@Composable
fun CollectionSkeleton(modifier: Modifier = Modifier, rows: Int = 8) {
    val brush = shimmerBrush()
    Column(
        modifier = modifier.fillMaxSize().background(VintTheme.colors.page)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 64.dp, bottom = Spacing.lg)
                .padding(horizontal = Spacing.xl),
        ) {
            Box(modifier = Modifier.width(248.dp).height(192.dp)) {
                SkeletonBlock(brush, Modifier.offset(x = 72.dp, y = Spacing.sm).size(176.dp), CircleShape)
                SkeletonBlock(brush, Modifier.size(192.dp), RoundedCornerShape(Radius.md))
            }
            Spacer(Modifier.height(Spacing.xl))
            SkeletonBlock(brush, Modifier.width(220.dp).height(28.dp))
            Spacer(Modifier.height(Spacing.sm))
            SkeletonBlock(brush, Modifier.width(100.dp).height(14.dp), RoundedCornerShape(Radius.xs))
            Spacer(Modifier.height(Spacing.lg))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                SkeletonBlock(brush, Modifier.width(140.dp).height(48.dp), CircleShape)
                SkeletonBlock(brush, Modifier.size(48.dp), CircleShape)
                SkeletonBlock(brush, Modifier.size(48.dp), CircleShape)
            }
        }
        repeat(rows) { TrackRowSkeleton(brush) }
    }
}
