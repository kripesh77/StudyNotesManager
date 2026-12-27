# DECISIONS.md

Choices not covered by SPEC.md:

## UI toolkit
- Plain `android.app.Activity` instead of `AppCompatActivity`, and `startActivityForResult`/`onActivityResult` instead of `ActivityResultLauncher`.
- Reason: `androidx.appcompat` and `androidx.activity` AARs require compileSdk 31+, but only android-29 platform is installed. Using platform `Activity` avoids the AAR metadata incompatibility.
- Theme remains `android:Theme.Material.Light.NoActionBar` (platform theme, works with plain Activity).

## Coroutines
- `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.6.0` — latest version compatible with compileSdk 29.

## JNA
- `net.java.dev.jna:jna:5.14.0@aar` — the `@aar` variant bundles `libjnidispatch.so` for armeabi-v7a/arm64-v8a/x86_64; the plain JAR only has desktop native libs and crashes on Android.

## File picker
- `ACTION_OPEN_DOCUMENT_TREE` with `takePersistableUriPermission` for SAF root folder selection.
- If no file picker app handles the intent (device limitation), a toast is shown instead of crashing.

## File operations
- All Rust-facing file access goes through file descriptors (SAF URIs cannot be opened by path from Rust).
- File data is copied via `ParcelFileDescriptor` streams (64 KB chunks), not loaded whole into memory.
