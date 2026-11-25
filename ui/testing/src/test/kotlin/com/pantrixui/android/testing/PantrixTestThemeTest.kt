@file:Suppress("NoFoundationPrimitive") // The module knows no component of Pantrix's: its field is Compose's own.

package com.pantrixui.android.testing

import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.adaptive.OverlayWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.adaptive.rememberOverlayWindow
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.rememberToday
import com.pantrixui.android.foundation.diagnostics.LocalPantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.files.FilePickRequest
import com.pantrixui.android.foundation.files.FilePicker
import com.pantrixui.android.foundation.files.FileSaver
import com.pantrixui.android.foundation.files.LocalFileSaver
import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.files.rememberFilePicker
import com.pantrixui.android.foundation.files.rememberFileSaver
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.ClipboardTraits
import com.pantrixui.android.foundation.platform.LocalShareSheet
import com.pantrixui.android.foundation.platform.PantrixClipboard
import com.pantrixui.android.foundation.platform.ShareSheet
import com.pantrixui.android.foundation.platform.rememberPantrixClipboard
import com.pantrixui.android.foundation.platform.rememberShareSheet
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.pantrixTestTagOf
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.density.PantrixDensity
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** The theme a test shows a screen in: fixed by default, each of its parts the test's to change, and its services. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixTestThemeTest {
    /** What a screen in the theme reads of it. */
    private data class Seen(
        val platform: PantrixPlatform,
        val dark: Boolean,
        val locale: PantrixLocale,
        val density: PantrixDensity,
        val fontScale: Float,
        val reduced: Boolean
    )

    /**
     * By default a screen has Android's conventions, light, in English, comfortable, at a font scale of one and with
     * motion reduced, whatever the device; its diagnostics are on, and write to Logcat.
     */
    @Test
    fun a_screen_is_shown_the_same_whatever_the_device() = runComposeUiTest {
        var seen: Seen? = null
        var diagnostics: PantrixDiagnostics? = null
        setContent {
            PantrixTestTheme {
                seen = Seen(
                    PantrixTheme.platform,
                    PantrixTheme.colors == PantrixColors.Dark,
                    PantrixTheme.locale,
                    PantrixTheme.density,
                    LocalDensity.current.fontScale,
                    PantrixTheme.motion.reduceMotion
                )
                diagnostics = LocalPantrixDiagnostics.current
            }
        }
        waitForIdle()
        val expected = Seen(PantrixPlatform.of(), false, PantrixLocale.English, PantrixDensity.Comfortable, 1f, true)
        assertEquals(expected, seen)
        assertSame(PantrixDiagnostics.Log, diagnostics)
    }

    /** The device's high contrast text does not reach the screen: its ring is the plain one, as on every device. */
    @Test
    fun the_device_s_high_contrast_does_not_reach_the_screen() = runComposeUiTest {
        Settings.Secure.putInt(RuntimeEnvironment.getApplication().contentResolver, HIGH_CONTRAST, 1)
        var platform: PantrixPlatform? = null
        setContent { PantrixTestTheme { platform = PantrixTheme.platform } }
        waitForIdle()
        assertEquals(PantrixPlatform.of(), platform)
    }

    /** Each part the test gives is the screen's: dark, the language, the density, the font scale. */
    @Test
    fun what_the_test_gives_is_the_screen_s() = runComposeUiTest {
        var seen: Seen? = null
        val pixels = mutableListOf<Float>()
        setContent {
            pixels += LocalDensity.current.density
            PantrixTestTheme(
                dark = true,
                locale = PantrixLocale.Turkish,
                density = PantrixDensity.Compact,
                fontScale = 2f
            ) {
                pixels += LocalDensity.current.density
                seen = Seen(
                    PantrixTheme.platform,
                    PantrixTheme.colors == PantrixColors.Dark,
                    PantrixTheme.locale,
                    PantrixTheme.density,
                    LocalDensity.current.fontScale,
                    PantrixTheme.motion.reduceMotion
                )
            }
        }
        waitForIdle()
        assertEquals(Seen(PantrixPlatform.of(), true, PantrixLocale.Turkish, PantrixDensity.Compact, 2f, true), seen)
        assertEquals(1, pixels.distinct().size, "the font scale leaves the screen's pixels as they are: $pixels")
    }

    /** A window given is the one the screen is told it is in; changing it keeps what the screen holds. */
    @Test
    fun the_screen_is_told_the_window_it_is_given() = runComposeUiTest {
        var window by mutableStateOf<PantrixWindow?>(PantrixWindow(DpSize(400.dp, 800.dp)))
        val classes = mutableListOf<WindowWidthClass>()
        var built = 0
        setContent {
            PantrixTestTheme(window = window) {
                remember { built++ }
                classes += PantrixTheme.window.widthClass
                Box(Modifier.size(10.dp))
            }
        }
        waitForIdle()
        window = PantrixWindow(DpSize(1300.dp, 800.dp))
        waitForIdle()
        assertEquals(listOf(WindowWidthClass.Compact, WindowWidthClass.Large), classes.distinct().take(2))
        assertEquals(1, built, "the screen was built anew")
    }

    /**
     * An overlay opened in a window given covers the room the test draws in, though the screen under it is of no
     * size: a dialog drawn alone is drawn whole, and its buttons can be pressed.
     */
    @Test
    fun an_overlay_in_a_window_given_covers_the_test_s_room() = runComposeUiTest {
        lateinit var overlay: OverlayWindow
        setContent {
            PantrixTestTheme(window = PantrixWindow(DpSize(400.dp, 800.dp))) {
                overlay = rememberOverlayWindow()
            }
        }
        waitForIdle()
        val frame = assertNotNull(overlay.frame, "the frame is placed")
        val room = onRoot().getBoundsInRoot()
        assertEquals(with(density) { room.width.toPx() }, frame.width, 1f, "the frame's width")
        assertEquals(with(density) { room.height.toPx() }, frame.height, 1f, "the frame's height")
    }

    /** The screen copies to the test's clipboard, and is told the clipboard's traits. */
    @Test
    fun a_copy_lands_on_the_test_s_clipboard() = runComposeUiTest {
        val given = TestClipboard(ClipboardTraits(announcedBySystem = true))
        lateinit var copier: PantrixClipboard
        setContent { PantrixTestTheme(clipboard = given) { copier = rememberPantrixClipboard() } }
        waitForIdle()
        assertTrue(copier.traits.announcedBySystem)
        assertTrue(copier.copyText("https://example.com/invite/42", label = "Link"))
        assertEquals("https://example.com/invite/42", given.text())
    }

    /** Given no clipboard, the screen copies to one of the theme's own, and never to the device's. */
    @Test
    fun a_screen_given_no_clipboard_copies_to_the_theme_s_own() = runComposeUiTest {
        var own: Any? = null
        setContent { PantrixTestTheme { own = LocalClipboard.current } }
        waitForIdle()
        assertTrue(own is TestClipboard, "the device's clipboard: $own")
    }

    /**
     * A text field takes the focus and what is typed over the theme's own clipboard, which stands for no clipboard of
     * the system's. The module knows no component of Pantrix's, so the field is Compose's own.
     */
    @Test
    fun a_text_field_takes_the_focus_over_the_theme_s_clipboard() = runComposeUiTest {
        val state = TextFieldState()
        val tag = pantrixTestTagOf("Field", "name")
        setContent { PantrixTestTheme { BasicTextField(state, Modifier.pantrixTestTag(tag)) } }
        onPantrixNode("Field", "name").requestFocus().assertIsFocused().performTextInput("Ada")
        waitForIdle()
        assertEquals("Ada", state.text.toString())
    }

    /** The screen's pickers are the test's. */
    @Test
    fun the_screen_s_pickers_are_the_test_s() = runComposeUiTest {
        val given = TestFilePicker(listOf(PantrixFile("offer.pdf", ByteArray(3))))
        var opened: FilePicker? = null
        setContent { PantrixTestTheme(filePicker = given) { opened = rememberFilePicker() } }
        waitForIdle()
        assertSame(given, opened)
    }

    /** Given no picker, the screen's pickers are the theme's own, which never answers: no window of the system's. */
    @Test
    fun a_screen_given_no_picker_opens_none_of_the_system_s() = runComposeUiTest {
        var opened: FilePicker? = null
        setContent { PantrixTestTheme { opened = rememberFilePicker() } }
        waitForIdle()
        val picked = mutableListOf<PantrixFile>()
        opened?.pick(FilePickRequest()) { picked += it }
        assertTrue(opened is TestFilePicker, "the system's picker: $opened")
        assertEquals(emptyList(), picked)
    }

    /** The screen's saver is the theme's own, which keeps the file: no window opens. A test gives its own inside. */
    @Test
    fun the_screen_s_saver_is_the_theme_s_own_or_the_one_the_test_gives_inside_it() = runComposeUiTest {
        val given = TestFileSaver()
        var used: FileSaver? = null
        var own: FileSaver? = null
        setContent {
            PantrixTestTheme { CompositionLocalProvider(LocalFileSaver provides given) { used = rememberFileSaver() } }
            PantrixTestTheme { own = rememberFileSaver() }
        }
        waitForIdle()
        assertSame(given, used)
        assertTrue(own is TestFileSaver, "the system's saver: $own")
    }

    /**
     * The screen's sheet for sending a text is the theme's own, which keeps the text: no system sheet opens. A test
     * gives its own inside, or none for a screen shown as if it had no sheet.
     */
    @Test
    fun the_screen_s_share_sheet_is_the_theme_s_own_or_the_one_the_test_gives_inside_it() = runComposeUiTest {
        val given = TestShareSheet()
        var used: ShareSheet? = null
        var own: ShareSheet? = null
        var none: ShareSheet? = given
        setContent {
            PantrixTestTheme {
                CompositionLocalProvider(LocalShareSheet provides given) { used = rememberShareSheet() }
            }
            PantrixTestTheme { own = rememberShareSheet() }
            PantrixTestTheme { CompositionLocalProvider(LocalShareSheet provides null) { none = rememberShareSheet() } }
        }
        waitForIdle()
        assertSame(given, used)
        assertTrue(own is TestShareSheet, "the system's sheet: $own")
        assertNull(none)
    }

    /** The screen reads the test's clock at its offset, and its today turns at that clock's midnight. */
    @Test
    fun the_screen_reads_the_test_s_clock() = runComposeUiTest {
        val clock = TestClock(Instant.parse("2026-03-14T03:59:00Z")) { (-4).hours }
        var today: PantrixDate? = null
        setContent { PantrixTestTheme(clock = clock) { today = rememberToday() } }
        waitForIdle()
        assertEquals(PantrixDate(2026, 3, 13), today)
        clock.advanceBy(1.minutes)
        // A second past the minute: the test's clock runs what is due before the end of a step, and not at its end.
        mainClock.advanceTimeBy(61_000)
        assertEquals(PantrixDate(2026, 3, 14), today, "midnight in New York")
    }

    /**
     * A finding of the layout, a tag on two nodes, is reported once it has lasted half a second: the assertion waits
     * for it rather than passing before it comes, even where the test moves its clock by hand.
     */
    @Test
    fun the_assertion_waits_for_a_finding_of_the_layout() = runComposeUiTest {
        val findings = PantrixFindings()
        mainClock.autoAdvance = false
        setContent {
            PantrixTestTheme(findings = findings) {
                Column {
                    Box(Modifier.size(48.dp).pantrixTestTag("Button_save"))
                    Box(Modifier.size(48.dp).pantrixTestTag("Button_save"))
                }
            }
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()
        assertEquals(emptyList(), findings.all, "not yet a second and a half")
        val failure = assertFailsWith<AssertionError> { assertNoFindings(findings) }
        assertTrue("DuplicateTestTag" in failure.message.orEmpty(), "${failure.message}")
    }

    /** What the diagnostics find is kept in the test's findings, and the assertion names it. */
    @Test
    fun the_diagnostics_find_into_the_test_s_findings() = runComposeUiTest {
        val findings = PantrixFindings()
        var named by mutableStateOf("")
        setContent {
            PantrixTestTheme(findings = findings) { Box(Modifier.size(48.dp).checkName("IconButton", named)) }
        }
        waitForIdle()
        val failure = assertFailsWith<AssertionError> { assertNoFindings(findings) }
        assertEquals(listOf(PantrixCheck.MissingName), findings.all.map { it.check })
        assertTrue("MissingName IconButton" in failure.message.orEmpty(), "${failure.message}")
        named = "Close"
        findings.clear()
        waitForIdle()
        assertNoFindings(findings)
    }
}

/** The secure setting behind Android's "high contrast text". */
private const val HIGH_CONTRAST = "high_text_contrast_enabled"
