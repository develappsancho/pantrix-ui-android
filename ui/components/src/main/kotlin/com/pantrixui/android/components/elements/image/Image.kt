package com.pantrixui.android.components.elements.image

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.DefaultAlpha
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope.Companion.DefaultFilterQuality
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag

/**
 * A picture: a photo, an illustration, a logo. Unlike `PantrixIcon`, it keeps its own colours unless [colorFilter]
 * changes them. [contentDescription] describes it for screen readers; leave it null for a decorative picture, which
 * is then hidden from them.
 *
 * @param painter the picture.
 * @param modifier the image's modifier: its size, above all.
 * @param contentDescription what a screen reader says the picture shows, or null for a decorative picture, which is
 *   then hidden from them.
 * @param colorFilter what changes the picture's colours, or null to keep its own.
 * @param alignment where the picture stands in its bounds where it does not fill them.
 * @param contentScale how the picture is fitted into its bounds: whole and within them unless told.
 * @param alpha how opaque the picture is drawn, from 0 to 1.
 * @param tagKey the image's automation key: the image is `Image_<tagKey>`. Without one it has no tag.
 */
@PantrixComponent(
    name = "Image",
    category = "elements",
    description = "A picture in its own colours, such as a photo, an illustration or a logo; decorative unless it " +
        "is given a content description.",
    keywords = ["picture", "photo", "illustration", "logo", "bitmap", "painter"]
)
@PantrixExample(
    title = "An illustration that says something",
    code = """
PantrixImage(
    painter = painterResource(R.drawable.empty_inbox),
    contentDescription = stringResource(R.string.empty_inbox_illustration),
    modifier = Modifier.fillMaxWidth(),
    contentScale = ContentScale.FillWidth
)
"""
)
@PantrixExample(
    title = "A decorative background",
    code = """
PantrixImage(
    painter = painterResource(R.drawable.header_pattern),
    modifier = Modifier.fillMaxSize(),
    contentScale = ContentScale.Crop
)
"""
)
@Composable
public fun PantrixImage(
    painter: Painter,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    colorFilter: ColorFilter? = null,
    alignment: Alignment = Alignment.Center,
    contentScale: ContentScale = ContentScale.Fit,
    alpha: Float = DefaultAlpha,
    tagKey: String? = null
) {
    val tag = if (tagKey != null) rememberPantrixTestTag(component = "Image", tagKey = tagKey) else null

    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = Modifier
            .pantrixTestTag(tag)
            .checkName("Image", contentDescription)
            .semantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                } else {
                    hideFromAccessibility()
                }
            }
            .then(modifier),
        colorFilter = colorFilter,
        alignment = alignment,
        contentScale = contentScale,
        alpha = alpha
    )
}

/**
 * [PantrixImage] from a vector.
 *
 * @param imageVector the picture, a vector.
 * @param modifier the image's modifier: its size, above all.
 * @param contentDescription what a screen reader says the picture shows, or null for a decorative picture, which is
 *   then hidden from them.
 * @param colorFilter what changes the picture's colours, or null to keep its own.
 * @param alignment where the picture stands in its bounds where it does not fill them.
 * @param contentScale how the picture is fitted into its bounds: whole and within them unless told.
 * @param alpha how opaque the picture is drawn, from 0 to 1.
 * @param tagKey the image's automation key: the image is `Image_<tagKey>`. Without one it has no tag.
 */
@Composable
public fun PantrixImage(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    colorFilter: ColorFilter? = null,
    alignment: Alignment = Alignment.Center,
    contentScale: ContentScale = ContentScale.Fit,
    alpha: Float = DefaultAlpha,
    tagKey: String? = null
) {
    val vectorPainter = rememberVectorPainter(imageVector)
    PantrixImage(
        painter = vectorPainter,
        modifier = modifier,
        contentDescription = contentDescription,
        colorFilter = colorFilter,
        alignment = alignment,
        contentScale = contentScale,
        alpha = alpha,
        tagKey = tagKey
    )
}

/**
 * [PantrixImage] from a bitmap; [filterQuality] is how it is sampled when it is drawn larger or smaller.
 *
 * @param bitmap the picture, a bitmap.
 * @param modifier the image's modifier: its size, above all.
 * @param contentDescription what a screen reader says the picture shows, or null for a decorative picture, which is
 *   then hidden from them.
 * @param colorFilter what changes the picture's colours, or null to keep its own.
 * @param alignment where the picture stands in its bounds where it does not fill them.
 * @param contentScale how the picture is fitted into its bounds: whole and within them unless told.
 * @param alpha how opaque the picture is drawn, from 0 to 1.
 * @param tagKey the image's automation key: the image is `Image_<tagKey>`. Without one it has no tag.
 */
@Composable
public fun PantrixImage(
    bitmap: ImageBitmap,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    colorFilter: ColorFilter? = null,
    alignment: Alignment = Alignment.Center,
    contentScale: ContentScale = ContentScale.Fit,
    alpha: Float = DefaultAlpha,
    filterQuality: FilterQuality = DefaultFilterQuality,
    tagKey: String? = null
) {
    // The painter keeps the quality it was made with: a picture given another quality is painted by another painter.
    val bitmapPainter = remember(bitmap, filterQuality) { BitmapPainter(bitmap, filterQuality = filterQuality) }
    PantrixImage(
        painter = bitmapPainter,
        modifier = modifier,
        contentDescription = contentDescription,
        colorFilter = colorFilter,
        alignment = alignment,
        contentScale = contentScale,
        alpha = alpha,
        tagKey = tagKey
    )
}
