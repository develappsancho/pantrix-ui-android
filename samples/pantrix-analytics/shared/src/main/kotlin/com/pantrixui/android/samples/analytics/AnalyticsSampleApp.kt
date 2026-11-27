package com.pantrixui.android.samples.analytics

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.foundation.testing.TestTagPolicy
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

/**
 * The sample's app: [SampleScreen] in a Pantrix theme whose analytics is a [ProductAnalytics] with the checkout's plan.
 *
 * It is themed as a release build is: Pantrix puts no tags in the semantics tree (`TestTagPolicy.Off`), and the plan
 * still tells the components apart by their tags, which their events carry either way. What waits is sent when the app
 * goes into the background, where there may be no other chance.
 */
@Composable
fun AnalyticsSampleApp() {
    var online by remember { mutableStateOf(true) }
    val payloads = remember { MutableStateFlow(emptyList<String>()) }
    val scope = rememberCoroutineScope()
    val analytics = remember(scope) {
        ProductAnalytics(
            plan = CHECKOUT_PLAN,
            transport = LogTransport(online = { online }) { json ->
                payloads.update { (it + json).takeLast(KEPT_PAYLOADS) }
            },
            clock = Clock.System,
            scope = scope,
            policy = SAMPLE_POLICY
        )
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { scope.launch { analytics.flush() } }
    val sent by payloads.collectAsState()
    SampleTheme(analytics) {
        SampleScreen(
            analytics = analytics,
            online = online,
            onOnlineChange = { online = it },
            payloads = sent,
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(PantrixTheme.spacing.xl)
        )
    }
}

/**
 * The sample's theme: Pantrix's, reporting to [analytics], and keeping its tags out of the semantics tree as a release
 * build does (`TestTagPolicy.Off`), over a surface that fills the window.
 */
@Composable
internal fun SampleTheme(
    analytics: ProductAnalytics,
    content: @Composable () -> Unit
) {
    PantrixTheme(analytics = analytics, testTagPolicy = TestTagPolicy.Off) {
        PantrixSurface(modifier = Modifier.fillMaxSize(), shape = PantrixTheme.shapes.none) { content() }
    }
}

/** How many of the batches that got to the product the app keeps to show. */
private const val KEPT_PAYLOADS = 5
