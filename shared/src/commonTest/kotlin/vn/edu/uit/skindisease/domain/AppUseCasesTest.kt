package vn.edu.uit.skindisease.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import vn.edu.uit.skindisease.domain.repository.AnalysisRepository
import vn.edu.uit.skindisease.domain.usecase.AnalyzeImageUseCase
import vn.edu.uit.skindisease.domain.usecase.SaveHistoryUseCase
import vn.edu.uit.skindisease.domain.usecase.ValidateServerUrlUseCase
import vn.edu.uit.skindisease.model.AppData
import vn.edu.uit.skindisease.model.ClassesResponse
import vn.edu.uit.skindisease.model.HealthResponse
import vn.edu.uit.skindisease.model.HistoryEntry
import vn.edu.uit.skindisease.model.InputInfo
import vn.edu.uit.skindisease.model.ModelInfo
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.PredictionItem
import vn.edu.uit.skindisease.model.Recommendation
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.model.UsageScope
import vn.edu.uit.skindisease.model.rankingNote
import vn.edu.uit.skindisease.model.rejectedInputAlert
import vn.edu.uit.skindisease.ui.shareText

class AppUseCasesTest {
    @Test
    fun serverUrlIsNormalizedAndInvalidSchemesAreRejected() {
        val useCase = ValidateServerUrlUseCase()
        assertEquals("http://10.0.2.2:8000", useCase("  http://10.0.2.2:8000/ "))
        assertNull(useCase("file:///tmp/image.jpg"))
        assertNull(useCase("http://"))
        assertNull(useCase("http://bad host:8000"))
    }

    @Test
    fun analyzeRejectsEmptyAndOversizedImagesBeforeNetwork() {
        runBlocking {
            val repository = object : AnalysisRepository {
                override suspend fun analyze(serverUrl: String, image: SelectedImage, mode: vn.edu.uit.skindisease.model.AnalysisMode): PredictResponse =
                    error("Network must not be called")
                override suspend fun health(serverUrl: String): HealthResponse = error("Unexpected")
                override suspend fun classes(serverUrl: String, mode: vn.edu.uit.skindisease.model.AnalysisMode): ClassesResponse = error("Unexpected")
            }
            val useCase = AnalyzeImageUseCase(repository)
            assertFailsWith<IllegalArgumentException> {
                useCase("http://server", SelectedImage(byteArrayOf(), "empty.jpg", "image/jpeg"), vn.edu.uit.skindisease.model.AnalysisMode.Clinical)
            }
            assertFailsWith<IllegalArgumentException> {
                useCase("http://server", SelectedImage(ByteArray(10 * 1024 * 1024 + 1), "big.jpg", "image/jpeg"), vn.edu.uit.skindisease.model.AnalysisMode.Clinical)
            }
        }
    }

    @Test
    fun historyIsOptionalDeduplicatedAndBounded() {
        val useCase = SaveHistoryUseCase()
        val disabled = AppData(historyEnabled = false)
        assertTrue(useCase(disabled, result("one")).history.isEmpty())

        var data = AppData(historyEnabled = true)
        repeat(52) { data = useCase(data, result("id-$it")) }
        assertEquals(50, data.history.size)
        assertEquals("id-51", data.history.first().id)
        data = useCase(data, result("id-51"))
        assertEquals(50, data.history.size)
        assertEquals("raw_softmax", data.history.first().confidenceKind)
    }

    @Test
    fun historyRecordsCalibrationAndReadsOlderEntries() {
        val calibrated = result("calibrated").copy(confidenceKind = "temperature_scaled")
        val saved = SaveHistoryUseCase()(AppData(historyEnabled = true), calibrated)
        assertEquals("temperature_scaled", saved.history.single().confidenceKind)

        val oldJson = """{"id":"old","createdAtMillis":1,"groupName":"Mụn","modelName":"convnext_tiny","confidence":0.8,"imageHashPrefix":"abc"}"""
        val oldEntry = Json.decodeFromString<HistoryEntry>(oldJson)
        assertEquals("raw_softmax", oldEntry.confidenceKind)
        assertTrue(oldEntry.alertRows.isEmpty())
        assertNull(oldEntry.alertTitle)
    }

    @Test
    fun warningSurvivesSavingAndSharingWhenMelIsSecond() {
        val nv = PredictionItem(5, "nv", "Nốt ruồi", 0.8)
        val mel = PredictionItem(4, "mel", "Melanoma", 0.11, malignant = true)
        val bcc = PredictionItem(1, "bcc", "BCC", 0.09, malignant = true)
        val title = "Nên đi khám sớm"
        val response = result("mixed").copy(
            mode = "dermoscopy", predictedGroup = nv, malignantInTop3 = true,
            topPredictions = listOf(nv, mel, bcc), recommendation = Recommendation("early", title, ""),
        )
        val entry = SaveHistoryUseCase()(AppData(historyEnabled = true), response).history.single()
        assertEquals(listOf(1), entry.alertRows)
        assertEquals(title, entry.alertTitle)
        assertTrue(title in response.shareText())
        assertTrue(title !in result("plain").shareText())
    }

    @Test
    fun rejectedPhotoStillShowsMalignantAlertButNotPlainUncertainty() {
        val unsure = result("unsure").copy(lowConfidence = true,
            recommendation = Recommendation("see_doctor", "Chưa chắc chắn, nên đi khám", ""))
        assertNull(unsure.rejectedInputAlert)
        for (response in listOf(result("mel"), unsure)) {
            assertEquals("see_doctor_soon", response.copy(malignantInTop3 = true).rejectedInputAlert?.level)
        }
    }

    @Test
    fun rankingNoteAppearsOnlyWhenScoresAreOutOfOrder() {
        assertNull(rankingNote(listOf(0.5, 0.3, 0.3)))
        assertTrue(rankingNote(listOf(0.139, 0.151, 0.087)) != null)
    }

    private fun result(id: String): PredictResponse {
        val group = PredictionItem(0, "acne_rosacea", "Mụn và Rosacea", 0.8)
        return PredictResponse(
            requestId = id,
            input = InputInfo("test.jpg", "image/jpeg", 100, 20, 20, "abcdef123456"),
            predictedGroup = group,
            topPredictions = listOf(group),
            modelConfidence = 0.8,
            lowConfidence = false,
            confidenceThreshold = 0.5,
            model = ModelInfo("test", "checkpoint"),
            usageScope = UsageScope("image", false, "Research only"),
            warning = "Research only",
        )
    }
}
