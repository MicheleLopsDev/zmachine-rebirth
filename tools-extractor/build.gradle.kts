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
    implementation(libs.commons.csv)
    testImplementation(libs.kotlin.test)
}

application {
    mainClass.set("io.github.michelelopsdev.zmachinerebirth.extractor.MainKt")
}

tasks.named<JavaExec>("run") {
    // Lanciato da Gradle su Windows, senza queste opzioni l'output perde le lettere accentate.
    jvmArgs("-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
    // Senza questa riga Gradle non passa la tastiera al gioco e --play non riceve i comandi.
    standardInput = System.`in`
}
