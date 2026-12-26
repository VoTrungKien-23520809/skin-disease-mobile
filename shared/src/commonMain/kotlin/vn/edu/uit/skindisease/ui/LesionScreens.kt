package vn.edu.uit.skindisease.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ImageNotSupported
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import vn.edu.uit.skindisease.domain.usecase.MaxLesionNameLength
import vn.edu.uit.skindisease.domain.usecase.MaxLesionNoteLength
import vn.edu.uit.skindisease.model.Lesion
import vn.edu.uit.skindisease.model.LesionRecord
import vn.edu.uit.skindisease.storage.formatLocalDateTime

@Composable
fun LesionsScreen(lesions: List<Lesion>, readPhoto: (String) -> ByteArray?, onOpen: (Lesion) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(SkinSpacing.Screen),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Lưu nhiều ảnh của cùng một tổn thương để xem lại theo thời gian và đưa cho bác sĩ. Ảnh chỉ nằm trên máy này.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (lesions.isEmpty()) item {
            EmptyState(Icons.Rounded.Timeline, "Chưa theo dõi tổn thương nào",
                "Sau khi phân tích ảnh, chọn “Thêm vào theo dõi” ở màn hình kết quả.")
        }
        items(lesions, key = { it.id }) { lesion ->
            Column(Modifier.clickable { onOpen(lesion) }) {
                Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    LesionPhoto(lesion.records.lastOrNull()?.photoId, readPhoto, null, Modifier.size(72.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(lesion.name, style = MaterialTheme.typography.titleMedium, maxLines = 2,
                            overflow = TextOverflow.Ellipsis)
                        Text("${lesion.records.size} ảnh" + (lesion.records.lastOrNull()?.let {
                            " · gần nhất ${dateOf(it)}" } ?: ""), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Rounded.ChevronRight, null)
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun LesionDetailScreen(
    lesion: Lesion,
    readPhoto: (String) -> ByteArray?,
    exporting: Boolean,
    onSavePdf: (() -> Unit)?,
    onSharePdf: (() -> Unit)?,
    onDeleteRecord: (LesionRecord) -> Unit,
    onDeleteLesion: () -> Unit,
) {
    var deleteAll by remember { mutableStateOf(false) }
    var deleteOne by remember { mutableStateOf<LesionRecord?>(null) }
    if (deleteAll) ConfirmDelete("Xóa tổn thương này?",
        "Tất cả ảnh và kết quả của “${lesion.name}” sẽ bị xóa khỏi máy và không khôi phục được.",
        { deleteAll = false }) { deleteAll = false; onDeleteLesion() }
    deleteOne?.let { record ->
        ConfirmDelete("Xóa lần chụp này?", "Ảnh và kết quả ngày ${dateOf(record)} sẽ bị xóa khỏi máy và không khôi phục được.",
            { deleteOne = null }) { deleteOne = null; onDeleteRecord(record) }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(SkinSpacing.Screen),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text(lesion.name, style = MaterialTheme.typography.headlineSmall)
            Text("${lesion.records.size} ảnh từ ${formatLocalDateTime(lesion.createdAtMillis).substringBefore(' ')}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (lesion.records.size > 1) item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("So sánh ảnh đầu và ảnh mới nhất", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(lesion.records.first(), lesion.records.last()).forEach {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LesionPhoto(it.photoId, readPhoto, "Ảnh ngày ${dateOf(it)}", Modifier.fillMaxWidth().aspectRatio(1f))
                            Text(dateOf(it), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Text("App không đo kích thước. Hai ảnh có thể khác khoảng cách và ánh sáng, nên hãy để bác sĩ đánh giá thay đổi.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (onSavePdf != null && onSharePdf != null) item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnimatedPrimaryButton(onClick = onSavePdf, enabled = !exporting, modifier = Modifier.weight(1f).height(50.dp)) {
                    Icon(Icons.Rounded.Download, null, Modifier.size(SkinIconSize.Small))
                    Spacer(Modifier.width(SkinSpacing.Sm))
                    Text(if (exporting) "Đang tạo…" else "Lưu PDF")
                }
                OutlinedButton(onClick = onSharePdf, enabled = !exporting, modifier = Modifier.weight(1f).height(50.dp),
                    shape = MaterialTheme.shapes.small) {
                    Icon(Icons.Rounded.Share, null, Modifier.size(SkinIconSize.Small))
                    Spacer(Modifier.width(SkinSpacing.Sm))
                    Text("Chia sẻ PDF")
                }
            }
        }
        item { Text("Các lần chụp", style = MaterialTheme.typography.titleMedium) }
        items(lesion.records.asReversed(), key = { it.id }) { RecordRow(it, readPhoto) { deleteOne = it } }
        item {
            TextButton(onClick = { deleteAll = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.DeleteOutline, null, Modifier.size(SkinIconSize.Small))
                Spacer(Modifier.width(SkinSpacing.Sm))
                Text("Xóa tổn thương này")
            }
        }
    }
}

@Composable
private fun RecordRow(record: LesionRecord, readPhoto: (String) -> ByteArray?, onDelete: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LesionPhoto(record.photoId, readPhoto, "Ảnh ngày ${dateOf(record)}", Modifier.size(104.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(formatLocalDateTime(record.createdAtMillis), fontWeight = FontWeight.SemiBold)
                Text(modeTitle(record.mode), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                record.topThree.forEach {
                    Text("${it.name} · ${formatPercent(it.probability)}", style = MaterialTheme.typography.bodySmall,
                        color = if (it.alert) MaterialTheme.colorScheme.error else LocalContentColor.current)
                }
                record.alertTitle?.let {
                    Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                }
                if (record.note.isNotBlank()) Text("Ghi chú: ${record.note}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, "Xóa lần chụp ${dateOf(record)}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        HorizontalDivider()
    }
}

/** The user names what is kept: nothing is stored until this dialog is confirmed. */
@Composable
fun AddToLesionDialog(lesions: List<Lesion>, onDismiss: () -> Unit, onSave: (lesionId: String?, name: String, note: String) -> Unit) {
    var selected by rememberSaveable { mutableStateOf(lesions.firstOrNull()?.id) }
    var name by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm vào theo dõi") },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Ảnh và kết quả này sẽ được lưu trên máy. Bạn có thể xóa bất cứ lúc nào.",
                    style = MaterialTheme.typography.bodySmall)
                if (lesions.isNotEmpty()) Column(Modifier.selectableGroup()) {
                    lesions.forEach { LesionOption(it.name, selected == it.id) { selected = it.id } }
                    LesionOption("Tổn thương mới", selected == null) { selected = null }
                }
                if (selected == null) OutlinedTextField(name, { name = it.take(MaxLesionNameLength) },
                    label = { Text("Tên, ví dụ: Nốt ở cẳng tay trái") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(note, { note = it.take(MaxLesionNoteLength) },
                    label = { Text("Ghi chú: kích thước, ngứa, đau…") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { TextButton(onClick = { onSave(selected, name, note) }) { Text("Lưu") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } },
    )
}

@Composable
private fun LesionOption(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected, role = Role.RadioButton, onClick = onSelect),
        verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected, onClick = null)
        Spacer(Modifier.width(SkinSpacing.Sm))
        Text(label, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ConfirmDelete(title: String, message: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Xóa") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Giữ lại") } },
    )
}

@Composable
private fun LesionPhoto(photoId: String?, readPhoto: (String) -> ByteArray?, description: String?, modifier: Modifier) {
    val photo by produceState<Pair<Boolean, ImageBitmap?>>(false to null, photoId) {
        value = true to withContext(Dispatchers.Default) {
            photoId?.let { id -> runCatching { readPhoto(id)?.decodeToImageBitmap() }.getOrNull() }
        }
    }
    Box(modifier.clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center) {
        val bitmap = photo.second
        if (bitmap != null) Image(bitmap, description, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else if (photo.first) Icon(Icons.Rounded.ImageNotSupported, "Không mở được ảnh")
    }
}

private fun dateOf(record: LesionRecord) = formatLocalDateTime(record.createdAtMillis).substringBefore(' ')
