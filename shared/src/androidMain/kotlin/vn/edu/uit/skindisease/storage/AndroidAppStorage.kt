package vn.edu.uit.skindisease.storage

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AndroidAppStorage(context: Context) : AppStorage {
    private val preferences = context.getSharedPreferences("skin_disease_preferences", Context.MODE_PRIVATE)

    override fun read(): String? = preferences.getString("app_data", null)

    override fun write(value: String) {
        preferences.edit().putString("app_data", value).apply()
    }
}

actual fun currentTimeMillis(): Long = System.currentTimeMillis()

actual fun formatLocalDateTime(epochMillis: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("vi-VN")).format(Date(epochMillis))
