package vn.edu.uit.skindisease

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.painterResource
import skindiseasemobile.shared.generated.resources.Res
import skindiseasemobile.shared.generated.resources.derma_mark
import vn.edu.uit.skindisease.model.AnalysisMode
import vn.edu.uit.skindisease.domain.usecase.isTracked
import vn.edu.uit.skindisease.model.CropRect
import vn.edu.uit.skindisease.model.Lesion
import vn.edu.uit.skindisease.presentation.AppScreen
import vn.edu.uit.skindisease.presentation.ResultUiState
import vn.edu.uit.skindisease.presentation.SkinAppViewModel
import vn.edu.uit.skindisease.presentation.UiEvent
import vn.edu.uit.skindisease.ui.*

private enum class InputAction { Camera, Library, Dermoscopy }

private val rootTabs = listOf(AppScreen.Home, AppScreen.History, AppScreen.About)

/** Shared presentation shell. Platform entry points provide image actions and build metadata. */
@Composable
fun App(
    viewModel: SkinAppViewModel,
    onPickImage: (() -> Unit)? = null,
    onTakePhoto: (() -> Unit)? = null,
    onRotateImage: (() -> Unit)? = null,
    onCropImage: ((CropRect) -> Unit)? = null,
    onShareResult: ((String) -> Unit)? = null,
    onSaveLesionPdf: ((Lesion) -> Unit)? = null,
    onShareLesionPdf: ((Lesion) -> Unit)? = null,
    exportingLesion: Boolean = false,
    developerSettingsContent: (@Composable () -> Unit)? = null,
    debugToolsEnabled: Boolean = false,
    appVersion: String = "1.0",
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    val snackbarHost = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) { is UiEvent.Snackbar -> snackbarHost.showSnackbar(event.message) }
        }
    }
    val homeScroll = rememberScrollState()
    val isRoot = state.screen in rootTabs
    val editing = state.screen == AppScreen.Crop ||
        (state.screen == AppScreen.Analyze && state.selectedImage != null)
    var pendingInput by rememberSaveable { mutableStateOf<InputAction?>(null) }
    fun start(source: InputAction) {
        if (state.imageBusy || viewModel.uiState.value.screen != AppScreen.Home) return
        // Keep Home underneath the system picker/camera until an image is chosen.
        if (state.appData.imageOnboardingSeen && state.selectedImage == null) {
            val launch = when (source) {
                InputAction.Camera -> onTakePhoto
                InputAction.Library -> onPickImage
                InputAction.Dermoscopy -> null
            }
            if (launch != null) {
                viewModel.setMode(AnalysisMode.Clinical)
                launch()
                return
            }
        }
        if (state.selectedImage != null && (source == InputAction.Dermoscopy || state.mode == AnalysisMode.Dermoscopy)) {
            viewModel.clearImage()
        }
        viewModel.startWithMode(if (source == InputAction.Dermoscopy) AnalysisMode.Dermoscopy else AnalysisMode.Clinical)
        pendingInput = source
    }
    LaunchedEffect(state.screen, pendingInput) {
        if (state.screen == AppScreen.Analyze && pendingInput != null) {
            val request = pendingInput
            pendingInput = null
            if (request == InputAction.Camera) onTakePhoto?.invoke()
            if (request == InputAction.Library) onPickImage?.invoke()
        } else if (state.screen == AppScreen.Home) pendingInput = null
    }
    SkinTheme(dark = editing || isSystemInDarkTheme()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHost) },
            topBar = {
                val home = state.screen == AppScreen.Home
                Row(Modifier.statusBarsPadding().fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    if (!isRoot) IconButton(onClick = viewModel::goBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Quay lại")
                    }
                    Row(Modifier.weight(1f).padding(start = if (isRoot) 10.dp else 0.dp)
                        .pointerInput(debugToolsEnabled) {
                            if (debugToolsEnabled && developerSettingsContent != null)
                                detectTapGestures(onLongPress = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.navigate(AppScreen.DeveloperSettings)
                                })
                        }, verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (isRoot) Arrangement.Start else Arrangement.Center) {
                        if (home) Image(painterResource(Res.drawable.derma_mark), null,
                            Modifier.padding(end = 8.dp).size(34.dp))
                        Text(when {
                            home -> "Derma"
                            editing && state.screen == AppScreen.Analyze -> "Xem lại ảnh"
                            else -> state.screen.title
                        }, fontSize = if (isRoot) 23.sp else 19.sp, fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.45).sp)
                    }
                    Box(Modifier.size(48.dp)) {
                        if (home) IconButton(onClick = { viewModel.navigate(AppScreen.About) }) {
                            Icon(Icons.Outlined.Settings, "Thông tin và cài đặt")
                        }
                        if (state.screen == AppScreen.Result && !state.inputRejected && onShareResult != null) {
                            state.result?.let { result ->
                                IconButton(onClick = { onShareResult(result.shareText()) }) {
                                    Icon(Icons.Outlined.Share, "Chia sẻ kết quả")
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (isRoot) FloatingNavigationBar(rootTabs, state.screen, viewModel::navigate)
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding).then(if (isRoot) Modifier else Modifier.navigationBarsPadding())) {
                // Switch the body and scaffold bars in one frame. An outgoing Home
                // would otherwise resize when the bottom bar disappears.
                when (state.screen) {
                    AppScreen.Home -> HomeScreen(
                        scrollState = homeScroll,
                        onCamera = { start(InputAction.Camera) },
                        onGallery = { start(InputAction.Library) },
                        onDermoscopy = { start(InputAction.Dermoscopy) },
                        onHistory = { viewModel.navigate(AppScreen.History) },
                        onCatalog = { viewModel.navigate(AppScreen.Catalog) },
                        recent = state.appData.history.firstOrNull(),
                        onRecent = viewModel::openHistoryDetail,
                        onLesions = if (viewModel.lesionTrackingAvailable) ({ viewModel.navigate(AppScreen.Lesions) }) else null,
                        onResume = state.selectedImage?.let { { viewModel.navigate(AppScreen.Analyze) } },
                    )
                    AppScreen.Onboarding -> ImageOnboardingScreen(onContinue = viewModel::finishImageOnboarding)
                    AppScreen.Analyze -> AnalyzeScreen(
                        image = state.selectedImage, isPreparingImage = state.imageBusy, imageError = state.imageError,
                        consentAcknowledged = state.appData.consentAcknowledged, isAnalyzing = state.isAnalyzing,
                        resultUiState = state.resultUiState,
                        mode = state.mode, onModeChange = viewModel::setMode,
                        onPickImage = onPickImage, onTakePhoto = onTakePhoto, onRotateImage = onRotateImage,
                        onCropImage = viewModel::openCrop, onClearImage = viewModel::clearImage,
                        onConsentChanged = viewModel::setConsent, onAnalyze = viewModel::analyze,
                        onCancel = viewModel::cancelAnalysis,
                    )
                    AppScreen.Crop -> CropScreen(state.selectedImage, state.imageBusy,
                        onCrop = { onCropImage?.invoke(it) }, onCancel = viewModel::goBack)
                    AppScreen.Result -> (state.resultUiState as? ResultUiState.Success)?.let { success ->
                        val check = success.response.inputCheck
                        if (state.inputRejected && check != null) {
                            RejectedInputScreen(success.response, check, viewModel::startNewAnalysis, viewModel::showRejectedResult)
                            return@let
                        }
                        var adding by rememberSaveable { mutableStateOf(false) }
                        ResultScreen(success.response, viewModel::startNewAnalysis,
                            onSave = viewModel::saveCurrentResult,
                            tracked = state.appData.isTracked(success.response), savingLesion = state.savingLesion,
                            onTrack = if (viewModel.lesionTrackingAvailable) ({ adding = true }) else null)
                        if (adding) AddToLesionDialog(state.appData.lesions, onDismiss = { adding = false }) { id, name, note ->
                            adding = false
                            viewModel.saveToLesion(id, name, note)
                        }
                    }
                    AppScreen.History -> HistoryScreen(
                        entries = state.appData.history, enabled = state.appData.historyEnabled,
                        onEnabledChange = viewModel::setHistoryEnabled, onClear = viewModel::clearHistory,
                        onEntryClick = viewModel::openHistoryDetail,
                        onDeleteEntry = viewModel::deleteHistoryEntry,
                    )
                    AppScreen.Lesions -> LesionsScreen(state.appData.lesions, viewModel::readLesionPhoto) { viewModel.openLesion(it.id) }
                    AppScreen.LesionDetail -> state.appData.lesions.firstOrNull { it.id == state.selectedLesionId }?.let { lesion ->
                        LesionDetailScreen(lesion, viewModel::readLesionPhoto, exportingLesion,
                            onSavePdf = onSaveLesionPdf?.let { { it(lesion) } },
                            onSharePdf = onShareLesionPdf?.let { { it(lesion) } },
                            onDeleteRecord = { viewModel.deleteLesionRecord(lesion.id, it.id) },
                            onDeleteLesion = { viewModel.deleteLesion(lesion.id) })
                    }
                    AppScreen.HistoryDetail -> state.selectedHistoryEntry?.let { HistoryDetailScreen(it) }
                    AppScreen.Catalog -> CatalogScreen(state.classes, state.loadingClasses, state.classesError, viewModel::refreshClasses,
                        mode = state.catalogMode, onModeChange = viewModel::setCatalogMode)
                    AppScreen.About -> AboutScreen(appVersion,
                        onTerms = { viewModel.navigate(AppScreen.Terms) },
                        onPrivacy = { viewModel.navigate(AppScreen.Privacy) })
                    AppScreen.DeveloperSettings -> if (debugToolsEnabled) developerSettingsContent?.invoke()
                    AppScreen.Terms -> PolicyScreen(isPrivacy = false)
                    AppScreen.Privacy -> PolicyScreen(isPrivacy = true)
                }
            }
        }
    }
}
