package vn.edu.uit.skindisease.model

import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ImageQualityTest {
    private fun image(w: Int, h: Int, gray: (Int, Int) -> Int) =
        IntArray(w * h) { i -> gray(i % w, i / w).coerceIn(0, 255).let { (255 shl 24) or (it shl 16) or (it shl 8) or it } }

    private fun checker(x: Int, y: Int, cell: Int) = (x / cell + y / cell) % 2

    @Test
    fun sharpWellLitPhotoHasNoWarning() =
        assertNull(ImageQuality.assess(image(1200, 900) { x, y -> 120 + 60 * checker(x, y, 12) }, 1200, 900))

    @Test
    fun smoothPhotoIsBlurry() = assertEquals(ImageQualityIssue.Blurry,
        ImageQuality.assess(image(1200, 900) { x, y -> (140 + 40 * sin(x / 90.0) * sin(y / 90.0)).toInt() }, 1200, 900))

    @Test
    fun darkPhotoIsReportedAsDarkEvenWhenSharp() = assertEquals(ImageQualityIssue.Dark,
        ImageQuality.assess(image(800, 800) { x, y -> 15 + 40 * checker(x, y, 12) }, 800, 800))

    @Test
    fun darkSkinWithNormalHighlightsIsNotDark() =
        assertNull(ImageQuality.assess(image(800, 800) { x, y -> if (x < 700) 45 + 15 * checker(x, y, 10) else 130 }, 800, 800))

    @Test
    fun sharpLesionOnSmoothBackgroundIsNotBlurry() =
        assertNull(ImageQuality.assess(image(800, 800) { x, y ->
            if (x in 250..550 && y in 250..550) 90 + 60 * checker(x, y, 10) else 170 }, 800, 800))

    @Test
    fun tinyImagesDoNotCrash() {
        assertNull(ImageQuality.assess(image(1, 1) { _, _ -> 200 }, 1, 1))
        assertNull(ImageQuality.assess(image(4000, 3) { _, _ -> 200 }, 4000, 3))
    }
}
