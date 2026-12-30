package com.pantrixui.android.components

import android.annotation.SuppressLint
import android.app.Activity
import android.view.KeyEvent
import android.view.View
import android.view.Window
import android.view.WindowInsetsController
import android.view.WindowManager
import androidx.activity.ComponentDialog
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsPropertiesAndroid
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.dialog.DialogColors
import com.pantrixui.android.components.overlay.dialog.DialogStyle
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.testing.TestTagPolicy
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.pressAsTheWindowDoes
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A dialog: a title, a message or content, and actions, in the middle of the window over a scrim. What it has from
 * the modal it is shown in is held by [ModalTest]; here is what it adds, and what it passes on.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DialogTest {
    @Test
    fun nothing_is_composed_while_hidden() = runComposeUiTest {
        setContent { TestTheme { DeleteDialog(visible = false) } }
        untilShown()
        onNode(isDialog()).assertDoesNotExist()
        onNodeWithTag(DIALOG).assertDoesNotExist()
    }

    @Test
    fun the_title_names_the_dialog_and_is_its_heading() = runComposeUiTest {
        setContent { TestTheme { DeleteDialog() } }
        untilShown()
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, TITLE)).assertExists()
        onNodeWithText(TITLE).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test
    fun the_message_and_the_actions_are_inside_the_tagged_dialog() = runComposeUiTest {
        setContent { TestTheme { DeleteDialog() } }
        untilShown()
        val dialog = onNodeWithTag(DIALOG).getUnclippedBoundsInRoot()
        listOf(onNodeWithText(MESSAGE), onNodeWithTag(CANCEL), onNodeWithTag(CONFIRM)).forEach { part ->
            val bounds = part.getUnclippedBoundsInRoot()
            assertTrue(
                bounds.left >= dialog.left && bounds.right <= dialog.right &&
                    bounds.top >= dialog.top && bounds.bottom <= dialog.bottom,
                "$bounds is not inside $dialog"
            )
        }
    }

    /**
     * The tagged dialog is the card as it is drawn: all of it is the card's fill, and the margin the card keeps to the
     * window, which is scrim, is no part of it. A press at its very edge is a press on the card.
     */
    @Test
    fun the_tagged_dialog_is_the_card_itself() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { DeleteDialog(onDismissRequest = { dismissed++ }) } }
        untilShown()
        val drawn = drawnAs(DIALOG)
        assertEquals(IntRect(0, 0, drawn.width, drawn.height), drawn.boundsOf(LIGHT_THEME.surface))
        onNodeWithTag(DIALOG).performTouchInput { click(Offset(centerX, 1f)) }
        assertEquals(0, dismissed)
    }

    /**
     * The title and the actions stand the theme's `xl` in from the card's edges. Under a button there is its touch
     * target's share as well: the room a 48dp target keeps around a 40dp button is the button's, and the padding
     * starts outside it.
     */
    @Test
    fun the_card_pads_what_it_holds() = runComposeUiTest {
        setContent { TestTheme { DeleteDialog() } }
        untilShown()
        val dialog = onNodeWithTag(DIALOG).getUnclippedBoundsInRoot()
        val title = onNodeWithText(TITLE).getUnclippedBoundsInRoot()
        val confirm = onNodeWithTag(CONFIRM).getUnclippedBoundsInRoot()
        assertEquals(dialog.left + PADDING, title.left)
        assertEquals(dialog.top + PADDING, title.top)
        // The message is this dialog's widest part, and reaches from the padding at one side to it at the other.
        assertEquals(dialog.right - PADDING, onNodeWithText(MESSAGE).getUnclippedBoundsInRoot().right)
        assertEquals(dialog.right - PADDING, confirm.right)
        assertEquals(dialog.bottom - PADDING - aroundAButton(confirm.height), confirm.bottom)
    }

    @Test
    fun a_keyboard_user_starts_on_the_first_action() = runComposeUiTest {
        setKeyboardContent { TestTheme { DeleteDialog() } }
        untilShown()
        onNodeWithTag(CANCEL).assertIsFocused()
    }

    @Test
    fun the_scrim_and_escape_ask_to_close_and_say_how() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var dismissed = 0
        setContent {
            TestTheme(analytics = analytics) { DeleteDialog(onDismissRequest = { dismissed++ }) }
        }
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        pressAsTheWindowDoes(CANCEL, KeyEvent.KEYCODE_ESCAPE)
        assertEquals(2, dismissed)
        val dismissals = analytics.events.filter { it.action == "dismiss" }
        assertEquals(listOf("Dialog", "Dialog"), dismissals.map { it.component })
        assertEquals(listOf(mapOf("via" to "scrim"), mapOf("via" to "back")), dismissals.map { it.props })
        assertEquals(listOf(DIALOG, DIALOG), dismissals.map { it.testTag })
    }

    @Test
    fun a_click_right_beside_the_card_asks_to_close() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { DeleteDialog() } }
        untilShown()
        // The margin around the card is scrim: four pixels out from the card's corner asks to close.
        val card = onNodeWithTag(DIALOG).fetchSemanticsNode().boundsInRoot
        onNode(isDialog()).performTouchInput { click(card.topLeft - Offset(4f, 4f)) }
        assertEquals(listOf("scrim"), analytics.events.filter { it.action == "dismiss" }.map { it.props["via"] })
    }

    @Test
    fun a_dialog_that_is_not_dismissible_ignores_the_scrim_and_escape() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { DeleteDialog(dismissible = false, onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        onNodeWithTag(CANCEL).performKeyInput { pressKey(Key.Escape) }
        assertEquals(0, dismissed)
        onNodeWithText(TITLE).assertExists()
    }

    @Test
    fun opening_is_reported_once_each_time_it_opens() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var visible by mutableStateOf(true)
        setContent { TestTheme(analytics = analytics) { DeleteDialog(visible = visible) } }
        untilShown()
        waitForIdle()
        assertEquals(listOf("Dialog" to "open"), analytics.events.map { it.component to it.action })
        assertEquals(DIALOG, analytics.events.single().testTag)

        visible = false
        waitForIdle()
        assertEquals(1, analytics.events.size, "closing by the caller is no event of the dialog's")

        visible = true
        untilShown()
        waitForIdle()
        assertEquals(listOf("open", "open"), analytics.events.map { it.action })
    }

    /** An action is the caller's button: it reports its own press, and the dialog says nothing of it. */
    @Test
    fun an_action_reports_its_own_press() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var cancelled = 0
        setContent { TestTheme(analytics = analytics) { DeleteDialog(onDismissRequest = { cancelled++ }) } }
        untilShown()
        onNodeWithTag(CANCEL).performClick()
        assertEquals(1, cancelled)
        assertEquals(
            listOf("Dialog" to "open", "Button" to "click"),
            analytics.events.map { it.component to it.action }
        )
    }

    /** In a named part of the app the dialog and what it reports are named in that part. */
    @Test
    fun the_dialog_is_named_in_the_scope_it_is_called_in() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Files") { DeleteDialog() }
            }
        }
        untilShown()
        onNodeWithTag("Files.$DIALOG").assertExists()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        assertEquals(listOf("Files.$DIALOG", "Files.$DIALOG"), analytics.events.map { it.testTag })
        assertEquals(listOf("Files", "Files"), analytics.events.map { it.screen })
    }

    /**
     * The icon stands above the title, with the gap between the dialog's parts under it, and the title moves to the
     * middle. It says nothing a screen reader needs: the title does.
     */
    @Test
    fun an_icon_stands_above_a_centred_title_and_is_decorative() = runComposeUiTest {
        var icon by mutableStateOf<ImageVector?>(null)
        setContent { TestTheme { DeleteDialog(icon = icon) } }
        untilShown()
        assertEquals(PADDING, titleTopInDialog())

        icon = PantrixIcons.Warning
        waitForIdle()
        assertEquals(PADDING + ICON + GAP, titleTopInDialog())
        assertEquals(TextAlign.Center, onNodeWithText(TITLE).textLayout().layoutInput.style.textAlign)
        // A title of one line, narrower than the card, stands in the middle of it.
        val dialog = onNodeWithTag(DIALOG).getUnclippedBoundsInRoot()
        val title = onNodeWithText(TITLE).getUnclippedBoundsInRoot()
        assertNear(dialog.left + dialog.width / 2, title.left + title.width / 2)
        assertTrue(title.width < dialog.width - PADDING * 2, "the title is as wide as the card")
        // The one thing described to a screen reader, beside the texts and the buttons, is the scrim's way out.
        val described = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription))
        assertEquals(1, described.fetchSemanticsNodes().size)
    }

    @Test
    fun the_icon_is_as_large_as_the_style_says() = runComposeUiTest {
        setContent {
            TestTheme {
                DeleteDialog(
                    icon = PantrixIcons.Warning,
                    style = DialogStyle(iconSize = IconSizeSpec.Fixed(40.dp))
                )
            }
        }
        untilShown()
        assertEquals(PADDING + 40.dp + GAP, titleTopInDialog())
    }

    /** The title in the theme's title style, the message in its body style the gap between the parts under it. */
    @Test
    fun the_title_and_the_message_are_set_in_the_theme_s_styles() = runComposeUiTest {
        lateinit var sizes: Pair<TextUnit, TextUnit>
        setContent {
            TestTheme {
                sizes = PantrixTheme.typography.title.fontSize to PantrixTheme.typography.body.fontSize
                DeleteDialog()
            }
        }
        untilShown()
        val title = onNodeWithText(TITLE)
        val message = onNodeWithText(MESSAGE)
        assertEquals(sizes.first, title.textLayout().layoutInput.style.fontSize)
        assertEquals(sizes.second, message.textLayout().layoutInput.style.fontSize)
        assertEquals(title.getUnclippedBoundsInRoot().bottom + GAP, message.getUnclippedBoundsInRoot().top)
    }

    /**
     * A style that gives the icon a tile stands it in the middle of the tile, and one that sets the head at the start
     * stands the tile, the title and the message at the card's start, the title written from there.
     */
    @Test
    fun the_icon_stands_on_its_tile_at_the_start_where_the_style_says() = runComposeUiTest {
        var tile = Color.Unspecified
        setContent {
            TestTheme {
                tile = PantrixTheme.colors.primary.container
                DeleteDialog(
                    icon = PantrixIcons.Warning,
                    style = DialogStyle(iconContainerSize = 44.dp, headerAlignment = Alignment.Start)
                )
            }
        }
        untilShown()
        assertEquals(PADDING + 44.dp + GAP, titleTopInDialog())
        assertEquals(TextAlign.Unspecified, onNodeWithText(TITLE).textLayout().layoutInput.style.textAlign)
        val dialog = onNodeWithTag(DIALOG).getUnclippedBoundsInRoot()
        assertEquals(dialog.left + PADDING, onNodeWithText(TITLE).getUnclippedBoundsInRoot().left)
        val drawn = onNodeWithTag(DIALOG).captureToImage().toPixelMap()
        val padding = with(density) { PADDING.roundToPx() }
        val side = with(density) { 44.dp.roundToPx() }
        assertClose(tile, drawn[padding + 2, padding + side / 2], "the tile at the card's start")
        assertClose(tile, drawn[padding + side - 3, padding + side / 2], "the tile's far side")
    }

    @Test
    fun without_an_icon_the_title_starts_where_lines_start() = runComposeUiTest {
        setContent { TestTheme { DeleteDialog() } }
        untilShown()
        assertEquals(TextAlign.Unspecified, onNodeWithText(TITLE).textLayout().layoutInput.style.textAlign)
    }

    @Test
    fun the_content_stands_under_the_message_and_over_the_actions() = runComposeUiTest {
        setContent {
            TestTheme { DeleteDialog(content = { PantrixText(text = "Report.pdf", tagKey = "file") }) }
        }
        untilShown()
        val message = onNodeWithText(MESSAGE).getUnclippedBoundsInRoot()
        val content = onNodeWithTag("Text_file").getUnclippedBoundsInRoot()
        val cancel = onNodeWithTag(CANCEL).getUnclippedBoundsInRoot()
        assertEquals(message.bottom + GAP, content.top)
        assertEquals(message.left, content.left)
        assertTrue(content.bottom + PADDING <= cancel.top, "$content does not stand clear above $cancel")
    }

    /** A dialog with a title alone has no body: the actions stand the wide gap under the title. */
    @Test
    fun a_dialog_of_a_title_alone_has_its_actions_under_the_title() = runComposeUiTest {
        setContent { TestTheme { DeleteDialog(message = null) } }
        untilShown()
        onNode(hasScrollAction()).assertDoesNotExist()
        val title = onNodeWithText(TITLE).getUnclippedBoundsInRoot()
        val cancel = onNodeWithTag(CANCEL).getUnclippedBoundsInRoot()
        assertTrue(cancel.top >= title.bottom + PADDING, "$cancel is not the wide gap under $title")
    }

    /** More than the window holds: the body scrolls, and the title and the actions stay where they can be seen. */
    @Test
    fun a_long_body_scrolls_between_the_title_and_the_actions() = runComposeUiTest {
        setContent {
            TestTheme {
                DeleteDialog(content = { repeat(LINES) { PantrixText(text = "Line $it") } })
            }
        }
        untilShown()
        onNodeWithText(TITLE).assertIsDisplayed()
        onNodeWithTag(CONFIRM).assertIsDisplayed()
        onNodeWithText("Line ${LINES - 1}").assertIsNotDisplayed()
        // The margin is kept at the top and the bottom of a dialog as tall as the window lets it be.
        val window = onNode(isDialog()).getUnclippedBoundsInRoot()
        val dialog = onNodeWithTag(DIALOG).getUnclippedBoundsInRoot()
        assertEquals(window.top + MARGIN to window.bottom - MARGIN, dialog.top to dialog.bottom)

        onNodeWithText("Line ${LINES - 1}").performScrollTo()
        onNodeWithText("Line ${LINES - 1}").assertIsDisplayed()
        onNodeWithText(TITLE).assertIsDisplayed()
        onNodeWithTag(CONFIRM).assertIsDisplayed()
    }

    /**
     * Where a dialog holds content, which is what grows too tall for a window, the body's scroll area is as wide as
     * the card's inside: a drag beside a short line moves it too.
     */
    @Test
    fun the_body_of_a_dialog_with_content_scrolls_across_the_card_s_whole_width() = runComposeUiTest {
        setContent { TestTheme { DeleteDialog(message = "Short.", content = { PantrixText(text = "A line.") }) } }
        untilShown()
        val dialog = onNodeWithTag(DIALOG).getUnclippedBoundsInRoot()
        val body = onNode(hasScrollAction()).getUnclippedBoundsInRoot()
        assertEquals(dialog.left + PADDING, body.left)
        assertEquals(dialog.right - PADDING, body.right)
    }

    /**
     * A layout that composes while it measures throws its content away inside a measuring pass when its room crosses a
     * line. An open dialog that is thrown away there goes, its window with it, and comes back with its room.
     */
    @Test
    fun a_dialog_whose_call_is_thrown_away_while_the_window_is_measured_goes_with_it() = runComposeUiTest {
        var width by mutableStateOf(600.dp)
        setContent { TestTheme { WhileItHasRoom(width) { DeleteDialog() } } }
        untilShown()
        onNodeWithTag(DIALOG).assertExists()

        width = 400.dp
        waitForIdle()
        onNodeWithText(NO_ROOM_FOR_IT).assertExists()
        onNodeWithTag(DIALOG).assertDoesNotExist()

        width = 600.dp
        untilShown()
        onNodeWithTag(DIALOG).assertExists()
    }

    /**
     * An action is any composable: the card measures what it holds once, and asks nothing how wide it would be. One
     * that lays itself out by the room it is given, which cannot say how wide it would be, is taken like any other.
     */
    @SuppressLint("UnusedBoxWithConstraintsScope") // The actions in a layout that composes them later.
    @Test
    fun an_action_that_lays_itself_out_by_its_room_is_taken_like_any_other() = runComposeUiTest {
        setContent {
            TestTheme {
                DeleteDialog(
                    actions = {
                        BoxWithConstraints { PantrixButton(text = "Close", onClick = {}, tagKey = "close") }
                    }
                )
            }
        }
        untilShown()
        val dialog = onNodeWithTag(DIALOG).getUnclippedBoundsInRoot()
        assertEquals(dialog.right - PADDING, onNodeWithTag("Button_close").getUnclippedBoundsInRoot().right)
    }

    /** A title that is the widest part and takes two lines under an icon has both of its lines in the middle. */
    @Test
    fun a_title_that_wraps_under_an_icon_is_centred_line_by_line() = runComposeUiTest {
        val long = "Replace the report of the third quarter with the one in the shared folder?"
        setContent {
            TestTheme { DeleteDialog(title = long, message = null, icon = PantrixIcons.Warning) }
        }
        untilShown()
        val layout = onNodeWithText(long).textLayout()
        assertTrue(layout.lineCount > 1, "the title is on one line")
        assertEquals(TextAlign.Center, layout.layoutInput.style.textAlign)
        // Wrapped, it is as wide as the card's inside, and its lines are centred in that.
        val dialog = onNodeWithTag(DIALOG).getUnclippedBoundsInRoot()
        val title = onNodeWithText(long).getUnclippedBoundsInRoot()
        assertEquals(dialog.left + PADDING, title.left)
        assertEquals(dialog.right - PADDING, title.right)
    }

    @Test
    fun a_short_dialog_is_as_wide_as_its_style_s_narrowest() = runComposeUiTest {
        setContent { TestTheme { DeleteDialog(title = "Sure?", message = null) } }
        untilShown()
        assertEquals(280.dp, cardWidth())
    }

    @Test
    fun a_long_message_wraps_at_its_style_s_widest() = runComposeUiTest {
        setContent { TestTheme { DeleteDialog(message = MESSAGE.repeat(n = 8)) } }
        untilShown()
        assertEquals(560.dp, cardWidth())
    }

    @Test
    fun the_call_s_own_style_goes_over_the_theme_s() = runComposeUiTest {
        setContent {
            TestTheme { DeleteDialog(message = MESSAGE.repeat(n = 8), style = DialogStyle(maxWidth = 300.dp)) }
        }
        untilShown()
        assertEquals(300.dp, cardWidth())
    }

    /** A denser theme has less air: the narrowest width is scaled, and so is the padding. */
    @Test
    fun a_denser_theme_narrows_a_short_dialog() = runComposeUiTest {
        val scale = PantrixDensity.Compact.scale
        setContent {
            TestTheme(density = PantrixDensity.Compact) { DeleteDialog(title = "Sure?", message = null) }
        }
        untilShown()
        val dialog = onNodeWithTag(DIALOG).getUnclippedBoundsInRoot()
        val title = onNodeWithText("Sure?").getUnclippedBoundsInRoot()
        // To the pixel: a scaled measure is no whole number of pixels, and each is rounded where it is laid out.
        assertNear(280.dp * scale, dialog.width)
        assertNear(PADDING * scale, title.left - dialog.left)
    }

    /** The actions stand at the end of the last line, in reading order: the first one farthest from the end. */
    @Test
    fun the_actions_stand_at_the_end_in_reading_order() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { TestTheme(locale = locale) { DeleteDialog() } }
        untilShown()
        val dialog = onNodeWithTag(DIALOG).getUnclippedBoundsInRoot()
        val cancel = onNodeWithTag(CANCEL).getUnclippedBoundsInRoot()
        val confirm = onNodeWithTag(CONFIRM).getUnclippedBoundsInRoot()
        assertEquals(dialog.right - PADDING, confirm.right)
        assertEquals(confirm.left - ACTION_GAP, cancel.right)

        locale = PantrixLocale.Arabic
        waitForIdle()
        val mirrored = onNodeWithTag(DIALOG).getUnclippedBoundsInRoot()
        val cancelInArabic = onNodeWithTag(CANCEL).getUnclippedBoundsInRoot()
        val confirmInArabic = onNodeWithTag(CONFIRM).getUnclippedBoundsInRoot()
        assertEquals(mirrored.left + PADDING, confirmInArabic.left)
        assertEquals(confirmInArabic.right + ACTION_GAP, cancelInArabic.left)
    }

    @Test
    fun actions_that_do_not_fit_on_a_line_go_on_to_another() = runComposeUiTest {
        setContent {
            TestTheme {
                DeleteDialog(
                    style = DialogStyle(maxWidth = 280.dp),
                    actions = {
                        PantrixButton(text = "Keep both of the files", onClick = {}, tagKey = "first")
                        PantrixButton(text = "Replace the older file", onClick = {}, tagKey = "second")
                    }
                )
            }
        }
        untilShown()
        val first = onNodeWithTag("Button_first").getUnclippedBoundsInRoot()
        val second = onNodeWithTag("Button_second").getUnclippedBoundsInRoot()
        // The gap between the lines, and what each button's touch target keeps over and under it.
        assertEquals(first.bottom + ACTION_GAP + aroundAButton(first.height) * 2, second.top)
        assertEquals(first.right, second.right)
    }

    /**
     * A dialog of a title, a message and actions is as wide as its widest line asks: the message's one line here,
     * and the padding at its sides.
     */
    @Test
    fun a_dialog_is_as_wide_as_its_widest_line_asks() = runComposeUiTest {
        val line = "It is removed from this device and from the cloud."
        setContent { TestTheme { DeleteDialog(title = "Sure?", message = line) } }
        untilShown()
        val message = onNodeWithText(line).getUnclippedBoundsInRoot()
        assertEquals(1, onNodeWithText(line).textLayout().lineCount)
        assertEquals(message.width + PADDING * 2, cardWidth())
        assertTrue(cardWidth() > 280.dp && cardWidth() < 560.dp, "${cardWidth()} is at one of the limits")
    }

    /**
     * What a caller puts in the content is given room and not asked for its width: a dialog that holds a field or a
     * list is as wide as it may be, however short its texts are.
     */
    @Test
    fun a_dialog_with_content_of_its_own_is_as_wide_as_it_may_be() = runComposeUiTest {
        setContent {
            TestTheme {
                DeleteDialog(title = "Sure?", message = null, content = { PantrixText(text = "Report.pdf") })
            }
        }
        untilShown()
        assertEquals(560.dp, cardWidth())
    }

    /** A dialog called in a dark part of a light screen is that part's: it is drawn in the dark theme's colours. */
    @Test
    fun a_dialog_in_a_dark_part_of_a_light_screen_is_dark() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTheme(darkTheme = true) { DeleteDialog() }
            }
        }
        untilShown()
        assertEquals(PantrixColors.Dark.textPrimary, inkOf(TITLE))
        assertEquals(PantrixColors.Dark.textSecondary, inkOf(MESSAGE))
    }

    /** The card's width: the tagged dialog's. */
    private fun ComposeUiTest.cardWidth(): Dp = onNodeWithTag(DIALOG).getUnclippedBoundsInRoot().width

    /** How far under the top of the tagged dialog, which is the card's, the title starts. */
    private fun ComposeUiTest.titleTopInDialog(): Dp =
        onNodeWithText(TITLE).getUnclippedBoundsInRoot().top - onNodeWithTag(DIALOG).getUnclippedBoundsInRoot().top

    private fun assertNear(
        expected: Dp,
        actual: Dp
    ) {
        assertTrue((expected - actual).value in -1f..1f, "expected $expected within a pixel, and it is $actual")
    }

    /** What a button's touch target keeps clear over it and under it: half of what the target is taller by. */
    private fun aroundAButton(height: Dp): Dp = (TOUCH_TARGET - height) / 2

    // What a dialog is on Android: a window as large as the screen that neither dims nor animates by itself,
    // which back closes, and whose system bars show the icons that read on what lies under them. On a phone's
    // screen, 400 by 800dp at a pixel to a dp.

    /**
     * Pantrix draws the scrim and animates the card. The window's own dim would lay a second scrim over the first,
     * and its own animation would run with the theme's and take no notice of reduced motion.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_window_neither_dims_nor_animates_by_itself() = runComposeUiTest {
        setContent { Themed { DeleteThisFileDialog() } }
        waitForIdle()
        val window = checkNotNull(ShadowDialog.getLatestDialog().window)
        assertEquals(0, window.attributes.flags and WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        assertEquals(0, window.attributes.windowAnimations)
    }

    /**
     * The card enters when its window has drawn for the first time, so that the enter is seen and not over before
     * the window is on screen; and where a window never draws, as here, after half a second.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_card_waits_for_the_window_s_first_frame_and_no_longer_than_half_a_second() = runComposeUiTest {
        setContent { Themed { DeleteThisFileDialog() } }
        waitForIdle()
        onNode(isDialog()).assertExists()
        onNodeWithTag(DIALOG).assertDoesNotExist()

        mainClock.advanceTimeBy(FIRST_DRAW_WAIT_MILLIS)
        waitForIdle()
        onNodeWithTag(DIALOG).assertExists()
    }

    /** The window is the whole screen, and the scrim with it: the card keeps its margin inside. */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_window_is_as_large_as_the_screen() = runComposeUiTest {
        setContent { Themed { DeleteThisFileDialog() } }
        untilShown()
        val window = onNode(isDialog()).getUnclippedBoundsInRoot()
        assertEquals(SCREEN.width, window.width)
        assertTrue(window.height >= SCREEN.height, "the window is ${window.height} high")
        // A phone 400dp wide is narrower than the widest dialog: a long message's card takes what the margins leave.
        assertEquals(SCREEN.width - PHONE_MARGIN * 2, onNodeWithTag(DIALOG).getUnclippedBoundsInRoot().width)
    }

    /**
     * The window has the system's density and font scale of its own. What it holds is drawn by the caller's all the
     * same: an app that writes its text larger than the system does writes it so in its dialogs too.
     */
    @Test
    fun the_window_keeps_the_density_the_dialog_was_opened_in() = runComposeUiTest {
        var page: Density? = null
        var held: Density? = null
        setContent {
            TestTheme {
                val system = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(system.density * 1.25f, fontScale = 1.5f)) {
                    page = LocalDensity.current
                    PantrixDialog(visible = true, onDismissRequest = {}, actions = {}, title = "Text size") {
                        held = LocalDensity.current
                    }
                }
            }
        }
        untilShown()
        assertEquals(1.5f, held?.fontScale)
        assertEquals(page?.density, held?.density)
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun back_asks_to_close_and_says_so() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var dismissed = 0
        setContent { Themed(analytics = analytics::track) { DeleteThisFileDialog(onDismissRequest = { dismissed++ }) } }
        waitForIdle()
        runOnUiThread { (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed() }
        waitForIdle()
        assertEquals(1, dismissed)
        assertEquals(listOf("back"), analytics.events.filter { it.action == "dismiss" }.map { it.props["via"] })
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun back_does_nothing_to_a_dialog_that_is_not_dismissible() = runComposeUiTest {
        var dismissed = 0
        setContent { Themed { DeleteThisFileDialog(dismissible = false, onDismissRequest = { dismissed++ }) } }
        waitForIdle()
        untilShown()
        runOnUiThread { (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed() }
        waitForIdle()
        assertEquals(0, dismissed)
        onNodeWithTag(DIALOG).assertExists()
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_press_on_the_scrim_asks_to_close() = runComposeUiTest {
        var dismissed = 0
        setContent { Themed { DeleteThisFileDialog(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        assertEquals(1, dismissed)
    }

    /**
     * The theme marks the root of the app's window so that UI Automator sees the test tags as resource ids. A dialog
     * is another window: its tags are seen because the dialog marks its own root.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_test_tags_in_the_dialog_are_shown_to_automation() = runComposeUiTest {
        setContent { Themed { DeleteThisFileDialog() } }
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION and hasAnyAncestor(isDialog()), useUnmergedTree = true).assertCountEquals(1)
    }

    /** Where the theme shows no tags, the dialog shows none either. */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_dialog_in_a_theme_that_shows_no_tags_shows_none() = runComposeUiTest {
        setContent { Themed(testTagPolicy = TestTagPolicy.Off) { DeleteThisFileDialog() } }
        onNode(isDialog()).assertExists()
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION, useUnmergedTree = true).assertCountEquals(0)
    }

    /**
     * The window covers the system bars, so the icons in them are the window's own to choose, and a window shows light
     * ones until it is told otherwise: over a light app the clock would turn white on the scrim's grey. The dialog
     * goes on showing the icons the app shows.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_system_bars_keep_the_dark_icons_of_a_light_app() = runComposeUiTest {
        assertEquals(DARK_ICONS, iconsOverAnApp { it.show(DARK_ICONS) })
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_system_bars_keep_the_light_icons_of_a_dark_app() = runComposeUiTest {
        assertEquals(LIGHT_ICONS, iconsOverAnApp { it.show(LIGHT_ICONS) })
    }

    /** Each bar keeps its own: an app may show dark icons in the one and light ones in the other. */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun each_system_bar_keeps_its_own_icons() = runComposeUiTest {
        val onlyInTheStatusBar = BarIcons(darkInStatusBar = true, darkInNavigationBar = false)
        assertEquals(onlyInTheStatusBar, iconsOverAnApp { it.show(onlyInTheStatusBar) })
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_navigation_bar_keeps_its_dark_icons_beside_a_status_bar_with_light_ones() = runComposeUiTest {
        val onlyInTheNavigationBar = BarIcons(darkInStatusBar = false, darkInNavigationBar = true)
        assertEquals(onlyInTheNavigationBar, iconsOverAnApp { it.show(onlyInTheNavigationBar) })
    }

    /**
     * An app has two ways to say which icons it shows. androidx, and `enableEdgeToEdge()` with it, sets the view's
     * flags below Android 15; an app may as well tell the platform's own controller, which says nothing of those
     * flags and of which the flags say nothing. The dialog asks both.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun an_app_that_tells_the_platform_s_controller_keeps_its_dark_icons_too() = runComposeUiTest {
        val shown = iconsOverAnApp { app ->
            checkNotNull(app.insetsController).setSystemBarsAppearance(PLATFORM_DARK_ICONS, PLATFORM_DARK_ICONS)
        }
        assertEquals(DARK_ICONS, shown)
    }

    /**
     * A scrim darkens the bar the icons are on. One strong enough that white reads better on a white bar under it
     * than black takes the light icons, whatever the app shows: the dark theme's scrim over a light page is one.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_scrim_that_makes_a_light_bar_dark_takes_light_icons() = runComposeUiTest {
        val strong = DialogColors(scrim = Color.Black.copy(alpha = 0.6f))
        assertEquals(LIGHT_ICONS, iconsOverAnApp(colors = strong) { it.show(DARK_ICONS) })
    }

    /**
     * Where the icons turn: black and white read equally well, by the WCAG contrast ratio, on a ground of luminance
     * 0.179. A black scrim of 52% leaves a white bar a little lighter than that, at 0.19, and one of 56% a little
     * darker, at 0.16.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_dark_icons_stay_while_black_reads_better_than_white_on_the_bar() = runComposeUiTest {
        val scrim = DialogColors(scrim = Color.Black.copy(alpha = 0.52f))
        assertEquals(DARK_ICONS, iconsOverAnApp(colors = scrim) { it.show(DARK_ICONS) })
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_icons_turn_light_once_white_reads_better_than_black_on_the_bar() = runComposeUiTest {
        val scrim = DialogColors(scrim = Color.Black.copy(alpha = 0.56f))
        assertEquals(LIGHT_ICONS, iconsOverAnApp(colors = scrim) { it.show(DARK_ICONS) })
    }

    /**
     * Shows the dialog over an app whose window has been told which icons to show by [app], and gives the icons the
     * dialog's own window shows.
     */
    private fun ComposeUiTest.iconsOverAnApp(
        colors: DialogColors? = null,
        app: (Window) -> Unit
    ): BarIcons {
        lateinit var view: View
        var open by mutableStateOf(false)
        setContent {
            view = LocalView.current
            Themed { DeleteThisFileDialog(visible = open, colors = colors) }
        }
        runOnUiThread { app((view.context as Activity).window) }
        open = true
        waitForIdle()
        return checkNotNull(ShadowDialog.getLatestDialog().window).icons()
    }
}

/** A dialog that asks whether to delete a file: the safe action first, the destructive one after it. */
@Composable
private fun DeleteDialog(
    visible: Boolean = true,
    title: String = TITLE,
    message: String? = MESSAGE,
    icon: ImageVector? = null,
    dismissible: Boolean = true,
    style: DialogStyle? = null,
    onDismissRequest: () -> Unit = {},
    actions: (@Composable () -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    PantrixDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = title,
        message = message,
        icon = icon,
        dismissible = dismissible,
        style = style,
        actions = {
            if (actions != null) {
                actions()
            } else {
                PantrixButton(
                    text = "Cancel",
                    onClick = onDismissRequest,
                    variant = ButtonVariant.Text,
                    tagKey = "cancel"
                )
                PantrixButton(text = "Delete", onClick = {}, variant = ButtonVariant.Destructive, tagKey = "confirm")
            }
        },
        tagKey = "delete",
        content = content
    )
}

private const val TITLE = "Delete this file?"
private const val MESSAGE = "It is removed from every device. This cannot be undone."
private const val DIALOG = "Dialog_delete"
private const val CANCEL = "Button_cancel"
private const val CONFIRM = "Button_confirm"
private const val LINES = 80

/**
 * Android's margin around the card, the theme's `xl` inside it, its `lg` between the parts and `sm` between actions;
 * the icon's size, and the touch target of Android's buttons.
 */
private val MARGIN = 24.dp
private val PADDING = 24.dp
private val GAP = 16.dp
private val ACTION_GAP = 8.dp
private val ICON = 24.dp
private val TOUCH_TARGET = 48.dp

/** Pantrix's light theme with motion off, so that the dialog is there at once. */
@Composable
private fun Themed(
    analytics: (PantrixUiEvent) -> Unit = {},
    testTagPolicy: TestTagPolicy = TestTagPolicy.Stable,
    content: @Composable () -> Unit
) {
    PantrixTheme(
        darkTheme = false,
        motion = PantrixMotion(reduceMotion = true),
        testTagPolicy = testTagPolicy,
        analytics = analytics,
        content = content
    )
}

@Composable
private fun DeleteThisFileDialog(
    visible: Boolean = true,
    dismissible: Boolean = true,
    colors: DialogColors? = null,
    onDismissRequest: () -> Unit = {}
) {
    PantrixDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = "Delete this file?",
        message = LONG_MESSAGE,
        dismissible = dismissible,
        colors = colors,
        actions = {
            PantrixButton(text = "Cancel", onClick = onDismissRequest, variant = ButtonVariant.Text, tagKey = "cancel")
            PantrixButton(text = "Delete", onClick = {}, variant = ButtonVariant.Destructive, tagKey = "confirm")
        },
        tagKey = "delete"
    )
}

/** A node that shows the test tags under it to Android's automation, as resource ids. */
@OptIn(ExperimentalComposeUiApi::class)
private val SHOWS_TAGS_TO_AUTOMATION =
    SemanticsMatcher.expectValue(SemanticsPropertiesAndroid.TestTagsAsResourceId, true)

/** Dark icons in both bars, as the platform's own controller is told. */
private const val PLATFORM_DARK_ICONS =
    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS

/** Longer than a line of the widest dialog a phone's window holds. */
private const val LONG_MESSAGE = "It is removed from every device and from the cloud. This cannot be undone."

/** Past the half second a modal waits for its window's first frame. */
private const val FIRST_DRAW_WAIT_MILLIS = 1_000L

/** A phone's screen, at a pixel to a dp. */
private val SCREEN = DpSize(400.dp, 800.dp)

/** Android's margin around a dialog's card. */
private val PHONE_MARGIN = 24.dp
