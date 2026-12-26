package vn.edu.uit.skindisease

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import dagger.hilt.android.AndroidEntryPoint
import vn.edu.uit.skindisease.presentation.AndroidSkinAppViewModel
import vn.edu.uit.skindisease.presentation.AppScreen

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
            fun showImageReview() {
                if (viewModel.uiState.value.screen == AppScreen.Home) viewModel.navigate(AppScreen.Analyze)
            }
            val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                uri?.let {
                    showImageReview()
                    viewModel.loadImage(it)
                }
            }
            var cameraOpen by rememberSaveable { mutableStateOf(false) }
            val dark = cameraOpen || state.screen == AppScreen.Crop ||
                (state.screen == AppScreen.Analyze && state.selectedImage != null) || isSystemInDarkTheme()
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            val requestCamera = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                cameraOpen = granted
                if (!granted) {
                    showImageReview()
                    viewModel.setImageError("Chưa cấp quyền camera. Bạn vẫn có thể chọn ảnh từ thư viện.")
                }
            }
            val pickPhoto = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            App(
                viewModel = viewModel,
                onPickImage = pickPhoto,
                onTakePhoto = {
                    if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        cameraOpen = true
                    } else requestCamera.launch(Manifest.permission.CAMERA)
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
            if (cameraOpen) DermaCamera(
                owner = this@MainActivity,
                onExit = {
                    cameraOpen = false
                    if (state.selectedImage == null) viewModel.goBack()
                },
                onGallery = { cameraOpen = false; pickPhoto() },
                onCaptured = { file ->
                    cameraOpen = false
                    showImageReview()
                    val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
                    viewModel.loadImage(uri, file)
                },
                onError = {
                    cameraOpen = false
                    showImageReview()
                    viewModel.cameraError()
                },
            )
        }
    }
}
