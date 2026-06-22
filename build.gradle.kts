// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.parcelize) apply false
    alias(libs.plugins.roborazzi) apply false
}

// Перевірка середовища та примусове перевизначення шляху до SDK
val isDocker = System.getenv("ANDROID_HOME") == "/opt/android-sdk"

if (isDocker) {
    extra.set("android.sdk.dir", "/opt/android-sdk")
    System.setProperty("android.home", "/opt/android-sdk")
}