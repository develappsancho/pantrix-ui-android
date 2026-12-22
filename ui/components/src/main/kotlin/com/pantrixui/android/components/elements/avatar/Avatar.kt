package com.pantrixui.android.components.elements.avatar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.takeOrElse
import androidx.compose.ui.util.fastRoundToInt
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.edge
import com.pantrixui.android.components.elements.text.HALF_A_CAPITAL
import com.pantrixui.android.components.elements.text.drawnBaseline
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.style.toShape

/**
 * How an avatar is coloured where no picture covers it: one of the theme's colour roles, so a brand changes every
 * avatar at once.
 *
 * An avatar is filled in every tone, from the role's `color` and `onColor`, as initials on a solid circle are drawn
 * everywhere else. The role's pale `container` is chosen for an area as wide as the screen, and a circle of it 32dp
 * across is lost on a white page.
 *
 * A tone says nothing by itself: a screen reader hears the avatar's description and not its colour, so what a colour
 * is to mean has to be in the words beside it.
 */
public enum class AvatarTone {
    /** The brand's colour: the person using the app. */
    Primary,

    /** A distinction with no judgement in it: a guest, a group, an account that is not a person. */
    Info,

    /** Someone or something in good standing. */
    Success,

    /** Someone or something to look at. */
    Warning,

    /** Someone or something that failed or is blocked. */
    Danger,

    /** No meaning at all: a grey for the initials to sit on. The default. */
    Neutral
}

/**
 * The picture of a person or a thing: a photograph, the initials of a name, or an icon standing for either.
 *
 * The avatar draws its [initials], or its [icon] where it has none, on its [tone]. With neither it is the plain
 * shape in its tone. A picture is drawn over them, so the initials show while it loads and where it fails, and are
 * covered once it is there. A picture with parts that can be seen through shows what is under them: give such a
 * picture alone, without initials or an icon.
 *
 * Pantrix loads no pictures. [image] is a slot, so an app draws one with whatever it already uses: an image loader,
 * a `PantrixImage` of a resource, a canvas of its own. The slot is as large as the avatar and cut to its shape. A
 * picture that is not square is fitted by its own rule, so ask for `ContentScale.Crop`.
 *
 * Initials are drawn as they are written. They are not put in upper case: `i` becomes `İ` in Turkish and `I`
 * everywhere else, and an avatar is not the place to get a name wrong. Pass what should be drawn. Two letters of it
 * are kept, without the spaces between them. How a name is shortened is the app's to say, and its language's.
 *
 * The initials and the icon are a share of the avatar, so one of any size keeps its proportions, whether the size is
 * given as [size] or by [modifier]. The initials keep that share at every font scale: an avatar does not grow with
 * the text around it, and letters that grew would leave it.
 *
 * With a [contentDescription] the avatar is announced as an image by that name. Without one it is hidden from screen
 * readers, which is right beside a name they already read. The initials are never read out: they are what the
 * description shortens. An avatar is drawn and not pressed. One that opens a profile goes inside what takes the
 * press, a button or a list's row.
 *
 * @param contentDescription what a screen reader says for the avatar, usually the name it stands for, or null to hide
 *   the avatar from it.
 * @param modifier the avatar's modifier. A size given here goes over [size].
 * @param initials the letters to draw, usually one or two. More than two are cut, and none leaves the [icon].
 * @param icon what is drawn where there are no initials: a person, a group, a company.
 * @param tone the colour under the initials or the icon, and theirs. A picture covers it.
 * @param colors this avatar's own colours, in place of its tone's: the ones it sets, with the tone's for the rest, and
 *   an edge around it where [AvatarColors.border] gives one.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param size the avatar's width and height: the style's unless given.
 * @param tagKey the avatar's automation key: it is `Avatar_<tagKey>`, and is tagged only when given one.
 * @param image a picture that fills the avatar, over the initials or the icon. What it says of itself is not read:
 *   the avatar's description stands for both.
 */
