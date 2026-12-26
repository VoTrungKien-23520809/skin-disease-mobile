package vn.edu.uit.skindisease.model

enum class CropHandle(val left: Boolean, val top: Boolean, val right: Boolean, val bottom: Boolean) {
    TopLeft(true, true, false, false), TopRight(false, true, true, false),
    BottomLeft(true, false, false, true), BottomRight(false, false, true, true),
    Left(true, false, false, false), Top(false, true, false, false),
    Right(false, false, true, false), Bottom(false, false, false, true),
    Move(false, false, false, false),
}

/** Crop selection as fractions (0..1) of the upright image. */
data class CropRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    /** Moves the dragged sides, keeping the selection inside the image and above the minimum size. */
    fun drag(handle: CropHandle, dx: Float, dy: Float, minWidth: Float, minHeight: Float): CropRect {
        if (handle == CropHandle.Move) {
            val x = dx.coerceIn(-left, maxOf(-left, 1f - right))
            val y = dy.coerceIn(-top, maxOf(-top, 1f - bottom))
            return CropRect(left + x, top + y, right + x, bottom + y)
        }
        return CropRect(
            left = if (handle.left) (left + dx).coerceIn(0f, maxOf(0f, right - minWidth)) else left,
            top = if (handle.top) (top + dy).coerceIn(0f, maxOf(0f, bottom - minHeight)) else top,
            right = if (handle.right) (right + dx).coerceIn(minOf(1f, left + minWidth), 1f) else right,
            bottom = if (handle.bottom) (bottom + dy).coerceIn(minOf(1f, top + minHeight), 1f) else bottom,
        )
    }

    /** Pixel bounds [left, top, width, height], always at least one pixel and inside the image. */
    fun toPixels(imageWidth: Int, imageHeight: Int): IntArray {
        val x = (left * imageWidth).toInt().coerceIn(0, imageWidth - 1)
        val y = (top * imageHeight).toInt().coerceIn(0, imageHeight - 1)
        val r = kotlin.math.ceil(right * imageWidth).toInt().coerceIn(x + 1, imageWidth)
        val b = kotlin.math.ceil(bottom * imageHeight).toInt().coerceIn(y + 1, imageHeight)
        return intArrayOf(x, y, r - x, b - y)
    }

    companion object {
        val Full = CropRect(0f, 0f, 1f, 1f)
        val Default = CropRect(.08f, .08f, .92f, .92f)

        fun centerSquare(imageWidth: Int, imageHeight: Int): CropRect {
            val side = minOf(imageWidth, imageHeight).toFloat()
            val x = (1f - side / imageWidth) / 2
            val y = (1f - side / imageHeight) / 2
            return CropRect(x, y, 1f - x, 1f - y)
        }
    }
}
