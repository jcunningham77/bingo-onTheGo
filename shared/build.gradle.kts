import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xopt-in=kotlin.time.ExperimentalTime")
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlin.coroutines.core)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.client.websockets)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.kotlinx.datetime)
            implementation(libs.gitlive.firebase.analytics)
            implementation(libs.gitlive.firebase.crashlytics)
            implementation(libs.revenuecat.kmp.core)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(libs.androidx.security.crypto)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

android {
    namespace = "com.otg.bingo.shared"
    compileSdk =
        libs.versions.android.compileSdk
            .get()
            .toInt()
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        buildConfig = true
    }

    val charlesHost = (findProperty("charles.host") as String?)?.trim().orEmpty()
    val charlesPort = (findProperty("charles.port") as String?)?.toIntOrNull() ?: 0
    val supabaseUrl = (findProperty("supabase.url") as String?)?.trim().orEmpty()
    val supabaseAnonKey = (findProperty("supabase.anon.key") as String?)?.trim().orEmpty()
    val revenuecatApiKey = (findProperty("revenuecat.api.key") as String?)?.trim().orEmpty()
    val applovinSdkKey = (findProperty("applovin.sdk.key") as String?)?.trim().orEmpty()

    defaultConfig {
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        buildConfigField("String", "CHARLES_HOST", "\"$charlesHost\"")
        buildConfigField("int", "CHARLES_PORT", "$charlesPort")
        buildConfigField("String", "SUPABASE_URL", "\"$supabaseUrl\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", "\"$supabaseAnonKey\"")
        buildConfigField("String", "REVENUECAT_API_KEY", "\"$revenuecatApiKey\"")
        buildConfigField("String", "APPLOVIN_SDK_KEY", "\"$applovinSdkKey\"")
    }
}
