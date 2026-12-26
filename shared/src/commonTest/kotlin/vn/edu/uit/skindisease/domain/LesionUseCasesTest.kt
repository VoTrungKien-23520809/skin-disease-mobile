package vn.edu.uit.skindisease.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import vn.edu.uit.skindisease.data.LocalSettingsRepository
import vn.edu.uit.skindisease.domain.usecase.addLesionRecord
import vn.edu.uit.skindisease.domain.usecase.isTracked
import vn.edu.uit.skindisease.domain.usecase.removeLesionRecord
import vn.edu.uit.skindisease.model.AppData
import vn.edu.uit.skindisease.model.InputInfo
import vn.edu.uit.skindisease.model.ModelInfo
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.PredictionItem
import vn.edu.uit.skindisease.model.Recommendation
import vn.edu.uit.skindisease.model.UsageScope
import vn.edu.uit.skindisease.storage.AppStorage

class LesionUseCasesTest {
    @Test
    fun newLesionThenFollowUpStaysInTimeOrder() {
        val first = AppData().addLesionRecord(result("b"), "p2", 200, null, "  Nốt ở tay  ", " ngứa ")
        val lesion = first.lesions.single()
        assertEquals("Nốt ở tay", lesion.name)
        assertEquals("ngứa", lesion.records.single().note)
        val second = first.addLesionRecord(result("a"), "p1", 100, lesion.id, "bỏ qua", "")
        assertEquals(listOf("a", "b"), second.lesions.single().records.map { it.id })
        assertEquals("Nốt ở tay", second.lesions.single().name)
    }

    @Test
    fun sameResultIsNotAddedTwice() {
        val data = AppData().addLesionRecord(result("a"), "p1", 1, null, "A", "")
        assertTrue(data.isTracked(result("a")))
        assertSame(data, data.addLesionRecord(result("a"), "p2", 2, null, "B", ""))
    }

    @Test
    fun blankNameOrDeletedLesionCreatesANamedLesion() {
        val data = AppData().addLesionRecord(result("a"), "p1", 1, "gone", " ", "x".repeat(900))
        assertEquals("Tổn thương 1", data.lesions.single().name)
        assertEquals(500, data.lesions.single().records.single().note.length)
    }

    @Test
    fun recordKeepsTheAlertShownAtThatTime() {
        val record = AppData().addLesionRecord(result("a"), "p1", 1, null, "A", "").lesions.single().records.single()
        assertEquals(listOf(false, true), record.topThree.map { it.alert })
        assertEquals("Nên đi khám sớm", record.alertTitle)
    }

    @Test
    fun removingTheLastRecordRemovesOnlyThatLesion() {
        val data = AppData().addLesionRecord(result("a"), "p1", 1, null, "A", "").addLesionRecord(result("b"), "p2", 2, null, "B", "")
        val left = data.removeLesionRecord("p1", "a")
        assertEquals(listOf("B"), left.lesions.map { it.name })
    }

    @Test
    fun savedDataSurvivesReloadAndOldDataStillOpens() {
        val storage = object : AppStorage {
            var value: String? = null
            override fun read() = value
            override fun write(value: String) { this.value = value }
        }
        val data = AppData().addLesionRecord(result("a"), "p1", 1, null, "A", "note")
        LocalSettingsRepository(storage).save(data)
        assertEquals(data, LocalSettingsRepository(storage).load())
        assertTrue(Json.decodeFromString<AppData>("""{"historyEnabled":true}""").lesions.isEmpty())
    }

    private fun result(id: String): PredictResponse {
        val nv = PredictionItem(5, "nv", "Nốt ruồi", 0.8)
        val mel = PredictionItem(4, "mel", "Melanoma", 0.11, malignant = true)
        return PredictResponse(
            requestId = id, mode = "dermoscopy", input = InputInfo("t.jpg", "image/jpeg", 100, 20, 20, "abcdef123456"),
            predictedGroup = nv, topPredictions = listOf(nv, mel), modelConfidence = 0.8, lowConfidence = false,
            confidenceThreshold = 0.5, malignantInTop3 = true, recommendation = Recommendation("see_doctor_soon", "Nên đi khám sớm", ""),
            model = ModelInfo("test", "checkpoint"), usageScope = UsageScope("image", false, "Research only"), warning = "Research only",
        )
    }
}
