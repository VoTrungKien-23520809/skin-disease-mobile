package vn.edu.uit.skindisease.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.RotateRight
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import vn.edu.uit.skindisease.model.AnalysisMode
import vn.edu.uit.skindisease.model.ClassInfo
import vn.edu.uit.skindisease.model.HistoryEntry
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.PredictionItem
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.presentation.LoadingStage
import vn.edu.uit.skindisease.presentation.ResultUiState
import vn.edu.uit.skindisease.storage.currentTimeMillis
import vn.edu.uit.skindisease.storage.formatLocalDateTime
import kotlin.io.encoding.Base64

// ----------------------------------------------------------------------------- Trang chủ

@Composable
fun HomeScreen(
    onStartMode: (AnalysisMode) -> Unit,
    onHistory: () -> Unit,
    onCatalog: () -> Unit,
    recent: List<HistoryEntry>,
    onEntryClick: (HistoryEntry) -> Unit,
) {
    ScreenColumn {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Kiểm tra một vùng da", style = MaterialTheme.typography.headlineSmall)
            MutedText("Chụp hoặc chọn ảnh, hệ thống gợi ý 3 nhóm bệnh phù hợp nhất kèm độ tin cậy. Kết quả chỉ để tham khảo trước khi đi khám.")
        }

        SectionTitle("Bạn có loại ảnh nào?")
        ListGroup(
            listOf(
                {
                    ListRow(
                        title = AnalysisMode.Clinical.label,
                        subtitle = "Chụp bằng camera điện thoại. Gợi ý trong 23 nhóm bệnh da.",
                        leading = Icons.Outlined.PhotoCamera,
                        onClick = { onStartMode(AnalysisMode.Clinical) },
                    )
                },
                {
                    ListRow(
                        title = "Ảnh qua kính soi da",
                        subtitle = "Dành cho nốt ruồi, đốm sắc tố. Gợi ý trong 7 loại tổn thương.",
                        leading = Icons.Outlined.Biotech,
                        onClick = { onStartMode(AnalysisMode.Dermoscopy) },
                    )
                },
            ),
        )

        SectionTitle("Kết quả gần đây", action = {
            if (recent.isNotEmpty()) TextButton(onClick = onHistory) { Text("Xem tất cả") }
        })
        if (recent.isEmpty()) {
            SectionCard { MutedText("Chưa có kết quả nào được lưu. Bấm “Lưu” ở màn kết quả hoặc bật tự động lưu trong mục Lịch sử nếu bạn muốn xem lại sau.", small = true) }
        } else {
            ListGroup(recent.map { entry ->
                {
                    ListRow(
                        title = entry.groupName,
                        subtitle = "${modeLabel(entry.mode)} · ${formatLocalDateTime(entry.createdAtMillis)}",
                        trailingText = formatPercent(entry.confidence),
                        onClick = { onEntryClick(entry) },
                    )
                }
            })
        }

        SectionTitle("Tìm hiểu thêm")
        ListGroup(listOf({
            ListRow("Danh mục bệnh mô hình nhận biết", "23 nhóm ảnh thường và 7 loại tổn thương soi da",
                leading = Icons.Outlined.ListAlt, onClick = onCatalog)
        }))

        DisclaimerFooter()
    }
}

// ----------------------------------------------------------------------------- Kiểm tra ảnh

