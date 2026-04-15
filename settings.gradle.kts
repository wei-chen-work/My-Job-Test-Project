pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Job Test"
include(":app")
// Core modules
include(":core:common")
include(":core:domain")
include(":core:network")
include(":core:datastore")
include(":core:ui-common")
include(":core:data")
include(":core:database")
include(":core:map")
include(":core:location")
include(":core:bluetooth")
include(":core:sensor")
include(":core:camera")
include(":core:battery")
include(":core:device")

// Feature modules
include(":feature:ui-auth")
include(":feature:ui-bluetooth")
include(":feature:ui-location")
include(":feature:ui-sensor")
