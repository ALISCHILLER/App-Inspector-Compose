package com.msa.appinspector.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * افزونه‌های کاتلین برای تسهیل کار با Context و Activity
 */
object Extensions {

    /**
     * افزونه برای باز کردن تنظیمات اپلیکیشن
     */
    fun AppCompatActivity.openAppSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
        )
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    /**
     * افزونه برای دریافت دسترسی روت
     */
    fun AppCompatActivity.requestRootAccess(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        lifecycleScope.launch {
            val hasRoot = com.msa.appinspector.core.root.RootUtils.isRooted()
            if (hasRoot) {
                onSuccess()
            } else {
                onFailure("Device is not rooted")
            }
        }
    }

    /**
     * افزونه برای نمایش دیالوگ هشدار
     */
    fun AppCompatActivity.showWarningDialog(
        title: String,
        message: String,
        positiveAction: () -> Unit,
        negativeAction: (() -> Unit)? = null
    ) {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle(title)
        builder.setMessage(message)
        builder.setPositiveButton(android.R.string.ok) { _, _ -> positiveAction() }

        if (negativeAction != null) {
            builder.setNegativeButton(android.R.string.cancel) { _, _ -> negativeAction() }
        }

        builder.show()
    }

    /**
     * افزونه برای اجرای یک عمل پس از تأخیر
     */
    fun AppCompatActivity.runAfterDelay(delayMillis: Long, block: () -> Unit) {
        lifecycleScope.launch {
            delay(delayMillis)
            block()
        }
    }

    /**
     * افزونه برای دریافت دسترسی‌های مورد نیاز
     */
    fun AppCompatActivity.requestPermissions(
        permissions: Array<String>,
        onGranted: () -> Unit,
        onDenied: () -> Unit
    ) {
        val launcher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            val allGranted = results.values.all { it }
            if (allGranted) {
                onGranted()
            } else {
                onDenied()
            }
        }
        launcher.launch(permissions)
    }

    /**
     * افزونه برای دریافت دسترسی‌های مورد نیاز در Fragment
     */
    fun Fragment.requestPermissions(
        permissions: Array<String>,
        onGranted: () -> Unit,
        onDenied: () -> Unit
    ) {
        val launcher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            val allGranted = results.values.all { it }
            if (allGranted) {
                onGranted()
            } else {
                onDenied()
            }
        }
        launcher.launch(permissions)
    }

    /**
     * افزونه برای دریافت دسترسی‌های مورد نیاز با توضیحات
     */
    fun AppCompatActivity.requestPermissionsWithRationale(
        permissions: Array<String>,
        rationaleMessage: String,
        onGranted: () -> Unit,
        onDenied: () -> Unit
    ) {
        val shouldShowRationale = permissions.any { shouldShowRequestPermissionRationale(it) }

        if (shouldShowRationale) {
            showWarningDialog(
                "Permission Required",
                rationaleMessage,
                positiveAction = {
                    requestPermissions(permissions, onGranted, onDenied)
                }
            )
        } else {
            requestPermissions(permissions, onGranted, onDenied)
        }
    }

    /**
     * افزونه برای دریافت دسترسی‌های مورد نیاز با توضیحات در Fragment
     */
    fun Fragment.requestPermissionsWithRationale(
        permissions: Array<String>,
        rationaleMessage: String,
        onGranted: () -> Unit,
        onDenied: () -> Unit
    ) {
        val shouldShowRationale = permissions.any { shouldShowRequestPermissionRationale(it) }

        if (shouldShowRationale) {
            requireActivity().showWarningDialog(
                "Permission Required",
                rationaleMessage,
                positiveAction = {
                    requestPermissions(permissions, onGranted, onDenied)
                }
            )
        } else {
            requestPermissions(permissions, onGranted, onDenied)
        }
    }

    /**
     * افزونه برای اجرای یک عمل در حوزه هم‌زمانی مشخص
     */
    fun AppCompatActivity.launchInScope(scope: CoroutineScope, block: suspend CoroutineScope.() -> Unit) {
        scope.launch {
            block()
        }
    }

    /**
     * افزونه برای اجرای یک عمل در حوزه هم‌زمانی مشخص در Fragment
     */
    fun Fragment.launchInScope(scope: CoroutineScope, block: suspend CoroutineScope.() -> Unit) {
        scope.launch {
            block()
        }
    }

    /**
     * افزونه برای بررسی دسترسی به اینترنت
     */
    fun Context.hasInternetConnection(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        return connectivityManager.activeNetwork != null
    }

    /**
     * افزونه برای بررسی نسخه اندروید
     */
    fun isAtLeastApiLevel(apiLevel: Int): Boolean {
        return Build.VERSION.SDK_INT >= apiLevel
    }
}