package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.scaffold.LocalPantrixScaffoldPadding
import com.pantrixui.android.components.container.scaffold.PantrixScaffold
import com.pantrixui.android.components.container.scaffold.ScaffoldNavigationPlacement
import com.pantrixui.android.components.container.scaffold.ScaffoldStyle
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarState
import com.pantrixui.android.components.overlay.snackbar.SnackbarStyle
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.LocalPantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.adaptive.rememberPantrixWindow
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The scaffold is laid out in a fixed frame, with window insets passed in: a test window has none of its own. The
 * insets are 8dp at the left, 24dp at the top, 12dp at the right and 16dp at the bottom, so each edge can be told
 * apart.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the scaffold: its bars, its navigation, its insets, its snackbars.
class ScaffoldTest {
    @Test
    fun the_scaffold_fills_the_space_it_is_given_and_draws_its_container_there() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            Frame {
                colors = PantrixTheme.colors
                PantrixScaffold(modifier = Modifier.testTag(SCAFFOLD)) {}
            }
        }
        assertEquals(DpRect(0.dp, 0.dp, WIDTH, HEIGHT), onNodeWithTag(SCAFFOLD).getBoundsInRoot())
        val pixels = onNodeWithTag(SCAFFOLD).captureToImage().toPixelMap()
        assertClose(colors.background, pixels[pixels.width / 2, pixels.height / 2], "the scaffold's middle")
    }

    @Test
    fun in_a_scrolling_parent_the_scaffold_fails_and_says_why() = runComposeUiTest {
        val failure = assertFails {
            setContent {
                Frame { Box(Modifier.verticalScroll(rememberScrollState())) { PantrixScaffold {} } }
            }
            waitForIdle()
        }
        assertTrue("bounded" in failure.message.orEmpty(), "the failure says: ${failure.message}")
    }

    @Test
    fun without_bars_the_content_is_padded_by_the_window_insets() = runComposeUiTest {
        var padding: PaddingValues? = null
        setContent {
            Frame { PantrixScaffold(windowInsets = INSETS) { padding = it } }
        }
        waitForIdle()
        assertEquals(Edges(left = 8.dp, top = 24.dp, right = 12.dp, bottom = 16.dp), padding?.edges())
    }

    @Test
    fun the_content_is_padded_past_the_bars() = runComposeUiTest {
        var padding: PaddingValues? = null
        setContent {
            Frame {
                PantrixScaffold(
                    topBar = { insets -> Box(Modifier.fillMaxWidth().padding(insets).height(BAR)) },
                    bottomBar = { insets -> Box(Modifier.fillMaxWidth().padding(insets).height(BAR)) },
                    windowInsets = INSETS
                ) { padding = it }
            }
        }
        waitForIdle()
        // Each bar is 56dp, below the top inset's 24dp and above the bottom inset's 16dp.
        assertEquals(Edges(left = 8.dp, top = 80.dp, right = 12.dp, bottom = 72.dp), padding?.edges())
    }

    @Test
    fun everything_inside_the_content_reads_its_padding_and_outside_the_scaffold_it_is_none() = runComposeUiTest {
        var given: PaddingValues? = null
        var read: PaddingValues? = null
        var inBar: PaddingValues? = null
        var outside: PaddingValues? = null
        setContent {
            outside = LocalPantrixScaffoldPadding.current
            Frame {
                PantrixScaffold(
                    topBar = { insets ->
                        inBar = LocalPantrixScaffoldPadding.current
                        Box(Modifier.fillMaxWidth().padding(insets).height(BAR))
                    },
                    windowInsets = INSETS
                ) { padding ->
                    given = padding
                    Box { read = LocalPantrixScaffoldPadding.current }
                }
            }
        }
        waitForIdle()
        assertEquals(given?.edges(), read?.edges())
        assertEquals(Edges(left = 8.dp, top = 80.dp, right = 12.dp, bottom = 16.dp), read?.edges())
        assertEquals(Edges(0.dp, 0.dp, 0.dp, 0.dp), inBar?.edges())
        assertEquals(Edges(0.dp, 0.dp, 0.dp, 0.dp), outside?.edges())
    }

    @Test
    fun the_content_fills_the_scaffold_under_the_bars() = runComposeUiTest {
        setContent {
            Frame {
                PantrixScaffold(
                    topBar = { Box(Modifier.height(BAR)) },
                    bottomBar = { Box(Modifier.height(BAR)) },
                    sideBar = { Box(Modifier.width(SIDE_WIDTH)) }
                ) { Box(Modifier.testTag(CONTENT)) }
            }
        }
        // A list in the content scrolls beneath both bars, and beside the side bar.
        assertEquals(DpRect(SIDE_WIDTH, 0.dp, WIDTH, HEIGHT), onNodeWithTag(CONTENT).getBoundsInRoot())
    }

    @Test
    fun each_bar_is_given_the_insets_of_the_window_edges_it_touches() = runComposeUiTest {
        val given = mutableMapOf<String, PaddingValues>()
        setContent {
            Frame {
                PantrixScaffold(
                    topBar = { given[TOP] = it },
                    bottomBar = { given[BOTTOM] = it },
                    windowInsets = INSETS
                ) {}
            }
        }
        waitForIdle()
        assertEquals(Edges(left = 8.dp, top = 24.dp, right = 12.dp, bottom = 0.dp), given[TOP]?.edges())
        assertEquals(Edges(left = 8.dp, top = 0.dp, right = 12.dp, bottom = 16.dp), given[BOTTOM]?.edges())
    }

    @Test
    fun beside_a_side_bar_the_bars_and_the_content_are_not_given_the_start_inset() = runComposeUiTest {
        val given = mutableMapOf<String, PaddingValues>()
        setContent {
            Frame {
                PantrixScaffold(
                    topBar = { given[TOP] = it },
                    bottomBar = { given[BOTTOM] = it },
                    sideBar = { insets ->
                        given[SIDE] = insets
                        Box(Modifier.width(SIDE_WIDTH))
                    },
                    windowInsets = INSETS
                ) { given[CONTENT] = it }
            }
        }
        waitForIdle()
        assertEquals(Edges(left = 8.dp, top = 24.dp, right = 0.dp, bottom = 16.dp), given[SIDE]?.edges())
        assertEquals(Edges(left = 0.dp, top = 24.dp, right = 12.dp, bottom = 0.dp), given[TOP]?.edges())
        assertEquals(Edges(left = 0.dp, top = 0.dp, right = 12.dp, bottom = 16.dp), given[BOTTOM]?.edges())
        assertEquals(Edges(left = 0.dp, top = 24.dp, right = 12.dp, bottom = 16.dp), given[CONTENT]?.edges())
    }

    @Test
    fun right_to_left_the_side_bar_is_given_the_right_inset_and_the_bars_beside_it_the_left() = runComposeUiTest {
        val given = mutableMapOf<String, PaddingValues>()
        setContent {
            Frame(direction = LayoutDirection.Rtl) {
                PantrixScaffold(
                    topBar = { given[TOP] = it },
                    sideBar = { insets ->
                        given[SIDE] = insets
                        Box(Modifier.width(SIDE_WIDTH))
                    },
                    windowInsets = INSETS
                ) { given[CONTENT] = it }
            }
        }
        waitForIdle()
        assertEquals(
            Edges(left = 0.dp, top = 24.dp, right = 12.dp, bottom = 16.dp),
            given[SIDE]?.edges(LayoutDirection.Rtl)
        )
        assertEquals(
            Edges(left = 8.dp, top = 24.dp, right = 0.dp, bottom = 0.dp),
            given[TOP]?.edges(LayoutDirection.Rtl)
        )
        assertEquals(
            Edges(left = 8.dp, top = 24.dp, right = 0.dp, bottom = 16.dp),
            given[CONTENT]?.edges(LayoutDirection.Rtl)
        )
    }

    @Test
    fun a_bar_that_applies_the_window_insets_itself_gets_only_the_edges_it_touches() = runComposeUiTest {
        setContent {
            Frame {
                PantrixScaffold(
                    topBar = { Box(Modifier.windowInsetsPadding(INSETS).fillMaxWidth().height(BAR).testTag(TOP)) },
                    bottomBar = {
                        Box(Modifier.windowInsetsPadding(INSETS).fillMaxWidth().height(BAR).testTag(BOTTOM))
                    },
                    sideBar = {
                        Box(Modifier.windowInsetsPadding(INSETS).fillMaxHeight().width(SIDE_WIDTH).testTag(SIDE))
                    },
                    windowInsets = INSETS
                ) {}
            }
        }
        // The side bar takes the start inset and not the end one; the bars beside it take neither the start inset
        // nor the inset of the edge across from theirs.
        val sideBarWidth = 8.dp + SIDE_WIDTH
        assertEquals(DpRect(8.dp, 24.dp, sideBarWidth, HEIGHT - 16.dp), onNodeWithTag(SIDE).getBoundsInRoot())
        assertEquals(DpRect(sideBarWidth, 24.dp, WIDTH - 12.dp, 24.dp + BAR), onNodeWithTag(TOP).getBoundsInRoot())
        assertEquals(
            DpRect(sideBarWidth, HEIGHT - 16.dp - BAR, WIDTH - 12.dp, HEIGHT - 16.dp),
            onNodeWithTag(BOTTOM).getBoundsInRoot()
        )
    }

    @Test
    fun insets_a_parent_has_consumed_are_left_out() = runComposeUiTest {
        val given = mutableMapOf<String, PaddingValues>()
        setContent {
            Frame {
                Box(Modifier.consumeWindowInsets(PaddingValues(top = 24.dp, bottom = 10.dp))) {
                    PantrixScaffold(topBar = { given[TOP] = it }, windowInsets = INSETS) { given[CONTENT] = it }
                }
            }
        }
        waitForIdle()
        // The parent consumed the whole top inset and 10dp of the bottom one; the sides are left as they are.
        assertEquals(Edges(left = 8.dp, top = 0.dp, right = 12.dp, bottom = 0.dp), given[TOP]?.edges())
        assertEquals(Edges(left = 8.dp, top = 0.dp, right = 12.dp, bottom = 6.dp), given[CONTENT]?.edges())
    }

    @Test
    fun a_scaffold_in_another_s_padded_content_is_not_padded_by_the_same_insets_again() = runComposeUiTest {
        var inner: PaddingValues? = null
        setContent {
            Frame {
                PantrixScaffold(windowInsets = INSETS) { outer ->
                    Box(Modifier.fillMaxSize().padding(outer).consumeWindowInsets(outer)) {
                        PantrixScaffold(windowInsets = INSETS) { inner = it }
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(Edges(left = 0.dp, top = 0.dp, right = 0.dp, bottom = 0.dp), inner?.edges())
    }

    /**
     * Padding consumes nothing: the scaffold does not consume the insets for its content, as Material's does not, and a
     * scaffold in content that is only padded pads by the same insets again. The content consumes what it is given.
     */
    @Test
    fun a_scaffold_in_content_that_is_only_padded_is_padded_by_the_same_insets_again() = runComposeUiTest {
        var inner: PaddingValues? = null
        setContent {
            Frame {
                PantrixScaffold(windowInsets = INSETS) { outer ->
                    Box(Modifier.fillMaxSize().padding(outer)) {
                        PantrixScaffold(windowInsets = INSETS) { inner = it }
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(Edges(left = 8.dp, top = 24.dp, right = 12.dp, bottom = 16.dp), inner?.edges())
    }

    @Test
    fun the_side_bar_runs_the_full_height_along_the_start_edge_the_right_one_right_to_left() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            Frame(direction = direction) {
                PantrixScaffold(
                    topBar = { Box(Modifier.fillMaxWidth().height(BAR).testTag(TOP)) },
                    sideBar = { Box(Modifier.fillMaxHeight().width(SIDE_WIDTH).testTag(SIDE)) }
                ) {}
            }
        }
        assertEquals(DpRect(0.dp, 0.dp, SIDE_WIDTH, HEIGHT), onNodeWithTag(SIDE).getBoundsInRoot())
        assertEquals(DpRect(SIDE_WIDTH, 0.dp, WIDTH, BAR), onNodeWithTag(TOP).getBoundsInRoot())

        direction = LayoutDirection.Rtl
        waitForIdle()
        assertEquals(DpRect(WIDTH - SIDE_WIDTH, 0.dp, WIDTH, HEIGHT), onNodeWithTag(SIDE).getBoundsInRoot())
        assertEquals(DpRect(0.dp, 0.dp, WIDTH - SIDE_WIDTH, BAR), onNodeWithTag(TOP).getBoundsInRoot())
    }

    @Test
    fun adaptive_navigation_runs_along_the_bottom_while_the_scaffold_is_narrower_than_600dp() = runComposeUiTest {
        val given = mutableMapOf<ScaffoldNavigationPlacement, PaddingValues>()
        val width = 599.dp
        setContent {
            Frame(width = width) {
                PantrixScaffold(
                    navigation = { where, insets ->
                        given[where] = insets
                        Navigation(where)
                    },
                    topBar = { Box(Modifier.fillMaxWidth().height(BAR).testTag(TOP)) },
                    windowInsets = INSETS
                ) {}
            }
        }
        waitForIdle()
        assertEquals(setOf(ScaffoldNavigationPlacement.Bottom), given.keys)
        assertEquals(
            Edges(left = 8.dp, top = 0.dp, right = 12.dp, bottom = 16.dp),
            given[ScaffoldNavigationPlacement.Bottom]?.edges()
        )
        assertEquals(DpRect(0.dp, HEIGHT - BAR, width, HEIGHT), onNodeWithTag(NAVIGATION).getBoundsInRoot())
        assertEquals(DpRect(0.dp, 0.dp, width, BAR), onNodeWithTag(TOP).getBoundsInRoot())
        assertEquals(BOTTOM_ORDER, traversalIndexOfTheRegionOf(NAVIGATION))
    }

    @Test
    fun adaptive_navigation_moves_to_the_start_edge_from_600dp() = runComposeUiTest {
        val given = mutableMapOf<ScaffoldNavigationPlacement, PaddingValues>()
        val width = 600.dp
        setContent {
            Frame(width = width) {
                PantrixScaffold(
                    navigation = { where, insets ->
                        given[where] = insets
                        Navigation(where)
                    },
                    topBar = { Box(Modifier.fillMaxWidth().height(BAR).testTag(TOP)) },
                    windowInsets = INSETS
                ) {}
            }
        }
        waitForIdle()
        assertEquals(setOf(ScaffoldNavigationPlacement.Start), given.keys)
        assertEquals(
            Edges(left = 8.dp, top = 24.dp, right = 0.dp, bottom = 16.dp),
            given[ScaffoldNavigationPlacement.Start]?.edges()
        )
        assertEquals(DpRect(0.dp, 0.dp, SIDE_WIDTH, HEIGHT), onNodeWithTag(NAVIGATION).getBoundsInRoot())
        assertEquals(DpRect(SIDE_WIDTH, 0.dp, width, BAR), onNodeWithTag(TOP).getBoundsInRoot())
        assertEquals(SIDE_ORDER, traversalIndexOfTheRegionOf(NAVIGATION))
    }

    @Test
    fun the_width_that_moves_navigation_to_the_start_edge_comes_from_the_style() = runComposeUiTest {
        val placements = mutableMapOf<String, ScaffoldNavigationPlacement>()
        val later = ScaffoldStyle(sideNavigationMinWidth = 840.dp)
        setContent {
            Frame(width = 700.dp) {
                PantrixScaffold(navigation = { where, _ -> placements["preset"] = where }) {}
                PantrixScaffold(navigation = { where, _ -> placements["call"] = where }, style = later) {}
                ProvidePantrixStyles(pantrixStyles(ScaffoldStyle.override(later))) {
                    PantrixScaffold(navigation = { where, _ -> placements["theme"] = where }) {}
                }
            }
        }
        waitForIdle()
        assertEquals(
            mapOf(
                "preset" to ScaffoldNavigationPlacement.Start,
                "call" to ScaffoldNavigationPlacement.Bottom,
                "theme" to ScaffoldNavigationPlacement.Bottom
            ),
            placements
        )
    }

    /** One composition wherever it sits: a selection or a scroll position it holds is still there after a resize. */
    @SuppressLint("RememberReturnType") // Remembered for what it does once in the composition, not for a value.
    @Test
    fun the_navigation_and_the_content_keep_what_they_remember_as_the_navigation_moves() = runComposeUiTest {
        var width by mutableStateOf(480.dp)
        var navigationsComposed = 0
        var contentsComposed = 0
        val placements = mutableListOf<ScaffoldNavigationPlacement>()
        setContent {
            Frame(width = width) {
                PantrixScaffold(
                    navigation = { where, _ ->
                        remember { navigationsComposed++ }
                        if (placements.lastOrNull() != where) placements += where
                        Navigation(where)
                    }
                ) { remember { contentsComposed++ } }
            }
        }
        waitForIdle()
        width = 720.dp
        waitForIdle()
        width = 480.dp
        waitForIdle()
        assertEquals(
            listOf(
                ScaffoldNavigationPlacement.Bottom,
                ScaffoldNavigationPlacement.Start,
                ScaffoldNavigationPlacement.Bottom
            ),
            placements
        )
        assertEquals(1, navigationsComposed, "the navigation was composed anew as it moved")
        assertEquals(1, contentsComposed, "the content was composed anew as the navigation moved")
    }

    /**
     * Turning a phone makes its activity anew, and what was saved comes back by the place it was composed in. The
     * navigation is composed in one place wherever it is drawn, so what it saved along the bottom edge comes back
     * along the start edge.
     */
    @Test
    fun what_the_navigation_saved_comes_back_when_it_is_rebuilt_at_the_other_edge() = runComposeUiTest {
        var registry by mutableStateOf(SaveableStateRegistry(restoredValues = null, canBeSaved = { true }))
        var shown by mutableStateOf(true)
        var width by mutableStateOf(480.dp)
        var composed = 0
        var initialised = 0
        val placements = mutableListOf<ScaffoldNavigationPlacement>()
        setContent {
            CompositionLocalProvider(LocalSaveableStateRegistry provides registry) {
                if (shown) {
                    Frame(width = width) {
                        PantrixScaffold(
                            navigation = { where, _ ->
                                remember { composed++ }
                                rememberSaveable { initialised++ }
                                if (placements.lastOrNull() != where) placements += where
                                Navigation(where)
                            }
                        ) {}
                    }
                }
            }
        }
        val saved = runOnIdle { registry.performSave() }
        shown = false
        waitForIdle()
        registry = SaveableStateRegistry(restoredValues = saved, canBeSaved = { true })
        width = 720.dp
        shown = true
        waitForIdle()
        assertEquals(listOf(ScaffoldNavigationPlacement.Bottom, ScaffoldNavigationPlacement.Start), placements)
        assertEquals(2, composed, "the scaffold was not rebuilt")
        assertEquals(1, initialised, "what the navigation saved did not come back, and it started over")
    }

    /**
     * A foldable held half open with its fold lying across, like a laptop on a table: the lower half is where the
     * hands are, and navigation along the start edge would run across the fold.
     */
    @Test
    fun on_a_foldable_held_like_a_laptop_the_navigation_stays_along_the_bottom_at_any_width() = runComposeUiTest {
        val given = mutableMapOf<ScaffoldNavigationPlacement, PaddingValues>()
        setContent {
            Frame(width = WIDE) {
                InWindow({ folded(DpSize(WIDE, HEIGHT), FoldOrientation.Horizontal, at = HEIGHT / 2) }) {
                    PantrixScaffold(
                        navigation = { where, insets ->
                            given[where] = insets
                            Navigation(where)
                        },
                        topBar = { Box(Modifier.fillMaxWidth().height(BAR).testTag(TOP)) },
                        windowInsets = INSETS
                    ) {}
                }
            }
        }
        waitForIdle()
        assertEquals(setOf(ScaffoldNavigationPlacement.Bottom), given.keys)
        assertEquals(
            Edges(left = 8.dp, top = 0.dp, right = 12.dp, bottom = 16.dp),
            given[ScaffoldNavigationPlacement.Bottom]?.edges()
        )
        assertEquals(DpRect(0.dp, HEIGHT - BAR, WIDE, HEIGHT), onNodeWithTag(NAVIGATION).getBoundsInRoot())
        assertEquals(DpRect(0.dp, 0.dp, WIDE, BAR), onNodeWithTag(TOP).getBoundsInRoot())
        assertEquals(BOTTOM_ORDER, traversalIndexOfTheRegionOf(NAVIGATION))
    }

    /** Opened flat the screen is one piece, and a fold standing upright has nothing lying across the navigation. */
    @Test
    fun a_fold_opened_flat_and_one_held_like_a_book_leave_the_navigation_to_the_width() = runComposeUiTest {
        val placements = mutableMapOf<String, ScaffoldNavigationPlacement>()
        val window = DpSize(WIDE, HEIGHT)
        setContent {
            Frame(width = WIDE) {
                InWindow({ folded(window, FoldOrientation.Horizontal, at = HEIGHT / 2, isHalfOpened = false) }) {
                    PantrixScaffold(navigation = { where, _ -> placements["flat"] = where }) {}
                }
                InWindow({ folded(window, FoldOrientation.Vertical, at = WIDE / 2) }) {
                    PantrixScaffold(navigation = { where, _ -> placements["book"] = where }) {}
                }
                InWindow({ PantrixWindow(window) }) {
                    PantrixScaffold(navigation = { where, _ -> placements["no fold"] = where }) {}
                }
            }
        }
        waitForIdle()
        assertEquals(
            mapOf(
                "flat" to ScaffoldNavigationPlacement.Start,
                "book" to ScaffoldNavigationPlacement.Start,
                "no fold" to ScaffoldNavigationPlacement.Start
            ),
            placements
        )
    }

    /**
     * The posture is the window's, and a scaffold may be a pane in one half of it. One that fits in a half follows
     * its width; one taller than either half cannot lie within one, and the fold runs through it.
     */
    @Test
    fun on_a_table_a_scaffold_that_fits_in_one_half_of_the_window_follows_its_width() = runComposeUiTest {
        val placements = mutableMapOf<String, ScaffoldNavigationPlacement>()
        setContent {
            Frame(width = WIDE) {
                InWindow({ folded(DpSize(WIDE, HEIGHT * 2), FoldOrientation.Horizontal, at = HEIGHT) }) {
                    PantrixScaffold(navigation = { where, _ -> placements["as tall as a half"] = where }) {}
                }
                InWindow({ folded(DpSize(WIDE, HEIGHT * 2 - 2.dp), FoldOrientation.Horizontal, at = HEIGHT - 1.dp) }) {
                    PantrixScaffold(navigation = { where, _ -> placements["a hair taller than a half"] = where }) {}
                }
                InWindow({ folded(DpSize(WIDE, HEIGHT * 2), FoldOrientation.Horizontal, at = HEIGHT / 2) }) {
                    PantrixScaffold(navigation = { where, _ -> placements["fits below the fold"] = where }) {}
                }
                InWindow({ folded(DpSize(WIDE, HEIGHT * 2), FoldOrientation.Horizontal, at = HEIGHT * 1.5f) }) {
                    PantrixScaffold(navigation = { where, _ -> placements["fits above the fold"] = where }) {}
                }
            }
        }
        waitForIdle()
        assertEquals(
            mapOf(
                "as tall as a half" to ScaffoldNavigationPlacement.Start,
                "a hair taller than a half" to ScaffoldNavigationPlacement.Bottom,
                "fits below the fold" to ScaffoldNavigationPlacement.Start,
                "fits above the fold" to ScaffoldNavigationPlacement.Start
            ),
            placements
        )
    }

    /** A window given with no size, by an app that tells only its posture, is taken whole. */
    @Test
    fun on_a_table_in_a_window_of_no_known_size_the_navigation_stays_along_the_bottom() = runComposeUiTest {
        var placement: ScaffoldNavigationPlacement? = null
        setContent {
            Frame(width = WIDE) {
                InWindow({ folded(DpSize.Unspecified, FoldOrientation.Horizontal, at = HEIGHT / 2) }) {
                    PantrixScaffold(navigation = { where, _ -> placement = where }) {}
                }
            }
        }
        waitForIdle()
        assertEquals(ScaffoldNavigationPlacement.Bottom, placement)
    }

    @Test
    fun on_a_table_a_narrow_scaffold_keeps_its_navigation_along_the_bottom() = runComposeUiTest {
        var placement: ScaffoldNavigationPlacement? = null
        setContent {
            Frame {
                InWindow({ folded(DpSize(WIDTH, HEIGHT), FoldOrientation.Horizontal, at = HEIGHT / 2) }) {
                    PantrixScaffold(navigation = { where, _ -> placement = where }) {}
                }
            }
        }
        waitForIdle()
        assertEquals(ScaffoldNavigationPlacement.Bottom, placement)
    }

    /** Only the navigation that moves is moved: a side bar the app put there itself stays where it is. */
    @Test
    fun on_a_table_a_side_bar_of_the_app_s_own_stays_along_the_start_edge() = runComposeUiTest {
        setContent {
            Frame(width = WIDE) {
                InWindow({ folded(DpSize(WIDE, HEIGHT), FoldOrientation.Horizontal, at = HEIGHT / 2) }) {
                    PantrixScaffold(sideBar = { Box(Modifier.fillMaxHeight().width(SIDE_WIDTH).testTag(SIDE)) }) {}
                }
            }
        }
        assertEquals(DpRect(0.dp, 0.dp, SIDE_WIDTH, HEIGHT), onNodeWithTag(SIDE).getBoundsInRoot())
    }

    /**
     * Folding and opening the device moves the navigation as a resize does: one composition, wherever it sits. The
     * window here is the one a theme gives, which stays the same object while its posture changes: the fold lies
     * across the middle of the window Compose reports for the test, which the scaffold is taller than half of.
     */
    @SuppressLint("RememberReturnType") // Remembered for what it does once in the composition, not for a value.
    @Test
    fun the_navigation_and_the_content_keep_what_they_remember_as_the_device_is_folded() = runComposeUiTest {
        var halfOpened by mutableStateOf(false)
        var navigationsComposed = 0
        var contentsComposed = 0
        val placements = mutableListOf<ScaffoldNavigationPlacement>()
        setContent {
            Frame(width = WIDE) {
                val middle = LocalWindowInfo.current.containerDpSize.height / 2
                val fold = with(LocalDensity.current) { fold(FoldOrientation.Horizontal, at = middle, halfOpened) }
                val window = rememberPantrixWindow(posture = WindowPosture(listOf(fold)))
                CompositionLocalProvider(LocalPantrixWindow provides window) {
                    PantrixScaffold(
                        navigation = { where, _ ->
                            remember { navigationsComposed++ }
                            if (placements.lastOrNull() != where) placements += where
                            Navigation(where)
                        }
                    ) { remember { contentsComposed++ } }
                }
            }
        }
        waitForIdle()
        halfOpened = true
        waitForIdle()
        halfOpened = false
        waitForIdle()
        assertEquals(
            listOf(
                ScaffoldNavigationPlacement.Start,
                ScaffoldNavigationPlacement.Bottom,
                ScaffoldNavigationPlacement.Start
            ),
            placements
        )
        assertEquals(1, navigationsComposed, "the navigation was composed anew as the device was folded")
        assertEquals(1, contentsComposed, "the content was composed anew as the device was folded")
    }

    @Test
    fun snackbars_show_over_the_content_between_the_bars_and_beside_the_side_bar() = runComposeUiTest {
        val snackbars = PantrixSnackbarState()
        var scope: CoroutineScope? = null
        setContent {
            Frame {
                PantrixScaffold(
                    topBar = { Box(Modifier.fillMaxWidth().height(BAR)) },
                    bottomBar = { Box(Modifier.fillMaxWidth().height(BAR)) },
                    sideBar = { Box(Modifier.fillMaxHeight().width(SIDE_WIDTH)) },
                    snackbars = snackbars
                ) { scope = rememberCoroutineScope() }
            }
        }
        waitForIdle()
        scope?.launch { snackbars.show(message = "Saved", tagKey = "saved") }
        waitForIdle()
        // On Android a snackbar sits in the middle of the bottom edge: here, of the space beside the side bar.
        val bounds = onNodeWithTag("Snackbar_saved").getBoundsInRoot()
        assertEquals(SIDE_WIDTH + MARGIN, bounds.left)
        assertEquals(WIDTH - MARGIN, bounds.right)
        assertEquals(HEIGHT - BAR - MARGIN, bounds.bottom)
    }

    @Test
    fun snackbars_keep_inside_the_window_insets_where_no_bar_covers_them() = runComposeUiTest {
        val snackbars = PantrixSnackbarState()
        var scope: CoroutineScope? = null
        setContent {
            Frame {
                PantrixScaffold(snackbars = snackbars, windowInsets = INSETS) { scope = rememberCoroutineScope() }
            }
        }
        waitForIdle()
        scope?.launch { snackbars.show(message = "Saved", tagKey = "saved") }
        waitForIdle()
        val atTheBottom = onNodeWithTag("Snackbar_saved").getBoundsInRoot()
        assertEquals(8.dp + MARGIN, atTheBottom.left)
        assertEquals(WIDTH - 12.dp - MARGIN, atTheBottom.right)
        assertEquals(HEIGHT - 16.dp - MARGIN, atTheBottom.bottom)
    }

    @Test
    fun the_snackbars_are_padded_only_by_what_reaches_past_the_bars_and_the_insets() = runComposeUiTest {
        // What a keyboard does: an inset along the bottom, taller than the bottom bar and the system bar under it.
        val keyboard = WindowInsets(bottom = 300.dp)
        var bottomBar by mutableStateOf(true)
        setContent {
            Frame {
                PantrixScaffold(
                    bottomBar = if (bottomBar) {
                        { insets -> Box(Modifier.fillMaxWidth().padding(insets).height(BAR)) }
                    } else {
                        null
                    },
                    snackbarHost = { Box(Modifier.windowInsetsPadding(keyboard).fillMaxSize().testTag(HOST)) },
                    windowInsets = INSETS
                ) {}
            }
        }
        // Above the keyboard, not a bar's height above it: the host's region ends at the bar, 72dp up already.
        val keyboardTop = HEIGHT - 300.dp
        assertEquals(DpRect(8.dp, 24.dp, WIDTH - 12.dp, keyboardTop), onNodeWithTag(HOST).getBoundsInRoot())

        bottomBar = false
        waitForIdle()
        assertEquals(DpRect(8.dp, 24.dp, WIDTH - 12.dp, keyboardTop), onNodeWithTag(HOST).getBoundsInRoot())
    }

    @Test
    fun the_scaffold_provides_its_snackbars_to_everything_inside_it() = runComposeUiTest {
        val snackbars = PantrixSnackbarState()
        var inTopBar: PantrixSnackbarState? = null
        var inContent: PantrixSnackbarState? = null
        setContent {
            Frame {
                PantrixScaffold(
                    topBar = { inTopBar = LocalPantrixSnackbars.current },
                    snackbars = snackbars
                ) { inContent = LocalPantrixSnackbars.current }
            }
        }
        waitForIdle()
        assertSame(snackbars, inTopBar)
        assertSame(snackbars, inContent)
    }

    @Test
    fun a_scaffold_without_snackbars_keeps_those_of_the_layout_around_it_and_shows_none() = runComposeUiTest {
        val around = PantrixSnackbarState()
        var inContent: PantrixSnackbarState? = null
        var scope: CoroutineScope? = null
        setContent {
            Frame {
                CompositionLocalProvider(LocalPantrixSnackbars provides around) {
                    PantrixScaffold {
                        inContent = LocalPantrixSnackbars.current
                        scope = rememberCoroutineScope()
                    }
                }
            }
        }
        waitForIdle()
        assertSame(around, inContent)
        scope?.launch { around.show(message = "Saved", tagKey = "saved") }
        waitForIdle()
        // The layout around it shows them: a second host would show each snackbar twice.
        onNodeWithTag("Snackbar_saved").assertDoesNotExist()
    }

    @Test
    fun a_snackbar_host_of_the_app_s_own_takes_the_place_of_the_default_one() = runComposeUiTest {
        val snackbars = PantrixSnackbarState()
        var scope: CoroutineScope? = null
        setContent {
            Frame {
                PantrixScaffold(
                    topBar = { Box(Modifier.fillMaxWidth().height(BAR)) },
                    bottomBar = { Box(Modifier.fillMaxWidth().height(BAR)) },
                    sideBar = { Box(Modifier.fillMaxHeight().width(SIDE_WIDTH)) },
                    snackbars = snackbars,
                    snackbarHost = { Box(Modifier.fillMaxSize().testTag(HOST)) }
                ) { scope = rememberCoroutineScope() }
            }
        }
        assertEquals(DpRect(SIDE_WIDTH, BAR, WIDTH, HEIGHT - BAR), onNodeWithTag(HOST).getBoundsInRoot())
        scope?.launch { snackbars.show(message = "Saved", tagKey = "saved") }
        waitForIdle()
        onNodeWithTag("Snackbar_saved").assertDoesNotExist()
    }

    @Test
    fun tab_moves_from_the_side_bar_to_the_top_bar_the_content_the_bottom_bar_and_the_snackbars() = runComposeUiTest {
        setContent { EveryRegion(focusable = true) }
        onNodeWithTag(SIDE).requestFocus()
        onNodeWithTag(SIDE).assertIsFocused()
        listOf(SIDE, TOP, CONTENT, BOTTOM, HOST).zipWithNext().forEach { (from, to) ->
            onNodeWithTag(from).performKeyInput { pressKey(Key.Tab) }
            onNodeWithTag(to).assertIsFocused()
        }
    }

    @Test
    fun a_screen_reader_reads_the_regions_in_the_same_order() = runComposeUiTest {
        setContent { EveryRegion(focusable = false) }
        val regions = listOf(SIDE, TOP, CONTENT, BOTTOM, HOST).map { tag ->
            onNodeWithTag(tag).fetchSemanticsNode().parent
        }
        regions.forEach { region ->
            assertEquals(true, region?.config?.getOrNull(SemanticsProperties.IsTraversalGroup), "a group: $region")
        }
        assertEquals(
            listOf(SIDE_ORDER, TOP_ORDER, CONTENT_ORDER, BOTTOM_ORDER, SNACKBARS_ORDER),
            regions.map { it?.config?.getOrNull(SemanticsProperties.TraversalIndex) }
        )
    }

    @Test
    fun the_bars_are_drawn_over_the_content_and_take_the_touches_there() = runComposeUiTest {
        var barClicks = 0
        var contentClicks = 0
        setContent {
            Frame {
                PantrixScaffold(
                    topBar = { Box(Modifier.fillMaxWidth().height(BAR).testTag(TOP).clickable { barClicks++ }) }
                ) {
                    Box(Modifier.fillMaxSize().clickable { contentClicks++ })
                }
            }
        }
        onNodeWithTag(TOP).performClick()
        waitForIdle()
        assertEquals(1, barClicks)
        assertEquals(0, contentClicks, "the content under the bar does not get its touch")
    }

    /** The page's own backdrop is where each component draws in its own default, so nothing is provided on it. */
    @Test
    fun on_the_theme_s_background_the_scaffold_provides_no_content_colour() = runComposeUiTest {
        var onDefault: Color? = null
        var insideASurface: Color? = null
        setContent {
            Frame {
                PantrixScaffold { onDefault = LocalPantrixContentColor.current }
                // A scaffold paints over what is around it, so that colour no longer applies inside it either.
                PantrixSurface(color = PantrixTheme.colors.primary.color) {
                    PantrixScaffold { insideASurface = LocalPantrixContentColor.current }
                }
            }
        }
        waitForIdle()
        assertEquals(Color.Unspecified, onDefault)
        assertEquals(Color.Unspecified, insideASurface)
    }

    @Test
    fun on_a_role_s_fill_the_content_colour_is_the_one_paired_with_it() = runComposeUiTest {
        lateinit var colors: PantrixColors
        val provided = mutableMapOf<String, Color>()
        setContent {
            Frame {
                colors = PantrixTheme.colors
                PantrixScaffold(containerColor = colors.surface) {
                    provided["surface"] = LocalPantrixContentColor.current
                }
                PantrixScaffold(containerColor = colors.primary.color) {
                    provided["primary"] = LocalPantrixContentColor.current
                }
                PantrixScaffold(containerColor = Color(UNKNOWN_FILL)) {
                    provided["unknown"] = LocalPantrixContentColor.current
                }
                PantrixScaffold(containerColor = Color(UNKNOWN_FILL), contentColor = Color.Red) {
                    provided["given"] = LocalPantrixContentColor.current
                }
                PantrixScaffold(contentColor = colors.onSurface) {
                    provided["given on the background"] = LocalPantrixContentColor.current
                }
            }
        }
        waitForIdle()
        assertEquals(
            mapOf(
                // The theme's other ground: as on the background, each component draws in its own default.
                "surface" to Color.Unspecified,
                "primary" to colors.primary.onColor,
                // A colour the theme does not know has no pair: the scaffold cannot tell what reads on it.
                "unknown" to Color.Unspecified,
                "given" to Color.Red,
                "given on the background" to colors.onSurface
            ),
            provided
        )
    }

    private fun ComposeUiTest.traversalIndexOfTheRegionOf(tag: String): Float? = onNodeWithTag(tag)
        .fetchSemanticsNode()
        .parent
        ?.config
        ?.getOrNull(SemanticsProperties.TraversalIndex)
}

/** A scaffold's frame: [WIDTH] by [HEIGHT] unless a test needs another width, in [direction]. */
@Composable
private fun Frame(
    width: Dp = WIDTH,
    direction: LayoutDirection = LayoutDirection.Ltr,
    content: @Composable () -> Unit
) {
    TestTheme {
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            Box(Modifier.size(width, HEIGHT)) { content() }
        }
    }
}

/** What is inside sees [window] as its window: a posture the test's own window does not have. */
@Composable
private fun InWindow(
    window: Density.() -> PantrixWindow,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalPantrixWindow provides LocalDensity.current.window(), content = content)
}

/**
 * A window of [size] with one fold running [orientation], [at] from the window's top when it lies across and from
 * its start when it stands upright. Half opened it separates the window; opened flat it does not.
 */
private fun Density.folded(
    size: DpSize,
    orientation: FoldOrientation,
    at: Dp,
    isHalfOpened: Boolean = true
): PantrixWindow = PantrixWindow(size = size, posture = WindowPosture(listOf(fold(orientation, at, isHalfOpened))))

/** A fold running [orientation], [at] from the top when it lies across and from the start when it stands upright. */
private fun Density.fold(
    orientation: FoldOrientation,
    at: Dp,
    isHalfOpened: Boolean
): WindowFold = WindowFold(
    bounds = when (orientation) {
        FoldOrientation.Horizontal -> Rect(left = 0f, top = at.toPx(), right = WIDE.toPx(), bottom = at.toPx())
        FoldOrientation.Vertical -> Rect(left = at.toPx(), top = 0f, right = at.toPx(), bottom = HEIGHT.toPx())
    },
    orientation = orientation,
    isHalfOpened = isHalfOpened,
    isSeparating = isHalfOpened,
    isOccluding = false
)

/** Adaptive navigation, drawn as what it is where it is: a bar along the bottom, a column along the start edge. */
@Composable
private fun Navigation(placement: ScaffoldNavigationPlacement) {
    val size = when (placement) {
        ScaffoldNavigationPlacement.Bottom -> Modifier.fillMaxWidth().height(BAR)
        ScaffoldNavigationPlacement.Start -> Modifier.fillMaxHeight().width(SIDE_WIDTH)
    }
    Box(size.testTag(NAVIGATION))
}

/** A scaffold with something tagged in each region: a side bar, both bars, the content and a snackbar host. */
@Composable
private fun EveryRegion(focusable: Boolean) {
    val target: @Composable (String) -> Unit = { tag ->
        Box(Modifier.size(TARGET).testTag(tag).then(if (focusable) Modifier.focusable() else Modifier))
    }
    Frame {
        PantrixScaffold(
            topBar = { target(TOP) },
            bottomBar = { target(BOTTOM) },
            sideBar = { target(SIDE) },
            snackbarHost = { Box { target(HOST) } }
        ) { target(CONTENT) }
    }
}

private data class Edges(
    val left: Dp,
    val top: Dp,
    val right: Dp,
    val bottom: Dp
)

private fun PaddingValues.edges(direction: LayoutDirection = LayoutDirection.Ltr): Edges = Edges(
    left = calculateLeftPadding(direction),
    top = calculateTopPadding(),
    right = calculateRightPadding(direction),
    bottom = calculateBottomPadding()
)

private val INSETS = WindowInsets(left = 8.dp, top = 24.dp, right = 12.dp, bottom = 16.dp)
private val WIDTH = 480.dp
private val HEIGHT = 640.dp

/** Wide enough for adaptive navigation to sit along the start edge. */
private val WIDE = 720.dp
private val BAR = 56.dp
private val SIDE_WIDTH = 120.dp
private val TARGET = 24.dp

/** The room every platform's preset keeps around a snackbar. */
private val MARGIN = SnackbarStyle.preset.margin

private const val SCAFFOLD = "scaffold"
private const val TOP = "top"
private const val BOTTOM = "bottom"
private const val SIDE = "side"
private const val CONTENT = "content"
private const val HOST = "host"
private const val NAVIGATION = "navigation"

private const val SIDE_ORDER = 0f
private const val TOP_ORDER = 1f
private const val CONTENT_ORDER = 2f
private const val BOTTOM_ORDER = 3f
private const val SNACKBARS_ORDER = 4f

private const val UNKNOWN_FILL = 0xFF123456
