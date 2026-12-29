package com.pantrixui.android.samples.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.data.codeblock.PantrixCodeBlock
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/**
 * The sample's screen: a checkout, and beside it what its connector made of the events the checkout's components
 * reported. In a narrow window the two stand one under the other.
 *
 * @param analytics the connector the screen's theme reports to: its log is shown here, and its consent is set here.
 * @param online whether the sample's network is there.
 * @param onOnlineChange what the network's switch asks for.
 * @param payloads the JSON of the batches that got to the product, the latest last.
 */
@Composable
fun SampleScreen(
    analytics: ProductAnalytics,
    online: Boolean,
    onOnlineChange: (Boolean) -> Unit,
    payloads: List<String>,
    modifier: Modifier = Modifier
) {
    val spacing = PantrixTheme.spacing
    val promoCode = rememberTextFieldState()
    val order = remember(promoCode) { Order(promoCode) }
    if (PantrixTheme.window.widthClass == WindowWidthClass.Compact) {
        Column(
            modifier = modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing.xl)
        ) {
            Checkout(order)
            WhatTheProductHears(analytics, online, onOnlineChange, payloads)
        }
    } else {
        Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(spacing.xl)) {
            Checkout(order, Modifier.weight(1f).verticalScroll(rememberScrollState()))
            WhatTheProductHears(
                analytics,
                online,
                onOnlineChange,
                payloads,
                Modifier.weight(1f).verticalScroll(rememberScrollState())
            )
        }
    }
}

/**
 * What is ordered: how many, how it is shipped and the promo code. It is held above the checkout, which stands in one
 * place in a narrow window and in another in a wide one: a device that is unfolded keeps the order.
 */
@Stable
private class Order(val promoCode: TextFieldState) {
    var quantity by mutableIntStateOf(1)
    var shipping by mutableStateOf(STANDARD)
    val total: Int get() = quantity * PRICE + if (shipping == EXPRESS) EXPRESS_PRICE else 0
}

/** A checkout of one product: how many, how it is shipped, a promo code and the pay button. */
@Composable
private fun Checkout(
    order: Order,
    modifier: Modifier = Modifier
) {
    val spacing = PantrixTheme.spacing
    TestScope(CHECKOUT) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
            PantrixText(text = "Checkout", style = PantrixTheme.typography.headline, role = TextRole.Heading(level = 1))
            PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Outlined) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        PantrixText(text = "Pantrix Starter Kit")
                        PantrixText(
                            text = "€$PRICE each",
                            style = PantrixTheme.typography.footnote,
                            color = PantrixTheme.colors.textSecondary
                        )
                    }
                    PantrixIconButton(
                        imageVector = PantrixIcons.Minus,
                        contentDescription = "One fewer",
                        onClick = { order.quantity-- },
                        enabled = order.quantity > 1,
                        tagKey = "less"
                    )
                    PantrixText(text = "${order.quantity}", modifier = Modifier.padding(horizontal = spacing.sm))
                    PantrixIconButton(
                        imageVector = PantrixIcons.Plus,
                        contentDescription = "One more",
                        onClick = { order.quantity++ },
                        tagKey = "more"
                    )
                }
            }
            PantrixSegmentButton(
                options = SHIPPING,
                selected = order.shipping,
                onSelect = { order.shipping = it },
                tagKey = "shipping"
            )
            PantrixTextField(
                state = order.promoCode,
                label = "Promo code",
                modifier = Modifier.fillMaxWidth(),
                tagKey = "promo"
            )
            PantrixButton(
                text = "Pay €${order.total}",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                tagKey = "pay"
            )
        }
    }
}

/**
 * What the product hears: the user's consent, the sample's network, what waits to be sent and a button that sends it,
 * the connector's log, the latest first, and the last batch that got to the product, as the JSON its servers receive.
 */
@Composable
private fun WhatTheProductHears(
    analytics: ProductAnalytics,
    online: Boolean,
    onOnlineChange: (Boolean) -> Unit,
    payloads: List<String>,
    modifier: Modifier = Modifier
) {
    val spacing = PantrixTheme.spacing
    val scope = rememberCoroutineScope()
    val log by analytics.log.collectAsState()
    val waiting by analytics.waitingEvents.collectAsState()
    var consent by remember { mutableStateOf(analytics.consent) }
    TestScope(PANEL) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(spacing.md)) {
            PantrixText(
                text = "What the product hears",
                style = PantrixTheme.typography.title,
                role = TextRole.Heading(level = 2)
            )
            PantrixSwitchButton(
                checked = consent == Consent.Granted,
                onCheckedChange = { yes ->
                    consent = if (yes) Consent.Granted else Consent.Denied
                    analytics.consent = consent
                },
                label = "Analytics consent",
                tagKey = "consent"
            )
            PantrixSwitchButton(
                checked = online,
                onCheckedChange = onOnlineChange,
                label = "Network",
                tagKey = "network"
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                PantrixText(text = "$waiting waiting", modifier = Modifier.weight(1f))
                PantrixButton(
                    text = "Send now",
                    onClick = { scope.launch { analytics.flush() } },
                    variant = ButtonVariant.Outline,
                    tagKey = "send_now"
                )
            }
            log.asReversed().take(SHOWN_OUTCOMES).forEach { outcome ->
                PantrixText(text = outcome.line(), style = PantrixTheme.typography.footnote)
            }
            payloads.lastOrNull()?.let { json ->
                PantrixCodeBlock(code = pretty(json), title = "Last batch sent", language = "json", tagKey = "payload")
            }
        }
    }
}

/** [outcome] in one line of the log. */
private fun Outcome.line(): String = when (this) {
    is Outcome.NotCollected -> "not collected · ${event.component} ${event.action} · no consent"
    is Outcome.Waiting -> "waiting · ${event.written()}"
    is Outcome.Sent -> "sent · ${batch.size} ${if (batch.size == 1) "event" else "events"}"
    is Outcome.Failed -> "send failed · $size waiting · again in $retryIn"
    is Outcome.Overflowed -> "dropped, the oldest of a full queue · ${event.name}"
    is Outcome.Withdrawn -> "dropped · $count waiting · consent taken back"
}

/** The event's name and what it tells. */
private fun ProductEvent.written(): String =
    if (properties.isEmpty()) name else properties.entries.joinToString(prefix = "$name {", postfix = "}")

/** [json] laid out on lines, as a person reads it. */
private fun pretty(json: String): String =
    PRETTY.encodeToString(JsonElement.serializer(), Json.parseToJsonElement(json))

private val PRETTY = Json { prettyPrint = true }

/** How the product is shipped: its segment's key is what goes with the plan's event. */
private val SHIPPING = listOf(
    SegmentOption(value = STANDARD, label = "Standard · free", tagKey = STANDARD),
    SegmentOption(value = EXPRESS, label = "Express · €$EXPRESS_PRICE", tagKey = EXPRESS)
)

private const val STANDARD = "standard"
private const val EXPRESS = "express"
private const val PRICE = 49
private const val EXPRESS_PRICE = 9

/** The panel's name, as its components' tags start. */
private const val PANEL = "Analytics"

/** How many outcomes the panel shows. */
private const val SHOWN_OUTCOMES = 12
