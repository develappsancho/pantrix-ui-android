package com.pantrixui.android.components.elements.checkbox

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.selection.ControlPosition
import com.pantrixui.android.components.elements.selection.SelectionRow
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.style.toShape

/**
 * A checkbox: a box that is checked or not, and the label it is the box of.
 *
 * The box, the label and the supporting text are one target. A press anywhere on them toggles the box, since on a
 * phone the words are most of what a finger can hit, and a screen reader hears one checkbox, named by its label,
 * that says whether it is checked. The box stands on the label's first line, however many lines the label and the
 * supporting text run to. The row takes the theme's touch target, small as the box is.
 *
 * Without [onCheckedChange] the checkbox is read-only: it takes no press and no focus, and still says its name and
 * its state. [error] turns the box and the supporting text to the danger role and is announced. Checking and
 * unchecking draw the tick on and off while the fill fades in and out: at once under reduced motion.
 *
 * @param checked whether the box is checked.
 * @param onCheckedChange called with the value the user asks for, the opposite of [checked]. The checkbox changes
 *   nothing by itself: it is checked when [checked] says so. Null makes it read-only.
 * @param modifier the row's modifier.
 * @param enabled whether the checkbox can be toggled. One that cannot is drawn in the disabled colours and says so.
 * @param label the text beside the box: part of the target, and the checkbox's name for a screen reader.
 * @param supportingText help under the label, in a smaller type: the message, while [error] is true.
 * @param error whether the value is wrong: the box and the supporting text turn to the danger role, and a screen
 *   reader is told the input is invalid.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this checkbox's own colours: the ones it sets, with the theme's for the rest. A disabled box and one in
 *   error keep the theme's.
 * @param contentDescription what a screen reader says for the checkbox: its name where it has no [label], as in a
 *   table's row, or in place of the label.
 * @param interactionSource the checkbox's interactions, hoisted. It keeps a source of its own when this is null.
 * @param controlPosition where the box stands: before the label, as a list of choices has it, or after it. After it,
 *   the box is at the end of the width the row is given, `Modifier.fillMaxWidth()` lining it up with the others, or
 *   right after the label where the row is given none; the label wraps in what the box leaves.
 * @param tagKey the checkbox's automation key: the row is `Checkbox_<tagKey>`. A toggle is reported as a `Checkbox`
 *   event that carries the state the box had, and never its label.
 */
@PantrixComponent(
    name = "Checkbox",
    category = "elements",
    description = "A two-state checkbox with a label, supporting text and an error state, controlled or bound to a " +
        "form's field.",
    keywords = ["tick", "agree", "opt in", "consent", "boolean", "terms"]
)
@PantrixExample(
    title = "Controlled",
    code = """
var subscribed by rememberSaveable { mutableStateOf(false) }
PantrixCheckbox(
    checked = subscribed,
    onCheckedChange = { subscribed = it },
    label = stringResource(R.string.subscribe),
    supportingText = stringResource(R.string.once_a_week),
    tagKey = "subscribe"
)
"""
)
@PantrixExample(
    title = "Consent, bound to a form's field",
    code = """
val form = rememberFormState()
val terms = form.field("terms", initial = false, Rules.mustBeTrue(stringResource(R.string.terms_required)))
PantrixCheckbox(field = terms, label = stringResource(R.string.accept_terms))
"""
)
@PantrixExample(
    title = "Without a label, in a table's row",
    code = """
PantrixCheckbox(
    checked = order.id in selected,
    onCheckedChange = { onSelect(order.id, it) },
    contentDescription = stringResource(R.string.select_order, order.number),
    tagKey = "order_" + order.id
)
"""
)
@PantrixExample(
    title = "In colours of its own",
    code = """
val success = PantrixTheme.colors.success
PantrixCheckbox(
    checked = organic,
    onCheckedChange = { organic = it },
    label = stringResource(R.string.organic_only),
    colors = CheckboxColors(checked = success.color, checkmark = success.onColor),
    tagKey = "organic_only"
)
"""
)
@Composable
public fun PantrixCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    style: CheckboxStyle? = null,
    colors: CheckboxColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    controlPosition: ControlPosition = ControlPosition.Start,
    tagKey: String? = null
) {
    PantrixTriStateCheckbox(
        state = if (checked) ToggleableState.On else ToggleableState.Off,
        onClick = onCheckedChange?.let { change -> { change(!checked) } },
        modifier = modifier,
        enabled = enabled,
        label = label,
        supportingText = supportingText,
        error = error,
        style = style,
        colors = colors,
        contentDescription = contentDescription,
        tagKey = tagKey,
        interactionSource = interactionSource,
        controlPosition = controlPosition
    )
}

