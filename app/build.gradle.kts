plugins {
    id("com.android.application")
}

android {
    compileSdk = 29
    namespace = "com.example.studyshelf"

    defaultConfig {
        applicationId = "com.example.studyshelf"
        minSdk = 29
        targetSdk = 29
        versionCode = 1
        versionName = "1.0"
        ndk {
            abiFilters.add("armeabi-v7a")
            abiFilters.add("arm64-v8a")
            abiFilters.add("x86_64")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
        debug {
            isDebuggable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation("net.java.dev.jna:jna:5.14.0@aar")
}

val rustCoreDir = rootProject.file("rust/core")

val ndkHome = System.getenv("ANDROID_NDK_HOME")?.takeIf { it.isNotEmpty() }
    ?: "/c/Program Files/Android/android-ndk-r30"
val androidHome = System.getenv("ANDROID_HOME")?.takeIf { it.isNotEmpty() }
    ?: "/c/Users/kg977/AppData/Local/Android/Sdk"

fun cargoNdkBuildTask(abi: String, rustTarget: String) {
    val taskName = "cargoNdkBuild$abi"
    tasks.register(taskName, Exec::class) {
        group = "cargo-ndk"
        description = "Build Rust library for $abi via cargo-ndk"
        commandLine(
            "cargo", "ndk", "build", "--target", rustTarget
        )
        workingDir = rustCoreDir
        environment = mapOf(
            "ANDROID_NDK_HOME" to ndkHome,
            "ANDROID_HOME" to androidHome,
            "ANDROID_SDK_ROOT" to androidHome,
        )
    }
}

fun copyNdkLibTask(abi: String, rustTarget: String) {
    val taskName = "copyNdkLib$abi"
    tasks.register(taskName, Copy::class) {
        group = "cargo-ndk"
        description = "Copy Rust .so for $abi into jniLibs"
        dependsOn("cargoNdkBuild$abi")
        from("$rustCoreDir/target/$rustTarget/debug/libstudyshelf_core.so")
        into("$projectDir/src/main/jniLibs/$abi")
    }
}

val abiTargets = mapOf(
    "armeabi-v7a" to "armv7-linux-androideabi",
    "arm64-v8a" to "aarch64-linux-android",
    "x86_64" to "x86_64-linux-android"
)

abiTargets.forEach { (abi, rustTarget) ->
    cargoNdkBuildTask(abi, rustTarget)
    copyNdkLibTask(abi, rustTarget)
}

tasks.named("preBuild") {
    dependsOn(abiTargets.keys.map { "copyNdkLib$it" })
}

tasks.register("buildAllNdkLibs") {
    group = "cargo-ndk"
    description = "Build all Rust .so libraries via cargo-ndk"
    dependsOn(abiTargets.keys.map { "copyNdkLib$it" })
}
