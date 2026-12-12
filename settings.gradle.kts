pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
    // Resolve the KikuGie plugins straight from their implementation modules
    // instead of the plugin-marker artifacts (marker resolution failed on CI).
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "dev.kikugie.stonecutter") {
                useModule("dev.kikugie:stonecutter:${requested.version}")
            }
            if (requested.id.id == "dev.kikugie.loom-back-compat") {
                useModule("dev.kikugie:loom-back-compat:${requested.version}")
            }
        }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"

    // Used for cross-compat for 26.1+ (unobfuscated) and older versions (obfuscated/remapped)
    id("dev.kikugie.loom-back-compat") version "0.4.3"

    // Provisions the per-version JDKs (8/16/17/21/25) needed by the toolchains below
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        versions(
            "1.16.5", "1.17.1", "1.18.2",
            "1.19.2", "1.19.3", "1.19.4",
            "1.20.1", "1.20.2", "1.20.3", "1.20.4", "1.20.5", "1.20.6",
            "1.21.1", "1.21.2", "1.21.3", "1.21.4", "1.21.5", "1.21.6",
            "1.21.7", "1.21.8", "1.21.9", "1.21.10", "1.21.11",
            "26.1.2", "26.2", "26.3", "26.4"
        )
        // 26.4.1 is currently only available as the 26.4.1-rc-1 release candidate
        version("26.4.1", "26.4.1-rc-1")
        vcsVersion = "26.3"
    }
}

rootProject.name = "ndww"
