import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

// Libreria in Kotlin puro: niente dipendenze da Android, così gira sul telefono e sul PC.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.kotlin.serialization)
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
            api(project(":engine-zmachine"))
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

// Il test sul file reale di Zork I legge il percorso dello zip da local.properties, che non va su git.
tasks.named<Test>("jvmTest") {
    val localProperties = rootProject.file("local.properties")
    if (localProperties.exists()) {
        val properties = Properties()
        localProperties.inputStream().use { properties.load(it) }
        properties.getProperty("zmr.zork1.zip")?.let { path ->
            systemProperty("zmr.zork1.zip", rootProject.file(path).absolutePath)
        }
    }
}
