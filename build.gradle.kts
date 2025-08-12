// build.gradle.kts
import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import java.util.Properties

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.androidx.navigation.safeargs) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
}

// ایجاد فایل keystore.properties در صورت عدم وجود
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()

tasks.register("createKeystoreProperties") {
    doLast {
        if (!keystorePropertiesFile.exists()) {
            val properties = """
                |keyAlias=myKeyAlias
                |keyPassword=myKeyPassword
                |storeFile=keystore.jks
                |storePassword=myStorePassword
            """.trimMargin()
            keystorePropertiesFile.writeText(properties)
            println("Created keystore.properties file. Please edit it with your signing information.")
        }
    }
}

// راه‌حل صحیح برای نسخه‌های جدید Gradle
afterEvaluate {
    // بررسی و اضافه کردن وابستگی به تمام تسک‌های preBuild مرتبط
    tasks.matching {
        it.name.startsWith("pre") && it.name.endsWith("Build")
    }.configureEach {
        dependsOn("createKeystoreProperties")
    }
}