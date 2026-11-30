plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.chaquo.python")
}
android {
    namespace = "com.studio.python"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.studio.python"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "1.1.0"
        ndk { abiFilters += listOf("arm64-v8a") }
        chaquopy {
            defaultConfig { version = "3.13" }
        }
    }
}
