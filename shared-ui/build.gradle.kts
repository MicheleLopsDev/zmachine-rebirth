import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Interfaccia condivisa: oggi la usa solo l'app Android, domani anche la versione PC.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    jvm {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }

    android {
        namespace = "io.github.michelelopsdev.zmachinerebirth.ui"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        // Serve per mettere nell'APK i file di composeResources (i caratteri).
        androidResources { enable = true }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":engine-zmachine"))
            implementation(project(":content-pack"))
            // api perché App() è una funzione @Composable usata dall'app Android
            api(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.components.resources)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

// La classe Res generata dai file in composeResources/ sta nel pacchetto dell'interfaccia.
compose.resources {
    packageOfResClass = "io.github.michelelopsdev.zmachinerebirth.ui.resources"
}
