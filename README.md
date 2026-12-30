# Pantrix UI Android

Türkçesi: [README.tr.md](./README.tr.md)

[![Version](https://img.shields.io/github/v/release/develappsancho/pantrix-ui-android?label=version)](https://github.com/develappsancho/pantrix-ui-android/releases/latest)
![Android 7.0+ (API 24)](https://img.shields.io/badge/Android-7.0%2B%20%28API%2024%29-3DDC84)
![Kotlin 2.5+](https://img.shields.io/badge/Kotlin-2.5%2B-7F52FF)

Pantrix UI for Android alone: a design system on Google's Compose (`androidx.compose.*`), with no Material dependency
and nothing of JetBrains' Compose. The components, their names, the tokens, the presets and the automation tags are
those of Pantrix UI's Compose Multiplatform library; this one is written for Android, with Android's resources and
Android 7.0 (API 24) at the least.

Which library to take depends on the project:

| Project | Library |
| :--- | :--- |
| Compose Multiplatform | [Pantrix UI](https://github.com/develappsancho/pantrix-ui-cmp-package), `com.pantrixui:…` |
| Android alone, with Jetpack Compose | Pantrix UI Android, `com.pantrixui.android:…` |
| iOS alone, with SwiftUI | Pantrix UI's SwiftUI library (being written) |

**Status:** 1.1.0 is the latest release. It holds 108 components, the theme with its tokens and presets, the bridge to
Material 3, helpers for an app's tests, detekt rules and the documents for coding assistants with their MCP server. The
demo has a page for each component and foundation, 127 in all: its APK is on
[the release's page](https://github.com/develappsancho/pantrix-ui-android/releases). [The changelog](./CHANGELOG.md)
says what each release holds, and [CONTRIBUTING.md](./CONTRIBUTING.md#compatibility) what an app is promised within 1.x.

## Getting started

The smallest app: an activity whose content stands inside `PantrixTheme`, drawn edge to edge.

```kotlin
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.res.stringResource
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.theme.PantrixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PantrixTheme {
                PantrixButton(text = stringResource(R.string.save), onClick = {}, tagKey = "save")
            }
        }
    }
}
```

The packages are in a Maven repository of the library's own, which an app names beside Google's and Maven Central. It
asks for no account and no token:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        maven("https://develappsancho.github.io/pantrix-ui-android/maven") {
            content { includeGroup("com.pantrixui.android") }
        }
        google()
        mavenCentral()
    }
}

// app/build.gradle.kts
dependencies {
    implementation("com.pantrixui.android:components:1.1.0")
}
```

The same packages are on [GitHub Packages](https://github.com/develappsancho/pantrix-ui-android/packages) too, for a
team that reads its libraries from there; GitHub asks for a token to read them. A version being built is put into the
local Maven repository by `./gradlew publishToMavenLocal`, and an app names `mavenLocal()` for it.

The skill's [setup](./ai/skills/pantrix-ui-android/references/setup.md) has the test dependencies and the rules an app's
own detekt keeps.

## Modules

| Module | Published as | What it holds |
| :--- | :--- | :--- |
| `ui/annotations` | `com.pantrixui.android:annotations` | The marks of a component, its examples and its parts |
| `ui/foundation` | `com.pantrixui.android:foundation` | The theme, the presets and the tokens, accessibility, the adaptive window, languages, the platform's services |
| `ui/components` | `com.pantrixui.android:components` | The components |
| `ui/testing` | `com.pantrixui.android:testing` | Helpers for an app's tests |
| `ui/material3` | `com.pantrixui.android:material3` | The bridge between Pantrix's theme and Material 3's |
| `tooling/detekt-rules` | `com.pantrixui.android:detekt-rules` | detekt rules: the library's conventions, and the ones an app keeps |
| `ai/mcp` | `com.pantrixui.android:mcp` | The documents for coding assistants and their MCP server; the skill is in `ai/skills/pantrix-ui-android` |
| `app` | — | The demo: a page for each component and foundation, in Turkish and English, each with its Maestro flow in `app/maestro` |
| `samples/pantrix-analytics` | — | A sample app: the connector between the components' events and an analytics product, its tracking plan, a checkout screen and their tests |
| `samples/pantrix-material3` | — | A sample app: one theme, Material's or Pantrix's, made into the other by the bridge, one form in both systems' components and their tests |

## Building and checking

JDK 21 and the Android SDK with platform 37.2.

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
| The documents for coding assistants and their MCP server | `./gradlew :ai:mcp:test` |

## Running the demo

```bash
./gradlew :app:installDebug
```

The debug build is installed beside the release build, as `com.pantrixui.android.demo.debug`. A page opens by its link,
`pantrixui-android-debug://page/<key>` (`pantrixui-android://page/<key>` in the release build):

```bash
adb shell am start -a android.intent.action.VIEW -d pantrixui-android-debug://page/checkbox
```

## Guides

The guides for apps, in English, each beside its Turkish:

- [Adaptive Guide: Fitting the Window](./docs/guide/adaptive/ADAPTIVE_GUIDE.en.md)
- [Adaptive Rules](./docs/guide/adaptive-rules/ADAPTIVE_RULES_GUIDE.en.md)
- [Adaptive Usage Guide: Which Helper, When](./docs/guide/adaptive-usage/ADAPTIVE_USAGE_GUIDE.en.md)
- [Coding Assistants Guide](./docs/guide/ai/AI_GUIDE.en.md)
- [Analytics Guide](./docs/guide/analytics/ANALYTICS_GUIDE.en.md)
- [Exporting a Chart as a File](./docs/guide/chart-export/CHART_EXPORT_GUIDE.en.md)
- [Clipboard Guide](./docs/guide/clipboard/CLIPBOARD_GUIDE.en.md)
- [Date and Time Guide](./docs/guide/date-time/DATE_TIME_GUIDE.en.md)
- [Detekt Guide](./docs/guide/detekt/DETEKT_GUIDE.en.md)
- [Runtime Diagnostics Guide](./docs/guide/diagnostics/DIAGNOSTICS_GUIDE.en.md)
- [Picking, Dropping and Saving Files](./docs/guide/files/FILES_GUIDE.en.md)
- [Putting the Keyboard Away](./docs/guide/keyboard-dismissal/KEYBOARD_DISMISSAL_GUIDE.en.md)
- [Keyboard Shortcuts Guide](./docs/guide/keyboard-shortcuts/KEYBOARD_SHORTCUTS_GUIDE.en.md)
- [Language Guide](./docs/guide/language/LANGUAGE_GUIDE.en.md)
- [Material 3 Bridge Guide](./docs/guide/material3/MATERIAL3_GUIDE.en.md)
- [A Modal Layer of the App's Own](./docs/guide/modal/MODAL_GUIDE.en.md)
- [Number Formatting Guide](./docs/guide/number-format/NUMBER_FORMAT_GUIDE.en.md)
- [A Number Field and Its Action Key](./docs/guide/number-keyboard/NUMBER_KEYBOARD_GUIDE.en.md)
- [Resize Pointer Guide](./docs/guide/pointer-icons/POINTER_ICONS_GUIDE.en.md)
- [Previews Guide](./docs/guide/previews/PREVIEWS_GUIDE.en.md)
- [Focus in Content That Scrolls Beneath a Bar](./docs/guide/scroll-padding/SCROLL_PADDING_GUIDE.en.md)
- [The Size of the Semantics Tree](./docs/guide/semantics-tree/SEMANTICS_TREE_GUIDE.en.md)
- [Sharing Guide](./docs/guide/sharing/SHARING_GUIDE.en.md)
- [System Bars Guide](./docs/guide/system-bars/SYSTEM_BARS_GUIDE.en.md)
- [Testing a Screen](./docs/guide/testing/TESTING_GUIDE.en.md)
- [Sorting by a Language's Alphabet](./docs/guide/text-order/TEXT_ORDER_GUIDE.en.md)
- [Typography Guide](./docs/guide/typography/TYPOGRAPHY_GUIDE.en.md)

The guides about this repository's own building, in Turkish:

- [Geliştirme Akışı Rehberi](./docs/guide/development-workflow/DEVELOPMENT_WORKFLOW_GUIDE.md)
- [Genel API'yi İzleme Rehberi](./docs/guide/api-surface-tracking/API_SURFACE_TRACKING_GUIDE.md)
- [Eşitlik Rehberi](./docs/guide/parity/PARITY_GUIDE.md)
- [Roborazzi Rehberi](./docs/guide/roborazzi/ROBORAZZI_GUIDE.md)
- [Kover Rehberi](./docs/guide/kover/KOVER_GUIDE.md)
- [Kotlinter Rehberi](./docs/guide/kotlinter/KOTLINTER_GUIDE.md)
- [Yayın Rehberi](./docs/guide/publishing/PUBLISHING_GUIDE.md)

## Coding assistants

The library's documents for coding assistants (`llms.txt`, a page for each component, the API, the guides, the library
as JSON) and the skill `pantrix-ui-android` are written again at every build from the KDoc, the components' annotations
and the demo's compiled examples. Their MCP server, `ai/mcp`, answers an assistant from them over stdio or over HTTP:
[the coding assistants guide](./docs/guide/ai/AI_GUIDE.en.md) says how an assistant is given them.

## Parity

The library is written by hand, and Pantrix UI's Compose Multiplatform library is its measure. `checkParity` compares
each module's public API with the other library's module of the same name, at a commit pinned in
`gradle/libs.versions.toml` (`pantrix-cmpCommit`): what is still to write is listed in the module's
`build/reports/parity/parity.txt`, and what differs fails the build unless `parity/known-differences.txt` says why. The
other library is read from its checkout beside this one (`pantrix.cmp.dir` in `gradle.properties`); nothing of it is a
dependency, and where it is not checked out the comparison is skipped and the library builds as it does.

## Versions

The library has numbers of its own. Each release follows the API of a release of the Compose Multiplatform library:

| Pantrix UI Android | Pantrix UI (Compose Multiplatform) |
| :--- | :--- |
| 1.1.0 | 1.1.0 (`v1.1.0`, commit `af43e98b`) |
| 1.0.0 | 1.0.0 (`v1.0.0`, commit `3a3cef7b`) |

## Licence

[Apache License 2.0](./LICENSE).
