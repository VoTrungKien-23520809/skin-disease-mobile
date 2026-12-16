package vn.edu.uit.skindisease.data

import kotlinx.serialization.json.Json
import vn.edu.uit.skindisease.domain.repository.SettingsRepository
import vn.edu.uit.skindisease.model.AppData
import vn.edu.uit.skindisease.storage.AppStorage

class LocalSettingsRepository(private val storage: AppStorage) : SettingsRepository {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    override fun load(): AppData = runCatching {
        storage.read()?.let { json.decodeFromString<AppData>(it) } ?: AppData()
    }.getOrDefault(AppData())

    override fun save(data: AppData) {
        storage.write(json.encodeToString(data))
    }
}
