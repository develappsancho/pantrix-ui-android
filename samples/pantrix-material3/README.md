# Pantrix Material 3 sample

An app that is written in one theme and draws two design systems with it. Its screen holds the same small form twice,
once in Material 3's components and once in Pantrix's, and the two read alike: one theme, made into the other by the
bridge, [`com.pantrixui.android:material3`](../../ui/material3/src). The Material 3 guide of Pantrix UI's Compose
Multiplatform library (`docs/guide/material3/MATERIAL3_GUIDE.md`, in Turkish) has the mappings.

The app starts as a Material app, in its brand's teal scheme: `PantrixThemeFromMaterial` gives Pantrix's form the
scheme's colours, type and shapes. Its control turns it into a Pantrix app, in Pantrix's own theme:
`MaterialThemeFromPantrix` gives Material's form Pantrix's. The screen moves into the other theme with what its forms
hold, so only their look changes. Each form ends with the other system's text on its own fill, wrapped in
`PantrixContentFromMaterial` or `MaterialContentFromPantrix`, so that it reads there. The dark switch turns both
themes dark, and with them the system bars' icons: the outermost Pantrix theme sets them, with no code in the app.

## Running it

```bash
./gradlew :samples:pantrix-material3:app:installDebug
```

## Layout

| Path | What it is |
| :--- | :--- |
| [`shared`](./shared/src) | The themes, the screen and their tests |
| [`app`](./app) | The app: an activity around `Material3SampleApp()` |

In `shared/src/main`:

| File | What it holds |
| :--- | :--- |
| `SampleThemes.kt` | The app's two themes made of one (`ThemeSource`), and the brand's Material schemes |
| `SampleScreen.kt` | The theme's controls, and the form in both systems' components |
| `Material3SampleApp.kt` | The app, which keeps the theme it is written in and the dark |

## Tests

```bash
./gradlew :samples:pantrix-material3:shared:testDebugUnitTest
```

They run on Robolectric. `SampleThemesTest` holds both directions, each with the colours the other system's
components read, and the screen's control, which turns the app from one into the other and keeps what its forms hold.

The sample uses Material directly, as a Material app does: the rule that keeps Material out of the library and the
demo (`NoMaterialImport`) is off for it. It is not published: it takes the library as project dependencies.
