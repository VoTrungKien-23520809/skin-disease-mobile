package vn.edu.uit.skindisease.model

internal val PredictResponse.alertTitle: String?
    get() = recommendation?.takeUnless { it.level == "reference" }?.title

// The API flags the whole top three. Match alert_rule.py per row, before rounding for display.
// Recommendation and low-confidence messages always come from the API.
internal fun PredictionItem.shouldHighlightAlert(mode: String, malignantInTop3: Boolean): Boolean {
    if (!malignantInTop3 || !malignant) return false
    val threshold = if (mode == AnalysisMode.Dermoscopy.apiValue && targetName == "mel") 0.07 else 0.15
    return probability >= threshold
}
