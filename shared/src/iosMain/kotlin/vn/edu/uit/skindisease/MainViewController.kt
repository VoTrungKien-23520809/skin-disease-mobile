package vn.edu.uit.skindisease

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.UIKit.UIViewController
import platform.posix.memcpy
import vn.edu.uit.skindisease.model.CropRect
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.data.LocalSettingsRepository
import vn.edu.uit.skindisease.data.RemoteAnalysisRepository
import vn.edu.uit.skindisease.domain.usecase.AnalyzeImageUseCase
import vn.edu.uit.skindisease.domain.usecase.CheckServerUseCase
import vn.edu.uit.skindisease.domain.usecase.LoadClassesUseCase
import vn.edu.uit.skindisease.domain.usecase.SaveHistoryUseCase
import vn.edu.uit.skindisease.domain.usecase.ValidateServerUrlUseCase
import vn.edu.uit.skindisease.presentation.SkinAppViewModel
import vn.edu.uit.skindisease.storage.IosAppStorage

/** SwiftUI supplies an upright, resized JPEG; Compose observes the selected bytes. */
class IosImageBridge {
    var selectedImage by mutableStateOf<SelectedImage?>(null)
        private set

    @OptIn(ExperimentalForeignApi::class)
    fun setImageData(data: NSData, filename: String) {
        val length = data.length.toInt()
        require(length in 1..10_000_000) { "Ảnh vượt quá giới hạn 10 MB." }
        val bytes = ByteArray(length)
        bytes.usePinned { pinned -> memcpy(pinned.addressOf(0), data.bytes, length.toULong()) }
        selectedImage = SelectedImage(bytes, filename, "image/jpeg")
    }
}

fun MainViewController(
    bridge: IosImageBridge,
    onPickImage: () -> Unit,
    onTakePhoto: () -> Unit,
    onRotateImage: () -> Unit,
    onCropImage: (CropRect) -> Unit,
    onShareResult: (String) -> Unit,
    appVersion: String,
): UIViewController = ComposeUIViewController {
    val viewModel = remember {
        val settings = LocalSettingsRepository(IosAppStorage())
        val repository = RemoteAnalysisRepository { settings.load().accessKey }
        SkinAppViewModel(
            AnalyzeImageUseCase(repository), CheckServerUseCase(repository),
            LoadClassesUseCase(repository), SaveHistoryUseCase(),
            ValidateServerUrlUseCase(), settings,
        )
    }
    val selected = bridge.selectedImage
    LaunchedEffect(selected) { selected?.let(viewModel::selectImage) }
    App(
        viewModel = viewModel,
        onPickImage = onPickImage,
        onTakePhoto = onTakePhoto,
        onRotateImage = onRotateImage,
        onCropImage = onCropImage,
        onShareResult = onShareResult,
        debugToolsEnabled = false,
        appVersion = appVersion,
    )
}
