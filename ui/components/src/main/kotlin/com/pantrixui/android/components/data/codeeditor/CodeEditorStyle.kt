package com.pantrixui.android.components.data.codeeditor

import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.data.codeblock.CodeBlockColors
import com.pantrixui.android.components.data.codeblock.CodeBlockPaint
import com.pantrixui.android.components.data.codeblock.orTheme
import com.pantrixui.android.foundation.theme.PantrixTheme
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
 * [PantrixCodeEditor]'s geometry: the room around its lines, the room before the code where the lines are numbered,
 * and the edge.
 *
 * The lines stand close, as lines of code do, and every line is as tall as every other: a line of the theme's code
 * type is 20dp, with what [linePadding] adds over and under it. A finger places the caret in the line it touches, and
 * the field's own handles move it from there.
 *
 * The corners are the card's, as a code block's are: medium. The edge is a field's: thicker while the editor has the
 * focus.
 *
 * The paddings and the gap follow the density, since they are the room around the words. The widths of the edge and
 * of a mark's bar, the icons' size and the shape do not.
 *
 * @property shape The corners of the editor: a step of the brand's shape scale, or a fixed shape.
 * @property horizontalPadding The room between the editor's sides and what it holds: the line numbers at the start,
 *   the end of the longest line at the end.
 * @property verticalPadding The room over the first line and under the last.
 * @property linePadding The room over and under the words of each line.
 * @property gutterGap Between the line numbers and the code.
 * @property borderWidth The width of the edge around the editor. Zero draws none.
 * @property focusedBorderWidth The width of the edge while the editor has the focus: the edge is what shows it.
 * @property barWidth The width of the bar a marked line carries down its left edge. Zero draws none.
 * @property iconSize The width and height of the icon before a mark's message.
 */
