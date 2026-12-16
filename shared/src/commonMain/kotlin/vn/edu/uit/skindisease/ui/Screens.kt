package vn.edu.uit.skindisease.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ImageNotSupported
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.edu.uit.skindisease.model.AnalysisMode
import vn.edu.uit.skindisease.model.ClassInfo
import vn.edu.uit.skindisease.model.HistoryEntry
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.presentation.ResultUiState
import vn.edu.uit.skindisease.storage.currentTimeMillis
import vn.edu.uit.skindisease.storage.formatLocalDateTime
import kotlin.io.encoding.Base64

@Composable
fun HomeScreen(
    onStart: () -> Unit,
    onHistory: () -> Unit,
    onCatalog: () -> Unit,
    historyCount: Int,
    onStartDermoscopy: () -> Unit = {},
    bottomContentPadding: Dp = 0.dp,
) {
    ScreenColumn(bottomContentPadding) {
        Text(
            "DERMA  /  RESEARCH",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            if (historyCount == 0) "Hiểu mô hình qua\nmột ảnh da."
            else "Sẵn sàng cho một\nlần phân tích mới?",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "Ảnh chụp thường được so với 23 nhóm bệnh da (DermNet); ảnh kính soi da được so với 7 lớp tổn thương (HAM10000).",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text("Chụp / chọn ảnh da", fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(SkinSpacing.Sm))
            Icon(
                Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(SkinIconSize.Small),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.Shield,
                contentDescription = null,
                modifier = Modifier.size(SkinIconSize.Small),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                "Chỉ gửi ảnh khi bạn xác nhận. Không lưu ảnh gốc trong lịch sử.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Card(
            onClick = onStartDermoscopy,
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(SkinSpacing.Lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md),
            ) {
                SkinIconBadge(Icons.Rounded.Search, contentDescription = null, size = 40.dp, iconSize = 21.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Phân tích ảnh kính soi da", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Dành cho ảnh đã chụp qua kính soi da (bác sĩ, phòng khám). Chỉ tải ảnh lên, không chụp trực tiếp.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Mở phân tích ảnh kính soi da")
            }
        }

        if (historyCount > 0) {
            Card(
                onClick = onHistory,
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(SkinSpacing.Lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md),
                ) {
                    SkinIconBadge(Icons.Rounded.History, contentDescription = null, size = 40.dp, iconSize = 21.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Kết quả gần đây", fontWeight = FontWeight.SemiBold)
                        Text(
                            "$historyCount kết quả đang lưu trên thiết bị",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Mở lịch sử")
                }
            }
        }

        SectionHeading("Khám phá")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(onClick = onCatalog, shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkinIconBadge(Icons.Rounded.Category, contentDescription = null, size = 40.dp, iconSize = 21.dp)
                    Text("Danh mục bệnh", fontWeight = FontWeight.Bold)
                    Text("23 nhóm · 7 lớp soi da", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Card(onClick = onHistory, shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkinIconBadge(Icons.Rounded.History, contentDescription = null, size = 40.dp, iconSize = 21.dp)
                    Text("Lịch sử", fontWeight = FontWeight.Bold)
                    Text(if (historyCount == 0) "Chưa có kết quả" else "$historyCount kết quả đã lưu",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        SectionHeading("Trước khi bắt đầu")
        Card(shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                StepLine("01", "Chọn loại ảnh: chụp thường hay kính soi da")
                HorizontalDivider()
                StepLine("02", "Kiểm tra ảnh trước khi gửi")
                HorizontalDivider()
                StepLine("03", "Xem top-3, độ tin cậy và bản đồ Grad-CAM")
            }
        }
        Text(
            "Công cụ nghiên cứu · không thay thế đánh giá của bác sĩ.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }
}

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
    bottomContentPadding: Dp = 0.dp,
) {
    var showTips by remember { mutableStateOf(false) }
    val uploadOnly = mode == AnalysisMode.Dermoscopy
    val takePhoto = if (uploadOnly) null else onTakePhoto
    ScreenColumn(bottomContentPadding) {
        Text(if (image == null) (if (uploadOnly) "Tải ảnh kính soi da" else "Thêm ảnh vùng da") else "Kiểm tra lại ảnh",
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            if (image == null && uploadOnly) "Chọn ảnh đã chụp qua kính soi da từ thư viện. Điện thoại thường không chụp được ảnh soi da nên chế độ này chỉ cho tải ảnh lên."
            else if (image == null) "Chụp gần một vùng da, giữ máy ổn định và dùng ánh sáng đều."
            else "Đảm bảo vùng cần xem nằm rõ trong khung trước khi gửi.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ModePicker(mode = mode, enabled = !isAnalyzing && !isPreparingImage, onModeChange = onModeChange)

        Crossfade(targetState = image != null, animationSpec = tween(220), label = "Trạng thái ảnh") { hasImage ->
            if (hasImage && image != null) {
                SelectedImageCard(
                    image = image,
                    enabled = !isAnalyzing && !isPreparingImage,
                    onPickImage = onPickImage,
                    onTakePhoto = takePhoto,
                    onRotateImage = onRotateImage,
                    onCropImage = onCropImage,
                    onClearImage = onClearImage,
                )
            } else {
                EmptyImagePicker(
                    isPreparing = isPreparingImage,
                    onPickImage = onPickImage,
                    onTakePhoto = takePhoto,
                    enabled = !isAnalyzing,
                    uploadOnly = uploadOnly,
                )
            }
        }

        if (onPickImage == null && onTakePhoto == null) {
            NoticeCard("Bộ chọn ảnh chưa được kết nối trên thiết bị này.")
        }
        if (image == null) ImageTips(showTips) { showTips = !showTips }
        if (isPreparingImage) AnalysisStepper(vn.edu.uit.skindisease.presentation.LoadingStage.Preprocessing)
        imageError?.let { ErrorNotice(it) }

        AnimatedVisibility(visible = image != null, enter = fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 8 }) {
            Column(verticalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
                Card(
                    onClick = { onConsentChanged(!consentAcknowledged) },
                    enabled = !isAnalyzing && !isPreparingImage,
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Row(Modifier.fillMaxWidth().padding(SkinSpacing.Md), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = consentAcknowledged,
                            onCheckedChange = null,
                            enabled = !isAnalyzing && !isPreparingImage,
                        )
                        Spacer(Modifier.width(SkinSpacing.Sm))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SkinSpacing.Xs)) {
                            Text("Cho phép gửi ảnh này", fontWeight = FontWeight.SemiBold)
                            Text(
                                "Ảnh chỉ được gửi khi bạn bấm Phân tích. Kết quả phục vụ nghiên cứu, không thay thế bác sĩ.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                AnimatedPrimaryButton(
                    onClick = onAnalyze,
                    enabled = consentAcknowledged && !isAnalyzing && !isPreparingImage,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        Spacer(Modifier.width(SkinSpacing.Md))
                    } else {
                        Icon(Icons.Rounded.Analytics, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
                        Spacer(Modifier.width(SkinSpacing.Sm))
                    }
                    Text(
                        when {
                            isAnalyzing -> "Đang phân tích…"
                            !consentAcknowledged -> "Xác nhận đồng ý để tiếp tục"
                            else -> "Phân tích ảnh"
                        },
                    )
                }
            }
        }

        if (image != null) ImageTips(showTips) { showTips = !showTips }

        if (isAnalyzing && resultUiState is ResultUiState.Loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            AnalysisStepper(resultUiState.stage)
            OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Hủy yêu cầu") }
        }
        if (resultUiState is ResultUiState.Error) AnalysisErrorCard(
            resultUiState.kind, resultUiState.message, onAnalyze)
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
    Column(verticalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
        Card(
            onClick = { onPickImage?.invoke() },
            enabled = enabled && onPickImage != null && !isPreparing,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Box(Modifier.fillMaxWidth().height(190.dp).padding(SkinSpacing.Md), contentAlignment = Alignment.Center) {
                DashedUploadFrame(Modifier.fillMaxSize())
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
                    if (isPreparing) {
                        CircularProgressIndicator(Modifier.size(36.dp), strokeWidth = 3.dp)
                        Text("Đang chuẩn bị ảnh…", fontWeight = FontWeight.SemiBold)
                    } else {
                        SkinIconBadge(
                            icon = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            size = 58.dp,
                            iconSize = SkinIconSize.Large,
                        )
                        Text(if (uploadOnly) "Chạm để tải ảnh soi da lên" else "Chạm để chọn ảnh", fontWeight = FontWeight.SemiBold)
                        Text("JPG · PNG · WebP", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
            OutlinedButton(
                onClick = { onPickImage?.invoke() },
                enabled = enabled && onPickImage != null && !isPreparing,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
                Spacer(Modifier.width(SkinSpacing.Sm))
                Text(if (uploadOnly) "Chọn ảnh từ thư viện" else "Thư viện")
            }
            if (!uploadOnly) OutlinedButton(
                onClick = { onTakePhoto?.invoke() },
                enabled = enabled && onTakePhoto != null && !isPreparing,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
                Spacer(Modifier.width(SkinSpacing.Sm))
                Text("Chụp ảnh")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
            if (uploadOnly) {
                QualityHint("Ảnh soi da", Modifier.weight(1f))
                QualityHint("Tổn thương ở giữa", Modifier.weight(1f))
                QualityHint("Rõ nét", Modifier.weight(1f))
            } else {
                QualityHint("Cận cảnh", Modifier.weight(1f))
                QualityHint("Đủ sáng", Modifier.weight(1f))
                QualityHint("Rõ nét", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SelectedImageCard(
    image: SelectedImage,
    enabled: Boolean,
    onPickImage: (() -> Unit)?,
    onTakePhoto: (() -> Unit)?,
    onRotateImage: (() -> Unit)?,
    onCropImage: (() -> Unit)?,
    onClearImage: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
        Box(Modifier.fillMaxWidth()) {
            ImagePreview(image, 260)
            Surface(
                modifier = Modifier.align(Alignment.TopEnd).padding(SkinSpacing.Sm),
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.62f),
            ) {
                IconButton(onClick = onClearImage, enabled = enabled, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Bỏ ảnh", tint = Color.White)
                }
            }
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                color = Ink.copy(alpha = 0.92f),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    PreviewAction(Icons.Rounded.PhotoLibrary, "Đổi", enabled && onPickImage != null) { onPickImage?.invoke() }
                    if (onTakePhoto != null) PreviewAction(Icons.Rounded.PhotoCamera, "Chụp lại", enabled) { onTakePhoto() }
                    PreviewAction(Icons.AutoMirrored.Rounded.RotateRight, "Xoay", enabled && onRotateImage != null) { onRotateImage?.invoke() }
                    PreviewAction(Icons.Rounded.Crop, "Cắt", enabled && onCropImage != null) { onCropImage?.invoke() }
                }
            }
        }
        Text(
            image.filename,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            "Kiểm tra vùng da cần phân tích trước khi gửi.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
            Icon(icon, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

@Composable
private fun QualityHint(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = SkinSpacing.Sm, vertical = 6.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun ResultScreen(
    result: PredictResponse,
    onNewAnalysis: () -> Unit,
    onSave: () -> Unit,
    onShare: ((String) -> Unit)?,
) {
    var showScore by remember(result.requestId) { mutableStateOf(false) }
    LaunchedEffect(result.requestId) { delay(100); showScore = true }
    val animatedScore by animateFloatAsState(
        if (showScore) result.modelConfidence.toFloat().coerceIn(0f, 1f) else 0f,
        animationSpec = tween(850), label = "Điểm mô hình")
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
        ResultSummaryCard(result = result, score = animatedScore)
        result.recommendation?.let { RecommendationCard(it) }
        ResearchResultNotice()

        SectionHeading("3 nhóm gần nhất")
        Text(
            if (result.confidenceKind == "temperature_scaled")
                "Điểm đã hiệu chỉnh trên tập validation để giảm tự tin quá mức. Đây vẫn không phải xác suất mắc bệnh."
            else
                "Độ tin cậy của mô hình cho từng nhóm (ngưỡng ${thresholdText(result.confidenceThreshold)}), không phải xác suất mắc bệnh.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PredictionRankingCard(result.topPredictions.take(3))

        SectionHeading("Vùng ảnh ảnh hưởng đến kết quả")
        Text(
            if (original != null && heatmap != null) "Kéo thanh để so sánh vùng ảnh đã phân tích với bản đồ $method."
            else "Bản đồ $method trên vùng ảnh đã phân tích.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        GradCamComparison(
            original = original,
            heatmap = heatmap,
            revealFraction = comparisonPosition,
            method = method,
        )
        if (original != null && heatmap != null) {
            Slider(
                value = comparisonPosition,
                onValueChange = { comparisonPosition = it },
                valueRange = 0.05f..0.95f,
            )
        }
        Text(
            "Bản đồ mô tả phản ứng của mô hình. Ranh giới tổn thương cần được đánh giá riêng.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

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

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onSave, modifier = Modifier.weight(1f).height(50.dp)) {
                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
                Spacer(Modifier.width(SkinSpacing.Sm))
                Text("Lưu kết quả")
            }
            OutlinedButton(onClick = {
                onShare?.invoke("Kết quả nghiên cứu Derma (${modeTitle(result.mode)}): ${result.predictedGroup.displayNameVi} " +
                    "(${formatPercent(result.modelConfidence)} độ tin cậy" +
                    (if (result.confidenceKind == "temperature_scaled") " đã hiệu chỉnh" else "") +
                    "). Không phải xác suất mắc bệnh hay chẩn đoán y khoa.")
            }, enabled = onShare != null, modifier = Modifier.weight(1f).height(50.dp)) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
                Spacer(Modifier.width(SkinSpacing.Sm))
                Text("Chia sẻ")
            }
        }
        AnimatedPrimaryButton(onClick = onNewAnalysis, modifier = Modifier.fillMaxWidth().height(54.dp)) {
            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(SkinIconSize.Small))
            Spacer(Modifier.width(SkinSpacing.Sm))
            Text("Phân tích ảnh khác")
        }
    }
}

@Composable
private fun ResultSummaryCard(result: PredictResponse, score: Float) {
    val containerColor = if (result.lowConfidence) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val contentColor = if (result.lowConfidence) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }
    val accentColor = if (result.lowConfidence) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor, contentColor = contentColor),
    ) {
        Column(Modifier.fillMaxWidth().padding(SkinSpacing.Xl), verticalArrangement = Arrangement.spacedBy(SkinSpacing.Md)) {
            Text(
                modeTitle(result.mode) + " · " + (result.model.dataset.ifBlank { result.model.name }),
                style = MaterialTheme.typography.labelMedium,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
                Icon(
                    if (result.lowConfidence) Icons.Rounded.WarningAmber else Icons.Rounded.Analytics,
                    contentDescription = null,
                    tint = accentColor,
                )
                Text(
                    if (result.lowConfidence) "CHƯA CHẮC CHẮN, NÊN ĐI KHÁM" else "NHÓM ĐƯỢC XẾP CAO NHẤT",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                )
            }
            Text(
                result.predictedGroup.displayNameVi,
                style = MaterialTheme.typography.headlineMedium,
            )
            if (result.lowConfidence) {
                Text(
                    "Nhóm cao nhất chỉ đạt độ tin cậy dưới ngưỡng ${thresholdText(result.confidenceThreshold)}.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Độ tin cậy",
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Text(formatPercent(score.toDouble()), fontSize = 34.sp, fontWeight = FontWeight.Bold)
                }
                Surface(shape = RoundedCornerShape(50), color = accentColor.copy(alpha = 0.14f)) {
                    Text(
                        if (result.lowConfidence) "Cần thận trọng" else "Tham khảo",
                        modifier = Modifier.padding(horizontal = SkinSpacing.Md, vertical = SkinSpacing.Sm),
                        style = MaterialTheme.typography.labelMedium,
                        color = contentColor,
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(8.dp).background(accentColor.copy(alpha = 0.18f), RoundedCornerShape(4.dp))) {
                Box(Modifier.fillMaxWidth(score).height(8.dp).background(accentColor, RoundedCornerShape(4.dp)))
            }
        }
    }
}

@Composable
private fun ResearchResultNotice() {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(SkinSpacing.Lg),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md),
        ) {
            Icon(
                Icons.Rounded.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                "Tên nhóm có thể bao gồm nhiều tình trạng. Kết quả không xác nhận bệnh cụ thể và không thay thế bác sĩ da liễu.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PredictionRankingCard(predictions: List<vn.edu.uit.skindisease.model.PredictionItem>) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.fillMaxWidth().padding(SkinSpacing.Lg)) {
            predictions.forEachIndexed { index, prediction ->
                val animatedProbability by animateFloatAsState(
                    targetValue = prediction.probability.toFloat().coerceIn(0f, 1f),
                    animationSpec = tween(650),
                    label = "Điểm nhóm ${index + 1}",
                )
                Row(
                    Modifier.fillMaxWidth().padding(vertical = SkinSpacing.Sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Md),
                ) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = CircleShape,
                        color = if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = if (index == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("${index + 1}", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth()) {
                            Text(prediction.displayNameVi, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.width(SkinSpacing.Sm))
                            Text(formatPercent(prediction.probability), fontWeight = FontWeight.SemiBold)
                        }
                        if (prediction.malignant) {
                            val strong = prediction.probability >= MALIGNANT_ALERT_MIN
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (strong) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            ) {
                                Text(
                                    "Nhóm ác tính / tiền ung thư",
                                    modifier = Modifier.padding(horizontal = SkinSpacing.Sm, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (strong) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(6.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(3.dp))) {
                            Box(Modifier.fillMaxWidth(animatedProbability).height(6.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp)))
                        }
                    }
                }
                if (index != predictions.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun GradCamComparison(
    original: ImageBitmap?,
    heatmap: ImageBitmap?,
    revealFraction: Float,
    method: String,
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().aspectRatio(1f).clip(MaterialTheme.shapes.large),
            contentAlignment = Alignment.Center,
        ) {
            val comparisonWidth = maxWidth
            when {
                original != null && heatmap != null -> {
                    Image(original, "Ảnh gốc đã gửi", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    Image(
                        heatmap, method, Modifier.fillMaxSize().drawWithContent {
                            clipRect(right = size.width * revealFraction) { this@drawWithContent.drawContent() }
                        }, contentScale = ContentScale.FillBounds,
                    )
                    Box(
                        Modifier.align(Alignment.CenterStart).offset(x = comparisonWidth * revealFraction - 1.dp).width(2.dp).fillMaxHeight()
                            .background(Color.White),
                    )
                    Surface(
                        modifier = Modifier.align(Alignment.CenterStart).offset(x = comparisonWidth * revealFraction - 18.dp).size(36.dp),
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 3.dp,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Compare,
                                contentDescription = "Vị trí so sánh",
                                modifier = Modifier.size(SkinIconSize.Small),
                                tint = Ink,
                            )
                        }
                    }
                    ComparisonLabel(method, Alignment.TopStart)
                    ComparisonLabel("Vùng đầu vào", Alignment.TopEnd)
                }
                original != null -> Image(original, "Ảnh gốc đã gửi", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                heatmap != null -> Image(heatmap, method, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                else -> EmptyState(
                    Icons.Rounded.ImageNotSupported,
                    "Không hiển thị được ảnh",
                    "Kết quả vẫn còn đầy đủ phần xếp hạng và thông tin mô hình.",
                )
            }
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
    bottomContentPadding: Dp = 0.dp,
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

    val systemBottomPadding = rootSystemBottomPadding(bottomContentPadding)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = SkinSpacing.Screen,
            top = SkinSpacing.Screen,
            end = SkinSpacing.Screen,
            bottom = SkinSpacing.Xl + bottomContentPadding + systemBottomPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { SectionHeading("Lịch sử phân tích") }
        item {
            Text(
                "Các bản tóm tắt chỉ được lưu trên thiết bị. Ảnh gốc không nằm trong lịch sử.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Lưu kết quả mới", fontWeight = FontWeight.SemiBold)
                        Text(
                            if (enabled) "Đang bật trên thiết bị này" else "Kết quả mới sẽ không được lưu",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                }
                Switch(checked = enabled, onCheckedChange = onEnabledChange)
            }
            }
        }
        if (entries.isEmpty()) {
            item {
                EmptyState(
                    Icons.Rounded.History,
                    "Chưa có kết quả",
                    "Sau lần phân tích đầu tiên, bản tóm tắt sẽ xuất hiện tại đây.",
                )
            }
        } else {
            if (showSearch) {
                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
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
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, top = 14.dp, end = 8.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Sm),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(entry.groupName, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    formatLocalDateTime(entry.createdAtMillis).substringAfter(' ', missingDelimiterValue = ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "${modeTitle(entry.mode)} · ${formatPercent(entry.confidence)}" +
                        (if (entry.lowConfidence) " · chưa chắc chắn" else ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    entry.modelName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Xóa ${entry.groupName}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = "Xem chi tiết",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun AboutScreen(
    appVersion: String,
    onTerms: () -> Unit,
    onPrivacy: () -> Unit,
    bottomContentPadding: Dp = 0.dp,
) {
    ScreenColumn(bottomContentPadding) {
        Text("Công cụ để hiểu mô hình,\nkhông để tự chẩn đoán.",
            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("DERMA  /  RESEARCH", style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Phạm vi nghiên cứu", fontWeight = FontWeight.Bold)
                Text("Ứng dụng minh họa một mô hình phân loại ảnh. Tên nhóm có thể gộp nhiều bệnh khác nhau. Mô hình chưa nhận biết được da bình thường hay mọi bệnh da.")
                HorizontalDivider()
                Text("Bản đồ giải thích giúp quan sát phản ứng của mô hình trên ảnh.")
            }
        }
        SectionHeading("Ảnh và quyền riêng tư")
        Card(shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ảnh chỉ được gửi đến API khi bạn bấm Phân tích. API mặc định của dự án xử lý ảnh trong bộ nhớ, không ghi ảnh vào thư mục kết quả; máy chủ khác có thể có chính sách riêng.")
                Text("Lịch sử trong app chỉ chứa thông tin tóm tắt, có thể tắt hoặc xóa. Khi dùng địa chỉ HTTP trên mạng nội bộ, dữ liệu không được mã hóa trên đường truyền.", style = MaterialTheme.typography.bodySmall)
            }
        }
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
    bottomContentPadding: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val systemBottomPadding = rootSystemBottomPadding(bottomContentPadding)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = SkinSpacing.Screen,
                top = SkinSpacing.Screen,
                end = SkinSpacing.Screen,
                bottom = SkinSpacing.Screen + bottomContentPadding + systemBottomPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content,
    )
}

@Composable
private fun rootSystemBottomPadding(bottomContentPadding: Dp): Dp =
    if (bottomContentPadding > 0.dp) {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    } else {
        0.dp
    }

@Composable
private fun SectionHeading(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun StepLine(number: String, title: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(number, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text(title, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ImagePreview(image: SelectedImage?, heightDp: Int) {
    val decoded by produceState<Pair<Boolean, ImageBitmap?>>(initialValue = false to null, key1 = image?.bytes) {
        val bitmap = withContext(Dispatchers.Default) {
            image?.bytes?.let { runCatching { it.decodeToImageBitmap() }.getOrNull() }
        }
        value = true to bitmap
    }
    val readyBitmap = decoded.second
    if (readyBitmap == null) {
        Box(
            Modifier.fillMaxWidth().height(heightDp.dp).background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium),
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
        Card(shape = MaterialTheme.shapes.medium) {
            Image(readyBitmap, "Ảnh đã chọn để gửi tới máy chủ", Modifier.fillMaxWidth().height(heightDp.dp), contentScale = ContentScale.Fit)
        }
    }
}

@Composable
private fun NoticeCard(message: String) {
    Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Text(message, Modifier.fillMaxWidth().padding(16.dp), style = MaterialTheme.typography.bodyMedium)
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

private const val MALIGNANT_ALERT_MIN = 0.15

private fun thresholdText(t: Double): String = "${kotlin.math.round(t * 100).toInt()}%"

internal fun modeTitle(mode: String): String = AnalysisMode.fromApi(mode).label

@Composable
private fun ModePicker(mode: AnalysisMode, enabled: Boolean, onModeChange: (AnalysisMode) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SkinSpacing.Sm)) {
        AnalysisMode.entries.forEach { option ->
            val selected = option == mode
            Card(
                onClick = { onModeChange(option) },
                enabled = enabled,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(
                    if (selected) 2.dp else 1.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Column(Modifier.fillMaxWidth().padding(SkinSpacing.Md), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SkinIconBadge(
                        if (option == AnalysisMode.Clinical) Icons.Rounded.PhotoCamera else Icons.Rounded.Search,
                        contentDescription = null, size = 34.dp, iconSize = 18.dp,
                    )
                    Text(option.label, fontWeight = FontWeight.Bold)
                    Text(
                        if (option == AnalysisMode.Clinical) "Chụp hoặc chọn ảnh" else "Chỉ tải ảnh lên",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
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