@PantrixComponent(
    name = "Avatar",
    category = "elements",
    description = "The picture of a person or a thing: a photograph the app loads, over the initials of a name or " +
        "an icon that stand in for it.",
    keywords = ["profile picture", "user image", "initials", "user photo", "account"]
)
@PantrixExample(
    title = "Initials beside a name that is already read",
    code = """
Row(
    horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
    verticalAlignment = Alignment.CenterVertically
) {
    PantrixAvatar(contentDescription = null, initials = member.initials)
    PantrixText(text = member.name)
}
"""
)
@PantrixExample(
    title = "A photograph the app loads, over initials that show until it is there",
    code = """
PantrixAvatar(contentDescription = member.name, initials = member.initials, tagKey = member.id) {
    AsyncImage(model = member.photoUrl, contentDescription = null, contentScale = ContentScale.Crop)
}
"""
)
@PantrixExample(
    title = "An icon in the brand's colour, large, at the top of a profile",
    code = """
PantrixAvatar(
    contentDescription = stringResource(R.string.your_account),
    icon = PantrixIcons.Person,
    tone = AvatarTone.Primary,
    size = 72.dp
)
"""
)
@PantrixExample(
    title = "A team in its own colour",
    code = """
PantrixAvatar(
    contentDescription = team.name,
    initials = team.initials,
    colors = AvatarColors(container = team.color, content = team.onColor)
)
"""
)
@Composable
public fun PantrixAvatar(
    contentDescription: String?,
    modifier: Modifier = Modifier,
    initials: String? = null,
    icon: ImageVector? = null,
    tone: AvatarTone = AvatarTone.Neutral,
    colors: AvatarColors? = null,
    style: AvatarStyle? = null,
    size: Dp = PantrixTheme.style(AvatarStyle, style).size,
    tagKey: String? = null,
    image: (@Composable () -> Unit)? = null
) {
    val resolved = PantrixTheme.style(AvatarStyle, style)
    val own = colors.orToneOf(tone)
    val letters = remember(initials) { initials.orEmpty().firstLetters() }
    // Made anew when the density, the layout's direction or the fonts change, and the letters are laid out by it:
    // what is drawn is kept by the draw modifier itself, so the measurer keeps nothing.
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val type = PantrixTheme.typography.label.let { label ->
        label.copy(fontWeight = resolved.initialsWeight ?: label.fontWeight)
    }
    val shape = resolved.shape.toShape()
    val mark = if (letters.isEmpty() && icon != null) rememberVectorPainter(icon) else null
    val face = remember(own, letters, type, measurer, mark, resolved) {
        AvatarFace(colors = own, letters = letters, type = type, measurer = measurer, icon = mark, style = resolved)
    }
    // Not tagged without a key: an avatar on its own is rarely what a test binds to.
    val tag = if (tagKey != null) rememberPantrixTestTag(component = "Avatar", tagKey = tagKey) else null

    // The caller's modifier comes first, so a size it sets is the avatar's and a padding it sets is around it. The
    // slot takes the avatar's size from the box, so a picture fills it whatever its own size, and the shape cuts it.
    Box(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("Avatar", contentDescription)
            .checkContrast("Avatar") {
                // Initials are words, an icon a mark; an avatar of neither draws nothing on its fill.
                val need = if (letters.isNotEmpty()) ContrastNeed.Text else ContrastNeed.Mark.takeIf { icon != null }
                listOfNotNull(need?.let { ContrastPair("content on container", own.content, own.container, it) })
            }
            .size(size.takeOrElse { resolved.size })
            .clip(shape)
            .avatarFace(face)
            // After the face and the picture, so that the edge is drawn over a picture that fills the avatar.
            .thenIf(own.border.isSpecified) { edge(resolved.borderWidth, own.border, shape) }
            .avatarSemantics(contentDescription, letters),
        propagateMinConstraints = true
    ) {
        image?.invoke()
    }
}

/** What an avatar draws under its picture, and what it is drawn with. */
@Immutable
private class AvatarFace(
    val colors: AvatarColors,
    val letters: String,
    val type: TextStyle,
    val measurer: TextMeasurer,
    val icon: Painter?,
    val style: AvatarStyle
)

/**
 * Draws the tone, and the initials or the icon on it, sized by the avatar as it was laid out and not as it was asked
 * for: a share of its shorter side.
 */
private fun Modifier.avatarFace(face: AvatarFace): Modifier = drawWithCache {
    // An avatar with no room has nothing to set letters in, or to size an icon by.
    val content = when {
        size.minDimension <= 0f -> null
        face.letters.isNotEmpty() -> initialsOf(face)
        face.icon != null -> iconOf(face, face.icon)
        else -> null
    }
    onDrawBehind {
        drawRect(face.colors.container)
        content?.invoke(this)
    }
}

