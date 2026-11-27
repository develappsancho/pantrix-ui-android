package com.pantrixui.android.demo

import android.content.res.Configuration
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.page.PantrixPageScaffold
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.ComponentExamples
import com.pantrixui.android.demo.samples.ORDERS
import com.pantrixui.android.demo.samples.OrdersTable
import com.pantrixui.android.demo.samples.SignInScreen
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixBreakpoints
import com.pantrixui.android.foundation.adaptive.PantrixLayouts
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Adaptive örnek sayfalarının söyledikleri, çizilerek sınanır: docs/guide/adaptive-usage/ADAPTIVE_USAGE_GUIDE.md'deki
 * üç örnek vaka.
 *
 * Pencere testte temaya verilir (`PantrixTheme(window = …)`): testin kendi penceresi hep aynı boyuttadır, örnekler ise
 * dar, kısa ve geniş pencerede sınanır. Tablo bileşeni pencereye değil kendi kutusuna baktığı için ona kutu verilir.
 *
 * Pencereye bakan bir örneğin kartında bir pencere seçicisi durur ve "Gerçek"te başlar: örnek o zaman temaya verilen
 * pencereyi görür. Seçiciye basan testler örneğe kartının verdiği pencereyi sınar.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AdaptiveSamplesTest {
    @Test
    fun on_a_narrow_window_the_sign_in_screen_is_the_form_alone() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = PHONE) { SignInScreen(Modifier.fillMaxSize()) }
        }
        assertEquals(0, count("Text_marketing_title"))
        onNodeWithTag("TextField_sign_in_email").assertExists()
        onNodeWithTag("Button_sign_in").assertExists()
    }

    @Test
    fun on_a_wider_window_the_marketing_stands_beside_the_form() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = TABLET) { SignInScreen(Modifier.fillMaxSize()) }
        }
        val marketing = onNodeWithTag("Text_marketing_title").getUnclippedBoundsInRoot()
        val form = onNodeWithTag("TextField_sign_in_email").getUnclippedBoundsInRoot()
        assertTrue(marketing.right <= form.left, "the marketing $marketing is not beside the form $form")
        assertEquals(3, (0..2).sumOf { count("Text_benefit_$it") })
    }

    /** A phone on its side is wide enough for the marketing and has no height for its list. */
    @Test
    fun on_a_phone_on_its_side_the_marketing_keeps_its_title_and_drops_its_benefits() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = PHONE_ON_ITS_SIDE) { SignInScreen(Modifier.fillMaxSize()) }
        }
        onNodeWithTag("Text_marketing_title").assertExists()
        assertEquals(0, (0..2).sumOf { count("Text_benefit_$it") })
    }

    /** The form is one call wherever the marketing is: what was typed is still there in every layout. */
    @Test
    fun what_is_typed_stays_as_the_window_changes_its_class() = runComposeUiTest {
        var window by mutableStateOf(PHONE)
        setContent {
            PantrixTheme(darkTheme = false, window = window) { SignInScreen(Modifier.fillMaxSize()) }
        }
        onNodeWithTag("TextField_sign_in_email").performTextInput("ada@pantrix.io")

        for (next in listOf(TABLET, PHONE_ON_ITS_SIDE, DESKTOP, PHONE)) {
            window = next
            waitForIdle()
            onNodeWithTag("TextField_sign_in_email").assertTextContains("ada@pantrix.io")
        }
    }

    /** `byWidth(compact = 1f, large = 1.25f)`: two equal halves up to Expanded, the marketing wider from Large. */
    @Test
    fun the_marketing_takes_a_larger_share_from_a_large_window_on() = runComposeUiTest {
        var window by mutableStateOf(TABLET)
        setContent {
            PantrixTheme(darkTheme = false, window = window) { SignInScreen(Modifier.fillMaxSize()) }
        }
        // The form is centred in its half: its centre tells where the half begins and ends.
        val equal = onNodeWithTag("TextField_sign_in_email").getUnclippedBoundsInRoot()
        assertEquals(SURFACE_WIDTH * 0.75f, (equal.left + equal.right) / 2)

        window = DESKTOP
        waitForIdle()
        val wider = onNodeWithTag("TextField_sign_in_email").getUnclippedBoundsInRoot()
        // 1.25 : 1, so the form's half begins at 1.25 / 2.25 of the width.
        val formStart = SURFACE_WIDTH * (1.25f / 2.25f)
        assertClose(formStart + (SURFACE_WIDTH - formStart) / 2, (wider.left + wider.right) / 2)
    }

    /**
     * The table asks its own box, not the window: in the same window it is a list in a narrow box and a table in a
     * wide one, with its date column from 840dp on. The classes begin at their bounds: the box is a table at 600dp
     * and has its dates at 840dp, and is neither a dp below.
     */
    @Test
    fun the_orders_are_a_list_in_a_narrow_box_and_a_table_in_a_wide_one() = runComposeUiTest {
        var width by mutableStateOf(320.dp)
        setContent {
            PantrixTheme(darkTheme = false) {
                Box(Modifier.width(width)) {
                    OrdersTable(
                        ORDERS,
                        selectedId = null,
                        onSelect = {},
                        tagKey = "t"
                    )
                }
            }
        }
        assertEquals(ORDERS.size, ORDERS.sumOf { count("Card_t_card_${it.id}") })
        assertEquals(0, count("t_header"))

        width = 700.dp
        waitForIdle()
        assertEquals(1, count("t_header"))
        assertEquals(0, ORDERS.sumOf { count("Card_t_card_${it.id}") })
        assertEquals(ORDERS.size, ORDERS.sumOf { count("t_row_${it.id}") })
        onNodeWithText("Tarih").assertDoesNotExist()

        width = 900.dp
        waitForIdle()
        onNodeWithText("Tarih").assertExists()

        for ((at, table, dates) in listOf(Triple(599, 0, 0), Triple(600, 1, 0), Triple(839, 1, 0), Triple(840, 1, 1))) {
            width = at.dp
            waitForIdle()
            assertEquals(table, count("t_header"), "the table's header in a box of ${at}dp")
            assertEquals(dates, onAllNodesWithText("Tarih").fetchSemanticsNodes().size, "the dates in a box of ${at}dp")
        }
    }

    /**
     * The box is classed by the bounds the window is classed by: a product whose Medium begins at 300dp has a table
     * in the 320dp box that is a list by the default bounds.
     */
    @Test
    fun the_table_goes_by_the_breakpoints_the_product_gave_its_window() = runComposeUiTest {
        var breakpoints by mutableStateOf(PantrixBreakpoints.Default)
        setContent {
            val window = PantrixWindow(DpSize(1280.dp, 800.dp), breakpoints = breakpoints)
            PantrixTheme(darkTheme = false, window = window) {
                Box(Modifier.width(320.dp)) {
                    OrdersTable(
                        ORDERS,
                        selectedId = null,
                        onSelect = {},
                        tagKey = "t"
                    )
                }
            }
        }
        assertEquals(0, count("t_header"))
        assertEquals(ORDERS.size, ORDERS.sumOf { count("Card_t_card_${it.id}") })

        breakpoints = PantrixBreakpoints(medium = 300.dp)
        waitForIdle()
        assertEquals(1, count("t_header"))
        assertEquals(0, ORDERS.sumOf { count("Card_t_card_${it.id}") })
    }

    /**
     * The narrow box of the table page is as wide as its label says in a window 360dp wide too: a page's card leaves
     * its example 296dp there, which squeezed a box of 320dp into less than its name.
     */
    @Test
    fun the_narrow_box_of_the_table_page_is_as_wide_as_it_says_on_a_phone() =
        runSizedComposeUiTest(width = 360, height = 800) {
            setContent {
                PantrixTheme(darkTheme = false) {
                    PantrixPageScaffold(title = "Tablo", padding = PaddingValues()) {
                        ComponentExamples(DemoComponent.AdaptiveTable)
                    }
                }
            }
            onNodeWithText("Aynı bileşen, 280 dp'lik bir kutuda").assertExists()
            val card = onNodeWithTag("Card_box_card_1042", useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertEquals(280.dp, card.right - card.left)
        }

    /** The selection is the page's, not a view's: chosen in the list, it is the selected row of the table. */
    @Test
    fun an_order_chosen_in_the_list_is_the_one_selected_in_the_table() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                ComponentExamples(DemoComponent.AdaptiveTable, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        onNodeWithTag("page_row_1041").assertIsNotSelected()
        onNodeWithTag("Text_selected_order").assertTextContains("Seçili sipariş: yok")

        onShown("Card_box_card_1041").performClick()
        onNodeWithTag("Text_selected_order").assertTextContains("Seçili sipariş: #1041")
        onNodeWithTag("page_row_1041").assertIsSelected()
        onNodeWithTag("page_row_1042").assertIsNotSelected()
    }

    @Test
    fun a_narrow_window_shows_what_is_for_it_and_a_wide_one_what_is_for_that() = runComposeUiTest {
        var window by mutableStateOf(PHONE)
        setContent {
            PantrixTheme(darkTheme = false, window = window) {
                ComponentExamples(DemoComponent.AdaptiveVisibility, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        assertEquals(setOf("narrow_only"), shownByWindow())

        window = TABLET
        waitForIdle()
        assertEquals(setOf("not_narrow", "medium_to_expanded"), shownByWindow())

        window = PHONE_ON_ITS_SIDE
        waitForIdle()
        assertEquals(setOf("not_narrow", "from_expanded", "medium_to_expanded", "short_only"), shownByWindow())

        window = DESKTOP
        waitForIdle()
        assertEquals(setOf("not_narrow", "from_expanded"), shownByWindow())
    }

    /**
     * The selector on an example's card gives that example a window of its own: the wide layout on a phone. The other
     * examples of the page keep theirs.
     */
    @Test
    fun the_selector_gives_its_example_a_window_of_its_own() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = PHONE) {
                ComponentExamples(DemoComponent.AdaptiveVisibility, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        assertEquals(setOf("narrow_only"), shownByWindow())

        onNodeWithTag(selectorOf("AdaptiveVisibilityByWindow", "wide")).performClick()
        assertEquals(setOf("not_narrow", "from_expanded"), shownByWindow())
        onNodeWithTag(nowOf("AdaptiveVisibilityByWindow")).assertTextContains("Large", substring = true)
        // The window was picked for that example alone: the counters below it are still in the phone's.
        onNodeWithText("Tek yerden (dar): 0").assertExists()

        // What the page says of the two windows between: a tablet held upright is Medium, and a phone on its side is
        // Expanded and short, where every line but the narrow window's is there.
        onNodeWithTag(selectorOf("AdaptiveVisibilityByWindow", "medium")).performClick()
        assertEquals(setOf("not_narrow", "medium_to_expanded"), shownByWindow())
        onNodeWithTag(nowOf("AdaptiveVisibilityByWindow"))
            .assertTextContains("Şu an: Medium genişlik · Expanded yükseklik")
        onNodeWithTag(selectorOf("AdaptiveVisibilityByWindow", "short")).performClick()
        assertEquals(setOf("not_narrow", "from_expanded", "medium_to_expanded", "short_only"), shownByWindow())
        onNodeWithTag(nowOf("AdaptiveVisibilityByWindow"))
            .assertTextContains("Şu an: Expanded genişlik · Compact yükseklik")

        onNodeWithTag(selectorOf("AdaptiveVisibilityByWindow", "real")).performClick()
        assertEquals(setOf("narrow_only"), shownByWindow())

        // What goes by the Android version or by a keyboard reads no window: its card is there, and has no selector.
        for (example in listOf("AdaptiveVisibilityByVersion", "AdaptiveVisibilityByKeyboard")) {
            assertEquals(1, count("Card_${cardKey(example)}"))
            assertEquals(0, count(selectorOf(example, "real")))
        }
    }

    /** A window picked on the page is classed by the bounds of the real one: 360dp is Medium where it begins at 300. */
    @Test
    fun a_picked_window_is_classed_by_the_breakpoints_of_the_real_one() = runComposeUiTest {
        val own = PantrixBreakpoints(medium = 300.dp)
        setContent {
            PantrixTheme(darkTheme = false, window = PantrixWindow(DpSize(1280.dp, 800.dp), breakpoints = own)) {
                ComponentExamples(DemoComponent.AdaptiveVisibility, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        onNodeWithTag(selectorOf("AdaptiveVisibilityByWindow", "narrow")).performClick()
        assertEquals(setOf("not_narrow", "medium_to_expanded"), shownByWindow())
        onNodeWithTag(nowOf("AdaptiveVisibilityByWindow")).assertTextContains("Medium", substring = true)
    }

    /**
     * The Android version is not the window's size: a wide tablet and a narrow phone can run the same one. The tests run
     * at API 34, where the row for Android 13 is there.
     */
    @Test
    fun what_is_for_an_android_version_goes_by_the_version_whatever_the_window() = runComposeUiTest {
        var window by mutableStateOf(DESKTOP)
        setContent {
            PantrixTheme(darkTheme = false, window = window) {
                ComponentExamples(DemoComponent.AdaptiveVisibility, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        for (next in listOf(DESKTOP, TABLET, PHONE)) {
            window = next
            waitForIdle()
            assertEquals(setOf("from_android_13"), shownByVersion(), "the parts shown at ${next.size}")
        }
        onNodeWithTag("Text_version").assertTextContains("(API ${Build.VERSION.SDK_INT})", substring = true)
    }

    /** Before Android 13 the app asks for no permission to notify: the row that would is not there. */
    @Test
    @Config(sdk = [Build.VERSION_CODES.R])
    fun before_android_13_what_is_for_it_is_not_there() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = PHONE) {
                ComponentExamples(DemoComponent.AdaptiveVisibility, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        assertEquals(setOf("before_android_13"), shownByVersion())
        onNodeWithTag("Text_version").assertTextContains("(API ${Build.VERSION_CODES.R})", substring = true)
    }

    /**
     * A keyboard is not the window either: a phone can have one plugged in, and a wide tablet can have none. What is
     * for a keyboard goes by the configuration the system gives; the touch target stays Android's 48dp both times.
     */
    @Test
    fun what_is_for_a_keyboard_goes_by_the_keyboard_and_not_by_the_window() = runComposeUiTest {
        var keyboard by mutableStateOf(false)
        setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                hardKeyboardHidden = if (keyboard) {
                    Configuration.HARDKEYBOARDHIDDEN_NO
                } else {
                    Configuration.HARDKEYBOARDHIDDEN_YES
                }
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                PantrixTheme(darkTheme = false, window = DESKTOP) {
                    ComponentExamples(DemoComponent.AdaptiveVisibility, Modifier.verticalScroll(rememberScrollState()))
                }
            }
        }
        assertEquals(setOf("touch_only"), shownByInput())
        onNodeWithTag("Text_input").assertTextContains("Bağlı klavye: hayır · dokunma hedefi: 48 dp")

        // A keyboard plugged into the same tablet.
        keyboard = true
        waitForIdle()
        assertEquals(setOf("keyboard_only"), shownByInput())
        onNodeWithTag("Text_input").assertTextContains("Bağlı klavye: evet · dokunma hedefi: 48 dp")
    }

    /**
     * The trap the page warns of, held as a test: content called from two places starts over when the class changes,
     * and content called from one place keeps what it remembers.
     */
    @Test
    fun a_counter_called_from_two_places_starts_over_and_one_from_one_place_keeps_its_count() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = PHONE) {
                ComponentExamples(DemoComponent.AdaptiveVisibility, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        repeat(2) { onShown("Button_two_sites").performClick() }
        repeat(2) { onShown("Button_one_site").performClick() }
        onNodeWithText("İki yerden (dar): 2").assertExists()
        onNodeWithText("Tek yerden (dar): 2").assertExists()

        onShown(selectorOf("AdaptiveVisibilityState", "wide")).performClick()
        onNodeWithText("İki yerden (geniş): 0").assertExists()
        onNodeWithText("Tek yerden (geniş): 2").assertExists()

        // Back in the narrow window the first counter is a third one: the count it had there went with it.
        onShown(selectorOf("AdaptiveVisibilityState", "real")).performClick()
        onNodeWithText("İki yerden (dar): 0").assertExists()
        onNodeWithText("Tek yerden (dar): 2").assertExists()
    }

    /**
     * On Android a turn or a fold builds the activity again: what `remember` holds is gone wherever it is called
     * from, and what `rememberSaveable` holds comes back by its call site. The page's counters are held through that
     * too: the one called from one place and the moved ones keep their counts, the one called from two places starts
     * over in the other place.
     */
    @Test
    fun the_counters_come_back_by_their_call_site_when_the_screen_is_built_again() = runComposeUiTest {
        val screen = SavedScreen()
        var window by mutableStateOf(DESKTOP)
        setContent {
            screen.Content {
                PantrixTheme(darkTheme = false, window = window) {
                    ComponentExamples(DemoComponent.AdaptiveVisibility, Modifier.verticalScroll(rememberScrollState()))
                }
            }
        }
        repeat(2) { onShown("Button_two_sites").performClick() }
        repeat(2) { onShown("Button_one_site").performClick() }
        repeat(3) { onShown("Button_moved_a").performClick() }
        onNodeWithText("İki yerden (geniş): 2").assertExists()

        // Built again in a narrow window: a device that was folded.
        screen.buildAgain(this) { window = PHONE }

        onNodeWithText("İki yerden (dar): 0").assertExists()
        onNodeWithText("Tek yerden (dar): 2").assertExists()
        onNodeWithText("Taşınan A: 3").assertExists()
    }

    /**
     * It is the other branch that loses the count, and not the building again: built again in a window that is still
     * not narrow, a tablet's after a wide one's, the counter called from two places is called from the place it was,
     * and finds what it saved.
     */
    @Test
    fun a_counter_called_from_two_places_finds_its_count_when_the_same_branch_is_built_again() = runComposeUiTest {
        val screen = SavedScreen()
        var window by mutableStateOf(DESKTOP)
        setContent {
            screen.Content {
                PantrixTheme(darkTheme = false, window = window) {
                    ComponentExamples(DemoComponent.AdaptiveVisibility, Modifier.verticalScroll(rememberScrollState()))
                }
            }
        }
        repeat(2) { onShown("Button_two_sites").performClick() }
        repeat(2) { onShown("Button_one_site").performClick() }

        screen.buildAgain(this) { window = TABLET }

        onNodeWithText("İki yerden (geniş): 2").assertExists()
        onNodeWithText("Tek yerden (geniş): 2").assertExists()
    }

    /** The window picked on the page is saved with the page: it is the picked one after the screen is built again. */
    @Test
    fun the_picked_window_is_still_picked_when_the_screen_is_built_again() = runComposeUiTest {
        val screen = SavedScreen()
        setContent {
            screen.Content {
                PantrixTheme(darkTheme = false, window = PHONE) {
                    ComponentExamples(DemoComponent.AdaptiveVisibility, Modifier.verticalScroll(rememberScrollState()))
                }
            }
        }
        onNodeWithTag(selectorOf("AdaptiveVisibilityByWindow", "wide")).performClick()
        assertEquals(setOf("not_narrow", "from_expanded"), shownByWindow())

        screen.buildAgain(this)
        assertEquals(setOf("not_narrow", "from_expanded"), shownByWindow())
    }

    /** The form saves what it holds: turned on Android, the phone shows the marketing and the e-mail typed before. */
    @Test
    fun what_is_typed_is_there_when_the_screen_is_built_again_in_a_wider_window() = runComposeUiTest {
        val screen = SavedScreen()
        var window by mutableStateOf(PHONE)
        setContent {
            screen.Content {
                PantrixTheme(darkTheme = false, window = window) { SignInScreen(Modifier.fillMaxSize()) }
            }
        }
        onNodeWithTag("TextField_sign_in_email").performTextInput("ada@pantrix.io")

        screen.buildAgain(this) { window = PHONE_ON_ITS_SIDE }
        onNodeWithTag("Text_marketing_title").assertExists()
        onNodeWithTag("TextField_sign_in_email").assertTextContains("ada@pantrix.io")
    }

    /** The chosen order is saved above the two views: it is the selected row after the screen is built again. */
    @Test
    fun the_chosen_order_is_still_chosen_when_the_screen_is_built_again() = runComposeUiTest {
        val screen = SavedScreen()
        setContent {
            screen.Content {
                PantrixTheme(darkTheme = false) {
                    ComponentExamples(DemoComponent.AdaptiveTable, Modifier.verticalScroll(rememberScrollState()))
                }
            }
        }
        onShown("Card_box_card_1041").performClick()
        onNodeWithTag("page_row_1041").assertIsSelected()

        screen.buildAgain(this)
        onNodeWithTag("page_row_1041").assertIsSelected()
        onNodeWithTag("page_row_1042").assertIsNotSelected()
    }

    /**
     * Content whose parent has to change, a column on a narrow window and a row on a wide one, is moved and not called
     * again: it keeps what it remembers.
     */
    @Test
    fun content_moved_from_a_column_into_a_row_keeps_its_count() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = PHONE) {
                ComponentExamples(DemoComponent.AdaptiveVisibility, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        repeat(3) { onShown("Button_moved_a").performClick() }
        val above = onNodeWithTag("Button_moved_a").getUnclippedBoundsInRoot()
        val below = onNodeWithTag("Button_moved_b").getUnclippedBoundsInRoot()
        assertTrue(above.bottom <= below.top, "on a narrow window $above is not above $below")

        onShown(selectorOf("AdaptiveVisibilityMovedContent", "wide")).performClick()
        onNodeWithText("Taşınan A: 3").assertExists()
        // The wide window is drawn smaller on a card of this width: the two are told apart as they are laid out.
        val between = gapBetween("Button_moved_a", "Button_moved_b")
        assertTrue(between > 0.dp, "on a wide window the second starts $between after the first ends")
        assertEquals(topOf("Button_moved_a"), topOf("Button_moved_b"), "the two are in one row")
    }

    /** `responsive` and the other helpers answer on the window page: the values of a tablet's window. */
    @Test
    fun the_window_page_shows_what_each_helper_answers() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = TABLET) {
                ComponentExamples(DemoComponent.AdaptiveWindow, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        onNodeWithTag("Text_is_narrow").assertTextContains("isNarrow: hayır")
        onNodeWithTag("Text_is_short").assertTextContains("isShort: hayır")
        onNodeWithTag("Text_responsive").assertTextContains("responsive: 2 sütunlu form")
        onNodeWithTag("Text_at_least_1000").assertTextContains("hayır, iki sütun", substring = true)
    }

    /**
     * The window page names the posture and says where a layout would part its panes. Two screens with a hinge between
     * them are no book while they lie flat, and the hinge still divides the window: the panes part at it, as they do
     * in a book. One screen that folds, opened flat, is one piece.
     */
    @Test
    fun the_window_page_names_the_posture_and_parts_the_panes_at_a_hinge() = runComposeUiTest {
        var posture by mutableStateOf(WindowPosture.Flat)
        setContent {
            PantrixTheme(darkTheme = false, window = PantrixWindow(DpSize(900.dp, 900.dp), posture)) {
                ComponentExamples(DemoComponent.AdaptiveWindow, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        val sideBySide = "Liste (340 dp) ve detay yan yana"
        val atTheHinge = "İki panel, kat yerinden bölünmüş"

        fun shows(
            named: String,
            panes: String
        ) {
            waitForIdle()
            onNodeWithTag("Text_posture").assertTextContains("Duruş: $named")
            onNodeWithTag("Text_panes").assertTextContains("Paneller: $panes")
        }
        shows(named = "Düz", panes = sideBySide)

        posture = WindowPosture(listOf(foldDownTheMiddle(halfOpened = true, hinge = 0f)))
        shows(named = "Kitap (yarı açık, kat yeri dikey)", panes = atTheHinge)

        posture = WindowPosture(listOf(foldDownTheMiddle(halfOpened = false, hinge = 0f)))
        shows(named = "Düz (kat yeri var, ekran tek parça)", panes = sideBySide)

        posture = WindowPosture(listOf(foldDownTheMiddle(halfOpened = false, hinge = 24f)))
        shows(named = "Düz, iki ekran (menteşe pencereyi ayırıyor)", panes = atTheHinge)

        // A hinge that lies across divides the window too, and stands between no two panes side by side.
        val across = WindowFold(
            bounds = Rect(left = 0f, top = 450f, right = 900f, bottom = 474f),
            orientation = FoldOrientation.Horizontal,
            isHalfOpened = false,
            isSeparating = true,
            isOccluding = true
        )
        posture = WindowPosture(listOf(across))
        shows(named = "Düz, iki ekran (menteşe pencereyi ayırıyor)", panes = sideBySide)
    }

    /** The window page says the layout's measures of its window: the margin and the gutter of the class. */
    @Test
    fun the_window_page_shows_the_margin_and_the_gutter_of_its_window() = runComposeUiTest {
        var window by mutableStateOf(PHONE)
        setContent {
            PantrixTheme(darkTheme = false, window = window) {
                ComponentExamples(DemoComponent.AdaptiveWindow, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        onNodeWithTag("Text_layout_margin").assertTextContains("layout.margin: 16 dp sayfa kenar boşluğu")
        onNodeWithTag("Text_layout_gutter").assertTextContains("layout.gutter: 16 dp sütun arası")

        window = PHONE_ON_ITS_SIDE
        waitForIdle()
        onNodeWithTag("Text_layout_margin").assertTextContains("layout.margin: 24 dp sayfa kenar boşluğu")
        onNodeWithTag("Text_layout_gutter").assertTextContains("layout.gutter: 24 dp sütun arası")

        window = DESKTOP
        waitForIdle()
        onNodeWithTag("Text_layout_margin").assertTextContains("layout.margin: 32 dp sayfa kenar boşluğu")
        onNodeWithTag("Text_layout_gutter").assertTextContains("layout.gutter: 24 dp sütun arası")
    }

    /**
     * Every page of the app pads its sides by the theme's margin, which grows with the class of the window, and the
     * title in its top bar starts where its content does. In a window wider than a page is to be read in, the content
     * stops at the page's width and stays at the title's line.
     */
    @Test
    fun a_page_keeps_the_theme_s_margin_at_its_sides_and_its_title_in_line() = runComposeUiTest {
        var window by mutableStateOf(PHONE)
        setContent {
            PantrixTheme(darkTheme = false, window = window) {
                PantrixPageScaffold(title = "Sayfa", padding = PaddingValues(top = 56.dp)) {
                    Box(Modifier.fillMaxWidth().height(10.dp).testTag("content"))
                }
            }
        }
        for ((next, margin) in listOf(PHONE to 16.dp, TABLET to 24.dp, DESKTOP to 32.dp)) {
            window = next
            waitForIdle()
            val content = onNodeWithTag("content").getUnclippedBoundsInRoot()
            assertEquals(margin, content.left, "the content's start in $next")
            val end = minOf(SURFACE_WIDTH - margin, margin + PantrixLayouts().large.maxContentWidth)
            assertEquals(end, content.right, "the content's end in $next")
            assertEquals(margin, onNodeWithText("Sayfa").getUnclippedBoundsInRoot().left, "the title in $next")
        }
    }

    /** The boxes of the window page stand the theme's gutter apart, which is wider from an Expanded window on. */
    @Test
    fun the_boxes_of_the_window_page_stand_the_gutter_apart() = runComposeUiTest {
        var window by mutableStateOf(TABLET)
        setContent {
            PantrixTheme(darkTheme = false, window = window) {
                ComponentExamples(DemoComponent.AdaptiveWindow, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        assertEquals(16.dp, gapBetween("Card_kpi_0", "Card_kpi_1"))

        window = DESKTOP
        waitForIdle()
        assertEquals(24.dp, gapBetween("Card_kpi_0", "Card_kpi_1"))
    }

    /**
     * The sign-in screen on its page: the selector on its card gives it a window of a size, and the screen is one
     * call whatever is picked, so what was typed is there in every one of them.
     */
    @Test
    fun the_sign_in_page_keeps_what_is_typed_as_its_selector_changes_the_window() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = PHONE) {
                ComponentExamples(DemoComponent.AdaptiveLogin, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        assertEquals(0, count("Text_marketing_title"))
        onNodeWithTag("TextField_sign_in_email").performTextInput("ada@pantrix.io")

        // A tablet held upright: the marketing with its benefits.
        onNodeWithTag(selectorOf("AdaptiveLoginScreen", "medium")).performClick()
        onNodeWithTag(nowOf("AdaptiveLoginScreen")).assertTextContains("Şu an: Medium genişlik · Expanded yükseklik")
        onNodeWithTag("Text_marketing_title").assertExists()
        assertEquals(3, (0..2).sumOf { count("Text_benefit_$it") })
        onNodeWithTag("TextField_sign_in_email").assertTextContains("ada@pantrix.io")

        // A phone on its side: as wide as most are there, and short. The marketing without its benefits.
        onNodeWithTag(selectorOf("AdaptiveLoginScreen", "short")).performClick()
        onNodeWithTag(nowOf("AdaptiveLoginScreen")).assertTextContains("Şu an: Expanded genişlik · Compact yükseklik")
        onNodeWithTag("Text_marketing_title").assertExists()
        assertEquals(0, (0..2).sumOf { count("Text_benefit_$it") })
        onNodeWithTag("TextField_sign_in_email").assertTextContains("ada@pantrix.io")

        onNodeWithTag(selectorOf("AdaptiveLoginScreen", "wide")).performClick()
        assertEquals(3, (0..2).sumOf { count("Text_benefit_$it") })
        onNodeWithTag("TextField_sign_in_email").assertTextContains("ada@pantrix.io")

        onNodeWithTag(selectorOf("AdaptiveLoginScreen", "real")).performClick()
        assertEquals(0, count("Text_marketing_title"))
        onNodeWithTag("TextField_sign_in_email").assertTextContains("ada@pantrix.io")
    }

    /**
     * The frame of the sign-in page is as wide as the window picked: the narrow one is a phone's frame where there is
     * room for far more. Two panes are not squeezed into a narrower room either. In a room a little narrower than the
     * window the frame is laid out as wide as the window, 1280dp, and drawn smaller, whole; in a phone's room it stays
     * as wide as its window and scrolls sideways under the scrollbar of its card.
     */
    @Test
    fun the_frame_of_the_sign_in_page_is_as_wide_as_the_window_picked() = runComposeUiTest {
        var room by mutableStateOf(SURFACE_WIDTH)
        setContent {
            PantrixTheme(darkTheme = false, window = DESKTOP) {
                Box(Modifier.width(room)) {
                    ComponentExamples(DemoComponent.AdaptiveLogin, Modifier.verticalScroll(rememberScrollState()))
                }
            }
        }
        // The card's line of the window's classes starts where its frame does: the card insets both alike.
        val start = onNodeWithTag(nowOf("AdaptiveLoginScreen")).getUnclippedBoundsInRoot().left
        val filling = onNodeWithTag("Button_sign_in").getUnclippedBoundsInRoot()
        assertTrue(filling.left > start + 360.dp, "the form $filling is not in the second half of a wide frame")
        assertTrue(filling.right < SURFACE_WIDTH, "the form $filling is not inside the surface")
        onNodeWithTag(SIGN_IN_SCROLL_BAR).assertDoesNotExist()

        onNodeWithTag(selectorOf("AdaptiveLoginScreen", "narrow")).performClick()
        assertEquals(0, count("Text_marketing_title"))
        val narrow = onNodeWithTag("Button_sign_in").getUnclippedBoundsInRoot()
        assertTrue(narrow.left >= start && narrow.right <= start + 360.dp, "the form $narrow is not in a 360dp frame")
        onNodeWithTag(SIGN_IN_SCROLL_BAR).assertDoesNotExist()

        // A wide window picked in a room of 1024dp: the form is laid out at its full width in the second half of a
        // frame of 1280dp, and what is drawn is 968 / 1280 of that, inside the room and with nothing to scroll.
        onNodeWithTag(selectorOf("AdaptiveLoginScreen", "wide")).performClick()
        onNodeWithTag(nowOf("AdaptiveLoginScreen"))
            .assertTextContains("Şu an: Large genişlik · Medium yükseklik · %76\u00A0ölçek")
        val smaller = onNodeWithTag("Button_sign_in").fetchSemanticsNode()
        val scale = 968f / 1280f
        assertEquals(SIGN_IN_FORM_WIDTH, smaller.size.width, "the form's button as it is laid out")
        assertEquals(SIGN_IN_FORM_WIDTH * scale, smaller.boundsInRoot.width, absoluteTolerance = 1f)
        val laidOutAt = (smaller.boundsInRoot.left - start.value - FRAME_EDGE) / scale
        assertTrue(laidOutAt > 640f, "the form is laid out at $laidOutAt, not in the second half of 1280dp")
        assertTrue(smaller.boundsInRoot.right < SURFACE_WIDTH.value, "the form is drawn outside the room")
        onNodeWithTag(SIGN_IN_SCROLL_BAR).assertDoesNotExist()

        // The same window in a phone's room: the form's half is past the room's end, in a frame of 1280dp.
        room = 402.dp
        waitForIdle()
        onNodeWithTag(nowOf("AdaptiveLoginScreen")).assertTextContains("Şu an: Large genişlik · Medium yükseklik")
        val scrolledTo = onNodeWithTag("Button_sign_in").getUnclippedBoundsInRoot()
        assertTrue(scrolledTo.left > 402.dp, "the form $scrolledTo is squeezed into the room")
        assertTrue(scrolledTo.left > start + 640.dp, "the form $scrolledTo is not in the second half of its frame")
        assertTrue(scrolledTo.right <= start + 1280.dp, "the form $scrolledTo is outside a frame of 1280dp")
        onNodeWithTag(SIGN_IN_SCROLL_BAR).assertExists()
    }

    /**
     * The lesson of the sign-in screen with one field: called from two places it is two fields, and the one the
     * window changes to starts empty; called from one place it keeps what was typed.
     */
    @Test
    fun a_field_called_from_two_places_is_empty_in_the_other_window_and_one_from_one_place_is_not() =
        runComposeUiTest {
            setContent {
                PantrixTheme(darkTheme = false, window = PHONE) {
                    ComponentExamples(DemoComponent.AdaptiveLogin, Modifier.verticalScroll(rememberScrollState()))
                }
            }
            onShown("TextField_two_sites_email").performTextInput("ada@pantrix.io")
            onShown("TextField_one_site_email").performTextInput("ada@pantrix.io")
            onNodeWithTag("TextField_two_sites_email").assertTextContains("ada@pantrix.io")

            onShown(selectorOf("AdaptiveLoginCallSites", "wide")).performClick()
            onNodeWithTag("TextField_two_sites_email").assert(!hasText("ada@pantrix.io", substring = true))
            onNodeWithTag("TextField_one_site_email").assertTextContains("ada@pantrix.io")
        }

    /**
     * The table of the page's second example is in a box of a width picked there: a list, a table and a table with
     * its dates in a window that never changes, a phone's.
     */
    @Test
    fun a_box_of_a_picked_width_is_a_list_then_a_table_then_a_table_with_its_dates() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = PHONE) {
                ComponentExamples(DemoComponent.AdaptiveTable, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        assertEquals(ORDERS.size, ORDERS.sumOf { count("Card_sized_card_${it.id}") })
        assertEquals(0, count("sized_header"))

        onNodeWithTag("SegmentButton_box_width.Segment_700").performScrollTo().performClick()
        assertEquals(1, count("sized_header"))
        assertEquals(0, ORDERS.sumOf { count("Card_sized_card_${it.id}") })
        // The table above it, as wide as the test's surface, has a date column of its own.
        val dateColumns = onAllNodesWithText("Tarih").fetchSemanticsNodes().size

        onNodeWithTag("SegmentButton_box_width.Segment_900").performScrollTo().performClick()
        assertEquals(dateColumns + 1, onAllNodesWithText("Tarih").fetchSemanticsNodes().size)
    }

    /**
     * What the table page says of a box, held as a test: it is classed by the window's bounds or by its own, its
     * height has no end in a page that scrolls, its measures are its own class's, and what is inside asks the window
     * until the box is handed on.
     */
    @Test
    fun the_boxes_of_the_table_page_answer_for_their_own_room() = runComposeUiTest {
        var window by mutableStateOf(PHONE)
        setContent {
            PantrixTheme(darkTheme = false, window = window) {
                ComponentExamples(DemoComponent.AdaptiveTable, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        onNodeWithTag("Text_box_window_breakpoints").assertTextContains("Pencerenin sınırlarıyla: Compact")
        onNodeWithTag("Text_box_own_breakpoints").assertTextContains("Medium 200 dp'de başlarsa: Medium")
        onNodeWithTag("Text_box_free_height").assertTextContains("Yüksekliği verilmeyen kutu: Expanded, isShort: hayır")
        onNodeWithTag("Text_box_fixed_height").assertTextContains("72 dp'lik kutu: Compact, isShort: evet")
        onNodeWithTag("Text_window_height").assertTextContains("Pencere: Medium, isShort: hayır")
        onNodeWithTag("Text_box_gutter").assertTextContains("Kutunun sütun arası: 16 dp")
        onNodeWithTag("Text_window_gutter").assertTextContains("Pencerenin sütun arası: 16 dp")
        onNodeWithTag("Text_asks_window").assertTextContains("Pencereye sorar: dar")
        onNodeWithTag("Text_asks_box").assertTextContains("Kutuya sorar: dar")

        window = PHONE_ON_ITS_SIDE
        waitForIdle()
        onNodeWithTag("Text_box_free_height").assertTextContains("Yüksekliği verilmeyen kutu: Expanded, isShort: hayır")
        onNodeWithTag("Text_window_height").assertTextContains("Pencere: Compact, isShort: evet")

        window = DESKTOP
        waitForIdle()
        onNodeWithTag("Text_box_window_breakpoints").assertTextContains("Pencerenin sınırlarıyla: Compact")
        onNodeWithTag("Text_box_gutter").assertTextContains("Kutunun sütun arası: 16 dp")
        onNodeWithTag("Text_window_gutter").assertTextContains("Pencerenin sütun arası: 24 dp")
        onNodeWithTag("Text_asks_window").assertTextContains("Pencereye sorar: geniş")
        onNodeWithTag("Text_asks_box").assertTextContains("Kutuya sorar: dar")
    }

    /** A part of a screen given a window of its own asks that one, whatever the theme's is. */
    @Test
    fun a_part_given_a_window_of_its_own_asks_that_window() = runComposeUiTest {
        var window by mutableStateOf(PHONE)
        setContent {
            PantrixTheme(darkTheme = false, window = window) {
                ComponentExamples(DemoComponent.AdaptiveVisibility, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        for ((next, itsClass) in listOf(PHONE to "Compact", DESKTOP to "Large")) {
            window = next
            waitForIdle()
            onNodeWithTag("Text_theme_window").assertTextContains("Örneğin gördüğü pencere: $itsClass")
            onNodeWithTag("Text_narrow_part").assertTextContains("360 × 800 dp verilen parça: Compact, dar düzen")
            onNodeWithTag("Text_wide_part").assertTextContains("1280 × 800 dp verilen parça: Large, geniş düzen")
        }

        // A window picked on the example's card is the one the example itself is given: its parts still ask theirs.
        onShown(selectorOf("AdaptiveVisibilityOwnWindow", "narrow")).performClick()
        onNodeWithTag("Text_theme_window").assertTextContains("Örneğin gördüğü pencere: Compact")
        onNodeWithTag("Text_narrow_part").assertTextContains("360 × 800 dp verilen parça: Compact, dar düzen")
        onNodeWithTag("Text_wide_part").assertTextContains("1280 × 800 dp verilen parça: Large, geniş düzen")
    }

    /** The window page classes its window by a product's bounds beside the theme's, and picks a value by its height. */
    @Test
    fun the_window_page_classes_by_other_bounds_and_picks_by_the_height() = runComposeUiTest {
        var window by mutableStateOf(PHONE)
        setContent {
            PantrixTheme(darkTheme = false, window = window) {
                ComponentExamples(DemoComponent.AdaptiveWindow, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        onNodeWithTag("Text_theme_breakpoints").assertTextContains("Temanın sınırlarıyla: Compact")
        onNodeWithTag("Text_own_breakpoints").assertTextContains("Medium 360 dp'de başlarsa: Medium")
        onNodeWithTag("Text_by_height").assertTextContains("byHeight: 56 dp yüksekliğinde bar")

        window = PHONE_ON_ITS_SIDE
        waitForIdle()
        onNodeWithTag("Text_theme_breakpoints").assertTextContains("Temanın sınırlarıyla: Expanded")
        onNodeWithTag("Text_own_breakpoints").assertTextContains("Medium 360 dp'de başlarsa: Expanded")
        onNodeWithTag("Text_by_height").assertTextContains("byHeight: 44 dp yüksekliğinde bar")
    }

    /**
     * Every example of the window page that reads the window has a selector on its card, and each helper answers for
     * the window picked on its card whatever the app's is: here an open book. The four sizes are flat; the two
     * windows that fold are offered only where an example reads the fold, the posture's and the layout's, and the
     * posture's card says the app's own until one of them is picked there. What the page says of its windows is held
     * here.
     */
    @Test
    fun the_window_page_answers_for_the_window_picked_on_each_card() = runComposeUiTest {
        val book = WindowPosture(listOf(foldDownTheMiddle(halfOpened = true, hinge = 0f)))
        setContent {
            PantrixTheme(darkTheme = false, window = PantrixWindow(DpSize(900.dp, 900.dp), book)) {
                ComponentExamples(DemoComponent.AdaptiveWindow, Modifier.verticalScroll(rememberScrollState()))
            }
        }

        val layouts = mutableSetOf<List<String>>()

        fun picked(
            window: String,
            vararg says: Pair<String, String>
        ) {
            DemoComponent.AdaptiveWindow.page.examples
                .filter { it.windowed && it.key != "AdaptiveWindowPosture" && (it.folds || window !in FOLDING) }
                .forEach { example -> onShown(selectorOf(example.key, window)).performClick() }
            says.forEach { (tag, text) -> onNodeWithTag("Text_$tag").assertTextContains(text) }
            // The posture is the device's whatever is picked on the other cards.
            onNodeWithTag("Text_posture").assertTextContains("Duruş: Kitap (yarı açık, kat yeri dikey)")
            onNodeWithTag("Text_by_posture").assertTextContains("byPosture: yan yana iki yarı")
            layouts += listOf("navigation", "panes", "main_action").map { said("Text_$it") }
        }
        assertEquals(1, count(selectorOf("AdaptiveWindowPosture", "book")))
        assertEquals(1, count(selectorOf("AdaptiveWindowLayoutChoice", "tabletop")))
        assertEquals(0, count(selectorOf("AdaptiveWindowClasses", "book")))

        picked(
            "narrow",
            "width_class" to "Genişlik sınıfı: Compact",
            "height_class" to "Yükseklik sınıfı: Medium",
            "is_narrow" to "isNarrow: evet",
            "is_short" to "isShort: hayır",
            "by_height" to "byHeight: 56 dp yüksekliğinde bar",
            "responsive" to "responsive: 1 sütunlu form",
            "layout_margin" to "layout.margin: 16 dp sayfa kenar boşluğu",
            "layout_gutter" to "layout.gutter: 16 dp sütun arası",
            "layout_columns" to "layout.columns: 4 sütunluk ızgara",
            "layout_max_content_width" to "layout.maxContentWidth: sınırsız",
            "grid_columns" to "Compact: 4 sütun, aralarında 16 dp",
            "span_article_width" to "4 sütun · 360 dp",
            "span_links_width" to "4 sütun · 360 dp",
            "content_width" to "Compact: en fazla sınırsız",
            "at_least_1000" to "rememberWindowIsAtLeast(1000.dp): hayır, iki sütun",
            "size" to "Boyut: 360 × 800 dp",
            "navigation" to "Gezinme: Altta sekme bar'ı",
            "panes" to "Paneller: Tek panel; detay üstüne açılır",
            "main_action" to "Ana eylem: Altta sabit bar",
            "theme_breakpoints" to "Temanın sınırlarıyla: Compact",
            "own_breakpoints" to "Medium 360 dp'de başlarsa: Medium"
        )
        // Two boxes to a row, the third under the first; the article and its links one above the other.
        assertEquals(16.dp, gapBetween("Card_kpi_0", "Card_kpi_1"))
        assertTrue(topOf("Card_span_links") > topOf("Card_span_article"), "the links are not under the article")
        assertTrue(topOf("Card_kpi_2") > topOf("Card_kpi_0"), "the third box is not under the first")

        picked(
            "medium",
            "width_class" to "Genişlik sınıfı: Medium",
            "height_class" to "Yükseklik sınıfı: Expanded",
            "is_narrow" to "isNarrow: hayır",
            "is_short" to "isShort: hayır",
            "by_height" to "byHeight: 56 dp yüksekliğinde bar",
            "responsive" to "responsive: 2 sütunlu form",
            "layout_margin" to "layout.margin: 24 dp sayfa kenar boşluğu",
            "layout_gutter" to "layout.gutter: 16 dp sütun arası",
            "layout_columns" to "layout.columns: 8 sütunluk ızgara",
            "layout_max_content_width" to "layout.maxContentWidth: sınırsız",
            "grid_columns" to "Medium: 8 sütun, aralarında 16 dp",
            "span_article_width" to "5 sütun · 474 dp",
            "span_links_width" to "3 sütun · 278 dp",
            "content_width" to "Medium: en fazla sınırsız",
            "at_least_1000" to "rememberWindowIsAtLeast(1000.dp): hayır, iki sütun",
            "size" to "Boyut: 768 × 1024 dp",
            "navigation" to "Gezinme: Yanda etiketli ray",
            "panes" to "Paneller: Tek, geniş panel",
            "main_action" to "Ana eylem: Başlıktaki düğme",
            "theme_breakpoints" to "Temanın sınırlarıyla: Medium",
            "own_breakpoints" to "Medium 360 dp'de başlarsa: Medium"
        )
        // The four boxes in one row from Medium on, the gutter of a Medium window apart; the article beside its links.
        assertEquals(16.dp, gapBetween("Card_kpi_0", "Card_kpi_1"))
        assertEquals(topOf("Card_kpi_0"), topOf("Card_kpi_3"))
        assertEquals(topOf("Card_span_article"), topOf("Card_span_links"))

        picked(
            "short",
            "width_class" to "Genişlik sınıfı: Expanded",
            "height_class" to "Yükseklik sınıfı: Compact",
            "is_narrow" to "isNarrow: hayır",
            "is_short" to "isShort: evet",
            "by_height" to "byHeight: 44 dp yüksekliğinde bar",
            "responsive" to "responsive: 2 sütunlu form",
            "layout_margin" to "layout.margin: 24 dp sayfa kenar boşluğu",
            "layout_gutter" to "layout.gutter: 24 dp sütun arası",
            "layout_columns" to "layout.columns: 12 sütunluk ızgara",
            "layout_max_content_width" to "layout.maxContentWidth: sınırsız",
            "grid_columns" to "Expanded: 12 sütun, aralarında 24 dp",
            "span_article_width" to "8 sütun · 579 dp",
            "span_links_width" to "4 sütun · 277 dp",
            "content_width" to "Expanded: en fazla sınırsız",
            "at_least_1000" to "rememberWindowIsAtLeast(1000.dp): hayır, iki sütun",
            "size" to "Boyut: 880 × 400 dp",
            "navigation" to "Gezinme: Yanda ray, beş öğeyle (kısa pencere)",
            "panes" to "Paneller: Liste (340 dp) ve detay yan yana",
            "main_action" to "Ana eylem: Başlıktaki düğme",
            "theme_breakpoints" to "Temanın sınırlarıyla: Expanded",
            "own_breakpoints" to "Medium 360 dp'de başlarsa: Expanded"
        )

        picked(
            "wide",
            "width_class" to "Genişlik sınıfı: Large",
            "is_narrow" to "isNarrow: hayır",
            "is_short" to "isShort: hayır",
            "by_height" to "byHeight: 56 dp yüksekliğinde bar",
            "responsive" to "responsive: 3 sütunlu form",
            "layout_margin" to "layout.margin: 32 dp sayfa kenar boşluğu",
            "layout_gutter" to "layout.gutter: 24 dp sütun arası",
            "layout_columns" to "layout.columns: 12 sütunluk ızgara",
            "layout_max_content_width" to "layout.maxContentWidth: 1040 dp",
            "grid_columns" to "Large: 12 sütun, aralarında 24 dp",
            "span_article_width" to "8 sütun · 845 dp",
            "span_links_width" to "4 sütun · 411 dp",
            "content_width" to "Large: en fazla 1040 dp",
            "at_least_1000" to "rememberWindowIsAtLeast(1000.dp): evet, üç sütun",
            "size" to "Boyut: 1280 × 800 dp",
            "navigation" to "Gezinme: Sidebar ve üst bar",
            "panes" to "Paneller: Çok sütunlu pano",
            "theme_breakpoints" to "Temanın sınırlarıyla: Large",
            "own_breakpoints" to "Medium 360 dp'de başlarsa: Large"
        )
        // The four boxes in one row. The window is drawn smaller on this card, and the gap is the one it is laid out
        // with.
        onNodeWithTag(nowOf("AdaptiveWindowColumns")).assertTextContains("ölçek", substring = true)
        assertEquals(24.dp, gapBetween("Card_kpi_0", "Card_kpi_1"))
        assertEquals(topOf("Card_kpi_0"), topOf("Card_kpi_3"))
        assertEquals(4, layouts.size, "a layout of its own in each of the four windows: $layouts")

        // Back in the app's own window the panes part at the hinge again.
        picked("real", "panes" to "Paneller: İki panel, kat yerinden bölünmüş")

        // A window that folds, on the cards that read the fold.
        onShown(selectorOf("AdaptiveWindowLayoutChoice", "tabletop")).performClick()
        onNodeWithTag("Text_navigation").assertTextContains("Gezinme: Alt yarıda sekme bar'ı")
        onNodeWithTag("Text_panes").assertTextContains("Paneller: Üst yarı bakılacaklar, alt yarı kontroller")
        onShown(selectorOf("AdaptiveWindowPosture", "tabletop")).performClick()
        onNodeWithTag("Text_posture").assertTextContains("Duruş: Masa (yarı açık, kat yeri yatay)")
        onNodeWithTag("Text_by_posture").assertTextContains("byPosture: alt alta iki yarı")
        onShown(selectorOf("AdaptiveWindowPosture", "narrow")).performClick()
        onNodeWithTag("Text_posture").assertTextContains("Duruş: Düz")
        onNodeWithTag("Text_by_posture").assertTextContains("byPosture: tek parça")
        onShown(selectorOf("AdaptiveWindowPosture", "book")).performClick()
        onNodeWithTag("Text_posture").assertTextContains("Duruş: Kitap (yarı açık, kat yeri dikey)")
    }

    /**
     * The two-pane page counts the panes of the window picked on a card: two in the app's wide window and in the book
     * window, one in a narrow one, a tablet held upright and a phone on a table, whose fold lies across. In the book
     * window a toolbar finds the fold where it is in the bar, a line down the window's middle, as a foldable's hinge
     * is; on the table the fold lies across, below the bar. A frame of its own is a narrow window held like a book.
     */
    @Test
    fun the_two_pane_page_counts_the_panes_and_finds_the_fold_of_the_window_picked() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = PantrixWindow(DpSize(1200.dp, 900.dp))) {
                ComponentExamples(DemoComponent.AdaptiveTwoPane, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        val counts = listOf("real", "narrow", "medium", "book", "tabletop").map { window ->
            onShown(selectorOf("AdaptiveTwoPaneCount", window)).performClick()
            said("Text_pane_count")
        }
        assertEquals(
            listOf("paneCount(): 2", "paneCount(): 1", "paneCount(): 1", "paneCount(): 2", "paneCount(): 1"),
            counts
        )

        onNodeWithTag("Text_fold_in_node").assertTextContains("Bu çubuğu kesen bir kat yeri yok")
        onShown(selectorOf("AdaptiveTwoPaneFoldsInNode", "book")).performClick()
        onNodeWithTag("Text_fold_in_node").assertTextContains("Kat yeri çubuğun 421 dp'sinde, Vertical")
        onShown(selectorOf("AdaptiveTwoPaneFoldsInNode", "tabletop")).performClick()
        onNodeWithTag("Text_fold_in_node").assertTextContains("Bu çubuğu kesen bir kat yeri yok")

        onNodeWithTag("Text_framed_window").assertTextContains("Compact genişlik · paneCount(): 2 · isBook: evet")
    }

    /**
     * The list-detail page counts its panes by the room of the window picked on a card: one in a narrow window and on
     * a table, whose fold lies across; two in a phone on its side and in the book window, where the list and the detail
     * meet at the fold and are as wide as each other. In one pane a message opened takes the list's place, and its back
     * button brings the list back.
     */
    @Test
    fun the_list_detail_page_counts_its_panes_by_the_window_picked() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = PantrixWindow(DpSize(1200.dp, 900.dp))) {
                ComponentExamples(DemoComponent.AdaptiveListDetail, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        val told = listOf("narrow", "short", "book", "tabletop").map { window ->
            onShown(selectorOf("AdaptiveListDetailFold", window)).performClick()
            said("Text_notes_told_detail")
        }
        assertEquals(
            listOf(1, 2, 2, 1).map { panes ->
                "paneCount: $panes · isSinglePane: ${if (panes == 1) "evet" else "hayır"}"
            },
            told
        )
        onShown(selectorOf("AdaptiveListDetailFold", "book")).performClick()
        val list = said("Text_notes_list_size").substringAfter(": ").substringBefore(" ×")
        val detail = said("Text_notes_detail_size").substringAfter(": ").substringBefore(" ×")
        assertEquals(list, detail, "the two pages of the book, one on each side of the fold")

        onShown(selectorOf("AdaptiveListDetailInbox", "narrow")).performClick()
        assertEquals(0, count("Text_mail_body"))
        // The row takes the texts in it into its own node: it is found by them.
        onNodeWithText("Sürüm notları").performClick()
        assertEquals("1.4 sürümünün notlarını ekledim. Eksik gördüğün bir şey olursa yaz.", said("Text_mail_body"))
        onShown("IconButton_mail_back").performClick()
        assertEquals(0, count("IconButton_mail_back"))
        assertEquals(0, count("Text_mail_body"))
    }

    /**
     * The examples of the table page that also read the window have a selector on their card: what asks the window
     * answers for the one picked, and what asks its own box answers as it did. An example that asks its box alone has
     * no window to be given, and no selector.
     */
    @Test
    fun the_table_page_answers_for_the_window_picked_where_it_asks_the_window() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, window = PHONE) {
                ComponentExamples(DemoComponent.AdaptiveTable, Modifier.verticalScroll(rememberScrollState()))
            }
        }
        // The same table as wide as a narrow window, then as a wide one. In its 280dp box it is a list in both.
        onShown(selectorOf("AdaptiveTableOwnRoom", "narrow")).performClick()
        assertEquals(0, count("page_header"))
        assertEquals(ORDERS.size, ORDERS.sumOf { count("Card_page_card_${it.id}") })
        assertEquals(ORDERS.size, ORDERS.sumOf { count("Card_box_card_${it.id}") })
        onShown(selectorOf("AdaptiveTableOwnRoom", "wide")).performClick()
        assertEquals(1, count("page_header"))
        assertEquals(0, count("box_header"))
        assertEquals(ORDERS.size, ORDERS.sumOf { count("Card_box_card_${it.id}") })

        onShown(selectorOf("AdaptiveTableHeight", "short")).performClick()
        onNodeWithTag("Text_window_height").assertTextContains("Pencere: Compact, isShort: evet")
        onNodeWithTag("Text_box_free_height").assertTextContains("Yüksekliği verilmeyen kutu: Expanded, isShort: hayır")
        onNodeWithTag("Text_box_fixed_height").assertTextContains("72 dp'lik kutu: Compact, isShort: evet")

        onShown(selectorOf("AdaptiveTableLayoutOfTheBox", "wide")).performClick()
        onNodeWithTag("Text_box_gutter").assertTextContains("Kutunun sütun arası: 16 dp")
        onNodeWithTag("Text_window_gutter").assertTextContains("Pencerenin sütun arası: 24 dp")

        onShown(selectorOf("AdaptiveTableBoxAsWindow", "wide")).performClick()
        onNodeWithTag("Text_asks_window").assertTextContains("Pencereye sorar: geniş")
        onNodeWithTag("Text_asks_box").assertTextContains("Kutuya sorar: dar")

        for (example in listOf("AdaptiveTableBoxWidths", "AdaptiveTableBreakpoints", "AdaptiveTableContentPlacement")) {
            assertEquals(1, count("Card_${cardKey(example)}"))
            assertEquals(0, count(selectorOf(example, "real")))
        }
    }

    /** Which of the parts shown by the window are there. */
    private fun ComposeUiTest.shownByWindow(): Set<String> =
        setOf("narrow_only", "not_narrow", "from_expanded", "medium_to_expanded", "short_only")
            .filterTo(mutableSetOf()) { count("Text_$it") == 1 }

    /** Which of the parts shown by the Android version are there. */
    private fun ComposeUiTest.shownByVersion(): Set<String> =
        setOf("from_android_13", "before_android_13").filterTo(mutableSetOf()) { count("Text_$it") == 1 }

    /** Which of the parts shown by a keyboard are there. */
    private fun ComposeUiTest.shownByInput(): Set<String> =
        setOf("touch_only", "keyboard_only").filterTo(mutableSetOf()) { count("Text_$it") == 1 }

    /**
     * The room between the end of one node and the start of the next beside it, as the two are laid out: a window
     * drawn smaller on its card draws the room smaller too, and the layout's own distance is what an example says.
     */
    private fun ComposeUiTest.gapBetween(
        first: String,
        second: String
    ): Dp {
        val start = onNodeWithTag(first, useUnmergedTree = true).fetchSemanticsNode()
        val end = onNodeWithTag(second, useUnmergedTree = true).fetchSemanticsNode()
        val from = start.layoutInfo.coordinates.localPositionOf(end.layoutInfo.coordinates, Offset.Zero)
        return with(density) { (from.x.roundToInt() - start.size.width).toDp() }
    }

    /** What the node tagged [tag] says. */
    private fun ComposeUiTest.said(tag: String): String =
        onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.Text].single().text

    /** Where the node tagged [tag] begins, from the top of the test's surface. */
    private fun ComposeUiTest.topOf(tag: String): Dp =
        onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot().top

    private fun ComposeUiTest.count(tag: String): Int =
        onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size

    /**
     * The node tagged [tag], with the page scrolled until it is in view. `performScrollTo` asks the nearest scroller
     * alone. For what stands in an example that reads the window, that is the frame its card draws it in, which
     * scrolls sideways: the page would stay where it is, and a click on what lies below its end would land on nothing.
     * The window selector of a card too narrow for five equal buttons stands in such a frame of its own.
     */
    private fun ComposeUiTest.onShown(tag: String): SemanticsNodeInteraction {
        val node = onNodeWithTag(tag).fetchSemanticsNode()
        val page = generateSequence(node.parent) { it.parent }
            .first { SemanticsProperties.VerticalScrollAxisRange in it.config }
        val viewport = page.boundsInRoot
        val top = node.positionInRoot.y
        val bottom = top + node.size.height
        // The least that brings the node inside, as `performScrollTo` has it.
        val down = if (top < viewport.top) top - viewport.top else (bottom - viewport.bottom).coerceAtLeast(0f)
        if (down != 0f) runOnIdle { page.config[SemanticsActions.ScrollBy].action?.invoke(0f, down) }
        return onNodeWithTag(tag)
    }

    /**
     * The tag of a segment of the window selector on the card of [example], which the card names after the example's
     * composable: [window] is `real`, `narrow`, `medium`, `short` or `wide`.
     */
    private fun selectorOf(
        example: String,
        window: String
    ): String = "SegmentButton_${cardKey("win_$example")}.Segment_$window"

    /** The tag of the line on the card of [example] that says the classes of the window the example is given. */
    private fun nowOf(example: String): String = "AutoText_${cardKey("now_$example")}"

    /** A key of a part of an example's card as the library keeps it in a tag: in lower case and cut short. */
    private fun cardKey(key: String): String = key.lowercase().take(TAG_KEY_LENGTH)

    private fun assertClose(
        expected: Dp,
        actual: Dp
    ) {
        assertTrue((expected - actual).value in -1f..1f, "expected $expected, was $actual")
    }
}

/**
 * A screen that is taken down with its state saved and built again, as Android does with an activity on a turn or a
 * fold: what `remember` holds is gone, what `rememberSaveable` holds comes back.
 *
 * Compose's own `StateRestorationTester` is not implemented off Android, so the registry is the test's own.
 */
@OptIn(ExperimentalTestApi::class)
private class SavedScreen {
    private var registry by mutableStateOf(SaveableStateRegistry(restoredValues = null, canBeSaved = { true }))
    private var shown by mutableStateOf(true)

    @Composable
    fun Content(content: @Composable () -> Unit) {
        CompositionLocalProvider(LocalSaveableStateRegistry provides registry) {
            if (shown) content()
        }
    }

    /** Saves, takes the content down, runs [between] (a new window, say) and builds the content from what was saved. */
    fun buildAgain(
        test: ComposeUiTest,
        between: () -> Unit = {}
    ) {
        val saved = test.runOnIdle { registry.performSave() }
        shown = false
        test.waitForIdle()
        registry = SaveableStateRegistry(restoredValues = saved, canBeSaved = { true })
        between()
        shown = true
        test.waitForIdle()
    }
}

/** The test's own window, which the screen fills: Compose's test surface. */
private val SURFACE_WIDTH = 1024.dp

/** How many characters of a key the library keeps in a tag. */
private const val TAG_KEY_LENGTH = 32

/** The scrollbar of the frame the sign-in screen's card draws it in: there while the frame scrolls in its room. */
private const val SIGN_IN_SCROLL_BAR = "ScrollBar_win_adaptiveloginscreen"

/** The sign-in form's button from Medium on, in pixels: the form's 360dp less its padding of 24dp at each side. */
private const val SIGN_IN_FORM_WIDTH = 312

/** The room between the edge of a fixed window's frame and the example in it, in pixels: the theme's `md` spacing. */
private const val FRAME_EDGE = 12

private val PHONE = PantrixWindow(DpSize(402.dp, 874.dp))
private val PHONE_ON_ITS_SIDE = PantrixWindow(DpSize(874.dp, 402.dp))
private val TABLET = PantrixWindow(DpSize(820.dp, 1180.dp))
private val DESKTOP = PantrixWindow(DpSize(1280.dp, 800.dp))

/** The tags of the picker's two windows that fold. */
private val FOLDING = setOf("book", "tabletop")

/**
 * A fold from the top of a window to its bottom, down the middle of one 900 wide: a line in one screen that folds, or
 * a hinge [hinge] pixels wide between two screens, which hides its strip and divides the window at any angle.
 */
private fun foldDownTheMiddle(
    halfOpened: Boolean,
    hinge: Float
): WindowFold = WindowFold(
    bounds = Rect(left = 450f, top = 0f, right = 450f + hinge, bottom = 900f),
    orientation = FoldOrientation.Vertical,
    isHalfOpened = halfOpened,
    isSeparating = halfOpened || hinge > 0f,
    isOccluding = hinge > 0f
)
