package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.container.tab.TabsStyle
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.popover.PopoverStyle
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixElasticDatePicker]'s field: how tall it is, its corners, the room inside it, the gap between it and the
 * button beside it, and how wide it gets.
 *
 * The field is as tall as a text field and has its corners, 48dp, since it stands beside a form's fields and a
 * screen's search box. It fills the width it is given up to [maxWidth], room for both ends of a range written as
 * moments: Elastic UI's restricted width, unless [fillsWidth] says otherwise. What it opens is drawn with the styles of
 * a popover, a sheet, a calendar and tabs.
 *
 * The height, the room and the gap follow the density, as a text field's do; the corners and the width do not.
 *
 * @property height How tall the field is.
 * @property shape The field's corners.
 * @property padding The room between the field's edge and what is in it, at either end.
 * @property gap Between the field and the button beside it, and between the parts in the field.
 * @property maxWidth The widest the field and its button get; [Dp.Infinity] for as wide as they are given.
 * @property fillsWidth Whether the field fills the width it is given, up to [maxWidth]: yes unless given. Set to
 *   false, the field is as wide as what it shows, the quick menu's button and the range's name or its two ends, and
 *   grows and shrinks with them: a pill among a filter bar's others, where a field of a fixed width would leave room
 *   after a short name and cut a long one.
 */
