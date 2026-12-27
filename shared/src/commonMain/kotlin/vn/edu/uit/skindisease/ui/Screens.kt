package vn.edu.uit.skindisease.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.io.encoding.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.painterResource
import skindiseasemobile.shared.generated.resources.Res
import skindiseasemobile.shared.generated.resources.derma_mark
import vn.edu.uit.skindisease.model.AnalysisMode
import vn.edu.uit.skindisease.model.ClassInfo
import vn.edu.uit.skindisease.model.HistoryEntry
import vn.edu.uit.skindisease.model.ImageQualityIssue
import vn.edu.uit.skindisease.model.InputCheck
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.model.alertTitle
import vn.edu.uit.skindisease.model.rankingNote
import vn.edu.uit.skindisease.model.rejectedInputAlert
import vn.edu.uit.skindisease.model.shouldHighlightAlert
import vn.edu.uit.skindisease.presentation.ResultUiState
import vn.edu.uit.skindisease.storage.currentTimeMillis
import vn.edu.uit.skindisease.storage.formatLocalDateTime

@Composable
fun AnalyzeScreen(
    image: SelectedImage?,
    isPreparingImage: Boolean,
    imageError: String?,
    consentAcknowledged: Boolean,
    isAnalyzing: Boolean,
    resultUiState: ResultUiState,
    mode: AnalysisMode,
    onModeChange: (AnalysisMode) -> Unit,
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
    val uploadOnly = mode == AnalysisMode.Dermoscopy
    val takePhoto = if (uploadOnly) null else onTakePhoto
    val enabled = !isAnalyzing && !isPreparingImage
    var changeMode by remember { mutableStateOf(false) }
    if (image == null) {
        ScreenColumn {
            ModePicker(mode, enabled, onModeChange)
            Spacer(Modifier.height(8.dp))
            EmptyImagePicker(isPreparingImage, onPickImage, takePhoto, enabled, uploadOnly)
            if (onPickImage == null && takePhoto == null) NoticeCard("Bộ chọn ảnh chưa được kết nối trên thiết bị này.")
            imageError?.let { ErrorNotice(it) }
            ImageTips(showTips) { showTips = !showTips }
        }
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        val preview = (maxHeight * .54f).coerceIn(180.dp, 460.dp)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { changeMode = !changeMode }, enabled = enabled) {
                    Text(mode.label)
                    Icon(if (changeMode) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, "Đổi chế độ")
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onClearImage, enabled = enabled) {
                    Icon(Icons.Rounded.Close, "Bỏ ảnh")
                }
            }
            AnimatedVisibility(changeMode) {
                ModePicker(mode, enabled) { onModeChange(it); changeMode = false }
            }
            Box(Modifier.fillMaxWidth().height(preview).clip(MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center) {
                ImagePreview(image, preview.value.toInt())
                if (isAnalyzing) ScanLight()
                if (isPreparingImage) CircularProgressIndicator()
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider()
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                PreviewAction(Icons.AutoMirrored.Rounded.RotateRight, "Xoay", enabled && onRotateImage != null) { onRotateImage?.invoke() }
                PreviewAction(Icons.Rounded.Crop, "Cắt", enabled && onCropImage != null) { onCropImage?.invoke() }
                if (takePhoto != null) PreviewAction(Icons.Rounded.PhotoCamera, "Chụp lại", enabled, takePhoto)
                PreviewAction(Icons.Rounded.PhotoLibrary, "Đổi ảnh", enabled && onPickImage != null) { onPickImage?.invoke() }
            }
            HorizontalDivider()
            imageError?.let { ErrorNotice(it) }
            if (isAnalyzing && resultUiState is ResultUiState.Loading) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text("Hủy yêu cầu")
                }
                AnalysisStepper(resultUiState.stage)
            } else {
                image.qualityIssue?.let { QualityWarning(it, canRetake = takePhoto != null) }
                Row(Modifier.fillMaxWidth().toggleable(consentAcknowledged, enabled = enabled,
                    role = Role.Checkbox, onValueChange = onConsentChanged).padding(vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = consentAcknowledged, enabled = enabled, onCheckedChange = null)
                    Spacer(Modifier.width(12.dp))
                    Text("Tôi đồng ý gửi ảnh đến máy chủ để phân tích.", style = MaterialTheme.typography.bodyMedium)
                }
                AnimatedPrimaryButton(onClick = onAnalyze, enabled = consentAcknowledged && enabled,
                    modifier = Modifier.fillMaxWidth().height(54.dp)) {
                    Text(if (image.qualityIssue == null) "Phân tích ảnh" else "Vẫn phân tích ảnh này",
                        style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null)
                }
                if (resultUiState is ResultUiState.Error) AnalysisErrorCard(
                    resultUiState.kind, resultUiState.message, onAnalyze)
                ImageTips(showTips) { showTips = !showTips }
                Text(image.filename, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ScanLight() {
    val position = rememberInfiniteTransition(label = "Quét").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1500), RepeatMode.Reverse), label = "Vệt sáng")
    val mint = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxSize()) {
        val y = position.value * size.height
        val h = 64.dp.toPx()
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, mint.copy(alpha = .28f)), y - h, y),
            topLeft = Offset(0f, y - h), size = Size(size.width, h))
        drawLine(mint, Offset(0f, y), Offset(size.width, y), 2.dp.toPx())
    }
}