/**
 * A checkbox bound to a form's field: its value, its error and its name come from [field].
 *
 * A toggle changes the field and marks it touched, so a rule's message shows after the first toggle, or when the
 * form is submitted, and not on a form nobody has touched. While the field is in error the message takes the place of
 * [supportingText], rather than standing beside it. The field's id is the checkbox's automation key, `Checkbox_<id>`,
 * and the form can send the focus here when it is submitted with this field in error.
 *
 * It is an overload of its own and not a parameter of the controlled form, so that a value and a field cannot both
 * be given.
 *
 * @param field the field the checkbox shows and changes.
 * @param modifier the row's modifier.
 * @param enabled whether the checkbox can be toggled.
 * @param label the text beside the box: part of the target, and the checkbox's name for a screen reader.
 * @param supportingText help under the label, while the field has no error to show there.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this checkbox's own colours: the ones it sets, with the theme's for the rest. A disabled box and one in
 *   error keep the theme's.
 * @param contentDescription what a screen reader says for the checkbox where it has no [label], or in place of it.
 * @param controlPosition where the box stands: before the label, as a list of choices has it, or after it. After it,
 *   the box is at the end of the width the row is given, `Modifier.fillMaxWidth()` lining it up with the others, or
 *   right after the label where the row is given none; the label wraps in what the box leaves.
 */
@Composable
public fun PantrixCheckbox(
    field: FormField<Boolean>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    supportingText: String? = null,
    style: CheckboxStyle? = null,
    colors: CheckboxColors? = null,
    contentDescription: String? = null,
    controlPosition: ControlPosition = ControlPosition.Start
) {
    PantrixCheckbox(
        checked = field.value,
        onCheckedChange = { value ->
            field.onValueChange(value)
            field.onFocusLost()
        },
        modifier = modifier.focusRequester(field.focusRequester),
        enabled = enabled,
        label = label,
        supportingText = field.error ?: supportingText,
        error = field.error != null,
        style = style,
        colors = colors,
        contentDescription = contentDescription,
        tagKey = field.id,
        controlPosition = controlPosition
    )
}

/**
 * A checkbox with a third state: checked, not checked, or some of both.
 *
 * The third state is what a "select all" shows over a list that is partly selected. It draws a dash, and a screen
 * reader hears it as itself and not as unchecked. What a press leads to is the caller's to say: [onClick] only asks.
 * In everything else it is [PantrixCheckbox]: one target with its label, on the label's first line, read-only
 * without a callback.
 *
 * @param state checked, not checked, or indeterminate.
 * @param onClick called when the user presses the checkbox. Null makes it read-only.
 * @param modifier the row's modifier.
 * @param enabled whether the checkbox can be pressed. One that cannot is drawn in the disabled colours and says so.
 * @param label the text beside the box: part of the target, and the checkbox's name for a screen reader.
 * @param supportingText help under the label, in a smaller type: the message, while [error] is true.
 * @param error whether the value is wrong: the box and the supporting text turn to the danger role, and a screen
 *   reader is told the input is invalid.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this checkbox's own colours: the ones it sets, with the theme's for the rest. A disabled box and one in
 *   error keep the theme's.
 * @param contentDescription what a screen reader says for the checkbox where it has no [label], or in place of it.
 * @param interactionSource the checkbox's interactions, hoisted. It keeps a source of its own when this is null.
 * @param controlPosition where the box stands: before the label, as a list of choices has it, or after it. After it,
 *   the box is at the end of the width the row is given, `Modifier.fillMaxWidth()` lining it up with the others, or
 *   right after the label where the row is given none; the label wraps in what the box leaves.
 * @param tagKey the checkbox's automation key: the row is `Checkbox_<tagKey>`.
 */
