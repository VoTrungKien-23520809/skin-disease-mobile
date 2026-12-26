package vn.edu.uit.skindisease.domain.usecase

import vn.edu.uit.skindisease.model.AppData
import vn.edu.uit.skindisease.model.Lesion
import vn.edu.uit.skindisease.model.LesionPrediction
import vn.edu.uit.skindisease.model.LesionRecord
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.alertTitle
import vn.edu.uit.skindisease.model.shouldHighlightAlert

const val MaxLesionNameLength = 60
const val MaxLesionNoteLength = 500

fun AppData.isTracked(result: PredictResponse): Boolean =
    lesions.any { lesion -> lesion.records.any { it.id == result.requestId } }

/** Adds the result to [lesionId], or to a new lesion when it is null or no longer exists. */
fun AppData.addLesionRecord(
    result: PredictResponse, photoId: String, now: Long, lesionId: String?, newName: String, note: String,
): AppData {
    if (isTracked(result)) return this
    val record = LesionRecord(
        id = result.requestId,
        photoId = photoId,
        createdAtMillis = now,
        mode = result.mode,
        modelName = result.model.name,
        confidence = result.modelConfidence,
        lowConfidence = result.lowConfidence,
        topThree = result.topPredictions.take(3).map {
            LesionPrediction(it.displayNameVi, it.probability,
                it.shouldHighlightAlert(result.mode, result.malignantInTop3))
        },
        alertTitle = result.alertTitle,
        note = note.trim().take(MaxLesionNoteLength),
    )
    if (lesions.any { it.id == lesionId }) return copy(lesions = lesions.map {
        if (it.id == lesionId) it.copy(records = (it.records + record).sortedBy(LesionRecord::createdAtMillis)) else it
    })
    val name = newName.trim().take(MaxLesionNameLength).ifBlank { "Tổn thương ${lesions.size + 1}" }
    return copy(lesions = listOf(Lesion(photoId, name, now, listOf(record))) + lesions)
}

/** Removing the last record removes the lesion too. */
fun AppData.removeLesionRecord(lesionId: String, recordId: String): AppData = copy(
    lesions = lesions.map { lesion ->
        if (lesion.id == lesionId) lesion.copy(records = lesion.records.filterNot { it.id == recordId }) else lesion
    }.filterNot { it.id == lesionId && it.records.isEmpty() },
)
