package vn.edu.uit.skindisease.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.edu.uit.skindisease.domain.repository.AnalysisRepository
import vn.edu.uit.skindisease.model.AnalysisMode
import vn.edu.uit.skindisease.model.ClassesResponse
import vn.edu.uit.skindisease.model.HealthResponse
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.network.SkinDiseaseApi

/** One short-lived client per operation avoids sharing a mutable base URL across requests. */
class RemoteAnalysisRepository(private val accessKey: () -> String = { "" }) : AnalysisRepository {
    override suspend fun analyze(serverUrl: String, image: SelectedImage, mode: AnalysisMode): PredictResponse = withContext(Dispatchers.Default) {
        val api = SkinDiseaseApi(serverUrl, accessKey())
        try { api.predict(image, mode) } finally { api.close() }
    }

    override suspend fun health(serverUrl: String): HealthResponse = withContext(Dispatchers.Default) {
        val api = SkinDiseaseApi(serverUrl, accessKey())
        // /health is public, so a protected route confirms that the access key works.
        try { api.health().also { api.classes(AnalysisMode.Clinical) } } finally { api.close() }
    }

    override suspend fun classes(serverUrl: String, mode: AnalysisMode): ClassesResponse = withContext(Dispatchers.Default) {
        val api = SkinDiseaseApi(serverUrl, accessKey())
        try { api.classes(mode) } finally { api.close() }
    }
}
