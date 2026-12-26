package vn.edu.uit.skindisease.presentation

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.edu.uit.skindisease.AndroidImageProcessor
import vn.edu.uit.skindisease.LesionReport
import vn.edu.uit.skindisease.domain.repository.SettingsRepository
import vn.edu.uit.skindisease.domain.usecase.AnalyzeImageUseCase
import vn.edu.uit.skindisease.domain.usecase.CheckServerUseCase
import vn.edu.uit.skindisease.domain.usecase.LoadClassesUseCase
import vn.edu.uit.skindisease.domain.usecase.SaveHistoryUseCase
import vn.edu.uit.skindisease.domain.usecase.ValidateServerUrlUseCase
import vn.edu.uit.skindisease.model.CropRect
import vn.edu.uit.skindisease.model.Lesion
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.storage.LesionPhotoStore
import java.io.File

@HiltViewModel
class AndroidSkinAppViewModel @Inject constructor(
    analyzeImage: AnalyzeImageUseCase,
    checkServer: CheckServerUseCase,
    loadClasses: LoadClassesUseCase,
    saveHistory: SaveHistoryUseCase,
    validateServerUrl: ValidateServerUrlUseCase,
    settings: SettingsRepository,
    private val imageProcessor: AndroidImageProcessor,
    lesionPhotos: LesionPhotoStore,
    private val lesionReport: LesionReport,
) : SkinAppViewModel(analyzeImage, checkServer, loadClasses, saveHistory, validateServerUrl, settings,
    lesionPhotos = lesionPhotos) {
    private val _exportingLesion = MutableStateFlow(false)
    val exportingLesion = _exportingLesion.asStateFlow()

    fun exportLesion(lesion: Lesion, onReady: (File) -> Unit) {
        if (_exportingLesion.value) return
        _exportingLesion.value = true
        viewModelScope.launch {
            try {
                onReady(withContext(Dispatchers.IO) { lesionReport.write(lesion) })
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                notify("Không tạo được file PDF. Hãy thử lại.")
            } finally {
                _exportingLesion.value = false
            }
        }
    }

    fun saveReport(report: File, target: Uri, resolver: ContentResolver) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val output = resolver.openOutputStream(target, "wt") ?: error("No output stream")
                    output.use { sink -> report.inputStream().use { it.copyTo(sink) } }
                }
                notify("Đã lưu file PDF")
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                notify("Không lưu được file PDF. Hãy chọn thư mục khác.")
            }
        }
    }

    var pendingCameraFile: File? = null
        private set
    private var imageJob: Job? = null
    private var imageGeneration = 0

    fun setPendingCameraFile(file: File) {
        pendingCameraFile?.delete()
        pendingCameraFile = file
    }

    fun cameraCancelled() {
        pendingCameraFile?.delete()
        pendingCameraFile = null
    }

    fun loadImage(uri: Uri, temporaryFile: File? = null) {
        imageJob?.cancel()
        val generation = ++imageGeneration
        setImageBusy(true)
        setImageError(null)
        imageJob = viewModelScope.launch {
            try {
                val image = withContext(Dispatchers.IO) { imageProcessor.load(uri) }
                if (generation == imageGeneration) selectImage(image)
            } catch (_: CancellationException) {
                // A newer image superseded this decode.
            } catch (error: Exception) {
                if (generation == imageGeneration) {
                    setImageError((error as? IllegalArgumentException)?.message
                        ?: "Không thể đọc ảnh. Hãy chọn hoặc chụp ảnh khác.")
                }
            } finally {
                temporaryFile?.delete()
                if (pendingCameraFile == temporaryFile) pendingCameraFile = null
                if (generation == imageGeneration) setImageBusy(false)
            }
        }
    }

    fun rotateImage() = transformImage(imageProcessor::rotateRight)
    fun cropImage(rect: CropRect) = transformImage { imageProcessor.crop(it, rect) }

    private fun transformImage(transform: (SelectedImage) -> SelectedImage) {
        val source = uiState.value.selectedImage ?: return
        imageJob?.cancel()
        val generation = ++imageGeneration
        setImageBusy(true)
        setImageError(null)
        imageJob = viewModelScope.launch {
            try {
                val transformed = withContext(Dispatchers.Default) { transform(source) }
                if (generation == imageGeneration) selectImage(transformed)
            } catch (_: CancellationException) {
                // Another image operation took precedence.
            } catch (_: Exception) {
                if (generation == imageGeneration) setImageError("Không thể chỉnh ảnh này. Hãy chọn ảnh khác.")
            } finally {
                if (generation == imageGeneration) setImageBusy(false)
            }
        }
    }

    fun cameraError() {
        cameraCancelled()
        setImageError("Không mở được camera trên thiết bị này.")
    }
}
