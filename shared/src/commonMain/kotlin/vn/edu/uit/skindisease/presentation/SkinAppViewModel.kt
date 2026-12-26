package vn.edu.uit.skindisease.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.edu.uit.skindisease.domain.repository.SettingsRepository
import vn.edu.uit.skindisease.domain.usecase.AnalyzeImageUseCase
import vn.edu.uit.skindisease.domain.usecase.CheckServerUseCase
import vn.edu.uit.skindisease.domain.usecase.LoadClassesUseCase
import vn.edu.uit.skindisease.domain.usecase.SaveHistoryUseCase
import vn.edu.uit.skindisease.domain.usecase.ValidateServerUrlUseCase
import vn.edu.uit.skindisease.domain.usecase.addLesionRecord
import vn.edu.uit.skindisease.domain.usecase.isTracked
import vn.edu.uit.skindisease.domain.usecase.removeLesionRecord
import vn.edu.uit.skindisease.domain.usecase.sendsKeyInClear
import vn.edu.uit.skindisease.model.AnalysisMode
import vn.edu.uit.skindisease.model.AppData
import vn.edu.uit.skindisease.model.ClassInfo
import vn.edu.uit.skindisease.model.HistoryEntry
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.network.ApiException
import vn.edu.uit.skindisease.network.platformApiBaseUrl
import vn.edu.uit.skindisease.storage.LesionPhotoStore
import vn.edu.uit.skindisease.storage.currentTimeMillis

enum class AppScreen(val title: String) {
    Home("Trang chủ"), Analyze("Phân tích ảnh"), Result("Kết quả"),
    History("Lịch sử"), Catalog("Danh mục bệnh"), About("Thông tin"),
    Onboarding("Bắt đầu"), Crop("Cắt ảnh"), HistoryDetail("Chi tiết kết quả"),
    Lesions("Theo dõi tổn thương"), LesionDetail("Chi tiết theo dõi"),
    DeveloperSettings("Cài đặt nhà phát triển"), Terms("Điều khoản"), Privacy("Quyền riêng tư")
}

enum class LoadingStage { Preprocessing, Uploading, Analyzing }
enum class AnalysisErrorKind { Network, InvalidImage, Timeout }

sealed interface ResultUiState {
    data object Idle : ResultUiState
    data class Loading(val stage: LoadingStage) : ResultUiState
    data class Success(val response: PredictResponse) : ResultUiState
    data class Error(val kind: AnalysisErrorKind, val message: String) : ResultUiState
}

sealed interface UiEvent {
    data class Snackbar(val message: String) : UiEvent
}

data class AppUiState(
    val screen: AppScreen = AppScreen.Home,
    val developerReturnScreen: AppScreen = AppScreen.Home,
    val appData: AppData = AppData(),
    val selectedImage: SelectedImage? = null,
    val imageBusy: Boolean = false,
    val imageError: String? = null,
    val isAnalyzing: Boolean = false,
    val analysisError: String? = null,
    val result: PredictResponse? = null,
    val resultUiState: ResultUiState = ResultUiState.Idle,
    /** The photo did not look like skin, and the user has not asked to see the result anyway. */
    val inputRejected: Boolean = false,
    val selectedHistoryEntry: HistoryEntry? = null,
    val selectedLesionId: String? = null,
    val savingLesion: Boolean = false,
    val serverDraft: String = "",
    val accessKeyDraft: String = "",
    val settingsError: String? = null,
    val connectionMessage: String? = null,
    val checkingServer: Boolean = false,
    val mode: AnalysisMode = AnalysisMode.Clinical,
    val catalogMode: AnalysisMode = AnalysisMode.Clinical,
    val classes: List<ClassInfo> = emptyList(),
    val classesError: String? = null,
    val loadingClasses: Boolean = false,
)

