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
import vn.edu.uit.skindisease.model.Lesion
import vn.edu.uit.skindisease.model.LesionRecord
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.storage.LesionPhotoStore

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

    @Test
    fun deletingTrackedPhotosAlsoDeletesTheFiles() {
        fun record(id: String) = LesionRecord(id, "photo-$id", 1, "clinical", "m", 0.5)
        val photos = MemoryPhotos()
        val settings = MemorySettings(AppData(lesions = listOf(
            Lesion("x", "X", 1, listOf(record("1"), record("2"))), Lesion("y", "Y", 1, listOf(record("3"))))))
        val viewModel = createViewModel(settings, photos)

        viewModel.openLesion("x")
        viewModel.deleteLesionRecord("x", "1")
        assertEquals(AppScreen.LesionDetail, viewModel.uiState.value.screen)
        viewModel.deleteLesionRecord("x", "2")
        assertEquals(AppScreen.Lesions, viewModel.uiState.value.screen)
        viewModel.deleteLesion("y")
        assertEquals(listOf("photo-1", "photo-2", "photo-3"), photos.deleted)
        assertTrue(settings.data.lesions.isEmpty())
        viewModel.goBack()
        assertEquals(AppScreen.Home, viewModel.uiState.value.screen)
    }

    @Test
    fun accessKeyIsSavedWithTheServerAndClearedOnReset() {
        val settings = MemorySettings()
        val viewModel = createViewModel(settings)
        viewModel.setServerDraft("https://derma.example")
        viewModel.setAccessKeyDraft("mã sai")
        viewModel.saveServer()
        assertEquals("", settings.data.serverUrl)

        viewModel.setAccessKeyDraft(" abc-123 ")
        for (unsafe in listOf("http://derma.example", "http://192.168.1.5:8000", "http://localhost@derma.example")) {
            viewModel.setServerDraft(unsafe)
            viewModel.saveServer()
            assertEquals("", settings.data.serverUrl)
        }
        viewModel.setServerDraft("http://10.0.2.2:8001")
        viewModel.saveServer()
        assertEquals("http://10.0.2.2:8001", settings.data.serverUrl)

        viewModel.setServerDraft("https://derma.example")
        viewModel.saveServer()
        assertEquals("https://derma.example" to "abc-123", settings.data.serverUrl to settings.data.accessKey)
        viewModel.resetServer()
        assertEquals("" to "", settings.data.serverUrl to settings.data.accessKey)
    }

    @Test
    fun trackingIsHiddenWithoutAPhotoStore() {
        assertFalse(createViewModel(MemorySettings()).lesionTrackingAvailable)
    }

    private fun createViewModel(settings: MemorySettings, photos: LesionPhotoStore? = null): SkinAppViewModel {
        val repository = object : AnalysisRepository {
            override suspend fun analyze(serverUrl: String, image: SelectedImage, mode: vn.edu.uit.skindisease.model.AnalysisMode): PredictResponse = error("Not used")
            override suspend fun health(serverUrl: String): HealthResponse = error("Not used")
            override suspend fun classes(serverUrl: String, mode: vn.edu.uit.skindisease.model.AnalysisMode): ClassesResponse = error("Not used")
        }
        return SkinAppViewModel(
            AnalyzeImageUseCase(repository), CheckServerUseCase(repository), LoadClassesUseCase(repository),
            SaveHistoryUseCase(), ValidateServerUrlUseCase(), settings, "http://localhost:8000", photos,
        )
    }

    private class MemoryPhotos : LesionPhotoStore {
        val deleted = mutableListOf<String>()
        override fun save(photoId: String, bytes: ByteArray) = Unit
        override fun read(photoId: String): ByteArray? = null
        override fun delete(photoId: String) { deleted += photoId }
    }

    private class MemorySettings(var data: AppData = AppData()) : SettingsRepository {
        override fun load(): AppData = data
        override fun save(data: AppData) { this.data = data }
    }
}
