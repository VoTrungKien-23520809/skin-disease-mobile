package vn.edu.uit.skindisease.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ImageNotSupported
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import vn.edu.uit.skindisease.model.HistoryEntry
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.presentation.AnalysisErrorKind
import vn.edu.uit.skindisease.presentation.LoadingStage
import vn.edu.uit.skindisease.storage.formatLocalDateTime

/** A small shared press response; no platform-specific animation dependency. */
@Composable
fun AnimatedPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors? = null,
    content: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, tween(120), label = "Nhấn")
    Button(onClick = onClick, modifier = modifier.scale(scale), enabled = enabled,
        colors = colors ?: androidx.compose.material3.ButtonDefaults.buttonColors(),
        interactionSource = source) { content() }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, description: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(vertical = 42.dp, horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SkinIconBadge(
            icon = icon,
            contentDescription = null,
            size = 72.dp,
            iconSize = SkinIconSize.Hero,
            modifier = Modifier,
        )
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(description, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AnalysisStepper(stage: LoadingStage) {
    val phases = listOf(
        LoadingStage.Preprocessing to "Chuẩn bị ảnh",
        LoadingStage.Uploading to "Gửi ảnh",
        LoadingStage.Analyzing to "Mô hình phân tích",
    )
    Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Đang xử lý ảnh", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            phases.forEachIndexed { index, (phase, title) ->
                val active = stage.ordinal >= phase.ordinal
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface) {
                        Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                            if (stage.ordinal > phase.ordinal) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = "Đã hoàn thành",
                                    modifier = Modifier.size(SkinIconSize.Small),
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                Text(
                                    "${index + 1}",
                                    textAlign = TextAlign.Center,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                    Text(title, color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (stage == phase) FontWeight.Bold else FontWeight.Normal)
                }
            }
            Text("Các bước gửi và xử lý có thể diễn ra đồng thời; thanh này không đo tiến độ máy chủ.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AnalysisErrorCard(kind: AnalysisErrorKind, message: String, onRetry: () -> Unit) {
    val icon = when (kind) {
        AnalysisErrorKind.Network -> Icons.Rounded.WifiOff
        AnalysisErrorKind.InvalidImage -> Icons.Rounded.ImageNotSupported
        AnalysisErrorKind.Timeout -> Icons.Rounded.Schedule
    }
    val title = when (kind) {
        AnalysisErrorKind.Network -> "Không kết nối được"
        AnalysisErrorKind.InvalidImage -> "Ảnh chưa phù hợp"
        AnalysisErrorKind.Timeout -> "Yêu cầu quá thời gian"
    }
    Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(SkinIconSize.Default),
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
            }
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
            OutlinedButton(onClick = onRetry, modifier = Modifier.height(48.dp)) { Text("Thử lại") }
        }
    }
}

@Composable
fun DashedUploadFrame(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    Canvas(modifier) {
        drawRoundRect(color, cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx()),
            style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12.dp.toPx(), 8.dp.toPx()))))
    }
}

