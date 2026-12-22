package com.pantrixui.android.components.overlay.select

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.foundation.token.typography.get

/**
 * The head of a group of options: its name and how many of its options the list shows, in the quiet colour and the
 * style's group type, the footnote's unless it gives its own. A screen reader reads it as a heading, name and count
 * together; the keyboard passes over it.
 */
@Composable
internal fun <T> GroupHeader(
    name: String,
    count: Int,
    spec: SelectListSpec<T>
) {
    val style = spec.style
    val role = PantrixTheme.typography[style.groupRole ?: TypeRole.Footnote]
    val type = style.groupWeight?.let { role.copy(fontWeight = it) } ?: role
    val quiet = spec.paint.quiet
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { heading() }
            .padding(horizontal = spec.rowInset(), vertical = PantrixTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(spec.style.iconGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(text = name, modifier = Modifier.weight(1f), style = type, color = quiet, maxLines = 1)
        PantrixText(text = PantrixTheme.strings.number(count), style = type, color = quiet, maxLines = 1)
    }
}

/** How many of the listed options from [at] on are of the group of the one at [at], one after another. */
internal fun <T> List<Int>.countRunFrom(
    at: Int,
    options: List<SelectOption<T>>
): Int {
    val group = options[this[at]].group
    return drop(at).takeWhile { options[it].group == group }.size
}

/** What stands under a list's rows: the caller's note, in the quiet colour and the footnote type. */
@Composable
internal fun <T> ListFooter(
    spec: SelectListSpec<T>,
    footer: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .layoutId(FOOTER_SLOT)
            .fillMaxWidth()
            .padding(horizontal = spec.rowInset(), vertical = spec.style.verticalPadding)
    ) {
        ProvidePantrixContentColor(spec.paint.quiet) {
            ProvidePantrixTextStyle(PantrixTheme.typography.footnote, footer)
        }
    }
}
