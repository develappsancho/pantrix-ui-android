package com.pantrixui.android.components.elements.switchbutton

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.boundTo
import com.pantrixui.android.components.elements.selection.ControlPosition
import com.pantrixui.android.components.elements.selection.SelectionRow
import com.pantrixui.android.components.elements.selection.touchTargetOf
import com.pantrixui.android.foundation.a11y.focusRing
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

/**
 * A switch: a setting that is on or off and takes effect at once, and the label it is the switch of.
 *
 * The track, the label and the supporting text are one target. A press anywhere on them turns the switch, since on a
 * phone the words are most of what a finger can hit, and a screen reader hears one switch, named by its label, that
 * says whether it is on. The track stands on the label's first line, however many lines the label and the supporting
 * text run to. The row takes the theme's touch target, small as the track is.
 *
 * The thumb can be dragged as well. Let go past the middle of the track, it turns the switch on, and short of the
 * middle it turns it off: a thumb let go on the side it started from settles back and nothing is reported. The drag
 * runs with the reading direction, so right to left the on end is the left one, the end a press sends the thumb to.
 * A press, a key and a drag change the switch in one way, with one haptic and one event.
 *
 * The thumb slides, and the track turns to the primary role's colour with it, wherever the thumb is: under a finger
 * that drags it too. Both happen at once under reduced motion.
 *
 * Without [onCheckedChange] the switch is read-only: it takes no press, no drag, no focus and no touch target, and
 * still says its name and its state. [error] turns the supporting text to the danger role and is announced. The switch
 * itself keeps its colours: a switch is a setting, and an answer that can be wrong belongs to a checkbox.
 *
 * @param checked whether the switch is on.
 * @param onCheckedChange called with the value the user asks for, the opposite of [checked]. The switch changes
 *   nothing by itself: it is on when [checked] says so. Null makes it read-only.
 * @param modifier the row's modifier.
 * @param enabled whether the switch can be turned. One that cannot is drawn in the disabled colours and says so.
 * @param label the text beside the track: part of the target, and the switch's name for a screen reader.
 * @param supportingText help under the label, in a smaller type: the message, while [error] is true.
 * @param error whether the value is wrong: the supporting text turns to the danger role, and a screen reader is told
 *   the input is invalid.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this switch's own colours: the ones it sets, with the theme's for the rest. A disabled switch keeps
 *   the theme's.
 * @param contentDescription what a screen reader says for the switch: its name where it has no [label], as in a row
 *   of the app's own that has the words elsewhere, or in place of the label.
 * @param interactionSource the switch's interactions, hoisted: its presses, its drags and its focus. It keeps a
 *   source of its own when this is null.
 * @param labelStyle the type the label is set in: the theme's `label` unless given. The track stands on its first line
 *   at any size. A colour in it is the label's while the switch is enabled; a disabled switch writes it in the
 *   disabled colour.
 * @param controlPosition where the track stands: before the label, or after it, as a settings screen has it. After
 *   it, the track is at the end of the width the row is given, `Modifier.fillMaxWidth()` lining it up with the
 *   others, or right after the label where the row is given none; the label wraps in what the track leaves.
 * @param tagKey the switch's automation key: the row is `SwitchButton_<tagKey>`. A change is reported as a
 *   `SwitchButton` event that carries the new value, and never its label.
 */
