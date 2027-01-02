plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.gms.google-services")
    id("com.chaquo.python")
}

val soraApiBaseUrl = (project.findProperty("SORACHAT_API_BASE_URL") as String?)
    ?: System.getenv("SORACHAT_API_BASE_URL")
    ?: "https://sorachat-two.vercel.app"

android {
    namespace = "com.sorachat.app"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.sorachat.app"
        minSdk = 25
        targetSdk = 36
        versionCode = 10000 + (System.getenv("SORA_BUILD_NUMBER")?.toIntOrNull() ?: 1)
        versionName = "1.0.${System.getenv("SORA_BUILD_NUMBER") ?: "1"}"
        ndk {
            abiFilters += listOf(
                "armeabi-v7a",
                "arm64-v8a",
                "x86",
                "x86_64"
            )
        }
        buildConfigField("String", "SORACHAT_API_BASE_URL", "\"${soraApiBaseUrl.trimEnd('/')}\"")
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.webkit:webkit:1.12.1")
    // Terminal Termux (affichage + pseudo-terminal)
    implementation("com.termux.termux-app:terminal-view:0.118.0")
    implementation("com.termux.termux-app:terminal-emulator:0.118.0")

    // Markdown renderer
    implementation("com.mikepenz:multiplatform-markdown-renderer:0.30.0")
    implementation("com.mikepenz:multiplatform-markdown-renderer-m3:0.30.0")
    implementation("com.mikepenz:multiplatform-markdown-renderer-coil2:0.30.0")
    implementation("com.mikepenz:multiplatform-markdown-renderer-code:0.30.0")

    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth")
    debugImplementation("androidx.compose.ui:ui-tooling")
}

// La clé et le mot de passe viennent de l'environnement, jamais du dépôt.
android {
    signingConfigs {
        create("release") {
            System.getenv("SORA_KEYSTORE_FILE")?.let { storeFile = file(it) }
            storePassword = System.getenv("SORA_KEYSTORE_PASSWORD")
            keyAlias = "sora"
            keyPassword = System.getenv("SORA_KEYSTORE_PASSWORD")
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }
}

// Python embarqué. 3.11 est la dernière version compatible avec les appareils 32 bits.
chaquopy {
    defaultConfig {
        version = "3.11"
        pip { install("requests") }
    }
}
