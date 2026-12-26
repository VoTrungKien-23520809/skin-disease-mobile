package vn.edu.uit.skindisease.domain.usecase

import vn.edu.uit.skindisease.domain.repository.AnalysisRepository
import vn.edu.uit.skindisease.model.AnalysisMode
import vn.edu.uit.skindisease.model.AppData
import vn.edu.uit.skindisease.model.HistoryEntry
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.model.alertTitle
import vn.edu.uit.skindisease.model.shouldHighlightAlert
import vn.edu.uit.skindisease.storage.currentTimeMillis

class AnalyzeImageUseCase(private val repository: AnalysisRepository) {
    suspend operator fun invoke(serverUrl: String, image: SelectedImage, mode: AnalysisMode): PredictResponse {
        require(image.bytes.isNotEmpty() && image.bytes.size <= 10 * 1024 * 1024) {
            "Ảnh không hợp lệ hoặc vượt quá 10 MB."
        }
        return repository.analyze(serverUrl, image, mode)
    }
}

class CheckServerUseCase(private val repository: AnalysisRepository) {
    suspend operator fun invoke(serverUrl: String) = repository.health(serverUrl)
}

class LoadClassesUseCase(private val repository: AnalysisRepository) {
    suspend operator fun invoke(serverUrl: String, mode: AnalysisMode) = repository.classes(serverUrl, mode)
}

class SaveHistoryUseCase {
    operator fun invoke(data: AppData, result: PredictResponse): AppData {
        if (!data.historyEnabled) return data
        val topThree = result.topPredictions.take(3)
        val entry = HistoryEntry(
            id = result.requestId,
            createdAtMillis = currentTimeMillis(),
            groupName = result.predictedGroup.displayNameVi,
            modelName = result.model.name,
            confidence = result.modelConfidence,
            imageHashPrefix = result.input.sha256.take(12),
            confidenceKind = result.confidenceKind,
            mode = result.mode,
            lowConfidence = result.lowConfidence,
            topThree = topThree.map {
                "${it.displayNameVi}|${it.probability}"
            },
            alertTitle = result.alertTitle,
            alertRows = topThree.indices.filter {
                topThree[it].shouldHighlightAlert(result.mode, result.malignantInTop3)
            },
        )
        return data.copy(history = (listOf(entry) + data.history).distinctBy { it.id }.take(50))
    }
}

class ValidateServerUrlUseCase {
    operator fun invoke(value: String): String? {
        val candidate = value.trim().trimEnd('/')
        val authority = candidate.substringAfter("://", "")
        return candidate.takeIf {
            (it.startsWith("http://") || it.startsWith("https://")) &&
                authority.isNotBlank() && !authority.startsWith('/') &&
                !it.any(Char::isWhitespace)
        }
    }
}

/** An access key must not cross a network unencrypted. Plain HTTP is only for this machine or the emulator host. */
fun sendsKeyInClear(serverUrl: String, accessKey: String): Boolean {
    if (accessKey.isBlank() || !serverUrl.startsWith("http://")) return false
    val host = serverUrl.removePrefix("http://").substringBefore('/').substringAfterLast('@').substringBefore(':')
    return host !in setOf("localhost", "127.0.0.1", "10.0.2.2")
}
