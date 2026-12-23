package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

enum class RefreshSkeletonVariant {
    HOME,
    MATCH_LIST,
    MODE_GRID,
    GENERIC_CARDS
}

/**
 * Container-aware, GPU-smooth wide shimmer sweep harmonized with FIREx24's crisp white
 * and soft blush-crimson Home theme. Scales dynamically to the actual screen width so the
 * wave glides evenly across every phone resolution with zero choppy banding.
 */
@Composable
fun rememberShimmerBrush(widthPx: Float): Brush {
    val safeWidth = widthPx.coerceAtLeast(600f)
    val transition = rememberInfiniteTransition(label = "smooth_shimmer_transition")
    val progress by transition.animateFloat(
        initialValue = -1.1f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "smooth_shimmer_progress"
    )

    val startX = safeWidth * progress
    val bandWidth = safeWidth * 0.95f

    return Brush.linearGradient(
        colorStops = arrayOf(
            0.00f to Color(0xFFEFF2F7),
            0.22f to Color(0xFFEBEFF5),
            0.42f to Color(0xFFFDECEC),
            0.50f to Color(0xFFFFFFFF),
            0.58f to Color(0xFFFDECEC),
            0.78f to Color(0xFFEBEFF5),
            1.00f to Color(0xFFEFF2F7)
        ),
        start = Offset(startX, 0f),
        end = Offset(startX + bandWidth, bandWidth * 0.18f)
    )
}

@Composable
fun ShimmerBlock(
    brush: Brush,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

/**
 * Exact visual mirror of HomeScreen below HomeHeader — soft frosted rounded blocks
 * with zero harsh borders so the sweeping shimmer glides effortlessly like glass.
 */
@Composable
fun HomeShimmerSkeletonBody(modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FB))
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val brush = rememberShimmerBrush(widthPx)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState(), enabled = false)
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Announcement bar pill skeleton
            ShimmerBlock(
                brush = brush,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            )

            // Hero Banner skeleton
            ShimmerBlock(
                brush = brush,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.98f)
            )

            // 4 Quick Action Tile skeletons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(4) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShimmerBlock(
                            brush = brush,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.02f)
                        )
                        ShimmerBlock(
                            brush = brush,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth(0.68f)
                                .height(10.dp)
                        )
                    }
                }
            }

            // Section header skeleton ("Esports Games")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShimmerBlock(
                        brush = brush,
                        shape = CircleShape,
                        modifier = Modifier
                            .width(140.dp)
                            .height(16.dp)
                    )
                    ShimmerBlock(
                        brush = brush,
                        shape = CircleShape,
                        modifier = Modifier
                            .width(96.dp)
                            .height(10.dp)
                    )
                }
                ShimmerBlock(
                    brush = brush,
                    shape = CircleShape,
                    modifier = Modifier
                        .width(68.dp)
                        .height(30.dp)
                )
            }

            // 2 Featured Esports Card skeletons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(2) {
                    ShimmerBlock(
                        brush = brush,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.80f)
                    )
                }
            }

            // Bottom "My Contests" 3-tile row skeleton
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(3) {
                    ShimmerBlock(
                        brush = brush,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RefreshSkeletonOverlay(
    variant: RefreshSkeletonVariant,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FB))
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val brush = rememberShimmerBrush(widthPx)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState(), enabled = false)
                .padding(top = 62.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (variant) {
                RefreshSkeletonVariant.HOME -> HomeShimmerSkeletonBody()
                RefreshSkeletonVariant.MATCH_LIST -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            repeat(3) {
                                ShimmerBlock(
                                    brush = brush,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                )
                            }
                        }
                        repeat(3) {
                            ShimmerBlock(
                                brush = brush,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                            )
                        }
                    }
                }
                RefreshSkeletonVariant.MODE_GRID -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        repeat(3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                repeat(3) {
                                    ShimmerBlock(
                                        brush = brush,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.80f)
                                    )
                                }
                            }
                        }
                    }
                }
                RefreshSkeletonVariant.GENERIC_CARDS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ShimmerBlock(
                            brush = brush,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            repeat(2) {
                                ShimmerBlock(
                                    brush = brush,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(86.dp)
                                )
                            }
                        }
                        repeat(4) {
                            ShimmerBlock(
                                brush = brush,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
