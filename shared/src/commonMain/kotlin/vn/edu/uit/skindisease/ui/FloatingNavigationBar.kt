package vn.edu.uit.skindisease.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.edu.uit.skindisease.presentation.AppScreen

private const val NavMotionDurationMillis = 420
internal val FloatingNavigationBarHeight = 114.dp
internal val CompactFloatingNavigationBarHeight = 90.dp

/**
 * Floating pill navigation bar with a moving cradle.
 *
 * The selected bubble and the cradle use one animated center value. The
 * selected glyph rises into the bubble during that same fixed-duration move,
 * so a one-tab and a three-tab change always settle at the same time.
 */
@Composable
fun FloatingNavigationBar(
    destinations: List<AppScreen>,
    selected: AppScreen,
    onSelect: (AppScreen) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val darkTheme = isSystemInDarkTheme()
    val barColor = if (darkTheme) MaterialTheme.colorScheme.surfaceContainerHigh else DeepTeal
    val accentColor = if (darkTheme) MaterialTheme.colorScheme.primary else SoftMint
    val accentInk = if (darkTheme) MaterialTheme.colorScheme.onPrimary else DeepTeal
    val inactiveColor = if (darkTheme) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        Color.White.copy(alpha = 0.82f)
    }
    val selectedIndex = destinations.indexOf(selected).coerceAtLeast(0)

    val containerHeight = if (compact) 82.dp else 100.dp
    val pillHeight = if (compact) 58.dp else 70.dp
    val bubbleSize = if (compact) 48.dp else 56.dp
    val bubbleY = if (compact) 0.dp else 2.dp
    val notchHalfWidth = if (compact) 40.dp else 46.dp
    val notchDepth = if (compact) 28.dp else 32.dp
    val cornerRadius = if (compact) 24.dp else 28.dp
    val outerTopPadding = if (compact) 4.dp else 6.dp
    val outerBottomPadding = if (compact) 4.dp else 8.dp

    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = 18.dp,
                end = 18.dp,
                top = outerTopPadding,
                bottom = outerBottomPadding,
            ),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(containerHeight)) {
            val slotWidth = maxWidth / destinations.size
            val indicatorTarget = slotWidth * (selectedIndex + 0.5f)

            // One value drives both horizontal motions. A fixed duration makes
            // near and far tab changes finish together with the icon lift.
            val indicatorCenterX by animateDpAsState(
                targetValue = indicatorTarget,
                animationSpec = tween(
                    durationMillis = NavMotionDurationMillis,
                    easing = FastOutSlowInEasing,
                ),
                label = "Tâm thanh điều hướng",
            )

            Canvas(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(pillHeight),
            ) {
                val center = indicatorCenterX.toPx()
                val halfWidth = notchHalfWidth.toPx()
                val depth = notchDepth.toPx()
                val radius = cornerRadius.toPx()

                /** A pill whose top edge flows continuously into a soft cradle. */
                fun cradlePath(verticalOffset: Float = 0f): Path = Path().apply {
                    val top = verticalOffset
                    val bottom = size.height + verticalOffset
                    val notchStart = (center - halfWidth).coerceAtLeast(radius)
                    val notchEnd = (center + halfWidth).coerceAtMost(size.width - radius)

                    moveTo(radius, top)
                    lineTo(notchStart, top)
                    cubicTo(
                        center - halfWidth * 0.72f, top,
                        center - halfWidth * 0.68f, top + depth * 0.18f,
                        center - halfWidth * 0.58f, top + depth * 0.48f,
                    )
                    cubicTo(
                        center - halfWidth * 0.48f, top + depth * 0.74f,
                        center - halfWidth * 0.30f, top + depth,
                        center, top + depth,
                    )
                    cubicTo(
                        center + halfWidth * 0.30f, top + depth,
                        center + halfWidth * 0.48f, top + depth * 0.74f,
                        center + halfWidth * 0.58f, top + depth * 0.48f,
                    )
                    cubicTo(
                        center + halfWidth * 0.68f, top + depth * 0.18f,
                        center + halfWidth * 0.72f, top,
                        notchEnd, top,
                    )
                    lineTo(size.width - radius, top)
                    quadraticTo(size.width, top, size.width, top + radius)
                    lineTo(size.width, bottom - radius)
                    quadraticTo(size.width, bottom, size.width - radius, bottom)
                    lineTo(radius, bottom)
                    quadraticTo(0f, bottom, 0f, bottom - radius)
                    lineTo(0f, top + radius)
                    quadraticTo(0f, top, radius, top)
                    close()
                }

                // Shadows follow the same outline, leaving the cradle clear.
                drawPath(
                    cradlePath(4.dp.toPx()),
                    Color.Black.copy(alpha = if (darkTheme) 0.22f else 0.09f),
                )
                drawPath(
                    cradlePath(2.dp.toPx()),
                    Color.Black.copy(alpha = if (darkTheme) 0.16f else 0.06f),
                )
                drawPath(cradlePath(), barColor)
            }

            Row(Modifier.fillMaxWidth().height(containerHeight).selectableGroup()) {
                destinations.forEach { destination ->
                    val isSelected = selected == destination
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) accentColor else inactiveColor,
                        animationSpec = tween(durationMillis = 220),
                        label = "Nhãn ${destination.title}",
                    )
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                onClick = { if (!isSelected) onSelect(destination) },
                            ),
                    ) {
                        AnimatedContent(
                            targetState = !isSelected,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = if (compact) 34.dp else 45.dp),
                            transitionSpec = {
                                (fadeIn(tween(220, delayMillis = 100)) +
                                    scaleIn(tween(220, delayMillis = 100), initialScale = 0.9f)) togetherWith
                                    (fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.9f))
                            },
                            label = "Biểu tượng ${destination.title}",
                        ) { visible ->
                            if (visible) NavGlyph(destination, selected = false, tint = inactiveColor)
                        }

                        Text(
                            text = destination.tabTitle,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = if (compact) 5.dp else 8.dp),
                            color = labelColor,
                            fontSize = if (compact) 10.sp else 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Box(
                Modifier
                    .offset(x = indicatorCenterX - bubbleSize / 2, y = bubbleY)
                    .size(bubbleSize)
                    .background(accentColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = selected,
                    transitionSpec = {
                        (fadeIn(tween(NavMotionDurationMillis)) +
                            slideInVertically(
                                tween(NavMotionDurationMillis, easing = FastOutSlowInEasing),
                            ) { it / 2 } +
                            scaleIn(
                                tween(NavMotionDurationMillis, easing = FastOutSlowInEasing),
                                initialScale = 0.82f,
                            )) togetherWith
                            (fadeOut(tween(180)) +
                                slideOutVertically(tween(180)) { -it / 4 } +
                                scaleOut(tween(180), targetScale = 0.9f))
                    },
                    label = "Biểu tượng tab đang chọn",
                ) { destination ->
                    NavGlyph(destination, selected = true, tint = accentInk)
                }
            }
        }
    }
}

private val AppScreen.tabTitle: String
    get() = when (this) {
        AppScreen.Home -> "Trang chủ"
        AppScreen.Analyze -> "Phân tích"
        AppScreen.History -> "Lịch sử"
        else -> "Thông tin"
    }

@Composable
private fun NavGlyph(screen: AppScreen, selected: Boolean, tint: Color) {
    val icon: ImageVector = when (screen) {
        AppScreen.Home -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
        AppScreen.Analyze -> if (selected) Icons.Rounded.AddPhotoAlternate else Icons.Outlined.AddPhotoAlternate
        AppScreen.History -> if (selected) Icons.Rounded.History else Icons.Outlined.History
        else -> if (selected) Icons.Rounded.Info else Icons.Outlined.Info
    }
    Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.size(if (selected) 26.dp else 24.dp),
        tint = tint,
    )
}
