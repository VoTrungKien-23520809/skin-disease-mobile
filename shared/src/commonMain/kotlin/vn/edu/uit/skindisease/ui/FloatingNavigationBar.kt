package vn.edu.uit.skindisease.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vn.edu.uit.skindisease.presentation.AppScreen

/** Only the fixed-width indicator moves. Labels and icons keep their bounds. */
@Composable
fun FloatingNavigationBar(destinations: List<AppScreen>, selected: AppScreen, onSelect: (AppScreen) -> Unit) {
    val target = destinations.indexOf(selected).coerceAtLeast(0).toFloat()
    val position = animateFloatAsState(target, tween(320), label = "Vị trí tab")
    val haptics = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surface, shadowElevation = 3.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 10.dp, vertical = 7.dp)
            .selectableGroup().drawBehind {
                val slot = size.width / destinations.size
                val width = minOf(slot * .80f, 104.dp.toPx())
                val x = (position.value + .5f) * slot
                drawRoundRect(colors.primaryContainer, Offset(x - width / 2, 0f),
                    Size(width, size.height), CornerRadius(22.dp.toPx()))
                drawRoundRect(colors.primary, Offset(x - 10.dp.toPx(), 0f),
                    Size(20.dp.toPx(), 2.5.dp.toPx()), CornerRadius(3.dp.toPx()))
            }, verticalAlignment = Alignment.CenterVertically) {
            destinations.forEach { screen ->
                val active = selected == screen
                val color by animateColorAsState(if (active) colors.primary else colors.onSurfaceVariant,
                    tween(290), label = "Màu nhãn")
                Column(Modifier.weight(1f).heightIn(min = 58.dp)
                    .selectable(active, role = Role.Tab) {
                        if (!active) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(screen)
                        }
                    }.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)) {
                    Icon(when (screen) {
                        AppScreen.Home -> Icons.Outlined.Home
                        AppScreen.History -> Icons.Outlined.History
                        else -> Icons.Outlined.Info
                    }, null, Modifier.size(24.dp), tint = color)
                    Text(screen.title, style = MaterialTheme.typography.labelMedium, color = color,
                        fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
