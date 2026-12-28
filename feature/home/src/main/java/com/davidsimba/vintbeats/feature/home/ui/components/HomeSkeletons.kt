package com.davidsimba.vintbeats.feature.home.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.davidsimba.vintbeats.core.designsystem.components.feedback.shimmerBrush

@Composable
fun QuickMixSkeleton() {
    val brush = shimmerBrush()

    Column(modifier = Modifier.padding(bottom = Spacing.xxxl)) {
        Box(
            modifier = Modifier
                .padding(horizontal = Spacing.xl, vertical = Spacing.xs)
                .width(110.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(Radius.sm))
                .background(brush)
        )
        // La misma tarjeta que "Para ti": cabecera con icono, cantidad y botón, y cinco filas.
        Column(
            modifier = Modifier
                .padding(horizontal = Spacing.xl, vertical = Spacing.md)
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.lg))
                .background(VintTheme.colors.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(Radius.xs)).background(brush))
                Box(Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(Radius.xs)).background(brush))
                Box(Modifier.width(120.dp).height(44.dp).clip(CircleShape).background(brush))
            }
            repeat(5) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(60.dp).padding(start = Spacing.md, end = Spacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(Radius.xs)).background(brush))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Box(Modifier.fillMaxWidth(0.6f).height(13.dp).clip(RoundedCornerShape(Radius.xs)).background(brush))
                        Box(Modifier.fillMaxWidth(0.4f).height(11.dp).clip(RoundedCornerShape(Radius.xs)).background(brush))
                    }
                }
            }
            Spacer(Modifier.height(Spacing.xs))
        }
    }
}

@Composable
fun HomeSectionSkeleton() {
    val brush = shimmerBrush()

    Column(modifier = Modifier.padding(bottom = Spacing.xxxl)) {
        Box(
            modifier = Modifier
                .padding(horizontal = Spacing.xl, vertical = Spacing.xs)
                .width(130.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(Radius.sm))
                .background(brush)
        )
        Spacer(Modifier.height(Spacing.md))
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            userScrollEnabled = false
        ) {
            items(3) {
                Column {
                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .height(180.dp)
                            .clip(RoundedCornerShape(Radius.sm))
                    ) {
                        Column(modifier = Modifier.matchParentSize()) {
                            Box(modifier = Modifier.fillMaxWidth().weight(1f).background(brush))
                            Box(modifier = Modifier.fillMaxWidth().weight(1f).background(brush))
                        }
                        // App icon placeholder
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(top = Spacing.sm, start = Spacing.sm)
                                .size(24.dp)
                                .clip(RoundedCornerShape(Radius.xs))
                                .background(brush)
                        )
                        // "This is" label
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = Spacing.lg)
                                .width(36.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(Radius.xs))
                                .background(brush)
                        )
                        // Artist image block
                        Box(
                            modifier = Modifier
                                .width(108.dp)
                                .height(100.dp)
                                .align(Alignment.Center)
                                .clip(RoundedCornerShape(Radius.xs))
                                .background(brush)
                        )
                        // Artist name
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = Spacing.md)
                                .width(90.dp)
                                .height(12.dp)
                                .clip(RoundedCornerShape(Radius.xs))
                                .background(brush)
                        )
                    }
                    // CardSubtitle placeholder
                    Spacer(Modifier.height(Spacing.md))
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(Radius.xs))
                            .background(brush)
                    )
                }
            }
        }
    }
}

@Composable
fun ArtistRadioSkeleton() {
    val brush = shimmerBrush()

    Column(modifier = Modifier.padding(bottom = Spacing.xxxl)) {
        Box(
            modifier = Modifier
                .padding(horizontal = Spacing.xl, vertical = Spacing.xs)
                .width(60.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(Radius.sm))
                .background(brush)
        )
        Spacer(Modifier.height(Spacing.md))
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            userScrollEnabled = false
        ) {
            items(3) {
                Column {
                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .height(180.dp)
                            .clip(RoundedCornerShape(Radius.sm))
                    ) {
                        Column(modifier = Modifier.matchParentSize()) {
                            Box(modifier = Modifier.fillMaxWidth().weight(1f).background(brush))
                            Box(modifier = Modifier.fillMaxWidth().weight(1f).background(brush))
                        }
                        // App icon placeholder
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(top = Spacing.md, start = Spacing.sm)
                                .size(24.dp)
                                .clip(RoundedCornerShape(Radius.xs))
                                .background(brush)
                        )
                        // "Radio" label
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = Spacing.lg, end = Spacing.md)
                                .width(36.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(Radius.xs))
                                .background(brush)
                        )
                        // 3 circles
                        Box(
                            modifier = Modifier
                                .width(175.dp)
                                .height(90.dp)
                                .align(Alignment.Center)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(75.dp)
                                    .clip(CircleShape)
                                    .background(brush)
                                    .align(Alignment.CenterStart)
                            )
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(CircleShape)
                                    .background(brush)
                                    .align(Alignment.Center)
                            )
                            Box(
                                modifier = Modifier
                                    .size(75.dp)
                                    .clip(CircleShape)
                                    .background(brush)
                                    .align(Alignment.CenterEnd)
                            )
                        }
                        // Artist name
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(bottom = Spacing.md, start = Spacing.md)
                                .width(80.dp)
                                .height(12.dp)
                                .clip(RoundedCornerShape(Radius.xs))
                                .background(brush)
                        )
                    }
                    // CardSubtitle placeholder
                    Spacer(Modifier.height(Spacing.md))
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(Radius.xs))
                            .background(brush)
                    )
                }
            }
        }
    }
}
