package com.msa.appinspector.domain.repository

import com.msa.appinspector.domain.model.Settings

interface SettingsRepositoryInterface {
    fun getSettings(): Settings
    fun updateSettings(settings: Settings)
}