@PantrixComponent(
    name = "SwitchButton",
    category = "elements",
    description = "An on/off setting that takes effect at once, with a label, supporting text and a thumb that can " +
        "be dragged, controlled or bound to a form's field.",
    keywords = ["toggle", "on off", "setting", "preference", "flag"]
)
@PantrixExample(
    title = "Controlled",
    code = """
var notifications by rememberSaveable { mutableStateOf(true) }
PantrixSwitchButton(
    checked = notifications,
    onCheckedChange = { notifications = it },
    label = stringResource(R.string.notifications),
    supportingText = stringResource(R.string.notifications_help),
    tagKey = "notifications"
)
"""
)
@PantrixExample(
    title = "Bound to a form's field",
    code = """
val form = rememberFormState()
val marketing = form.field("marketing", initial = false)
PantrixSwitchButton(field = marketing, label = stringResource(R.string.marketing_emails))
"""
)
@PantrixExample(
    title = "Without a label, at the end of a row that has the words",
    code = """
Row(verticalAlignment = Alignment.CenterVertically) {
    PantrixText(text = stringResource(R.string.wifi), modifier = Modifier.weight(1f))
    PantrixSwitchButton(
        checked = wifi,
        onCheckedChange = onWifiChange,
        contentDescription = stringResource(R.string.wifi),
        tagKey = "wifi"
    )
}
"""
)
@PantrixExample(
    title = "In colours of its own",
    code = """
val success = PantrixTheme.colors.success
PantrixSwitchButton(
    checked = batterySaver,
    onCheckedChange = { batterySaver = it },
    label = stringResource(R.string.battery_saver),
    colors = SwitchColors(checkedTrack = success.color, checkedThumb = success.onColor),
    tagKey = "battery_saver"
)
"""
)
@Composable
public fun PantrixSwitchButton(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    style: SwitchStyle? = null,
    colors: SwitchColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    labelStyle: TextStyle = PantrixTheme.typography.label,
    controlPosition: ControlPosition = ControlPosition.Start,
    tagKey: String? = null
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val tag = rememberPantrixTestTag("SwitchButton", tagKey = tagKey)
    val change = if (onCheckedChange == null) null else rememberChange(onCheckedChange, tag)
    val pressed = pantrixPressIndicationWithColor(PantrixTheme.colors.onSurface)
    val toggled = if (change == null) {
        Modifier
    } else {
        Modifier
            .underAPointer(source, PantrixTheme.colors.onSurface)
            .toggleable(checked, source, pressed, enabled, Role.Switch, change)
    }

    SelectionRow(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("SwitchButton", contentDescription ?: label.orEmpty())
            .touchTargetOf(change)
            .then(toggled)
            .switchSemantics(checked, PantrixTheme.strings, enabled, error, contentDescription)
            // Room for the focus ring, which is drawn outside the track, and the room a checkbox has around its box.
            .padding(PantrixTheme.spacing.xs),
        label = label,
        supportingText = supportingText,
        enabled = enabled,
        error = error,
        labelStyle = labelStyle,
        controlPosition = controlPosition
    ) {
        SwitchTrack(
            checked = checked,
            onChange = change.takeIf { enabled },
            enabled = enabled,
            style = PantrixTheme.style(SwitchStyle, style),
            colors = colors,
            interactionSource = source
        )
    }
}

/**
 * A switch bound to a form's field: its value, its error and its name come from [field].
 *
 * A change sets the field and marks it touched, so a rule's message shows after the first change, or when the form
 * is submitted, and not on a form nobody has touched. While the field is in error the message takes the place of
 * [supportingText], rather than standing beside it. The field's id is the switch's automation key,
 * `SwitchButton_<id>`, and the form can send the focus here when it is submitted with this field in error.
 *
 * It is an overload of its own and not a parameter of the controlled form, so that a value and a field cannot both
 * be given.
 *
 * @param field the field the switch shows and changes.
 * @param modifier the row's modifier.
 * @param enabled whether the switch can be turned.
 * @param label the text beside the track: part of the target, and the switch's name for a screen reader.
 * @param supportingText help under the label, while the field has no error to show there.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this switch's own colours: the ones it sets, with the theme's for the rest. A disabled switch keeps
 *   the theme's.
 * @param contentDescription what a screen reader says for the switch where it has no [label], or in place of it.
 * @param labelStyle the type the label is set in: the theme's `label` unless given.
 * @param controlPosition where the track stands: before the label, or after it, as a settings screen has it. After
 *   it, the track is at the end of the width the row is given, `Modifier.fillMaxWidth()` lining it up with the
 *   others, or right after the label where the row is given none; the label wraps in what the track leaves.
 */
@Composable
public fun PantrixSwitchButton(
    field: FormField<Boolean>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    supportingText: String? = null,
    style: SwitchStyle? = null,
    colors: SwitchColors? = null,
    contentDescription: String? = null,
    labelStyle: TextStyle = PantrixTheme.typography.label,
    controlPosition: ControlPosition = ControlPosition.Start
) {
    PantrixSwitchButton(
        checked = field.value,
        onCheckedChange = { value ->
            field.onValueChange(value)
            field.onFocusLost()
        },
        modifier = modifier.boundTo(field),
        enabled = enabled,
        label = label,
        supportingText = field.error ?: supportingText,
        error = field.error != null,
        style = style,
        colors = colors,
        contentDescription = contentDescription,
        tagKey = field.id,
        labelStyle = labelStyle,
        controlPosition = controlPosition
    )
}

