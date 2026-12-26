package vn.edu.uit.skindisease.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PredictionItem(
    @SerialName("class_id") val classId: Int,
    @SerialName("target_name") val targetName: String,
    @SerialName("display_name_vi") val displayNameVi: String,
    val probability: Double,
    val malignant: Boolean = false,
)

@Serializable
data class InputInfo(
    val filename: String,
    @SerialName("content_type") val contentType: String,
    @SerialName("size_bytes") val sizeBytes: Int,
    val width: Int,
    val height: Int,
    val sha256: String,
)

@Serializable
data class UsageScope(
    @SerialName("expected_input") val expectedInput: String,
    @SerialName("healthy_class_available") val healthyClassAvailable: Boolean,
    @SerialName("closed_set_notice") val closedSetNotice: String,
)

@Serializable
data class CalibrationInfo(
    val method: String,
    val temperature: Double,
    @SerialName("fit_split") val fitSplit: String,
    @SerialName("artifact_sha256") val artifactSha256: String,
)

@Serializable
data class ModelInfo(
    val name: String,
    @SerialName("checkpoint_sha256") val checkpointSha256: String,
    @SerialName("validation_macro_f1") val validationMacroF1: Double? = null,
    @SerialName("global_epoch") val globalEpoch: Int? = null,
    val calibration: CalibrationInfo? = null,
    val mode: String = "clinical",
    val dataset: String = "",
    val notebook: String = "",
    @SerialName("image_size") val imageSize: Int? = null,
    val tta: String = "none",
    @SerialName("class_count") val classCount: Int? = null,
    @SerialName("test_accuracy") val testAccuracy: Double? = null,
    @SerialName("test_top3_accuracy") val testTop3Accuracy: Double? = null,
)

@Serializable
data class HealthResponse(
    val status: String,
    @SerialName("model_loaded") val modelLoaded: Boolean,
    val model: ModelInfo,
    val models: List<ModelInfo> = emptyList(),
    @SerialName("class_count") val classCount: Int,
    @SerialName("confidence_threshold") val confidenceThreshold: Double = 0.5,
)

@Serializable
data class ClassInfo(
    @SerialName("class_id") val classId: Int,
    @SerialName("target_name") val targetName: String,
    @SerialName("display_name_vi") val displayNameVi: String,
    val malignant: Boolean = false,
)

@Serializable
data class ClassesResponse(
    val mode: String = "clinical",
    val classes: List<ClassInfo>,
    @SerialName("scope_note") val scopeNote: String,
)

@Serializable
data class ExplanationInfo(
    val method: String,
    @SerialName("target_class_id") val targetClassId: Int,
    @SerialName("target_name") val targetName: String,
    @SerialName("display_name_vi") val displayNameVi: String,
    @SerialName("image_format") val imageFormat: String,
    @SerialName("preview_base64") val previewBase64: String? = null,
    @SerialName("image_base64") val imageBase64: String,
    val width: Int,
    val height: Int,
    @SerialName("interpretation_notice") val interpretationNotice: String,
)

@Serializable
data class Recommendation(
    val level: String,
    val title: String,
    val message: String,
)

/** The server's opinion on whether the photo is the kind of image the model was built for. */
@Serializable
data class InputCheck(
    val accepted: Boolean,
    val title: String = "",
    val message: String = "",
)

@Serializable
data class PredictResponse(
    @SerialName("request_id") val requestId: String,
    val mode: String = "clinical",
    @SerialName("mode_label_vi") val modeLabelVi: String = "",
    val input: InputInfo,
    @SerialName("predicted_group") val predictedGroup: PredictionItem,
    @SerialName("top_predictions") val topPredictions: List<PredictionItem>,
    @SerialName("model_confidence") val modelConfidence: Double,
    @SerialName("raw_model_confidence") val rawModelConfidence: Double? = null,
    @SerialName("confidence_kind") val confidenceKind: String = "raw_softmax",
    @SerialName("input_check") val inputCheck: InputCheck? = null,
    @SerialName("low_confidence") val lowConfidence: Boolean,
    @SerialName("confidence_threshold") val confidenceThreshold: Double,
    @SerialName("malignant_in_top3") val malignantInTop3: Boolean = false,
    val recommendation: Recommendation? = null,
    @SerialName("inference_ms") val inferenceMs: Int? = null,
    val model: ModelInfo,
    @SerialName("usage_scope") val usageScope: UsageScope,
    val warning: String,
    val explanation: ExplanationInfo? = null,
)

/** Hai chế độ chụp: ảnh thường dùng model DermNet, kính soi da dùng model HAM10000. */
enum class AnalysisMode(val apiValue: String, val label: String, val shortDescription: String) {
    Clinical("clinical", "Ảnh chụp thường", "Chụp bằng camera điện thoại · 23 nhóm bệnh da"),
    Dermoscopy("dermoscopy", "Kính soi da", "Ảnh qua kính soi da · 7 loại tổn thương");

    companion object {
        fun fromApi(value: String?): AnalysisMode = entries.firstOrNull { it.apiValue == value } ?: Clinical
    }
}
