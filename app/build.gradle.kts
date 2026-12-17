plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.royaltytech.smartkeyboard"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.royaltytech.smartkeyboard"
        minSdk = 21
        targetSdk = 28
        versionCode = 1
        versionName = "2027.1"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
