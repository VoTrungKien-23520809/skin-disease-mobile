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
)

@Serializable
data class AppData(
    val serverUrl: String = "",
    val historyEnabled: Boolean = false,
    val consentAcknowledged: Boolean = false,
    val imageOnboardingSeen: Boolean = false,
    val history: List<HistoryEntry> = emptyList(),
)
