package vn.edu.uit.skindisease.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.edu.uit.skindisease.model.HistoryEntry
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.presentation.AnalysisErrorKind
import vn.edu.uit.skindisease.storage.formatLocalDateTime

@Composable
fun AnalysisErrorCard(kind: AnalysisErrorKind, message: String, onRetry: () -> Unit) {
    val title = when (kind) {
        AnalysisErrorKind.Network -> "Không kết nối được máy chủ"
        AnalysisErrorKind.InvalidImage -> "Ảnh chưa phù hợp"
        AnalysisErrorKind.Timeout -> "Máy chủ phản hồi quá lâu"
    }
    Column(verticalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
        Notice(NoticeKind.Danger, title, message)
        OutlinedButton(onClick = onRetry, shape = MaterialTheme.shapes.small) { Text("Thử lại") }
    }
}

@Composable
fun ImageOnboardingScreen(onContinue: () -> Unit) {
    ScreenColumn {
        Text("Vài lưu ý trước khi chụp", style = MaterialTheme.typography.headlineSmall)
        SectionCard {
            listOf(
                "Chọn đúng loại ảnh" to "Ảnh chụp bằng điện thoại dùng chế độ “Ảnh chụp thường”. Ảnh chụp qua kính soi da dùng chế độ “Kính soi da”.",
                "Ảnh rõ, đủ sáng" to "Chụp gần vùng da, ánh sáng đều, giữ máy chắc tay. Ảnh mờ hoặc tối làm kết quả kém tin cậy.",
                "Bạn quyết định khi nào gửi" to "Ảnh chỉ được gửi lên máy chủ sau khi bạn đồng ý và bấm Phân tích. Ứng dụng không lưu ảnh.",
            ).forEachIndexed { index, (title, body) ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
                    Text("${index + 1}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(title, style = MaterialTheme.typography.titleSmall)
                        MutedText(body, small = true)
                    }
                }
            }
        }
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(50.dp), shape = MaterialTheme.shapes.small) {
            Text("Đã hiểu, chọn ảnh")
        }
    }
}

@Composable
fun CropScreen(image: SelectedImage?, isBusy: Boolean, onCrop: () -> Unit, onCancel: () -> Unit) {
    ScreenColumn {
        MutedText("Ảnh sẽ được cắt thành hình vuông ở giữa. Dùng khi vùng da cần xem nằm ở trung tâm ảnh.")
        ImagePreview(image, 320)
        Button(onClick = onCrop, enabled = image != null && !isBusy, modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = MaterialTheme.shapes.small) {
            Text(if (isBusy) "Đang cắt ảnh…" else "Cắt ảnh")
        }
        OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth().height(46.dp), shape = MaterialTheme.shapes.small) {
            Text("Giữ nguyên ảnh")
        }
    }
}

@Composable
fun HistoryDetailScreen(entry: HistoryEntry) {
    ScreenColumn {
        MutedText("${modeLabel(entry.mode)} · ${formatLocalDateTime(entry.createdAtMillis)}", small = true)
        if (entry.lowConfidence) {
            Notice(NoticeKind.Warning, "Chưa chắc chắn, nên đi khám", "Lần phân tích này có độ tin cậy dưới ngưỡng của ứng dụng.")
        }
        SectionCard {
            MutedText("Gợi ý cao nhất", small = true)
            Text(entry.groupName, style = MaterialTheme.typography.titleLarge)
            Text("Độ tin cậy ${formatPercent(entry.confidence)}", style = MaterialTheme.typography.bodyMedium)
        }
        val top = entry.topThree.mapNotNull { line ->
            val name = line.substringBeforeLast('|', "")
            val p = line.substringAfterLast('|').toDoubleOrNull()
            if (name.isBlank() || p == null) null else name to p
        }
        if (top.isNotEmpty()) {
            SectionTitle("3 gợi ý hàng đầu")
            SectionCard {
                top.forEachIndexed { index, (name, p) ->
                    Row(horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
                        Text("${index + 1}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text(name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text(formatPercent(p), style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
        MutedText("Ảnh gốc không được lưu. Lịch sử chỉ giữ bản tóm tắt trên thiết bị này.", small = true)
        DisclaimerFooter()
    }
}

@Composable
fun PolicyScreen(isPrivacy: Boolean) {
    ScreenColumn {
        if (isPrivacy) {
            SectionCard {
                Text("Ảnh của bạn", style = MaterialTheme.typography.titleSmall)
                Text("Ảnh chỉ được gửi tới máy chủ sau khi bạn bấm Phân tích. Máy chủ xử lý ảnh trong bộ nhớ và không lưu lại ảnh.",
                    style = MaterialTheme.typography.bodyMedium)
            }
            SectionCard {
                Text("Lịch sử", style = MaterialTheme.typography.titleSmall)
                Text("Lịch sử là tùy chọn, chỉ gồm tên nhóm, độ tin cậy, thời gian và mã ảnh rút gọn, lưu trên thiết bị. Bạn có thể tắt hoặc xóa bất cứ lúc nào.",
                    style = MaterialTheme.typography.bodyMedium)
                MutedText("Kết nối HTTP trong mạng nội bộ không được mã hóa.", small = true)
            }
        } else {
            SectionCard {
                Text("Mục đích", style = MaterialTheme.typography.titleSmall)
                Text("Ứng dụng là sản phẩm minh họa của khóa luận tốt nghiệp về phân loại bệnh da bằng học sâu.",
                    style = MaterialTheme.typography.bodyMedium)
            }
            SectionCard {
                Text("Giới hạn", style = MaterialTheme.typography.titleSmall)
                Text("Mô hình chỉ biết các nhóm bệnh có trong dữ liệu huấn luyện và luôn chọn một nhóm, kể cả với da bình thường. " +
                    "Kết quả, độ tin cậy và bản đồ Grad-CAM không phải chẩn đoán hay chỉ định điều trị.",
                    style = MaterialTheme.typography.bodyMedium)
                MutedText("Khi có triệu chứng đáng lo, hãy đến bác sĩ da liễu.", small = true)
            }
        }
    }
}
