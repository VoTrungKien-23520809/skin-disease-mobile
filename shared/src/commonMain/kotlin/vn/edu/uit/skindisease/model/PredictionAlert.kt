package vn.edu.uit.skindisease.model

internal val PredictResponse.alertTitle: String?
    get() = recommendation?.takeUnless { it.level == "reference" }?.title

/** Shown next to "this does not look like a skin photo". Low confidence alone is expected there, so it stays out. */
internal val PredictResponse.rejectedInputAlert: Recommendation?
    get() = if (!malignantInTop3) null else Recommendation(
        level = "see_doctor_soon",
        title = "Nếu đây đúng là ảnh da, đừng bỏ qua",
        message = "Trong 3 gợi ý có nhóm ác tính hoặc tiền ung thư đạt ngưỡng cảnh báo. " +
            "Hãy bấm “Vẫn xem kết quả” và đi khám da liễu sớm.",
    )

/** The clinical model ranks by SVM votes, so a lower group can carry a higher score. Say so instead of looking wrong. */
fun rankingNote(probabilities: List<Double>): String? =
    if (probabilities.zipWithNext().none { (first, next) -> next > first }) null
    else "Thứ tự gợi ý dựa trên phiếu bầu của mô hình SVM, nên điểm phần trăm có thể không giảm dần."

// The API flags the whole top three. Match alert_rule.py per row, before rounding for display.
// Recommendation and low-confidence messages always come from the API.
internal fun PredictionItem.shouldHighlightAlert(mode: String, malignantInTop3: Boolean): Boolean {
    if (!malignantInTop3 || !malignant) return false
    val threshold = if (mode == AnalysisMode.Dermoscopy.apiValue && targetName == "mel") 0.07 else 0.15
    return probability >= threshold
}
