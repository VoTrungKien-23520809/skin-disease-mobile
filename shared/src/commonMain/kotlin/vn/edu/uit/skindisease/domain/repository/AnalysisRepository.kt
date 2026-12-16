package vn.edu.uit.skindisease.domain.repository

import vn.edu.uit.skindisease.model.AnalysisMode
import vn.edu.uit.skindisease.model.ClassesResponse
import vn.edu.uit.skindisease.model.HealthResponse
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.SelectedImage

/** Contract owned by the domain layer; the transport is an implementation detail. */
interface AnalysisRepository {
    suspend fun analyze(serverUrl: String, image: SelectedImage, mode: AnalysisMode): PredictResponse
    suspend fun health(serverUrl: String): HealthResponse
    suspend fun classes(serverUrl: String, mode: AnalysisMode): ClassesResponse
}