@Immutable
public class ElasticDatePickerStyle(
    public val height: Dp = Dp.Unspecified,
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val padding: Dp = Dp.Unspecified,
    public val gap: Dp = Dp.Unspecified,
    public val maxWidth: Dp = Dp.Unspecified,
    public val fillsWidth: Boolean? = null
) : PantrixStyle<ElasticDatePickerStyle> {
    override fun merge(other: ElasticDatePickerStyle?): ElasticDatePickerStyle = if (other == null) {
        this
    } else {
        ElasticDatePickerStyle(
            height = other.height.takeOrElse { height },
            shape = other.shape.takeOrElse { shape },
            padding = other.padding.takeOrElse { padding },
            gap = other.gap.takeOrElse { gap },
            maxWidth = other.maxWidth.takeOrElse { maxWidth },
            fillsWidth = other.fillsWidth ?: fillsWidth
        )
    }

    override fun scaled(scale: Float): ElasticDatePickerStyle = if (scale == 1f) {
        this
    } else {
        ElasticDatePickerStyle(
            height = height.scaledForDensity(scale),
            shape = shape,
            padding = padding.scaledForDensity(scale),
            gap = gap.scaledForDensity(scale),
            maxWidth = maxWidth,
            fillsWidth = fillsWidth
        )
    }

    override fun equals(other: Any?): Boolean = other is ElasticDatePickerStyle && height == other.height &&
        shape == other.shape && padding == other.padding && gap == other.gap && maxWidth == other.maxWidth &&
        fillsWidth == other.fillsWidth

    override fun hashCode(): Int = arrayOf(height, shape, padding, gap, maxWidth, fillsWidth).contentHashCode()

    override fun toString(): String = "ElasticDatePickerStyle(height=$height, shape=$shape, padding=$padding, " +
        "gap=$gap, maxWidth=$maxWidth, fillsWidth=$fillsWidth)"

    /** The elastic date picker's style key: `PantrixTheme.style(ElasticDatePickerStyle)`. */
    public companion object : PantrixStyleKey<ElasticDatePickerStyle>("elasticDatePicker") {
        override val preset: ElasticDatePickerStyle =
            ElasticDatePickerStyle(48.dp, ShapeRole.Medium, padding = 8.dp, gap = 8.dp, maxWidth = 560.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): ElasticDatePickerStyle? {
            return if (overrides.hasOverridesFor(name)) {
                ElasticDatePickerStyle(
                    height = overrides.dimension("elasticDatePicker.height"),
                    shape = overrides.shape("elasticDatePicker.shape"),
                    padding = overrides.dimension("elasticDatePicker.padding"),
                    gap = overrides.dimension("elasticDatePicker.gap"),
                    maxWidth = overrides.dimension("elasticDatePicker.maxWidth"),
                    fillsWidth = overrides.flag("elasticDatePicker.fillsWidth")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixElasticDatePicker]'s field is painted with, in place of the theme's colours: a colour that is set is
 * used, and one that is left out stays the theme's. What the field opens is painted with the colours of a popover, a
 * sheet, a calendar and tabs.
 *
 * @property container The field's ground. The theme's `surface`, as a text field's.
 * @property border The field's edge, and the line between the quick menu's button and the range. The theme's
 *   `border`.
 * @property content The words of the range and of its ends. The theme's `textPrimary`.
 * @property icon The field's icons: the quick menu's calendar and the arrow between the ends. The theme's
 *   `textSecondary`.
 * @property active The edge drawn round the end whose panel is open. The primary role's `color`.
 * @property pendingContainer The field's ground while an edit waits for Update. The success role's `container`.
 * @property pendingContent The words, the arrow and the mark on it. The success role's `onContainer`.
 * @property invalidContainer The field's ground while its end comes before its start. The danger role's `container`.
 * @property invalidContent The words, the arrow and the mark on it. The danger role's `onContainer`.
 * @property disabled The words and icons of a field that takes no choice. The theme's `textDisabled`.
 */
@Immutable
public data class ElasticDatePickerColors(
    public val container: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val icon: Color = Color.Unspecified,
    public val active: Color = Color.Unspecified,
    public val pendingContainer: Color = Color.Unspecified,
    public val pendingContent: Color = Color.Unspecified,
    public val invalidContainer: Color = Color.Unspecified,
    public val invalidContent: Color = Color.Unspecified,
    public val disabled: Color = Color.Unspecified
)

/** What an elastic date picker's field is drawn in: the caller's colours, and the theme's where one is not set. */
@Immutable
internal data class ElasticPaint(
    val container: Color,
    val border: Color,
    val content: Color,
    val icon: Color,
    val active: Color,
    val pendingContainer: Color,
    val pendingContent: Color,
    val invalidContainer: Color,
    val invalidContent: Color,
    val disabled: Color,
    val disabledContainer: Color,
    val pendingButton: Color,
    val onPendingButton: Color
)

/** These colours with the theme's where one is not set. */
@Composable
@ReadOnlyComposable
internal fun ElasticDatePickerColors?.orTheme(): ElasticPaint {
    val theme = PantrixTheme.colors
    val own = this ?: ElasticDatePickerColors()
    return ElasticPaint(
        container = own.container.takeOrElse { theme.surface },
        border = own.border.takeOrElse { theme.border },
        content = own.content.takeOrElse { theme.textPrimary },
        icon = own.icon.takeOrElse { theme.textSecondary },
        active = own.active.takeOrElse { theme.primary.color },
        pendingContainer = own.pendingContainer.takeOrElse { theme.success.container },
        pendingContent = own.pendingContent.takeOrElse { theme.success.onContainer },
        invalidContainer = own.invalidContainer.takeOrElse { theme.danger.container },
        invalidContent = own.invalidContent.takeOrElse { theme.danger.onContainer },
        disabled = own.disabled.takeOrElse { theme.textDisabled },
        disabledContainer = theme.disabledContainer,
        pendingButton = theme.success.color,
        onPendingButton = theme.success.onColor
    )
}

/**
 * The styles of a panel's own text fields and tabs: 8 lower than a form's, as all of a panel's controls are, since one
 * popover holds many of them.
 */
internal val PANEL_CONTROLS = pantrixStyles(
    TextFieldStyle.override(TextFieldStyle(height = 40.dp, verticalPadding = 8.dp, iconPadding = 8.dp)),
    TabsStyle.override(TabsStyle(height = 40.dp))
)

/** The quick menu's popover: Elastic UI's width, and as tall as ten ranges used lately. */
internal val QUICK_MENU = PopoverStyle(maxWidth = 400.dp, maxHeight = 640.dp)

/**
 * An end's popover: as wide as its calendar and the times of a day side by side ([endPanelWidth]), to the widest a
 * window leaves it, and as tall as both.
 */
internal val END_PANEL = PopoverStyle(maxWidth = 560.dp, maxHeight = 640.dp)