@PantrixComponent(
    name = "TriStateCheckbox",
    category = "elements",
    description = "A checkbox that can also be indeterminate, for a select-all over rows that are partly selected.",
    keywords = ["indeterminate", "select all", "partial selection", "mixed state", "tri-state"]
)
@PantrixExample(
    title = "Select all",
    code = """
val state = when (selected.size) {
    0 -> ToggleableState.Off
    rows.size -> ToggleableState.On
    else -> ToggleableState.Indeterminate
}
PantrixTriStateCheckbox(
    state = state,
    onClick = { selected = if (state == ToggleableState.On) emptySet() else rows.toSet() },
    label = stringResource(R.string.select_all),
    tagKey = "select_all"
)
"""
)
@PantrixExample(
    title = "A summary that cannot be pressed",
    code = """PantrixTriStateCheckbox(state = ToggleableState.Indeterminate, onClick = null, label = summary)"""
)
@Composable
public fun PantrixTriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    style: CheckboxStyle? = null,
    colors: CheckboxColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    controlPosition: ControlPosition = ControlPosition.Start,
    tagKey: String? = null
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val theme = PantrixTheme.colors
    val own = colors.orTheme()
    val strings = PantrixTheme.strings
    val tag = rememberPantrixTestTag("Checkbox", tagKey = tagKey)
    val toggle = if (onClick == null) null else rememberToggle(onClick, state, tag)
    val boxColors = remember(theme, own, enabled, error) { BoxColors.of(theme, own, enabled, error) }
    val pressed = pantrixPressIndicationWithColor(theme.onSurface)
    val toggled = if (toggle == null) {
        Modifier
    } else {
        Modifier
            .underAPointer(source, theme.onSurface)
            .triStateToggleable(state, source, pressed, enabled, Role.Checkbox, toggle)
    }

    val resolved = PantrixTheme.style(CheckboxStyle, style)
    SelectionRow(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("Checkbox", contentDescription ?: label.orEmpty())
            .checkContrast("Checkbox") {
                if (!enabled) return@checkContrast emptyList()
                listOf(
                    ContrastPair("edge on its ground", boxColors.edge, Color.Transparent, ContrastNeed.Mark),
                    ContrastPair("checked on its ground", boxColors.fill, Color.Transparent, ContrastNeed.Mark),
                    ContrastPair("checkmark on checked", boxColors.mark, boxColors.fill, ContrastNeed.Mark)
                )
            }
            // The room a finger needs, around a box far smaller than it. A press beside the row still reaches it.
            .minTouchTarget(PantrixTheme.platform.minTouchTarget)
            .then(toggled)
            .checkboxSemantics(state, strings, enabled, error, contentDescription)
            .padding(PantrixTheme.spacing.xs),
        label = label,
        supportingText = supportingText,
        enabled = enabled,
        error = error,
        labelStyle = resolved.labelled(),
        supportingStyle = resolved.supporting(),
        controlPosition = controlPosition
    ) {
        CheckboxBox(
            state = state,
            colors = boxColors,
            style = resolved,
            interactionSource = source
        )
    }
}

/**
 * The box: its fill, its edge, and the tick or the dash on it.
 *
 * The fill fades while the tick is drawn on or off and the dash grows or shrinks, all three at the theme's fast
 * duration, so that a box being unchecked shows its tick leaving. The values are read while drawing, so a change
 * redraws the box and recomposes nothing. The focus ring goes around the box, not the row.
 */
