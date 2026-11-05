package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A link on its own: it runs its action or opens its address, reports which kind it is without the address, and
 * disabled still looks like a link.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class LinkTest {
    @Test
    fun a_click_runs_the_action_and_is_reported_as_internal() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var clicks = 0
        setContent {
            TestTheme(analytics = analytics) {
                PantrixLink(text = "Forgot your password?", onClick = { clicks++ }, tagKey = "forgot")
            }
        }
        onNodeWithTag("Link_forgot").performClick()
        assertEquals(1, clicks)
        val event = analytics.events.single()
        assertEquals(listOf("Link", "click", "Link_forgot"), listOf(event.component, event.action, event.testTag))
        assertEquals(mapOf("external" to "false"), event.props)
    }

    @Test
    fun a_link_to_an_address_opens_it_and_reports_it_as_external_without_the_address() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val opened = mutableListOf<String>()
        val handler = object : UriHandler {
            override fun openUri(uri: String) {
                opened += uri
            }
        }
        setContent {
            TestTheme(analytics = analytics) {
                CompositionLocalProvider(LocalUriHandler provides handler) {
                    PantrixLink(text = "Privacy policy", url = "https://example.com/privacy", tagKey = "privacy")
                }
            }
        }
        onNodeWithTag("Link_privacy").performClick()
        assertEquals(listOf("https://example.com/privacy"), opened)
        assertEquals(mapOf("external" to "true"), analytics.events.single().props)
    }

    @Test
    fun an_address_nothing_can_open_is_let_go_and_the_app_goes_on() = runComposeUiTest {
        var asked = 0
        val handler = object : UriHandler {
            override fun openUri(uri: String) {
                asked++
                throw IllegalArgumentException("Can't open $uri.")
            }
        }
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalUriHandler provides handler) {
                    PantrixLink(text = "Open the app", url = "unknown-scheme://home", tagKey = "app")
                }
            }
        }
        onNodeWithTag("Link_app").performClick()
        onNodeWithTag("Link_app").performClick()
        assertEquals(2, asked)
    }

    @Test
    fun a_disabled_link_does_nothing() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var clicks = 0
        setContent {
            TestTheme(analytics = analytics) {
                PantrixLink(text = "Not available yet", onClick = { clicks++ }, enabled = false, tagKey = "later")
            }
        }
        onNodeWithTag("Link_later").assertIsNotEnabled().performClick()
        assertEquals(0, clicks)
        assertTrue(analytics.events.isEmpty(), "a disabled link reported ${analytics.events}")
    }

    @Test
    fun a_disabled_link_keeps_its_underline_in_the_disabled_colour() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                PantrixLink(text = "Not available yet", onClick = {}, enabled = false)
            }
        }
        val style = onNodeWithText("Not available yet").textLayout().layoutInput.style
        assertEquals(TextDecoration.Underline, style.textDecoration)
        assertEquals(colors.textDisabled, style.color)
    }

    @Test
    fun an_enabled_link_is_underlined_in_the_primary_colour() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                PantrixLink(text = "Forgot your password?", onClick = {})
            }
        }
        val text = onNodeWithText("Forgot your password?").textLayout().layoutInput.text
        assertTrue(
            text.spanStyles.any {
                it.item.textDecoration == TextDecoration.Underline && it.item.color == colors.primary.color
            },
            "no underline in the primary colour among ${text.spanStyles.map { it.item }}"
        )
    }

    /** A link on its own is set in the type a text has by itself: beside a text, it is as large as the text. */
    @Test
    fun a_link_given_no_style_is_set_in_the_type_a_text_has_by_itself() = runComposeUiTest {
        lateinit var label: TextStyle
        setContent {
            TestTheme {
                label = PantrixTheme.typography.label
                Column {
                    PantrixText(text = "Beside")
                    PantrixLink(text = "Action", onClick = {})
                    PantrixLink(text = "Address", url = "https://example.com")
                }
            }
        }
        val beside = onNodeWithText("Beside").textLayout().layoutInput.style
        listOf("Action", "Address").forEach { text ->
            val link = onNodeWithText(text).textLayout().layoutInput.style
            assertEquals(label.fontSize to label.lineHeight, link.fontSize to link.lineHeight, "the type of $text")
            assertEquals(beside.fontSize, link.fontSize, "$text, beside a text of no style")
        }
    }

    /**
     * A link is as wide as it is written and starts where a text over it starts: only the height of the touch
     * target is kept in the layout. A touch beside a short link still reaches it, within the theme's target.
     */
    @Test
    fun a_short_link_starts_where_the_text_over_it_starts_and_a_touch_beside_it_reaches_it() = runComposeUiTest {
        var clicks = 0
        setContent {
            TestTheme {
                Column(Modifier.padding(40.dp)) {
                    PantrixText(text = "Go", tagKey = "over")
                    PantrixLink(text = "Go", onClick = { clicks++ }, tagKey = "go")
                }
            }
        }
        val over = onNodeWithTag("Text_over").getBoundsInRoot()
        val link = onNodeWithTag("Link_go").getBoundsInRoot()
        assertEquals(over.left, link.left, "where the link starts")
        assertEquals(over.right, link.right, "where the link ends: as wide as it is written")
        assertEquals(48.dp, link.bottom - link.top, "as tall as a touch target")
        // Written in the middle of that height.
        val written = onNode(hasText("Go") and hasAnyAncestor(hasTestTag("Link_go"))).getBoundsInRoot()
        val above = (written.top - link.top).value
        val under = (link.bottom - written.bottom).value
        assertTrue(abs(above - under) <= 1f, "the link's text has $above over it and $under under it")
        // The link is far narrower than 48dp: a finger 10dp past its end is within its target, and 40dp past is not.
        onNodeWithTag("Link_go").performTouchInput { click(Offset(width + 10.dp.toPx(), centerY)) }
        assertEquals(1, clicks)
        onNodeWithTag("Link_go").performTouchInput { click(Offset(width + 40.dp.toPx(), centerY)) }
        assertEquals(1, clicks)
    }

    @Test
    fun a_link_in_small_type_still_takes_the_platform_touch_target() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixLink(
                    text = "Help",
                    onClick = {},
                    style = PantrixTheme.typography.caption,
                    tagKey = "help"
                )
            }
        }
        onNodeWithTag("Link_help").assertHeightIsAtLeast(48.dp)
    }
}
