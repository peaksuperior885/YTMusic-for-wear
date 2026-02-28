plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.peak885.ytmusic"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.peak885.ytmusic"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    useLibrary("wear-sdk")
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")          // fixes rememberLauncherForActivityResult
    implementation("androidx.wear.compose:compose-navigation:1.3.1")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.wear.compose:compose-material:1.4.1")
    implementation("androidx.wear.compose:compose-foundation:1.4.1")
    implementation("androidx.wear:wear-input:1.2.0")                    // for RemoteInput
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-common:1.4.1")
    implementation("com.github.TeamNewPipe:NewPipeExtractor:v0.26.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("androidx.compose.material3:material3:1.2.0-alpha03") // stable or latest
    implementation("androidx.compose.ui:ui:1.5.0") // your Compose UI version
    implementation("androidx.compose.ui:ui-tooling-preview:1.5.0")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation(libs.compose.material3)
    debugImplementation("androidx.compose.ui:ui-tooling:1.5.0")
    implementation("io.coil-kt:coil-compose:2.4.0") // or latest
}