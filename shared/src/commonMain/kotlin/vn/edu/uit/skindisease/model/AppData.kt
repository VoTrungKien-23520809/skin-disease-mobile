package vn.edu.uit.skindisease.model

import kotlinx.serialization.Serializable

@Serializable
data class HistoryEntry(
    val id: String,
    val createdAtMillis: Long,
    val groupName: String,
    val modelName: String,
    val confidence: Double,
    val imageHashPrefix: String,
    val confidenceKind: String = "raw_softmax",
    val mode: String = "clinical",
    val lowConfidence: Boolean = false,
    val topThree: List<String> = emptyList(),
    // Snapshot of the original response. Never reclassify old results using newer thresholds.
    val alertRows: List<Int> = emptyList(),
    val alertTitle: String? = null,
)

@Serializable
data class AppData(
    val serverUrl: String = "",
    val accessKey: String = "",
    val historyEnabled: Boolean = false,
    val consentAcknowledged: Boolean = false,
    val imageOnboardingSeen: Boolean = false,
    val lastMode: String = "clinical",
    val history: List<HistoryEntry> = emptyList(),
    val lesions: List<Lesion> = emptyList(),
)
