plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    dependencies {
        implementation("androidx.media3:media3-exoplayer:1.6.1")
        implementation("androidx.media3:media3-ui:1.6.1")
        implementation("androidx.media3:media3-exoplayer-hls:1.6.1")
        implementation("androidx.media3:media3-exoplayer-dash:1.6.1")
    }
}

android {
    namespace = "dz.cinemadz.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "dz.cinemadz.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "2.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
