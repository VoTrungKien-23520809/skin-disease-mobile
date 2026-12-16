package vn.edu.uit.skindisease.domain.repository

import vn.edu.uit.skindisease.model.AppData

interface SettingsRepository {
    fun load(): AppData
    fun save(data: AppData)
}
