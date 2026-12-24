package com.pantrixui.android.components.data.codeblock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixCodeBlock]'s geometry: the room around its lines, its header, the room before the code where the lines
 * are numbered, and the edge.
 *
 * The lines stand close, as lines of code do: nothing in them is pressed, and they need no room for a finger. A
 * line of the theme's code type is 20dp tall, with 2dp over and under its words.
 *
 * The corners are the card's: medium.
 *
 * The paddings, the header's height and the gap follow the density, since they are the room around the words. The
 * icons' size, the widths of the edge and of a mark's bar, and the shape do not.
 *
 * @property shape The corners of the block: a step of the brand's shape scale, or a fixed shape.
 * @property horizontalPadding The room between the block's sides and what it holds: the header's words, the lines,
 *   a message under a line. A mark's band is drawn across it, to the sides.
 * @property verticalPadding The room over the first line and under the last, and under a message. A message has
 *   half of it over its words.
 * @property linePadding The room over and under the words of each line.
 * @property headerHeight The least the header is tall. It grows with what stands in it. A block that has nothing
 *   in its header but the button that copies has no header: the button's strip is as tall as the button.
 * @property gutterGap Between the line numbers and the code, where the lines are numbered.
 * @property iconSize The width and height of the header's icon, of the icon of the button that copies, and of the
 *   one before a message.
 * @property borderWidth The width of the edge around the block, and of the line under its header where
 *   [headerLineWidth] is not set. Zero draws none.
 * @property barWidth The width of the bar down the left edge of a line with a mark. Zero draws none.
 * @property headerLineWidth The width of the line under the header: [borderWidth] where it is not set, so that a
 *   block without an edge can still have its header ruled off. Zero draws none.
 * @property headerHorizontalPadding The room between the block's sides and what its header holds: [horizontalPadding]
 *   where it is not set. Tabs at the header's start stand nearer the side than the lines do.
 */
