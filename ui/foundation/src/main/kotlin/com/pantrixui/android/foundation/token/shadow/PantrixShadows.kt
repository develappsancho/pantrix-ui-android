package com.pantrixui.android.foundation.token.shadow

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * One shadow under a surface, as a web page's `box-shadow` draws one: the surface's shape moved by [offsetX] and
 * [offsetY], grown by [spread], blurred by [blur] and filled with [color]. It falls the same way wherever the surface
 * stands, as a page's does, with no light source.
 *
 * @property color The shadow's colour, its alpha the shadow's strength.
 * @property offsetX How far the shadow falls to the right, or to the left where it is negative. A shadow falls the same
 *   way in either layout direction, as light does.
 * @property offsetY How far the shadow falls down, or up where it is negative.
 * @property blur How far the shadow's edge fades out.
 * @property spread How much the shape grows before it is blurred, or shrinks where it is negative.
 */
@Immutable
public data class ShadowLayer(
    val color: Color,
    val offsetX: Dp = 0.dp,
    val offsetY: Dp = 0.dp,
    val blur: Dp = 0.dp,
    val spread: Dp = 0.dp
)

/**
 * A shadow of one layer or more, the first drawn on top, as a web page lists a `box-shadow`'s layers: a soft wide one
 * and a tight one close under the surface make it stand off the page as a single shadow cannot.
 *
 * @property layers The layers, the topmost first. None is no shadow.
 */
@Immutable
public data class PantrixShadow(val layers: List<ShadowLayer>) {
    public constructor(vararg layers: ShadowLayer) : this(layers.toList())

    /** The shadows every theme has. */
    public companion object {
        /** No shadow. */
        public val None: PantrixShadow = PantrixShadow(emptyList())
    }
}

/**
 * The shadow scale: how far a surface lifts off what is under it, drawn as a page's shadows are. A component's style
 * asks for a step of it with a [ShadowRole], and a brand whose design writes its shadows gives the theme its own.
 *
 * @property xs A hairline lift: a field or a control on a page.
 * @property sm A card on a page.
 * @property md A card that is pressed or dragged, a panel over the page.
 * @property lg A menu, a popover or a sheet over the page.
 * @property xl The largest step: a dialog over everything.
 */
@Immutable
public data class PantrixShadows(
    val xs: PantrixShadow = PantrixShadow(ShadowLayer(Color.Black.copy(alpha = 0.05f), offsetY = 1.dp, blur = 2.dp)),
    val sm: PantrixShadow = PantrixShadow(
        ShadowLayer(Color.Black.copy(alpha = 0.10f), offsetY = 1.dp, blur = 3.dp),
        ShadowLayer(Color.Black.copy(alpha = 0.06f), offsetY = 1.dp, blur = 2.dp)
    ),
    val md: PantrixShadow = PantrixShadow(
        ShadowLayer(Color.Black.copy(alpha = 0.10f), offsetY = 4.dp, blur = 6.dp, spread = (-1).dp),
        ShadowLayer(Color.Black.copy(alpha = 0.06f), offsetY = 2.dp, blur = 4.dp, spread = (-1).dp)
    ),
    val lg: PantrixShadow = PantrixShadow(
        ShadowLayer(Color.Black.copy(alpha = 0.10f), offsetY = 10.dp, blur = 15.dp, spread = (-3).dp),
        ShadowLayer(Color.Black.copy(alpha = 0.05f), offsetY = 4.dp, blur = 6.dp, spread = (-2).dp)
    ),
    val xl: PantrixShadow = PantrixShadow(
        ShadowLayer(Color.Black.copy(alpha = 0.10f), offsetY = 20.dp, blur = 25.dp, spread = (-5).dp),
        ShadowLayer(Color.Black.copy(alpha = 0.04f), offsetY = 8.dp, blur = 10.dp, spread = (-6).dp)
    )
)

/**
 * The shadow scale in effect, which `PantrixTheme` provides: what `PantrixTheme.shadows` reads. Outside a theme,
 * Pantrix's own.
 */
public val LocalPantrixShadows: ProvidableCompositionLocal<PantrixShadows> =
    staticCompositionLocalOf { PantrixShadows() }

/** Pantrix's shadow scale. */
@Composable
public fun rememberPantrixShadows(): PantrixShadows {
    return remember { PantrixShadows() }
}