/**
 * The track and the thumb on it: drawn by where the thumb is, and dragged along.
 *
 * The thumb's place and its size are read while drawing, so a slide, a drag and a press redraw the track and
 * recompose nothing. The focus ring goes around the track, not the row.
 *
 * @param onChange what a drag that ends on the other side asks for, or null for a track that cannot be dragged:
 *   read-only, or disabled.
 */
@Composable
private fun SwitchTrack(
    checked: Boolean,
    onChange: ((Boolean) -> Unit)?,
    enabled: Boolean,
    style: SwitchStyle,
    colors: SwitchColors?,
    interactionSource: MutableInteractionSource
) {
    val theme = PantrixTheme.colors
    val motion = PantrixTheme.motion
    val platform = PantrixTheme.platform
    val own = colors.orTheme(thumbAlwaysLight = style.thumbAlwaysLight == true)
    val trackColors = remember(theme, own, enabled) { TrackColors.of(theme, own, enabled) }
    val place = remember { ThumbPlace(checked) }
    val pressed by interactionSource.collectIsPressedAsState()
    val dragged by interactionSource.collectIsDraggedAsState()
    val held = onChange != null && (pressed || dragged)
    val thumbSize by animateDpAsState(
        targetValue = style.thumbSize(held, checked),
        animationSpec = tween(motion.duration(motion.fast), easing = motion.standardEasing.curve),
        label = "SwitchThumbSize"
    )

    LaunchedEffect(checked, place.dragging) {
        val spec = tween<Float>(motion.duration(motion.normal), easing = motion.standardEasing.curve)
        if (!place.dragging) place.slide.animateTo(if (checked) 1f else 0f, spec)
    }

    Box(
        modifier = Modifier
            .checkContrast("SwitchButton") {
                if (!enabled) return@checkContrast emptyList()
                // A thumb that is always white stands out from its track by its shadow, not its colour.
                val thumbs = style.thumbAlwaysLight != true
                listOfNotNull(
                    ContrastPair(
                        "uncheckedThumb on uncheckedTrack",
                        trackColors.thumbOff,
                        trackColors.off,
                        ContrastNeed.Mark
                    ).takeIf { thumbs },
                    ContrastPair(
                        "checkedThumb on checkedTrack",
                        trackColors.thumbOn,
                        trackColors.on,
                        ContrastNeed.Mark
                    ).takeIf { thumbs },
                    ContrastPair("checkedTrack on its ground", trackColors.on, Color.Transparent, ContrastNeed.Mark),
                    trackColors.edge?.let { edge ->
                        ContrastPair("border on its ground", edge, Color.Transparent, ContrastNeed.Mark)
                    }
                )
            }
            .size(style.trackWidth, style.trackHeight)
            .focusRing(interactionSource, CircleShape, focusRingWhereItStands(), platform.focusRingWidth)
            .thumbDrag(place, checked, onChange, style.trackWidth - style.trackHeight, interactionSource)
            .drawBehind { drawSwitch(style, trackColors, place.value, thumbSize.toPx(), shadowed = enabled) }
    )
}

/**
 * A switch's track by itself, in the theme's colours, for a row that is the switch: a setting in a list. It takes no
 * press, no drag, no focus and no room of a finger's, and tells a screen reader nothing: the row does all five.
 */
@Composable
internal fun SwitchMark(
    checked: Boolean,
    enabled: Boolean
) {
    SwitchTrack(
        checked = checked,
        onChange = null,
        enabled = enabled,
        style = PantrixTheme.style(SwitchStyle),
        colors = null,
        // A source of its own, which nothing writes to: the track draws no focus ring, the row has the row's.
        interactionSource = remember { MutableInteractionSource() }
    )
}

/**
 * Lets the thumb be dragged along the track, and asks for the side it is let go on.
 *
 * The drag takes the thumb over from where its slide has got to, and hands it back where the finger left it, so
 * the thumb never jumps. Past the middle is on. The thumb let go on the side the switch is on already asks for
 * nothing, and slides back.
 *
 * @param travel how far the thumb's middle goes from one end of the track to the other.
 */
