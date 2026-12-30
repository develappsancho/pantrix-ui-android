# Setting up an app

How an Android app on Jetpack Compose takes Pantrix UI Android in: the repository, the dependencies, the theme in its
activity, drawing edge to edge, and the rules an app's own detekt keeps.

Contents: Repository · Dependencies · The theme in the activity · Edge to edge · The rules an app keeps

## Repository

Pantrix UI Android is in a Maven repository of its own, and the app's `settings.gradle.kts` names it beside Google's and
Maven Central. It asks for no account and no token:

```kotlin
dependencyResolutionManagement {
    repositories {
        maven("https://develappsancho.github.io/pantrix-ui-android/maven") {
            content { includeGroup("com.pantrixui.android") }
        }
        google()
        mavenCentral()
    }
}
```

The same packages are on GitHub Packages (`https://maven.pkg.github.com/develappsancho/pantrix-ui-android`) for a team
that reads its libraries from there. GitHub asks for a token to read them, which stands in `~/.gradle/gradle.properties`
and never in the project: an assistant asks the person to put it there, and does not write it itself.

A version being built is put into the local Maven repository by `./gradlew publishToMavenLocal` in the library's
repository, and the app names `mavenLocal()` for it.

## Dependencies

The app module's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.pantrixui.android:components:1.2.0-SNAPSHOT")
    testImplementation("com.pantrixui.android:testing:1.2.0-SNAPSHOT")
    // The activity a test draws in: an app takes manifests from what its debug build has, and not from its tests.
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    // The tests draw on Robolectric's Android, with Google's Compose test rule and kotlin.test's JUnit 4 annotations.
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation(kotlin("test-junit"))
}

android {
    testOptions {
        // The library's typefaces, icons and words are Android resources, which a Robolectric test reads.
        unitTests.isIncludeAndroidResources = true
    }
}
```

- `components` brings `foundation` and `annotations` with it: `PantrixTheme`, the tokens and the system's services
  need no line of their own.
- `testing` goes into the test source set alone and brings Google's Compose test API with it. The activity a Compose
  test starts is declared by `ui-test-manifest`: a library module's tests get it from `testing`, and an app module
  names it in `debugImplementation`. Without it a test stops with "Unable to resolve activity for Intent".
- The library is built with Kotlin 2.5.0 and Google's Compose 1.13 (the bill of materials `2026.12.00`), against
  Android 37.2, and runs on Android 7.0 (API 24) and newer: an app uses these versions or newer ones.
- No Material dependency is needed. An app that keeps Material 3 adds `com.pantrixui.android:material3`
  ([material3.md](material3.md)).

## The theme in the activity

Everything Pantrix draws stands inside a `PantrixTheme`. The app's activity puts it at the root of what it draws, once:

```kotlin
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pantrixui.android.foundation.theme.PantrixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PantrixTheme {
                AppNavigation()
            }
        }
    }
}
```

`PantrixTheme { … }` is Pantrix's own look, light or dark as the system is. A brand's look is
`PantrixTheme(preset = Brand) { … }` ([theming.md](theming.md)). The theme tells the content the window it is drawn
in, the language and the system's settings by itself: nothing else is set up for them. Its typefaces are the
library's font resources, which Android has at once: no text is drawn in a fallback face first.

## Edge to edge

`enableEdgeToEdge()` lets the app draw behind the status bar and the navigation bar, as an app for Android 15 and
newer does in any case:

- `PantrixScaffold` and its bars keep their content clear of the system bars and the cutout by the window's insets
  ([layout.md](layout.md)).
- The outermost `PantrixTheme` makes the bars' icons follow the app's theme rather than the system's: dark icons on a
  light theme, light ones on a dark theme, also where the app's choice is not the system's.
- An activity that is not made again when the screen turns (`configChanges` in the manifest) keeps its screens' state
  in place; one that is made again keeps what it saved with `rememberSaveable`.

## The rules an app keeps

The rules of [SKILL.md](../SKILL.md) that a machine can check are published as detekt rules,
`com.pantrixui.android:detekt-rules`:

```kotlin
dependencies {
    detektPlugins("com.pantrixui.android:detekt-rules:1.2.0-SNAPSHOT")
}
```

Built upon detekt's default configuration (`buildUponDefaultConfig = true`), the rule set turns three rules on:
`FixedSideLayout` (start and end, not left and right), `ImageWithoutDescription` (an image says what it shows) and
`UntaggedControl` (every control a `tagKey`). An app with no Material turns on `NoMaterialImport` as well:

```yaml
PantrixUIRule:
  NoMaterialImport:
    active: true
```

The rule classes are compiled for JVM 17: the JDK that runs detekt is 17 or newer.
