package com.pantrixui.android.components.container.emptystate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.foundation.token.typography.get

/**
 * What a place shows while it has nothing to show: a list before its first item, a search that found nothing, a pane
 * that waits for a document. It says what the place is for and what to do there, and gives the way to do it.
 *
 * - **Its parts.** An [icon] on the theme's neutral fill, in a circle unless the style gives a tile, a [title] in the
 *   title's type, a [description] under it in the callout's, unless the style gives other roles or weights, and an
 *   [action] under them all: the app's own button, which it tags and whose press it hears. Only the title is needed.
 * - **Its place.** It fills the width it is given, and stands in the middle of it: the title and the description run
 *   no wider than the style's `maxTextWidth`, centred. Its height is what it holds: a screen centres it in a taller
 *   room by the box it puts it in.
 * - **To a screen reader** the title and the description are one thing, read as they come; the action is read after
 *   them, as the button it is. The icon is not read: the title says what it shows.
 *
 * ```
 * if (recent.isEmpty()) {
 *     PantrixEmptyState(
 *         title = stringResource(R.string.nothing_opened_yet),
 *         description = stringResource(R.string.paste_or_open_a_file),
 *         icon = PantrixIcons.Folder,
 *         tagKey = "recent"
 *     )
 * }
 * ```
 *
 * @param title what the place has none of, or what it waits for: `Nothing opened yet`.
 * @param modifier the empty state's modifier. It fills the width it is given.
 * @param description what to do there, in a line or two, or null for the title alone.
 * @param icon what the place holds when it is not empty, drawn over the title in a circle, or in the shape the
 *   style's `iconShape` gives, or null for none.
 * @param action what is done about it, under the words: the app's own button, `PantrixButton`, which is tagged by the
 *   app. Null for none.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this empty state's own colours, where they are not the theme's: the ones set here, with the theme's
 *   for the rest.
 * @param tagKey the empty state's automation key: it is `EmptyState_<tagKey>`.
 */
@PantrixComponent(
    name = "EmptyState",
    category = "container",
    description = "What a place shows while it has nothing to show: an icon, a title, a line of what to do there and " +
        "an action, in the middle of its room.",
    keywords = ["empty state", "no results", "nothing here", "blank slate", "zero state", "placeholder"]
)
@PantrixExample(
    title = "A list that has nothing yet",
    code = """
if (recent.isEmpty()) {
    PantrixEmptyState(
        title = stringResource(R.string.nothing_opened_yet),
        description = stringResource(R.string.paste_or_open_a_file),
        icon = PantrixIcons.Folder,
        tagKey = "recent"
    )
}
"""
)
@PantrixExample(
    title = "A search that found nothing, with a way on",
    code = """
PantrixEmptyState(
    title = stringResource(R.string.no_orders_match),
    description = stringResource(R.string.try_another_word),
    icon = PantrixIcons.Search,
    action = {
        PantrixButton(
            text = stringResource(R.string.clear_the_filter),
            onClick = { query = "" },
            variant = ButtonVariant.Outline,
            tagKey = "clear_filter"
        )
    },
    tagKey = "orders"
)
"""
)
@Composable
public fun PantrixEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    action: (@Composable () -> Unit)? = null,
    style: EmptyStateStyle? = null,
    colors: EmptyStateColors? = null,
    tagKey: String? = null
) {
    val resolved = PantrixTheme.style(EmptyStateStyle, style)
    val paint = colors.orTheme()
    val tag = rememberPantrixTestTag(COMPONENT, tagKey = tagKey)
    Column(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast(COMPONENT) {
                listOf(ContrastPair("icon on its circle", paint.icon, paint.iconContainer, ContrastNeed.Mark))
            }
            .fillMaxWidth()
            .padding(resolved.padding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(resolved.iconContainerSize)
                    .background(paint.iconContainer, resolved.iconShape.toShape()),
                contentAlignment = Alignment.Center
            ) {
                PantrixIcon(
                    imageVector = icon,
                    contentDescription = null,
                    size = resolved.iconSize.toDp(),
                    tint = paint.icon
                )
            }
        }
        Words(title, description, paint, resolved, Modifier.padding(top = if (icon != null) resolved.iconGap else 0.dp))
        if (action != null) Box(modifier = Modifier.padding(top = resolved.actionGap)) { action() }
    }
}

/** The title and the description, centred, no wider than the style lets them run, and one thing to a screen reader. */
@Composable
private fun Words(
    title: String,
    description: String?,
    paint: EmptyStateColors,
    style: EmptyStateStyle,
    modifier: Modifier
) {
    Column(
        modifier = modifier.widthIn(max = style.maxTextWidth).semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(style.textGap)
    ) {
        PantrixText(
            text = title,
            style = typeOf(style.titleRole ?: TypeRole.Title, style.titleWeight),
            color = paint.title,
            textAlign = TextAlign.Center
        )
        if (description != null) {
            PantrixText(
                text = description,
                style = typeOf(style.descriptionRole ?: TypeRole.Callout, style.descriptionWeight),
                color = paint.description,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** The type of [role], in [weight] where one is given. */
@Composable
@ReadOnlyComposable
private fun typeOf(role: TypeRole, weight: FontWeight?): TextStyle {
    val type = PantrixTheme.typography[role]
    return if (weight == null) type else type.copy(fontWeight = weight)
}

/** What the empty state is called in its tags and its findings. */
private const val COMPONENT = "EmptyState"