@Composable
fun AnalyzeScreen(
    mode: AnalysisMode,
    onModeChange: (AnalysisMode) -> Unit,
    image: SelectedImage?,
    isPreparingImage: Boolean,
    imageError: String?,
    consentAcknowledged: Boolean,
    isAnalyzing: Boolean,
    resultUiState: ResultUiState,
    onPickImage: (() -> Unit)?,
    onTakePhoto: (() -> Unit)?,
    onRotateImage: (() -> Unit)?,
    onCropImage: (() -> Unit)?,
    onClearImage: () -> Unit,
    onConsentChanged: (Boolean) -> Unit,
    onAnalyze: () -> Unit,
    onCancel: () -> Unit,
) {
    var showTips by remember { mutableStateOf(false) }
    val busy = isAnalyzing || isPreparingImage
    ScreenColumn {
        Column(verticalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
            Text("Loại ảnh", style = MaterialTheme.typography.titleSmall)
            ModeSelector(selected = mode, onSelect = onModeChange, enabled = !busy)
            MutedText(
                when (mode) {
                    AnalysisMode.Clinical -> "Ảnh chụp bằng điện thoại. Mô hình DermNet, gợi ý trong 23 nhóm bệnh da."
                    AnalysisMode.Dermoscopy -> "Ảnh chụp qua kính soi da, tổn thương nằm giữa khung. Mô hình HAM10000, 7 loại tổn thương."
                },
                small = true,
            )
        }

        if (image == null) {
            EmptyImageArea(isPreparingImage, onPickImage, onTakePhoto, enabled = !busy)
        } else {
            SelectedImageArea(image, enabled = !busy, onPickImage, onTakePhoto, onRotateImage, onCropImage, onClearImage)
        }
        if (onPickImage == null && onTakePhoto == null) {
            Notice(NoticeKind.Info, null, "Thiết bị này chưa kết nối bộ chọn ảnh.")
        }
        imageError?.let { Notice(NoticeKind.Danger, "Không đọc được ảnh", it) }

        if (image != null) {
            Row(
                Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small)
                    .clickable(enabled = !busy) { onConsentChanged(!consentAcknowledged) }
                    .padding(vertical = SkinSpacing.Xs),
                verticalAlignment = Alignment.Top,
            ) {
                Checkbox(checked = consentAcknowledged, onCheckedChange = null, enabled = !busy,
                    modifier = Modifier.padding(top = 2.dp, end = SkinSpacing.Md))
                MutedText("Tôi đồng ý gửi ảnh này lên máy chủ để phân tích và hiểu rằng kết quả không thay thế bác sĩ.", small = true)
            }
            Button(
                onClick = onAnalyze,
                enabled = consentAcknowledged && !busy,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(if (isAnalyzing) "Đang phân tích…" else "Phân tích ảnh")
            }
        }

        if (isAnalyzing && resultUiState is ResultUiState.Loading) {
            Column(verticalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                MutedText(
                    when (resultUiState.stage) {
                        LoadingStage.Preprocessing -> "Đang chuẩn bị ảnh…"
                        LoadingStage.Uploading -> "Đang gửi ảnh lên máy chủ…"
                        LoadingStage.Analyzing -> "Mô hình đang phân tích ảnh…"
                    },
                    small = true,
                )
                TextButton(onClick = onCancel) { Text("Hủy") }
            }
        }
        if (isPreparingImage) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (resultUiState is ResultUiState.Error) AnalysisErrorCard(resultUiState.kind, resultUiState.message, onAnalyze)

        TextButton(onClick = { showTips = !showTips }, contentPadding = PaddingValues(0.dp)) {
            Text(if (showTips) "Ẩn hướng dẫn chụp" else "Hướng dẫn chụp ảnh")
            Icon(if (showTips) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
        }
        AnimatedVisibility(showTips) { PhotoTips(mode) }
    }
}

