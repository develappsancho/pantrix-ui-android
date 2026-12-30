# Testing a screen

How an app's UI test finds Pantrix's components, draws the screen the same on every machine, keeps the machine out
of it, and checks what TalkBack and a finger meet. The helpers are `com.pantrixui.android:testing`, in the package
`com.pantrixui.android.testing`; [setup.md](setup.md) adds it to the app's test source set.

Contents: Automation tags · A test · The same screen on every machine · Checks · Running · Previews · On a device

## Automation tags

Every component carries a tag built from its name and the `tagKey` it is given, the same in every language:

- `PantrixButton(tagKey = "pay")` is `Button_pay`. A component bound to a form's field is tagged by the field's `id`.
- `TestScope("Checkout") { … }` puts the section's name before the tags inside it, and sections nest:
  `Checkout.Payment.Button_pay`.
- A control's parts are named inside its tag: `Select_country.SelectOption_tr`, `NavigationBar_main.Item_inbox`. Each
  component's KDoc and page say its parts.
- A component given no `tagKey` is tagged by the place of its call, which moves when the code does: every component a
  test or a flow presses is given one.
- A key is normalised as a tag: `"Save draft"` and `"save_draft"` are one tag. It is never built from visible text.
- `PantrixTheme(testTagPolicy = TestTagPolicy.Off)` puts no tags in a release build's semantics; the events still
  carry them.

## A test

```kotlin
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.testing.PantrixTestTheme
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.assertNoFindings
import com.pantrixui.android.testing.onPantrixNode
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class CheckoutScreenTest {
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun paying_reports_the_press_and_the_screen_has_no_findings() = runComposeUiTest {
        val findings = PantrixFindings()
        val analytics = RecordingAnalytics()
        setContent {
            PantrixTestTheme(findings = findings, analytics = analytics) { CheckoutScreen() }
        }
        onPantrixNode("TextField", "card_number").requestFocus().performTextInput("4242424242424242")
        onPantrixNode("Button", "pay").performClick()
        assertEquals(listOf("click"), analytics.eventsOf("Button").map { it.action })
        assertNoFindings(findings)
    }
}
```

- **Finding.** `onPantrixNode(component, tagKey, scope)` is the one node, `onAllPantrixNodes(…)` every one in the
  tree's order, `hasPantrixTag(…)` a `SemanticsMatcher`. A component in a `TestScope` is found with its whole chain:
  `onPantrixNode("Button", "pay", scope = "Checkout.Payment")`. `pantrixTags()` lists what the screen carries, for
  writing a new test or a flow.
- **The component's name** is the first part of its tag, which the documents give with each component: mostly the
  composable's name without `Pantrix` (`Button`, `TextField`, `Select`), `IconButton` for `PantrixBackButton`, `Chart`
  for the charts drawn on `PantrixChart`. [components.md](components.md) lists each one's tags.
- **Experimental API.** `runComposeUiTest` is `@ExperimentalTestApi` in Compose's ui-test, and so are the helpers that
  take a `ComposeUiTest`: `assertNoFindings`, `advanceTimeBy`, `advanceTimeByFrame` and the windows' `untilShown`.
- **v2's runner.** `runComposeUiTest` comes from `androidx.compose.ui.test.v2`, whose coroutines run as a test's do.
  Pantrix's helpers take either runner's `ComposeUiTest`.
- **`setContent` is called once** in a test; a value that changes is given as a `mutableStateOf`.

## The same screen on every machine

`PantrixTestTheme` fixes what a screen would otherwise take from the machine: `dark` (false), `locale`
(`PantrixLocale.English`), `density`, `fontScale`, a reduced motion, a clipboard and a file picker of its own. It
takes the doubles as parameters:

