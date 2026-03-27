rootProject.name = "OnTheGoBingo"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

// Expose local.properties entries as Gradle project properties so that
// findProperty() works in all subproject build scripts.
// local.properties is gitignored — see local.properties.example for required keys.
val localPropertiesFile = settingsDir.resolve("local.properties")
if (localPropertiesFile.exists()) {
    val localProperties = java.util.Properties()
    localPropertiesFile.inputStream().use { localProperties.load(it) }
    gradle.beforeProject {
        localProperties.forEach { key, value ->
            if (!hasProperty(key.toString())) {
                extra[key.toString()] = value.toString()
            }
        }
    }
}

pluginManagement {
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

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

include(":composeApp")
include(":shared")