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

**Status:** being written, and not published yet. `ui/annotations`, `ui/foundation` and `ui/testing` are written,
and `ui/components` holds 87 of the 108 components; the rest, the bridge to Material 3 and the demo come in the
stages of [the design](./docs/JETPACK_COMPOSE_LIBRARY.md), 13.

## Modules

| Module | Published as | What it holds |
| :--- | :--- | :--- |
| `ui/annotations` | `com.pantrixui.android:annotations` | The marks of a component, its examples and its parts |
| `ui/foundation` | `com.pantrixui.android:foundation` | The theme, the presets and the tokens, accessibility, the adaptive window, languages, the platform's services |
| `ui/components` | `com.pantrixui.android:components` | The components |
| `ui/testing` | `com.pantrixui.android:testing` | Helpers for an app's tests |
| `ui/material3` | `com.pantrixui.android:material3` | The bridge between Pantrix's theme and Material 3's |
| `tooling/detekt-rules` | `com.pantrixui.android:detekt-rules` | detekt rules: the library's conventions, and the ones an app keeps |
| `app` | — | The demo |

## Building and checking

JDK 21 and the Android SDK with platform 37.1.

| What | Command |
| :--- | :--- |
| Everything: compile, tests, Android lint, detekt, ktlint, the public API, parity | `./gradlew build` |
| Style and static analysis | `./gradlew detekt lintKotlin` |
| The public API | `./gradlew checkKotlinAbi`, and `./gradlew updateKotlinAbi` for a change that is meant |
| Parity with the Compose Multiplatform library | `./gradlew checkParity` |
| The build's own code, and the detekt rules | `./gradlew :build-logic:test :tooling:detekt-rules:test` |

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