@Composable
private fun PhotoTips(mode: AnalysisMode) {
    SectionCard {
        val tips = when (mode) {
            AnalysisMode.Clinical -> listOf(
                "Chụp gần, vùng da cần xem chiếm phần lớn khung hình.",
                "Dùng ánh sáng tự nhiên, tránh đèn flash làm lóa.",
                "Giữ máy ổn định để ảnh rõ nét; không dùng bộ lọc.",
                "Mỗi ảnh chỉ một vùng tổn thương, tránh ảnh toàn thân.",
            )
            AnalysisMode.Dermoscopy -> listOf(
                "Đặt kính soi da sát da, nốt cần xem nằm giữa khung.",
                "Lau sạch mặt kính, tránh bọt khí và lông che tổn thương.",
                "Chỉ dùng chế độ này cho ảnh soi da, không cho ảnh chụp thường.",
            )
        }
        tips.forEachIndexed { index, tip ->
            Row(horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
                Text("${index + 1}.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                Text(tip, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun EmptyImageArea(isPreparing: Boolean, onPickImage: (() -> Unit)?, onTakePhoto: (() -> Unit)?, enabled: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(SkinSpacing.Lg), verticalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
            Box(
                Modifier.fillMaxWidth().height(170.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(SkinIconSize.Hero))
                    MutedText(if (isPreparing) "Đang chuẩn bị ảnh…" else "Chưa có ảnh", small = true)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
                OutlinedButton(
                    onClick = { onPickImage?.invoke() },
                    enabled = enabled && onPickImage != null && !isPreparing,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
                    Spacer(Modifier.width(SkinSpacing.Sm))
                    Text("Thư viện")
                }
                Button(
                    onClick = { onTakePhoto?.invoke() },
                    enabled = enabled && onTakePhoto != null && !isPreparing,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
                    Spacer(Modifier.width(SkinSpacing.Sm))
                    Text("Chụp ảnh")
                }
            }
        }
    }
}

@Composable
private fun SelectedImageArea(
    image: SelectedImage,
    enabled: Boolean,
    onPickImage: (() -> Unit)?,
    onTakePhoto: (() -> Unit)?,
    onRotateImage: (() -> Unit)?,
    onCropImage: (() -> Unit)?,
    onClearImage: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            ImagePreview(image, 250)
            Row(Modifier.fillMaxWidth().padding(horizontal = SkinSpacing.Xs, vertical = 2.dp)) {
                ImageAction(Icons.Outlined.PhotoLibrary, "Đổi ảnh", enabled && onPickImage != null) { onPickImage?.invoke() }
                ImageAction(Icons.Outlined.PhotoCamera, "Chụp lại", enabled && onTakePhoto != null) { onTakePhoto?.invoke() }
                ImageAction(Icons.AutoMirrored.Outlined.RotateRight, "Xoay", enabled && onRotateImage != null) { onRotateImage?.invoke() }
                ImageAction(Icons.Outlined.Crop, "Cắt", enabled && onCropImage != null) { onCropImage?.invoke() }
                ImageAction(Icons.Outlined.Close, "Bỏ ảnh", enabled) { onClearImage() }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.ImageAction(
    icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit,
) {
    TextButton(onClick = onClick, enabled = enabled, modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 6.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

// ----------------------------------------------------------------------------- Kết quả

@Composable
fun ResultScreen(
    result: PredictResponse,
    onNewAnalysis: () -> Unit,
    onSave: () -> Unit,
    onShare: ((String) -> Unit)?,
) {
    val status = LocalStatusColors.current
    var showHeatmap by remember(result.requestId) { mutableStateOf(true) }
    var showDetails by remember(result.requestId) { mutableStateOf(false) }
    val original by rememberBase64Image(result.explanation?.previewBase64)
    val heatmap by rememberBase64Image(result.explanation?.imageBase64)
    val modeLabel = result.modeLabelVi.ifBlank { modeLabel(result.mode) }
    val threshold = result.confidenceThreshold

    ScreenColumn {
        MutedText("$modeLabel · ${result.model.dataset.ifBlank { result.model.name }}", small = true)

        if (result.lowConfidence) {
            Notice(
                NoticeKind.Warning,
                result.recommendation?.title ?: "Chưa chắc chắn, nên đi khám",
                result.recommendation?.message
                    ?: "Độ tin cậy cao nhất dưới ${formatPercent(threshold)}. Bạn nên đến bác sĩ da liễu để được khám trực tiếp.",
            )
        }

        SectionCard(padding = SkinSpacing.Lg) {
            MutedText(if (result.lowConfidence) "Gợi ý cao nhất (chưa đủ tin cậy)" else "Gợi ý phù hợp nhất", small = true)
            Text(result.predictedGroup.displayNameVi, style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
                Text(formatPercent(result.modelConfidence), fontSize = 30.sp, fontWeight = FontWeight.SemiBold,
                    color = if (result.lowConfidence) status.warningAccent else MaterialTheme.colorScheme.primary)
                MutedText("độ tin cậy", modifier = Modifier.padding(bottom = 5.dp))
            }
            ConfidenceBar(result.modelConfidence, if (result.lowConfidence) status.warningAccent else MaterialTheme.colorScheme.primary,
                height = 8.dp)
            MutedText("Ngưỡng tin cậy của ứng dụng: ${formatPercent(threshold)}. Dưới ngưỡng, ứng dụng khuyên đi khám thay vì đưa ra gợi ý.", small = true)
        }

        SectionTitle("3 gợi ý hàng đầu")
        TopPredictions(result.topPredictions.take(3))

        result.recommendation?.takeIf { !result.lowConfidence }?.let { rec ->
            Notice(if (rec.level == "see_doctor_soon") NoticeKind.Danger else NoticeKind.Info, rec.title, rec.message)
        }

        if (original != null || heatmap != null) {
            SectionTitle("Vùng ảnh mô hình chú ý")
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SegmentedButton(selected = !showHeatmap, onClick = { showHeatmap = false },
                    shape = SegmentedButtonDefaults.itemShape(0, 2), label = { Text("Ảnh đã gửi") })
                SegmentedButton(selected = showHeatmap, onClick = { showHeatmap = true },
                    shape = SegmentedButtonDefaults.itemShape(1, 2), label = { Text("Bản đồ Grad-CAM") })
            }
            val shown = if (showHeatmap) heatmap ?: original else original ?: heatmap
            shown?.let {
                Image(it, contentDescription = if (showHeatmap) "Bản đồ Grad-CAM" else "Ảnh đã gửi",
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop)
            }
            MutedText("Màu đỏ, vàng là vùng ảnh hưởng nhiều nhất đến gợi ý. Đây không phải ranh giới tổn thương do bác sĩ xác định.", small = true)
        }

        TextButton(onClick = { showDetails = !showDetails }, contentPadding = PaddingValues(0.dp)) {
            Text("Thông tin mô hình")
            Icon(if (showDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
        }
        AnimatedVisibility(showDetails) { ModelDetails(result) }

        Row(horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
            OutlinedButton(onClick = onSave, modifier = Modifier.weight(1f).height(46.dp), shape = MaterialTheme.shapes.small) {
                Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
                Spacer(Modifier.width(SkinSpacing.Sm))
                Text("Lưu")
            }
            OutlinedButton(
                onClick = { onShare?.invoke(shareText(result)) },
                enabled = onShare != null,
                modifier = Modifier.weight(1f).height(46.dp),
                shape = MaterialTheme.shapes.small,
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
                Spacer(Modifier.width(SkinSpacing.Sm))
                Text("Chia sẻ")
            }
        }
        Button(onClick = onNewAnalysis, modifier = Modifier.fillMaxWidth().height(50.dp), shape = MaterialTheme.shapes.small) {
            Text("Kiểm tra ảnh khác")
        }
        DisclaimerFooter()
    }
}

@Composable
private fun TopPredictions(predictions: List<PredictionItem>) {
    val status = LocalStatusColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            predictions.forEachIndexed { index, item ->
                Column(Modifier.fillMaxWidth().padding(horizontal = SkinSpacing.Lg, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
                        Text("${index + 1}", style = MaterialTheme.typography.titleSmall,
                            color = if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.displayNameVi, style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (index == 0) FontWeight.Medium else FontWeight.Normal)
                            if (item.malignant) SmallTag(
                                "Nhóm ác tính / tiền ung thư",
                                if (item.probability >= 0.15) status.dangerAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(formatPercent(item.probability), style = MaterialTheme.typography.titleSmall)
                    }
                    ConfidenceBar(item.probability,
                        if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(start = 22.dp))
                }
                if (index != predictions.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun ModelDetails(result: PredictResponse) {
    SectionCard {
        val m = result.model
        DetailLine("Mô hình", "DINOv2-Base fine-tune${m.notebook.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""}")
        DetailLine("Dữ liệu huấn luyện", m.dataset.ifBlank { m.name })
        m.imageSize?.let { DetailLine("Kích thước ảnh vào", "$it × $it px") }
        m.testAccuracy?.let { DetailLine("Độ chính xác trên tập test", formatPercent(it)) }
        m.testTop3Accuracy?.let { DetailLine("Đúng trong top-3 (test)", formatPercent(it)) }
        DetailLine("Ngưỡng tin cậy", formatPercent(result.confidenceThreshold))
        result.inferenceMs?.let { DetailLine("Thời gian xử lý trên máy chủ", "$it ms") }
        DetailLine("Mã ảnh", result.input.sha256.take(12) + "…")
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        MutedText(result.usageScope.closedSetNotice, small = true)
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
        MutedText(label, modifier = Modifier.weight(1f), small = true)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, textAlign = TextAlign.End)
    }
}

private fun shareText(result: PredictResponse): String = buildString {
    append("Kết quả tham khảo (").append(result.modeLabelVi.ifBlank { modeLabel(result.mode) }).append("):\n")
    result.topPredictions.take(3).forEachIndexed { i, p ->
        append("${i + 1}. ${p.displayNameVi}: ${formatPercent(p.probability)}\n")
    }
    if (result.lowConfidence) append("Mô hình chưa chắc chắn, nên đi khám bác sĩ da liễu.\n")
    append("Đây không phải chẩn đoán y khoa.")
}

@Composable
private fun rememberBase64Image(data: String?) = produceState<ImageBitmap?>(null, data) {
    value = withContext(Dispatchers.Default) {
        data?.let { runCatching { Base64.decode(it).decodeToImageBitmap() }.getOrNull() }
    }
}

// ----------------------------------------------------------------------------- Lịch sử

@Composable
fun HistoryScreen(
    entries: List<HistoryEntry>, enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit, onClear: () -> Unit,
    onEntryClick: (HistoryEntry) -> Unit,
    onDeleteEntry: (String) -> Unit,
) {
    var confirmClear by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<HistoryEntry?>(null) }
    var search by remember { mutableStateOf("") }
    val showSearch = entries.size >= 5
    val visible = remember(entries, search, showSearch) {
        val q = if (showSearch) search.trim() else ""
        entries.filter { q.isEmpty() || it.groupName.contains(q, ignoreCase = true) }
    }
    val todayKey = remember { formatLocalDateTime(currentTimeMillis()).substringBefore(' ') }
    val grouped = remember(visible) { visible.groupBy { formatLocalDateTime(it.createdAtMillis).substringBefore(' ') } }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Xóa toàn bộ lịch sử?") },
            text = { Text("Các kết quả đã lưu trên thiết bị này sẽ bị xóa và không khôi phục được.") },
            confirmButton = { TextButton(onClick = { onClear(); confirmClear = false }) { Text("Xóa") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Hủy") } },
        )
    }
    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Xóa kết quả này?") },
            text = { Text("“${entry.groupName}” sẽ bị xóa khỏi thiết bị.") },
            confirmButton = { TextButton(onClick = { onDeleteEntry(entry.id); pendingDelete = null }) { Text("Xóa") } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Hủy") } },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(SkinSpacing.Screen),
        verticalArrangement = Arrangement.spacedBy(SkinSpacing.Md),
    ) {
        item {
            SectionCard(Modifier.clip(MaterialTheme.shapes.medium).clickable { onEnabledChange(!enabled) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Tự động lưu kết quả", style = MaterialTheme.typography.titleSmall)
                        MutedText("Chỉ lưu tên nhóm, độ tin cậy và thời gian trên máy này. Không lưu ảnh.", small = true)
                    }
                    Spacer(Modifier.width(SkinSpacing.Md))
                    Switch(checked = enabled, onCheckedChange = onEnabledChange)
                }
            }
        }
        if (entries.isEmpty()) {
            item {
                Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Chưa có kết quả", style = MaterialTheme.typography.titleSmall)
                    MutedText("Kết quả bạn lưu sẽ hiện ở đây.", small = true)
                }
            }
        } else {
            if (showSearch) item {
                OutlinedTextField(value = search, onValueChange = { search = it }, singleLine = true,
                    placeholder = { Text("Tìm theo tên nhóm bệnh") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth())
            }
            grouped.forEach { (dateKey, dayEntries) ->
                item(key = "h-$dateKey") {
                    Text(if (dateKey == todayKey) "Hôm nay" else dateKey, style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = SkinSpacing.Sm))
                }
                items(dayEntries, key = { it.id }) { entry ->
                    Surface(
                        onClick = { onEntryClick(entry) },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(Modifier.fillMaxWidth().padding(start = SkinSpacing.Lg, top = 12.dp, bottom = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(entry.groupName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                                MutedText(
                                    "${modeLabel(entry.mode)} · ${formatLocalDateTime(entry.createdAtMillis).substringAfter(' ')} · " +
                                        formatPercent(entry.confidence) + if (entry.lowConfidence) " · chưa chắc chắn" else "",
                                    small = true,
                                )
                            }
                            IconButton(onClick = { pendingDelete = entry }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa ${entry.groupName}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item {
                TextButton(onClick = { confirmClear = true }, modifier = Modifier.fillMaxWidth()) { Text("Xóa toàn bộ lịch sử") }
            }
        }
    }
}

// ----------------------------------------------------------------------------- Giới thiệu, danh mục

@Composable
fun AboutScreen(appVersion: String, onCatalog: () -> Unit, onTerms: () -> Unit, onPrivacy: () -> Unit) {
    ScreenColumn {
        SectionCard {
            Text("Ứng dụng làm gì?", style = MaterialTheme.typography.titleSmall)
            Text(
                "Ứng dụng gửi ảnh vùng da tới máy chủ, nơi mô hình học sâu DINOv2 đã được huấn luyện trên ảnh bệnh da. " +
                    "Kết quả là 3 nhóm bệnh có khả năng nhất cùng độ tin cậy, và bản đồ Grad-CAM cho biết mô hình dựa vào vùng nào của ảnh.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        SectionCard {
            Text("Hai loại ảnh, hai mô hình", style = MaterialTheme.typography.titleSmall)
            DetailLine("Ảnh chụp thường", "DermNet · 23 nhóm")
            DetailLine("Ảnh kính soi da", "HAM10000 · 7 loại")
            MutedText("Nếu độ tin cậy cao nhất dưới 50%, ứng dụng không đưa ra gợi ý mà khuyên bạn đi khám.", small = true)
        }
        Notice(NoticeKind.Info, "Không phải chẩn đoán",
            "Đây là sản phẩm của khóa luận tốt nghiệp. Mô hình có thể sai và không nhận biết được da bình thường. Hãy hỏi ý kiến bác sĩ da liễu.")
        ListGroup(listOf(
            { ListRow("Danh mục bệnh", leading = Icons.Outlined.ListAlt, onClick = onCatalog) },
            { ListRow("Điều khoản sử dụng", leading = Icons.Outlined.Description, onClick = onTerms) },
            { ListRow("Quyền riêng tư", leading = Icons.Outlined.PrivacyTip, onClick = onPrivacy) },
        ))
        MutedText("Phiên bản $appVersion · Khóa luận tốt nghiệp UIT", small = true,
            modifier = Modifier.fillMaxWidth().padding(top = SkinSpacing.Sm))
    }
}

@Composable
fun CatalogScreen(
    mode: AnalysisMode,
    onModeChange: (AnalysisMode) -> Unit,
    classes: List<ClassInfo>,
    busy: Boolean,
    error: String?,
    onRetry: () -> Unit,
) {
    val status = LocalStatusColors.current
    ScreenColumn {
        ModeSelector(mode, onModeChange)
        MutedText(
            if (mode == AnalysisMode.Clinical) "23 nhóm ảnh của bộ DermNet. Mỗi nhóm có thể gồm nhiều bệnh có hình ảnh gần nhau."
            else "7 loại tổn thương của bộ HAM10000, chụp qua kính soi da.",
            small = true,
        )
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let {
            Notice(NoticeKind.Danger, null, it)
            OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Thử lại") }
        }
        if (classes.isNotEmpty()) {
            ListGroup(classes.mapIndexed { index, item ->
                {
                    Row(Modifier.fillMaxWidth().padding(horizontal = SkinSpacing.Lg, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
                        Text("${index + 1}".padStart(2, '0'), style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(item.displayNameVi, style = MaterialTheme.typography.bodyMedium)
                            if (item.malignant) SmallTag("Ác tính / tiền ung thư", status.dangerAccent)
                        }
                    }
                }
            })
        } else if (!busy && error == null) {
            OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Tải danh mục") }
        }
    }
}

// ----------------------------------------------------------------------------- Dùng chung

@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = SkinSpacing.Screen, vertical = SkinSpacing.Lg),
        verticalArrangement = Arrangement.spacedBy(SkinSpacing.Md),
        content = content,
    )
}

@Composable
fun DisclaimerFooter() {
    MutedText(
        "Kết quả chỉ mang tính tham khảo, không thay thế chẩn đoán của bác sĩ.",
        small = true,
        modifier = Modifier.fillMaxWidth().padding(top = SkinSpacing.Sm),
    )
}

fun modeLabel(mode: String): String = AnalysisMode.fromApi(mode).label

@Composable
fun ImagePreview(image: SelectedImage?, heightDp: Int) {
    val decoded by produceState<Pair<Boolean, ImageBitmap?>>(initialValue = false to null, key1 = image?.bytes) {
        val bitmap = withContext(Dispatchers.Default) {
            image?.bytes?.let { runCatching { it.decodeToImageBitmap() }.getOrNull() }
        }
        value = true to bitmap
    }
    val ready = decoded.second
    Box(
        Modifier.fillMaxWidth().height(heightDp.dp).background(Color(0xFF1B2328)),
        contentAlignment = Alignment.Center,
    ) {
        if (ready != null) {
            Image(ready, "Ảnh đã chọn", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        } else {
            Text(
                when {
                    image == null -> "Chưa có ảnh"
                    !decoded.first -> "Đang mở ảnh…"
                    else -> "Không hiển thị được ảnh này"
                },
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Suppress("unused")
private val DotShape = CircleShape
