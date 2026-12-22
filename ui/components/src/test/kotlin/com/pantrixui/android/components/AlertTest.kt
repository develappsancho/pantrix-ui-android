package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performFirstLinkClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.alert.AlertActionPlacement
import com.pantrixui.android.components.container.alert.AlertColors
import com.pantrixui.android.components.container.alert.AlertStyle
import com.pantrixui.android.components.container.alert.AlertTone
import com.pantrixui.android.components.container.alert.AlertVariant
import com.pantrixui.android.components.container.alert.PantrixAlert
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * An alert is a message in the content: as wide as what holds it and as tall as its text, with its tone's icon before
 * the text and, where it can be dismissed, a close button after it. A screen reader hears it as one thing, is told
 * when it appears, and can dismiss it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AlertTest {
    /** A message of spans and a link: read as its words with the title, and its link followed on its own. */
    @Test
    fun a_message_with_a_link_is_read_as_its_words_and_its_link_is_followed() = runComposeUiTest {
        var followed = 0
        setContent {
            TestTheme {
                PantrixAlert(
                    message = buildAnnotatedString {
                        append("Put the token in ")
                        withStyle(SpanStyle(fontFamily = FontFamily.Monospace)) { append("gradle.properties") }
                        append(". ")
                        withLink(LinkAnnotation.Clickable("help", linkInteractionListener = { followed++ })) {
                            append("How to make one")
                        }
                    },
                    title = TITLE,
                    tagKey = "note"
                )
            }
        }
        onNodeWithTag(ALERT).assertTextEquals(TITLE, "Put the token in gradle.properties. How to make one")
        onNodeWithText("How to make one", substring = true, useUnmergedTree = true).performFirstLinkClick()
        assertEquals(1, followed)
    }

    /** A link with no styles of its own is drawn as a link in the alert: underlined, in what the alert writes in. */
    @Test
    fun a_link_without_styles_is_underlined_in_the_alert_s_writing_and_one_with_them_keeps_them() =
        runComposeUiTest {
            setContent { TestTheme { LinkedAlert(AlertVariant.Soft) } }
            val layout = onNodeWithText("Plain and own", useUnmergedTree = true).textLayout()
            val writing = layout.layoutInput.style.color
            val spans = layout.layoutInput.text.spanStyles
            val plain = spans.filter { it.start == 0 }.map { it.item }
            assertTrue(
                plain.any { it.textDecoration == TextDecoration.Underline && it.color == writing },
                "the plain link is underlined in $writing: $plain"
            )
            val own = spans.filter { it.start == "Plain and ".length }.map { it.item }
            assertTrue(own.any { it.color == OWN_TEAL }, "the link keeps its own colour: $own")
            assertTrue(own.none { it.textDecoration == TextDecoration.Underline }, "and is not underlined: $own")
        }

    /**
     * An outlined alert on the page gives what it holds no colour, and its text is the theme's: its link is too, not
     * the brand's colour a link takes elsewhere.
     */
    @Test
    fun an_outlined_alert_s_link_is_in_the_theme_s_text_colour() = runComposeUiTest {
        setContent { TestTheme(colors = TOLD_APART) { LinkedAlert(AlertVariant.Outline) } }
        val layout = onNodeWithText("Plain and own", useUnmergedTree = true).textLayout()
        val plain = layout.layoutInput.text.spanStyles.filter { it.start == 0 }.map { it.item }
        assertTrue(plain.any { it.color == TOLD_APART.textPrimary }, "the link in the text's colour: $plain")
        assertTrue(plain.none { it.color == TOLD_APART.primary.color }, "and not the brand's: $plain")
    }

    @Test
    fun a_screen_reader_hears_the_title_and_the_message_as_one() = runComposeUiTest {
        setContent {
            TestTheme { PantrixAlert(message = "Check the address and try again", title = "Not sent", tagKey = "note") }
        }
        onNodeWithTag(ALERT).assertTextEquals("Not sent", "Check the address and try again")
    }

    /** The title is the message's size in a heavier type: it leads, and the alert is no banner. */
    @Test
    fun the_title_is_written_heavier_than_the_message_and_no_larger() = runComposeUiTest {
        lateinit var typography: PantrixTypography
        setContent {
            TestTheme {
                typography = PantrixTheme.typography
                PantrixAlert(message = "Check the address", title = "Not sent")
            }
        }
        val title = onNodeWithText("Not sent", useUnmergedTree = true).textLayout().layoutInput.style
        val message = onNodeWithText("Check the address", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(typography.body.fontSize to FontWeight.Bold, title.fontSize to title.fontWeight)
        assertEquals(typography.body.fontSize to typography.body.fontWeight, message.fontSize to message.fontWeight)
        val above = onNodeWithText("Not sent", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val below = onNodeWithText("Check the address", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        // The title's line is as tall as an icon, the title in its middle: half of what is left is under the title.
        val underTheTitle = (dp(ICON) - above.height) / 2 + dp(GAP_UNDER_THE_TITLE)
        assertEquals(underTheTitle, below.top - above.bottom, HALF_A_PIXEL, "between the two")
    }

    /**
     * A type given sets the message, and the title in its bold; the colour stays the alert's, and the marks stand on
     * the first line of that type.
     */
    @Test
    fun the_message_and_the_title_are_set_in_the_type_given_in_the_alert_s_colour() = runComposeUiTest {
        lateinit var given: TextStyle
        setContent {
            TestTheme {
                given = PantrixTheme.typography.headline.copy(color = Color.Magenta)
                InAColumn {
                    PantrixAlert(message = SHORT, title = TITLE, onDismiss = {}, tagKey = "note", textStyle = given)
                }
            }
        }
        val title = onNodeWithText(TITLE, useUnmergedTree = true).textLayout().layoutInput.style
        val message = onNodeWithText(SHORT, useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(given.fontSize to FontWeight.Bold, title.fontSize to title.fontWeight, "the title")
        assertEquals(given.fontSize to given.fontWeight, message.fontSize to message.fontWeight, "the message")
        assertTrue(title.color != Color.Magenta && message.color != Color.Magenta, "in the alert's colour")
        val line = textBounds(TITLE)
        assertTrue(line.height > dp(ICON), "the line is taller than an icon")
        assertEquals(line.center.y, bounds(CLOSE).center.y, HALF_A_PIXEL, "the cross on the title's line")
    }

    /**
     * The alert is as wide as what holds it, its icon and the style's padding tall, and its text starts after the
     * padding, the icon and the gap, on the icon's line.
     */
    @Test
    fun an_alert_fills_its_width_and_is_as_tall_as_its_icon_and_its_padding() = runComposeUiTest {
        setContent { TestTheme { InAColumn { Note() } } }
        val style = AlertStyle.preset
        val alert = bounds(ALERT)
        val text = textBounds(MESSAGE)
        assertEquals(dp(COLUMN), alert.width, "the width")
        assertEquals(dp(style.padding) * 2 + dp(ICON), alert.height, HALF_A_PIXEL, "the height")
        val before = dp(style.padding) + dp(ICON) + dp(style.contentGap)
        assertEquals(before, text.left - alert.left, HALF_A_PIXEL, "where the text starts")
        assertEquals(alert.center.y, text.center.y, HALF_A_PIXEL, "the text's line")
    }

    @Test
    fun a_long_message_wraps_inside_the_alert_and_the_alert_grows_with_it() = runComposeUiTest {
        setContent { TestTheme { InAColumn { Note(message = LONG, onDismiss = {}) } } }
        val alert = bounds(ALERT)
        val text = textBounds(LONG)
        val lines = onNodeWithText(LONG, useUnmergedTree = true).textLayout().lineCount
        assertTrue(lines > 1, "the message is on one line")
        assertTrue(text.height > dp(ICON), "the text is no taller than the icon")
        assertEquals(dp(PADDING), alert.bottom - text.bottom, HALF_A_PIXEL, "under the text")
        // The text ends the gap before the cross, which ends at the padding.
        val cross = bounds(CLOSE).center.x - dp(CROSS) / 2
        assertEquals(dp(GAP), cross - text.right, HALF_A_PIXEL, "between the text and the cross")
    }

    /** Each tone's icon is the theme's icon of that name, drawn where the alert's icon stands. */
    @Test
    fun each_tone_has_its_own_icon() = runComposeUiTest {
        val icons = mapOf(
            AlertTone.Info to PantrixIcons.Info,
            AlertTone.Success to PantrixIcons.Success,
            AlertTone.Warning to PantrixIcons.Warning,
            AlertTone.Danger to PantrixIcons.Error
        )
        setContent {
            TestTheme {
                Column {
                    icons.forEach { (tone, icon) ->
                        PantrixAlert(message = MESSAGE, tone = tone, colors = PLAIN, tagKey = tone.key)
                        Box(Modifier.testTag("icon_${tone.key}").background(PLAIN.container)) {
                            PantrixIcon(imageVector = icon, contentDescription = null, tint = PLAIN.accent)
                        }
                    }
                }
            }
        }
        val drawn = icons.keys.associateWith { tone -> pixelsOf("Alert_${tone.key}").iconOf() }
        icons.keys.forEach { tone ->
            assertSamePicture(pixelsOf("icon_${tone.key}").all(), drawn.getValue(tone), "the icon of $tone")
        }
        assertEquals(icons.size, drawn.values.toSet().size, "two tones have one icon")
    }

    /**
     * A primary and a neutral alert say nothing of how things went, and have no icon to say it with: their text
     * starts at the alert's padding. One that is given an icon draws it as any alert does.
     */
    @Test
    fun a_primary_and_a_neutral_alert_have_no_icon_of_their_own() = runComposeUiTest {
        val bare = listOf(AlertTone.Primary, AlertTone.Neutral)
        setContent {
            TestTheme {
                Column {
                    bare.forEach { tone -> PantrixAlert(message = tone.name, tone = tone, tagKey = tone.key) }
                    PantrixAlert(
                        message = "Starred",
                        tone = AlertTone.Neutral,
                        icon = PantrixIcons.Star,
                        tagKey = "starred"
                    )
                }
            }
        }
        bare.forEach { tone ->
            val alert = bounds("Alert_${tone.key}")
            assertEquals(dp(PADDING), textBounds(tone.name).left - alert.left, HALF_A_PIXEL, "the text, $tone")
            // As tall as an alert with an icon, its text in the middle: alerts one under another are alike.
            assertEquals(dp(PADDING) * 2 + dp(ICON), alert.height, HALF_A_PIXEL, "the height, $tone")
            assertEquals(alert.center.y, textBounds(tone.name).center.y, HALF_A_PIXEL, "the text's line, $tone")
        }
        val before = dp(PADDING) + dp(ICON) + dp(GAP)
        assertEquals(before, textBounds("Starred").left - bounds("Alert_starred").left, HALF_A_PIXEL, "after an icon")
    }

    @Test
    fun an_alert_given_no_icon_starts_with_its_text_and_one_given_another_draws_that() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixAlert(message = "Bare", icon = null, tagKey = "bare")
                    PantrixAlert(message = "Starred", icon = PantrixIcons.Star, colors = PLAIN, tagKey = "starred")
                    Box(Modifier.testTag("star").background(PLAIN.container)) {
                        PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, tint = PLAIN.accent)
                    }
                }
            }
        }
        assertEquals(dp(PADDING), textBounds("Bare").left - bounds("Alert_bare").left, HALF_A_PIXEL, "the text")
        assertSamePicture(pixelsOf("star").all(), pixelsOf("Alert_starred").iconOf(), "the icon that was given")
    }

    @Test
    fun an_alert_is_announced_politely_and_a_failure_assertively_and_none_when_told_not_to() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    AlertTone.entries.forEach { tone ->
                        PantrixAlert(message = tone.name, tone = tone, tagKey = tone.key)
                    }
                    PantrixAlert(message = "Standing", tone = AlertTone.Danger, announce = false, tagKey = "standing")
                }
            }
        }
        val told = AlertTone.entries.associateWith { tone -> liveRegionOf("Alert_${tone.key}") }
        assertEquals(
            mapOf(
                AlertTone.Info to LiveRegionMode.Polite,
                AlertTone.Success to LiveRegionMode.Polite,
                AlertTone.Warning to LiveRegionMode.Polite,
                AlertTone.Danger to LiveRegionMode.Assertive,
                AlertTone.Primary to LiveRegionMode.Polite,
                AlertTone.Neutral to LiveRegionMode.Polite
            ),
            told
        )
        assertNull(liveRegionOf("Alert_standing"), "an alert that was told not to announce itself")
    }

    @Test
    fun an_alert_has_a_close_button_only_when_it_can_be_dismissed() = runComposeUiTest {
        var dismissible by mutableStateOf(false)
        setContent { TestTheme { InAColumn { Note(onDismiss = if (dismissible) ({}) else null) } } }
        onNodeWithTag(CLOSE).assertDoesNotExist()
        onNodeWithTag(ALERT).assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Dismiss))
        val without = bounds(ALERT)
        dismissible = true
        waitForIdle()
        onNodeWithTag(CLOSE).assert(hasContentDescription("Close"))
        onNodeWithTag(ALERT).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss))
        // The button takes its cross's room on the text's line, and the alert is no taller for it.
        assertEquals(without, bounds(ALERT), "the alert with a close button")
    }

    @Test
    fun the_close_button_is_named_in_the_theme_s_language() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Turkish) { Note(onDismiss = {}) } }
        onNodeWithTag(CLOSE).assert(hasContentDescription("Kapat"))
    }

    @Test
    fun the_close_button_dismisses_once_and_reports_the_tone_and_the_variant_and_never_the_text() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var dismissed = 0
        setContent {
            TestTheme(analytics = analytics) {
                PantrixAlert(
                    message = "Check the address",
                    tone = AlertTone.Danger,
                    variant = AlertVariant.Accent,
                    title = "Not sent",
                    onDismiss = { dismissed++ },
                    tagKey = "note"
                )
            }
        }
        assertTrue(
            analytics.events.none { it.component == "Alert" },
            "an alert that was only shown reported ${analytics.events}"
        )
        onNodeWithTag(CLOSE).performClick()
        assertEquals(1, dismissed)
        val reported = analytics.events.single { it.component == "Alert" }
        assertEquals("dismiss" to ALERT, reported.action to reported.testTag)
        assertEquals(mapOf("tone" to "Danger", "variant" to "Accent"), reported.props)
    }

    /** The cross is the alert's own button: its press is reported under the name the alert gives it. */
    @Test
    fun the_close_button_s_press_is_reported_under_the_alert_s_name_for_it() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { Note(onDismiss = {}) } }
        onNodeWithTag(CLOSE).performClick()
        assertEquals(listOf(CLOSE), analytics.eventsOf("IconButton").map { it.testTag })
    }

    /** A screen reader need not find the button: the alert itself can be dismissed, and says so the same way. */
    @Test
    fun a_screen_reader_s_dismiss_action_dismisses_as_the_button_does() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var dismissed = 0
        setContent { TestTheme(analytics = analytics) { Note(onDismiss = { dismissed++ }) } }
        onNodeWithTag(ALERT).performSemanticsAction(SemanticsActions.Dismiss)
        assertEquals(1, dismissed)
        assertEquals(listOf("dismiss"), analytics.eventsOf("Alert").map { it.action })
        // The action says that it was done: a screen reader tells its user so.
        val action = onNodeWithTag(ALERT).fetchSemanticsNode().config[SemanticsActions.Dismiss].action
        assertTrue(runOnUiThread { assertNotNull(action)() }, "the dismiss action says that nothing was done")
        assertEquals(2, dismissed)
    }

    /** The alert says what it is when it is dismissed, not what it was when it first appeared. */
    @Test
    fun a_dismissal_reports_the_tone_and_the_variant_the_alert_has_now() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var failed by mutableStateOf(false)
        setContent {
            TestTheme(analytics = analytics) {
                PantrixAlert(
                    message = MESSAGE,
                    tone = if (failed) AlertTone.Danger else AlertTone.Info,
                    variant = if (failed) AlertVariant.Outline else AlertVariant.Soft,
                    onDismiss = {},
                    tagKey = "note"
                )
            }
        }
        failed = true
        waitForIdle()
        onNodeWithTag(CLOSE).performClick()
        val reported = analytics.events.single { it.component == "Alert" }
        assertEquals(mapOf("tone" to "Danger", "variant" to "Outline"), reported.props)
    }

    /** Where the theme reports to can change under an alert that stays as it is: the dismissal goes there. */
    @Test
    fun a_dismissal_is_reported_to_where_the_theme_reports_now() = runComposeUiTest {
        val before = RecordingAnalytics()
        val after = RecordingAnalytics()
        var moved by mutableStateOf(false)
        setContent { TestTheme(analytics = if (moved) after else before) { Note(onDismiss = {}) } }
        moved = true
        waitForIdle()
        onNodeWithTag(CLOSE).performClick()
        val early = before.eventsOf("Alert")
        assertTrue(early.isEmpty(), "reported to where the theme reported before: $early")
        assertEquals(listOf("dismiss"), after.eventsOf("Alert").map { it.action })
    }

    /** The caller's latest callback is the one called: the one it gave first is not kept. */
    @Test
    fun a_dismissal_calls_what_the_caller_asks_for_now() = runComposeUiTest {
        val asked = mutableListOf<String>()
        var later by mutableStateOf(false)
        setContent {
            val first: () -> Unit = { asked += "first" }
            val second: () -> Unit = { asked += "second" }
            TestTheme { Note(onDismiss = if (later) second else first) }
        }
        later = true
        waitForIdle()
        onNodeWithTag(CLOSE).performClick()
        assertEquals(listOf("second"), asked)
    }

    /**
     * The cross ends at the alert's padding, in the middle of the text's first line, and the icon is in the middle of
     * that line too, whatever the title and the message under it make of the alert's height. The button is a small
     * one, and what of it hangs over the padding still takes a press.
     */
    @Test
    fun the_icon_and_the_cross_stand_on_the_first_line_at_the_alert_s_padding() = runComposeUiTest {
        var dismissed = 0
        setContent {
            TestTheme {
                InAColumn { PantrixAlert(message = LONG, title = TITLE, onDismiss = { dismissed++ }, tagKey = "note") }
            }
        }
        val padding = dp(AlertStyle.preset.padding)
        val alert = bounds(ALERT)
        val close = bounds(CLOSE)
        val firstLine = textBounds(TITLE).center.y
        assertEquals(padding + dp(CROSS) / 2, alert.right - close.center.x, HALF_A_PIXEL, "the cross")
        assertEquals(firstLine, close.center.y, HALF_A_PIXEL, "the cross's line")
        assertEquals(dp(CLOSE_BUTTON), close.width, "the button")
        val icon = assertNotNull(pixelsOf(ALERT).boundsOfTheIcon(padding.toInt()), "no icon is drawn")
        assertEquals(firstLine - alert.top, icon.center.y.toFloat(), ONE_PIXEL, "the icon's line")
        onNodeWithTag(CLOSE).performTouchInput { click(Offset(width - 2f, centerY)) }
        assertEquals(1, dismissed, "a press at the button's edge")
    }

    /** A larger type has taller lines: the icon and the cross go down with the first line's middle. */
    @Test
    fun the_icon_and_the_cross_follow_a_larger_type_down() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = LARGE_TYPE)) {
                    InAColumn { Note(message = SHORT, onDismiss = {}) }
                }
            }
        }
        val alert = bounds(ALERT)
        val text = textBounds(SHORT)
        assertEquals(1, onNodeWithText(SHORT, useUnmergedTree = true).textLayout().lineCount, "the lines")
        assertTrue(text.height > dp(ICON), "the line is no taller than the icon")
        assertEquals(text.center.y, bounds(CLOSE).center.y, HALF_A_PIXEL, "the cross")
        val icon = assertNotNull(pixelsOf(ALERT).boundsOfTheIcon(dp(PADDING).toInt()), "no icon is drawn")
        assertEquals(text.center.y - alert.top, icon.center.y.toFloat(), ONE_PIXEL, "the icon")
        // The line is the taller of the two now, and the alert is as tall as the line and its padding.
        assertEquals(dp(PADDING) * 2 + text.height, alert.height, HALF_A_PIXEL, "the alert")
    }

    @Test
    fun the_action_is_under_the_message_at_the_end_of_the_text_s_room() = runComposeUiTest {
        var pressed = 0
        setContent {
            TestTheme {
                InAColumn {
                    Note(
                        action = {
                            SmallButton(text = "Later", key = "later", onClick = {})
                            SmallButton(text = "Retry", key = "retry", onClick = { pressed++ })
                        },
                        onDismiss = {}
                    )
                }
            }
        }
        val alert = bounds(ALERT)
        val message = textBounds(MESSAGE)
        val later = bounds("Button_later")
        val retry = bounds("Button_retry")
        // The message's line is as tall as an icon, the message in its middle. The actions come the gap under it,
        // as tall as they are drawn: the room a finger needs around a small button takes none in the alert.
        val underTheLine = (dp(ICON) - message.height) / 2 + dp(GAP_OVER_THE_ACTION)
        assertEquals(underTheLine, retry.top - message.bottom, HALF_A_PIXEL, "under the message")
        // The text's room ends the gap before the cross, and the last action ends with it.
        val room = bounds(CLOSE).center.x - dp(CROSS) / 2 - dp(GAP)
        assertEquals(room, retry.right, HALF_A_PIXEL, "the last action's end")
        assertEquals(dp(BETWEEN_ACTIONS), retry.left - later.right, HALF_A_PIXEL, "between the actions")
        assertEquals(later.top, retry.top, "the actions' line")
        assertEquals(dp(PADDING), alert.bottom - retry.bottom, HALF_A_PIXEL, "under the actions")
        onNodeWithTag("Button_retry").performClick()
        assertEquals(1, pressed)
    }

    /** A link given as the action keeps a node of its own in the alert, found by its tag, and is followed there. */
    @Test
    fun a_link_in_the_action_keeps_its_own_node() = runComposeUiTest {
        var followed = 0
        setContent {
            TestTheme {
                InAColumn {
                    Note(action = { PantrixLink(text = "Enter the code", onClick = { followed++ }, tagKey = "code") })
                }
            }
        }
        onNodeWithTag("Link_code").assertExists()
        onNodeWithTag("Link_code").performClick()
        assertEquals(1, followed)
        val words = onNodeWithTag(ALERT).fetchSemanticsNode().config
            .getOrElse(SemanticsProperties.Text) { emptyList() }
            .joinToString(" ") { it.text }
        assertTrue("Enter the code" !in words, "the link is heard apart from the alert's words: $words")
    }

    /**
     * A small button is lower than the room a finger needs. In the action row it takes the room it is drawn in and no
     * more, so the alert ends its padding under the button. A finger still reaches it from the room around: a touch
     * in the alert's padding under it, or just over it, presses it.
     */
    @Test
    fun an_action_takes_the_room_it_is_drawn_in_and_a_finger_reaches_it_from_around() = runComposeUiTest {
        var pressed = 0
        setContent {
            TestTheme {
                InAColumn { Note(action = { SmallButton(text = "Retry", key = "retry", onClick = { pressed++ }) }) }
            }
        }
        val padding = dp(AlertStyle.preset.padding)
        val retry = bounds("Button_retry")
        assertEquals(dp(SMALL_BUTTON), retry.height, HALF_A_PIXEL, "the button")
        assertEquals(padding, bounds(ALERT).bottom - retry.bottom, HALF_A_PIXEL, "under the action")
        // Inside the room a finger is given, and outside the button as it is drawn.
        val reach = (dp(PantrixPlatform().minTouchTarget) - retry.height) / 2
        assertTrue(reach >= 1f, "the button is as tall as a finger's room")
        onNodeWithTag("Button_retry").performTouchInput { click(Offset(centerX, height + reach / 2)) }
        assertEquals(1, pressed, "a touch under the button")
        onNodeWithTag("Button_retry").performTouchInput { click(Offset(centerX, -reach / 2)) }
        assertEquals(2, pressed, "a touch over the button")
    }

    /**
     * An action placed at the end stands beside the text, the gap before the cross, in the middle of the alert's
     * height; the text breaks its lines in the room the action leaves, and the alert grows with the text, the
     * padding under it.
     */
    @Test
    fun an_action_at_the_end_stands_beside_the_text_in_the_alert_s_middle() = runComposeUiTest {
        var pressed = 0
        setContent {
            TestTheme {
                InAColumn {
                    Note(
                        message = LONG,
                        action = { SmallButton(text = "Retry", key = "retry", onClick = { pressed++ }) },
                        onDismiss = {},
                        actionPlacement = AlertActionPlacement.End
                    )
                }
            }
        }
        val alert = bounds(ALERT)
        val text = textBounds(LONG)
        val retry = bounds("Button_retry")
        assertEquals(bounds(CLOSE).center.x - dp(CROSS) / 2 - dp(GAP), retry.right, HALF_A_PIXEL, "before the cross")
        assertTrue(text.right <= retry.left - dp(GAP) + HALF_A_PIXEL, "the text ends the gap before the action")
        assertEquals(dp(PADDING) + dp(ICON) + dp(GAP), text.left - alert.left, HALF_A_PIXEL, "the text's start")
        assertTrue(onNodeWithText(LONG, useUnmergedTree = true).textLayout().lineCount > 1, "the message's lines")
        assertEquals(dp(PADDING), alert.bottom - text.bottom, HALF_A_PIXEL, "under the text")
        assertEquals(alert.center.y, retry.center.y, HALF_A_PIXEL, "the action in the alert's middle")
        onNodeWithTag("Button_retry").performClick()
        assertEquals(1, pressed)
    }

    /**
     * A style's own icon size draws the icon at it, and the text's first line as tall: an alert of a small type with
     * a small icon is no taller than its line and its padding.
     */
    @Test
    fun a_style_s_icon_size_draws_the_icon_and_the_first_line_at_it() = runComposeUiTest {
        setContent {
            TestTheme {
                InAColumn { Note(style = AlertStyle(iconSize = IconSizeRole.Medium), onDismiss = {}) }
            }
        }
        val alert = bounds(ALERT)
        val text = textBounds(MESSAGE)
        assertEquals(dp(PADDING) + dp(SMALL_ICON) + dp(GAP), text.left - alert.left, HALF_A_PIXEL, "the text's start")
        assertEquals(dp(PADDING) * 2 + maxOf(dp(SMALL_ICON), text.height), alert.height, ONE_PIXEL, "the alert")
        assertEquals(text.center.y, bounds(CLOSE).center.y, ONE_PIXEL, "the cross on the first line")
    }

    /**
     * A line lower than the action at the end stands level with it: the text, its icon and the cross are in the
     * middle of the alert's height, and the alert is as tall as the action and its padding.
     */
    @Test
    fun a_line_lower_than_an_action_at_the_end_is_level_with_it() = runComposeUiTest {
        setContent {
            TestTheme {
                InAColumn {
                    Note(
                        style = AlertStyle(iconSize = IconSizeRole.Small),
                        action = { SmallButton(text = "Retry", key = "retry", onClick = {}) },
                        onDismiss = {},
                        actionPlacement = AlertActionPlacement.End
                    )
                }
            }
        }
        val alert = bounds(ALERT)
        val retry = bounds("Button_retry")
        assertTrue(textBounds(MESSAGE).height < retry.height, "the line is lower than the action")
        assertEquals(dp(PADDING) * 2 + retry.height, alert.height, HALF_A_PIXEL, "the alert")
        assertEquals(alert.center.y, textBounds(MESSAGE).center.y, ONE_PIXEL, "the text")
        assertEquals(alert.center.y, bounds(CLOSE).center.y, ONE_PIXEL, "the cross")
    }

    /** Right to left, an action at the end stands at the left, after the cross. */
    @Test
    fun right_to_left_an_action_at_the_end_is_at_the_left() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                InAColumn {
                    Note(
                        action = { SmallButton(text = "Retry", key = "retry", onClick = {}) },
                        actionPlacement = AlertActionPlacement.End
                    )
                }
            }
        }
        assertEquals(dp(PADDING), bounds("Button_retry").left - bounds(ALERT).left, HALF_A_PIXEL, "at the left")
        assertTrue(bounds("Button_retry").right < textBounds(MESSAGE).left, "before the text, read from the right")
    }

    /** A short action and a tall one share a line, as the parts of a toolbar do. */
    @Test
    fun actions_of_two_heights_are_centred_on_one_line() = runComposeUiTest {
        setContent {
            TestTheme {
                InAColumn {
                    Note(
                        action = {
                            Box(Modifier.size(SHORT_ACTION).testTag("short"))
                            SmallButton(text = "Retry", key = "retry", onClick = {})
                        }
                    )
                }
            }
        }
        // What takes no press is a part of the alert to a screen reader: it is found among the alert's own parts.
        val short = onNodeWithTag("short", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue(short.height < bounds("Button_retry").height, "the two are as tall as each other")
        assertEquals(bounds("Button_retry").center.y, short.center.y, HALF_A_PIXEL, "the short action's middle")
    }

    @Test
    fun right_to_left_the_icon_is_at_the_right_and_the_cross_at_the_left() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Arabic) { InAColumn { Note(onDismiss = {}) } } }
        val alert = bounds(ALERT)
        val text = textBounds(MESSAGE)
        assertEquals(dp(PADDING) + dp(ICON) + dp(GAP), alert.right - text.right, HALF_A_PIXEL, "the text")
        assertEquals(dp(PADDING) + dp(CROSS) / 2, bounds(CLOSE).center.x - alert.left, HALF_A_PIXEL, "the cross")
    }

    @Test
    fun a_denser_screen_has_less_room_in_an_alert_and_a_call_s_own_style_goes_over_the_theme_s() = runComposeUiTest {
        val compact = PantrixDensity.Compact
        setContent {
            TestTheme(density = compact) {
                InAColumn {
                    Note()
                    Note(style = AlertStyle(padding = OWN_PADDING, contentGap = OWN_GAP), key = "own")
                }
            }
        }
        val alert = bounds(ALERT)
        assertEquals(dp(PADDING) * compact.scale * 2 + dp(ICON), alert.height, HALF_A_PIXEL, "the denser alert")
        val own = bounds("Alert_own")
        val text = textBoundsIn("Alert_own")
        // A call's own style is under the density, as every style is.
        val padding = dp(OWN_PADDING) * compact.scale
        assertEquals(padding * 2 + dp(ICON), own.height, HALF_A_PIXEL, "the alert with its own padding")
        assertEquals(padding + dp(ICON) + dp(OWN_GAP) * compact.scale, text.left - own.left, HALF_A_PIXEL, "its gap")
    }

    /**
     * The room across and the room over and under what an alert holds can differ: each given goes before the one
     * padding, and the one left out stays the padding. The cross keeps to the room across, as the text does.
     */
    @Test
    fun a_style_s_room_across_and_room_over_and_under_go_before_its_padding() = runComposeUiTest {
        setContent {
            TestTheme {
                InAColumn {
                    Note(style = AlertStyle(horizontalPadding = OWN_GAP, verticalPadding = OWN_PADDING), key = "both")
                    Note(style = AlertStyle(verticalPadding = OWN_PADDING), key = "tall", onDismiss = {})
                }
            }
        }
        val both = bounds("Alert_both")
        assertEquals(dp(OWN_PADDING) * 2 + dp(ICON), both.height, HALF_A_PIXEL, "over and under")
        val text = textBoundsIn("Alert_both")
        assertEquals(dp(OWN_GAP) + dp(ICON) + dp(GAP), text.left - both.left, HALF_A_PIXEL, "across")
        val tall = bounds("Alert_tall")
        assertEquals(dp(OWN_PADDING) * 2 + dp(ICON), tall.height, HALF_A_PIXEL, "the tall alert")
        val cross = bounds("AlertClose_tall").center.x + dp(CROSS) / 2
        assertEquals(dp(PADDING), tall.right - cross, HALF_A_PIXEL, "the padding across, which is left as it is")
    }

    /** The alert's bounds in the root. */
    private fun ComposeUiTest.bounds(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    /** Where the text [text] is, in the root. */
    private fun ComposeUiTest.textBounds(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** Where the message is inside the alert tagged [tag], where the page has the same message twice. */
    private fun ComposeUiTest.textBoundsIn(tag: String): Rect {
        val alert = onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        return alert.children.first { it.config.getOrNull(SemanticsProperties.Text) != null }.boundsInRoot
    }

    private fun ComposeUiTest.liveRegionOf(tag: String): LiveRegionMode? =
        onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.LiveRegion)

    private fun ComposeUiTest.pixelsOf(tag: String): PixelMap = onNodeWithTag(tag).captureToImage().toPixelMap()

    /** A length in pixels, at the test's density. */
    private fun ComposeUiTest.dp(value: Dp): Float = with(density) { value.toPx() }
}

