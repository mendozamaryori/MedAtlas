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

rootProject.name = "MedAtlas"

include(":app")

// Core
include(":core:common")
include(":core:di")
include(":core:theme")
include(":core:navigation")
include(":core:network")
include(":core:security")

// Layers
include(":domain")
include(":data")

// Features
include(":features:authentication")
include(":features:anatomy")
include(":features:courses")
include(":features:quiz")
include(":features:chat")
include(":features:profile")
include(":features:notifications")
include(":features:offline")
