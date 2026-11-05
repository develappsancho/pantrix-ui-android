package com.pantrixui.android.foundation.token.typography

import android.os.Build
import androidx.annotation.FontRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.pantrixui.android.foundation.R

/**
 * One font of a typeface: a file of an app's resources, and the weight and the style a family registers it for.
 *
 * It is what `Font(resId, weight, style)` of Compose's text takes, kept as a value: one list of fonts makes the
 * family. A variable font is one file, given once for each weight it is to be drawn in.
 *
 * @property resource The font file, as the app's `R.font` names it.
 * @property weight The weight the file is drawn for.
 * @property style Upright or italic.
 * @property variationSettings Where on a variable font's axes the font is drawn. What [weight] and [style] say when
 *   nothing is given; a font with more axes, a width or an optical size, is given them here. Android applies them
 *   from API 26: [rememberPantrixFontFamily] says what is drawn below it.
 */
@Immutable
public data class PantrixFont(
    @param:FontRes @get:FontRes val resource: Int,
    val weight: FontWeight = FontWeight.Normal,
    val style: FontStyle = FontStyle.Normal,
    val variationSettings: FontVariation.Settings = FontVariation.Settings(weight, style)
)

/**
 * A typeface, as the font files it is made of.
 *
 * ```
 * val Brand = PantrixTypeface(
 *     PantrixFont(R.font.brand_regular),
 *     PantrixFont(R.font.brand_bold, FontWeight.Bold)
 * )
 * ```
 *
 * `rememberPantrixTypography(Brand)` is Pantrix's type scale in it, and [rememberPantrixFontFamily] its family alone.
 * Android reads its files where they are asked for, from the first frame, and draws a character none of them has in
 * the system's fonts: an Arabic letter, say.
 *
 * @property fonts Its fonts, each a file with its weight and its style. At least one.
 */
@Immutable
public data class PantrixTypeface(
    val fonts: List<PantrixFont>
) {
    public constructor(vararg fonts: PantrixFont) : this(fonts.toList())

    init {
        require(fonts.isNotEmpty()) { "A typeface is made of at least one font." }
    }

    /** The typeface Pantrix carries itself. An app's own is made with the constructors. */
    public companion object {
        /**
         * Pantrix's own typeface, Plus Jakarta Sans, from the library's resources: what a theme draws in when it is
         * given no typography.
         */
        public val Default: PantrixTypeface =
            PantrixTypeface(fonts = TypefaceWeights.map { weight -> PantrixFont(R.font.plus_jakarta_sans, weight) })
    }
}

/**
 * The family of [typeface]: each of its fonts, read from its file.
 *
 * Android applies a variable font's axes from API 26. Below it, a file is drawn as it is, at its default weight,
 * whatever weight it is registered for: a file given for several weights, a variable font, is then registered once,
 * at [FontWeight.Normal], and Android thickens it for a text of [FontWeight.SemiBold] and heavier, so that a heading
 * still stands out. A lighter weight, or [FontWeight.Medium], is drawn as the file's own there.
 */
@Composable
public fun rememberPantrixFontFamily(typeface: PantrixTypeface): FontFamily = remember(typeface) {
    val fonts = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) typeface.fonts else typeface.fonts.belowVariations()
    FontFamily(
        fonts.map { font -> Font(font.resource, font.weight, font.style, variationSettings = font.variationSettings) }
    )
}

/**
 * The fonts as they are registered where variable fonts are drawn at their default: a file given for more than one
 * weight of a style is registered once, at the normal weight, so that Android's synthetic bold draws its heavier
 * weights, and a file given once stays as it is.
 */
private fun List<PantrixFont>.belowVariations(): List<PantrixFont> =
    groupBy { it.resource to it.style }.values.map { files ->
        val file = files.first()
        if (files.size == 1) file else PantrixFont(file.resource, FontWeight.Normal, file.style)
    }

/**
 * The weights Pantrix's own typeface is registered in. It is one variable font, whose weight axis runs from 200 to
 * 800: each weight here is one point on it. Thin and Black lie outside the axis, and are drawn as ExtraLight and
 * ExtraBold, the nearest weights registered.
 */
internal val TypefaceWeights: List<FontWeight> = listOf(
    FontWeight.ExtraLight,
    FontWeight.Light,
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold,
    FontWeight.ExtraBold
)
