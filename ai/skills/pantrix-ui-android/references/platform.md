# Languages and the system's services

What the theme gives a screen beyond its look: the language and the words the components say, numbers, dates and
alphabetical order by language, the system's settings, and the services a screen asks Android for. The pages
`language`, `platform`, `haptics`, `clipboard`, `files`, `shortcuts`, `analytics` and `diagnostics` have every example.

## Language and reading direction

- **The language.** `PantrixLocale` is a language and the direction of its script: `PantrixLocale.English`,
  `PantrixLocale.Turkish`, `PantrixLocale.Arabic`, or `PantrixLocale.forLanguageTag("de-DE")`. The theme takes the
  system's, or the app's own where Android 13's per-app language gives it one, unless it is given one:
  `PantrixTheme(locale = …) { … }`. `PantrixTheme.locale` is the nearest theme's.
- **The direction** follows the language: a component reads it from Compose's `LocalLayoutDirection`, which the theme
  sets. A layout written with start and end turns round by itself (rule 6 of [SKILL.md](../SKILL.md)).
- **The components' words.** `PantrixStrings` holds what the components say by themselves: "Close", "Loading", what
  TalkBack is told. Turkish, English and Arabic come with it (`PantrixStrings.forLocale(locale)`); another language is
  a pack's copy, `PantrixStrings.English.copy { close = "Schließen" }`, given as `PantrixTheme(strings = …)`. The
  theme never translates the app's own texts: those come from the app's string resources.

## Numbers, dates and order

Each is written in the theme's language, its digits included:

```kotlin
import androidx.compose.runtime.Composable
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.theme.PantrixTheme

@Composable
fun OrderLine(total: Double, share: Double, due: PantrixDate) {
    val strings = PantrixTheme.strings
    PantrixText(text = strings.decimal(total))                      // 1,234.56 · 1.234,56 · ١٬٢٣٤٫٥٦
    PantrixText(text = strings.percent(share))                      // 26% · %26 · ٢٦٪
    PantrixText(text = strings.date(due.day, due.month, due.year))  // Oct 17, 2026 · 17 Eki 2026
}
```

- **Numbers.** `strings.decimal(value, fractionDigits, minFractionDigits, grouped)`, `strings.compact(value)` (`1.2K`)
  and `strings.percent(share)`. `Int.toString()` and `String.format` write neither the language's separators nor its
  digits.
- **Dates and times.** `PantrixDate` and `PantrixTime` need no date library. `strings.date`, `strings.longDate`,
  `strings.longMonthYear` and `strings.weekday` write them; `PantrixDate.parse("2026-10-17")` and `toString()` are ISO
  8601. The first day of the week is the language's: `PantrixLocale.firstDayOfWeek`.
- **Today.** `rememberToday()` in a screen: it reads the screen's clock, `LocalPantrixClock`, which a test or a preview
  gives, and is read again at midnight. `PantrixDate.today()` reads the device's clock once.
- **Alphabetical order.** `rememberTextOrder()` is a `Comparator<String>` in the theme's language: in Turkish `ı`
  comes before `i`, and `Ç` after `C`. `sortedWith(rememberTextOrder())` sorts a list as a reader expects.

## Android's conventions and the system

- **The conventions.** `PantrixTheme.platform` is `PantrixPlatform`: its smallest touch target (`minTouchTarget`,
  48dp) and its focus ring, which shows for a keyboard alone and is wider while the system's high-contrast text is on.
  The components draw Android's geometry from it. There is no platform to ask about: the library runs on Android
  alone.
- **The system's settings.** `systemReduceMotion()` (the animator duration scale at nought), `systemIsInHighContrast()`,
  `systemDifferentiatesWithoutColor()`, `systemPantrixLocale()`, `systemUtcOffset()`. The theme reads the ones its
  components need by itself: reduced motion sets every duration of `PantrixTheme.motion` to nought. A setting is read
  when the theme is composed: one changed while the app is open counts from the next time its screen is made.

## Services

Each asks Android for what it needs, and says where Android cannot give it.

- **Haptics.** `PantrixTheme.haptics.perform(HapticType.Success)`: a meaning (`Selection`, `ToggleOn`, `ToggleOff`,
  `Success`, `Warning`, `Error`, `Impact`, `LongPress`, `KeyPress`), never a vibration pattern; Android plays each by
  the system's own constants, as the touch feedback setting allows. The components play their own.
  `PantrixTheme(haptics = PantrixHaptics.NoOp)` turns them off.
- **Clipboard.** `rememberPantrixClipboard()` and its suspending `copyText(text, label)`, which returns whether the
  text got there. On Android 13 and later the system shows what was copied itself, and
  `currentClipboardTraits().announcedBySystem` tells the app not to say it again. `readText()` reads the plain text
  there, for a paste button; Android 12 and later tell the reader the app read it. `Modifier.onPaste { text -> }`
  hears Ctrl+V on a hardware keyboard around the focus where no text field takes it.
- **Files.** `rememberFilePicker()` and `pick(FilePickRequest(accept, multiple)) { files -> … }` open the system's
  document picker, and its photo picker where only pictures are asked for: no permission is asked. A `PantrixFile`
  reads its content when it is asked for. `Modifier.fileDropTarget(onOver, onFiles)` takes files dragged in from
  another app beside this one, in split screen or a tablet's desktop mode; it is never the only way in, and
  `PantrixFileDrop` is the component built on both. `rememberFileSaver()` and
  `save(PantrixFile(name, bytes, mimeType)) { result -> … }` give the user a file the app made, in the system's window
  for a new document: `FileSaveResult.Saved`, `Cancelled` or `Failed`.
- **Sending to another app.** `rememberShareSheet()` gives Android's chooser, or null where a test or a preview gives
  none. `sheet.share(text, title) { result -> … }` answers a `ShareResult`: `Started`, since the chooser does not say
  what was chosen, `Cancelled` or `Failed`; `Shared` is what a sheet of the app's own may say. Files go with
  `sheet.share(files = listOf(PantrixFile(name, bytes)), text = …) { … }`, and the app declares no provider; where
  `sheet.takesFiles` is false, offer `rememberFileSaver()`.
- **Keyboard shortcuts.** `PantrixShortcut(Key.S, ctrl = true)` is Ctrl+S, and `PantrixShortcut('?')` the character,
  whichever key types it, heard where no field takes it. `Modifier.onShortcut(shortcut) { … }` listens for one, and
  `Modifier.shortcutRoot()` on the window's root hears it while nothing has the focus.
  `shortcut.written()` is how Android writes it, `Ctrl+S`, and `PantrixKeycaps` puts it on caps.
- **Pointer shapes.** `Modifier.pointerHoverIcon(PantrixPointerIcons.ResizeHorizontal)` (and `ResizeVertical`) over a
  handle that is dragged: a mouse's pointer shows it, on Android 7.0 and later.
- **Analytics.** `PantrixTheme(analytics = PantrixAnalytics { event -> … })` receives every component's events: a
  `PantrixUiEvent` of `component`, `action`, `testTag`, `screen` and `props`, never what was typed.
  `LocalPantrixAnalytics` takes the app's own events to the same place. A key that goes into an event, a row's or an
  option's, is never personal data.
- **Diagnostics.** In a debug build, `PantrixTheme(diagnostics = PantrixDiagnostics.Log)` writes what a running screen
  shows wrong to Logcat: one tag on two nodes, colours that do not read, a squeezed touch target, a blank name, a
  language with no strings, a shadowed shortcut. `PantrixFindings` keeps them for a test and for
  `PantrixDiagnosticsInspector`. A release build leaves them `PantrixDiagnostics.Off`, the default.
