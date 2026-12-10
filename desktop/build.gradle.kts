import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Punto di ingresso per il PC (docs/36-versione-pc.md): contiene solo la finestra, tutta l'interfaccia sta in :shared-ui.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

// Quella mostrata in Informazioni; jpackage vuole solo numeri, quindi il pacchetto usa packageVersion.
val appVersion = "0.1.4-test"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

// I due campanellini sono gli stessi dell'app Android: si leggono da lì senza copiarli.
sourceSets.main {
    resources.srcDir("../app/src/main/res/raw")
}

dependencies {
    implementation(project(":shared-ui"))
    implementation(project(":content-pack"))
    implementation(compose.desktop.currentOs)
    testImplementation(libs.kotlin.test)
    testImplementation(compose.desktop.uiTestJUnit4)
}

// Come in :content-pack, il test con il file reale di Zork I legge il percorso dello zip da local.properties.
tasks.test {
    val localProperties = rootProject.file("local.properties")
    if (localProperties.exists()) {
        val properties = Properties()
        localProperties.inputStream().use { properties.load(it) }
        properties.getProperty("zmr.zork1.zip")?.let { path ->
            systemProperty("zmr.zork1.zip", rootProject.file(path).absolutePath)
        }
    }
}

compose.desktop {
    application {
        mainClass = "io.github.michelelopsdev.zmachinerebirth.desktop.MainKt"
        jvmArgs("-Dzmr.version=$appVersion")
        // jpackage non c'è nel Java di Android Studio: il pacchetto si fa con Temurin 21 (LTS),
        // che Gradle trova sul PC o scarica da solo.
        javaHome = javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(21))
            vendor.set(JvmVendorSpec.ADOPTIUM)
        }.get().metadata.installationPath.asFile.absolutePath

        nativeDistributions {
            packageName = "Z-Machine Rebirth"
            packageVersion = "0.1.4"
            description = "Interprete Z-Machine con traduzioni"
            vendor = "MicheleLopsDev"
            licenseFile.set(rootProject.file("LICENSE"))
            // Il runtime incluso contiene solo i moduli Java che servono (li suggerisce suggestRuntimeModules).
            modules("java.desktop", "java.instrument", "jdk.unsupported")
            windows {
                iconFile.set(project.file("icons/icon.ico"))
            }
        }
    }
}

// Lo zip portabile per itch.io e GitHub: la cartella del programma con Java dentro, da scompattare e lanciare.
tasks.register<Zip>("packageZip") {
    dependsOn("createDistributable")
    from(layout.buildDirectory.dir("compose/binaries/main/app"))
    archiveFileName.set("z-machine-rebirth-$appVersion-windows.zip")
    destinationDirectory.set(layout.buildDirectory.dir("dist"))
}
