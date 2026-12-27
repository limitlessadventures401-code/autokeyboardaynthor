plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.autokeyboard.standalone"
    compileSdk = 35
    defaultConfig {
        applicationId = "dev.autokeyboard.standalone"
        minSdk = 26
        targetSdk = 35
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toInt() ?: 1
        versionName = "5.1.0"
    }
    // A permanent key, when GitHub provides one, lets updates install over the old app.
    signingConfigs {
        getByName("debug") {
            System.getenv("KEYSTORE_FILE")?.let {
                storeFile = file(it)
                storePassword = "android"
                keyAlias = "autokeyboard"
                keyPassword = "android"
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
