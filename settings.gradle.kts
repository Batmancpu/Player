import java.io.File
import java.security.MessageDigest
import org.gradle.api.GradleException

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "brrPlayer"
include(":app")
include(":macrobenchmark")
includeBuild("vendor/water") {
    dependencySubstitution {
        substitute(module("io.github.neoruaa.glasmio:glasmio-core")).using(project(":glasmio-core"))
        substitute(module("io.github.neoruaa.glasmio:glasmio-icons")).using(project(":glasmio-icons"))
        substitute(module("io.github.neoruaa.glasmio:glasmio-glass")).using(project(":glasmio-glass"))
        substitute(module("io.github.neoruaa.glasmio:glasmio-ui")).using(project(":glasmio-ui"))
        substitute(module("io.github.neoruaa.glasmio:glasmio-preference")).using(project(":glasmio-preference"))
        substitute(module("io.github.neoruaa.glasmio:glasmio-scaffold")).using(project(":glasmio-scaffold"))
    }
}

// Build the pinned NextLib source with the app's local-only FFmpeg policy.
// Keep the upstream submodule untouched: a generated, content-addressed copy
// under .gradle preserves a clean checkout while allowing Gradle to retain its
// native output between invocations.
val nextlibSource = file("vendor/nextlib")
val nextlibBuild = file(".gradle/nextlib-patched")
val nextlibPatchRevision = "brrplayer-nextlib-policy-v7-ffmpeg-9.0.3-offline-agp-alignment-legacy-decoders-mpeg4-mime"
val excludedNextlibDirectories = setOf(".git", ".gradle", "build", "output", "sources")

if (!File(nextlibSource, "settings.gradle.kts").isFile) {
    throw GradleException("Pinned NextLib source is missing. Initialize submodules with: git submodule update --init --recursive")
}

fun isExcludedNextlibPath(file: File): Boolean =
    file.relativeTo(nextlibSource).path.split(File.separatorChar).any { it in excludedNextlibDirectories }

val nextlibFiles = nextlibSource.walkTopDown()
    .onEnter { directory -> !isExcludedNextlibPath(directory) }
    .filter { it.isFile && !isExcludedNextlibPath(it) }
    .sortedBy { it.relativeTo(nextlibSource).invariantSeparatorsPath }
    .toList()
val nextlibDigest = MessageDigest.getInstance("SHA-256")
nextlibFiles.forEach { source ->
    nextlibDigest.update(source.relativeTo(nextlibSource).invariantSeparatorsPath.toByteArray(Charsets.UTF_8))
    nextlibDigest.update(0.toByte())
    nextlibDigest.update(source.readBytes())
    nextlibDigest.update(0.toByte())
}
nextlibDigest.update(file("scripts/player_native_payload.py").readBytes())
nextlibDigest.update(file("build.gradle.kts").readBytes())
val nextlibSignature = nextlibDigest.digest().joinToString("") { "%02x".format(it) } + ":" + nextlibPatchRevision
val nextlibMarker = File(nextlibBuild, ".brrplayer-source-signature")
val nativePayloadTool = file("scripts/player_native_payload.py")