@Immutable
public class CodeEditorStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val linePadding: Dp = Dp.Unspecified,
    public val gutterGap: Dp = Dp.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val focusedBorderWidth: Dp = Dp.Unspecified,
    public val barWidth: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified
) : PantrixStyle<CodeEditorStyle> {
    override fun merge(other: CodeEditorStyle?): CodeEditorStyle = if (other == null) {
        this
    } else {
        CodeEditorStyle(
            shape = other.shape.takeOrElse { shape },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            linePadding = other.linePadding.takeOrElse { linePadding },
            gutterGap = other.gutterGap.takeOrElse { gutterGap },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            focusedBorderWidth = other.focusedBorderWidth.takeOrElse { focusedBorderWidth },
            barWidth = other.barWidth.takeOrElse { barWidth },
            iconSize = other.iconSize.takeOrElse { iconSize }
        )
    }

    override fun scaled(scale: Float): CodeEditorStyle = if (scale == 1f) {
        this
    } else {
        CodeEditorStyle(
            shape = shape,
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            linePadding = linePadding.scaledForDensity(scale),
            gutterGap = gutterGap.scaledForDensity(scale),
            borderWidth = borderWidth,
            focusedBorderWidth = focusedBorderWidth,
            barWidth = barWidth,
            iconSize = iconSize
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is CodeEditorStyle &&
            shape == other.shape && horizontalPadding == other.horizontalPadding &&
            verticalPadding == other.verticalPadding && linePadding == other.linePadding &&
            gutterGap == other.gutterGap && borderWidth == other.borderWidth &&
            focusedBorderWidth == other.focusedBorderWidth && barWidth == other.barWidth && iconSize == other.iconSize
    }

    override fun hashCode(): Int = arrayOf(
        shape,
        horizontalPadding,
        verticalPadding,
        linePadding,
        gutterGap,
        borderWidth,
        focusedBorderWidth,
        barWidth,
        iconSize
    ).contentHashCode()

    override fun toString(): String = "CodeEditorStyle(shape=$shape, horizontalPadding=$horizontalPadding, " +
        "verticalPadding=$verticalPadding, linePadding=$linePadding, gutterGap=$gutterGap, " +
        "borderWidth=$borderWidth, focusedBorderWidth=$focusedBorderWidth, barWidth=$barWidth, iconSize=$iconSize)"

    /** The code editor's style key: `PantrixTheme.style(CodeEditorStyle)`. */
    public companion object : PantrixStyleKey<CodeEditorStyle>("codeEditor") {
        override val preset: CodeEditorStyle = CodeEditorStyle(
            shape = ShapeRole.Medium,
            horizontalPadding = 12.dp,
            verticalPadding = 8.dp,
            linePadding = 2.dp,
            gutterGap = 12.dp,
            borderWidth = 1.dp,
            focusedBorderWidth = 2.dp,
            barWidth = 3.dp,
            iconSize = IconSizeRole.Medium
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): CodeEditorStyle? {
            return if (overrides.hasOverridesFor(name)) {
                CodeEditorStyle(
                    shape = overrides.shape("codeEditor.shape"),
                    horizontalPadding = overrides.dimension("codeEditor.horizontalPadding"),
                    verticalPadding = overrides.dimension("codeEditor.verticalPadding"),
                    linePadding = overrides.dimension("codeEditor.linePadding"),
                    gutterGap = overrides.dimension("codeEditor.gutterGap"),
                    borderWidth = overrides.dimension("codeEditor.borderWidth"),
                    focusedBorderWidth = overrides.dimension("codeEditor.focusedBorderWidth"),
                    barWidth = overrides.dimension("codeEditor.barWidth"),
                    iconSize = overrides.iconSize("codeEditor.iconSize")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixCodeEditor] is painted with, for an editor that does not take the theme's colours: a colour that is
 * set is used, and one that is left out stays the theme's.
 *
 * ```
 * // An app's own colours for its keys and its strings:
 * PantrixCodeEditor(state = state, colors = CodeEditorColors(property = brand.key, string = brand.string))
 * ```
 *
 * The code is coloured as a [CodeBlockColors] colours it, and by the same rules: on the theme's own grounds each kind
 * of token has a colour of the theme's roles, and on a fill of another colour all the code is written in the one
 * colour that reads there.
 *
 * @property container The fill behind the lines: the theme's `surface`.
 * @property text What no token colours. The theme's `textPrimary`.
 * @property comment A comment, which is slanted too. The theme's `textSecondary`.
 * @property keyword A word of the language. The theme's primary role.
 * @property type The name of a type. The theme's info role.
 * @property string A string. The theme's success role.
 * @property number A number. The theme's warning role.
 * @property punctuation Brackets, commas and semicolons. The theme's `textSecondary`.
 * @property annotation A name that says something about what follows it. The theme's `textSecondary`, as a
 *   comment's, and upright where a comment is slanted.
 * @property property The name of a member or a setting. The colour of a [type] where it is not set.
 * @property tag The name of an element of a markup. The colour of a [keyword] where it is not set.
 * @property lineNumber The line numbers and the mark of a line too long to show whole. The theme's `textSecondary`.
 * @property border The edge around the editor: the theme's `border`, as a field's, and on a fill a share of what is
 *   written there.
 * @property focusedBorder The edge while the editor has the focus. The theme's primary role.
 * @property currentLine The band behind the line the caret is on, while the editor has the focus: a share of the
 *   text's colour, which reads on any fill.
 * @property cursor The caret, which the handles of a selection take too. The theme's primary role.
 * @property selection The fill behind what is selected: the caret's colour, as faint as the theme's selection.
 * @property matchingBracket The edge round the bracket by the caret and round the one it pairs with: a share of the
 *   text's colour, which reads on any fill.
 * @property match The fill behind each match of the find bar's search, and, at its full strength, the tick of a line
 *   with a match on the scroll bar: a share of the theme's warning role.
 */
@Immutable
public data class CodeEditorColors(
    public val container: Color = Color.Unspecified,
    public val text: Color = Color.Unspecified,
    public val comment: Color = Color.Unspecified,
    public val keyword: Color = Color.Unspecified,
    public val type: Color = Color.Unspecified,
    public val string: Color = Color.Unspecified,
    public val number: Color = Color.Unspecified,
    public val punctuation: Color = Color.Unspecified,
    public val annotation: Color = Color.Unspecified,
    public val property: Color = Color.Unspecified,
    public val tag: Color = Color.Unspecified,
    public val lineNumber: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val focusedBorder: Color = Color.Unspecified,
    public val currentLine: Color = Color.Unspecified,
    public val cursor: Color = Color.Unspecified,
    public val selection: Color = Color.Unspecified,
    public val matchingBracket: Color = Color.Unspecified,
    public val match: Color = Color.Unspecified
)

/**
 * What an editor is drawn in: the caller's colours, the theme's where one is not set, and what follows from them.
 *
 * @property code The colours of the code itself, the fill and the line numbers, as a code block has them.
 */
@Immutable
internal data class CodeEditorPaint(
    val code: CodeBlockPaint,
    val border: Color,
    val focusedBorder: Color,
    val currentLine: Color,
    val cursor: Color,
    val selection: Color,
    val matchingBracket: Color,
    val match: Color
)

/** These colours with the theme's where one is not set: what an editor is drawn in where it stands. */
@Composable
@ReadOnlyComposable
internal fun CodeEditorColors?.orTheme(enabled: Boolean = true): CodeEditorPaint {
    val theme = PantrixTheme.colors
    val own = this ?: CodeEditorColors()
    val resolved = CodeBlockColors(
        container = own.container,
        text = own.text,
        comment = own.comment,
        keyword = own.keyword,
        type = own.type,
        string = own.string,
        number = own.number,
        punctuation = own.punctuation,
        annotation = own.annotation,
        lineNumber = own.lineNumber,
        property = own.property,
        tag = own.tag
    ).orTheme()
    // The code block's line is the theme's divider on its grounds: an editor's edge is a field's there.
    val onAGround = resolved.border == theme.divider
    val code = if (enabled) resolved else resolved.on(theme.textDisabled)
    val cursor = own.cursor.takeOrElse { if (onAGround) theme.primary.color else code.text }
    return CodeEditorPaint(
        code = code,
        border = own.border.takeOrElse { if (onAGround) theme.border else resolved.border },
        focusedBorder = own.focusedBorder.takeOrElse { if (onAGround) theme.primary.color else code.text },
        currentLine = own.currentLine.takeOrElse { code.text.copy(alpha = code.text.alpha * CURRENT_LINE_SHARE) },
        cursor = cursor,
        selection = own.selection.takeOrElse {
            cursor.copy(alpha = LocalTextSelectionColors.current.backgroundColor.alpha)
        },
        matchingBracket = own.matchingBracket.takeOrElse { code.text.copy(alpha = code.text.alpha * BRACKET_SHARE) },
        match = own.match.takeOrElse { theme.warning.color.copy(alpha = MATCH_SHARE) }
    )
}

/** This paint with everything that is written in it written in [ink]: a disabled editor's code. */
private fun CodeBlockPaint.on(ink: Color): CodeBlockPaint = copy(
    text = ink,
    comment = ink,
    keyword = ink,
    type = ink,
    string = ink,
    number = ink,
    punctuation = ink,
    annotation = ink,
    lineNumber = ink,
    property = ink,
    tag = ink
)

/** How strong the band behind the caret's line is: a share of the text's colour. */
private const val CURRENT_LINE_SHARE = 0.06f

/** How strong the edge round a bracket and the one it pairs with is: a share of the text's colour. */
private const val BRACKET_SHARE = 0.5f

/** How strong the fill behind a match is: a share of the warning role's colour, which the code reads through. */
private const val MATCH_SHARE = 0.3f
