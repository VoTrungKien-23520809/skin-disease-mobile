package vn.edu.uit.skindisease

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import vn.edu.uit.skindisease.model.AnalysisMode
import vn.edu.uit.skindisease.model.Lesion
import vn.edu.uit.skindisease.model.LesionRecord
import vn.edu.uit.skindisease.model.rankingNote
import vn.edu.uit.skindisease.storage.LesionPhotoStore
import vn.edu.uit.skindisease.storage.formatLocalDateTime
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

/** A4 summary of one tracked lesion for a doctor, written to the app cache. */
class LesionReport(private val context: Context, private val photos: LesionPhotoStore) {
    fun write(lesion: Lesion): File {
        val directory = File(context.cacheDir, "reports").apply { mkdirs() }
        // Another app may still be reading a report that was just shared, so only old ones are removed.
        directory.listFiles()?.filter { System.currentTimeMillis() - it.lastModified() > DAY }?.forEach { it.delete() }
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(Date())
        val file = File(directory, "Derma-theo-doi-$stamp.pdf")
        val document = PdfDocument()
        try {
            Writer(document).run {
                header(lesion)
                lesion.records.forEachIndexed { index, record -> record(index + 1, record) }
                finish()
            }
            file.outputStream().use(document::writeTo)
        } catch (error: Throwable) {
            file.delete()
            throw error
        } finally {
            document.close()
        }
        return file
    }

    private inner class Writer(private val document: PdfDocument) {
        private var number = 0
        private var page: PdfDocument.Page? = null
        private var y = 0f
        private val canvas: Canvas get() = checkNotNull(page).canvas

        fun header(lesion: Lesion) {
            newPage()
            text("Phiếu theo dõi tổn thương da", 20f, bold = true, color = TEAL)
            text(lesion.name, 15f, bold = true, gap = 8f)
            text("${lesion.records.size} ảnh, từ ${date(lesion.records.first())} đến ${date(lesion.records.last())}. " +
                "Phiếu tạo lúc ${formatLocalDateTime(System.currentTimeMillis())}.", 10.5f, color = GRAY)
            text("Họ tên: ........................................................   Ngày sinh: ..............................", 10.5f, gap = 14f)
            text("Kết quả do mô hình nghiên cứu đưa ra, không phải chẩn đoán. Ảnh có thể khác nhau về khoảng cách " +
                "và ánh sáng, và app không đo kích thước tổn thương.", 10.5f, bold = true, gap = 14f)
            y += 12f
        }

        fun record(index: Int, record: LesionRecord) {
            val photo = photo(record.photoId)
            val photoHeight = photo?.let { minOf(PHOTO, PHOTO * it.height / it.width) } ?: 40f
            val lines = buildList {
                add(layout("Lần $index · ${formatLocalDateTime(record.createdAtMillis)}", 12f, TEXT_WIDTH, true))
                add(layout("${AnalysisMode.fromApi(record.mode).label} · ${record.modelName}", 9.5f, TEXT_WIDTH, color = GRAY))
                record.topThree.forEachIndexed { rank, item ->
                    add(layout("${rank + 1}. ${item.name}: ${percent(item.probability)}" +
                        if (item.alert) " (đạt ngưỡng cảnh báo)" else "", 10.5f, TEXT_WIDTH, color = if (item.alert) RED else Color.BLACK))
                }
                rankingNote(record.topThree.map { it.probability })?.let { add(layout(it, 9f, TEXT_WIDTH, color = Color.DKGRAY)) }
                record.alertTitle?.let { add(layout("Khuyến nghị của app: $it", 10.5f, TEXT_WIDTH, true, RED)) }
                if (record.note.isNotBlank()) add(layout("Ghi chú của người dùng: ${record.note}", 10.5f, TEXT_WIDTH))
            }
            val height = max(photoHeight, lines.sumOf { it.height + 4 }.toFloat())
            if (y + height + 24f > BOTTOM) newPage()
            canvas.drawLine(MARGIN, y, WIDTH - MARGIN, y, Paint().apply { color = LINE; strokeWidth = .8f })
            y += 12f
            if (photo != null) {
                val width = photoHeight * photo.width / photo.height
                canvas.drawBitmap(photo, null, RectF(MARGIN, y, MARGIN + width, y + photoHeight), Paint(Paint.FILTER_BITMAP_FLAG))
                photo.recycle()
            } else draw(layout("Không mở được ảnh", 10f, PHOTO.toInt(), color = GRAY), MARGIN, y)
            var lineY = y
            lines.forEach { draw(it, MARGIN + PHOTO + 16f, lineY); lineY += it.height + 4 }
            y += height + 12f
        }

        fun finish() {
            page?.let {
                draw(layout("Derma · Trang $number · Chỉ để tham khảo, không thay thế khám bác sĩ.", 9f,
                    CONTENT, color = GRAY), MARGIN, HEIGHT - 40f)
                document.finishPage(it)
            }
            page = null
        }

        private fun newPage() {
            finish()
            page = document.startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, ++number).create())
            y = MARGIN
        }

        private fun text(value: String, size: Float, bold: Boolean = false, color: Int = Color.BLACK, gap: Float = 6f) {
            val block = layout(value, size, CONTENT, bold, color)
            y += gap
            draw(block, MARGIN, y)
            y += block.height
        }

        private fun draw(block: StaticLayout, x: Float, top: Float) {
            canvas.save()
            canvas.translate(x, top)
            block.draw(canvas)
            canvas.restore()
        }
    }

    private fun layout(value: String, size: Float, width: Int, bold: Boolean = false, color: Int = Color.BLACK): StaticLayout {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
        return StaticLayout.Builder.obtain(value, 0, value.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(0f, 1.1f).build()
    }

    /** PDF bitmaps are stored almost uncompressed, so photos are limited to about 800 px. */
    private fun photo(photoId: String): Bitmap? {
        val bytes = runCatching { photos.read(photoId) }.getOrNull() ?: return null
        val source = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val scale = 800f / max(source.width, source.height)
        if (scale >= 1f) return source
        return Bitmap.createScaledBitmap(source, max(1, (source.width * scale).toInt()),
            max(1, (source.height * scale).toInt()), true).also { if (it !== source) source.recycle() }
    }

    private fun date(record: LesionRecord) = formatLocalDateTime(record.createdAtMillis).substringBefore(' ')
    private fun percent(value: Double) = String.format(Locale.forLanguageTag("vi-VN"), "%.1f%%", value * 100)

    private companion object {
        const val DAY = 24L * 60 * 60 * 1000
        const val WIDTH = 595
        const val HEIGHT = 842
        const val MARGIN = 42f
        const val CONTENT = 511
        const val PHOTO = 170f
        const val TEXT_WIDTH = 325
        const val BOTTOM = HEIGHT - 56f
        val TEAL = Color.rgb(0, 121, 100)
        val GRAY = Color.rgb(90, 100, 105)
        val LINE = Color.rgb(205, 213, 215)
        val RED = Color.rgb(179, 38, 30)
    }
}