@Immutable
public class CodeBlockStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val linePadding: Dp = Dp.Unspecified,
    public val headerHeight: Dp = Dp.Unspecified,
    public val gutterGap: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val barWidth: Dp = Dp.Unspecified,
    public val headerLineWidth: Dp = Dp.Unspecified,
    public val headerHorizontalPadding: Dp = Dp.Unspecified
) : PantrixStyle<CodeBlockStyle> {
    override fun merge(other: CodeBlockStyle?): CodeBlockStyle = if (other == null) {
        this
    } else {
        CodeBlockStyle(
            shape = other.shape.takeOrElse { shape },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            linePadding = other.linePadding.takeOrElse { linePadding },
            headerHeight = other.headerHeight.takeOrElse { headerHeight },
            gutterGap = other.gutterGap.takeOrElse { gutterGap },
            iconSize = other.iconSize.takeOrElse { iconSize },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            barWidth = other.barWidth.takeOrElse { barWidth },
            headerLineWidth = other.headerLineWidth.takeOrElse { headerLineWidth },
            headerHorizontalPadding = other.headerHorizontalPadding.takeOrElse { headerHorizontalPadding }
        )
    }

    override fun scaled(scale: Float): CodeBlockStyle = if (scale == 1f) {
        this
    } else {
        CodeBlockStyle(
            shape = shape,
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            linePadding = linePadding.scaledForDensity(scale),
            headerHeight = headerHeight.scaledForDensity(scale),
            gutterGap = gutterGap.scaledForDensity(scale),
            iconSize = iconSize,
            borderWidth = borderWidth,
            barWidth = barWidth,
            headerLineWidth = headerLineWidth,
            headerHorizontalPadding = headerHorizontalPadding.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is CodeBlockStyle &&
            shape == other.shape && horizontalPadding == other.horizontalPadding &&
            verticalPadding == other.verticalPadding && linePadding == other.linePadding &&
            headerHeight == other.headerHeight && gutterGap == other.gutterGap && iconSize == other.iconSize &&
            borderWidth == other.borderWidth && barWidth == other.barWidth &&
            headerLineWidth == other.headerLineWidth && headerHorizontalPadding == other.headerHorizontalPadding
    }

    override fun hashCode(): Int = arrayOf(
        shape,
        horizontalPadding,
        verticalPadding,
        linePadding,
        headerHeight,
        gutterGap,
        iconSize,
        borderWidth,
        barWidth,
        headerLineWidth,
        headerHorizontalPadding
    ).contentHashCode()

    override fun toString(): String = "CodeBlockStyle(shape=$shape, horizontalPadding=$horizontalPadding, " +
        "verticalPadding=$verticalPadding, linePadding=$linePadding, headerHeight=$headerHeight, " +
        "gutterGap=$gutterGap, iconSize=$iconSize, borderWidth=$borderWidth, barWidth=$barWidth, " +
        "headerLineWidth=$headerLineWidth, headerHorizontalPadding=$headerHorizontalPadding)"

    /** The code block's style key: `PantrixTheme.style(CodeBlockStyle)`. */
    public companion object : PantrixStyleKey<CodeBlockStyle>("codeBlock") {
        override val preset: CodeBlockStyle = CodeBlockStyle(
            shape = ShapeRole.Medium,
            horizontalPadding = 12.dp,
            verticalPadding = 8.dp,
            linePadding = 2.dp,
            headerHeight = 44.dp,
            gutterGap = 12.dp,
            iconSize = IconSizeRole.Medium,
            borderWidth = 1.dp,
            barWidth = 3.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): CodeBlockStyle? {
            return if (overrides.hasOverridesFor(name)) {
                CodeBlockStyle(
                    shape = overrides.shape("codeBlock.shape"),
                    horizontalPadding = overrides.dimension("codeBlock.horizontalPadding"),
                    verticalPadding = overrides.dimension("codeBlock.verticalPadding"),
                    linePadding = overrides.dimension("codeBlock.linePadding"),
                    headerHeight = overrides.dimension("codeBlock.headerHeight"),
                    gutterGap = overrides.dimension("codeBlock.gutterGap"),
                    iconSize = overrides.iconSize("codeBlock.iconSize"),
                    borderWidth = overrides.dimension("codeBlock.borderWidth"),
                    barWidth = overrides.dimension("codeBlock.barWidth"),
                    headerLineWidth = overrides.dimension("codeBlock.headerLineWidth"),
                    headerHorizontalPadding = overrides.dimension("codeBlock.headerHorizontalPadding")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixCodeBlock] is painted with, for a block that does not take the theme's colours: a colour that is
 * set is used, and one that is left out stays the theme's.
 *
 * ```
 * // No fill and no edge of its own, in a card that has both:
 * PantrixCodeBlock(
 *     code = snippet,
 *     colors = CodeBlockColors(container = Color.Transparent, border = Color.Transparent)
 * )
 * ```
 *
 * On the theme's own grounds each kind of token has a colour of its own, from the theme's roles. On another fill
 * those colours are not known to read. A [container] that is one of the theme's role colours, and a transparent one
 * on a fill that gives what stands on it a colour, write all the code in the one colour that reads there; a fill the
 * theme does not have writes it in the theme's text colour. Each colour given here is used wherever the block
 * stands.
 *
 * A line with a mark is drawn on the soft fill of its tone's role, and all of it is written in the one colour the
 * theme pairs with that fill, as a toned row of a table is: the colours of the kinds are for the theme's grounds, and
 * are not known to read on a role's fill. A comment is still slanted there.
 *
 * @property container The fill behind the header and the lines: the theme's `surface`. [Color.Transparent] leaves
 *   what is behind the block to show.
 * @property text What no token colours, and the header's title. The theme's `textPrimary`.
 * @property comment A comment, which is slanted too. The theme's `textSecondary`.
 * @property keyword A word of the language. The theme's primary role.
 * @property type The name of a type. The theme's info role.
 * @property string A string. The theme's success role.
 * @property number A number. The theme's warning role.
 * @property punctuation Brackets, commas and semicolons. The theme's `textSecondary`.
 * @property annotation A name that says something about what follows it. The theme's `textSecondary`, as a
 *   comment's, and upright where a comment is slanted.
 * @property lineNumber The line numbers, the header's language and its icon, the icon of the button that copies,
 *   and the scroll bars. The theme's `textSecondary`.
 * @property border The edge around the block and the line under its header. The theme's `divider` on the theme's own
 *   grounds, and on a fill, where that line would not read, a share of what is written there.
 * @property property The name of a member or a setting: a key of a JSON object, an attribute. The colour of a
 *   [type] where it is not set.
 * @property tag The name of an element of a markup. The colour of a [keyword] where it is not set.
 */
@Immutable
public data class CodeBlockColors(
    public val container: Color = Color.Unspecified,
    public val text: Color = Color.Unspecified,
    public val comment: Color = Color.Unspecified,
    public val keyword: Color = Color.Unspecified,
    public val type: Color = Color.Unspecified,
    public val string: Color = Color.Unspecified,
    public val number: Color = Color.Unspecified,
    public val punctuation: Color = Color.Unspecified,
    public val annotation: Color = Color.Unspecified,
    public val lineNumber: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val property: Color = Color.Unspecified,
    public val tag: Color = Color.Unspecified
)

/**
 * What a code block is drawn in: the caller's colours, the theme's where one is not set, and what follows from them.
 *
 * @property container The fill, which is transparent where the block has none of its own.
 * @property ring The focus ring: the theme's on the theme's grounds, and on a fill what is written there.
 */
@Immutable
internal data class CodeBlockPaint(
    val container: Color,
    val text: Color,
    val comment: Color,
    val keyword: Color,
    val type: Color,
    val string: Color,
    val number: Color,
    val punctuation: Color,
    val annotation: Color,
    val lineNumber: Color,
    val border: Color,
    val ring: Color,
    val property: Color,
    val tag: Color
) {
    /** The colour a token of [kind] is written in. */
    fun of(kind: CodeTokenKind): Color = when (kind) {
        CodeTokenKind.Plain -> text
        CodeTokenKind.Comment -> comment
        CodeTokenKind.Keyword -> keyword
        CodeTokenKind.Type -> type
        CodeTokenKind.StringLiteral -> string
        CodeTokenKind.Number -> number
        CodeTokenKind.Punctuation -> punctuation
        CodeTokenKind.Annotation -> annotation
        CodeTokenKind.Property -> property
        CodeTokenKind.Tag -> tag
    }

    /**
     * These colours for a line that is drawn on the soft fill of [role]: everything on it is written in the one
     * colour the theme pairs with that fill. The colours of the kinds are the theme's for its own grounds, and none
     * of them is known to read on a role's fill.
     */
    fun on(role: PantrixColor): CodeBlockPaint = copy(
        text = role.onContainer,
        comment = role.onContainer,
        keyword = role.onContainer,
        type = role.onContainer,
        string = role.onContainer,
        number = role.onContainer,
        punctuation = role.onContainer,
        annotation = role.onContainer,
        lineNumber = role.onContainer,
        property = role.onContainer,
        tag = role.onContainer
    )
}

/** These colours with the theme's where one is not set: what a code block is drawn in where it stands. */
@Composable
@ReadOnlyComposable
internal fun CodeBlockColors?.orTheme(): CodeBlockPaint {
    val theme = PantrixTheme.colors
    val own = this ?: CodeBlockColors()
    val around = LocalPantrixContentColor.current
    // A fill of its own covers what is behind the block. Without one the block stands on that, and is written as
    // what stands there is.
    val filled = own.container != Color.Transparent
    val ownGround = !own.container.isSpecified || own.container == theme.surface || own.container == theme.background
    val onAGround = if (filled) ownGround else !around.isSpecified
    val written = own.text.takeOrElse {
        if (filled) {
            theme.contentOn(own.container, usual = theme.surface, otherwise = theme.textPrimary)
        } else {
            around.takeOrElse { theme.textPrimary }
        }
    }

    // A colour of the theme's own where the block stands on one of its grounds, and on a fill what is written there.
    fun themed(role: Color): Color = if (onAGround) role else written
    val type = own.type.takeOrElse { themed(theme.info.color) }
    val keyword = own.keyword.takeOrElse { themed(theme.primary.color) }
    return CodeBlockPaint(
        container = own.container.takeOrElse { theme.surface },
        text = written,
        comment = own.comment.takeOrElse { themed(theme.textSecondary) },
        keyword = keyword,
        type = type,
        string = own.string.takeOrElse { themed(theme.success.color) },
        number = own.number.takeOrElse { themed(theme.warning.color) },
        punctuation = own.punctuation.takeOrElse { themed(theme.textSecondary) },
        annotation = own.annotation.takeOrElse { themed(theme.textSecondary) },
        lineNumber = own.lineNumber.takeOrElse { themed(theme.textSecondary) },
        // The theme draws its line for its own grounds. On a fill a line is told by what is written there.
        border = own.border.takeOrElse { if (onAGround) theme.divider else written.asLineOnAFill() },
        ring = themed(theme.focusRing),
        // The kinds that seldom meet the ones they share a colour with: a block given its own colour for a type or
        // a keyword draws its properties or its tags in it too, until it gives them one.
        property = own.property.takeOrElse { type },
        tag = own.tag.takeOrElse { keyword }
    )
}