@Composable
fun ImageOnboardingScreen(onContinue: () -> Unit) {
    ScreenColumn {
        Text("Một ảnh rõ ràng. Một kết quả dễ hiểu.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Trước khi bắt đầu", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        listOf(
            Icons.Rounded.PhotoLibrary to ("Chọn ảnh có sẵn" to "Bộ chọn ảnh của hệ điều hành chỉ cho app đọc ảnh bạn chọn; không cần cấp quyền toàn bộ thư viện."),
            Icons.Rounded.PhotoCamera to ("Hoặc chụp ảnh mới" to "Camera sẽ mở trong ứng dụng chụp ảnh của thiết bị. Chụp gần, đủ sáng và rõ vùng da."),
            Icons.Rounded.Shield to ("Chủ động gửi ảnh" to "Ảnh chỉ được gửi tới máy chủ sau khi bạn đồng ý và nhấn Phân tích."),
        ).forEach { (icon, content) ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SkinIconBadge(icon = icon, contentDescription = null, size = 42.dp, iconSize = 22.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(content.first, fontWeight = FontWeight.Bold)
                        Text(content.second, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        AnimatedPrimaryButton(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(54.dp)) { Text("Tiếp tục chọn ảnh") }
    }
}

@Composable
fun CropScreen(image: SelectedImage?, isBusy: Boolean, onCrop: () -> Unit, onCancel: () -> Unit) {
    ScreenColumn {
        Text("Cắt vùng trung tâm", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Ảnh sẽ được cắt thành hình vuông ở giữa. Xem lại vùng da trước khi tiếp tục.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        ImagePreview(image, 320)
        AnimatedPrimaryButton(onClick = onCrop, enabled = image != null && !isBusy, modifier = Modifier.fillMaxWidth().height(54.dp)) {
            if (!isBusy) {
                Icon(Icons.Rounded.Crop, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
                Spacer(Modifier.width(SkinSpacing.Sm))
            }
            Text(if (isBusy) "Đang cắt ảnh…" else "Cắt và dùng ảnh này")
        }
        OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Giữ ảnh gốc") }
    }
}

@Composable
fun HistoryDetailScreen(entry: HistoryEntry) {
    ScreenColumn {
        Text("Kết quả đã lưu", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(entry.groupName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Thời điểm · ${formatLocalDateTime(entry.createdAtMillis)}")
                Text("Loại ảnh · ${modeTitle(entry.mode)}")
                Text("Độ tin cậy · ${formatPercent(entry.confidence)}" + if (entry.lowConfidence) " (chưa chắc chắn)" else "")
                Text("Mô hình · ${entry.modelName}")
                if (entry.topThree.isNotEmpty()) {
                    HorizontalDivider()
                    Text("3 nhóm gần nhất", fontWeight = FontWeight.SemiBold)
                    entry.topThree.forEachIndexed { i, item ->
                        val name = item.substringBefore('|')
                        val p = item.substringAfter('|', "").toDoubleOrNull()
                        Text("${i + 1}. $name" + (p?.let { " · ${formatPercent(it)}" } ?: ""), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                HorizontalDivider()
                Text("Mã ảnh rút gọn · ${entry.imageHashPrefix}…", style = MaterialTheme.typography.bodySmall)
            }
        }
        EmptyState(Icons.Rounded.ImageNotSupported, "Ảnh gốc không được lưu", "Lịch sử chỉ giữ bản tóm tắt trên thiết bị để hạn chế lưu dữ liệu nhạy cảm.")
        Text("Kết quả nghiên cứu, không phải chẩn đoán y khoa.", color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun PolicyScreen(isPrivacy: Boolean) {
    ScreenColumn {
        Text(if (isPrivacy) "Dữ liệu của bạn" else "Điều kiện sử dụng", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (isPrivacy) {
            Text("Ảnh được xử lý thế nào", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Ảnh bạn chọn được gửi tới API đang cấu hình chỉ sau khi bạn nhấn Phân tích. API mặc định xử lý ảnh trong bộ nhớ; ứng dụng không lưu ảnh gốc trong lịch sử.")
            Text("Lịch sử chỉ lưu tên nhóm, thời gian, điểm xếp hạng và mã ảnh rút gọn trên thiết bị. Bạn có thể tắt hoặc xóa lịch sử. Kết nối HTTP nội bộ không mã hóa dữ liệu trên đường truyền.")
        } else {
            Text("Mục đích nghiên cứu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Ứng dụng minh họa hai mô hình phân loại: 23 nhóm ảnh DermNet (ảnh thường) và 7 lớp HAM10000 (kính soi da). Mô hình không nhận biết đầy đủ mọi bệnh da hoặc ảnh da bình thường.")
            Text("Kết quả, điểm xếp hạng và bản đồ giải thích không phải chẩn đoán, tư vấn điều trị hay bằng chứng xác nhận vùng bệnh. Khi có triệu chứng đáng lo, hãy đến bác sĩ da liễu.")
        }
    }
}
