plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    compileSdk = 36
    compileSdkExtension = 19
    namespace = "com.example.studyshelf"

    defaultConfig {
        applicationId = "com.example.studyshelf"
        minSdk = 29
        targetSdk = 29
        versionCode = 1
        versionName = "1.0"
        ndk {
            abiFilters.add("armeabi-v7a")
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

    buildFeatures {
        compose = true
    }

    packaging {
        jniLibs {
            pickFirsts.add("lib/**/libc++_shared.so")
            pickFirsts.add("lib/**/libfbjni.so")
        }
    }
}

dependencies {
    implementation("net.java.dev.jna:jna:5.14.0@aar")
    implementation(platform("androidx.compose:compose-bom:2025.01.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.activity:activity-compose:1.6.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.5.1")
    implementation("io.github.oothp:android-pdf-viewer:3.2.0-beta06")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.fragment:fragment-ktx:1.8.1")
    implementation("com.swmansion.enriched.markdown:compose:0.3.0")
    implementation("com.swmansion.enriched.markdown:math:0.3.0")
    implementation("com.swmansion.enriched.markdown:code-highlight:0.3.0")
}

val rustCoreDir = rootProject.file("rust/core")
val jniLibsDir = file("src/main/jniLibs/armeabi-v7a")

val ndkHome = System.getenv("ANDROID_NDK_HOME")?.takeIf { it.isNotEmpty() }
    ?: "C:/Program Files/Android/android-ndk-r30"
val androidHome = System.getenv("ANDROID_HOME")?.takeIf { it.isNotEmpty() }
    ?: "C:/Users/kg977/AppData/Local/Android/Sdk"
val msvcPath = "C:/Program Files/Microsoft Visual Studio/18/Community/VC/Tools/MSVC/14.52.37025/bin/Hostx64/x64"

// Single task chain: build Rust in release, copy .so, generate bindings
tasks.register<Exec>("buildRustRelease") {
    group = "rust"
    description = "Build Rust library in release mode for armeabi-v7a"
    workingDir = rustCoreDir
    commandLine("cargo", "ndk", "-t", "armeabi-v7a", "build", "--release")
    environment = mapOf(
        "ANDROID_NDK_HOME" to ndkHome,
        "ANDROID_HOME" to androidHome,
        "ANDROID_SDK_ROOT" to androidHome,
        "PATH" to "$msvcPath;${System.getenv("PATH")}",
    )
}

tasks.register<Copy>("copyRustLib") {
    group = "rust"
    description = "Copy release .so to jniLibs"
    dependsOn("buildRustRelease")
    from("$rustCoreDir/target/armv7-linux-androideabi/release/libstudyshelf_core.so")
    into(jniLibsDir)
}

tasks.register<Exec>("buildUniffiBindgen") {
    group = "rust"
    description = "No-op: use pre-built uniffi-bindgen from cargo"
    // Pre-built binary at C:/Users/kg977/.cargo/bin/uniffi-bindgen.exe
}

tasks.register<Exec>("generateUniffiBindings") {
    group = "rust"
    description = "Generate Kotlin bindings from release .so"
    dependsOn("buildRustRelease", "copyRustLib")
    workingDir = rustCoreDir
    commandLine(
        "C:/Users/kg977/.cargo/bin/uniffi-bindgen.exe",
        "generate",
        "--library", "$rustCoreDir/target/armv7-linux-androideabi/release/libstudyshelf_core.so",
        "--language", "kotlin",
        "--out-dir", "$projectDir/src/main/java"
    )
}

// Make preBuild depend on the whole chain
tasks.named("preBuild") {
    dependsOn("generateUniffiBindings")
}
