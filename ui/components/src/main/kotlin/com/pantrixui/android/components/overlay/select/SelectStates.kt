package com.pantrixui.android.components.overlay.select

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.skeleton.PantrixSkeleton
import com.pantrixui.android.components.overlay.menu.RowLabel
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle

/**
 * What a list says of its own where it has no rows: the call's words for it, in the quiet colour and the label's type,
 * as wide as the list and no lower than a row. It may hold a control, as a Try again for options that could not be
 * read.
 */
@Composable
internal fun <T> EmptyPlace(
    spec: SelectListSpec<T>,
    height: Dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = height)
            .padding(horizontal = spec.rowInset(), vertical = spec.style.verticalPadding),
        contentAlignment = Alignment.CenterStart
    ) {
        ProvidePantrixContentColor(spec.paint.quiet) {
            ProvidePantrixTextStyle(PantrixTheme.typography.label, content)
        }
    }
}

/**
 * Rows of placeholders where options are still being read, after those there are: as tall as rows, each a bar of a
 * different length, and one thing to a screen reader, which hears that the list is loading.
 */
@Composable
internal fun <T> LoadingRows(
    spec: SelectListSpec<T>,
    height: Dp
) {
    val loading = PantrixTheme.strings.loading
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = loading }) {
        LOADING_LENGTHS.forEach { length ->
            Box(
                modifier = Modifier.fillMaxWidth().heightIn(min = height).padding(horizontal = spec.rowInset()),
                contentAlignment = Alignment.CenterStart
            ) {
                PantrixSkeleton(
                    modifier = Modifier.fillMaxWidth(length).height(PantrixTheme.spacing.md),
                    contentDescription = null
                )
            }
        }
    }
}

/** How long each placeholder row's bar is, as a share of the row: lengths that read as names of their own. */
@Suppress("MagicNumber") // Three shares, each its own length: names of their own are not one length.
private val LOADING_LENGTHS = listOf(0.6f, 0.4f, 0.7f)

/**
 * An option's mark, its own or its icon, in [ink], and its label with its note under it in [quiet]: the label takes the
 * room that is left, which makes the row as wide as the panel and puts the tick at the row's end. The mark stands on
 * the label's line, beside the name, and the note under the name.
 */
@Composable
internal fun RowScope.OptionWords(
    option: SelectOption<*>,
    ink: Color,
    iconSize: Dp,
    quiet: Color,
    gap: Dp
) {
    val leading = option.leading
    val icon = option.icon
    val mark: (@Composable () -> Unit)? = when {
        leading != null -> ({ ProvidePantrixContentColor(ink, leading) })
        icon != null -> ({ PantrixIcon(icon, contentDescription = null, size = iconSize, tint = ink) })
        else -> null
    }
    if (option.supportingText == null || mark == null) {
        mark?.invoke()
        RowLabel(text = option.label, color = ink, supportingText = option.supportingText, supportingColor = quiet)
        return
    }
    val type = PantrixTheme.typography.label
    val line = with(LocalDensity.current) { type.lineHeight.takeIf { it.isSpecified }?.toDp() } ?: iconSize
    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(gap)) {
        // As tall as the label's line, and the mark in its middle: on the name, not between the name and its note.
        Box(Modifier.heightIn(min = line), contentAlignment = Alignment.Center) { mark() }
        RowLabel(text = option.label, color = ink, supportingText = option.supportingText, supportingColor = quiet)
    }
}
