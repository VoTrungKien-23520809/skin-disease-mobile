package vn.edu.uit.skindisease.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.edu.uit.skindisease.model.AnalysisMode

/** Khối nội dung phẳng có viền mảnh, dùng thay cho thẻ nổi nhiều màu. */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    padding: androidx.compose.ui.unit.Dp = SkinSpacing.Lg,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(padding), verticalArrangement = Arrangement.spacedBy(SkinSpacing.Md), content = content)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(top = SkinSpacing.Sm), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        action?.invoke()
    }
}

@Composable
fun MutedText(text: String, modifier: Modifier = Modifier, small: Boolean = false) {
    Text(
        text,
        modifier = modifier,
        style = if (small) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

enum class NoticeKind { Info, Warning, Danger }

/** Dải thông báo có vạch màu bên trái, nội dung ngắn. */
@Composable
fun Notice(kind: NoticeKind, title: String?, message: String, modifier: Modifier = Modifier) {
    val status = LocalStatusColors.current
    val (container, content, accent, icon) = when (kind) {
        NoticeKind.Info -> Quad(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer,
            MaterialTheme.colorScheme.primary, Icons.Outlined.Info)
        NoticeKind.Warning -> Quad(status.warningContainer, status.onWarningContainer, status.warningAccent, Icons.Outlined.ReportProblem)
        NoticeKind.Danger -> Quad(status.dangerContainer, status.onDangerContainer, status.dangerAccent, Icons.Outlined.ErrorOutline)
    }
    Surface(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = container, contentColor = content) {
        Row(Modifier.padding(SkinSpacing.Lg), horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(SkinIconSize.Default))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                title?.let { Text(it, style = MaterialTheme.typography.titleSmall) }
                Text(message, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private data class Quad(val a: Color, val b: Color, val c: Color, val d: ImageVector)

/** Thanh tỉ lệ mảnh, có hoạt ảnh ngắn khi xuất hiện. */
@Composable
fun ConfidenceBar(value: Double, color: Color, modifier: Modifier = Modifier, height: androidx.compose.ui.unit.Dp = 6.dp) {
    val animated by animateFloatAsState(value.toFloat().coerceIn(0f, 1f), tween(600), label = "Thanh độ tin cậy")
    Box(
        modifier.fillMaxWidth().height(height)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(height / 2)),
    ) {
        Box(Modifier.fillMaxWidth(animated).height(height).background(color, RoundedCornerShape(height / 2)))
    }
}

/** Dòng danh sách đơn giản: tiêu đề, mô tả, mũi tên. */
@Composable
fun ListRow(
    title: String,
    subtitle: String? = null,
    leading: ImageVector? = null,
    trailingText: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = SkinSpacing.Lg, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md),
    ) {
        leading?.let {
            Icon(it, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(SkinIconSize.Large))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 2,
                overflow = TextOverflow.Ellipsis)
            subtitle?.let { MutedText(it, small = true) }
        }
        trailingText?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        if (onClick != null) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null,
                tint = MaterialTheme.colorScheme.outline)
        }
    }
}

/** Nhóm các dòng trong một khối có viền, ngăn bởi đường kẻ mảnh. */
@Composable
fun ListGroup(rows: List<@Composable () -> Unit>, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            rows.forEachIndexed { index, row ->
                row()
                if (index != rows.lastIndex) {
                    HorizontalDivider(Modifier.padding(start = SkinSpacing.Lg), color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
fun ModeSelector(selected: AnalysisMode, onSelect: (AnalysisMode) -> Unit, enabled: Boolean = true, modifier: Modifier = Modifier) {
    val modes = AnalysisMode.entries
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        modes.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = selected == mode,
                onClick = { onSelect(mode) },
                enabled = enabled,
                shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                label = { Text(mode.label, maxLines = 1) },
            )
        }
    }
}

@Composable
fun SmallTag(text: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(4.dp), color = color.copy(alpha = 0.12f)) {
        Text(text, Modifier.padding(horizontal = 6.dp, vertical = 1.dp), style = MaterialTheme.typography.labelSmall, color = color)
    }
}

fun formatPercent(probability: Double): String {
    val value = kotlin.math.round(probability.coerceIn(0.0, 1.0) * 1000) / 10.0
    val text = if (value == value.toInt().toDouble()) "${value.toInt()}" else value.toString().replace('.', ',')
    return "$text%"
}
