# Changelog

Türkçesi: [CHANGELOG.tr.md](./CHANGELOG.tr.md)

What changed in Pantrix UI Android, for someone who uses the library.

- **Format:** this file follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the versions follow
  [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
- **Versions:** the library has numbers of its own. Each release says which release of Pantrix UI's Compose
  Multiplatform library it follows the API of (`README.md`, "Versions").
- **Breaking changes:** until 1.0.0, a minor version may break the API. A change that does is marked **Breaking**.
- **What gets a line:** [CONTRIBUTING.md](./CONTRIBUTING.md#the-changelog) says which changes get one, and how it is
  written.

## [Unreleased]

### Added

#### Annotations

`com.pantrixui.android:annotations`

- `@PantrixComponent`, `@PantrixExample` and `@PantrixComponentPart`, which mark a component, its examples and its
  parts, as Pantrix UI's Compose Multiplatform library marks its own.

#### Foundation

`com.pantrixui.android:foundation`

- `PantrixTheme`, on a `DesignPreset` or in Pantrix's own look, light or dark as the system is, with its colours, type
  scale, shapes, spacing, elevation, motion, density and component styles: the tokens of Pantrix UI's design system,
  with the values of the Compose Multiplatform library.
- Plus Jakarta Sans, the theme's typeface, from the library's resources (`PantrixTypeface.Default`). On Android 7.0
  and 7.1 one file stands for every weight, and Android draws the bold itself.
- `PantrixStrings` in English, Turkish and Arabic, `PantrixLocale` with its order of texts, its digits and how it writes
  numbers, and the days and times of `PantrixDate`, `PantrixTime`, `PantrixTimePoint` and `PantrixClock`.
- The adaptive window: `PantrixTheme.window`, with its width and height classes and its posture from the folds Jetpack
  WindowManager tells, `BoxWithPantrixWindow`, `PantrixLayout`, the panes and `Modifier.keepClearOfFolds`.
- Accessibility: Android's 48dp touch target, a focus ring a keyboard sees and that thickens with high contrast text,
  `PantrixModalLayer`, and room for a ring in what scrolls (`Modifier.scrollPadding`).
- The device's services: the clipboard (`PantrixClipboard`), haptics, the keyboard for numbers, paste with Ctrl+V
  (`Modifier.onPaste`), shortcuts written with Ctrl (`PantrixShortcut`), the file picker and saver through the system's
  windows, files dropped from another app, the system bars' icons and the pointer icons.
- Automation tags (`Modifier.pantrixTestTag`, `TestTagPolicy`), shown to UI automation as resource ids, the diagnostics
  of a running screen (`PantrixDiagnostics`), the components' events (`PantrixAnalytics`) and `PantrixIcons`.

#### Components

`com.pantrixui.android:components`

- The elements, each as Pantrix UI's Compose Multiplatform library draws it on Android: `PantrixText` with its roles,
  `PantrixAutoText`, `PantrixLink`, `PantrixIcon`, `PantrixImage`, `PantrixDivider`, `PantrixSpinner`,
  `PantrixSkeleton` and `PantrixSkeletonText`, `PantrixSurface`, `PantrixAvatar`, `PantrixBadge` and
  `PantrixBadgedBox`; the buttons, `PantrixButton`, `PantrixIconButton`, `PantrixButtonGroup` and
  `PantrixSegmentButton`; the choices, `PantrixCheckbox`, `PantrixTriStateCheckbox`, `PantrixRadioButton`,
  `PantrixRadioGroup`, `PantrixSwitchButton` and `PantrixChip`, controlled or bound to a form's field
  (`rememberFormState`, `Rules`); `PantrixFileDrop` and `PantrixFileItem`; and the scroll bar of a column or a list
  (`Modifier.pantrixVerticalScroll`, `Modifier.pantrixScrollBar`). A link is always underlined, as Android has it.

#### Testing

`com.pantrixui.android:testing`

- `PantrixTestTheme`, finding by tag (`onPantrixNode`, `hasPantrixTag`), doubles of the device's services
  (`TestClipboard`, `TestFilePicker`, `TestFileSaver`, `RecordingAnalytics`, `RecordingHaptics`, `TestClock`), assertions
  (`assertNoFindings`, `assertTouchTargetOf`, `performShortcut`, `performPaste`), and `advanceTimeBy` and
  `advanceTimeByFrame`, which tell the composition what the test changed before the clock moves, as Robolectric does
  not.
