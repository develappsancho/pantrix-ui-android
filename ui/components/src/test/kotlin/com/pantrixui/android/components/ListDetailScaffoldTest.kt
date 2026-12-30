package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.pantrixui.android.components.container.common.PaneSpan
import com.pantrixui.android.components.container.common.paneSpan
import com.pantrixui.android.components.container.listdetail.ListDetailScaffoldStyle
import com.pantrixui.android.components.container.listdetail.ListDetailScope
import com.pantrixui.android.components.container.listdetail.ListDetailState
import com.pantrixui.android.components.container.listdetail.PantrixListDetailScaffold
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.platform.PantrixPointerIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.leaveTouchModeAsAKeyDoes
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A list and its detail share the scaffold's room by the room's own class: one at a time where it is narrow, the
 * detail taking the list's place and back bringing the list back; side by side from Expanded on, and with the extra
 * pane beside them from Large on. A fold that divides the room upright is where they meet.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ListDetailScaffoldTest {
    /** The list's width is what is wanted, kept from its least to what leaves the detail and the extra pane theirs. */
    @Test
    fun the_list_is_kept_between_its_least_and_what_the_detail_leaves() {
        fun span(
            room: Float,
            wanted: Float,
            extra: Float = 0f
        ): PaneSpan = paneSpan(room, wanted, gap = 24f, least = 240f, otherLeast = 320f, extra = extra)
        assertEquals(PaneSpan(width = 360f, least = 240f, most = 496f), span(room = 840f, wanted = 360f))
        assertEquals(496f, span(room = 840f, wanted = 600f).width, "no wider than leaves the detail 320")
        assertEquals(240f, span(room = 840f, wanted = 100f).width, "no narrower than its least")
        assertEquals(PaneSpan(width = 112f, least = 112f, most = 112f), span(room = 840f, wanted = 360f, extra = 384f))
        // A room too narrow for both least widths gives the list what the detail leaves, and none past that.
        assertEquals(PaneSpan(width = 156f, least = 156f, most = 156f), span(room = 500f, wanted = 360f))
        assertEquals(PaneSpan(width = 0f, least = 0f, most = 0f), span(room = 300f, wanted = 360f))
    }

    /** In a narrow room the list is alone until an item is opened, and the detail then takes its place. */
    @Test
    fun one_pane_shows_the_detail_in_the_list_s_place() = runComposeUiTest {
        val state = ListDetailState()
        setContent { TestTheme { Scaffold(state, DpSize(400.dp, 600.dp)) } }
        assertTrue(isPlaced(LIST))
        assertFalse(exists(detailOf("a")))
        state.select("a")
        waitForIdle()
        assertFalse(isPlaced(LIST), "the list is not placed under the detail")
        assertBounds(detailOf("a"), left = 0.dp, width = 400.dp)
        assertEquals("1 true true", onNodeWithTag(SCOPE).fetchText(), "the panes are told there is one")
        state.back()
        waitForIdle()
        assertTrue(isPlaced(LIST))
        assertFalse(exists(detailOf("a")))
        assertNull(state.selectedKey)
    }

    /** Back, from the activity's dispatcher of navigation events, goes back to the list while one pane is shown. */
    @SuppressLint("RememberReturnType") // Remembered for what it does once in the composition, not for a value.
    @Test
    fun back_goes_back_to_the_list_in_one_pane() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        val input = DirectNavigationEventInput()
        setContent {
            TestTheme {
                val dispatcher = LocalNavigationEventDispatcherOwner.current!!.navigationEventDispatcher
                remember(dispatcher) { dispatcher.addInput(input) }
                Scaffold(state, DpSize(400.dp, 600.dp))
            }
        }
        assertTrue(isPlaced(detailOf("a")))
        input.backCompleted()
        waitForIdle()
        assertNull(state.selectedKey)
        assertTrue(isPlaced(LIST))
    }

    /**
     * A back gesture moves the detail towards the end as it goes, and the list shows under it. A gesture let go
     * before its end leaves the detail where it was.
     */
    @SuppressLint("RememberReturnType") // Remembered for what it does once in the composition, not for a value.
    @Test
    fun a_back_gesture_moves_the_detail_and_a_cancelled_one_puts_it_back() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        val input = DirectNavigationEventInput()
        setContent {
            TestTheme {
                val dispatcher = LocalNavigationEventDispatcherOwner.current!!.navigationEventDispatcher
                remember(dispatcher) { dispatcher.addInput(input) }
                Scaffold(state, DpSize(400.dp, 600.dp))
            }
        }
        input.backStarted(NavigationEvent(progress = 0f))
        input.backProgressed(NavigationEvent(progress = 0.25f))
        waitForIdle()
        assertBounds(detailOf("a"), left = 100.dp, width = 400.dp)
        assertTrue(isPlaced(LIST), "the list under it")
        input.backCancelled()
        waitForIdle()
        assertEquals("a", state.selectedKey)
        assertBounds(detailOf("a"), left = 0.dp, width = 400.dp)
        assertFalse(isPlaced(LIST))
    }

    /**
     * Of two scaffolds on one screen that both show a detail, back closes the one opened last, wherever it stands in
     * the composition.
     */
    @SuppressLint("RememberReturnType") // Remembered for what it does once in the composition, not for a value.
    @Test
    fun back_closes_the_detail_opened_last() = runComposeUiTest {
        val first = ListDetailState(initialSelectedKey = "a")
        val second = ListDetailState(initialSelectedKey = "b")
        val input = DirectNavigationEventInput()
        setContent {
            TestTheme {
                val dispatcher = LocalNavigationEventDispatcherOwner.current!!.navigationEventDispatcher
                remember(dispatcher) { dispatcher.addInput(input) }
                Column {
                    Scaffold(first, DpSize(400.dp, 300.dp))
                    Scaffold(second, DpSize(400.dp, 300.dp))
                }
            }
        }
        first.select("c")
        waitForIdle()
        input.backCompleted()
        waitForIdle()
        assertNull(first.selectedKey, "the first, opened last")
        assertEquals("b", second.selectedKey)
        input.backCompleted()
        waitForIdle()
        assertNull(second.selectedKey, "and then the second")
    }

    /** Beside the list there is no back of the scaffold's: back is the app's. */
    @SuppressLint("RememberReturnType") // Remembered for what it does once in the composition, not for a value.
    @Test
    fun two_panes_leave_back_to_the_app() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        val input = DirectNavigationEventInput()
        var heard = 0
        setContent {
            TestTheme {
                val owner = LocalNavigationEventDispatcherOwner.current!!
                remember(owner) { owner.navigationEventDispatcher.addInput(input) }
                AppBack(onBack = { heard++ })
                Scaffold(state, DpSize(900.dp, 600.dp))
            }
        }
        input.backCompleted()
        waitForIdle()
        assertEquals("a", state.selectedKey)
        assertEquals(1, heard, "the app's own handler heard it")
    }

    /**
     * From Expanded on the list is the style's width at the start and the detail takes the rest past the gap. With
     * nothing open the detail pane shows what the scaffold was given for that.
     */
    @Test
    fun two_panes_stand_side_by_side() = runComposeUiTest {
        val state = ListDetailState()
        setContent { TestTheme { Scaffold(state, DpSize(900.dp, 600.dp)) } }
        assertBounds(LIST, left = 0.dp, width = 360.dp)
        assertBounds(EMPTY, left = 376.dp, width = 524.dp)
        state.select("a")
        waitForIdle()
        assertBounds(detailOf("a"), left = 376.dp, width = 524.dp)
        assertFalse(exists(EMPTY))
        assertEquals("2 false true", onNodeWithTag(SCOPE).fetchText())
    }

    /**
     * A style that stands the detail beside the list from Medium on has the two there in a Medium room that leaves each
     * its least width, and one pane in a room that does not. The extra pane is still in the sheet there.
     */
    @Test
    fun a_style_stands_the_detail_beside_the_list_from_a_narrower_class() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        var width by mutableStateOf(828.dp)
        var from by mutableStateOf<WindowWidthClass?>(WindowWidthClass.Medium)
        setContent { TestTheme { Scaffold(state, DpSize(width, 600.dp), besideFrom = from) } }
        assertBounds(LIST, left = 0.dp, width = 360.dp)
        assertBounds(detailOf("a"), left = 376.dp, width = 452.dp)
        assertEquals("2 false true", onNodeWithTag(SCOPE).fetchText())

        fun beside(
            room: Dp,
            least: WindowWidthClass?
        ): Boolean {
            width = room
            from = least
            waitForIdle()
            return isPlaced(LIST) && isPlaced(detailOf("a"))
        }
        // The two least widths and the gap are 576dp: 240, 320 and 16. A Medium room starts at 600dp.
        assertTrue(beside(600.dp, WindowWidthClass.Medium), "the narrowest Medium room holds both")
        assertFalse(beside(599.dp, WindowWidthClass.Medium), "a Compact room is one pane")
        assertTrue(beside(599.dp, WindowWidthClass.Compact), "unless the style says so")
        assertFalse(beside(575.dp, WindowWidthClass.Compact), "never where one would be narrower than its least")
        assertFalse(beside(828.dp, null), "two from Expanded on where the style says nothing")
    }

    /**
     * A style that names a wider class than Expanded keeps one pane until the room is of it, however many its width
     * would hold: two from there on, and the extra pane with them. A fold that divides the room makes two before that.
     */
    @Test
    fun a_style_keeps_one_pane_up_to_a_wider_class() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        var width by mutableStateOf(900.dp)
        var from by mutableStateOf(WindowWidthClass.Large)
        var divided by mutableStateOf(false)
        setContent {
            TestTheme {
                val size = DpSize(width, 600.dp)
                val fold = with(LocalDensity.current) {
                    WindowFold(
                        bounds = Rect((width / 2).toPx(), 0f, (width / 2).toPx(), 600.dp.toPx()),
                        orientation = FoldOrientation.Vertical,
                        isHalfOpened = true,
                        isSeparating = true,
                        isOccluding = false
                    )
                }
                val window = PantrixWindow(size, posture = WindowPosture(if (divided) listOf(fold) else emptyList()))
                PantrixWindowFrame(window, Modifier.size(size)) {
                    Scaffold(state, size, withExtra = true, besideFrom = from)
                }
            }
        }

        fun listIsBeside(
            room: Dp,
            fold: Boolean = false
        ): Boolean {
            width = room
            divided = fold
            waitForIdle()
            assertTrue(isPlaced(detailOf("a")), "the detail is always shown")
            return isPlaced(LIST)
        }
        assertFalse(listIsBeside(900.dp), "an Expanded room is one pane")
        assertTrue(listIsBeside(900.dp, fold = true), "but where a fold divides it")
        assertFalse(listIsBeside(1199.dp), "the widest Expanded room")
        assertTrue(listIsBeside(1200.dp), "a Large room")
        assertEquals("3 false false", onNodeWithTag(SCOPE).fetchText())
        from = WindowWidthClass.ExtraLarge
        assertFalse(listIsBeside(1200.dp), "a Large room is not of the class named")
    }

    /** Read from the right, the list is at the right and the detail at its left. */
    @Test
    fun from_the_right_the_list_is_at_the_right() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Scaffold(state, DpSize(900.dp, 600.dp))
                }
            }
        }
        assertBounds(LIST, left = 540.dp, width = 360.dp)
        assertBounds(detailOf("a"), left = 0.dp, width = 524.dp)
    }

    /**
     * A fold that divides the room upright makes two panes in a room too narrow for them, and they meet at it: each on
     * one side of the strip the fold keeps clear. There is no handle then.
     */
    @Test
    fun a_fold_divides_the_room_into_two_panes() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        setContent {
            TestTheme {
                val density = LocalDensity.current
                val fold = with(density) {
                    WindowFold(
                        // A hinge 20dp wide, between two screens.
                        bounds = Rect(240.dp.toPx(), 0f, 260.dp.toPx(), 600.dp.toPx()),
                        orientation = FoldOrientation.Vertical,
                        isHalfOpened = true,
                        isSeparating = true,
                        isOccluding = true
                    )
                }
                val book = PantrixWindow(DpSize(500.dp, 600.dp), posture = WindowPosture(listOf(fold)))
                PantrixWindowFrame(book, Modifier.size(500.dp, 600.dp)) {
                    Scaffold(state, DpSize(500.dp, 600.dp), resizable = true)
                }
            }
        }
        assertBounds(LIST, left = 0.dp, width = 240.dp)
        assertBounds(detailOf("a"), left = 260.dp, width = 240.dp)
        assertFalse(exists(HANDLE), "a fold places the panes itself")
        assertEquals("Compact 240 folded", onNodeWithTag(LIST_WINDOW).fetchText(), "a pane keeps the window's posture")
    }

    /**
     * A foldable that lies flat shows two panes from their least widths on: beside a rail its screen leaves the
     * scaffold less than an Expanded room. Its fold divides nothing, so the list has a width of its own and the handle.
     * A room as wide with no fold across it shows one pane.
     */
    @Test
    fun a_fold_that_lies_flat_shows_two_panes_where_each_has_its_least_width() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        var width by mutableStateOf(820.dp)
        var folded by mutableStateOf(true)
        setContent {
            TestTheme {
                val flat = with(LocalDensity.current) {
                    WindowFold(
                        bounds = Rect(400.dp.toPx(), 0f, 400.dp.toPx(), 600.dp.toPx()),
                        orientation = FoldOrientation.Vertical,
                        isHalfOpened = false,
                        isSeparating = false,
                        isOccluding = false
                    )
                }
                val size = DpSize(width, 600.dp)
                val window = PantrixWindow(size, posture = WindowPosture(listOf(flat).filter { folded }))
                PantrixWindowFrame(window, Modifier.size(size)) { Scaffold(state, size, resizable = true) }
            }
        }
        assertBounds(LIST, left = 0.dp, width = 360.dp)
        assertBounds(detailOf("a"), left = 376.dp, width = 444.dp)
        assertTrue(exists(HANDLE), "a fold that lies flat places no pane")
        // The list has 240dp at the least, the detail 320, and the gap is 16.
        width = 576.dp
        waitForIdle()
        assertTrue(isPlaced(LIST) && isPlaced(detailOf("a")), "both have their least width")
        width = 575.dp
        waitForIdle()
        assertFalse(isPlaced(LIST), "no room for both")
        folded = false
        width = 820.dp
        waitForIdle()
        assertFalse(isPlaced(LIST), "with no fold the room's width alone decides")
    }

    /**
     * From Large on the extra pane stands beside the detail once it is shown, its width at the end. Where there is no
     * room for three panes it is in the scaffold's own side sheet over the detail: at the end, over a scrim, under a
     * close button. It is one composition in both places, and what it remembers stays as it moves.
     */
    @Test
    fun the_extra_pane_is_beside_the_detail_or_in_the_scaffold_s_sheet() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        var width by mutableStateOf(1300.dp)
        setContent { TestTheme { Scaffold(state, DpSize(width, 600.dp), withExtra = true) } }
        assertFalse(exists(EXTRA))
        state.showExtra()
        waitForIdle()
        assertBounds(LIST, left = 0.dp, width = 360.dp)
        assertBounds(detailOf("a"), left = 376.dp, width = 548.dp)
        assertBounds(EXTRA, left = 940.dp, width = 360.dp)
        assertFalse(exists(SCRIM), "no sheet beside it")
        assertFalse(exists(CLOSE))
        assertEquals("3 false false", onNodeWithTag(SCOPE).fetchText())
        onNodeWithTag(COUNTER).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        width = 900.dp
        waitForIdle()
        assertBounds(EXTRA, left = 540.dp, width = 360.dp)
        assertBounds(detailOf("a"), left = 376.dp, width = 524.dp)
        assertTrue(isPlaced(SCRIM), "a scrim over the panes")
        assertBounds(SCRIM, left = 0.dp, width = 900.dp)
        assertEquals("1", onNodeWithTag(COUNTER).fetchText(), "what it remembers, kept as it moved into the sheet")
        onNodeWithTag(CLOSE).performClick()
        waitForIdle()
        assertFalse(state.isExtraVisible)
        assertFalse(exists(EXTRA))
        assertEquals("a", state.selectedKey, "the detail stays")
    }

    /**
     * In one pane the sheet leaves a strip of scrim at the start, a touch target wide. A press on the scrim closes it,
     * and so does back, before back goes on to close the detail.
     */
    @SuppressLint("RememberReturnType") // Remembered for what it does once in the composition, not for a value.
    @Test
    fun the_scrim_and_back_close_the_sheet() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a").apply { showExtra() }
        val input = DirectNavigationEventInput()
        setContent {
            TestTheme {
                val dispatcher = LocalNavigationEventDispatcherOwner.current!!.navigationEventDispatcher
                remember(dispatcher) { dispatcher.addInput(input) }
                Scaffold(state, DpSize(400.dp, 600.dp), withExtra = true)
            }
        }
        assertBounds(EXTRA, left = 48.dp, width = 352.dp)
        onNodeWithTag(SCRIM).performTouchInput { click(Offset(10f, 300f)) }
        waitForIdle()
        assertFalse(state.isExtraVisible, "a press on the scrim")
        state.showExtra()
        waitForIdle()
        input.backCompleted()
        waitForIdle()
        assertFalse(state.isExtraVisible, "back")
        assertEquals("a", state.selectedKey, "back closed the sheet, not the detail")
        input.backCompleted()
        waitForIdle()
        assertNull(state.selectedKey, "and then the detail")
    }

    /**
     * With the keyboard in the detail, the sheet takes the focus as it opens and keeps it: Tab does not leave it, and
     * the panes behind it are hidden from TalkBack. As it closes the focus is back on the control it came from.
     */
    @Test
    fun the_sheet_takes_the_focus_and_gives_it_back() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        setContent {
            TestTheme { Scaffold(state, DpSize(900.dp, 600.dp), withExtra = true) }
        }
        // A keyboard in use: in touch mode the header's close button would take no focus.
        leaveTouchModeAsAKeyDoes()
        onNodeWithTag(DETAIL_CONTROL).requestFocus()
        state.showExtra()
        waitForIdle()

        fun focused(): String? = onAllNodes(isFocused()).fetchSemanticsNodes().singleOrNull()
            ?.config?.getOrNull(SemanticsProperties.TestTag)
        assertEquals(CLOSE, focused(), "the focus comes into the sheet at its header")
        assertTrue(SemanticsProperties.HideFromAccessibility in onNodeWithTag(DETAIL_PANE).fetchSemanticsNode().config)
        repeat(TABS) {
            onNode(isFocused()).performKeyInput { pressKey(Key.Tab) }
            waitForIdle()
            assertTrue(focused() in IN_THE_SHEET, "Tab ${it + 1} stays in the sheet, on ${focused()}")
        }
        state.hideExtra()
        waitForIdle()
        onNodeWithTag(DETAIL_CONTROL).assertIsFocused()
        assertFalse(SemanticsProperties.HideFromAccessibility in onNodeWithTag(DETAIL_PANE).fetchSemanticsNode().config)
    }

    /** TalkBack is told each pane's name: the list's, the open item's detail's, the extra pane's. */
    @Test
    fun the_panes_are_named_for_talkback() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a").apply { showExtra() }
        setContent { TestTheme { Scaffold(state, DpSize(1300.dp, 600.dp), withExtra = true) } }

        fun named(tag: String) =
            onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.PaneTitle)
        assertEquals("Messages", named(LIST))
        assertEquals("Subject a", named(DETAIL_PANE))
        assertEquals("Extra", named(EXTRA))
        state.select("b")
        waitForIdle()
        assertEquals("Subject b", named(DETAIL_PANE), "another item, another name")
    }

    /**
     * What a pane holds is told the pane as its window: a list of 360dp and a detail of 524dp in a room of 900dp are
     * Compact windows of their own, where the room is Expanded. The posture is the window's.
     */
    @Test
    fun each_pane_is_told_its_room_as_its_window() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        setContent { TestTheme { Scaffold(state, DpSize(900.dp, 600.dp)) } }
        assertEquals("Compact 360 flat", onNodeWithTag(LIST_WINDOW).fetchText())
        assertEquals("Compact 524 flat", onNodeWithTag(DETAIL_WINDOW).fetchText())
    }

    /** The list and the detail keep what they hold as the room changes between one pane and two. */
    @Test
    fun the_panes_keep_their_state_from_one_pane_to_two() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        var width by mutableStateOf(900.dp)
        setContent { TestTheme { Scaffold(state, DpSize(width, 600.dp)) } }
        onNodeWithTag(LIST_COUNTER).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        width = 400.dp
        waitForIdle()
        state.back()
        waitForIdle()
        width = 900.dp
        waitForIdle()
        assertEquals("1", onNodeWithTag(LIST_COUNTER).fetchText())
    }

    /**
     * A resizable list's handle stands in the middle of the gap, as wide as Android's touch target, and a mouse over
     * it shows a pointer that resizes. A drag moves it, the arrow keys step it, Home and End take it to its ends, and
     * TalkBack sets it: each kept in the state.
     */
    @Test
    fun the_handle_makes_the_list_wider_and_narrower() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        setContent {
            TestTheme { Scaffold(state, DpSize(900.dp, 600.dp), resizable = true) }
        }
        assertBounds(HANDLE, left = 344.dp, width = 48.dp)
        assertTrue(onNodeWithTag(HANDLE).showsPointer(PantrixPointerIcons.ResizeHorizontal), "a pointer that resizes")
        onNodeWithTag(HANDLE).performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(40f, 0f))
            moveBy(Offset(40f, 0f))
            release()
        }
        waitForIdle()
        assertClose(440.dp, width(LIST), "dragged 80 wider")
        assertClose(440.dp, state.listWidth, "and kept")
        onNodeWithTag(HANDLE).requestFocus()
        onNodeWithTag(HANDLE).assertIsFocused()
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.DirectionLeft) }
        waitForIdle()
        assertClose(424.dp, width(LIST), "a step narrower")
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.MoveEnd) }
        waitForIdle()
        assertClose(564.dp, width(LIST), "as wide as leaves the detail 320")
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.MoveHome) }
        waitForIdle()
        assertClose(240.dp, width(LIST), "as narrow as it may be")
        onNodeWithTag(HANDLE).performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(300f)) }
        waitForIdle()
        assertClose(300.dp, width(LIST), "set by TalkBack")
        val info = onNodeWithTag(HANDLE).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(240f..564f, info.range)
        val name = onNodeWithTag(HANDLE).fetchSemanticsNode().config[SemanticsProperties.ContentDescription]
        assertEquals(listOf("List width"), name)
    }

    /**
     * Under a finger the handle is caught by a strip as wide as a touch target, and a drag moves it too, from where the
     * finger has moved past the touch slop.
     */
    @Test
    fun a_finger_drags_the_handle() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        var slop = 0f
        setContent {
            TestTheme {
                slop = with(LocalDensity.current) { LocalViewConfiguration.current.touchSlop.toDp().value }
                Scaffold(state, DpSize(900.dp, 600.dp), resizable = true)
            }
        }
        assertBounds(HANDLE, left = 344.dp, width = 48.dp)
        onNodeWithTag(HANDLE).performTouchInput {
            down(center)
            moveBy(Offset(-40f, 0f))
            moveBy(Offset(-40f, 0f))
            up()
        }
        waitForIdle()
        assertClose((280 + slop).dp, width(LIST), "dragged 80 narrower, less the slop")
    }

    /** Read from the right, the left arrow points to the detail and widens the list. */
    @Test
    fun from_the_right_the_left_arrow_widens_the_list() = runComposeUiTest {
        val state = ListDetailState(initialSelectedKey = "a")
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Scaffold(state, DpSize(900.dp, 600.dp), resizable = true)
                }
            }
        }
        onNodeWithTag(HANDLE).requestFocus()
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.DirectionLeft) }
        waitForIdle()
        assertClose(376.dp, width(LIST))
        assertBounds(LIST, left = 524.dp, width = 376.dp)
    }

    /**
     * In one pane the focus follows the pane shown: into the detail an item opened from the keyboard, and back to
     * the item that opened it when the list comes back.
     */
    @Test
    fun the_focus_follows_the_pane_shown() = runComposeUiTest {
        val state = ListDetailState()
        setContent { TestTheme { Scaffold(state, DpSize(400.dp, 600.dp)) } }
        onNodeWithTag(ITEM_B).requestFocus()
        onNodeWithTag(ITEM_B).assertIsFocused()
        state.select("b")
        waitForIdle()
        onNodeWithTag(DETAIL_CONTROL).assertIsFocused()
        state.back()
        waitForIdle()
        onNodeWithTag(ITEM_B).assertIsFocused()
    }

    /** What is open, the extra pane and the list's width are saved and come back. */
    @Test
    fun the_state_is_saved_and_restored() {
        val state = ListDetailState(initialSelectedKey = "a").apply {
            showExtra()
            listWidth = 420.dp
        }

        @Suppress("UNCHECKED_CAST")
        val saver = ListDetailState.Saver as Saver<ListDetailState, Any>
        val saved = with(saver) { SaverScope { true }.save(state) }!!
        val restored = saver.restore(saved)!!
        assertEquals("a", restored.selectedKey)
        assertTrue(restored.isExtraVisible)
        assertEquals(420.dp, restored.listWidth)
        val unset = saver.restore(with(saver) { SaverScope { true }.save(ListDetailState()) }!!)!!
        assertTrue(unset.listWidth.value.isNaN(), "an unset width stays unset")
        assertNull(unset.selectedKey)
    }

    /** The scaffold in a room [size], tagged by [KEY], its panes counted and named in [SCOPE]. */
    @Composable
    private fun Scaffold(
        state: ListDetailState,
        size: DpSize,
        resizable: Boolean = false,
        withExtra: Boolean = false,
        besideFrom: WindowWidthClass? = null
    ) {
        PantrixListDetailScaffold(
            state = state,
            list = {
                Column(Modifier.testTag(LIST_BODY)) {
                    Told(this@PantrixListDetailScaffold)
                    Counter(LIST_COUNTER)
                    Box(Modifier.testTag(ITEM_B).size(40.dp).focusable())
                    WindowTold(LIST_WINDOW)
                }
            },
            detail = { key ->
                Column(Modifier.testTag(detailOf(key)).fillMaxSize()) {
                    Box(Modifier.testTag(DETAIL_CONTROL).size(40.dp).focusable())
                    WindowTold(DETAIL_WINDOW)
                }
            },
            // The room may be larger than the test's window: it is the room the scaffold counts its panes in.
            modifier = Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).size(size),
            emptyDetail = { Box(Modifier.testTag(EMPTY).fillMaxSize()) },
            extra = if (withExtra) {
                {
                    // A pane that scrolls itself, as one beside the detail does: the sheet gives it a bounded height.
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Counter(COUNTER)
                        Box(Modifier.testTag(EXTRA_CONTROL).size(40.dp).focusable())
                    }
                }
            } else {
                null
            },
            listTitle = "Messages",
            detailTitle = { "Subject $it" },
            extraTitle = "Extra",
            resizable = resizable,
            style = ListDetailScaffoldStyle(gap = 16.dp, besideFrom = besideFrom),
            tagKey = KEY
        )
    }

    /** How many panes the scaffold told, whether one at a time, and whether the extra pane is in a sheet. */
    @Composable
    private fun Told(scope: ListDetailScope) {
        PantrixText(
            text = "${scope.paneCount} ${scope.isSinglePane} ${scope.isExtraInSheet}",
            modifier = Modifier.testTag(SCOPE).width(200.dp)
        )
    }

    /** The window the content is told: its width class, its width in dp, and whether a fold divides it. */
    @Composable
    private fun WindowTold(tag: String) {
        val window = PantrixTheme.window
        val fold = if (window.posture.separatingFold != null) "folded" else "flat"
        PantrixText(
            text = "${window.widthClass} ${window.size.width.value.roundToInt()} $fold",
            modifier = Modifier.testTag(tag)
        )
    }

    /** A count kept with `remember`, raised by a click. */
    @Composable
    private fun Counter(tag: String) {
        var count by remember { mutableIntStateOf(0) }
        PantrixText(text = "$count", modifier = Modifier.testTag(tag).clickable { count++ })
    }

    /** A back handler of the app's own, registered before the scaffold's. */
    @Composable
    private fun AppBack(onBack: () -> Unit) {
        val navigation = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
        NavigationBackHandler(state = navigation, onBackCompleted = onBack)
    }

    private fun SemanticsNodeInteraction.fetchText(): String =
        fetchSemanticsNode().config[SemanticsProperties.Text].joinToString { it.text }

    private fun ComposeUiTest.isPlaced(tag: String): Boolean =
        onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().any { it.layoutInfo.isPlaced }

    private fun ComposeUiTest.exists(tag: String): Boolean =
        onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun ComposeUiTest.width(tag: String): Dp = onNodeWithTag(tag).getUnclippedBoundsInRoot().width

    private fun ComposeUiTest.assertBounds(
        tag: String,
        left: Dp,
        width: Dp
    ) {
        val bounds = onNodeWithTag(tag).getUnclippedBoundsInRoot()
        assertClose(left, bounds.left, "$tag's left")
        assertClose(width, bounds.width, "$tag's width")
    }

    private fun assertClose(
        expected: Dp,
        actual: Dp,
        what: String = ""
    ) {
        assertTrue(abs((expected - actual).value) <= SLOP, "$what: expected $expected, was $actual")
    }

    private companion object {
        const val KEY = "mail"
        const val LIST = "ListDetailList_$KEY"
        const val EXTRA = "ListDetailExtra_$KEY"
        const val DETAIL_PANE = "ListDetailDetail_$KEY"
        const val SCRIM = "ListDetailScrim_$KEY"
        const val CLOSE = "ListDetailClose_$KEY"
        const val EXTRA_CONTROL = "extra_control"
        const val LIST_WINDOW = "list_window"
        const val DETAIL_WINDOW = "detail_window"

        /** More Tabs than the sheet has stops, to see the focus stay among them and not go out. */
        const val TABS = 4

        /** What takes the focus in the sheet: its close button and the extra pane's two controls. */
        val IN_THE_SHEET = setOf(CLOSE, COUNTER, EXTRA_CONTROL)
        const val HANDLE = "ListDetailHandle_$KEY"
        const val LIST_BODY = "list"
        const val EMPTY = "empty"
        const val SCOPE = "scope"
        const val COUNTER = "counter"
        const val LIST_COUNTER = "list_counter"
        const val ITEM_B = "item_b"
        const val DETAIL_CONTROL = "detail_control"

        /** A slip of a pixel or two in a drag, and of rounding to pixels. */
        const val SLOP = 2f

        fun detailOf(key: String): String = "detail_$key"
    }
}