@Composable
private fun CheckboxBox(
    state: ToggleableState,
    colors: BoxColors,
    style: CheckboxStyle,
    interactionSource: InteractionSource
) {
    val motion = PantrixTheme.motion
    val platform = PantrixTheme.platform
    val shape = style.shape.toShape()
    val spec = tween<Float>(motion.duration(motion.fast), easing = motion.standardEasing.curve)
    val filled by animateFloatAsState(if (state == ToggleableState.Off) 0f else 1f, spec, label = "CheckboxFill")
    val ticked by animateFloatAsState(if (state == ToggleableState.On) 1f else 0f, spec, label = "CheckboxTick")
    val dashed by animateFloatAsState(
        targetValue = if (state == ToggleableState.Indeterminate) 1f else 0f,
        animationSpec = spec,
        label = "CheckboxDash"
    )
    Box(
        modifier = Modifier
            .size(style.size)
            .focusRing(interactionSource, shape, focusRingWhereItStands(), platform.focusRingWidth)
            .drawWithCache {
                val stroke = style.strokeWidth.toPx()
                val check = style.checkStrokeWidth.takeOrElse { style.strokeWidth }.toPx()
                val box = shape.createOutline(size, layoutDirection, this)
                // The edge is drawn inside the box, so that the box is as large as its style says with its edge.
                val edgeSize = Size(size.width - stroke, size.height - stroke)
                val edge = edgeShape(shape, inset = stroke / 2).createOutline(edgeSize, layoutDirection, this)
                onDrawBehind {
                    drawOutline(box, colors.fill, alpha = if (colors.alwaysFilled) 1f else filled)
                    // Lines of no width are none: Compose would draw them a hairline wide.
                    if (stroke > 0f) {
                        translate(left = stroke / 2, top = stroke / 2) {
                            drawOutline(edge, colors.edgeAt(filled), style = Stroke(stroke))
                        }
                    }
                    if (check > 0f) {
                        drawTick(colors.mark, ticked, check)
                        drawDash(colors.mark, dashed, check)
                    }
                }
            }
    )
}

/**
 * A checkbox's box by itself, in the theme's colours, for a row that is the checkbox: an option of a list that takes
 * several choices, a node of a tree. It takes no press, no focus and no room of a finger's, and tells a screen reader
 * nothing: the row does all four.
 */
@Composable
internal fun CheckboxMark(
    state: ToggleableState,
    enabled: Boolean
) {
    val theme = PantrixTheme.colors
    val own = (null as CheckboxColors?).orTheme()
    val colors = remember(theme, own, enabled) { BoxColors.of(theme, own, enabled, error = false) }
    CheckboxBox(
        state = state,
        colors = colors,
        style = PantrixTheme.style(CheckboxStyle),
        // A source of its own, which nothing writes to: the box draws no focus ring, the row has the row's.
        interactionSource = remember { MutableInteractionSource() }
    )
}

/**
 * What a press does: it is felt and reported, by the state the box had, and then asks [onClick].
 */
@Composable
private fun rememberToggle(
    onClick: () -> Unit,
    state: ToggleableState,
    tag: String?
): () -> Unit {
    val analytics = PantrixTheme.analytics
    val haptics = PantrixTheme.haptics
    val screen = LocalTestScope.current
    val currentOnClick by rememberUpdatedState(onClick)
    val currentState by rememberUpdatedState(state)
    return remember(tag, screen, analytics, haptics) {
        {
            haptics.perform(if (currentState == ToggleableState.On) HapticType.ToggleOff else HapticType.ToggleOn)
            analytics.track(
                PantrixUiEvent(
                    component = "Checkbox",
                    action = "toggle",
                    testTag = tag,
                    screen = screen,
                    props = mapOf("state" to currentState.name)
                )
            )
            currentOnClick()
        }
    }
}

/**
 * What a screen reader hears: one checkbox, named by what is written beside it or by [contentDescription], with its
 * state in the theme's language. It is set here and not left to the toggle, so that a checkbox that cannot be
 * pressed says as much as one that can.
 */
private fun Modifier.checkboxSemantics(
    state: ToggleableState,
    strings: PantrixStrings,
    enabled: Boolean,
    error: Boolean,
    contentDescription: String?
): Modifier = semantics(mergeDescendants = true) {
    role = Role.Checkbox
    toggleableState = state
    stateDescription = when (state) {
        ToggleableState.On -> strings.on
        ToggleableState.Off -> strings.off
        ToggleableState.Indeterminate -> strings.indeterminate
    }
    if (!enabled) disabled()
    if (error) this.error(strings.invalidInput)
    if (contentDescription != null) this.contentDescription = contentDescription
}