@Composable
private fun EmptyImagePicker(
    isPreparing: Boolean,
    onPickImage: (() -> Unit)?,
    onTakePhoto: (() -> Unit)?,
    enabled: Boolean,
    uploadOnly: Boolean = false,
) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) {
            Box(Modifier.size(100.dp), contentAlignment = Alignment.Center) {
                if (isPreparing) CircularProgressIndicator()
                else Icon(if (uploadOnly) Icons.Outlined.Biotech else Icons.Outlined.PhotoCamera,
                    null, Modifier.size(46.dp), tint = MaterialTheme.colorScheme.primary)
            }
        }
        Text(when {
            isPreparing -> "Đang chuẩn bị ảnh…"
            uploadOnly -> "Chọn ảnh kính soi da"
            else -> "Thêm ảnh vùng da"
        }, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(if (uploadOnly) "Dùng ảnh đã chụp qua kính soi da. Đặt tổn thương ở giữa ảnh và giữ rõ đường viền."
            else "Chụp gần một vùng da, giữ máy ổn định và dùng ánh sáng đều.",
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp))
        Spacer(Modifier.height(4.dp))
        if (!uploadOnly) {
            AnimatedPrimaryButton(onClick = { onTakePhoto?.invoke() },
                enabled = enabled && onTakePhoto != null, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                Icon(Icons.Outlined.PhotoCamera, null)
                Spacer(Modifier.width(10.dp))
                Text("Chụp ảnh", style = MaterialTheme.typography.titleMedium)
            }
        }
        val pick = { onPickImage?.invoke(); Unit }
        if (uploadOnly) {
            AnimatedPrimaryButton(onClick = pick, enabled = enabled && onPickImage != null,
                modifier = Modifier.fillMaxWidth().height(54.dp)) {
                Icon(Icons.Outlined.PhotoLibrary, null)
                Spacer(Modifier.width(10.dp))
                Text("Chọn từ thư viện", style = MaterialTheme.typography.titleMedium)
            }
        } else {
            TextButton(onClick = pick, enabled = enabled && onPickImage != null) {
                Icon(Icons.Outlined.PhotoLibrary, null)
                Spacer(Modifier.width(10.dp))
                Text("Chọn từ thư viện")
            }
        }
        Text("JPG · PNG · WebP", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        HorizontalDivider()
    }
}