/** One state owner for both platforms. All UI events enter here, not inside composables. */
open class SkinAppViewModel(
    private val analyzeImage: AnalyzeImageUseCase,
    private val checkServer: CheckServerUseCase,
    private val loadClasses: LoadClassesUseCase,
    private val saveHistory: SaveHistoryUseCase,
    private val validateServerUrl: ValidateServerUrlUseCase,
    private val settings: SettingsRepository,
    private val defaultServerUrl: String = platformApiBaseUrl(),
    private val lesionPhotos: LesionPhotoStore? = null,
) : ViewModel() {
    private val initialData = settings.load()
    private val _uiState = MutableStateFlow(
        AppUiState(
            appData = initialData,
            serverDraft = initialData.serverUrl.ifBlank { defaultServerUrl },
            accessKeyDraft = initialData.accessKey,
            mode = AnalysisMode.fromApi(initialData.lastMode),
        ),
    )
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()
    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var analysisJob: Job? = null
    private var healthJob: Job? = null
    private var catalogJob: Job? = null
    private var analysisGeneration = 0

    val serverUrl: String get() = _uiState.value.appData.serverUrl.ifBlank { defaultServerUrl }

    fun navigate(screen: AppScreen) {
        if (screen != AppScreen.Analyze && screen != AppScreen.Result && _uiState.value.isAnalyzing) cancelAnalysis()
        val target = if (screen == AppScreen.Analyze && !_uiState.value.appData.imageOnboardingSeen) AppScreen.Onboarding else screen
        _uiState.update {
            it.copy(
                screen = target,
                developerReturnScreen = if (target == AppScreen.DeveloperSettings) it.screen else it.developerReturnScreen,
            )
        }
        if (screen == AppScreen.Catalog && _uiState.value.classes.isEmpty()) refreshClasses()
    }

    fun goBack() {
        val target = when (_uiState.value.screen) {
            AppScreen.Result, AppScreen.Crop, AppScreen.Onboarding -> AppScreen.Analyze
            AppScreen.HistoryDetail -> AppScreen.History
            AppScreen.Catalog, AppScreen.Lesions -> AppScreen.Home
            AppScreen.LesionDetail -> AppScreen.Lesions
            AppScreen.DeveloperSettings -> _uiState.value.developerReturnScreen
            AppScreen.Terms, AppScreen.Privacy -> AppScreen.About
            else -> AppScreen.Home
        }
        if (target == AppScreen.Analyze && !_uiState.value.appData.imageOnboardingSeen) {
            _uiState.update { it.copy(screen = AppScreen.Home) }
        } else navigate(target)
    }

    fun setMode(mode: AnalysisMode) {
        if (_uiState.value.mode == mode) return
        if (_uiState.value.isAnalyzing) cancelAnalysis()
        _uiState.update { it.copy(mode = mode, result = null, resultUiState = ResultUiState.Idle, analysisError = null) }
        updateData { it.copy(lastMode = mode.apiValue) }
    }

    fun startWithMode(mode: AnalysisMode) {
        setMode(mode)
        navigate(AppScreen.Analyze)
    }

    fun setCatalogMode(mode: AnalysisMode) {
        if (_uiState.value.catalogMode == mode) return
        _uiState.update { it.copy(catalogMode = mode, classes = emptyList()) }
        refreshClasses()
    }

    fun finishImageOnboarding() {
        updateData { it.copy(imageOnboardingSeen = true) }
        _uiState.update { it.copy(screen = AppScreen.Analyze) }
    }

    fun openHistoryDetail(entry: HistoryEntry) = _uiState.update {
        it.copy(selectedHistoryEntry = entry, screen = AppScreen.HistoryDetail)
    }

    fun openCrop() {
        if (_uiState.value.selectedImage != null) _uiState.update { it.copy(screen = AppScreen.Crop) }
    }

    fun selectImage(image: SelectedImage) {
        cancelAnalysis()
        _uiState.update {
            it.copy(
                selectedImage = image, imageBusy = false, imageError = null,
                result = null, resultUiState = ResultUiState.Idle, analysisError = null, screen = AppScreen.Analyze,
            )
        }
    }

    fun clearImage() {
        cancelAnalysis()
        _uiState.update { it.copy(selectedImage = null, result = null, resultUiState = ResultUiState.Idle, imageError = null, analysisError = null) }
    }

    fun setImageBusy(value: Boolean) = _uiState.update {
        it.copy(imageBusy = value, resultUiState = if (value) ResultUiState.Loading(LoadingStage.Preprocessing) else if (it.resultUiState is ResultUiState.Loading) ResultUiState.Idle else it.resultUiState)
    }
    fun setImageError(message: String?) = _uiState.update {
        it.copy(imageError = message, imageBusy = if (message == null) it.imageBusy else false)
    }

    fun setConsent(value: Boolean) = updateData { it.copy(consentAcknowledged = value) }
    fun setHistoryEnabled(value: Boolean) {
        updateData { it.copy(historyEnabled = value) }
        notify(if (value) "Đã bật tự động lưu lịch sử" else "Đã tắt tự động lưu lịch sử")
    }
    fun clearHistory() {
        updateData { it.copy(history = emptyList()) }
        notify("Đã xóa lịch sử trên thiết bị")
    }

    fun deleteHistoryEntry(id: String) {
        updateData { data -> data.copy(history = data.history.filterNot { it.id == id }) }
        notify("Đã xóa kết quả khỏi lịch sử")
    }

    fun saveCurrentResult() {
        val response = _uiState.value.result ?: return
        val before = _uiState.value.appData
        val saved = saveHistory(before.copy(historyEnabled = true), response)
        updateData { saved.copy(historyEnabled = before.historyEnabled) }
        notify("Đã lưu kết quả vào lịch sử")
    }

    /** False on platforms without a photo store; the feature is then hidden. */
    val lesionTrackingAvailable: Boolean get() = lesionPhotos != null

    fun openLesion(id: String) = _uiState.update { it.copy(selectedLesionId = id, screen = AppScreen.LesionDetail) }

    fun readLesionPhoto(photoId: String): ByteArray? = lesionPhotos?.read(photoId)

    /** Stores the analyzed photo on the device, only when the user asks for it. */
    fun saveToLesion(lesionId: String?, name: String, note: String) {
        val photos = lesionPhotos ?: return
        val state = _uiState.value
        val result = state.result ?: return
        val image = state.selectedImage ?: return
        if (state.savingLesion) return
        if (state.appData.isTracked(result)) {
            notify("Kết quả này đã có trong mục theo dõi")
            return
        }
        _uiState.update { it.copy(savingLesion = true) }
        viewModelScope.launch {
            try {
                val now = currentTimeMillis()
                val photoId = "$now-${Random.nextInt(1_000_000)}"
                withContext(Dispatchers.Default) { photos.save(photoId, image.bytes) }
                updateData { it.addLesionRecord(result, photoId, now, lesionId, name, note) }
                notify("Đã thêm vào theo dõi")
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                notify("Không lưu được ảnh. Kiểm tra dung lượng trống rồi thử lại.")
            } finally {
                _uiState.update { it.copy(savingLesion = false) }
            }
        }
    }

    fun deleteLesionRecord(lesionId: String, recordId: String) {
        val record = _uiState.value.appData.lesions.firstOrNull { it.id == lesionId }?.records?.firstOrNull { it.id == recordId } ?: return
        updateData { it.removeLesionRecord(lesionId, recordId) }
        runCatching { lesionPhotos?.delete(record.photoId) }
        if (_uiState.value.appData.lesions.none { it.id == lesionId }) navigate(AppScreen.Lesions)
        notify("Đã xóa lần chụp")
    }

    fun deleteLesion(id: String) {
        val lesion = _uiState.value.appData.lesions.firstOrNull { it.id == id } ?: return
        updateData { data -> data.copy(lesions = data.lesions.filterNot { it.id == id }) }
        lesion.records.forEach { runCatching { lesionPhotos?.delete(it.photoId) } }
        navigate(AppScreen.Lesions)
        notify("Đã xóa tổn thương khỏi máy")
    }

    protected fun notify(message: String) { _events.tryEmit(UiEvent.Snackbar(message)) }

    private fun updateData(change: (AppData) -> AppData) {
        val next = change(_uiState.value.appData)
        _uiState.update { it.copy(appData = next) }
        settings.save(next)
    }

    fun analyze() {
        val state = _uiState.value
        val image = state.selectedImage ?: return
        if (!state.appData.consentAcknowledged || state.imageBusy || state.isAnalyzing) return
        val generation = ++analysisGeneration
        _uiState.update { it.copy(isAnalyzing = true, analysisError = null, resultUiState = ResultUiState.Loading(LoadingStage.Uploading)) }
        analysisJob = viewModelScope.launch {
            val phaseJob = launch {
                delay(1200)
                if (generation == analysisGeneration) _uiState.update {
                    it.copy(resultUiState = ResultUiState.Loading(LoadingStage.Analyzing))
                }
            }
            try {
                val response = analyzeImage(serverUrl, image, state.mode)
                if (generation != analysisGeneration) return@launch
                val rejected = response.inputCheck?.accepted == false
                if (!rejected) updateData { saveHistory(it, response) }
                _uiState.update { it.copy(result = response, inputRejected = rejected, resultUiState = ResultUiState.Success(response), screen = AppScreen.Result) }
            } catch (_: CancellationException) {
                // A new image, another tab or explicit cancel superseded this request.
            } catch (error: Exception) {
                if (generation == analysisGeneration) {
                    val message = when (error) {
                        is ApiException, is IllegalArgumentException -> error.message
                        else -> "Không kết nối được máy chủ. Kiểm tra địa chỉ API, mạng và thử lại."
                    }
                    val kind = when {
                        error is IllegalArgumentException || (error is ApiException && error.statusCode in listOf(400, 413, 415, 422)) -> AnalysisErrorKind.InvalidImage
                        error.message?.contains("timeout", ignoreCase = true) == true || error.message?.contains("timed out", ignoreCase = true) == true -> AnalysisErrorKind.Timeout
                        else -> AnalysisErrorKind.Network
                    }
                    _uiState.update { it.copy(analysisError = message, resultUiState = ResultUiState.Error(kind, message.orEmpty())) }
                    notify(message ?: "Không thể phân tích ảnh")
                }
            } finally {
                phaseJob.cancel()
                if (generation == analysisGeneration) _uiState.update { it.copy(isAnalyzing = false) }
            }
        }
    }

    /** The check can be wrong, so the user may still open the result. */
    fun showRejectedResult() {
        val state = _uiState.value
        val response = state.result ?: return
        if (!state.inputRejected) return
        updateData { saveHistory(it, response) }
        _uiState.update { it.copy(inputRejected = false) }
    }

    fun cancelAnalysis() {
        analysisGeneration++
        analysisJob?.cancel()
        analysisJob = null
        _uiState.update { it.copy(isAnalyzing = false, resultUiState = ResultUiState.Idle) }
    }

    fun startNewAnalysis() {
        clearImage()
        navigate(AppScreen.Analyze)
    }

    fun setServerDraft(value: String) = _uiState.update {
        it.copy(serverDraft = value, settingsError = null)
    }

    fun setAccessKeyDraft(value: String) = _uiState.update { it.copy(accessKeyDraft = value, settingsError = null) }

    fun saveServer() {
        val normalized = validateServerUrl(_uiState.value.serverDraft)
        if (normalized == null) {
            _uiState.update { it.copy(settingsError = "Nhập địa chỉ API hợp lệ bắt đầu bằng http:// hoặc https://.") }
            return
        }
        val key = _uiState.value.accessKeyDraft.trim()
        if (key.any { it !in '!'..'~' }) {
            _uiState.update { it.copy(settingsError = "Mã truy cập chỉ gồm chữ không dấu, số và ký hiệu, không có khoảng trắng.") }
            return
        }
        if (sendsKeyInClear(normalized, key)) {
            _uiState.update { it.copy(settingsError = "Máy chủ có mã truy cập phải dùng địa chỉ https://.") }
            return
        }
        healthJob?.cancel()
        catalogJob?.cancel()
        updateData { it.copy(serverUrl = normalized, accessKey = key) }
        _uiState.update {
            it.copy(serverDraft = normalized, connectionMessage = null, settingsError = null,
                classes = emptyList(), classesError = null, checkingServer = false, loadingClasses = false)
        }
        notify("Đã lưu địa chỉ máy chủ")
    }

    fun resetServer() {
        healthJob?.cancel()
        catalogJob?.cancel()
        updateData { it.copy(serverUrl = "", accessKey = "") }
        _uiState.update {
            it.copy(serverDraft = defaultServerUrl, accessKeyDraft = "", connectionMessage = null, settingsError = null,
                classes = emptyList(), classesError = null, checkingServer = false, loadingClasses = false)
        }
        notify("Đã khôi phục địa chỉ máy chủ mặc định")
    }

    fun checkConnection() {
        healthJob?.cancel()
        val requestedUrl = serverUrl
        _uiState.update { it.copy(checkingServer = true, connectionMessage = null) }
        healthJob = viewModelScope.launch {
            try {
                val health = checkServer(requestedUrl)
                if (serverUrl == requestedUrl) {
                    val names = health.models.ifEmpty { listOf(health.model) }.joinToString(" và ") { it.dataset.ifBlank { it.name } }
                    _uiState.update { it.copy(connectionMessage = "Đã kết nối · $names") }
                }
            } catch (_: CancellationException) {
                // Server changed or a newer check started.
            } catch (error: Exception) {
                if (serverUrl == requestedUrl) {
                    val message = if ((error as? ApiException)?.statusCode == 401) "Đã thấy máy chủ nhưng mã truy cập thiếu hoặc sai."
                        else "Chưa kết nối được. Kiểm tra máy chủ và địa chỉ API."
                    _uiState.update { it.copy(connectionMessage = message) }
                }
            } finally {
                if (serverUrl == requestedUrl) _uiState.update { it.copy(checkingServer = false) }
            }
        }
    }

    fun refreshClasses() {
        catalogJob?.cancel()
        val requestedUrl = serverUrl
        val requestedMode = _uiState.value.catalogMode
        _uiState.update { it.copy(loadingClasses = true, classesError = null) }
        catalogJob = viewModelScope.launch {
            try {
                val response = loadClasses(requestedUrl, requestedMode)
                if (serverUrl == requestedUrl) _uiState.update { it.copy(classes = response.classes) }
            } catch (_: CancellationException) {
                // Server changed or a newer refresh started.
            } catch (_: Exception) {
                if (serverUrl == requestedUrl) {
                    _uiState.update { it.copy(classesError = "Không tải được danh sách nhóm. Kiểm tra máy chủ rồi thử lại.") }
                }
            } finally {
                if (serverUrl == requestedUrl) _uiState.update { it.copy(loadingClasses = false) }
            }
        }
    }
}
