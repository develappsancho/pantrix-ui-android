package com.pantrixui.android.components.common

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.pantrixui.android.foundation.analytics.LocalPantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.diagnostics.LocalPantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.android.foundation.testing.LocalTestTagPolicy
import com.pantrixui.android.foundation.testing.TestTagPolicy

/**
 * Whether what is composed here is a copy that is only measured and never placed: a column's cells measured for their
 * width, a row's items measured for where it folds. An overlay in such a copy stays closed, though its caller says it
 * is shown: the copy's menu would open beside the real one, at the window's corner, and answer a press.
 */
internal val LocalMeasuredCopy: ProvidableCompositionLocal<Boolean> = staticCompositionLocalOf { false }

/**
 * A copy of [content] that is measured and never placed: a screen reader, a test, the diagnostics and the app's
 * analytics never meet it. Its tags are off, so that a control the caller tagged is not counted twice; its overlays
 * stay closed ([LocalMeasuredCopy]); and what it would report, an overlay's opening among it, is reported nowhere.
 */
@Composable
internal fun MeasuredCopy(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalMeasuredCopy provides true,
        LocalTestTagPolicy provides TestTagPolicy.Off,
        LocalPantrixDiagnostics provides PantrixDiagnostics.Off,
        LocalPantrixAnalytics provides PantrixAnalytics.NoOp
    ) {
        Box(Modifier.clearAndSetSemantics {}) { content() }
    }
}
