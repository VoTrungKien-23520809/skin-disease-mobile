package vn.edu.uit.skindisease.model

data class SelectedImage(
    val bytes: ByteArray,
    val filename: String,
    val mimeType: String,
    val qualityIssue: ImageQualityIssue? = null,
)
