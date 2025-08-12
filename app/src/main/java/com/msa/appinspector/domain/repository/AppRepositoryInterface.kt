package com.msa.appinspector.domain.repository

import com.msa.appinspector.domain.model.AppInfo

interface AppRepositoryInterface {
    fun getInstalledApps(): List<AppInfo>
}