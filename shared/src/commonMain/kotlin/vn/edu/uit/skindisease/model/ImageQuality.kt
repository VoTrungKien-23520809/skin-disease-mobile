package vn.edu.uit.skindisease.model

import kotlin.math.sqrt

enum class ImageQualityIssue { Dark, Blurry }

/**
 * Advisory check for photos that are too dark or out of focus. It never rejects a photo.
 *
 * Thresholds were measured on 3,152 DermNet, HAM10000, PAD-UFES-20 and SCIN images: 3 originals were
 * flagged, while a Gaussian blur of 3 px (at 512 px) was caught in at least 97.9% of each set and a
 * 70% brightness cut in all of them. Brightness uses the 95th percentile, not the mean, so that dark
 * skin in good light is not reported as a dark photo.
 */
object ImageQuality {
    const val DarkBelow = 80
    const val BlurryBelow = 2.4
    private const val LongSide = 512
    private const val Tiles = 8

    fun assess(argb: IntArray, width: Int, height: Int): ImageQualityIssue? {
        val scale = maxOf(1.0, maxOf(width, height).toDouble() / LongSide)
        val w = maxOf(1, (width / scale).toInt())
        val h = maxOf(1, (height / scale).toInt())
        val luma = downscale(argb, width, height, w, h)
        // Sharpness cannot be judged reliably without light, so darkness is reported first.
        if (brightLevel(luma) < DarkBelow) return ImageQualityIssue.Dark
        if (w < Tiles + 2 || h < Tiles + 2) return null
        return if (sharpness(luma, w, h) < BlurryBelow) ImageQualityIssue.Blurry else null
    }

    /** Area average, so that shrinking a large photo does not create false detail. */
    private fun downscale(argb: IntArray, width: Int, height: Int, w: Int, h: Int): DoubleArray {
        val out = DoubleArray(w * h)
        for (y in 0 until h) for (x in 0 until w) {
            val y0 = (y.toLong() * height / h).toInt()
            val y1 = ((y + 1L) * height / h).toInt()
            val x0 = (x.toLong() * width / w).toInt()
            val x1 = ((x + 1L) * width / w).toInt()
            var sum = 0.0
            for (sy in y0 until y1) for (sx in x0 until x1) {
                val p = argb[sy * width + sx]
                sum += .299 * (p shr 16 and 255) + .587 * (p shr 8 and 255) + .114 * (p and 255)
            }
            out[y * w + x] = sum / ((y1 - y0) * (x1 - x0))
        }
        return out
    }

    private fun brightLevel(luma: DoubleArray): Double {
        val sorted = luma.sortedArray()
        return sorted[((sorted.size - 1) * .95).toInt()]
    }

    /** Laplacian energy of the sharper tiles: a smooth background around a sharp lesion is fine. */
    private fun sharpness(luma: DoubleArray, w: Int, h: Int): Double {
        val lw = w - 2
        val lh = h - 2
        val tiles = DoubleArray(Tiles * Tiles) { index ->
            val row = index / Tiles
            val column = index % Tiles
            var sum = 0.0
            var count = 0
            for (y in row * lh / Tiles + 1..(row + 1) * lh / Tiles) {
                for (x in column * lw / Tiles + 1..(column + 1) * lw / Tiles) {
                    val i = y * w + x
                    val laplacian = luma[i - 1] + luma[i + 1] + luma[i - w] + luma[i + w] - 4 * luma[i]
                    sum += laplacian * laplacian
                    count++
                }
            }
            sqrt(sum / count)
        }
        tiles.sort()
        return tiles[(tiles.size * 9) / 10]
    }
}
