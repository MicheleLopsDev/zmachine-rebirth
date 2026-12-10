rootProject.name = "zmachine-rebirth"

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

include(":engine-zmachine")
include(":content-pack")
include(":shared-ui")
include(":app")
include(":tools-extractor")
include(":desktop")
