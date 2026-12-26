import java.io.File
import org.gradle.api.GradleException
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.process.CommandLineArgumentProvider

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

private class RoomSchemaArgProvider(
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    val schemaDir: File,
) : CommandLineArgumentProvider {
    override fun asArguments(): Iterable<String> =
        listOf("room.schemaLocation=${schemaDir.path}")
}

val roomSchemaDir = File(projectDir, "schemas").apply { mkdirs() }
ksp {
    arg(RoomSchemaArgProvider(roomSchemaDir))
}

// Android variants export the same Room database into app/schemas. Serialize writers
// so one KSP task cannot read the JSON while another variant is truncating it.
tasks.matching { it.name == "kspBenchmarkKotlin" }.configureEach {
    mustRunAfter("kspDebugKotlin")
}
tasks.matching { it.name == "kspDevelopmentKotlin" }.configureEach {
    mustRunAfter("kspDebugKotlin", "kspBenchmarkKotlin")
}
tasks.matching { it.name == "kspReleaseKotlin" }.configureEach {
    mustRunAfter("kspDebugKotlin", "kspBenchmarkKotlin", "kspDevelopmentKotlin")
}

val buildNumber = System.getenv("GITHUB_RUN_NUMBER")
    ?.toIntOrNull()
    ?.takeIf { it > 0 }
    ?: 1

// Only a validated public source SHA enters diagnostics. Local builds report unknown.
val diagnosticSourceCommit = System.getenv("GITHUB_SHA")
    ?.takeIf { Regex("[a-f0-9]{40}").matches(it) }
    ?: "unknown"

// Signing credentials exist only in the CI runtime environment.
val releaseKeystorePath = System.getenv("PLAYER_RELEASE_KEYSTORE_PATH")
val releaseKeystorePassword = System.getenv("PLAYER_RELEASE_KEYSTORE_PASSWORD")
val releaseKeyAlias = System.getenv("PLAYER_RELEASE_KEY_ALIAS")
val releaseKeyPassword = System.getenv("PLAYER_RELEASE_KEY_PASSWORD")
val releaseSigningConfigured = listOf(
    releaseKeystorePath,
    releaseKeystorePassword,
    releaseKeyAlias,
    releaseKeyPassword,
).all { !it.isNullOrBlank() }

android {
    namespace = "com.mangoloads.player"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        // brrPlayer is a separate app identity from the legacy Player package.
        applicationId = "com.mangoloads.player"
        minSdk = 31
        targetSdk = 37
        versionCode = buildNumber
        versionName = "0.1.$buildNumber"
        buildConfigField("String", "SOURCE_COMMIT", "\"$diagnosticSourceCommit\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseSigningConfigured) {
            create("release") {
                storeFile = file(requireNotNull(releaseKeystorePath))
                storePassword = requireNotNull(releaseKeystorePassword)
                keyAlias = requireNotNull(releaseKeyAlias)
                keyPassword = requireNotNull(releaseKeyPassword)
            }
        }
    }

    buildTypes {
        getByName("release") {
            // AGP 9.3 optimization enables R8 code shrinking and resource shrinking together.
            optimization {
                enable = true
            }
            // GitHub distributes one installable APK for the user's 64-bit ARM phone.
            // Avoid bundling three unused copies of the native media stack.
            ndk {
                abiFilters += "arm64-v8a"
            }
            if (releaseSigningConfigured) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        create("development") {
            initWith(getByName("release"))
            applicationIdSuffix = ".dev"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
        create("benchmark") {
            initWith(getByName("release"))
            // Keep debug-signed profiling builds installable alongside the permanent signed app.
            applicationIdSuffix = ".benchmark"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
            // The Android 15 CI emulator is x86_64; the OPPO Macrobenchmark is arm64.
            ndk {
                abiFilters += listOf("arm64-v8a", "x86_64")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        // AGP 9 no longer generates BuildConfig unless explicitly requested.
        // Keep it for debug-only G21 layout tracing in Android CI.
        buildConfig = true
        compose = true
    }

    sourceSets.getByName("androidTest").assets.srcDir("$projectDir/schemas")
}

dependencies {
    implementation("io.github.neoruaa.glasmio:glasmio-core:0.1.7")
    implementation("io.github.neoruaa.glasmio:glasmio-icons:0.1.7")
    implementation("io.github.neoruaa.glasmio:glasmio-glass:0.1.7")
    implementation("io.github.neoruaa.glasmio:glasmio-ui:0.1.7")
    implementation("io.github.neoruaa.glasmio:glasmio-preference:0.1.7")
    implementation("io.github.neoruaa.glasmio:glasmio-scaffold:0.1.7")
    val composeBom = platform("androidx.compose:compose-bom:2026.09.00")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.19.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("io.coil-kt.coil3:coil-compose:3.6.3")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.6.3")


    implementation("androidx.media3:media3-exoplayer:1.11.1")
    implementation("androidx.media3:media3-ui:1.11.1")
    implementation("androidx.media3:media3-inspector-frame:1.11.1")
    implementation("androidx.media3:media3-inspector:1.11.1")
    implementation("io.github.anilbeesetti:nextlib-media3ext:1.11.1-0.19.0")

    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("junit:junit:4.13.2")

    // Profiling support is present only in the release-like benchmark variant, not user APKs.
    add("benchmarkImplementation", "androidx.profileinstaller:profileinstaller:1.4.1")
}

