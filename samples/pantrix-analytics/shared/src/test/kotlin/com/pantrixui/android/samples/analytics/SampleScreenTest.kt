package com.pantrixui.android.samples.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.adaptive.LocalPantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.testing.PantrixTestTheme
import com.pantrixui.android.testing.TestClock
import com.pantrixui.android.testing.onPantrixNode
import kotlinx.coroutines.Dispatchers
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * The sample as a user meets it: what the checkout's components report reaches the product under the plan's names,
 * what is typed in the promo code goes nowhere, and the app, which keeps its tags out of the semantics tree as a
 * release build does, still tells its components apart.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SampleScreenTest {
    @Test
    fun the_checkout_s_presses_reach_the_product_by_the_plan_s_names() = runComposeUiTest {
        val sent = mutableListOf<ProductEvent>()
        setContent {
            val analytics = connector(sent)
            PantrixTestTheme(analytics = analytics) {
                SampleScreen(analytics = analytics, online = true, onOnlineChange = {}, payloads = emptyList())
            }
        }
        onPantrixNode("IconButton", "more", scope = CHECKOUT).performClick()
        onNodeWithText("Express · €9").performClick()
        onPantrixNode("TextField", "promo", scope = CHECKOUT).requestFocus().performTextInput(PROMO_CODE)
        onPantrixNode("Button", "pay", scope = CHECKOUT).performClick()
        onPantrixNode("Button", "send_now", scope = "Analytics").performClick()
        waitForIdle()
        assertEquals(
            listOf(
                "quantity_increased" to emptyMap(),
                "shipping_chosen" to mapOf("segment" to "express"),
                "promo_code_focused" to emptyMap(),
                "checkout_pay_tapped" to mapOf("variant" to "Solid")
            ),
            sent.filter { it.name != GENERIC_EVENT }.map { it.name to it.properties }
        )
        assertTrue(sent.isNotEmpty() && PROMO_CODE !in jsonOf(sent), "the promo code was sent: ${jsonOf(sent)}")
    }

    /**
     * The app's theme keeps Pantrix's tags out of the semantics tree, and its pay button still reaches the product as
     * the plan's event: the tags its components know go with their events either way.
     */
    @Test
    fun the_app_keeps_its_tags_out_of_the_tree_and_still_names_its_events() = runComposeUiTest {
        val sent = mutableListOf<ProductEvent>()
        setContent {
            val analytics = connector(sent)
            PantrixTestTheme {
                SampleTheme(analytics) {
                    SampleScreen(analytics = analytics, online = true, onOnlineChange = {}, payloads = emptyList())
                }
            }
        }
        val tagged = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.TestTag), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .map { it.config[SemanticsProperties.TestTag] }
        assertTrue(tagged.none { it.startsWith("$CHECKOUT.") }, "a component was tagged in the tree: $tagged")
        onNodeWithText("Pay €49").performClick()
        onNodeWithText("Send now").performClick()
        waitForIdle()
        assertEquals(listOf("checkout_pay_tapped"), sent.map { it.name }.filter { it != GENERIC_EVENT })
    }

    /** The order stays as the window gets wider and the checkout moves to the panel's side, as a phone is unfolded. */
    @Test
    fun the_order_stays_as_the_window_gets_wider() = runComposeUiTest {
        var width by mutableStateOf(400.dp)
        setContent {
            val analytics = connector(mutableListOf())
            PantrixTestTheme(analytics = analytics) {
                CompositionLocalProvider(LocalPantrixWindow provides PantrixWindow(DpSize(width, 800.dp))) {
                    SampleScreen(analytics = analytics, online = true, onOnlineChange = {}, payloads = emptyList())
                }
            }
        }
        onPantrixNode("IconButton", "more", scope = CHECKOUT).performClick()
        onNodeWithText("Express · €9").performClick()
        onPantrixNode("TextField", "promo", scope = CHECKOUT).performTextInput(PROMO_CODE)
        onNodeWithText("Pay €107").assertExists()
        width = 1200.dp
        waitForIdle()
        onNodeWithText("Pay €107").assertExists()
        onNodeWithText(PROMO_CODE).assertExists()
    }

    /** A connector with consent given, which sends to [sent] on the screen's own thread, at once. */
    @Composable
    private fun connector(sent: MutableList<ProductEvent>): ProductAnalytics {
        val scope = rememberCoroutineScope()
        return remember {
            ProductAnalytics(
                plan = CHECKOUT_PLAN,
                transport = Transport { batch ->
                    sent += batch
                    true
                },
                clock = TestClock(AT),
                scope = scope,
                policy = SendPolicy(batch = 50, every = 1.hours, capacity = 100),
                sendOn = Dispatchers.Unconfined
            ).also { it.consent = Consent.Granted }
        }
    }
}

/** What is typed in the promo code: in nothing that is sent. */
private const val PROMO_CODE = "SPRING-4093"

private val AT = Instant.parse("2026-10-24T09:00:00Z")
