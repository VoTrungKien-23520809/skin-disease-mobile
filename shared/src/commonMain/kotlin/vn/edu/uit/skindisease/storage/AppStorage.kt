package vn.edu.uit.skindisease.storage

interface AppStorage {
    fun read(): String?
    fun write(value: String)
}

object PreviewAppStorage : AppStorage {
    override fun read(): String? = null
    override fun write(value: String) = Unit
}

expect fun currentTimeMillis(): Long
expect fun formatLocalDateTime(epochMillis: Long): String