if (!nextlibMarker.isFile || nextlibMarker.readText() != nextlibSignature) {
    nextlibBuild.deleteRecursively()
    nextlibFiles.forEach { source ->
        val destination = File(nextlibBuild, source.relativeTo(nextlibSource).path)
        destination.parentFile.mkdirs()
        source.copyTo(destination, overwrite = true)
    }

    val setupScript = File(nextlibBuild, "ffmpeg/setup.sh")
    if (!setupScript.isFile) throw GradleException("Pinned NextLib FFmpeg build script is missing")
    var setup = setupScript.readText()

    fun replaceExactlyOnce(old: String, replacement: String, label: String) {
        val occurrences = Regex(Regex.escape(old)).findAll(setup).count()
        if (occurrences != 1) throw GradleException("NextLib $label patch expected one match; found $occurrences")
        setup = setup.replace(old, replacement)
    }

    replaceExactlyOnce(
        "ANDROID_ABIS=\"x86 x86_64 armeabi-v7a arm64-v8a\"",
        """
        ANDROID_ABIS=${'$'}{PLAYER_NATIVE_ABIS:-"x86 x86_64 armeabi-v7a arm64-v8a"}
        if [[ -n "${'$'}{PLAYER_NATIVE_SEED:-}" ]]; then
          exec python3 "${'$'}BASE_DIR/player_native_payload.py" install "${'$'}PLAYER_NATIVE_SEED" \
            --key "${'$'}{PLAYER_NATIVE_KEY:?Missing native payload fingerprint}" \
            --abis "${'$'}ANDROID_ABIS" --output "${'$'}OUTPUT_DIR"
        fi
        rm -rf -- "${'$'}OUTPUT_DIR"
        """.trimIndent(),
        "trusted native payload and ABI selection",
    )
    val nativeTaskScript = File(nextlibBuild, "build.gradle.kts")
    val nativeTaskSource = nativeTaskScript.readText()
    val nativeTaskAnchor = "    inputs.file(file(\"ffmpeg/setup.sh\"))"
    check(nativeTaskSource.lineSequence().count { it == nativeTaskAnchor } == 1)
    nativeTaskScript.writeText(nativeTaskSource.replace(nativeTaskAnchor, """
        val abis = providers.gradleProperty("playerNativeAbis").getOrElse("x86,x86_64,armeabi-v7a,arm64-v8a")
        val validAbis = setOf("x86", "x86_64", "armeabi-v7a", "arm64-v8a")
        val selectedAbis = abis.split(",")
        require(selectedAbis.isNotEmpty() && selectedAbis.distinct() == selectedAbis && selectedAbis.all { it in validAbis })
        val nativeSeed = providers.environmentVariable("PLAYER_NATIVE_SEED").getOrElse("")
        val nativeKey = providers.environmentVariable("PLAYER_NATIVE_KEY").getOrElse("")
        inputs.property("nativeAbis", abis)
        inputs.property("nativeKey", nativeKey)
        inputs.files(file("ffmpeg/setup.sh"), file("ffmpeg/player_native_payload.py"))
            .withPathSensitivity(PathSensitivity.RELATIVE)
        if (nativeSeed.isNotBlank()) inputs.dir(file(nativeSeed)).withPathSensitivity(PathSensitivity.RELATIVE)
        environment("PLAYER_NATIVE_ABIS", selectedAbis.joinToString(" "))
        environment("PLAYER_NATIVE_SEED", nativeSeed)
        environment("PLAYER_NATIVE_KEY", nativeKey)
    """.trimIndent().prependIndent("    ")))
    val nativeModuleScript = File(nextlibBuild, "media3ext/build.gradle.kts")
    val nativeModuleSource = nativeModuleScript.readText()
    val abiAnchor = "abiFilters += listOf(\"x86\", \"x86_64\", \"armeabi-v7a\", \"arm64-v8a\")"
    check(nativeModuleSource.contains(abiAnchor))
    nativeModuleScript.writeText(nativeModuleSource.replace(
        abiAnchor,
        "abiFilters += providers.gradleProperty(\"playerNativeAbis\").getOrElse(\"x86,x86_64,armeabi-v7a,arm64-v8a\").split(\",\")",
    ))
    nativePayloadTool.copyTo(File(nextlibBuild, "ffmpeg/player_native_payload.py"), overwrite = true)

    replaceExactlyOnce("FFMPEG_VERSION=9.0.1", "FFMPEG_VERSION=9.0.3", "FFmpeg security update")
    replaceExactlyOnce(
        "https://download.savannah.gnu.org/releases/freetype/freetype-\$FREETYPE_VERSION.tar.xz\" \"\$SOURCES_DIR/freetype-\$FREETYPE_VERSION\"",
        "https://ftp.osuosl.org/pub/blfs/conglomeration/freetype/freetype-\$FREETYPE_VERSION.tar.xz\" \"\$SOURCES_DIR/freetype-\$FREETYPE_VERSION\" 32427e8c471ac095853212a37aef816c60b42052d4d9e48230bab3bdf2936ccc",
        "checksum-pinned FreeType release mirror",
    )
    // The upstream SHA-256 is also recorded in Buildroot's 2025.02 fontconfig.hash.
    replaceExactlyOnce(
        "https://www.freedesktop.org/software/fontconfig/release/fontconfig-\$FONTCONFIG_VERSION.tar.xz\" \"\$SOURCES_DIR/fontconfig-\$FONTCONFIG_VERSION\"",
        "https://ftp.osuosl.org/pub/blfs/conglomeration/fontconfig/fontconfig-\$FONTCONFIG_VERSION.tar.xz\" \"\$SOURCES_DIR/fontconfig-\$FONTCONFIG_VERSION\" 6a33dc555cc9ba8b10caf7695878ef134eeb36d0af366041f639b1da9b6ed220",
        "checksum-pinned Fontconfig release mirror",
    )
    replaceExactlyOnce(
        "  tar -xf \"\$staging/source.tar\" -C \"\$staging\"",
        "  if [[ -n \"\${3:-}\" ]]; then\n" +
            "    python3 -c 'import hashlib, pathlib, sys; actual = hashlib.sha256(pathlib.Path(sys.argv[1]).read_bytes()).hexdigest(); sys.exit(0 if actual == sys.argv[2] else \"Native source SHA-256 mismatch\")' \"\$staging/source.tar\" \"\$3\"\n" +
            "  fi\n" +
            "  tar -xf \"\$staging/source.tar\" -C \"\$staging\"",
        "verify optional source checksum before extraction",
    )
    replaceExactlyOnce(
        "ENABLED_DECODERS=\"vorbis opus flac alac pcm_mulaw pcm_alaw mp3 amrnb amrwb aac ac3 eac3 dca mlp truehd h264 hevc mpeg2video mpegvideo vp8 vp9 libdav1d pgssub dvdsub dvbsub\"",
        "ENABLED_DECODERS=\"vorbis opus flac alac pcm_mulaw pcm_alaw mp3 amrnb amrwb aac ac3 eac3 dca mlp truehd h264 hevc mpeg1video mpeg2video mpegvideo mpeg4 msmpeg4v1 msmpeg4v2 msmpeg4v3 vc1 wmv1 wmv2 wmv3 mjpeg h263 flv cinepak dvvideo vp8 vp9 libdav1d pgssub dvdsub dvbsub\"",
        "practical local legacy video decoder coverage",
    )
    replaceExactlyOnce("MBEDTLS_VERSION=3.6.7\n", "", "unused TLS dependency removal")
    replaceExactlyOnce("MBEDTLS_DIR=\$SOURCES_DIR/mbedtls-\$MBEDTLS_VERSION\n", "", "unused TLS dependency removal")
    replaceExactlyOnce(
        "      --enable-protocol=file,http,https,mmsh,mmst,pipe,rtmp,rtmps,rtmpt,rtmpts,rtp,tls \\\n",
        "      --disable-network \\\n      --enable-protocol=file,pipe \\\n",
        "offline protocol restriction",
    )
    replaceExactlyOnce("      --enable-mbedtls \\\n", "", "unused TLS dependency removal")

    val mbedTlsStart = "if [[ ! -d \"\$MBEDTLS_DIR\" ]]; then\n"
    val startIndex = setup.indexOf(mbedTlsStart)
    if (startIndex < 0) throw GradleException("NextLib mbedTLS download block is missing")
    val endIndex = setup.indexOf("fi\n", startIndex)
    if (endIndex < 0) throw GradleException("NextLib mbedTLS download block is incomplete")
    val mbedTlsBlock = setup.substring(startIndex, endIndex + "fi\n".length)
    if (!mbedTlsBlock.contains("github.com/Mbed-TLS/mbedtls/releases/download/") ||
        Regex("(?m)^  downloadSource ").findAll(mbedTlsBlock).count() != 1
    ) {
        throw GradleException("NextLib mbedTLS download block no longer matches the reviewed source")
    }
    setup = setup.replace(mbedTlsBlock, "")
    replaceExactlyOnce(
        "buildCmake mbedtls \"\$MBEDTLS_DIR\" -DUSE_STATIC_MBEDTLS_LIBRARY=ON -DUSE_SHARED_MBEDTLS_LIBRARY=OFF -DENABLE_PROGRAMS=OFF -DENABLE_TESTING=OFF\n",
        "",
        "unused TLS dependency removal",
    )

    val rootBuildScript = file("build.gradle.kts")
    val rootAgpMatches = Regex(
        """id\("(com\.android\.(?:application|test))"\)\s+version\s+"([^"]+)"\s+apply false""",
    ).findAll(rootBuildScript.readText()).toList()
    val rootAgpDeclarations = rootAgpMatches.associate { it.groupValues[1] to it.groupValues[2] }
    if (rootAgpMatches.size != 2 ||
        rootAgpDeclarations.keys != setOf("com.android.application", "com.android.test") ||
        rootAgpDeclarations.values.distinct().size != 1
    ) {
        throw GradleException("Root app and benchmark must declare one matching Android Gradle Plugin version")
    }
    val rootAgpVersion = rootAgpDeclarations.getValue("com.android.application")
    val nextlibVersionsCatalog = File(nextlibBuild, "gradle/libs.versions.toml")
    var versionsCatalog = nextlibVersionsCatalog.readText()
    val upstreamAgpLine = "agp = \"9.5.1\""
    if (versionsCatalog.lineSequence().count { it == upstreamAgpLine } != 1) {
        throw GradleException("Pinned NextLib Android Gradle Plugin version changed; review its build before patching")
    }
    versionsCatalog = versionsCatalog.replace(upstreamAgpLine, "agp = \"$rootAgpVersion\"")
    nextlibVersionsCatalog.writeText(versionsCatalog)

    // FFmpeg's AVI demuxer reports Xvid/MPEG-4 Part 2 as video/mp4v-es.
    // The pinned NextLib build already includes FFmpeg's mpeg4 decoder, but
    // its Media3 renderer map omitted this MIME type, making the track
    // unsupported and silently ending playback. Keep the upstream checkout
    // pristine and apply this exact, reviewable compatibility mapping only to
    // the content-addressed build copy.
    val ffmpegLibrary = File(
        nextlibBuild,
        "media3ext/src/main/java/io/github/anilbeesetti/nextlib/media3ext/ffdecoder/FfmpegLibrary.java",
    )
    if (!ffmpegLibrary.isFile) throw GradleException("Pinned NextLib FFmpeg codec map is missing")
    val codecAnchor = "case MimeTypes.VIDEO_MPEG -> \"mpegvideo\";"
    val codecMatches = Regex(Regex.escape(codecAnchor)).findAll(ffmpegLibrary.readText()).count()
    if (codecMatches != 1) {
        throw GradleException("NextLib MPEG-4 MIME patch expected one exact codec-map anchor; found $codecMatches")
    }
    val ffmpegLibrarySource = ffmpegLibrary.readText().replace(
        codecAnchor,
        "case \"video/mp4v-es\" -> \"mpeg4\";\n      $codecAnchor",
    )
    ffmpegLibrary.writeText(ffmpegLibrarySource)

    setupScript.writeText(setup)
    nextlibMarker.writeText(nextlibSignature)
}

includeBuild(nextlibBuild) {
    dependencySubstitution {
        substitute(module("io.github.anilbeesetti:nextlib-media3ext")).using(project(":media3ext"))
    }
}
