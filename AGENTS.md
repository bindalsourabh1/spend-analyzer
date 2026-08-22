# AndroidDev — Agent Guide

## Project

Single-module Android app ("My Application", package `com.example.myapplication`): Kotlin 2.2 + Jetpack Compose (Material3). Entrypoint is `app/src/main/java/com/example/myapplication/MainActivity.kt`; theme composables live in `app/src/main/java/com/example/myapplication/ui/theme/`.

## Toolchain

- Always use the wrapper: `./gradlew ...` (Gradle 9.5.0, AGP 9.3.1, compileSdk 37, minSdk 24). Never invoke a system Gradle.
- Gradle needs a JDK (17+; JDK 21 works here). The foojay resolver in `settings.gradle.kts` auto-provisions missing toolchains.
- The Gradle daemon JVM version is pinned to JDK 25 in `gradle/gradle-daemon-jvm.properties` (auto-downloaded via foojay URLs). Change it only with `./gradlew updateDaemonJvm --jvm-version=<n>`, not by hand-editing.
- `org.gradle.configuration-cache=true` is enabled in `gradle.properties`. If a build fails with configuration-cache errors, fix the invocation — do not disable the cache globally.
- All dependency/plugin versions are centralized in `gradle/libs.versions.toml` (`libs.*` accessors). Add new dependencies there first, then reference them from `app/build.gradle.kts`.

## Commands

- Build: `./gradlew assembleDebug`
- Unit tests (JVM): `./gradlew :app:testDebugUnitTest` or a single class with `--tests "com.example.myapplication.ExampleUnitTest"`
- Lint: `./gradlew lint` (Android Lint only — no ktlint/detekt configured)
- Install to connected device/emulator: `./gradlew installDebug`

Verification before handing off changes: `./gradlew assembleDebug :app:testDebugUnitTest`

## Testing quirks

- JVM tests are in `app/src/test/`; instrumented tests in `app/src/androidTest/` require a running emulator/device and run via `./gradlew connectedDebugAndroidTest`.
- Compose test artifacts are pinned by the Compose BOM (`composeBom` in the version catalog); keep all BOM-platform lines when bumping versions.

## Gotchas

- `local.properties` holds the machine-specific `sdk.dir` path and is gitignored — never commit it.
- Generated dirs `.gradle/`, `build/`, `.kotlin/`, `.idea/` must stay out of git (covered by `.gitignore`s).
