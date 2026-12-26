package vn.edu.uit.skindisease.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import skindiseasemobile.shared.generated.resources.Res
import skindiseasemobile.shared.generated.resources.derma_phone
import vn.edu.uit.skindisease.model.HistoryEntry
import vn.edu.uit.skindisease.storage.formatLocalDateTime

@Composable
fun HomeScreen(
    scrollState: ScrollState,
    onCamera: () -> Unit, onGallery: () -> Unit, onDermoscopy: () -> Unit,
    onHistory: () -> Unit, onCatalog: () -> Unit, recent: HistoryEntry?,
    onRecent: (HistoryEntry) -> Unit,
    onLesions: (() -> Unit)?,
    onResume: (() -> Unit)?,
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val artHeight = (maxHeight * .34f).coerceIn(140.dp, 255.dp)
        Column(Modifier.fillMaxSize().verticalScroll(scrollState).padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Phân tích da", Modifier.fillMaxWidth().padding(top = 12.dp), fontSize = 34.sp,
                letterSpacing = (-1).sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold)
            Image(painterResource(Res.drawable.derma_phone), null,
                Modifier.fillMaxWidth().height(artHeight).padding(vertical = 10.dp))
            Button(onClick = onCamera, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(54.dp)) {
                Icon(Icons.Outlined.PhotoCamera, null)
                Spacer(Modifier.width(10.dp))
                Text("Chụp ảnh", style = MaterialTheme.typography.titleMedium)
            }
            TextButton(onClick = onGallery, modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp)) {
                Icon(Icons.Outlined.PhotoLibrary, null, Modifier.size(21.dp))
                Spacer(Modifier.width(10.dp))
                Text("Chọn từ thư viện", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            }
            HorizontalDivider()
            HomeLink(Icons.Outlined.Biotech, "Ảnh kính soi da", onDermoscopy)
            HorizontalDivider()
            if (onResume != null) HomeLink(Icons.Outlined.Crop, "Tiếp tục xem ảnh đã chọn", onResume)
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Gần đây", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onHistory) { Text("Xem tất cả") }
            }
            if (recent != null) {
                HomeLink(Icons.Outlined.History, modeTitle(recent.mode), { onRecent(recent) },
                    formatLocalDateTime(recent.createdAtMillis).substringBefore(' '))
            } else {
                Text("Chưa có kết quả được lưu.", Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
            HorizontalDivider()
            if (onLesions != null) {
                HomeLink(Icons.Outlined.Timeline, "Theo dõi tổn thương", onLesions)
                HorizontalDivider()
            }
            HomeLink(Icons.AutoMirrored.Outlined.MenuBook, "Danh mục bệnh", onCatalog)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun HomeLink(icon: ImageVector, title: String, onClick: () -> Unit, detail: String? = null) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 56.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, null, Modifier.size(23.dp))
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        if (detail == null) Icon(Icons.Outlined.ChevronRight, null)
        else Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
