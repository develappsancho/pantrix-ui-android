package com.pantrixui.android.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.android.components.container.tabletop.TabletopControls
import com.pantrixui.android.components.container.tabletop.TabletopScope
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Content and its controls are laid out for how a foldable is held: halves at a fold laid on a table, side by side
 * at an upright one, and the controls under the content or over it where no fold divides the room.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TabletopLayoutTest {
    /**
     * With no fold, the controls are as tall as they are at the bottom, and the content takes the rest above them.
     * The controls are told the whole room as their window: how tall they are is theirs to choose.
     */
    @Test
    fun flat_the_controls_are_below_the_content() = runComposeUiTest {
        setContent { TestTheme { Tabletop() } }
        assertSpan(CONTENT, top = 0.dp, height = 520.dp)
        assertSpan(CONTROLS, top = 520.dp, height = CONTROLS_HEIGHT)
        assertAlong(CONTENT, left = 0.dp, width = 400.dp)
        assertAlong(CONTROLS, left = 0.dp, width = 400.dp)
        assertEquals("Flat", onNodeWithTag(TOLD).fetchText())
        assertEquals("Compact 400×520", onNodeWithTag(CONTENT_WINDOW).fetchText(), "the content's room as its window")
        assertEquals("Compact 400×600", onNodeWithTag(CONTROLS_WINDOW).fetchText(), "the controls may take the room")
    }

    /** Over the content, the controls are at its bottom, and the content takes the whole room under them. */
    @Test
    fun flat_the_controls_can_be_over_the_content() = runComposeUiTest {
        setContent { TestTheme { Tabletop(flatControls = TabletopControls.Overlay) } }
        assertSpan(CONTENT, top = 0.dp, height = 600.dp)
        assertSpan(CONTROLS, top = 520.dp, height = CONTROLS_HEIGHT)
    }

    /** Controls taller than the room are kept to it, and leave the content nothing. */
    @Test
    fun flat_controls_are_no_taller_than_the_room() = runComposeUiTest {
        setContent { TestTheme { Tabletop(controlsHeight = 900.dp) } }
        assertSpan(CONTROLS, top = 0.dp, height = 600.dp)
        assertExact(0.dp, onNodeWithTag(CONTENT).getUnclippedBoundsInRoot().height, "the content's height")
    }

    /**
     * On a table, the content fills the half above the fold and the controls the half below, whatever their own
     * height and wherever the controls are when flat; the fold's strip is kept clear.
     */
    @Test
    fun on_a_table_the_content_is_above_the_fold_and_the_controls_below() = runComposeUiTest {
        setContent {
            TestTheme {
                Folded(FoldOrientation.Horizontal) { Tabletop(flatControls = TabletopControls.Overlay) }
            }
        }
        assertSpan(CONTENT, top = 0.dp, height = 290.dp)
        assertSpan(CONTROLS, top = 310.dp, height = 290.dp)
        assertAlong(CONTENT, left = 0.dp, width = 400.dp)
        assertAlong(CONTROLS, left = 0.dp, width = 400.dp)
        assertEquals("Tabletop", onNodeWithTag(TOLD).fetchText())
        assertEquals("Compact 400×290", onNodeWithTag(CONTENT_WINDOW).fetchText(), "the content's room as its window")
        assertEquals("Compact 400×290", onNodeWithTag(CONTROLS_WINDOW).fetchText(), "the controls' room as theirs")
    }

    /** Held like a book, the content is at the start of the fold and the controls past it. */
    @Test
    fun like_a_book_the_two_stand_at_each_side_of_the_fold() = runComposeUiTest {
        setContent { TestTheme { Folded(FoldOrientation.Vertical) { Tabletop() } } }
        assertAlong(CONTENT, left = 0.dp, width = 190.dp)
        assertAlong(CONTROLS, left = 210.dp, width = 190.dp)
        assertSpan(CONTROLS, top = 0.dp, height = 600.dp)
        assertEquals("Book", onNodeWithTag(TOLD).fetchText())
    }

    /** Read from the right, the content is at the right of the fold. */
    @Test
    fun from_the_right_the_content_is_at_the_right_of_the_fold() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Folded(FoldOrientation.Vertical) { Tabletop() }
                }
            }
        }
        assertAlong(CONTENT, left = 210.dp, width = 190.dp)
        assertAlong(CONTROLS, left = 0.dp, width = 190.dp)
    }

    /** A fold that does not cross the layout's own room leaves it flat. */
    @Test
    fun a_fold_outside_the_layout_leaves_it_flat() = runComposeUiTest {
        setContent {
            TestTheme {
                Folded(FoldOrientation.Horizontal, window = DpSize(400.dp, 1400.dp), foldAt = 1000.dp) {
                    Column { Tabletop() }
                }
            }
        }
        assertEquals("Flat", onNodeWithTag(TOLD).fetchText())
        assertSpan(CONTROLS, top = 520.dp, height = CONTROLS_HEIGHT)
    }

    /** As the posture changes the two parts stay in the composition: what they remember is kept. */
    @Test
    fun the_parts_keep_what_they_remember_as_the_posture_changes() = runComposeUiTest {
        var folded by mutableStateOf(false)
        setContent {
            TestTheme { Folded(if (folded) FoldOrientation.Horizontal else null) { Tabletop() } }
        }
        onNodeWithTag(COUNTER).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        folded = true
        waitForIdle()
        assertEquals("Tabletop", onNodeWithTag(TOLD).fetchText())
        assertEquals("1", onNodeWithTag(COUNTER).fetchText(), "kept on the table")
    }

    /** TalkBack reads each part as one group. */
    @Test
    fun each_part_is_read_as_one_group() = runComposeUiTest {
        setContent { TestTheme { Tabletop() } }
        listOf(CONTENT, CONTROLS).forEach { tag ->
            val group = onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.IsTraversalGroup)
            assertEquals(true, group, "$tag is one group")
        }
    }

    /** The room is to be bounded both ways: there is nothing to share otherwise. */
    @Test
    fun a_room_unbounded_in_height_is_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalStateException> {
            setContent {
                TestTheme {
                    Box(Modifier.size(400.dp, 600.dp).verticalScroll(rememberScrollState())) {
                        PantrixTabletopLayout(
                            content = { Box(Modifier.size(10.dp)) },
                            controls = { Box(Modifier.size(10.dp)) }
                        )
                    }
                }
            }
        }
        assertTrue("bounded room" in refused.message.orEmpty(), "said why: ${refused.message}")
    }

    /** The layout in a room of 400 by 600dp, its controls [controlsHeight] tall, telling what it was told. */
    @Composable
    private fun Tabletop(
        flatControls: TabletopControls = TabletopControls.Below,
        controlsHeight: Dp = CONTROLS_HEIGHT
    ) {
        PantrixTabletopLayout(
            content = {
                Column(Modifier.fillMaxSize()) {
                    Told(this@PantrixTabletopLayout)
                    WindowTold(CONTENT_WINDOW)
                }
            },
            controls = {
                Column(Modifier.fillMaxWidth().height(controlsHeight)) {
                    Counter(COUNTER)
                    WindowTold(CONTROLS_WINDOW)
                }
            },
            modifier = Modifier.size(ROOM),
            flatControls = flatControls,
            tagKey = KEY
        )
    }

    /**
     * [content] in a window [window] big, with a fold of [orientation] at [foldAt] from its top or its start and 10dp
     * kept clear each side, or none.
     */
    @Composable
    private fun Folded(
        orientation: FoldOrientation?,
        window: DpSize = ROOM,
        foldAt: Dp = Dp.Unspecified,
        content: @Composable () -> Unit
    ) {
        val density = LocalDensity.current
        val upright = orientation == FoldOrientation.Vertical
        val folds = if (orientation == null) {
            emptyList()
        } else {
            with(density) {
                val length = if (upright) window.width else window.height
                val at = if (foldAt == Dp.Unspecified) length.toPx() / 2 else foldAt.toPx()
                val clear = 10.dp.toPx()
                val across = (if (upright) window.height else window.width).toPx()
                listOf(
                    // A hinge 20dp wide, between two screens.
                    WindowFold(
                        bounds = if (upright) {
                            Rect(at - clear, 0f, at + clear, across)
                        } else {
                            Rect(0f, at - clear, across, at + clear)
                        },
                        orientation = orientation,
                        isHalfOpened = true,
                        isSeparating = true,
                        isOccluding = true
                    )
                )
            }
        }
        val framed = PantrixWindow(window, posture = WindowPosture(folds))
        PantrixWindowFrame(framed, Modifier.size(window), content = content)
    }

    /** How the layout laid its parts out. */
    @Composable
    private fun Told(scope: TabletopScope) {
        PantrixText(text = scope.arrangement.name, modifier = Modifier.testTag(TOLD))
    }

    /** The window a part is told: its width class, its width and its height in dp. */
    @Composable
    private fun WindowTold(tag: String) {
        val window = PantrixTheme.window
        val size = "${window.size.width.value.roundToInt()}×${window.size.height.value.roundToInt()}"
        PantrixText(text = "${window.widthClass} $size", modifier = Modifier.testTag(tag))
    }

    /** A count kept with `remember`, raised by a click. */
    @Composable
    private fun Counter(tag: String) {
        var count by remember { mutableIntStateOf(0) }
        PantrixText(text = "$count", modifier = Modifier.testTag(tag).clickable { count++ })
    }

    private fun SemanticsNodeInteraction.fetchText(): String =
        fetchSemanticsNode().config[SemanticsProperties.Text].joinToString { it.text }

    /** Where [tag]'s node is from the top of the room, and how tall: a layout places it exactly. */
    private fun ComposeUiTest.assertSpan(
        tag: String,
        top: Dp,
        height: Dp
    ) {
        val bounds = onNodeWithTag(tag).getUnclippedBoundsInRoot()
        assertExact(top, bounds.top, "$tag's top")
        assertExact(height, bounds.height, "$tag's height")
    }

    /** Where [tag]'s node is from the start of the room, and how wide. */
    private fun ComposeUiTest.assertAlong(
        tag: String,
        left: Dp,
        width: Dp
    ) {
        val bounds = onNodeWithTag(tag).getUnclippedBoundsInRoot()
        assertExact(left, bounds.left, "$tag's left")
        assertExact(width, bounds.width, "$tag's width")
    }

    private fun assertExact(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue(abs((expected - actual).value) < EXACT, "$what: expected $expected, was $actual")
    }

    private companion object {
        const val KEY = "player"
        const val CONTENT = "TabletopContent_$KEY"
        const val CONTROLS = "TabletopControls_$KEY"
        const val TOLD = "told"
        const val COUNTER = "counter"
        const val CONTENT_WINDOW = "content_window"
        const val CONTROLS_WINDOW = "controls_window"
        val ROOM = DpSize(400.dp, 600.dp)
        val CONTROLS_HEIGHT = 80.dp

        /** Less than a pixel: where a layout places a part. */
        const val EXACT = 0.5f
    }
}
