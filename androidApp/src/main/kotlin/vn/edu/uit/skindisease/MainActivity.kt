package vn.edu.uit.skindisease

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.FileProvider
import dagger.hilt.android.AndroidEntryPoint
import vn.edu.uit.skindisease.presentation.AndroidSkinAppViewModel
import vn.edu.uit.skindisease.presentation.AppScreen
import java.io.File

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: AndroidSkinAppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsState()
            BackHandler(enabled = state.screen != AppScreen.Home) {
                viewModel.goBack()
            }
            val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                uri?.let { viewModel.loadImage(it) }
            }
            val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
                val file = viewModel.pendingCameraFile
                if (saved && file != null) {
                    val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
                    viewModel.loadImage(uri, file)
                } else viewModel.cameraCancelled()
            }
            App(
                viewModel = viewModel,
                onPickImage = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onTakePhoto = {
                    try {
                        val directory = File(cacheDir, "captured").apply { mkdirs() }
                        val file = File.createTempFile("skin_", ".jpg", directory)
                        viewModel.setPendingCameraFile(file)
                        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
                        camera.launch(uri)
                    } catch (_: Exception) { viewModel.cameraError() }
                },
                onRotateImage = viewModel::rotateImage,
                onCropImage = viewModel::cropImage,
                onShareResult = { text ->
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    startActivity(Intent.createChooser(share, "Chia sẻ kết quả nghiên cứu"))
                },
                developerSettingsContent = { DeveloperSettingsContent(viewModel) },
                debugToolsEnabled = BuildConfig.DEBUG && developerToolsAvailable,
                appVersion = BuildConfig.VERSION_NAME,
            )
        }
    }
}
