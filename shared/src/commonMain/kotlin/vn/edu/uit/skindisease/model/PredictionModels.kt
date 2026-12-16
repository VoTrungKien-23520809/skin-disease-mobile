package vn.edu.uit.skindisease.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PredictionItem(
    @SerialName("class_id") val classId: Int,
    @SerialName("target_name") val targetName: String,
    @SerialName("display_name_vi") val displayNameVi: String,
    val probability: Double,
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
)

@Serializable
data class HealthResponse(
    val status: String,
    @SerialName("model_loaded") val modelLoaded: Boolean,
    val model: ModelInfo,
    @SerialName("class_count") val classCount: Int,
)

@Serializable
data class ClassInfo(
    @SerialName("class_id") val classId: Int,
    @SerialName("target_name") val targetName: String,
    @SerialName("display_name_vi") val displayNameVi: String,
)

@Serializable
data class ClassesResponse(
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
data class PredictResponse(
    @SerialName("request_id") val requestId: String,
    val input: InputInfo,
    @SerialName("predicted_group") val predictedGroup: PredictionItem,
    @SerialName("top_predictions") val topPredictions: List<PredictionItem>,
    @SerialName("model_confidence") val modelConfidence: Double,
    @SerialName("raw_model_confidence") val rawModelConfidence: Double? = null,
    @SerialName("confidence_kind") val confidenceKind: String = "raw_softmax",
    @SerialName("low_confidence") val lowConfidence: Boolean,
    @SerialName("confidence_threshold") val confidenceThreshold: Double,
    val model: ModelInfo,
    @SerialName("usage_scope") val usageScope: UsageScope,
    val warning: String,
    val explanation: ExplanationInfo? = null,
)
