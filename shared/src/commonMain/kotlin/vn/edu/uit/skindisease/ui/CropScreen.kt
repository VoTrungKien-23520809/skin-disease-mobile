package vn.edu.uit.skindisease.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import vn.edu.uit.skindisease.model.CropHandle
import vn.edu.uit.skindisease.model.CropRect
import vn.edu.uit.skindisease.model.SelectedImage

private const val MinCropPixels = 160f

@Composable
fun CropScreen(image: SelectedImage?, isBusy: Boolean, onCrop: (CropRect) -> Unit, onCancel: () -> Unit) {
    val bitmap by produceState<ImageBitmap?>(null, image?.bytes) {
        value = withContext(Dispatchers.Default) {
            image?.bytes?.let { runCatching { it.decodeToImageBitmap() }.getOrNull() }
        }
    }
    var crop by remember(image?.bytes) { mutableStateOf(CropRect.Default) }
    val ready = bitmap
    Column(Modifier.fillMaxSize().padding(horizontal = SkinSpacing.Screen, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Kéo góc hoặc cạnh để chọn vùng da. Kéo bên trong khung để di chuyển. Nên để khung gần vuông vì mô hình chỉ xem phần vuông ở giữa.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        // Side padding keeps the handles clear of Android's edge back gesture.
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center) {
            if (ready == null) Text("Đang hiển thị ảnh…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            else {
                val scale = minOf(maxWidth.value / ready.width, maxHeight.value / ready.height)
                Box(Modifier.size((ready.width * scale).dp, (ready.height * scale).dp)) {
                    Image(ready, "Ảnh cần cắt", Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                    CropOverlay(crop, !isBusy, minOf(1f, MinCropPixels / ready.width),
                        minOf(1f, MinCropPixels / ready.height)) { crop = it }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = { crop = CropRect.Full }, enabled = ready != null && !isBusy) { Text("Toàn ảnh") }
            TextButton(onClick = { ready?.let { crop = CropRect.centerSquare(it.width, it.height) } },
                enabled = ready != null && !isBusy) { Text("Vuông ở giữa") }
        }
        AnimatedPrimaryButton(onClick = { onCrop(crop) }, enabled = ready != null && !isBusy,
            modifier = Modifier.fillMaxWidth().height(54.dp)) {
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
private fun CropOverlay(crop: CropRect, enabled: Boolean, minWidth: Float, minHeight: Float, onChange: (CropRect) -> Unit) {
    val current by androidx.compose.runtime.rememberUpdatedState(crop)
    val change by androidx.compose.runtime.rememberUpdatedState(onChange)
    val accent = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxSize().semantics { contentDescription = "Khung cắt ảnh" }
        .pointerInput(enabled, minWidth, minHeight) {
            if (!enabled) return@pointerInput
            var handle: CropHandle? = null
            // Track the unclamped finger position so the frame stays under the finger at the image border.
            var start = CropRect.Full
            var total = Offset.Zero
            detectDragGestures(
                onDragStart = { point ->
                    start = current
                    total = Offset.Zero
                    handle = hitTest(start, point, Size(size.width.toFloat(), size.height.toFloat()), 32.dp.toPx())
                },
                onDragEnd = { handle = null },
                onDragCancel = { handle = null },
            ) { event, amount ->
                handle?.let {
                    event.consume()
                    total += amount
                    change(start.drag(it, total.x / size.width, total.y / size.height, minWidth, minHeight))
                }
            }
        }) {
        val topLeft = Offset(crop.left * size.width, crop.top * size.height)
        val area = Size(crop.width * size.width, crop.height * size.height)
        val end = Offset(topLeft.x + area.width, topLeft.y + area.height)
        val shade = Color.Black.copy(alpha = .58f)
        drawRect(shade, size = Size(size.width, topLeft.y))
        drawRect(shade, Offset(0f, end.y), Size(size.width, size.height - end.y))
        drawRect(shade, Offset(0f, topLeft.y), Size(topLeft.x, area.height))
        drawRect(shade, Offset(end.x, topLeft.y), Size(size.width - end.x, area.height))
        val guide = Color.White.copy(alpha = .4f)
        for (i in 1..2) {
            val x = topLeft.x + area.width * i / 3
            val y = topLeft.y + area.height * i / 3
            drawLine(guide, Offset(x, topLeft.y), Offset(x, end.y), 1.dp.toPx())
            drawLine(guide, Offset(topLeft.x, y), Offset(end.x, y), 1.dp.toPx())
        }
        drawRect(Color.White, topLeft, area, style = Stroke(1.5.dp.toPx()))
        val arm = minOf(22.dp.toPx(), area.width / 3, area.height / 3)
        val thick = 4.dp.toPx()
        for (x in listOf(topLeft.x to 1f, end.x to -1f)) for (y in listOf(topLeft.y to 1f, end.y to -1f)) {
            val corner = Offset(x.first, y.first)
            drawLine(accent, corner, corner + Offset(arm * x.second, 0f), thick, StrokeCap.Round)
            drawLine(accent, corner, corner + Offset(0f, arm * y.second), thick, StrokeCap.Round)
        }
    }
}

/** Corners win over sides, sides win over moving; small frames keep a movable centre. */
internal fun hitTest(crop: CropRect, point: Offset, size: Size, reach: Float): CropHandle? {
    val left = crop.left * size.width
    val right = crop.right * size.width
    val top = crop.top * size.height
    val bottom = crop.bottom * size.height
    if (point.x < left - reach || point.x > right + reach || point.y < top - reach || point.y > bottom + reach) return null
    val reachX = minOf(reach, (right - left) / 3)
    val reachY = minOf(reach, (bottom - top) / 3)
    val nearLeft = point.x < left + reachX && abs(point.x - left) <= abs(point.x - right)
    val nearRight = !nearLeft && point.x > right - reachX
    val nearTop = point.y < top + reachY && abs(point.y - top) <= abs(point.y - bottom)
    val nearBottom = !nearTop && point.y > bottom - reachY
    return when {
        nearLeft && nearTop -> CropHandle.TopLeft
        nearRight && nearTop -> CropHandle.TopRight
        nearLeft && nearBottom -> CropHandle.BottomLeft
        nearRight && nearBottom -> CropHandle.BottomRight
        nearLeft -> CropHandle.Left
        nearRight -> CropHandle.Right
        nearTop -> CropHandle.Top
        nearBottom -> CropHandle.Bottom
        else -> CropHandle.Move
    }
}
