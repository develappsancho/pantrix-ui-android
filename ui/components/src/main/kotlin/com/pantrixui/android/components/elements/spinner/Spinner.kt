package com.pantrixui.android.components.elements.spinner

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor

/**
 * A spinning arc that says something is in progress, [size] square; it keeps still when the system asks for reduced
 * motion. Drawn in [color], or else the content colour of where it sits, as in a solid button, or the primary colour:
 * the theme's own grounds give no content colour, so on the page, on a surface and in a card it is the brand's.
 * [contentDescription] reaches screen readers as a polite live region; pass null inside something that already says it
 * is loading.
 *
 * @param modifier the spinner's modifier.
 * @param size the spinner's width and height: the theme's `SpinnerStyle` unless given, 18dp.
 * @param color the arc's colour, or else the content colour of where it sits, or else the theme's `primary`.
 * @param contentDescription what a screen reader is told, politely: the strings' `loading` unless given; null to say
 *   nothing.
 * @param tagKey the spinner's automation key: the spinner is `Spinner_<tagKey>`, and without one a key of where it is
 *   called. Visible text is never the key.
 */
@PantrixComponent(
    name = "Spinner",
    category = "elements",
    description = "A spinning arc for work in progress, announced as a polite live region; it keeps still under " +
        "reduced motion.",
    keywords = ["loading", "progress indicator", "activity indicator", "busy", "indeterminate progress", "loader"]
)
@PantrixExample(
    title = "Loading a page",
    code = """
Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    PantrixSpinner(size = PantrixTheme.spacing.xxl, tagKey = "orders_loading")
}
"""
)
@PantrixExample(
    title = "Inside something that already says it is loading",
    code = """PantrixSpinner(size = PantrixTheme.spacing.lg, contentDescription = null)"""
)
@Composable
public fun PantrixSpinner(
    modifier: Modifier = Modifier,
    size: Dp = PantrixTheme.style(SpinnerStyle).size,
    color: Color = Color.Unspecified,
    contentDescription: String? = PantrixTheme.strings.loading,
    tagKey: String? = null
) {
    val resolved = color.takeOrElse {
        LocalPantrixContentColor.current.takeOrElse { PantrixTheme.colors.primary.color }
    }
    val motion = PantrixTheme.motion
    val rotation = if (motion.reduceMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "PantrixSpinner")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = FULL_TURN,
            animationSpec = infiniteRepeatable(
                animation = tween(SPIN_DURATION_MS, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "PantrixSpinnerAngle"
        )
        angle
    }
    val tag = rememberPantrixTestTag("Spinner", tagKey = tagKey)

    Canvas(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("Spinner", contentDescription)
            .size(size)
            .semantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                    liveRegion = LiveRegionMode.Polite
                }
            }
    ) {
        // Stroke scales with the spinner so a 16dp one in a button and a 48dp one in an empty
        // state read as the same weight.
        val stroke = this.size.minDimension / STROKE_RATIO
        drawArc(
            color = resolved,
            startAngle = rotation,
            sweepAngle = SWEEP_DEGREES,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
            topLeft = Offset(x = stroke / 2, y = stroke / 2),
            size = Size(
                width = this.size.width - stroke,
                height = this.size.height - stroke
            )
        )
    }
}

private const val FULL_TURN = 360f
private const val SWEEP_DEGREES = 270f
private const val SPIN_DURATION_MS = 900
private const val STROKE_RATIO = 9f
