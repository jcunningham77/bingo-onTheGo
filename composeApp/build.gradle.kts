
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.File

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.googleServices)
    alias(libs.plugins.kotlinCocoapods)
    alias(libs.plugins.firebaseCrashlyticsPlugin)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "onthegobingo.composeapp.generated.resources"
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
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    cocoapods {
        version = "1.0"
        summary = "OnTheGoBingo Compose Multiplatform module"
        homepage = "https://github.com/jcunningham77/bingo-onTheGo"
        ios.deploymentTarget = "16.0"

        pod("FirebaseCore") {
            version =
                libs.versions.firebase.core.cocoapods
                    .get()
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseAnalytics") {
            version =
                libs.versions.firebase.cocoapods
                    .get()
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseCrashlytics") {
            version =
                libs.versions.firebase.cocoapods
                    .get()
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("AppLovinSDK") {
            version =
                libs.versions.applovinSdk
                    .get()
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xopt-in=kotlin.time.ExperimentalTime")
    }

    sourceSets {
        androidMain.dependencies {
            implementation(compose.preview)
            implementation(compose.uiTooling)
            implementation(libs.androidx.splash)
            implementation(libs.androidx.activity.compose)
            implementation(libs.google.auth)
            implementation(libs.applovin.sdk)
        }
        iosMain.dependencies {
            // TODO we probably don't need this
            implementation(libs.ktor.client.darwin)
        }
        commonMain.dependencies {
            implementation(projects.shared)
            implementation(compose.components.resources)
            implementation(libs.coil.compose)
            implementation(libs.coil.network)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.ui)
            implementation(compose.runtime)
            implementation(libs.kotlinx.datetime)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.gitlive.firebase.app)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

// Works around KT-57741/KT-53174: the Kotlin cocoapods plugin's own synthetic Podfile raises
// straggler pod deployment targets only to a low hardcoded floor (the exact number has changed
// between Kotlin versions — 11.0, then 12.0 — but it's always below Firebase's 15.0 floor).
// Patch the generated Podfile in place, before pods are installed, to raise to our target instead.
// Matched by regex (not an exact literal) so a future Kotlin version bumping that floor again
// doesn't silently turn this into a no-op.
val fixSyntheticPodfileDeploymentTarget by tasks.registering {
    dependsOn("podGenIos")
    val podfilePath =
        layout.buildDirectory
            .file("cocoapods/synthetic/ios/Podfile")
            .get()
            .asFile.absolutePath
    doLast {
        val podfile = File(podfilePath)
        if (podfile.exists()) {
            @Suppress("ktlint:standard:max-line-length")
            val deploymentTargetCondition =
                Regex(
                    """if deployment_target_major < \d+ \|\| \(deployment_target_major == \d+ && deployment_target_minor < 0\) then""",
                )
            val patched =
                podfile
                    .readText()
                    .replace(deploymentTargetCondition, "if deployment_target_major < 16 then")
                    .replace(
                        Regex("""version = "#\{\d+}\.#\{\d+}"""),
                        "version = \"#{16}.#{0}",
                    )
            podfile.writeText(patched)
        }
    }
}

tasks.matching { it.name == "podInstallSyntheticIos" }.configureEach {
    dependsOn(fixSyntheticPodfileDeploymentTarget)
}

tasks.named("embedAndSignAppleFrameworkForXcode") {
    val configuration = System.getenv("CONFIGURATION")?.uppercase() ?: "DEBUG"
    val platformName = System.getenv("PLATFORM_NAME") ?: "iphonesimulator"

    val buildTaskName =
        when {
            platformName == "iphonesimulator" -> "linkDebugFrameworkIosSimulatorArm64"
            configuration == "RELEASE" -> "linkReleaseFrameworkIosArm64"
            else -> "linkDebugFrameworkIosArm64"
        }

    logger.lifecycle("Depending on build task: $buildTaskName")
    dependsOn(buildTaskName)
}

android {
    namespace = "com.otg.bingo"
    compileSdk =
        libs.versions.android.compileSdk
            .get()
            .toInt()

    buildFeatures {
        buildConfig = true
    }

    val googleWebClientId = (findProperty("google.web.client.id") as String?)?.trim().orEmpty()

    defaultConfig {
        applicationId = "com.otg.bingo"
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.android.targetSdk
                .get()
                .toInt()
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$googleWebClientId\"")
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}
