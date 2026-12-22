package com.pantrixui.android.components.elements.icon

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.toolingGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp

/**
 * An icon, [size] square and drawn in one colour: [tint], or else the content colour of where it sits, such as a
 * button's label colour. [contentDescription] names it for screen readers; pass null when a label beside it already
 * says what it means, and the icon is hidden from them.
 *
 * @param imageVector the icon's picture: one of `PantrixIcons`, or a vector of the app's.
 * @param contentDescription what a screen reader calls the icon, or null where a label beside it already says what it
 *   means, which hides it from them.
 * @param modifier the icon's modifier.
 * @param size the icon's width and height: the theme's `IconStyle` unless given, 24dp.
 * @param tint the icon's colour, or else the content colour of where it sits.
 * @param tagKey the icon's automation key: the icon is `Icon_<tagKey>`. Without one it has no tag.
 */
@PantrixComponent(
    name = "Icon",
    category = "elements",
    description = "An icon in one colour, the content colour of where it sits unless tinted, with an explicit " +
        "decision about what a screen reader hears.",
    keywords = ["glyph", "symbol", "vector", "image vector", "pictogram"]
)
@PantrixExample(
    title = "Decorative, beside a label that already says it",
    code = """PantrixIcon(imageVector = PantrixIcons.Check, contentDescription = null)"""
)
@PantrixExample(
    title = "Meaningful on its own",
    code = """
PantrixIcon(
    imageVector = PantrixIcons.Close,
    contentDescription = PantrixTheme.strings.close,
    tint = PantrixTheme.colors.danger.color
)
"""
)
@Composable
public fun PantrixIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = PantrixTheme.style(key = IconStyle).size.toDp(),
    tint: Color = Color.Unspecified,
    tagKey: String? = null
) {
    PantrixIcon(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        size = size,
        tint = tint,
        tagKey = tagKey
    )
}

/**
 * [PantrixIcon] from a bitmap, drawn at [size] and in one colour like the vector form.
 *
 * @param bitmap the icon's picture, a bitmap: it is tinted whole, so a shape of one colour on a clear ground.
 * @param contentDescription what a screen reader calls the icon, or null where a label beside it already says what it
 *   means, which hides it from them.
 * @param modifier the icon's modifier.
 * @param size the icon's width and height: the theme's `IconStyle` unless given.
 * @param tint the icon's colour, or else the content colour of where it sits.
 * @param tagKey the icon's automation key: the icon is `Icon_<tagKey>`. Without one it has no tag.
 */
@Composable
public fun PantrixIcon(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = PantrixTheme.style(key = IconStyle).size.toDp(),
    tint: Color = Color.Unspecified,
    tagKey: String? = null
) {
    val painter = remember(bitmap) { BitmapPainter(bitmap) }
    PantrixIcon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        size = size,
        tint = tint,
        tagKey = tagKey
    )
}

/**
 * [PantrixIcon] from any painter, drawn at [size] whatever the painter's own size, and in one colour.
 *
 * @param painter the icon's picture, from any painter: it is tinted whole.
 * @param contentDescription what a screen reader calls the icon, or null where a label beside it already says what it
 *   means, which hides it from them.
 * @param modifier the icon's modifier.
 * @param size the icon's width and height: the theme's `IconStyle` unless given.
 * @param tint the icon's colour, or else the content colour of where it sits.
 * @param tagKey the icon's automation key: the icon is `Icon_<tagKey>`. Without one it has no tag.
 */
@Composable
public fun PantrixIcon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = PantrixTheme.style(key = IconStyle).size.toDp(),
    tint: Color = Color.Unspecified,
    tagKey: String? = null
) {
    val resolvedTint = tint.takeOrElse {
        LocalPantrixContentColor.current.takeOrElse { PantrixTheme.colors.onSurface }
    }
    // Not tagged without a key: an icon on its own is rarely what a test binds to.
    val tag = if (tagKey != null) rememberPantrixTestTag(component = "Icon", tagKey = tagKey) else null

    // Always drawn in the one colour resolved above. An icon given no tint takes the content colour of where it sits, a
    // button's label colour or a disabled control's; it drew in its own colours before. A picture is a PantrixImage.
    val colorFilter = remember(resolvedTint) { ColorFilter.tint(color = resolvedTint) }

    // As large as [size], whatever the painter's own size: a vector has 24dp of its own and a bitmap its pixels, and an
    // icon button asks for less. The caller's modifier comes first, so a size, a padding or a click it sets is around
    // the icon, as it is around any other component.
    Box(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("Icon", contentDescription)
            .toolingGraphicsLayer()
            .size(size)
            .paint(painter, colorFilter = colorFilter, contentScale = ContentScale.Fit)
            .semantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                } else {
                    hideFromAccessibility()
                }
            }
    )
}
