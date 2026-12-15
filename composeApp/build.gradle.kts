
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
    alias(libs.plugins.paparazzi)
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
            implementation(compose.components.uiToolingPreview)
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

        val androidUnitTest by getting {
            dependencies {
                implementation(libs.junit)
            }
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

// testDebugUnitTest isn't inherently configuration-cache incompatible — it's Paparazzi's plugin
// (PaparazziPlugin.setupPaparazzi) attaching a task action that captures AGP's TestVariant by
// closure, which isn't serializable. That hook is unconditional once Paparazzi is applied, so a
// plain run with this project's default org.gradle.configuration-cache=true fails outright with
// a ConcurrentModificationException while trying to serialize it, not just a warning. Opt these
// specific tasks out rather than disabling the cache project-wide.
tasks
    .matching { it.name in setOf("testDebugUnitTest", "recordPaparazziDebug", "verifyPaparazziDebug") }
    .configureEach {
        notCompatibleWithConfigurationCache(
            "Paparazzi's plugin hook on this task captures AGP's TestVariant, which isn't configuration-cache serializable",
        )
    }

// Centralized preview review (plan Phase 2): copies every Paparazzi golden snapshot PNG into one
// flat directory and generates a static HTML contact sheet grouped by test class (one per
// *Preview.kt source file), so every composable's light/dark states can be scanned in one page
// instead of bouncing between files in Android Studio. Paparazzi snapshot filenames are
// `<package>_<TestClassName>_<testMethodName>.png` — splitting on "_" groups by feature area.
val generatePreviewContactSheet by tasks.registering {
    notCompatibleWithConfigurationCache(
        "Depends on recordPaparazziDebug, which isn't configuration-cache compatible",
    )
    dependsOn("recordPaparazziDebug")
    val snapshotsDir = layout.projectDirectory.dir("src/androidUnitTest/snapshots/images")
    val outputDir = layout.buildDirectory.dir("preview-contact-sheet")
    inputs.dir(snapshotsDir)
    outputs.dir(outputDir)
    doLast {
        val sourceDir = snapshotsDir.asFile
        val destRoot = outputDir.get().asFile
        val destImages = File(destRoot, "images")
        destImages.mkdirs()

        val pngs = sourceDir.listFiles { f -> f.extension == "png" }?.sortedBy { it.name } ?: emptyList()
        // Snapshot filenames are "<package>_<TestClassName>_<testMethodName>.png" — the middle
        // segment (test class == one *Preview.kt source file) is the grouping key.
        val byClassName = sortedMapOf<String, MutableList<Pair<String, String>>>()
        for (png in pngs) {
            png.copyTo(File(destImages, png.name), overwrite = true)
            val parts = png.nameWithoutExtension.split("_")
            val className = if (parts.size > 1) parts[1] else "unknown"
            val testName = if (parts.size > 2) parts[2] else png.nameWithoutExtension
            byClassName.getOrPut(className) { mutableListOf() }.add(testName to png.name)
        }

        val html = StringBuilder()
        html.append("<!doctype html><html><head><meta charset=\"utf-8\">")
        html.append("<title>Preview contact sheet</title><style>")
        html.append("body{font-family:-apple-system,sans-serif;background:#111;color:#eee;margin:0;padding:24px}")
        html.append("h1{font-size:20px}h2{font-size:16px;border-bottom:1px solid #444;padding-bottom:4px;margin-top:40px}")
        html.append(".grid{display:flex;flex-wrap:wrap;gap:16px;margin-top:12px}")
        html.append("figure{margin:0;background:#1c1c1c;border-radius:8px;padding:8px}")
        html.append("figure img{display:block;max-width:220px;max-height:320px;border-radius:4px}")
        html.append("figcaption{font-size:12px;color:#aaa;margin-top:6px;text-align:center;word-break:break-word}")
        html.append("</style></head><body>")
        html.append("<h1>Preview contact sheet (").append(pngs.size).append(" snapshots)</h1>")
        for ((className, classShots) in byClassName) {
            html.append("<h2>").append(className).append("</h2><div class=\"grid\">")
            for ((testName, fileName) in classShots.sortedBy { it.first }) {
                html.append("<figure><img src=\"images/").append(fileName).append("\" loading=\"lazy\">")
                html.append("<figcaption>").append(testName).append("</figcaption></figure>")
            }
            html.append("</div>")
        }
        html.append("</body></html>")

        val indexFile = File(destRoot, "index.html")
        indexFile.writeText(html.toString())
        logger.lifecycle("Preview contact sheet: file://" + indexFile.absolutePath)
    }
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
    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("KEYSTORE_PATH") ?: "keystore.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD") ?: ""
            keyAlias = System.getenv("KEY_ALIAS") ?: ""
            keyPassword = System.getenv("KEY_PASSWORD") ?: ""
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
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
