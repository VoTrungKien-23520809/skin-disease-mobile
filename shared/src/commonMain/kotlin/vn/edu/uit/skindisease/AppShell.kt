package vn.edu.uit.skindisease

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import vn.edu.uit.skindisease.presentation.AppScreen
import vn.edu.uit.skindisease.presentation.ResultUiState
import vn.edu.uit.skindisease.presentation.SkinAppViewModel
import vn.edu.uit.skindisease.presentation.UiEvent
import vn.edu.uit.skindisease.ui.*

private data class Tab(val screen: AppScreen, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

private val tabs = listOf(
    Tab(AppScreen.Home, "Trang chủ", Icons.Outlined.Home, Icons.Filled.Home),
    Tab(AppScreen.Analyze, "Kiểm tra", Icons.Outlined.PhotoCamera, Icons.Filled.PhotoCamera),
    Tab(AppScreen.History, "Lịch sử", Icons.Outlined.History, Icons.Filled.History),
    Tab(AppScreen.About, "Giới thiệu", Icons.Outlined.Info, Icons.Filled.Info),
)
private val rootTabs = tabs.map { it.screen }

const val AppDisplayName = "Kiểm tra da"

/** Khung giao diện dùng chung. Nền tảng cung cấp thao tác ảnh và thông tin bản build. */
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
    val title = if (state.screen == AppScreen.Home) AppDisplayName else state.screen.title
    SkinTheme {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHost) },
            topBar = {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.statusBarsPadding()) {
                        Row(
                            Modifier.fillMaxWidth().height(56.dp).padding(start = if (isRoot) 20.dp else 4.dp, end = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!isRoot) IconButton(onClick = viewModel::goBack) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
                            }
                            Text(
                                title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f).pointerInput(debugToolsEnabled) {
                                    if (debugToolsEnabled && developerSettingsContent != null) detectTapGestures(onLongPress = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.navigate(AppScreen.DeveloperSettings)
                                    })
                                },
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            },
            bottomBar = {
                if (isRoot) NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    tabs.forEach { tab ->
                        val selected = state.screen == tab.screen
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.navigate(tab.screen) },
                            icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null, modifier = Modifier.size(24.dp)) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        )
                    }
                }
            },
        ) { padding ->
            AnimatedContent(
                targetState = state.screen,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "Điều hướng",
                modifier = Modifier.fillMaxSize().padding(padding),
            ) { screen ->
                when (screen) {
                    AppScreen.Home -> HomeScreen(
                        onStartMode = viewModel::startWithMode,
                        onHistory = { viewModel.navigate(AppScreen.History) },
                        onCatalog = { viewModel.navigate(AppScreen.Catalog) },
                        recent = state.appData.history.take(3),
                        onEntryClick = viewModel::openHistoryDetail,
                    )
                    AppScreen.Onboarding -> ImageOnboardingScreen(onContinue = viewModel::finishImageOnboarding)
                    AppScreen.Analyze -> AnalyzeScreen(
                        mode = state.mode, onModeChange = viewModel::setMode,
                        image = state.selectedImage, isPreparingImage = state.imageBusy, imageError = state.imageError,
                        consentAcknowledged = state.appData.consentAcknowledged, isAnalyzing = state.isAnalyzing,
                        resultUiState = state.resultUiState,
                        onPickImage = onPickImage, onTakePhoto = onTakePhoto, onRotateImage = onRotateImage,
                        onCropImage = viewModel::openCrop, onClearImage = viewModel::clearImage,
                        onConsentChanged = viewModel::setConsent, onAnalyze = viewModel::analyze,
                        onCancel = viewModel::cancelAnalysis,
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
                    )
                    AppScreen.HistoryDetail -> state.selectedHistoryEntry?.let { HistoryDetailScreen(it) }
                    AppScreen.Catalog -> CatalogScreen(state.catalogMode, viewModel::setCatalogMode,
                        state.classes, state.loadingClasses, state.classesError, viewModel::refreshClasses)
                    AppScreen.About -> AboutScreen(appVersion,
                        onCatalog = { viewModel.navigate(AppScreen.Catalog) },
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
