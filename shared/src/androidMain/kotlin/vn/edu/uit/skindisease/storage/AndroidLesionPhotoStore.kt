package vn.edu.uit.skindisease.storage

import android.content.Context
import java.io.File
import java.io.IOException

class AndroidLesionPhotoStore(context: Context) : LesionPhotoStore {
    private val directory = File(context.filesDir, "lesions")

    override fun save(photoId: String, bytes: ByteArray) {
        if (!directory.isDirectory && !directory.mkdirs()) throw IOException("Cannot create the photo folder")
        val target = file(photoId)
        val partial = File(directory, "${target.name}.part")
        try {
            partial.writeBytes(bytes)
            if (!partial.renameTo(target)) throw IOException("Cannot store the photo")
        } finally {
            partial.delete()
        }
    }

    override fun read(photoId: String): ByteArray? = file(photoId).takeIf(File::isFile)?.readBytes()

    override fun delete(photoId: String) {
        file(photoId).delete()
    }

    private fun file(photoId: String): File {
        require(photoId.matches(Regex("[A-Za-z0-9-]{1,64}"))) { "Invalid photo id" }
        return File(directory, "$photoId.jpg")
    }
}