/**
 * The initials, laid out once for this size: in the middle of the avatar, and as wide as they are, so that letters too
 * wide for it are cut by its shape on both sides, and are never wrapped or ended in an ellipsis.
 *
 * They are set by their capitals and not by their line: the middle of a capital is put on the middle of the avatar. A
 * line has more room above its letters than below them, and letters centred by their line sit low in a circle.
 */
private fun CacheDrawScope.initialsOf(face: AvatarFace): DrawScope.() -> Unit {
    val height = size.minDimension * face.style.initialsScale
    val layout = face.measurer.measure(
        text = face.letters,
        style = face.type.copy(
            color = face.colors.content,
            // A size is given in sp, which the font scale multiplies: taking it from pixels divides by the scale first.
            fontSize = height.toSp(),
            lineHeight = TextUnit.Unspecified,
            // The letters say which way they run, and not the page: Latin initials read the same in an Arabic app.
            textDirection = TextDirection.Content
        ),
        softWrap = false,
        maxLines = 1
    )
    val baseline = (size.height / 2f + height * HALF_A_CAPITAL).fastRoundToInt()
    val topLeft = Offset(
        x = ((size.width - layout.size.width) / 2f).fastRoundToInt().toFloat(),
        y = (baseline - layout.drawnBaseline()).toFloat()
    )
    return { drawText(textLayoutResult = layout, topLeft = topLeft) }
}

/** The icon in the tone's content colour, in the middle of the avatar. */
private fun CacheDrawScope.iconOf(
    face: AvatarFace,
    icon: Painter
): DrawScope.() -> Unit {
    val side = size.minDimension * face.style.iconScale
    val tint = ColorFilter.tint(face.colors.content)
    val left = ((size.width - side) / 2f).fastRoundToInt().toFloat()
    val top = ((size.height - side) / 2f).fastRoundToInt().toFloat()
    return { translate(left, top) { with(icon) { draw(size = Size(side, side), colorFilter = tint) } } }
}

/**
 * One node for the avatar, and none for what is in it: an image by its description, or hidden.
 *
 * Where it is described the initials are its text, which a test can read and a screen reader does not, since a
 * description goes before a text. A hidden avatar says nothing at all, not even its initials: a row that merges what
 * is in it, a list's row that is pressed as one, takes in what its children say, and with initials for its text a
 * hidden avatar beside a name would be read as "AL, Ada Lovelace".
 *
 * What the picture says of itself is cleared and not merged. A node that merges its children is read as its
 * description and then its children, and Android moves the description to a child of its own to read them in that
 * order: with a picture that has semantics, the avatar's text was left on it alone, and its initials were read out.
 */
private fun Modifier.avatarSemantics(
    contentDescription: String?,
    letters: String
): Modifier = clearAndSetSemantics {
    if (contentDescription != null) {
        this.contentDescription = contentDescription
        role = Role.Image
        if (letters.isNotEmpty()) text = AnnotatedString(letters)
    } else {
        hideFromAccessibility()
    }
}

/**
 * These colours with the colours of [tone]'s role where one is not set: what an avatar is drawn in. An avatar is
 * filled in every tone, from the role's `color` and `onColor`.
 */
@Composable
@ReadOnlyComposable
internal fun AvatarColors?.orToneOf(tone: AvatarTone): AvatarColors {
    val theme = PantrixTheme.colors
    val role = tone.role(theme)
    val own = this ?: AvatarColors()
    return AvatarColors(
        container = own.container.takeOrElse { role.color },
        content = own.content.takeOrElse {
            theme.contentOn(own.container, usual = role.color, otherwise = role.onColor)
        },
        border = own.border
    )
}

/** The theme's role this tone names. */
private fun AvatarTone.role(colors: PantrixColors): PantrixColor = when (this) {
    AvatarTone.Primary -> colors.primary
    AvatarTone.Info -> colors.info
    AvatarTone.Success -> colors.success
    AvatarTone.Warning -> colors.warning
    AvatarTone.Danger -> colors.danger
    AvatarTone.Neutral -> colors.neutral
}
