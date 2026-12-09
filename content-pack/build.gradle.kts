import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Libreria in Kotlin puro: niente dipendenze da Android, così gira sul telefono e sul PC.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
}

kotlin {
    jvm {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }

    android {
        namespace = "io.github.michelelopsdev.zmachinerebirth.contentpack"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":engine-zmachine"))
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
