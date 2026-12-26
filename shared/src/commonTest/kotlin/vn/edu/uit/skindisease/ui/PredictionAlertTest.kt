package vn.edu.uit.skindisease.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import vn.edu.uit.skindisease.model.PredictionItem
import vn.edu.uit.skindisease.model.shouldHighlightAlert

class PredictionAlertTest {
    private fun row(name: String, p: Double) = PredictionItem(0, name, name, p, malignant = true)

    @Test fun dermoscopyMelUsesInclusiveSevenPercentBeforeDisplayRounding() {
        assertFalse(row("mel", 0.06999).shouldHighlightAlert("dermoscopy", true))
        for (p in listOf(0.07, 0.10, 0.1499, 0.15, 0.90)) {
            assertTrue(row("mel", p).shouldHighlightAlert("dermoscopy", true))
        }
    }

    @Test fun otherLabelsAndClinicalKeepFifteenPercentEvenWhenAnotherRowTriggersAlert() {
        for ((mode, name) in listOf("dermoscopy" to "bcc", "dermoscopy" to "akiec",
            "clinical" to "mel", "clinical" to "melanoma_skin_cancer_nevi_moles")) {
            assertFalse(row(name, 0.14999).shouldHighlightAlert(mode, true))
            assertTrue(row(name, 0.15).shouldHighlightAlert(mode, true))
        }
    }

    @Test fun serverFlagAndMalignantLabelAreBothRequired() {
        assertFalse(row("mel", 0.10).shouldHighlightAlert("dermoscopy", false))
        assertFalse(row("nv", 0.8).copy(malignant = false).shouldHighlightAlert("dermoscopy", true))
    }
}
