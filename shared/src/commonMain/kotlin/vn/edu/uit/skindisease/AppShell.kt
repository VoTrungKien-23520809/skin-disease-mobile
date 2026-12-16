package vn.edu.uit.skindisease

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import vn.edu.uit.skindisease.presentation.AppScreen
import vn.edu.uit.skindisease.presentation.ResultUiState
import vn.edu.uit.skindisease.presentation.SkinAppViewModel
import vn.edu.uit.skindisease.presentation.UiEvent
import vn.edu.uit.skindisease.ui.*

private val rootTabs = listOf(AppScreen.Home, AppScreen.Analyze, AppScreen.History, AppScreen.About)

/** Shared presentation shell. Platform entry points provide image actions and build metadata. */
@Composable
fun App(
    viewModel: SkinAppViewModel,
    onPickImage: (() -> Unit)? = null,
    onTakePhoto: (() -> Unit)? = null,
    onRotateImage: (() -> Unit)? = null,
    onCropImage: (() -> Unit)? = null,
    onShareResult: ((String) -> Unit)? = null,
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
    val isRoot = state.screen in rootTabs
    SkinTheme {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHost) },
            topBar = {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.statusBarsPadding()) {
                        Row(
                            Modifier.fillMaxWidth().padding(start = if (isRoot) 22.dp else 10.dp, end = 20.dp, top = 10.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (!isRoot) IconButton(onClick = viewModel::goBack, modifier = Modifier.size(48.dp)) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Quay lại",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                            Column(
                                Modifier.weight(1f).pointerInput(debugToolsEnabled) {
                                    if (debugToolsEnabled && developerSettingsContent != null) detectTapGestures(onLongPress = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.navigate(AppScreen.DeveloperSettings)
                                    })
                                },
                            ) {
                                Text("DERMA  /  RESEARCH", style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text(state.screen.title, style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            }
                            if (isRoot) Surface(color = MaterialTheme.colorScheme.primaryContainer,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(50)) {
                                Text(state.mode.label.uppercase(), Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    }
                }
            },
            bottomBar = {},
        ) { padding ->
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val compactNavigation = maxHeight < 600.dp
                val navigationHeight = if (compactNavigation) {
                    CompactFloatingNavigationBarHeight
                } else {
                    FloatingNavigationBarHeight
                }
                AnimatedContent(
                    targetState = state.screen,
                    transitionSpec = {
                        val from = rootTabs.indexOf(initialState)
                        val to = rootTabs.indexOf(targetState)
                        val direction = if (from >= 0 && to >= 0 && to < from) -1 else 1
                        (slideInHorizontally(tween(300)) { direction * it / 8 } + fadeIn(tween(300))) togetherWith
                            (slideOutHorizontally(tween(260)) { -direction * it / 10 } + fadeOut(tween(260)))
                    },
                    label = "Điều hướng",
                    modifier = Modifier.fillMaxSize().padding(padding),
                ) { screen ->
                when (screen) {
                    AppScreen.Home -> HomeScreen(
                        onStart = { viewModel.startWithMode(vn.edu.uit.skindisease.model.AnalysisMode.Clinical) },
                        onStartDermoscopy = { viewModel.startWithMode(vn.edu.uit.skindisease.model.AnalysisMode.Dermoscopy) },
                        onHistory = { viewModel.navigate(AppScreen.History) },
                        onCatalog = { viewModel.navigate(AppScreen.Catalog) },
                        historyCount = state.appData.history.size,
                        bottomContentPadding = navigationHeight,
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
                        bottomContentPadding = navigationHeight,
                    )
                    AppScreen.Crop -> CropScreen(state.selectedImage, state.imageBusy,
                        onCrop = { onCropImage?.invoke() }, onCancel = viewModel::goBack)
                    AppScreen.Result -> (state.resultUiState as? ResultUiState.Success)?.let { success ->
                        ResultScreen(success.response, viewModel::startNewAnalysis,
                            onSave = viewModel::saveCurrentResult, onShare = onShareResult)
                    }
                    AppScreen.History -> HistoryScreen(
                        entries = state.appData.history, enabled = state.appData.historyEnabled,
                        onEnabledChange = viewModel::setHistoryEnabled, onClear = viewModel::clearHistory,
                        onEntryClick = viewModel::openHistoryDetail,
                        onDeleteEntry = viewModel::deleteHistoryEntry,
                        bottomContentPadding = navigationHeight,
                    )
                    AppScreen.HistoryDetail -> state.selectedHistoryEntry?.let { HistoryDetailScreen(it) }
                    AppScreen.Catalog -> CatalogScreen(state.classes, state.loadingClasses, state.classesError, viewModel::refreshClasses,
                        mode = state.catalogMode, onModeChange = viewModel::setCatalogMode)
                    AppScreen.About -> AboutScreen(appVersion,
                        onTerms = { viewModel.navigate(AppScreen.Terms) },
                        onPrivacy = { viewModel.navigate(AppScreen.Privacy) },
                        bottomContentPadding = navigationHeight)
                    AppScreen.DeveloperSettings -> if (debugToolsEnabled) developerSettingsContent?.invoke()
                    AppScreen.Terms -> PolicyScreen(isPrivacy = false)
                    AppScreen.Privacy -> PolicyScreen(isPrivacy = true)
                }
                }
                // Floating nav bar overlaid at the very bottom — no solid background behind it
                if (isRoot) FloatingNavigationBar(
                    destinations = rootTabs,
                    selected = state.screen,
                    onSelect = viewModel::navigate,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    compact = compactNavigation,
                )
            }
        }
    }
}
