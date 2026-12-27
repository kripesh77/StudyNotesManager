# StudyShelf: build spec for a coding agent

## How to use this file

1. Install Android Studio (with the SDK and NDK), Rust through rustup, and `cargo-ndk`.
2. Add the Rust targets: `rustup target add armv7-linux-androideabi aarch64-linux-android x86_64-linux-android`.
3. Create an empty Git repository and save this file in it as `SPEC.md`.
4. Give the agent the kickoff prompt below.
5. After each milestone, test on your phone, commit, then send the "next milestone" prompt.

### Kickoff prompt

> Read SPEC.md fully. You are building the app it describes. The decisions in section 2 are final: do not swap libraries or architecture. If one of them turns out to be impossible, stop, show me the error, and propose one alternative. Work on Milestone 0 only. Before coding, list the files you will create. Use the latest stable versions of tools and libraries, check them instead of relying on memory, and pin them. When done, run the build and tests, show the real output, tell me how to check the acceptance criteria on my phone, and stop.

### Next milestone prompt

> Milestone N passed. Do Milestone N+1 only, following SPEC.md. Do not refactor earlier work unless this milestone needs it. Run all tests and stop.

### Bug prompt

> On [device, Android version] I did [steps]. I expected [result] but got [result]. Logs: [paste]. Find the root cause and explain it before changing code. Add a test if possible.

## 1. Product

An offline study notes manager. The user picks a root folder. Inside it: semester → subject → chapter → `.pdf` and `.md` files, at any depth.

**Version 1 includes**
- Browse, create, rename, move and delete folders and files
- Import PDF and Markdown files
- PDF reader: continuous scroll, pinch zoom, page jump, resume last page, dark mode
- Markdown reader: tables, task lists, code highlighting, math, local images
- Simple Markdown editor with preview
- Search across file names, Markdown text and PDF text
- Bookmarks and recently opened files

**Not in version 1:** cloud sync, accounts, PDF annotation, OCR, AI features.

- **Library preference:** Prefer maintained, widely used libraries over custom code. Propose the library before writing custom code for any new feature.

| Topic | Decision | Reason |
|---|---|---|
| Platform | Android 10+ (minSdk 29) | Required |
| ABIs | `armeabi-v7a` (required), `arm64-v8a`, `x86_64` (debug, emulator) | 32-bit phones must work |
| Native libraries | Build Rust and bundle the matching PDFium binary for every ABI | A missing one crashes at launch |
| UI | Kotlin, Jetpack Compose, Material 3, MVVM, coroutines | Standard modern Android |
| Bridge | UniFFI for all calls except page bitmaps | Type-safe, little handwritten JNI |
| Page bitmaps | Small JNI function that renders into an Android `Bitmap` | Avoids copying pixels |
| PDF engine | `pdfium-render` in Rust, with prebuilt PDFium from `bblanchon/pdfium-binaries` | Rendering and text extraction in one engine |
| PDFium threading | One dedicated render thread | PDFium is not thread-safe |
| Markdown | `pulldown-cmark` to HTML, sanitized with `ammonia`; `syntect` for code | Parsing stays in Rust |
| Markdown display | WebView with bundled KaTeX, no remote content | Math and tables work reliably |
| Index | SQLite with FTS5 through `rusqlite` (`bundled` feature), owned by Rust only | Fast offline search |
| Storage | Real files in a user-picked folder (Storage Access Framework) | Notes survive uninstalling the app |
| File access | Kotlin lists and changes files with `DocumentsContract`; Rust receives file descriptors | Rust cannot open SAF URIs by path |
| Offline | No `INTERNET` permission in the manifest | The system enforces it |

- **Rust:** PDF rendering and text extraction, Markdown parsing, indexing, search, database.
- **Kotlin:** UI, navigation, permissions, file operations, settings.
- No Rust or file work on the main thread.
- Rust returns typed errors and never panics across the bridge.

### 32-bit (v7a) rules
- Open PDFs through the file descriptor and never load a whole file into memory.
- Limit the bitmap cache to 1/8 of the app's memory class, and free it on `onTrimMemory`.
- At high zoom, render only the visible tiles, not a huge full-page bitmap.
- Use 64-bit integers (`i64`/`u64`) for file sizes and offsets.
- Index one file at a time.

### Layout
```
app/         Kotlin: ui/, data/, bridge/
rust/core/   pdf.rs, markdown.rs, index.rs, search.rs, ffi.rs
```

## 3. Performance targets

Measure release builds on a real 32-bit phone, or the slowest phone available.

| Action | Target |
|---|---|
| Cold start to folder list | under 1 s |
| First PDF page of a 300-page file | under 500 ms |
| Later page render | under 150 ms |
| Search across 500 files | under 200 ms |
| Scrolling | no visible stutter |

Required techniques: render only visible pages plus one on each side, keep a size-limited bitmap cache, cancel renders for pages scrolled away, and index in the background only new or changed files (compare size and modified time).

## 4. Milestones

| # | Build | Accepted when |
|---|---|---|
| 0 | Project skeleton, Gradle runs `cargo-ndk`, UniFFI hello call | App shows a string from Rust on a v7a build and an arm64 build |
| 1 | Folder picker, saved permission, file tree, create/rename/move/delete, import | Changes appear in the phone's file manager and survive restart |
| 2 | PDF reader | Large PDF scrolls and zooms; reopens at last page; memory stays stable |
| 3 | Markdown reader and editor | A sample with table, code, math and image renders in airplane mode |
| 4 | Indexing and search (PDFium indexing in separate process — PDFium is not thread-safe) | Finds a word inside a PDF and opens that page |
| 5 | Bookmarks, recents, dark mode, empty and error states, missing-folder crash fix | Corrupt, password-protected and missing files do not crash |
| 6 | Profiling, tests, signed release APKs per ABI (v7a and arm64), README | Targets in section 3 are measured and reported |

## 5. Agent rules

- One milestone at a time.
- At every milestone, build for `armeabi-v7a` and check that the APK contains its `.so` files.
- Never claim something works without showing the command output.
- Never delete user files without a confirmation dialog.
- Write Rust unit tests for parsing, indexing and search.
- Keep a `DECISIONS.md` file for any choice not covered here.
- Ask only when a choice changes user data or this spec. Otherwise choose the simplest option and record it.
- Never create or substitute a downloaded binary by hand. Tell the user its official source and verify its checksum where one is published.
