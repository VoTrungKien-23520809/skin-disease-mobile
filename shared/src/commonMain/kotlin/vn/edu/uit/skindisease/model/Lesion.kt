package vn.edu.uit.skindisease.model

import kotlinx.serialization.Serializable

/** One analyzed photo of a tracked lesion. The result is a snapshot and is never reclassified. */
@Serializable
data class LesionRecord(
    val id: String,
    val photoId: String,
    val createdAtMillis: Long,
    val mode: String,
    val modelName: String,
    val confidence: Double,
    val lowConfidence: Boolean = false,
    val topThree: List<LesionPrediction> = emptyList(),
    val alertTitle: String? = null,
    val note: String = "",
)

@Serializable
data class LesionPrediction(val name: String, val probability: Double, val alert: Boolean = false)

/** Records are kept oldest first. */
@Serializable
data class Lesion(
    val id: String,
    val name: String,
    val createdAtMillis: Long,
    val records: List<LesionRecord> = emptyList(),
)