| Double | What it keeps |
| :--- | :--- |
| `RecordingAnalytics()` | The components' events, in order: `events`, `eventsOf("Button")` |
| `RecordingHaptics()` | The haptics played: `played` |
| `TestClipboard()` | What the screen copied: `text()`, `texts()`; its `traits` play a clipboard that cannot be read or one the system announces |
| `TestFilePicker(files)` | Answers every pick with `files` |
| `TestFileSaver(result)` | The files the screen saved, `files`; given inside the theme through `LocalFileSaver` |
| `TestShareSheet(result)` | The texts the screen sent to another app, `shared` (`SharedText`), and the files, `sharedFiles` (`SharedFiles`); given inside the theme through `LocalShareSheet`, which `null` makes a screen with no sheet |
| `TestClock(now, utcOffset)` | The screen's clock, which moves only when the test moves it: `advanceBy(…)` |
| `PantrixFindings()` | What the diagnostics found, for `assertNoFindings` |

- A test of a screen that shows a date or a time gives it a `TestClock`, and reads it at two offsets from UTC: one
  offset alone may be the machine's own.
- The doubles go in by the theme's parameters: a `CompositionLocalProvider` outside `PantrixTestTheme` is overridden by
  the theme's own values.
- `window = PantrixWindow(DpSize(…))` draws the screen in a window of that size, and with a `posture`, folded.

## Checks

- `assertHasName(name)`: what TalkBack calls the node.
- `assertTouchTargetOf()`: the node's touch target is Android's 48dp; `assertTouchTargetOf(PantrixPlatform.of(…))`
  for a theme of other conventions.
- `performShortcut(shortcut)`: the shortcut's keys on a hardware keyboard, Ctrl first.
- `performPaste(text, clipboard)`: Ctrl+V with `text` on the test's clipboard, which `Modifier.onPaste` hears.
- `readText()`: what the node says, the text of a field or of a label.

## Running

The tests are the app's local tests, `./gradlew :app:testDebugUnitTest`, on Robolectric's Android in the JVM:

- **The API level** is the module's `src/test/resources/robolectric.properties`: `sdk=34`, and `qualifiers=` gives a
  window of its own (`w1024dp-h768dp-mdpi`), where every control the test presses is inside it.
- **Resources.** `unitTests.isIncludeAndroidResources = true` gives the test the library's typefaces, icons and words.
- **A clock that is held.** Robolectric runs what Compose posts to the main thread only when its looper is drained:
  after `mainClock.autoAdvance = false`, `advanceTimeBy(milliseconds)` and `advanceTimeByFrame()` move the clock and
  deliver what changed with it.
- **Dialogs, sheets and popups** are windows of their own, which the theme tags as it tags the screen. A modal one
  shows its content after its window's first frame: a test calls `untilShown()` past the opening, before it finds the
  overlay's nodes. Robolectric tells no window of a press or a key: `pressOutsideThePopup()` closes a menu or a popover
  as a press beside it does, `pressBesideThePopup(tag)` presses what is beside it as well,
  `pressAsTheWindowDoes(tag, KeyEvent.KEYCODE_ESCAPE)` presses a key by the window's own steps, and
  `leaveTouchModeAsAKeyDoes()` makes the screen one a keyboard is used on.

Screenshots are the app's choice of tool: the module has no helper for them.

## Previews

A preview takes `PantrixPreviewTheme` from foundation, not `PantrixTestTheme`, which goes into the test source set
alone. It fixes dark or light, the window and the clock; the app's own theme goes inside it and keeps them. A
screen's states are a `PreviewParameterProvider`, which a screenshot test walks in `PantrixTestTheme` with the same
dark and moment.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.foundation.theme.PantrixPreviewTheme

@Preview(widthDp = 411, heightDp = 891)
@Composable
private fun CheckoutDarkPreview() {
    PantrixPreviewTheme(dark = true) { AppTheme { CheckoutScreen() } }
}
```

## On a device

The tags reach the device's accessibility tree as the `resource-id`: the theme turns `testTagsAsResourceId` on, and
Pantrix's own overlays do in their windows. A window the app opens itself, a `Popup` or a `Dialog` of its own, puts
`Modifier.pantrixAutomationRoot()` on the root of what it shows: it is a window of its own, which the theme's mark does
not reach. A Maestro flow finds a component by the same tag, and does not break in another language:

```yaml
appId: ${APP_ID}
---
- launchApp
- tapOn:
    id: "Button_browse"
- tapOn:
    id: "TextField_search"
- inputText: "invoice"
```

`id:` is a regular expression: a key that holds `$`, `[` or `(` is escaped.
