// Punto di ingresso Android: contiene solo l'Activity, tutta l'interfaccia sta in :shared-ui.
// Con AGP 9 il supporto a Kotlin è già incluso, quindi non serve il plugin kotlin-android.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "io.github.michelelopsdev.zmachinerebirth"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "io.github.michelelopsdev.zmachinerebirth"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0-test"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":shared-ui"))
    implementation(project(":content-pack"))
    implementation(libs.androidx.activity.compose)
}
