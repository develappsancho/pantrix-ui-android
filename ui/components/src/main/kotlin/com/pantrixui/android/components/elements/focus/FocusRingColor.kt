package com.pantrixui.android.components.elements.focus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.components.common.writtenOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * The colour a focus ring is drawn in where a control stands: the theme's `focusRing` on the theme's own grounds, and
 * on a fill what is written on it, which the fill says with the content colour.
 *
 * The theme's ring is a colour for the theme's grounds. On a fill of the brand's colour it is hardly told from the
 * fill; what is written there is, by what a content colour is.
 *
 * A ground gives its content no colour, and a control knows it stands on one by that. A text field gives the icons
 * in its slots the theme's own ink all the same, and a card on the theme's background its texts: where what is
 * written is an ink the theme writes on its grounds with, the ground is still the theme's, and so is the ring.
 *
 * For a ring that is drawn on what is around the control, or inside a control that has no fill of its own. A control
 * with colours of its own for a fill asks them: the ring inside one of its rows is drawn on that fill.
 */
@Composable
@ReadOnlyComposable
internal fun focusRingWhereItStands(): Color = writtenOnAFill() ?: PantrixTheme.colors.focusRing
