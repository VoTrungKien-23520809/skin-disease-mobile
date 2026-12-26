package vn.edu.uit.skindisease.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import vn.edu.uit.skindisease.model.PredictResponse
import vn.edu.uit.skindisease.model.HealthResponse
import vn.edu.uit.skindisease.model.ClassesResponse
import vn.edu.uit.skindisease.model.SelectedImage
import vn.edu.uit.skindisease.model.AnalysisMode

class SkinDiseaseApi(
    baseUrl: String = platformApiBaseUrl(),
    private val accessKey: String = "",
) {
    private val baseUrl = baseUrl.trim().trimEnd('/')
    private val client: HttpClient = platformHttpClient {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    explicitNulls = false
                },
            )
        }
        if (accessKey.isNotBlank()) defaultRequest { header("X-API-Key", accessKey) }
        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            requestTimeoutMillis = 60_000
            socketTimeoutMillis = 60_000
        }
    }

    suspend fun health(): HealthResponse {
        val response = client.get("$baseUrl/health")
        if (!response.status.isSuccess()) throw ApiException(response.status.value)
        return response.body()
    }

    suspend fun classes(mode: AnalysisMode): ClassesResponse {
        val response = client.get("$baseUrl/v1/classes?mode=${mode.apiValue}")
        if (!response.status.isSuccess()) throw ApiException(response.status.value)
        return response.body()
    }

    suspend fun predict(image: SelectedImage, mode: AnalysisMode): PredictResponse {
        val safeFilename = image.filename
            .replace('"', '_')
            .replace('\r', '_')
            .replace('\n', '_')
        val response = client.post("$baseUrl/v1/explain?mode=${mode.apiValue}") {
            setBody(
                MultiPartFormDataContent(
                    formData {
                        append(
                            key = "file",
                            value = image.bytes,
                            headers = Headers.build {
                                append(HttpHeaders.ContentType, image.mimeType)
                                append(
                                    HttpHeaders.ContentDisposition,
                                    "filename=\"$safeFilename\"",
                                )
                            },
                        )
                    },
                ),
            )
        }
        if (!response.status.isSuccess()) {
            throw ApiException(response.status.value)
        }
        return response.body()
    }

    fun close() {
        client.close()
    }
}

class ApiException(val statusCode: Int) : Exception(
    when (statusCode) {
        400, 415, 422 -> "Ảnh không hợp lệ. Hãy chọn ảnh JPG, PNG hoặc WebP khác."
        401 -> "Máy chủ yêu cầu mã truy cập hợp lệ."
        413 -> "Ảnh quá lớn. Hãy chọn hoặc chụp ảnh có dung lượng nhỏ hơn."
        503 -> "Máy chủ đang khởi động mô hình. Hãy thử lại sau."
        else -> "Máy chủ trả về lỗi $statusCode. Hãy thử lại."
    },
)
