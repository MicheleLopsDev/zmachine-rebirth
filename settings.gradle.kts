rootProject.name = "zmachine-rebirth"

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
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