/** An alert with an icon and one line of text, tagged `Alert_<key>`. */
@Composable
private fun Note(
    message: String = MESSAGE,
    style: AlertStyle? = null,
    action: (@Composable RowScope.() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    actionPlacement: AlertActionPlacement = AlertActionPlacement.Under,
    key: String = "note"
) {
    PantrixAlert(
        message = message,
        action = action,
        onDismiss = onDismiss,
        style = style,
        actionPlacement = actionPlacement,
        tagKey = key
    )
}

/** A small button, as an alert's action is, tagged `Button_<key>`. */
@Composable
private fun SmallButton(
    text: String,
    key: String,
    onClick: () -> Unit
) {
    PantrixButton(text = text, onClick = onClick, size = ButtonSize.Small, tagKey = key)
}

/** A column of a known width, for alerts to fill. */
@Composable
private fun InAColumn(content: @Composable () -> Unit) {
    Column(Modifier.width(COLUMN)) { content() }
}

/** The pixels of an image, row by row. */
private fun PixelMap.all(): List<Color> = region(0, 0, width, height)

/**
 * The same picture, pixel by pixel: within a step of each channel, which an edge's smoothing gives a picture drawn in
 * a layer of its own, as the alert's icon is.
 */
private fun assertSamePicture(
    expected: List<Color>,
    actual: List<Color>,
    message: String
) {
    assertEquals(expected.size, actual.size, "$message: the size")
    val off = expected.indices.filterNot { expected[it].isCloseTo(actual[it]) }
    assertTrue(off.isEmpty(), "$message: ${off.size} pixels differ")
}

/** The pixels where an alert of the Android preset has its icon: the padding in from the start and the top. */
private fun PixelMap.iconOf(): List<Color> =
    region(ANDROID_PADDING_PX, ANDROID_PADDING_PX, ANDROID_PADDING_PX + ICON_PX, ANDROID_PADDING_PX + ICON_PX)

private fun PixelMap.region(
    left: Int,
    top: Int,
    right: Int,
    bottom: Int
): List<Color> = (top until bottom).flatMap { y -> (left until right).map { x -> this[x, y] } }

/**
 * Where the icon is drawn in an alert whose padding is [padding] pixels: what is not the alert's fill in the icon's
 * column, which the text does not reach.
 */
private fun PixelMap.boundsOfTheIcon(padding: Int): IntRect? = boundsOfAnythingBut(
    backdrop = this[width / 2, 1],
    within = IntRect(padding, 0, padding + ICON_PX, height)
)

private const val ALERT = "Alert_note"
private const val CLOSE = "AlertClose_note"
private const val TITLE = "Saved"
private const val SHORT = "Sent"
private const val MESSAGE = "The file was saved"
private const val LONG = "The file was saved to the shared folder, where everyone on the team can open it and change it"

/** A fill and a mark of the test's own, so that an icon drawn beside the alert is drawn on the same ground. */
private val PLAIN = AlertColors(container = OWN_PURPLE, content = OWN_AMBER, accent = OWN_TEAL)

/** The Android preset, which the tests that name no platform run in. */
private val PADDING = 12.dp
private val GAP = 8.dp
private const val ANDROID_PADDING_PX = 12
private const val ICON_PX = 24

/** The icon, the small close button and its cross, and a small button as it is drawn. */
private val ICON = 24.dp
private val SMALL_ICON = 16.dp
private val CLOSE_BUTTON = 32.dp
private val CROSS = 20.dp
private val SMALL_BUTTON = 32.dp

/** A tone's name as a tag has it. */
private val AlertTone.key: String get() = name.lowercase()

/** The room under the title, over the actions and between two of them. */
private val GAP_UNDER_THE_TITLE = 4.dp
private val GAP_OVER_THE_ACTION = 8.dp
private val BETWEEN_ACTIONS = 8.dp

private val COLUMN = 320.dp
private val SHORT_ACTION = 10.dp
private val OWN_PADDING = 20.dp
private val OWN_GAP = 16.dp
private const val LARGE_TYPE = 2f
private const val HALF_A_PIXEL = 0.5f
private const val ONE_PIXEL = 1f

/** An alert of [variant] whose message holds a plain link, then one with a colour of its own. */
@Composable
private fun LinkedAlert(variant: AlertVariant) {
    PantrixAlert(
        message = buildAnnotatedString {
            withLink(LinkAnnotation.Url("https://example.com/plain")) { append("Plain") }
            append(" and ")
            val own = TextLinkStyles(SpanStyle(color = OWN_TEAL))
            withLink(LinkAnnotation.Url("https://example.com/own", styles = own)) { append("own") }
        },
        variant = variant,
        tagKey = "note"
    )
}
