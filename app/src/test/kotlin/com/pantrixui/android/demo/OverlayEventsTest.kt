package com.pantrixui.android.demo

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.ComponentExamples
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.pressBesideThePopup
import com.pantrixui.android.testing.pressOutsideThePopup
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The pages "Menu", "Popover", "Tooltip", "Select" and "MultiSelect": an example tells its card what came of it, and
 * the "Son olay" line of the card says the last thing it was told. A layer never closes itself, so what closes one
 * here is the example's own code, and the line is how each way of closing is seen. Every test reads the line: it
 * fails when an example stops telling, or tells something else.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class OverlayEventsTest {
    // Menu.

    @Test
    fun a_row_that_is_chosen_closes_its_menu_and_the_line_says_which_row() = runComposeUiTest {
        setContent { Page(DemoComponent.Menu) }
        assertEquals("Son olay: henüz yok", result(of = "MenuRowActions"))
        onNodeWithTag("Menu_row_actions").assertDoesNotExist()

        onNodeWithTag("IconButton_open_row_actions").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Menu_row_actions").assertExists()
        onNodeWithTag("Menu_row_actions.MenuItem_rename").performClick()
        waitForIdle()
        onNodeWithTag("Menu_row_actions").assertDoesNotExist()
        assertEquals("Son olay: Yeniden adlandır seçildi", result(of = "MenuRowActions"))
    }

    @Test
    fun a_press_outside_a_menu_closes_it_and_the_line_says_so() = runComposeUiTest {
        setContent { Page(DemoComponent.Menu) }
        onNodeWithTag("IconButton_open_row_actions").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Menu_row_actions").assertExists()
        pressOutside()
        waitForIdle()
        onNodeWithTag("Menu_row_actions").assertDoesNotExist()
        assertEquals("Son olay: Dosya eylemleri kapatıldı", result(of = "MenuRowActions"))

        // The menu that is placed by a side and an alignment has no name on its page: it is the menu.
        onNodeWithTag("Button_open_placed_menu").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Menu_placed_menu").assertExists()
        pressOutside()
        waitForIdle()
        onNodeWithTag("Menu_placed_menu").assertDoesNotExist()
        assertEquals("Son olay: Menü kapatıldı", result(of = "MenuSideAndAlignment"))
    }

    /** Two menus in one example: each says that it closed, and a row that is chosen has the last word. */
    @Test
    fun each_menu_of_the_two_widths_says_that_it_closed() = runComposeUiTest {
        setContent { Page(DemoComponent.Menu) }
        onNodeWithTag("Button_open_narrow").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Menu_narrow").assertExists()
        pressOutside()
        waitForIdle()
        onNodeWithTag("Menu_narrow").assertDoesNotExist()
        assertEquals("Son olay: Kısa menüsü kapatıldı", result(of = "MenuWidths"))

        onNodeWithTag("Button_open_wide").performClick()
        untilShown()
        onNodeWithTag("Menu_wide.MenuItem_copy").performClick()
        waitForIdle()
        onNodeWithTag("Menu_wide").assertDoesNotExist()
        assertEquals("Son olay: Kopyala seçildi", result(of = "MenuWidths"))

        onNodeWithTag("Button_open_wide").performClick()
        untilShown()
        onNodeWithTag("Menu_wide").assertExists()
        pressOutside()
        waitForIdle()
        onNodeWithTag("Menu_wide").assertDoesNotExist()
        assertEquals("Son olay: Uzun menüsü kapatıldı", result(of = "MenuWidths"))
    }

    /**
     * A menu in a dialog: a press beside the menu closes the menu alone, and the dialog says that it closed whether
     * its action closed it or a press on the scrim did.
     */
    @Test
    fun the_menu_in_the_dialog_and_the_dialog_each_say_that_they_closed() = runComposeUiTest {
        setContent { Page(DemoComponent.Menu) }
        onNodeWithTag("Button_open_file_dialog").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Button_open_share").performClick()
        untilShown()
        onNodeWithTag("Menu_share").assertExists()
        pressBesideThePopup("Dialog_file_dialog", at = Offset(4f, 4f))
        onNodeWithTag("Menu_share").assertDoesNotExist()
        onNodeWithTag("Dialog_file_dialog").assertExists()
        assertEquals("Son olay: Paylaş menüsü kapatıldı", result(of = "MenuInADialog"))

        onNodeWithTag("Button_close_file_dialog").performClick()
        waitForIdle()
        onNodeWithTag("Dialog_file_dialog").assertDoesNotExist()
        assertEquals("Son olay: Dosya ayrıntıları kapatıldı", result(of = "MenuInADialog"))

        // Another event in between, so that the line is seen to change when the scrim closes the dialog.
        onNodeWithTag("Button_open_file_dialog").performClick()
        untilShown()
        onNodeWithTag("Button_open_share").performClick()
        untilShown()
        onNodeWithTag("Menu_share.MenuItem_copy_link").performClick()
        waitForIdle()
        assertEquals("Son olay: Bağlantıyı kopyala seçildi", result(of = "MenuInADialog"))
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        waitForIdle()
        onNodeWithTag("Dialog_file_dialog").assertDoesNotExist()
        assertEquals("Son olay: Dosya ayrıntıları kapatıldı", result(of = "MenuInADialog"))
    }

    // Popover.

    @Test
    fun the_link_in_the_delivery_popover_closes_it_and_says_what_it_opened() = runComposeUiTest {
        setContent { Page(DemoComponent.Popover) }
        assertEquals("Son olay: henüz yok", result(of = "PopoverDetails"))
        onNodeWithTag("Popover_delivery").assertDoesNotExist()

        onNodeWithTag("IconButton_open_delivery").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Popover_delivery").assertExists()
        onNodeWithTag("Link_track").performClick()
        waitForIdle()
        onNodeWithTag("Popover_delivery").assertDoesNotExist()
        assertEquals("Son olay: Kargo izleme açıldı", result(of = "PopoverDetails"))
    }

    @Test
    fun a_press_outside_a_popover_closes_it_and_the_line_says_so() = runComposeUiTest {
        setContent { Page(DemoComponent.Popover) }
        onNodeWithTag("IconButton_open_delivery").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Popover_delivery").assertExists()
        pressOutside()
        waitForIdle()
        onNodeWithTag("Popover_delivery").assertDoesNotExist()
        assertEquals("Son olay: Teslimat popover'ı kapatıldı", result(of = "PopoverDetails"))
    }

    /** The confirmation has three ways out, and says which was taken. */
    @Test
    fun the_confirmation_says_whether_it_was_confirmed_cancelled_or_closed() = runComposeUiTest {
        setContent { Page(DemoComponent.Popover) }
        onNodeWithTag("Button_open_confirm").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Button_confirm_delete").performClick()
        waitForIdle()
        onNodeWithTag("Popover_delete_file").assertDoesNotExist()
        assertEquals("Son olay: Dosya silindi", result(of = "PopoverConfirm"))

        onNodeWithTag("Button_open_confirm").performClick()
        untilShown()
        onNodeWithTag("Button_cancel_delete").performClick()
        waitForIdle()
        onNodeWithTag("Popover_delete_file").assertDoesNotExist()
        assertEquals("Son olay: Silmekten vazgeçildi", result(of = "PopoverConfirm"))

        onNodeWithTag("Button_open_confirm").performClick()
        untilShown()
        onNodeWithTag("Popover_delete_file").assertExists()
        pressOutside()
        waitForIdle()
        onNodeWithTag("Popover_delete_file").assertDoesNotExist()
        assertEquals("Son olay: Silme onayı kapatıldı", result(of = "PopoverConfirm"))
    }

    /** The one that cannot be dismissed stays through a press outside it and tells nothing, and goes with a choice. */
    @Test
    fun the_required_choice_stays_until_a_choice_is_made() = runComposeUiTest {
        setContent { Page(DemoComponent.Popover) }
        onNodeWithTag("Button_open_cookies").performScrollTo().performClick()
        untilShown()
        pressOutside()
        waitForIdle()
        onNodeWithTag("Popover_cookies").assertExists()
        assertEquals("Son olay: henüz yok", result(of = "PopoverRequiredChoice"))

        onNodeWithTag("Button_cookies_all").performClick()
        waitForIdle()
        onNodeWithTag("Popover_cookies").assertDoesNotExist()
        assertEquals("Son olay: Çerezlere izin verildi", result(of = "PopoverRequiredChoice"))
    }

    // Tooltip.

    /** A tooltip takes no press from its control: the button is pressed, and is called what its tooltip calls it. */
    @Test
    fun a_button_with_a_tooltip_takes_its_press_and_the_line_says_which_button() = runComposeUiTest {
        setContent { Page(DemoComponent.Tooltip) }
        assertEquals("Son olay: henüz yok", result(of = "TooltipToolbar"))
        onNodeWithTag("IconButton_refresh").performScrollTo().performClick()
        assertEquals("Son olay: Yenile düğmesine basıldı", result(of = "TooltipToolbar"))
        onNodeWithTag("IconButton_zoom_out").performClick()
        assertEquals("Son olay: Uzaklaştır düğmesine basıldı", result(of = "TooltipToolbar"))

        onNodeWithTag("IconButton_own").performScrollTo().performClick()
        assertEquals("Son olay: Pro özelliği düğmesine basıldı", result(of = "TooltipOwnColors"))
    }

    @Test
    fun the_popover_of_a_button_with_a_tooltip_says_that_it_closed() = runComposeUiTest {
        setContent { Page(DemoComponent.Tooltip) }
        onNodeWithTag("IconButton_more").performScrollTo().performClick()
        onNodeWithTag("Popover_more").assertExists()
        pressOutside()
        waitForIdle()
        onNodeWithTag("Popover_more").assertDoesNotExist()
        assertEquals("Son olay: Diğer popover'ı kapatıldı", result(of = "TooltipOnAPopoversButton"))
    }

    /** The dialog says that it closed whether its action closed it or a press on the scrim did. */
    @Test
    fun the_buttons_in_the_dialog_take_their_presses_and_the_dialog_says_that_it_closed() = runComposeUiTest {
        setContent { Page(DemoComponent.Tooltip) }
        onNodeWithTag("Button_file_details").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("IconButton_file_move").performClick()
        assertEquals("Son olay: Klasöre taşı düğmesine basıldı", result(of = "TooltipInADialog"))

        onNodeWithTag("Button_close_details").performClick()
        waitForIdle()
        onNodeWithTag("Dialog_file_details").assertDoesNotExist()
        assertEquals("Son olay: Dosya ayrıntıları kapatıldı", result(of = "TooltipInADialog"))

        // Another event in between, so that the line is seen to change when the scrim closes the dialog.
        onNodeWithTag("Button_file_details").performClick()
        untilShown()
        onNodeWithTag("IconButton_file_favourite").performClick()
        assertEquals("Son olay: Sık kullanılanlara ekle düğmesine basıldı", result(of = "TooltipInADialog"))
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        waitForIdle()
        onNodeWithTag("Dialog_file_details").assertDoesNotExist()
        assertEquals("Son olay: Dosya ayrıntıları kapatıldı", result(of = "TooltipInADialog"))
    }

    /**
     * The room that narrows: a popover that is closed says so, in the narrow branch and in the wide one, and the room
     * says that it changed three seconds after its button was pressed.
     */
    @Test
    fun the_room_says_that_it_changed_and_its_popover_that_it_closed() = runComposeUiTest {
        setContent { Page(DemoComponent.Tooltip) }
        onNodeWithTag("IconButton_room_info").performScrollTo().performClick()
        onNodeWithTag("Popover_room_info").assertExists()
        pressOutside()
        waitForIdle()
        onNodeWithTag("Popover_room_info").assertDoesNotExist()
        assertEquals("Son olay: Bilgi popover'ı kapatıldı", result(of = "TooltipRoomThatNarrows"))

        onNodeWithTag("Button_room").performClick()
        mainClock.advanceTimeBy(ROOM_CHANGES_AFTER_MILLIS)
        waitForIdle()
        assertEquals("Son olay: Yer genişledi", result(of = "TooltipRoomThatNarrows"))

        onNodeWithTag("Button_room_info").performClick()
        onNodeWithTag("Popover_room_info").assertExists()
        pressOutside()
        waitForIdle()
        onNodeWithTag("Popover_room_info").assertDoesNotExist()
        assertEquals("Son olay: Bilgi popover'ı kapatıldı", result(of = "TooltipRoomThatNarrows"))
    }

    // Select.

    @Test
    fun an_option_that_is_chosen_closes_the_list_and_the_line_says_which_option() = runComposeUiTest {
        setContent { Page(DemoComponent.Select) }
        assertEquals("Son olay: henüz yok", result(of = "SelectOneChoice"))
        onNodeWithTag("Select_country").performScrollTo().performClick()
        onNodeWithTag("SelectList_country").assertExists()
        onNodeWithTag("Select_country.SelectOption_de").performClick()
        waitForIdle()
        onNodeWithTag("SelectList_country").assertDoesNotExist()
        assertEquals("Son olay: Ülke seçildi: Almanya", result(of = "SelectOneChoice"))
    }

    /** The dialog says that it closed whether its action closed it or a press on the scrim did. */
    @Test
    fun the_address_dialog_says_that_it_closed_by_its_action_and_by_the_scrim() = runComposeUiTest {
        setContent { Page(DemoComponent.Select) }
        onNodeWithTag("Button_open_address_dialog").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Button_close_address_dialog").performClick()
        waitForIdle()
        onNodeWithTag("Dialog_address_dialog").assertDoesNotExist()
        assertEquals("Son olay: Adres penceresi kapatıldı", result(of = "SelectInADialog"))

        // Another event in between, so that the line is seen to change when the scrim closes the dialog.
        onNodeWithTag("Button_open_address_dialog").performClick()
        untilShown()
        onNodeWithTag("Select_delivery_country").performClick()
        onNodeWithTag("Select_delivery_country.SelectOption_jp").performClick()
        waitForIdle()
        assertEquals("Son olay: Teslimat ülkesi: Japonya", result(of = "SelectInADialog"))
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        waitForIdle()
        onNodeWithTag("Dialog_address_dialog").assertDoesNotExist()
        assertEquals("Son olay: Adres penceresi kapatıldı", result(of = "SelectInADialog"))
    }

    /** The switcher built with a popover: a row closes its panel and says what was chosen, a press outside says so. */
    @Test
    fun the_workspace_panel_says_what_was_chosen_in_it_and_that_it_closed() = runComposeUiTest {
        setContent { Page(DemoComponent.Select) }
        onNodeWithTag("workspace_trigger").performScrollTo().performClick()
        onNodeWithTag("Popover_workspace").assertExists()
        onNodeWithTag("workspace_pantrix_labs").performClick()
        waitForIdle()
        onNodeWithTag("Popover_workspace").assertDoesNotExist()
        assertEquals("Son olay: Çalışma alanı: Pantrix Labs", result(of = "SelectWorkspaceSwitcher"))

        onNodeWithTag("workspace_trigger").performClick()
        onNodeWithTag("Popover_workspace").assertExists()
        pressOutside()
        waitForIdle()
        onNodeWithTag("Popover_workspace").assertDoesNotExist()
        assertEquals("Son olay: Çalışma alanı paneli kapatıldı", result(of = "SelectWorkspaceSwitcher"))
    }

    /**
     * A popover is still drawn while it leaves, so the switcher empties its search as the panel is opened and not as
     * it closes: on the way out the search is as it was typed and the rows are the ones it left, and the next panel
     * starts empty.
     */
    @Test
    fun the_search_stays_as_typed_while_the_workspace_panel_leaves_and_the_next_starts_empty() = runComposeUiTest {
        setContent { Page(DemoComponent.Select, motion = SLOW) }
        onNodeWithTag("workspace_trigger").performScrollTo().performClick()
        waitForIdle()
        onNodeWithTag("TextField_workspace_search").performTextInput("labs")
        waitForIdle()
        onNodeWithTag("workspace_pantrix_labs").assertExists()
        onNodeWithTag("workspace_rorty_live").assertDoesNotExist()

        mainClock.autoAdvance = false
        onNodeWithTag("workspace_pantrix_labs").performClick()
        mainClock.advanceTimeBy(SLOW_MILLIS / 2L)
        // Half way out: the choice has been told, and the panel is still there as it was searched.
        assertEquals("Son olay: Çalışma alanı: Pantrix Labs", result(of = "SelectWorkspaceSwitcher"))
        onNodeWithTag("Popover_workspace").assertExists()
        assertEquals("labs", searched())
        onNodeWithTag("workspace_rorty_live").assertDoesNotExist()

        mainClock.autoAdvance = true
        waitForIdle()
        onNodeWithTag("Popover_workspace").assertDoesNotExist()

        onNodeWithTag("workspace_trigger").performClick()
        waitForIdle()
        assertEquals("", searched())
        onNodeWithTag("workspace_rorty_live").assertExists()
    }

    // MultiSelect. Its list tells its caller of no closing, so no example has one to tell of.

    @Test
    fun a_tick_keeps_the_list_open_and_the_line_counts_what_is_ticked() = runComposeUiTest {
        setContent { Page(DemoComponent.MultiSelect) }
        assertEquals("Son olay: henüz yok", result(of = "MultiSelectProjects"))
        onNodeWithTag("MultiSelect_projects").performScrollTo().performClick()
        onNodeWithTag("MultiSelect_projects.MultiSelectOption_compose").performClick()
        assertEquals("Son olay: 1 proje işaretli", result(of = "MultiSelectProjects"))
        onNodeWithTag("MultiSelectList_projects").assertExists()
        onNodeWithTag("MultiSelect_projects.MultiSelectOption_wear").performClick()
        assertEquals("Son olay: 2 proje işaretli", result(of = "MultiSelectProjects"))

        onNodeWithTag("MultiSelect_projects.MultiSelectOption_compose").performClick()
        onNodeWithTag("MultiSelect_projects.MultiSelectOption_wear").performClick()
        assertEquals("Son olay: Tüm projeler gösteriliyor", result(of = "MultiSelectProjects"))
    }

    /** A form with no role ticked is not sent and tells nothing; with one it says how many it sent. */
    @Test
    fun the_form_says_how_many_roles_it_sent_and_that_it_was_reset() = runComposeUiTest {
        setContent { Page(DemoComponent.MultiSelect) }
        onNodeWithTag("Button_submit_roles").performScrollTo().performClick()
        waitForIdle()
        assertEquals("Son olay: henüz yok", result(of = "MultiSelectInAForm"))

        onNodeWithTag("MultiSelect_roles").performClick()
        onNodeWithTag("MultiSelect_roles.MultiSelectOption_editor").performClick()
        pressOutside()
        waitForIdle()
        onNodeWithTag("MultiSelectList_roles").assertDoesNotExist()
        onNodeWithTag("Button_submit_roles").performClick()
        waitForIdle()
        assertEquals("Son olay: Davet gönderildi: 1 rol", result(of = "MultiSelectInAForm"))

        onNodeWithTag("Button_reset_roles").performClick()
        assertEquals("Son olay: Form sıfırlandı", result(of = "MultiSelectInAForm"))
    }

    /**
     * What the "Son olay" line of the example [of] says. The line is its card's, tagged with `log_` and the name of
     * the example's composable: a tag keeps the first [TAG_KEY_LENGTH] characters of its key, in lower case.
     */
    private fun ComposeUiTest.result(of: String): String {
        val line = "Text_" + "log_${of.lowercase()}".take(TAG_KEY_LENGTH)
        val said = onNodeWithTag(line).fetchSemanticsNode().config[SemanticsProperties.Text]
        return said.joinToString(separator = "") { it.text }
    }

    /** What the search field of the workspace panel holds. */
    private fun ComposeUiTest.searched(): String =
        onNodeWithTag("TextField_workspace_search").fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    /** A press on the page, outside every layer that is open over it: the first one only asks the layer to close. */
    private fun ComposeUiTest.pressOutside() = pressOutsideThePopup()
}

/**
 * The examples of [component]'s page as the app shows them: light, in Turkish, with motion off so that a layer is
 * there at once, unless a [motion] is given.
 */
@Composable
private fun Page(
    component: DemoComponent,
    motion: PantrixMotion = PantrixMotion(reduceMotion = true)
) {
    PantrixTheme(darkTheme = false, motion = motion, locale = PantrixLocale.Turkish) {
        ComponentExamples(component, Modifier.testTag(PAGE).verticalScroll(rememberScrollState()))
    }
}

/** The tag these tests give the page, to press it outside a layer. */
private const val PAGE = "page"

/** How many characters of its key a tag keeps: the library cuts a longer key there. */
private const val TAG_KEY_LENGTH = 32

/** A motion slow enough to look at a layer while it leaves: every one of its durations is [SLOW_MILLIS]. */
private const val SLOW_MILLIS = 400
private val SLOW = PantrixMotion(fast = SLOW_MILLIS, normal = SLOW_MILLIS, slow = SLOW_MILLIS)

/** How long the room of the tooltip page waits before it changes, once its button has been pressed. */
private const val ROOM_CHANGES_AFTER_MILLIS = 3_000L
