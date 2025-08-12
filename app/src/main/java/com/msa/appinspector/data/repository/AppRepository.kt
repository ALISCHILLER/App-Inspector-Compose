package com.msa.appinspector.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import com.msa.appinspector.domain.model.AppInfo
import com.msa.appinspector.domain.repository.AppRepositoryInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class AppRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : AppRepositoryInterface {

    override fun getInstalledApps(): List<AppInfo> {
        val packageManager = context.packageManager
        val installedApps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)

        return installedApps
            .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 }
            .map { appInfo ->
                AppInfo(
                    packageName = appInfo.packageName,
                    appName = getApplicationLabel(appInfo),
                    icon = getApplicationIcon(appInfo),
                    isDebuggable = isAppDebuggable(appInfo),
                    isSystemApp = false,
                    versionName = getApplicationVersionName(appInfo.packageName),
                    versionCode = getApplicationVersionCode(appInfo.packageName)
                )
            }
    }

    private fun getApplicationLabel(appInfo: ApplicationInfo): String {
        return try {
            appInfo.loadLabel(context.packageManager).toString()
        } catch (e: Exception) {
            appInfo.packageName
        }
    }

    private fun getApplicationIcon(appInfo: ApplicationInfo): Drawable {
        return try {
            appInfo.loadIcon(context.packageManager)
        } catch (e: Exception) {
            context.getDrawable(android.R.drawable.sym_def_app_icon)!!
        }
    }

    private fun isAppDebuggable(appInfo: ApplicationInfo): Boolean {
        return appInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    }

    private fun getApplicationVersionName(packageName: String): String {
        return try {
            context.packageManager.getPackageInfo(packageName, 0).versionName ?: "Unknown"
        } catch (e: Exception) {
            "Unknown"
        }
    }

    private fun getApplicationVersionCode(packageName: String): Long {
        return try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                context.packageManager.getPackageInfo(packageName, 0).longVersionCode
            } else {
                context.packageManager.getPackageInfo(packageName, 0).versionCode.toLong()
            }
        } catch (e: Exception) {
            0
        }
    }
}