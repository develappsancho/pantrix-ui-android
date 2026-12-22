package com.pantrixui.android.components.overlay.commandpalette

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.pantrixui.android.components.elements.skeleton.PantrixSkeleton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor

/**
 * Rows of placeholders under a group's heading while its commands are still being searched: as tall as rows, each a
 * bar of a different length, and one thing to a screen reader, which hears that the group is loading.
 */
@Composable
internal fun LoadingCommands(look: PaletteLook) {
    val loading = PantrixTheme.strings.loading
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = loading }) {
        LOADING_LENGTHS.forEach { length ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = look.style.itemHeight)
                    .padding(horizontal = look.style.itemHorizontalPadding),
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

/**
 * A group's note, under its commands, in the quieter colour and the footnote type, after its [leading] mark where it
 * has one, in the same colour. A screen reader hears the two together.
 */
@Composable
internal fun GroupNote(
    note: String,
    leading: (@Composable () -> Unit)?,
    look: PaletteLook
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = look.style.itemHorizontalPadding, vertical = PantrixTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) ProvidePantrixContentColor(look.paint.heading, leading)
        PantrixText(text = note, style = PantrixTheme.typography.footnote, color = look.paint.heading)
    }
}

/** How long each placeholder row's bar is, as a share of the row: two lengths that read as names of their own. */
@Suppress("MagicNumber") // Two shares, each its own length: names of their own are not one length.
private val LOADING_LENGTHS = listOf(0.55f, 0.35f)
