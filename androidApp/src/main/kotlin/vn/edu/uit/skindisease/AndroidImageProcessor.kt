package vn.edu.uit.skindisease

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.provider.OpenableColumns
import androidx.exifinterface.media.ExifInterface
import vn.edu.uit.skindisease.model.CropRect
import vn.edu.uit.skindisease.model.ImageQuality
import vn.edu.uit.skindisease.model.SelectedImage
import java.io.ByteArrayOutputStream

/** Produces a bounded, upright JPEG without the source photo's EXIF metadata. */
class AndroidImageProcessor(private val context: Context) {
    fun load(uri: Uri): SelectedImage {
        val sourceSize = context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getLong(0) else -1L
        } ?: -1L
        require(sourceSize <= 40L * 1024 * 1024 || sourceSize < 0) {
            "Ảnh nguồn vượt quá 40 MB. Hãy chọn ảnh khác."
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val boundsStream = context.contentResolver.openInputStream(uri) ?: error("Không thể mở ảnh.")
        boundsStream.use { BitmapFactory.decodeStream(it, null, bounds) }
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "File không phải ảnh hợp lệ." }
        require(bounds.outWidth.toLong() * bounds.outHeight <= 100_000_000L) { "Kích thước ảnh quá lớn." }

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > 1600 || bounds.outHeight / sampleSize > 1600) {
            sampleSize *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: error("Không thể giải mã ảnh này.")
        val orientation = runCatching {
            context.contentResolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        val upright = orient(bitmap, orientation)
        val name = sourceName(uri).substringBeforeLast('.').ifBlank { "skin-image" } + ".jpg"
        return encode(upright, name)
    }

    fun rotateRight(image: SelectedImage): SelectedImage {
        val bitmap = decode(image.bytes)
        val matrix = Matrix().apply { postRotate(90f) }
        return encode(Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true), image.filename)
    }

    fun crop(image: SelectedImage, rect: CropRect): SelectedImage {
        val bitmap = decode(image.bytes)
        val (left, top, width, height) = rect.toPixels(bitmap.width, bitmap.height)
        return encode(Bitmap.createBitmap(bitmap, left, top, width, height), image.filename)
    }

    private fun decode(bytes: ByteArray): Bitmap =
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: error("Không thể mở ảnh đã chọn.")

    private fun orient(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.postRotate(90f); matrix.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.postRotate(270f); matrix.postScale(-1f, 1f) }
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun encode(bitmap: Bitmap, filename: String): SelectedImage {
        val output = ByteArrayOutputStream()
        check(bitmap.compress(Bitmap.CompressFormat.JPEG, 88, output)) { "Không thể chuẩn hóa ảnh." }
        require(output.size() <= 10 * 1024 * 1024) { "Ảnh sau xử lý vẫn vượt quá 10 MB. Hãy chọn ảnh khác." }
        return SelectedImage(output.toByteArray(), filename, "image/jpeg", assess(bitmap))
    }

    private fun assess(bitmap: Bitmap) = IntArray(bitmap.width * bitmap.height).let { pixels ->
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        ImageQuality.assess(pixels, bitmap.width, bitmap.height)
    }

    private fun sourceName(uri: Uri): String {
        return context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) cursor.getString(index) else null
            } else {
                null
            }
        } ?: "skin-image.jpg"
    }
}