@Composable
private fun Modifier.thumbDrag(
    place: ThumbPlace,
    checked: Boolean,
    onChange: ((Boolean) -> Unit)?,
    travel: Dp,
    interactionSource: MutableInteractionSource
): Modifier {
    val travelPx = with(LocalDensity.current) { travel.toPx() }
    val currentTravelPx by rememberUpdatedState(travelPx)
    val currentChecked by rememberUpdatedState(checked)
    val currentOnChange by rememberUpdatedState(onChange)
    val state = rememberDraggableState { delta ->
        if (currentTravelPx > 0f) place.dragged = (place.dragged + delta / currentTravelPx).coerceIn(0f, 1f)
    }
    return draggable(
        state = state,
        orientation = Orientation.Horizontal,
        enabled = onChange != null,
        interactionSource = interactionSource,
        // Towards on is towards the end of the line: the left, in a right-to-left layout.
        reverseDirection = LocalLayoutDirection.current == LayoutDirection.Rtl,
        onDragStarted = {
            place.dragged = place.slide.value
            place.dragging = true
        },
        onDragStopped = {
            val on = place.dragged >= DRAG_TURNS_ON_FROM
            place.slide.snapTo(place.dragged)
            place.dragging = false
            if (on != currentChecked) currentOnChange?.invoke(on)
        }
    )
}

/** What a change does, however it was asked for: it is felt and reported, by the new value, and given to the app. */
@Composable
private fun rememberChange(
    onCheckedChange: (Boolean) -> Unit,
    tag: String?
): (Boolean) -> Unit {
    val analytics = PantrixTheme.analytics
    val haptics = PantrixTheme.haptics
    val screen = LocalTestScope.current
    val currentOnCheckedChange by rememberUpdatedState(onCheckedChange)
    return remember(tag, screen, analytics, haptics) {
        { value ->
            haptics.perform(if (value) HapticType.ToggleOn else HapticType.ToggleOff)
            analytics.track(
                PantrixUiEvent(
                    component = "SwitchButton",
                    action = "toggle",
                    testTag = tag,
                    screen = screen,
                    props = mapOf("checked" to value.toString())
                )
            )
            currentOnCheckedChange(value)
        }
    }
}

/**
 * Where the thumb is along the track, from 0 at the off end to 1 at the on end: where its slide has got to, or where
 * a drag holds it.
 */
@Stable
private class ThumbPlace(checked: Boolean) {
    /** The slide to the side the switch is on. A drag takes over from it and hands back to it. */
    val slide: Animatable<Float, AnimationVector1D> = Animatable(if (checked) 1f else 0f)

    /** Whether a drag holds the thumb. */
    var dragging: Boolean by mutableStateOf(false)

    /** Where the drag holds it. */
    var dragged: Float by mutableFloatStateOf(0f)

    val value: Float get() = if (dragging) dragged else slide.value
}

/**
 * What a screen reader hears: one switch, named by what is written beside it or by [contentDescription], with its
 * state in the theme's language. It is set here and not left to the press, so that a switch that cannot be turned
 * says as much as one that can.
 */
internal fun Modifier.switchSemantics(
    checked: Boolean,
    strings: PantrixStrings,
    enabled: Boolean,
    error: Boolean,
    contentDescription: String?
): Modifier = semantics(mergeDescendants = true) {
    role = Role.Switch
    toggleableState = ToggleableState(checked)
    stateDescription = if (checked) strings.on else strings.off
    if (!enabled) disabled()
    if (error) this.error(strings.invalidInput)
    if (contentDescription != null) this.contentDescription = contentDescription
}

/**
 * What a track and its thumb are drawn in, at each end of the track. Between the ends the colours are between too,
 * so the track turns as the thumb moves.
 *
 * @property off The track's fill at the off end.
 * @property on The track's fill at the on end.
 * @property edge The edge of a track that is off, or null for a track that has none whatever its style says.
 * @property thumbOff The thumb's colour at the off end.
 * @property thumbOn The thumb's colour at the on end.
 */
