package vn.edu.uit.skindisease.storage

/** Photos the user chose to keep for tracking. Implementations use app-private storage. */
interface LesionPhotoStore {
    fun save(photoId: String, bytes: ByteArray)
    fun read(photoId: String): ByteArray?
    fun delete(photoId: String)
}
