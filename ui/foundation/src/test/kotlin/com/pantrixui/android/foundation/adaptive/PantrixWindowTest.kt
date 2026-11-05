package com.pantrixui.android.foundation.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.theme.preset.DesignPreset
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.buildPantrixTypography
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * `PantrixTheme` gives its content the window it is drawn in: `PantrixTheme.window`, with nothing to set up.
 *
 * The window is the one Compose reports and follows it as it is resized. A reader of its class is composed again only
 * when the class changes: a window resized in split screen, or dragged by its edge on a desktop of Android's, reports
 * a new size on every pixel of the drag. A test, a preview or a part of the screen takes a window of its own instead.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixWindowTest {
    @Test
    fun a_window_given_by_its_size_has_the_classes_of_that_size() {
        val window = PantrixWindow(DpSize(700.dp, 900.dp))
        assertEquals(DpSize(700.dp, 900.dp), window.size)
        assertEquals(WindowWidthClass.Medium, window.widthClass)
        assertEquals(WindowHeightClass.Expanded, window.heightClass)
        assertEquals(WindowPosture.Flat, window.posture)
    }

    /**
     * A phone turned on its side is as wide as a tablet and has no height to stack bars in. The width alone would
     * call a phone 874dp across Expanded; the height says what it is.
     */
    @Test
    fun a_phone_on_its_side_is_wide_and_short() {
        val onItsSide = PantrixWindow(DpSize(874.dp, 402.dp))
        assertEquals(WindowWidthClass.Expanded, onItsSide.widthClass)
        assertEquals(WindowHeightClass.Compact, onItsSide.heightClass)

        val smallPhone = PantrixWindow(DpSize(667.dp, 375.dp))
        assertEquals(WindowWidthClass.Medium, smallPhone.widthClass)
        assertEquals(WindowHeightClass.Compact, smallPhone.heightClass)

        val upright = PantrixWindow(DpSize(402.dp, 874.dp))
        assertEquals(WindowWidthClass.Compact, upright.widthClass)
        assertEquals(WindowHeightClass.Medium, upright.heightClass)
    }

    @Test
    fun a_window_given_breakpoints_and_a_posture_keeps_them() {
        val table = WindowPosture(listOf(horizontalHinge))
        val window = PantrixWindow(
            size = DpSize(620.dp, 800.dp),
            posture = table,
            breakpoints = PantrixBreakpoints(medium = 640.dp)
        )
        assertEquals(WindowWidthClass.Compact, window.widthClass)
        assertTrue(window.posture.isTabletop)
    }

    @Test
    fun windows_given_the_same_values_are_equal() {
        assertEquals(PantrixWindow(DpSize(700.dp, 900.dp)), PantrixWindow(DpSize(700.dp, 900.dp)))
        assertNotEquals(PantrixWindow(DpSize(700.dp, 900.dp)), PantrixWindow(DpSize(701.dp, 900.dp)))
    }

    @Test
    fun a_value_left_out_for_a_width_is_the_one_of_the_width_below() {
        assertEquals(listOf(2, 4, 4, 4, 4), widths.map { windowOf(width = it).byWidth(compact = 2, medium = 4) })
        assertEquals(
            listOf("a", "a", "c", "c", "e"),
            widths.map { windowOf(width = it).byWidth(compact = "a", expanded = "c", extraLarge = "e") }
        )
        assertEquals(
            listOf(1, 2, 3, 4, 5),
            widths.map {
                windowOf(width = it).byWidth(compact = 1, medium = 2, expanded = 3, large = 4, extraLarge = 5)
            }
        )
        assertEquals(listOf(1, 1, 1, 4, 4), widths.map { windowOf(width = it).byWidth(compact = 1, large = 4) })
        assertEquals(listOf(7, 7, 7, 7, 7), widths.map { windowOf(width = it).byWidth(compact = 7) })
    }

    @Test
    fun a_value_left_out_for_a_height_is_the_one_of_the_height_below() {
        assertEquals(listOf(44, 56, 56), heights.map { windowOf(height = it).byHeight(compact = 44, medium = 56) })
        assertEquals(
            listOf(1, 2, 3),
            heights.map { windowOf(height = it).byHeight(compact = 1, medium = 2, expanded = 3) }
        )
        assertEquals(listOf(1, 1, 3), heights.map { windowOf(height = it).byHeight(compact = 1, expanded = 3) })
    }

    @Test
    fun the_theme_gives_the_window_compose_reports() = runComposeUiTest {
        var reported = DpSize.Zero
        var window: PantrixWindow? = null
        setContent {
            reported = LocalWindowInfo.current.containerDpSize
            PantrixTheme(darkTheme = false) { window = PantrixTheme.window }
        }
        assertTrue(reported.width > 0.dp && reported.height > 0.dp, "the test's own window has no size: $reported")
        assertEquals(reported, window?.size)
        assertEquals(PantrixBreakpoints.Default.widthClassOf(reported.width), window?.widthClass)
        assertEquals(PantrixBreakpoints.Default.heightClassOf(reported.height), window?.heightClass)
    }

    @Test
    fun the_window_follows_a_resize() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(402.dp, 874.dp))
        var window: PantrixWindow? = null
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                PantrixTheme(darkTheme = false) { window = PantrixTheme.window }
            }
        }
        assertEquals(WindowWidthClass.Compact, window?.widthClass)
        assertEquals(WindowHeightClass.Medium, window?.heightClass)

        info.size = DpSize(874.dp, 402.dp)
        waitForIdle()
        assertEquals(DpSize(874.dp, 402.dp), window?.size)
        assertEquals(WindowWidthClass.Expanded, window?.widthClass)
        assertEquals(WindowHeightClass.Compact, window?.heightClass)
    }

    @Test
    fun a_reader_of_the_class_is_composed_again_only_when_the_class_changes() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(700.dp, 800.dp))
        val composed = mutableListOf<WindowWidthClass>()
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                PantrixTheme(darkTheme = false) { WidthClassReader(onComposed = { composed += it }) }
            }
        }
        waitForIdle()
        assertEquals(listOf(WindowWidthClass.Medium), composed)

        // Every size within the class: what a window dragged wider, or an iPad turning, reports on its way.
        for (width in 701..839 step 6) {
            info.size = DpSize(width.dp, 800.dp)
            waitForIdle()
        }
        assertEquals(listOf(WindowWidthClass.Medium), composed, "composed again while the class stood")

        info.size = DpSize(840.dp, 800.dp)
        waitForIdle()
        assertEquals(listOf(WindowWidthClass.Medium, WindowWidthClass.Expanded), composed)
    }

    /** The size is there for the one who needs it, and that reader pays for it: it follows every change. */
    @Test
    fun a_reader_of_the_size_follows_every_change() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(700.dp, 800.dp))
        val composed = mutableListOf<Dp>()
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                PantrixTheme(darkTheme = false) { WidthReader(onComposed = { composed += it }) }
            }
        }
        info.size = DpSize(710.dp, 800.dp)
        waitForIdle()
        info.size = DpSize(720.dp, 800.dp)
        waitForIdle()
        assertEquals(listOf(700.dp, 710.dp, 720.dp), composed)
    }

    @Test
    fun a_window_whose_size_is_not_known_yet_is_compact() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize.Unspecified)
        var window: PantrixWindow? = null
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                PantrixTheme(darkTheme = false) { window = PantrixTheme.window }
            }
        }
        assertEquals(WindowWidthClass.Compact, window?.widthClass)
        assertEquals(WindowHeightClass.Compact, window?.heightClass)

        info.size = DpSize.Zero
        waitForIdle()
        assertEquals(WindowWidthClass.Compact, window?.widthClass)
        assertEquals(WindowHeightClass.Compact, window?.heightClass)
    }

    @Test
    fun a_window_given_to_the_theme_is_the_one_read() = runComposeUiTest {
        val given = PantrixWindow(DpSize(360.dp, 640.dp))
        var window: PantrixWindow? = null
        setContent {
            PantrixTheme(darkTheme = false, window = given) { window = PantrixTheme.window }
        }
        assertSame(given, window)
    }

    /** A dark region inside a screen is a theme inside a theme: the window a test pinned must not be lost in it. */
    @Test
    fun a_theme_inside_another_keeps_the_window_of_the_outer_one() = runComposeUiTest {
        val given = PantrixWindow(DpSize(360.dp, 640.dp))
        var inner: PantrixWindow? = null
        setContent {
            PantrixTheme(darkTheme = false, window = given) {
                PantrixTheme(darkTheme = true) { inner = PantrixTheme.window }
            }
        }
        assertSame(given, inner)
    }

    /** The theme has two forms, and each gives the window and keeps an outer one. */
    @Test
    fun a_theme_built_on_a_preset_gives_the_window_and_keeps_an_outer_one() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(900.dp, 800.dp))
        val given = PantrixWindow(DpSize(360.dp, 640.dp))
        var own: WindowWidthClass? = null
        var pinned: PantrixWindow? = null
        var kept: PantrixWindow? = null
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                PantrixTheme(preset = PlainPreset) { own = PantrixTheme.window.widthClass }
                PantrixTheme(preset = PlainPreset, window = given) {
                    pinned = PantrixTheme.window
                    PantrixTheme(preset = PlainPreset) { kept = PantrixTheme.window }
                }
            }
        }
        assertEquals(WindowWidthClass.Expanded, own)
        assertSame(given, pinned)
        assertSame(given, kept)
    }

    @Test
    fun a_theme_inside_another_can_be_given_a_window_of_its_own() = runComposeUiTest {
        val pane = PantrixWindow(DpSize(360.dp, 640.dp))
        var outer: WindowWidthClass? = null
        var inner: PantrixWindow? = null
        setContent {
            PantrixTheme(darkTheme = false, window = PantrixWindow(DpSize(1300.dp, 900.dp))) {
                outer = PantrixTheme.window.widthClass
                PantrixTheme(darkTheme = false, window = pane) { inner = PantrixTheme.window }
            }
        }
        assertEquals(WindowWidthClass.Large, outer)
        assertSame(pane, inner)
    }

    /** Without a second theme: a pane that wants its content to answer to the pane, not to the window. */
    @Test
    fun a_part_of_the_screen_can_be_given_a_window_of_its_own() = runComposeUiTest {
        var outer: WindowWidthClass? = null
        var pane: WindowWidthClass? = null
        var after: WindowWidthClass? = null
        setContent {
            PantrixTheme(darkTheme = false, window = PantrixWindow(DpSize(1300.dp, 900.dp))) {
                outer = PantrixTheme.window.widthClass
                CompositionLocalProvider(LocalPantrixWindow provides PantrixWindow(DpSize(360.dp, 900.dp))) {
                    pane = PantrixTheme.window.widthClass
                }
                after = PantrixTheme.window.widthClass
            }
        }
        assertEquals(WindowWidthClass.Large, outer)
        assertEquals(WindowWidthClass.Compact, pane)
        assertEquals(WindowWidthClass.Large, after)
    }

    @Test
    fun breakpoints_given_to_the_window_are_the_ones_it_classes_by() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(620.dp, 800.dp))
        var window: PantrixWindow? = null
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                val own = rememberPantrixWindow(breakpoints = PantrixBreakpoints(medium = 640.dp))
                PantrixTheme(darkTheme = false, window = own) { window = PantrixTheme.window }
            }
        }
        assertEquals(WindowWidthClass.Compact, window?.widthClass)

        info.size = DpSize(640.dp, 800.dp)
        waitForIdle()
        assertEquals(WindowWidthClass.Medium, window?.widthClass)
    }

    @Test
    fun breakpoints_that_change_are_followed() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(620.dp, 800.dp))
        var breakpoints by mutableStateOf(PantrixBreakpoints.Default)
        var widthClass: WindowWidthClass? = null
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                PantrixTheme(darkTheme = false, window = rememberPantrixWindow(breakpoints = breakpoints)) {
                    widthClass = PantrixTheme.window.widthClass
                }
            }
        }
        assertEquals(WindowWidthClass.Medium, widthClass)

        breakpoints = PantrixBreakpoints(medium = 640.dp)
        waitForIdle()
        assertEquals(WindowWidthClass.Compact, widthClass)
    }

    /** The fold's posture is the system's unless given: an app that reads the hinge itself hands its own over. */
    @Test
    fun a_posture_given_to_the_window_is_the_one_read_and_is_followed() = runComposeUiTest {
        var posture by mutableStateOf(WindowPosture.Flat)
        val windows = mutableListOf<PantrixWindow>()
        var read: WindowPosture? = null
        setContent {
            val window = rememberPantrixWindow(posture = posture)
            SideEffect { windows += window }
            PantrixTheme(darkTheme = false, window = window) { read = PantrixTheme.window.posture }
        }
        assertEquals(WindowPosture.Flat, read)

        posture = WindowPosture(listOf(horizontalHinge))
        waitForIdle()
        assertEquals(true, read?.isTabletop)
        assertEquals(2, windows.size)
        assertSame(windows.first(), windows.last(), "the window was replaced when only its posture changed")
    }

    /** No fold is reported off Android, and the common tests do not run there. */
    @Test
    fun the_posture_of_the_system_is_flat_where_no_fold_is_reported() = runComposeUiTest {
        var posture: WindowPosture? = null
        setContent {
            PantrixTheme(darkTheme = false) { posture = PantrixTheme.window.posture }
        }
        assertEquals(WindowPosture.Flat, posture)
    }

    /** A component drawn with no theme around it still has a window to ask: the one Compose reports. */
    @Test
    fun outside_a_theme_the_window_is_the_one_compose_reports() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(1300.dp, 500.dp))
        var width: WindowWidthClass? = null
        var height: WindowHeightClass? = null
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                width = PantrixTheme.window.widthClass
                height = PantrixTheme.window.heightClass
            }
        }
        assertEquals(WindowWidthClass.Large, width)
        assertEquals(WindowHeightClass.Medium, height)

        info.size = DpSize(1700.dp, 1000.dp)
        waitForIdle()
        assertEquals(WindowWidthClass.ExtraLarge, width)
        assertEquals(WindowHeightClass.Expanded, height)
    }

    /** One width in each class, narrowest first. */
    private val widths = listOf(400.dp, 700.dp, 900.dp, 1300.dp, 1700.dp)

    /** One height in each class, shortest first. */
    private val heights = listOf(400.dp, 700.dp, 1000.dp)

    private val horizontalHinge = WindowFold(
        bounds = Rect(left = 0f, top = 1104f, right = 1840f, bottom = 1104f),
        orientation = FoldOrientation.Horizontal,
        isHalfOpened = true,
        isSeparating = true,
        isOccluding = false
    )

    private fun windowOf(
        width: Dp = 700.dp,
        height: Dp = 700.dp
    ): PantrixWindow = PantrixWindow(DpSize(width, height))

    /** The theme's window is the one Android reports for the activity's window: a phone's, held upright. */
    @Test
    @Config(qualifiers = UPRIGHT_PHONE)
    fun the_theme_gives_the_window_android_reports() = runComposeUiTest {
        var window: PantrixWindow? = null
        setContent {
            PantrixTheme(darkTheme = false) { window = PantrixTheme.window }
        }
        assertEquals(DpSize(400.dp, 800.dp), window?.size)
        assertEquals(WindowWidthClass.Compact, window?.widthClass)
        assertEquals(WindowHeightClass.Medium, window?.heightClass)
    }

    @Test
    @Config(qualifiers = PHONE_ON_ITS_SIDE)
    fun android_reports_a_phone_on_its_side_as_wide_and_short() = runComposeUiTest {
        var window: PantrixWindow? = null
        setContent {
            PantrixTheme(darkTheme = false) { window = PantrixTheme.window }
        }
        assertEquals(DpSize(874.dp, 402.dp), window?.size)
        assertEquals(WindowWidthClass.Expanded, window?.widthClass)
        assertEquals(WindowHeightClass.Compact, window?.heightClass)
    }
}

/** A preset with nothing of its own: the theme's second form needs one to be built on. */
internal object PlainPreset : DesignPreset {
    override val name: String = "Plain"

    override fun colors(dark: Boolean): PantrixColors = if (dark) PantrixColors.Dark else PantrixColors.Light

    @Composable
    override fun typography(): PantrixTypography = buildPantrixTypography()

    @Composable
    override fun shapes(): PantrixShapes = PantrixShapes()
}

/** Tells [onComposed] the width class each time it is composed. */
@Composable
private fun WidthClassReader(onComposed: (WindowWidthClass) -> Unit) {
    val widthClass = PantrixTheme.window.widthClass
    SideEffect { onComposed(widthClass) }
}

/** Tells [onComposed] the width each time it is composed. */
@Composable
private fun WidthReader(onComposed: (Dp) -> Unit) {
    val width = PantrixTheme.window.size.width
    SideEffect { onComposed(width) }
}

/** Two windows of a phone: held upright, and one 874dp across on its side. */
private const val UPRIGHT_PHONE = "w400dp-h800dp-mdpi"
private const val PHONE_ON_ITS_SIDE = "w874dp-h402dp-land-mdpi"
