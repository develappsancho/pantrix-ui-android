package com.pantrixui.android.components.elements.link

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.pantrixTextLinkStyles
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.LocalPantrixTextStyle

/**
 * A link on its own that runs [onClick]: [text] underlined in the primary colour, in a row as tall as the theme's
 * minimum touch target, so that a touch above or under the text reaches it. The click is reported to the theme's
 * analytics as a `Link` `click` event. When it is not [enabled], it keeps its underline, in the disabled text colour,
 * so that it still reads as a link, and does nothing.
 *
 * [color] is the link's own colour where it is not the theme's `primary`: its text, and the tint under the keyboard's
 * focus and a press. A disabled link keeps the theme's disabled text colour whatever is given. [style] is the base
 * text unless given, `LocalPantrixTextStyle`, the type a `PantrixText` has by itself: a link beside a text is as large
 * as the text.
 *
 * It is underlined always: told apart from the text around it by colour alone, a link is lost on whoever cannot tell
 * the two colours apart (WCAG 1.4.1), and a finger has no pointer to underline it under.
 *
 * @param text what the link says.
 * @param onClick what the link runs when it is pressed.
 * @param modifier the link's modifier.
 * @param style the link's type: `LocalPantrixTextStyle` unless given.
 * @param color the link's own colour, where it is not the theme's `primary`.
 * @param enabled whether the link can be pressed: one that cannot keeps its underline, in the disabled text colour.
 * @param tagKey the link's automation key: the link is `Link_<tagKey>`, and without one a key of where it is called.
 *   Visible text is never the key.
 */
@PantrixComponent(
    name = "Link",
    category = "elements",
    description = "A link on its own, outside a sentence: underlined text in the primary colour that runs an action " +
        "or opens a web page.",
    keywords = ["hyperlink", "anchor", "url", "web link", "href", "open browser"]
)
@PantrixExample(
    title = "Under a sign-in form",
    code = """
PantrixLink(
    text = stringResource(R.string.forgot_password),
    onClick = onForgotPassword,
    style = PantrixTheme.typography.footnote,
    tagKey = "forgot_password"
)
"""
)
@PantrixExample(
    title = "A web page",
    code = """
PantrixLink(
    text = stringResource(R.string.privacy_policy),
    url = "https://example.com/privacy",
    tagKey = "privacy_policy"
)
"""
)
@PantrixExample(
    title = "On a fill the primary colour would not read on",
    code = """
val primary = PantrixTheme.colors.primary
PantrixSurface(color = primary.color) {
    PantrixLink(
        text = stringResource(R.string.learn_more),
        onClick = onLearnMore,
        color = primary.onColor,
        tagKey = "learn_more"
    )
}
"""
)
@Composable
public fun PantrixLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalPantrixTextStyle.current,
    color: Color = Color.Unspecified,
    enabled: Boolean = true,
    tagKey: String? = null
) {
    PantrixLink(
        text = text,
        onClick = onClick,
        modifier = modifier,
        style = style,
        color = color,
        enabled = enabled,
        tagKey = tagKey,
        touchTarget = PantrixTheme.platform.minTouchTarget
    )
}

/**
 * [PantrixLink], no lower than [touchTarget]: the theme's touch target, or none where a control sets its links
 * closer and leaves a touch beside one to Compose, which reaches the nearest.
 */
@Composable
internal fun PantrixLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    style: TextStyle,
    color: Color,
    enabled: Boolean,
    tagKey: String?,
    touchTarget: Dp
) {
    val analytics = PantrixTheme.analytics
    val tag = rememberPantrixTestTag("Link", tagKey = tagKey)
    val screen = LocalTestScope.current
    LinkLayout(text, style, color, enabled, tag, modifier, touchTarget) {
        analytics.track(PantrixUiEvent("Link", "click", tag, screen, mapOf("external" to "false")))
        onClick()
    }
}

/**
 * A link on its own that opens [url] with Compose's `UriHandler`: in the browser, or the app that handles the
 * address.
 *
 * Everything else is the other [PantrixLink]'s. The `click` event says the link is external, never which address it
 * opens.
 *
 * An address that nothing on the device can open is let go, as Compose lets go of its own text's links
 * (`TextLinkScope`): the press does nothing, and the app goes on.
 *
 * @param text what the link says.
 * @param url the address the link opens.
 * @param modifier the link's modifier.
 * @param style the link's type: `LocalPantrixTextStyle` unless given, so that a link beside a text is as large as the
 *   text.
 * @param color the link's own colour, where it is not the theme's `primary`.
 * @param enabled whether the link can be pressed: one that cannot keeps its underline, in the disabled text colour.
 * @param tagKey the link's automation key: the link is `Link_<tagKey>`, and without one a key of where it is called.
 *   Visible text is never the key.
 */
@Composable
public fun PantrixLink(
    text: String,
    url: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalPantrixTextStyle.current,
    color: Color = Color.Unspecified,
    enabled: Boolean = true,
    tagKey: String? = null
) {
    val analytics = PantrixTheme.analytics
    val uriHandler = LocalUriHandler.current
    val tag = rememberPantrixTestTag("Link", tagKey = tagKey)
    val screen = LocalTestScope.current
    LinkLayout(text, style, color, enabled, tag, modifier, PantrixTheme.platform.minTouchTarget) {
        analytics.track(PantrixUiEvent("Link", "click", tag, screen, mapOf("external" to "true")))
        try {
            uriHandler.openUri(url)
        } catch (@Suppress("SwallowedException") cannot: IllegalArgumentException) {
            // No app opens the address: the press does nothing rather than end the app, as in Compose's own links.
        }
    }
}

@Composable
private fun LinkLayout(
    text: String,
    style: TextStyle,
    color: Color,
    enabled: Boolean,
    tag: String?,
    modifier: Modifier,
    touchTarget: Dp,
    onFollow: () -> Unit
) {
    val colors = PantrixTheme.colors
    val linkStyles = pantrixTextLinkStyles(color)
    val currentOnFollow by rememberUpdatedState(onFollow)
    val listener = remember { LinkInteractionListener { currentOnFollow() } }
    val annotated = remember(text, linkStyles) {
        buildAnnotatedString {
            withLink(
                LinkAnnotation.Clickable(
                    tag = LINK_ANNOTATION_TAG,
                    styles = linkStyles,
                    linkInteractionListener = listener
                )
            ) {
                append(text)
            }
        }
    }

    Box(
        modifier = modifier
            .pantrixTestTag(tag)
            // A node of its own wherever it stands: inside a component that reads what it holds as one, an alert, it
            // keeps its tag and is heard as a link, as a button there is.
            .semantics(mergeDescendants = true) {}
            .checkName("Link", text)
            // The target's height alone is kept: a link starts where a text above it starts, and a touch beside a
            // short one still reaches it, as Compose gives a small node its target without room in the layout.
            .heightIn(min = touchTarget)
            .then(if (enabled) Modifier else Modifier.semantics { disabled() }),
        contentAlignment = Alignment.CenterStart
    ) {
        if (enabled) {
            PantrixText(text = annotated, style = style)
        } else {
            // Still underlined: without it a disabled link reads as plain text, not as a link that cannot be followed.
            PantrixText(
                text = text,
                style = style.copy(textDecoration = TextDecoration.Underline),
                color = colors.textDisabled
            )
        }
    }
}

/** The link's annotation tag. It names the kind of annotation for Compose; it is never shown or announced. */
private const val LINK_ANNOTATION_TAG = "PantrixLink"
