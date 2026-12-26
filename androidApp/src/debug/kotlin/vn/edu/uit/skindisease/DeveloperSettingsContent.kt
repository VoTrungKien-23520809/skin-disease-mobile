package vn.edu.uit.skindisease

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import vn.edu.uit.skindisease.presentation.SkinAppViewModel
import vn.edu.uit.skindisease.ui.ScreenColumn

internal const val developerToolsAvailable = true

/** This screen exists only in the Android debug source set. */
@Composable
internal fun DeveloperSettingsContent(viewModel: SkinAppViewModel) {
    val state by viewModel.uiState.collectAsState()
    ScreenColumn {
        Text("Chỉ dùng khi phát triển và kiểm thử.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Kết nối máy chủ", style = MaterialTheme.typography.titleMedium)
                Text("Đang dùng: ${viewModel.serverUrl}", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = state.serverDraft, onValueChange = viewModel::setServerDraft,
                    label = { Text("Địa chỉ API") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                )
                OutlinedTextField(
                    value = state.accessKeyDraft, onValueChange = viewModel::setAccessKeyDraft,
                    label = { Text("Mã truy cập (bỏ trống nếu chạy nội bộ)") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = viewModel::saveServer, modifier = Modifier.weight(1f)) { Text("Lưu") }
                    OutlinedButton(onClick = viewModel::resetServer, modifier = Modifier.weight(1f)) { Text("Mặc định") }
                }
                OutlinedButton(onClick = viewModel::checkConnection,
                    enabled = !state.checkingServer, modifier = Modifier.fillMaxWidth()) {
                    Text(if (state.checkingServer) "Đang kiểm tra…" else "Kiểm tra kết nối")
                }
                state.connectionMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                state.settingsError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}