private class TrackColors(
    val off: Color,
    val on: Color,
    val edge: Color?,
    val thumbOff: Color,
    val thumbOn: Color
) {
    fun fillAt(place: Float): Color = lerp(off, on, place)

    fun thumbAt(place: Float): Color = lerp(thumbOff, thumbOn, place)

    companion object {
        /**
         * The colours of a switch in the state it is in. One that can be turned is drawn in its [own]: by default a
         * tint of the border colour inside an edge of that colour while it is off, and the primary role's fill while
         * it is on. A disabled one is one fill and one thumb at both ends, without an edge: where the thumb is says
         * the rest.
         */
        fun of(
            theme: PantrixColors,
            own: SwitchColors,
            enabled: Boolean
        ): TrackColors = if (enabled) {
            TrackColors(
                off = own.uncheckedTrack,
                on = own.checkedTrack,
                edge = own.border,
                thumbOff = own.uncheckedThumb,
                thumbOn = own.checkedThumb
            )
        } else {
            TrackColors(
                off = theme.disabledContainer,
                on = theme.disabledContainer,
                edge = null,
                thumbOff = theme.disabledContent,
                thumbOn = theme.disabledContent
            )
        }
    }
}

/** The thumb's size in the state the switch is in: [held] is pressed or dragged. */
private fun SwitchStyle.thumbSize(
    held: Boolean,
    checked: Boolean
): Dp = when {
    held -> thumbSizePressed
    checked -> thumbSizeOn
    else -> thumbSizeOff
}

/**
 * Draws the track, its edge and the thumb at [place], with the thumb [thumbSize] pixels across.
 *
 * The thumb's middle runs between the middles of the track's two round ends, so the thumb is as far from the end as
 * it is from the sides at every size, growing and shrinking where it stands. The off end is where the line starts:
 * the right, in a right-to-left layout.
 *
 * @param shadowed false for a disabled thumb, which casts no shadow: a shadow says the thumb can be moved.
 */
private fun DrawScope.drawSwitch(
    style: SwitchStyle,
    colors: TrackColors,
    place: Float,
    thumbSize: Float,
    shadowed: Boolean
) {
    val fill = colors.fillAt(place)
    drawRoundRect(fill, cornerRadius = CornerRadius(size.height / 2))
    val stroke = style.strokeWidth.toPx()
    if (colors.edge != null && stroke > 0f) {
        // The edge is drawn inside the track, so that the track is as large as its style says with its edge. It
        // turns into the fill as the fill comes in.
        drawRoundRect(
            color = lerp(colors.edge, colors.on, place),
            topLeft = Offset(stroke / 2, stroke / 2),
            size = Size(size.width - stroke, size.height - stroke),
            cornerRadius = CornerRadius((size.height - stroke) / 2),
            style = Stroke(stroke)
        )
    }
    val fromStart = size.height / 2 + (size.width - size.height) * place
    val x = if (layoutDirection == LayoutDirection.Ltr) fromStart else size.width - fromStart
    val center = Offset(x, size.height / 2)
    if (shadowed) drawThumbShadow(center, thumbSize / 2, style.thumbShadow.toPx())
    drawCircle(colors.thumbAt(place), radius = thumbSize / 2, center = center)
}

/**
 * Draws the shadow of a thumb that stands [elevation] pixels above its track: dark at the thumb's rim and gone a
 * little further out, a little below the thumb, as under a light from above.
 *
 * It is drawn and not cast by a layer, so that nothing that clips or fades the switch can cut it into a square.
 */
private fun DrawScope.drawThumbShadow(
    center: Offset,
    radius: Float,
    elevation: Float
) {
    if (elevation <= 0f) return
    val reach = radius + elevation * SHADOW_REACH
    val below = center + Offset(0f, elevation / 2)
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(0f to SHADOW, radius / reach to SHADOW, 1f to Color.Transparent),
            center = below,
            radius = reach
        ),
        radius = reach,
        center = below
    )
}

/** Past the middle of the track, a thumb let go turns the switch on. Short of it, it turns it off. */
private const val DRAG_TURNS_ON_FROM = 0.5f

/** How far the thumb's shadow reaches past its rim, in elevations. */
private const val SHADOW_REACH = 1.5f

/** The thumb's shadow at its darkest, at the thumb's rim. */
private val SHADOW = Color.Black.copy(alpha = 0.24f)
