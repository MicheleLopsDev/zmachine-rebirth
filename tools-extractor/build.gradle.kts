import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Strumento da riga di comando per il PC: si lancia da Android Studio con il percorso dello zip o del file della storia.
plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(project(":content-pack"))
}

application {
    mainClass.set("io.github.michelelopsdev.zmachinerebirth.extractor.MainKt")
}
