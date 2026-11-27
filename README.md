# Pantrix UI Android

Türkçesi: [README.tr.md](./README.tr.md)

Pantrix UI for Android alone: a design system on Google's Compose (`androidx.compose.*`), with no Material dependency and
nothing of JetBrains' Compose. The components, their names, the tokens, the presets and the automation tags are those of
Pantrix UI's Compose Multiplatform library; this one is written for Android, with Android's resources and Android 7.0
(API 24) at the least.

Which library to take depends on the project:

| Project | Library |
| :--- | :--- |
| Compose Multiplatform | Pantrix UI, `com.pantrixui:…` |
| Android alone, with Jetpack Compose | Pantrix UI Android, `com.pantrixui.android:…` |
| iOS alone, with SwiftUI | Pantrix UI's SwiftUI library (planned) |

**Status:** being written, and not published yet. `ui/annotations`, `ui/foundation`, `ui/testing` and the bridge to
Material 3, `ui/material3`, are written, `ui/components` holds all 108 components, and the demo has a page for each of
them and for the foundations, 126 in all, with the two sample apps beside it. The documents and the release come in
the last stages of [the design](./docs/JETPACK_COMPOSE_LIBRARY.md), 13.

## Modules

| Module | Published as | What it holds |
| :--- | :--- | :--- |
| `ui/annotations` | `com.pantrixui.android:annotations` | The marks of a component, its examples and its parts |
| `ui/foundation` | `com.pantrixui.android:foundation` | The theme, the presets and the tokens, accessibility, the adaptive window, languages, the platform's services |
| `ui/components` | `com.pantrixui.android:components` | The components |
| `ui/testing` | `com.pantrixui.android:testing` | Helpers for an app's tests |
| `ui/material3` | `com.pantrixui.android:material3` | The bridge between Pantrix's theme and Material 3's |
| `tooling/detekt-rules` | `com.pantrixui.android:detekt-rules` | detekt rules: the library's conventions, and the ones an app keeps |
| `app` | — | The demo: a page for each component and foundation, in Turkish and English, each with its Maestro flow in `app/maestro` |
| `samples/pantrix-analytics` | — | A sample app: the connector between the components' events and an analytics product, its tracking plan, a checkout screen and their tests |
| `samples/pantrix-material3` | — | A sample app: one theme, Material's or Pantrix's, made into the other by the bridge, one form in both systems' components and their tests |

## Building and checking

JDK 21 and the Android SDK with platform 37.1.

| What | Command |
| :--- | :--- |
| Everything: compile, tests, Android lint, detekt, ktlint, the public API, parity | `./gradlew build` |
| Style and static analysis | `./gradlew detekt lintKotlin` |
| The public API | `./gradlew checkKotlinAbi`, and `./gradlew updateKotlinAbi` for a change that is meant |
| Parity with the Compose Multiplatform library | `./gradlew checkParity` |
| The build's own code, and the detekt rules | `./gradlew :build-logic:test :tooling:detekt-rules:test` |
| The demo's tests | `./gradlew :app:testDebugUnitTest` |
| The demo's Maestro flows, on an emulator | `./gradlew :app:maestroTest -Pmaestro.device=<serial>` |
| The samples' tests | `./gradlew :samples:pantrix-analytics:shared:testDebugUnitTest :samples:pantrix-material3:shared:testDebugUnitTest` |

## Running the demo

```bash
./gradlew :app:installDebug
```

The debug build is installed beside the release build, as `com.pantrixui.android.demo.debug`. A page opens by its link,
`pantrixui-android-debug://page/<key>` (`pantrixui-android://page/<key>` in the release build):

```bash
adb shell am start -a android.intent.action.VIEW -d pantrixui-android-debug://page/checkbox
```

## Parity

The library is written by hand, and Pantrix UI's Compose Multiplatform library is its measure. `checkParity` compares
each module's public API with the other library's module of the same name, at a commit pinned in
`gradle/libs.versions.toml` (`pantrix-cmpCommit`): what is still to write is listed in the module's
`build/reports/parity/parity.txt`, and what differs fails the build unless `parity/known-differences.txt` says why. The
other library is read from its checkout beside this one (`pantrix.cmp.dir` in `gradle.properties`); nothing of it is a
dependency.

## Versions

The library has numbers of its own. Each release follows the API of a release of the Compose Multiplatform library:

| Pantrix UI Android | Pantrix UI (Compose Multiplatform) |
| :--- | :--- |
| 0.1.0 (to come) | the pinned commit's (today `7a2606c9`, `0.2.1`) |

## Licence

[Apache License 2.0](./LICENSE).
