import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.jetbrains.kotlin.android)
}

val llamaSource = rootProject.file("local.properties").readLines()
    .firstOrNull { it.startsWith("llama.cpp.source=") }
    ?.substringAfter("=")
    ?: error("Set llama.cpp.source in local.properties")
val localProperties = Properties().apply {
    rootProject.file("local.properties").inputStream().use { load(it) }
}
val androidSdkDir = localProperties.getProperty("sdk.dir")
    ?: System.getenv("ANDROID_SDK_ROOT")
    ?: System.getenv("ANDROID_HOME")
    ?: error("Set sdk.dir in local.properties or ANDROID_SDK_ROOT")
val androidNdkRoot = "$androidSdkDir/ndk/29.0.14206865"
val androidNdkSysroot = "$androidNdkRoot/toolchains/llvm/prebuilt/linux-x86_64/sysroot"
val nativeBuild = layout.buildDirectory.dir("native-arm64")
val nativeLibs = layout.buildDirectory.dir("generated/jniLibs")

val configureLlamaAndroid by tasks.registering(Exec::class) {
    environment("ANDROID_NDK_ROOT", androidNdkRoot)
    inputs.dir(llamaSource)
    inputs.file("src/main/cpp/CMakeLists.txt")
    inputs.file("src/main/cpp/termux-android-toolchain.cmake")
    outputs.file(nativeBuild.map { it.file("build.ninja") })
    doFirst {
        commandLine(
            "cmake", "-S", file("src/main/cpp").absolutePath,
            "-B", nativeBuild.get().asFile.absolutePath,
            "-G", "Ninja",
            "-DCMAKE_TOOLCHAIN_FILE=${file("src/main/cpp/termux-android-toolchain.cmake").absolutePath}",
            "-DCMAKE_BUILD_TYPE=MinSizeRel",
            "-DCMAKE_HAVE_LIBC_PTHREAD=TRUE",
            "-DCMAKE_THREAD_LIBS_INIT=",
            "-DCMAKE_LIBRARY_OUTPUT_DIRECTORY=${nativeLibs.get().asFile}/arm64-v8a",
            "-DLLAMA_SRC=$llamaSource",
            "-DBUILD_SHARED_LIBS=ON",
            "-DLLAMA_BUILD_APP=OFF",
            "-DLLAMA_BUILD_COMMON=ON",
            "-DLLAMA_OPENSSL=OFF",
            "-DGGML_NATIVE=OFF",
            "-DGGML_BACKEND_DL=ON",
            "-DGGML_CPU_ALL_VARIANTS=OFF",
            "-DGGML_OPENMP=OFF",
            "-DGGML_LLAMAFILE=OFF"
        )
    }
}

val buildLlamaAndroid by tasks.registering(Exec::class) {
    dependsOn(configureLlamaAndroid)
    inputs.dir(llamaSource)
    inputs.file("src/main/cpp/CMakeLists.txt")
    inputs.file("src/main/cpp/ai_chat.cpp")
    inputs.file("src/main/cpp/termux-android-toolchain.cmake")
    outputs.dir(nativeLibs)
    environment("CMAKE_BUILD_PARALLEL_LEVEL", "2")
    commandLine("cmake", "--build", nativeBuild.get().asFile.absolutePath, "--parallel", "2")
    doLast {
        val destination = nativeLibs.get().dir("arm64-v8a").asFile.apply { mkdirs() }
        val nativeBin = nativeBuild.get().dir("bin").asFile
        val libraries = listOf(
            "libllama-common.so" to "libllama-common.so",
            "libllama.so" to "libllama.so",
            "libggml.so" to "libggml.so",
            "libggml-base.so" to "libggml-base.so",
            "libggml-cpu.so" to "libggml-cpu.so"
        )
        libraries.forEach { (packagedName, builtName) ->
            nativeBin.resolve(builtName).copyTo(destination.resolve(packagedName), overwrite = true)
        }
        File(androidNdkSysroot, "usr/lib/aarch64-linux-android/libc++_shared.so")
            .copyTo(destination.resolve("libc++_shared.so"), overwrite = true)
    }
}

android.sourceSets.getByName("main").jniLibs.srcDir(nativeLibs)
tasks.matching { it.name.startsWith("merge") && it.name.endsWith("JniLibFolders") }.configureEach {
    dependsOn(buildLlamaAndroid)
}


android {
    namespace = "com.arm.aichat"
    compileSdk = 36
    ndkVersion = "29.0.14206865"

    defaultConfig {
        minSdk = 33
        ndk { abiFilters += "arm64-v8a" }
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin { jvmToolchain(17) }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    testImplementation(libs.junit)
}
