plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.google.android.youtube"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.google.android.youtube"
        minSdk = 26
        targetSdk = 35
        versionCode = 2100000000
        versionName = "21.00.00"
    }

    buildFeatures {
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
