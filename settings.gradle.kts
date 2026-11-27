enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
rootProject.name = "pantrix-ui-android"

@Suppress("UnstableApiUsage")
pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":app")
include(":ui:annotations")
include(":ui:foundation")
include(":ui:components")
include(":ui:testing")
include(":ui:material3")
include(":tooling:detekt-rules")
include(":ai:mcp")
include(":samples:pantrix-analytics:shared")
include(":samples:pantrix-analytics:app")
include(":samples:pantrix-material3:shared")
include(":samples:pantrix-material3:app")
