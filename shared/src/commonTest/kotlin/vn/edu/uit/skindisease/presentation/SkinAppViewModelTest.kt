package vn.edu.uit.skindisease.presentation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import vn.edu.uit.skindisease.domain.repository.AnalysisRepository
import vn.edu.uit.skindisease.domain.repository.SettingsRepository
import vn.edu.uit.skindisease.domain.usecase.AnalyzeImageUseCase
import vn.edu.uit.skindisease.domain.usecase.CheckServerUseCase
import vn.edu.uit.skindisease.domain.usecase.LoadClassesUseCase
import vn.edu.uit.skindisease.domain.usecase.SaveHistoryUseCase
import vn.edu.uit.skindisease.domain.usecase.ValidateServerUrlUseCase
import vn.edu.uit.skindisease.model.AppData
import vn.edu.uit.skindisease.model.ClassesResponse
import vn.edu.uit.skindisease.model.HealthResponse
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.SelectedImage

class SkinAppViewModelTest {
    @Test
    fun firstImageTabVisitShowsOnboardingAndPersistsCompletion() {
        val settings = MemorySettings()
        val viewModel = createViewModel(settings)

        viewModel.navigate(AppScreen.Analyze)
        assertEquals(AppScreen.Onboarding, viewModel.uiState.value.screen)
        viewModel.goBack()
        assertEquals(AppScreen.Home, viewModel.uiState.value.screen)

        viewModel.navigate(AppScreen.Analyze)
        viewModel.finishImageOnboarding()
        assertEquals(AppScreen.Analyze, viewModel.uiState.value.screen)
        assertTrue(settings.data.imageOnboardingSeen)
        viewModel.navigate(AppScreen.Home)
        viewModel.navigate(AppScreen.Analyze)
        assertEquals(AppScreen.Analyze, viewModel.uiState.value.screen)
    }

    @Test
    fun developerSettingsReturnsToTheScreenThatOpenedIt() {
        val viewModel = createViewModel(MemorySettings(AppData(imageOnboardingSeen = true)))

        viewModel.navigate(AppScreen.DeveloperSettings)
        viewModel.goBack()
        assertEquals(AppScreen.Home, viewModel.uiState.value.screen)

        viewModel.navigate(AppScreen.History)
        viewModel.navigate(AppScreen.DeveloperSettings)
        viewModel.goBack()
        assertEquals(AppScreen.History, viewModel.uiState.value.screen)
    }

    @Test
    fun historyPreferenceRemainsOptional() {
        val settings = MemorySettings()
        val viewModel = createViewModel(settings)

        assertFalse(viewModel.uiState.value.appData.historyEnabled)
        viewModel.setHistoryEnabled(true)
        assertTrue(settings.data.historyEnabled)
        viewModel.setHistoryEnabled(false)
        assertFalse(settings.data.historyEnabled)
    }

    private fun createViewModel(settings: MemorySettings): SkinAppViewModel {
        val repository = object : AnalysisRepository {
            override suspend fun analyze(serverUrl: String, image: SelectedImage, mode: vn.edu.uit.skindisease.model.AnalysisMode): PredictResponse = error("Not used")
            override suspend fun health(serverUrl: String): HealthResponse = error("Not used")
            override suspend fun classes(serverUrl: String, mode: vn.edu.uit.skindisease.model.AnalysisMode): ClassesResponse = error("Not used")
        }
        return SkinAppViewModel(
            AnalyzeImageUseCase(repository), CheckServerUseCase(repository), LoadClassesUseCase(repository),
            SaveHistoryUseCase(), ValidateServerUrlUseCase(), settings, "http://localhost:8000",
        )
    }

    private class MemorySettings(var data: AppData = AppData()) : SettingsRepository {
        override fun load(): AppData = data
        override fun save(data: AppData) { this.data = data }
    }
}