@Composable
private fun ImageTips(showTips: Boolean, onToggle: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
        TextButton(onClick = onToggle) {
            Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
            Spacer(Modifier.width(SkinSpacing.Sm))
            Text(if (showTips) "Ẩn hướng dẫn chụp ảnh" else "Cách chọn ảnh phù hợp")
        }
        AnimatedVisibility(visible = showTips) {
            NoticeCard("Chụp gần một vùng da, ánh sáng đều, không dùng bộ lọc. Tránh ảnh mờ, ảnh toàn thân hoặc nhiều vùng bệnh khác nhau trong cùng một ảnh.")
        }
    }
}

@Composable
private fun RowScope.PreviewAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.weight(1f),
        colors = ButtonDefaults.textButtonColors(
            contentColor = Color.White,
            disabledContentColor = Color.White.copy(alpha = 0.38f),
        ),
        contentPadding = PaddingValues(horizontal = SkinSpacing.Xs, vertical = SkinSpacing.Sm),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(23.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

internal fun PredictResponse.shareText() =
    "Kết quả nghiên cứu Derma (${modeTitle(mode)}): ${predictedGroup.displayNameVi} " +
        "(${formatPercent(modelConfidence)} độ tin cậy" +
        (if (confidenceKind == "temperature_scaled") " đã hiệu chỉnh" else "") +
        "). " + (alertTitle?.let { "$it. " } ?: "") +
        "Không phải xác suất mắc bệnh hay chẩn đoán y khoa."

/** Shown instead of the result when the server says the photo does not look like skin. */
@Composable
fun RejectedInputScreen(result: PredictResponse, check: InputCheck, onNewAnalysis: () -> Unit, onShowAnyway: () -> Unit) {
    val previewBytes = result.explanation?.previewBase64
    val photo by produceState<ImageBitmap?>(null, previewBytes) {
        value = withContext(Dispatchers.Default) {
            previewBytes?.let { runCatching { Base64.decode(it).decodeToImageBitmap() }.getOrNull() }
        }
    }
    ScreenColumn {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant)) {
            photo?.let { Image(it, "Ảnh đã gửi", Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
        }
        Text(check.title.ifBlank { "Có vẻ ảnh này không phù hợp" }, style = MaterialTheme.typography.headlineSmall)
        if (check.message.isNotBlank()) Text(check.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
        // The check can reject a real lesion, so it must not hide the melanoma or cancer alert.
        val alert = result.rejectedInputAlert
        alert?.let { RecommendationCard(it) }
        // With an alert the result is the main action, so its button stays on screen under the card.
        AnimatedPrimaryButton(onClick = if (alert == null) onNewAnalysis else onShowAnyway,
            modifier = Modifier.fillMaxWidth().height(54.dp)) {
            if (alert == null) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
                Spacer(Modifier.width(SkinSpacing.Sm))
            }
            Text(if (alert == null) "Chọn ảnh khác" else "Vẫn xem kết quả")
        }
        TextButton(onClick = if (alert == null) onShowAnyway else onNewAnalysis,
            modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text(if (alert == null) "Vẫn xem kết quả" else "Chọn ảnh khác", style = MaterialTheme.typography.titleMedium)
        }
        Text("Bước kiểm tra này có thể nhầm. Nếu đây đúng là ảnh da, bạn vẫn xem được kết quả.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ResultScreen(
    result: PredictResponse,
    onNewAnalysis: () -> Unit,
    onSave: () -> Unit,
    tracked: Boolean = false,
    savingLesion: Boolean = false,
    onTrack: (() -> Unit)? = null,
) {
    var comparisonPosition by remember(result.requestId) { mutableStateOf(0.5f) }
    var showTechnicalDetails by remember(result.requestId) { mutableStateOf(false) }
    val method = when (val name = result.explanation?.method) {
        "CBAM-SpatialAttention" -> "Chú ý CBAM"
        null -> "Lớp phủ"
        else -> name
    }
    val previewBytes = result.explanation?.previewBase64
    val original by produceState<ImageBitmap?>(null, previewBytes) {
        value = withContext(Dispatchers.Default) {
            previewBytes?.let { runCatching { Base64.decode(it).decodeToImageBitmap() }.getOrNull() }
        }
    }
    val heatmap by produceState<ImageBitmap?>(null, result.explanation?.imageBase64) {
        value = withContext(Dispatchers.Default) {
            result.explanation?.imageBase64?.let { runCatching { Base64.decode(it).decodeToImageBitmap() }.getOrNull() }
        }
    }
    ScreenColumn {
        val urgent = result.recommendation?.level?.let { it != "reference" } == true
        if (urgent) RecommendationCard(result.recommendation)
        if (result.lowConfidence) {
            // The recommendation above already says that the result is uncertain.
            val uncertain = if (urgent) "" else "Chưa chắc chắn. Điểm cao nhất dưới ngưỡng ${thresholdText(result.confidenceThreshold)}. "
            NoticeCard(uncertain + "App không nhận biết được da bình thường, nên da khỏe vẫn có thể hiện tên bệnh.")
        }
        if (result.explanation != null) {
            GradCamComparison(original, heatmap, comparisonPosition, method) { comparisonPosition = it }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("3 nhóm gợi ý", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            Text(modeTitle(result.mode), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PredictionRanking(result)
        rankingNote(result.topPredictions.take(3).map { it.probability })?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        HorizontalDivider()
        Text("Điểm mô hình không phải xác suất mắc bệnh. Kết quả chỉ để tham khảo, không thay thế chẩn đoán.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedButton(onClick = onSave, modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
            Icon(Icons.Rounded.BookmarkAdd, null)
            Spacer(Modifier.width(8.dp))
            Text("Lưu kết quả", style = MaterialTheme.typography.titleMedium)
        }
        if (onTrack != null) TextButton(onClick = onTrack, enabled = !tracked && !savingLesion,
            modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Icon(Icons.Rounded.Timeline, null)
            Spacer(Modifier.width(8.dp))
            Text(when { savingLesion -> "Đang lưu…"; tracked -> "Đã có trong mục theo dõi"; else -> "Thêm vào theo dõi" },
                style = MaterialTheme.typography.titleMedium)
        }
        if (original != null && heatmap != null) Text(
            "Kéo vạch trên ảnh để so sánh với $method. Vùng nổi bật thể hiện phản ứng của mô hình, không xác định ranh giới tổn thương.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (!urgent) result.recommendation?.let { RecommendationCard(it) }

        TextButton(
            onClick = { showTechnicalDetails = !showTechnicalDetails },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.Science, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
            Spacer(Modifier.width(SkinSpacing.Sm))
            Text("Thông tin mô hình", modifier = Modifier.weight(1f), textAlign = TextAlign.Start)
            Icon(
                if (showTechnicalDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (showTechnicalDetails) "Thu gọn" else "Mở rộng",
            )
        }
        AnimatedVisibility(visible = showTechnicalDetails) {
            TechnicalResultDetails(result)
        }

        AnimatedPrimaryButton(onClick = onNewAnalysis, modifier = Modifier.fillMaxWidth().height(54.dp)) {
            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
            Spacer(Modifier.width(SkinSpacing.Sm))
            Text("Phân tích ảnh khác")
        }
    }
}

@Composable
private fun PredictionRanking(result: PredictResponse) {
    val predictions = result.topPredictions.take(3)
    var visible by remember(predictions) { mutableStateOf(false) }
    LaunchedEffect(predictions) { delay(120); visible = true }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        predictions.forEachIndexed { index, prediction ->
            val alert = prediction.shouldHighlightAlert(result.mode, result.malignantInTop3)
            val textColor = if (alert) MaterialTheme.colorScheme.error else LocalContentColor.current
            val fraction = animateFloatAsState(
                if (visible) prediction.probability.toFloat().coerceIn(0f, 1f) else 0f,
                tween(durationMillis = 700, delayMillis = index * 80), label = "Điểm nhóm ${index + 1}")
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(prediction.displayNameVi, Modifier.weight(1f), color = textColor,
                        fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal)
                    Text(formatPercent(prediction.probability), color = textColor, fontWeight = FontWeight.SemiBold)
                }
                val color = if (alert) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                Canvas(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)) {
                    drawRoundRect(color, size = Size(size.width * fraction.value, size.height),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2))
                }
                if (prediction.malignant) Text(
                    if (alert) "Đạt ngưỡng cảnh báo của mô hình"
                    else "Nhóm có thể gồm tổn thương ác tính hoặc tiền ung thư",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (alert) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun GradCamComparison(
    original: ImageBitmap?, heatmap: ImageBitmap?, revealFraction: Float,
    method: String, onChange: (Float) -> Unit,
) {
    val ready = original != null && heatmap != null
    val drag = if (!ready) Modifier else Modifier
        .semantics {
            contentDescription = "So sánh ảnh gốc với $method"
            progressBarRangeInfo = ProgressBarRangeInfo(revealFraction, 0f..1f)
            setProgress { onChange(it.coerceIn(0f, 1f)); true }
        }.pointerInput(Unit) {
            detectHorizontalDragGestures { change, _ ->
                change.consume()
                onChange((change.position.x / size.width).coerceIn(0f, 1f))
            }
        }
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1f).clip(MaterialTheme.shapes.medium)
        .background(MaterialTheme.colorScheme.surfaceVariant).then(drag), contentAlignment = Alignment.Center) {
        if (original != null) Image(original, "Ảnh đầu vào", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        if (heatmap != null) Image(heatmap, method, Modifier.fillMaxSize().drawWithContent {
            clipRect(left = if (original == null) 0f else size.width * revealFraction) {
                this@drawWithContent.drawContent()
            }
        }, contentScale = ContentScale.Fit)
        if (ready) {
            val x = maxWidth * revealFraction
            Box(Modifier.align(Alignment.CenterStart).offset(x = x - 1.dp)
                .width(2.dp).fillMaxHeight().background(Color.White))
            Surface(Modifier.align(Alignment.CenterStart).offset(x = (x - 17.dp).coerceIn(0.dp, maxWidth - 34.dp))
                .size(34.dp), shape = CircleShape, color = Color.White, shadowElevation = 2.dp) {
                Icon(Icons.Outlined.UnfoldMore, null, Modifier.padding(6.dp).rotate(90f), tint = Ink)
            }
            if (revealFraction < .78f) ComparisonLabel(method, Alignment.BottomEnd)
        } else if (original == null && heatmap == null) {
            Text("Bản đồ giải thích", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BoxScope.ComparisonLabel(text: String, alignment: Alignment) {
    Surface(
        modifier = Modifier.align(alignment).padding(SkinSpacing.Md),
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.64f),
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = SkinSpacing.Md, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
        )
    }
}

@Composable
private fun TechnicalResultDetails(result: PredictResponse) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(Modifier.fillMaxWidth().padding(SkinSpacing.Lg), verticalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
            Text("Ngưỡng tham khảo · ${thresholdText(result.confidenceThreshold)}")
            Text("Mô hình · ${result.model.name}", fontWeight = FontWeight.SemiBold)
            if (result.model.notebook.isNotBlank()) Text("Notebook · ${result.model.notebook}", style = MaterialTheme.typography.bodySmall)
            result.inferenceMs?.let { Text("Thời gian xử lý · $it ms", style = MaterialTheme.typography.bodySmall) }
            result.explanation?.let { Text("Phương pháp · ${it.method}", style = MaterialTheme.typography.bodySmall) }
            Text("Mã ảnh · ${result.input.sha256.take(12)}…", style = MaterialTheme.typography.bodySmall)
            Text("Checkpoint · ${result.model.checkpointSha256.take(12)}…", style = MaterialTheme.typography.bodySmall)
            if (result.model.calibration != null && result.confidenceKind == "temperature_scaled") {
                Text(
                    "Temperature scaling · T = ${result.model.calibration.temperature}",
                    style = MaterialTheme.typography.bodySmall,
                )
                result.rawModelConfidence?.let {
                    Text("Điểm chưa hiệu chỉnh · ${formatPercent(it)}", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    "Tham số chọn trên validation; điểm hiển thị không phải xác suất mắc bệnh.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            HorizontalDivider()
            Text(result.usageScope.closedSetNotice, style = MaterialTheme.typography.bodySmall)
            Text(result.warning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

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
    val visibleEntries = remember(entries, search, showSearch) {
        val query = if (showSearch) search.trim() else ""
        entries.filter {
            query.isEmpty() ||
                it.groupName.contains(query, ignoreCase = true) ||
                it.modelName.contains(query, ignoreCase = true)
        }
    }
    val todayKey = remember {
        formatLocalDateTime(currentTimeMillis()).substringBefore(' ')
    }
    val groupedEntries = remember(visibleEntries) {
        visibleEntries.groupBy { formatLocalDateTime(it.createdAtMillis).substringBefore(' ') }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Xóa lịch sử?") },
            text = { Text("Toàn bộ kết quả đã lưu trên thiết bị này sẽ bị xóa.") },
            confirmButton = { TextButton(onClick = { onClear(); confirmClear = false }) { Text("Xóa") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Giữ lại") } },
        )
    }
    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Xóa kết quả này?") },
            text = { Text("“${entry.groupName}” sẽ bị xóa khỏi thiết bị.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteEntry(entry.id)
                        pendingDelete = null
                    },
                ) { Text("Xóa") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Giữ lại") }
            },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = SkinSpacing.Screen,
            top = SkinSpacing.Screen,
            end = SkinSpacing.Screen,
            bottom = SkinSpacing.Xl,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Tự động lưu kết quả", style = MaterialTheme.typography.titleMedium)
                    Text("Chỉ lưu bản tóm tắt trên máy. Ảnh gốc không nằm trong lịch sử.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = enabled, onCheckedChange = onEnabledChange,
                    modifier = Modifier.semantics { contentDescription = "Tự động lưu kết quả" })
            }
        }
        if (entries.isEmpty()) {
            item {
                EmptyState(
                    Icons.Rounded.History,
                    "Chưa có kết quả",
                    "Chọn “Lưu kết quả” sau khi phân tích hoặc bật tính năng tự động lưu.",
                )
            }
        } else {
            if (showSearch) {
                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("Tìm theo nhóm hoặc mô hình") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (visibleEntries.isEmpty()) {
                item {
                    EmptyState(
                        Icons.Rounded.Search,
                        "Không tìm thấy",
                        "Thử từ khóa khác hoặc xóa nội dung tìm kiếm.",
                    )
                }
            }
            groupedEntries.forEach { (dateKey, dateEntries) ->
                item(key = "header-$dateKey") {
                    Text(
                        if (dateKey == todayKey) "Hôm nay" else dateKey,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(dateEntries, key = { it.id }) { entry ->
                    HistoryEntryCard(
                        entry = entry,
                        onClick = { onEntryClick(entry) },
                        onDelete = { pendingDelete = entry },
                    )
                }
            }
            item {
                TextButton(onClick = { confirmClear = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(SkinIconSize.Small),
                    )
                    Spacer(Modifier.width(SkinSpacing.Sm))
                    Text("Xóa tất cả kết quả")
                }
            }
        }
    }
}

@Composable
private fun HistoryEntryCard(
    entry: HistoryEntry,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Column {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (entry.mode == "clinical") Icons.Outlined.PhotoCamera else Icons.Outlined.Biotech,
                null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(entry.groupName, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(formatLocalDateTime(entry.createdAtMillis).substringAfter(' ') + " · " +
                    modeTitle(entry.mode) + " · " + formatPercent(entry.confidence) +
                    (if (entry.lowConfidence) " · chưa chắc chắn" else ""),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(entry.modelName, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                entry.alertTitle?.let {
                    Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, "Xóa ${entry.groupName}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        HorizontalDivider()
    }
}

@Composable
fun AboutScreen(
    appVersion: String,
    onTerms: () -> Unit,
    onPrivacy: () -> Unit,
) {
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(painterResource(Res.drawable.derma_mark), null, Modifier.size(42.dp))
            Text("Derma", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
        Text("Ảnh chụp thường được phân loại theo 23 nhóm DermNet. Ảnh qua kính soi da được phân loại theo 7 lớp HAM10000.")
        Text("Mô hình luôn chọn một nhóm, kể cả khi ảnh nằm ngoài phạm vi nghiên cứu. Mô hình chưa nhận biết được da bình thường.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Grad-CAM cho biết vùng ảnh ảnh hưởng đến dự đoán. Kết quả chỉ để tham khảo.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        HorizontalDivider()
        SectionHeading("Ảnh và quyền riêng tư")
        Text("Ảnh chỉ được gửi khi bạn xác nhận và bấm Phân tích. Máy chủ của dự án xử lý ảnh trong bộ nhớ. Máy chủ khác có thể có chính sách riêng.")
        Text("Ảnh chỉ được lưu trên máy khi bạn tự thêm vào mục theo dõi tổn thương. Bạn có thể tắt hoặc xóa lịch sử. Khi dùng HTTP, ảnh không được mã hóa trên đường truyền.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SkinLinkCard("Điều khoản sử dụng", Icons.Rounded.Description, onTerms)
        SkinLinkCard("Chính sách riêng tư", Icons.Rounded.PrivacyTip, onPrivacy)
        Text("Phiên bản $appVersion · Dự án khóa luận tốt nghiệp", modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun CatalogScreen(
    classes: List<ClassInfo>, busy: Boolean, error: String?, onRetry: () -> Unit,
    mode: AnalysisMode, onModeChange: (AnalysisMode) -> Unit,
) {
    ScreenColumn {
        SectionHeading("Mô hình nhận biết những gì?")
        ModePicker(mode = mode, enabled = !busy, onModeChange = onModeChange)
        Text(
            if (mode == AnalysisMode.Clinical) "23 nhóm của bộ ảnh DermNet, dùng cho ảnh chụp thường. Mỗi nhóm có thể gồm nhiều tình trạng khác nhau." else "7 lớp tổn thương của bộ ảnh HAM10000, dùng cho ảnh chụp qua kính soi da.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (busy) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("Đang lấy danh sách từ máy chủ…")
        }
        error?.let {
            ErrorNotice(it)
            OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Thử tải lại") }
        }
        classes.forEachIndexed { index, item ->
            Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                        Text("${index + 1}", Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(item.displayNameVi, fontWeight = FontWeight.SemiBold)
                        if (item.malignant) Text("Nhóm ác tính / tiền ung thư", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        Text(item.targetName.replace('_', ' '), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        if (!busy && error == null && classes.isEmpty()) {
            OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Tải danh sách nhóm") }
        }
        NoticeCard("Ảnh da bình thường và các bệnh ngoài danh mục vẫn sẽ bị mô hình xếp vào một nhóm. Không dùng kết quả để tự chẩn đoán.")
    }
}

@Composable
fun ScreenColumn(
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = SkinSpacing.Screen,
                top = SkinSpacing.Screen,
                end = SkinSpacing.Screen,
                bottom = SkinSpacing.Screen,
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content,
    )
}

@Composable
private fun SectionHeading(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
fun ImagePreview(image: SelectedImage?, heightDp: Int) {
    val frame = Modifier.fillMaxWidth().height(heightDp.dp)
    val decoded by produceState<Pair<Boolean, ImageBitmap?>>(initialValue = false to null, key1 = image?.bytes) {
        val bitmap = withContext(Dispatchers.Default) {
            image?.bytes?.let { runCatching { it.decodeToImageBitmap() }.getOrNull() }
        }
        value = true to bitmap
    }
    val readyBitmap = decoded.second
    if (readyBitmap == null) {
        Box(
            frame.background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                when {
                    image == null -> "Chưa có ảnh"
                    !decoded.first -> "Đang hiển thị ảnh…"
                    else -> "Không hiển thị được ảnh này"
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        Image(readyBitmap, "Ảnh đã chọn để gửi tới máy chủ",
            frame.clip(MaterialTheme.shapes.medium).background(Color.Black),
            contentScale = ContentScale.Fit)
    }
}

@Composable
private fun NoticeCard(message: String) {
    Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Text(message, Modifier.fillMaxWidth().padding(16.dp), style = MaterialTheme.typography.bodyMedium)
    }
}

/** Advisory only: the user can still send the photo. */
@Composable
private fun QualityWarning(issue: ImageQualityIssue, canRetake: Boolean) {
    val colors = MaterialTheme.colorScheme
    Card(Modifier.padding(top = 12.dp), shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
            Icon(Icons.Rounded.WarningAmber, contentDescription = null)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (issue == ImageQualityIssue.Dark) "Ảnh quá tối" else "Ảnh có thể bị mờ", fontWeight = FontWeight.Bold)
                Text((if (!canRetake) "Hãy chọn ảnh khác rõ và đủ sáng hơn."
                    else if (issue == ImageQualityIssue.Dark) "Hãy chụp lại ở nơi đủ sáng và giữ máy ổn định."
                    else "Hãy chụp lại, giữ máy ổn định và chờ máy lấy nét.") +
                    " Kết quả từ ảnh này có thể kém tin cậy.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ErrorNotice(message: String) {
    Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Text(message, Modifier.fillMaxWidth().padding(16.dp), color = MaterialTheme.colorScheme.onErrorContainer)
    }
}

internal fun formatPercent(probability: Double): String = when {
    probability >= 0.9995 -> ">99,9%"
    probability > 0.0 && probability < 0.001 -> "<0,1%"
    else -> "${(kotlin.math.round(probability * 1000) / 10.0)}%".replace('.', ',')
}

private fun thresholdText(t: Double): String = "${kotlin.math.round(t * 100).toInt()}%"

internal fun modeTitle(mode: String): String = AnalysisMode.fromApi(mode).label

@Composable
private fun ModePicker(mode: AnalysisMode, enabled: Boolean, onModeChange: (AnalysisMode) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup().clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant).padding(4.dp)) {
        AnalysisMode.entries.forEach { option ->
            val selected = option == mode
            val colors = MaterialTheme.colorScheme
            val bg by androidx.compose.animation.animateColorAsState(
                if (selected) colors.surface else Color.Transparent, tween(240), label = "Chế độ ảnh")
            Row(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(bg)
                .selectable(selected, enabled, role = Role.Tab) { onModeChange(option) }
                .heightIn(min = 48.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Text(option.label, style = MaterialTheme.typography.labelLarge,
                    color = if (selected) colors.primary else colors.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun RecommendationCard(recommendation: vn.edu.uit.skindisease.model.Recommendation) {
    val urgent = recommendation.level != "reference"
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (urgent) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (urgent) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(SkinSpacing.Lg),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md),
        ) {
            Icon(if (urgent) Icons.Rounded.WarningAmber else Icons.Rounded.Lightbulb, contentDescription = null)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(recommendation.title, fontWeight = FontWeight.Bold)
                Text(recommendation.message, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