/**
 * What a box is drawn in.
 *
 * @property fill The box's fill when it is checked or indeterminate.
 * @property edge The box's edge when it is not checked.
 * @property mark The tick's and the dash's colour: the one paired with [fill].
 * @property alwaysFilled Whether the box is filled when it is not checked too, as a disabled one is.
 */
private class BoxColors(
    val fill: Color,
    val edge: Color,
    val mark: Color,
    val alwaysFilled: Boolean
) {
    /** The edge's colour in a box [filled] this far: it turns into the fill's as the fill comes in. */
    fun edgeAt(filled: Float): Color = if (alwaysFilled) edge else lerp(edge, fill, filled)

    companion object {
        /**
         * The colours of a box in the state it is in. Each fill has the mark of its own role: the danger role's
         * content colour on a box in error, not the primary role's. The checkbox's [own] colours are those of a box
         * that can be toggled and is not in error.
         */
        fun of(
            theme: PantrixColors,
            own: CheckboxColors,
            enabled: Boolean,
            error: Boolean
        ): BoxColors = when {
            !enabled -> BoxColors(theme.disabledContainer, theme.disabledContent, theme.disabledContent, true)
            error -> BoxColors(theme.danger.color, theme.danger.color, theme.danger.onColor, false)
            else -> BoxColors(own.checked, own.border, own.checkmark, false)
        }
    }
}

/**
 * [shape] with its corners smaller by [inset] pixels: the line down the middle of an edge drawn inside the box, whose
 * outer side then has the box's own corners. A shape without corners of its own is used as it is.
 */
private fun CacheDrawScope.edgeShape(
    shape: Shape,
    inset: Float
): Shape {
    if (shape !is CornerBasedShape) return shape

    fun CornerSize.smaller(): CornerSize = CornerSize((toPx(size, this@edgeShape) - inset).coerceAtLeast(0f))
    return shape.copy(
        topStart = shape.topStart.smaller(),
        topEnd = shape.topEnd.smaller(),
        bottomEnd = shape.bottomEnd.smaller(),
        bottomStart = shape.bottomStart.smaller()
    )
}

/**
 * Draws the tick as far along as [progress] says, so that it is written on and off.
 *
 * Its two strokes are two lines with round ends, which make its corner round: the corner is drawn by the ends of the
 * two lines and not by a join, whatever paint the drawing is given.
 */
private fun DrawScope.drawTick(
    color: Color,
    progress: Float,
    stroke: Float
) {
    if (progress <= 0f) return
    val start = Offset(size.width * TICK_START_X, size.height * TICK_START_Y)
    val corner = Offset(size.width * TICK_CORNER_X, size.height * TICK_CORNER_Y)
    val end = Offset(size.width * TICK_END_X, size.height * TICK_END_Y)
    val down = (corner - start).getDistance()
    val up = (end - corner).getDistance()
    val drawn = (down + up) * progress
    drawLine(color, start, lerp(start, corner, (drawn / down).coerceAtMost(1f)), stroke, StrokeCap.Round)
    if (drawn > down) drawLine(color, corner, lerp(corner, end, (drawn - down) / up), stroke, StrokeCap.Round)
}

/** Draws the dash of an indeterminate box, growing from the box's middle as far as [progress] says. */
private fun DrawScope.drawDash(
    color: Color,
    progress: Float,
    stroke: Float
) {
    if (progress <= 0f) return
    val half = size.width * (HALF - DASH_INSET) * progress
    val middle = Offset(size.width / 2, size.height / 2)
    drawLine(color, middle - Offset(half, 0f), middle + Offset(half, 0f), stroke, StrokeCap.Round)
}

/** How far the dash stops from each side of the box, as a share of the box's width. */
private const val DASH_INSET = 0.25f
private const val HALF = 0.5f

/** The tick's three points, as shares of the box's width and height. */
private const val TICK_START_X = 0.22f
private const val TICK_START_Y = 0.52f
private const val TICK_CORNER_X = 0.42f
private const val TICK_CORNER_Y = 0.72f
private const val TICK_END_X = 0.78f
private const val TICK_END_Y = 0.32f
