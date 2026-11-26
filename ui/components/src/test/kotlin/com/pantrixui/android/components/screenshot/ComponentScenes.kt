package com.pantrixui.android.components.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.painter.BrushPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.autotext.PantrixAutoText
import com.pantrixui.android.components.elements.avatar.AvatarStyle
import com.pantrixui.android.components.elements.avatar.AvatarTone
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.badge.BadgeOverlap
import com.pantrixui.android.components.elements.badge.BadgeStyle
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.elements.badge.PantrixBadgedBox
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.button.buttonColors
import com.pantrixui.android.components.elements.buttongroup.GroupButton
import com.pantrixui.android.components.elements.buttongroup.PantrixButtonGroup
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.checkbox.PantrixTriStateCheckbox
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.divider.DividerAlign
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.divider.PantrixVerticalDivider
import com.pantrixui.android.components.elements.filedrop.DropLook
import com.pantrixui.android.components.elements.filedrop.FileDropColors
import com.pantrixui.android.components.elements.filedrop.FileDropStyle
import com.pantrixui.android.components.elements.filedrop.FileDropZone
import com.pantrixui.android.components.elements.filedrop.PantrixFileDrop
import com.pantrixui.android.components.elements.filedrop.PantrixFileItem
import com.pantrixui.android.components.elements.filedrop.dropWordsOf
import com.pantrixui.android.components.elements.filedrop.orTheme
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.image.PantrixImage
import com.pantrixui.android.components.elements.keycaps.KeycapsSize
import com.pantrixui.android.components.elements.keycaps.PantrixKeycaps
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioGroup
import com.pantrixui.android.components.elements.radiobutton.RadioOption
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.skeleton.PantrixSkeleton
import com.pantrixui.android.components.elements.skeleton.PantrixSkeletonText
import com.pantrixui.android.components.elements.spinner.PantrixSpinner
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.inputs.autoresizetextfield.PantrixAutoResizeTextField
import com.pantrixui.android.components.inputs.filledautoresizetextfield.PantrixFilledAutoResizeTextField
import com.pantrixui.android.components.inputs.filledsecuretextfield.PantrixFilledSecureTextField
import com.pantrixui.android.components.inputs.filledtextarea.PantrixFilledTextArea
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField
import com.pantrixui.android.components.inputs.textarea.PantrixTextArea
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixBreakpoints
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixDateRange
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.date.PantrixTimePoint
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixFinding
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.LocalPantrixMotion
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.typography.TypeRole
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

// The scenes of the screenshot tests, one per component, each drawn once in the light theme and once in the dark one:
// the scenes Pantrix UI's Compose Multiplatform library draws under the same names, so that the parity check can lay
// the two libraries' images side by side.

/** The tag of the frame a scene is drawn in, which is what each screenshot takes. */
internal const val FRAME = "frame"

/**
 * The theme a scene is drawn in: Pantrix's own, light or [dark], with motion off, so that nothing is caught moving.
 *
 * The tests wrap every scene in it, once for each: a colour that reads in the light theme and not in the dark one
 * shows only where the dark one is drawn.
 */
@Composable
internal fun SceneTheme(
    dark: Boolean,
    content: @Composable () -> Unit
) {
    PantrixTheme(darkTheme = dark, motion = PantrixMotion(reduceMotion = true), content = content)
}

/** The frame a scene is drawn in: a 360dp surface with square corners holding the scene in a column. */
@Composable
internal fun ScreenshotFrame(content: @Composable ColumnScope.() -> Unit) {
    PantrixSurface(modifier = Modifier.testTag(FRAME).width(FRAME_WIDTH), shape = RectangleShape) {
        Column(
            modifier = Modifier.padding(PantrixTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            content = content
        )
    }
}

/**
 * The frame of a scene that belongs on the page itself rather than on a surface, as a card does: as wide as
 * [ScreenshotFrame], on the theme's background.
 */
@Composable
internal fun PageFrame(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .testTag(FRAME)
            .width(FRAME_WIDTH)
            .background(PantrixTheme.colors.background)
            .padding(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        content = content
    )
}

/** Every variant, and beside it the same variant disabled: without a fill of its own, a button has none. */
@Composable
internal fun ButtonScene() {
    ScreenshotFrame {
        ButtonVariant.entries.forEach { variant ->
            Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
                PantrixButton(text = variant.name, onClick = {}, variant = variant)
                PantrixButton(text = "Disabled", onClick = {}, variant = variant, enabled = false)
            }
        }
    }
}

/** Every variant, then every size, then every variant disabled: without a fill of its own, a button has none. */
@Composable
internal fun IconButtonScene() {
    ScreenshotFrame {
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
            ButtonVariant.entries.forEach { variant ->
                PantrixIconButton(
                    imageVector = PantrixIcons.Close,
                    contentDescription = variant.name,
                    onClick = {},
                    variant = variant
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ButtonSize.entries.forEach { size ->
                PantrixIconButton(
                    imageVector = PantrixIcons.Check,
                    contentDescription = size.name,
                    onClick = {},
                    variant = ButtonVariant.Soft,
                    size = size
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
            ButtonVariant.entries.forEach { variant ->
                PantrixIconButton(
                    imageVector = PantrixIcons.Plus,
                    contentDescription = "Disabled",
                    onClick = {},
                    variant = variant,
                    enabled = false
                )
            }
        }
    }
}

/** Each type role by name, then the secondary colour, a line cut short, and a heading. */
@Composable
internal fun TextScene() {
    ScreenshotFrame {
        val typography = PantrixTheme.typography
        listOf(
            "Display" to typography.display,
            "Headline" to typography.headline,
            "Title" to typography.title,
            "Callout" to typography.callout,
            "Body" to typography.body,
            "Label" to typography.label,
            "Footnote" to typography.footnote,
            "Caption" to typography.caption,
            "Code" to typography.code
        ).forEach { (name, style) -> PantrixText(text = name, style = style) }
        PantrixText(text = "Supporting text in the secondary colour", color = PantrixTheme.colors.textSecondary)
        PantrixText(text = "A line too long for its width ends in an ellipsis instead of wrapping", maxLines = 1)
        PantrixText(text = "A section heading", style = typography.title, role = TextRole.Heading(level = 2))
    }
}

/**
 * Texts that shrink to fit, each as wide as the frame: an amount at its size, the same style around an amount too
 * long for a line, which is set smaller, and under it the text that does not shrink and is cut, a line too long for
 * the smallest size, which ends in an ellipsis, a heading on two lines, set smaller when its lines run out, and a
 * paragraph as large as a box of a height of its own lets it be.
 */
@Composable
internal fun AutoTextScene() {
    ScreenshotFrame {
        val typography = PantrixTheme.typography
        PantrixAutoText(text = AUTO_AMOUNT, modifier = Modifier.fillMaxWidth(), style = typography.display)
        PantrixAutoText(text = AUTO_LONG_AMOUNT, modifier = Modifier.fillMaxWidth(), style = typography.display)
        PantrixText(text = AUTO_LONG_AMOUNT, style = typography.display, maxLines = 1)
        PantrixAutoText(text = AUTO_LINE, modifier = Modifier.fillMaxWidth(), style = typography.headline)
        PantrixAutoText(
            text = AUTO_HEADING,
            modifier = Modifier.fillMaxWidth(),
            style = typography.headline,
            minFontSize = typography.body.fontSize,
            maxLines = 2,
            role = TextRole.Heading(level = 2)
        )
        PantrixAutoText(
            text = FILLED_TEXT_FIELD_NOTE,
            modifier = Modifier
                .fillMaxWidth()
                .height(AUTO_BOX_HEIGHT)
                .background(PantrixTheme.colors.neutral.container),
            style = typography.title,
            textAlign = TextAlign.Center,
            maxLines = Int.MAX_VALUE
        )
    }
}

/** Every icon in the content colour, then one tinted in each accent role. */
@Composable
internal fun IconScene() {
    ScreenshotFrame {
        ICONS.chunked(ICONS_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
                row.forEach { icon -> PantrixIcon(imageVector = icon, contentDescription = null) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            val colors = PantrixTheme.colors
            listOf(colors.primary, colors.success, colors.warning, colors.danger).forEach { role ->
                PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, tint = role.color)
            }
        }
    }
}

/**
 * A vector in its own colours, tinted, and tinted at half opacity; a brush painter cropped to its box; and a bitmap
 * scaled up without smoothing.
 */
@Composable
internal fun ImageScene() {
    ScreenshotFrame {
        val colors = PantrixTheme.colors
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            PantrixImage(imageVector = PantrixIcons.Star, modifier = Modifier.size(IMAGE_SIZE))
            PantrixImage(
                imageVector = PantrixIcons.Star,
                modifier = Modifier.size(IMAGE_SIZE),
                colorFilter = ColorFilter.tint(colors.primary.color)
            )
            PantrixImage(
                imageVector = PantrixIcons.Star,
                modifier = Modifier.size(IMAGE_SIZE),
                colorFilter = ColorFilter.tint(colors.primary.color),
                alpha = 0.5f
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            val gradient = remember(colors) {
                BrushPainter(Brush.linearGradient(listOf(colors.primary.color, colors.danger.color)))
            }
            PantrixImage(
                painter = gradient,
                modifier = Modifier.size(width = 120.dp, height = 72.dp),
                contentScale = ContentScale.Crop
            )
            PantrixImage(
                bitmap = rememberCheckerboard(dark = colors.textPrimary, light = colors.divider),
                modifier = Modifier.size(width = 72.dp, height = 72.dp),
                contentScale = ContentScale.FillBounds,
                filterQuality = FilterQuality.None
            )
        }
    }
}

/**
 * Initials in every tone; an icon, an icon in the brand's colour, the plain shape, a gradient and a bitmap that fill
 * the avatar over its initials, and initials in lower case, as they were written; sizes from a comment's to a
 * profile's; corners from the shape scale; and an avatar beside the name it stands for.
 */
@Composable
internal fun AvatarScene() {
    ScreenshotFrame {
        val between = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        Row(horizontalArrangement = between) {
            AvatarTone.entries.forEachIndexed { index, tone ->
                PantrixAvatar(contentDescription = null, initials = AVATAR_INITIALS[index], tone = tone)
            }
        }
        Row(horizontalArrangement = between) {
            PantrixAvatar(contentDescription = null, icon = PantrixIcons.Person)
            PantrixAvatar(contentDescription = null, icon = PantrixIcons.Folder, tone = AvatarTone.Primary)
            PantrixAvatar(contentDescription = null)
            PantrixAvatar(contentDescription = null, initials = "AL") { AvatarGradient() }
            PantrixAvatar(contentDescription = null, initials = "AL") { AvatarCheckerboard() }
            PantrixAvatar(contentDescription = null, initials = "ik")
        }
        Row(horizontalArrangement = between, verticalAlignment = Alignment.CenterVertically) {
            AVATAR_SIZES.forEach { size ->
                PantrixAvatar(contentDescription = null, initials = "GH", tone = AvatarTone.Primary, size = size)
            }
        }
        Row(horizontalArrangement = between) {
            val rounded = AvatarStyle(shape = ShapeRole.Medium)
            PantrixAvatar(contentDescription = null, initials = "AL", style = rounded)
            PantrixAvatar(contentDescription = null, icon = PantrixIcons.Star, tone = AvatarTone.Info, style = rounded)
            PantrixAvatar(contentDescription = null, style = rounded) { AvatarGradient() }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixAvatar(contentDescription = null, initials = "AL")
            Column {
                PantrixText(text = "Ada Lovelace", style = PantrixTheme.typography.label)
                PantrixText(
                    text = "Mathematician",
                    style = PantrixTheme.typography.footnote,
                    color = PantrixTheme.colors.textSecondary
                )
            }
        }
    }
}

/**
 * A dot and counts that grow from nothing to past the most that is written out; a count and a dot in every tone; a
 * lower and a higher most; and a badge whose style makes it larger.
 */
@Composable
internal fun BadgeScene() {
    ScreenshotFrame {
        val between = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        Row(horizontalArrangement = between, verticalAlignment = Alignment.CenterVertically) {
            PantrixBadge()
            BADGE_COUNTS.forEach { count -> PantrixBadge(count = count) }
        }
        Row(horizontalArrangement = between, verticalAlignment = Alignment.CenterVertically) {
            BadgeTone.entries.forEach { tone -> PantrixBadge(count = BADGE_COUNT, tone = tone) }
            BadgeTone.entries.forEach { tone -> PantrixBadge(tone = tone) }
        }
        Row(horizontalArrangement = between, verticalAlignment = Alignment.CenterVertically) {
            PantrixBadge(count = BADGE_MANY, maxCount = BADGE_LOW_MOST)
            PantrixBadge(count = BADGE_MANY, maxCount = BADGE_HIGH_MOST)
            PantrixBadge(count = BADGE_COUNT, style = BADGE_LARGE)
            PantrixBadge(count = BADGE_MANY, style = BADGE_LARGE)
            PantrixBadge(style = BADGE_LARGE)
        }
    }
}

/**
 * Shortcuts of two, three and four keys at the end of a row, as Android writes them; then the small caps in a sentence,
 * on the line of its words.
 */
@Composable
internal fun KeycapsScene() {
    ScreenshotFrame {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixKeycaps(shortcut = PantrixShortcut(Key.K, ctrl = true))
            PantrixKeycaps(shortcut = PantrixShortcut(Key.C, ctrl = true, shift = true))
            PantrixKeycaps(shortcut = PantrixShortcut(Key.F, ctrl = true, shift = true, alt = true))
        }
        Row {
            PantrixText(text = "or press ", modifier = Modifier.alignByBaseline())
            PantrixKeycaps(
                shortcut = PantrixShortcut(Key.V, ctrl = true),
                modifier = Modifier.alignByBaseline(),
                size = KeycapsSize.Small
            )
            PantrixText(text = " anywhere", modifier = Modifier.alignByBaseline())
        }
    }
}

/**
 * On an icon, a dot and one digit on its corner, a digit on the corner where lines start, a dot at the bottom, and a
 * capped count, which grows away from the icon; on round avatars, a count on the circle, a status dot at the bottom of
 * it and a capped count, and a count on the corner of a square one; and a label with a dot, on the line of the text
 * beside it.
 */
@Composable
internal fun BadgedBoxScene() {
    ScreenshotFrame {
        val between = Arrangement.spacedBy(PantrixTheme.spacing.xl)
        Row(modifier = Modifier.padding(top = PantrixTheme.spacing.sm), horizontalArrangement = between) {
            PantrixBadgedBox(badge = { PantrixBadge() }) { BadgedIcon() }
            PantrixBadgedBox(badge = { PantrixBadge(count = BADGE_COUNT) }) { BadgedIcon() }
            PantrixBadgedBox(badge = { PantrixBadge(count = BADGE_COUNT) }, alignment = Alignment.TopStart) {
                BadgedIcon()
            }
            PantrixBadgedBox(badge = { PantrixBadge(tone = BadgeTone.Primary) }, alignment = Alignment.BottomEnd) {
                BadgedIcon()
            }
            PantrixBadgedBox(badge = { PantrixBadge(count = BADGE_MANY) }) { BadgedIcon() }
        }
        Row(modifier = Modifier.padding(top = PantrixTheme.spacing.sm), horizontalArrangement = between) {
            PantrixBadgedBox(badge = { PantrixBadge(count = BADGE_COUNT) }, overlap = BadgeOverlap.Circular) {
                PantrixAvatar(contentDescription = null, initials = "AL")
            }
            PantrixBadgedBox(
                badge = { PantrixBadge(tone = BadgeTone.Success, style = BADGE_LARGE) },
                alignment = Alignment.BottomEnd,
                overlap = BadgeOverlap.Circular
            ) {
                PantrixAvatar(contentDescription = null, initials = "GH", tone = AvatarTone.Primary)
            }
            PantrixBadgedBox(badge = { PantrixBadge(count = BADGE_MANY) }, overlap = BadgeOverlap.Circular) {
                PantrixAvatar(contentDescription = null, icon = PantrixIcons.Person)
            }
            PantrixBadgedBox(badge = { PantrixBadge(count = BADGE_COUNT) }) {
                PantrixAvatar(contentDescription = null, initials = "PX", style = AvatarStyle(shape = ShapeRole.Medium))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixText(text = "Inbox", modifier = Modifier.alignByBaseline(), style = PantrixTheme.typography.title)
            PantrixBadgedBox(badge = { PantrixBadge() }, modifier = Modifier.alignByBaseline()) {
                PantrixText(text = "new", style = PantrixTheme.typography.footnote)
            }
        }
    }
}

/** What a badge sits on most often: an icon, at its own size. */
@Composable
private fun BadgedIcon() {
    PantrixIcon(imageVector = PantrixIcons.Inbox, contentDescription = null)
}

/**
 * Actions, one of them with an icon and one disabled; filters that are off, on and off with an icon; disabled
 * filters, off and on, and a disabled value; values with their remove buttons, one of them a button with an icon
 * too; and a label too long for the frame, which gives way while its icon and its remove button stay whole.
 */
@Composable
internal fun ChipScene() {
    ScreenshotFrame {
        val between = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        Row(horizontalArrangement = between) {
            PantrixChip(label = "Share", onClick = {})
            PantrixChip(label = "Calendar", onClick = {}, leadingIcon = PantrixIcons.Calendar)
            PantrixChip(label = "Disabled", onClick = {}, enabled = false)
        }
        Row(horizontalArrangement = between) {
            PantrixChip(label = "In stock", selected = false, onSelectedChange = {})
            PantrixChip(label = "On sale", selected = true, onSelectedChange = {})
            PantrixChip(label = "Starred", selected = false, onSelectedChange = {}, leadingIcon = PantrixIcons.Star)
        }
        Row(horizontalArrangement = between) {
            PantrixChip(label = "Off", selected = false, onSelectedChange = {}, enabled = false)
            PantrixChip(label = "On", selected = true, onSelectedChange = {}, enabled = false)
            PantrixChip(label = "Swift", onClick = null, onRemove = {}, enabled = false)
        }
        Row(horizontalArrangement = between) {
            PantrixChip(label = "Kotlin", onClick = null, onRemove = {})
            PantrixChip(label = "Ada Lovelace", onClick = {}, leadingIcon = PantrixIcons.Person, onRemove = {})
        }
        PantrixChip(label = CHIP_LONG, onClick = null, leadingIcon = PantrixIcons.Folder, onRemove = {})
    }
}

/**
 * Three segments sharing the frame's width with the middle one chosen; segments with icons; segments as wide as their
 * labels; a segment that cannot be chosen; a disabled control, which keeps its pill; and a control with nothing chosen.
 */
@Composable
internal fun SegmentButtonScene() {
    ScreenshotFrame {
        PantrixSegmentButton(options = SEGMENT_SORTS, selected = "cheapest", onSelect = {})
        PantrixSegmentButton(options = SEGMENT_VIEWS, selected = "list", onSelect = {})
        PantrixSegmentButton(options = SEGMENT_SPANS, selected = "week", onSelect = {}, fullWidth = false)
        PantrixSegmentButton(options = SEGMENT_ONE_CLOSED, selected = "newest", onSelect = {})
        PantrixSegmentButton(options = SEGMENT_SORTS, selected = "nearest", onSelect = {}, enabled = false)
        PantrixSegmentButton(options = SEGMENT_SORTS, selected = null, onSelect = {})
    }
}

/**
 * Attached groups in the outline, solid and soft variants, with an icon before a label and a button that is an icon
 * alone; a row of text buttons of which one cannot be pressed and one deletes; a disabled group; a group in a role's
 * colours; a column; and two buttons apart, sharing the frame's width.
 */
@Composable
internal fun ButtonGroupScene() {
    ScreenshotFrame {
        PantrixButtonGroup(buttons = GROUP_CLIPBOARD)
        PantrixButtonGroup(buttons = GROUP_CLIPBOARD, variant = ButtonVariant.Solid)
        PantrixButtonGroup(buttons = GROUP_CLIPBOARD, variant = ButtonVariant.Soft)
        PantrixButtonGroup(buttons = GROUP_RECORD, variant = ButtonVariant.Text)
        PantrixButtonGroup(buttons = GROUP_CLIPBOARD, enabled = false)
        PantrixButtonGroup(
            buttons = GROUP_CLIPBOARD,
            colors = PantrixTheme.colors.success.buttonColors(ButtonVariant.Outline)
        )
        PantrixButtonGroup(buttons = GROUP_RECORD, orientation = Orientation.Vertical)
        PantrixButtonGroup(buttons = GROUP_FOOTER, attached = false, equalWidth = true)
    }
}

/**
 * A link that runs an action, one that opens a page in the footnote style, a disabled one, and one that stands apart
 * from any sentence, underlined only under a pointer where the platform has one.
 */
@Composable
internal fun LinkScene() {
    ScreenshotFrame {
        PantrixLink(text = "Forgot your password?", onClick = {})
        PantrixLink(
            text = "Privacy policy",
            url = "https://example.com/privacy",
            style = PantrixTheme.typography.footnote
        )
        PantrixLink(text = "Not available yet", onClick = {}, enabled = false)
        // Underlined at rest, as every link is: one that stands apart as much as one in a sentence.
        PantrixLink(text = "Terms", onClick = {})
    }
}

/** A line between rows, an indented one, a label in each place, a thick coloured one, and vertical ones. */
@Composable
internal fun DividerScene() {
    ScreenshotFrame {
        PantrixText(text = "Profile")
        PantrixDivider()
        PantrixText(text = "Security")
        PantrixDivider(startIndent = PantrixTheme.spacing.xl)
        DividerAlign.entries.forEach { align -> PantrixDivider(label = align.name, align = align) }
        PantrixDivider(color = PantrixTheme.colors.primary.color, thickness = 2.dp)
        Row(
            modifier = Modifier.height(PantrixTheme.spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixText(text = "Bold")
            PantrixVerticalDivider()
            PantrixText(text = "Italic")
            PantrixVerticalDivider()
            PantrixText(text = "Link")
        }
    }
}

/**
 * Still, as it is under reduced motion: three sizes, one coloured, and one on a primary surface, where it takes the
 * surface's content colour.
 */
@Composable
internal fun SpinnerScene() {
    ScreenshotFrame {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixSpinner()
            PantrixSpinner(size = PantrixTheme.spacing.xl)
            PantrixSpinner(size = PantrixTheme.spacing.xxl)
            PantrixSpinner(color = PantrixTheme.colors.success.color)
            PantrixSurface(color = PantrixTheme.colors.primary.color, shape = PantrixTheme.shapes.full) {
                PantrixSpinner(modifier = Modifier.padding(PantrixTheme.spacing.sm))
            }
        }
    }
}

/** Still, as it is under reduced motion: an avatar and a line beside it, and a block for a picture. */
@Composable
internal fun SkeletonScene() {
    ScreenshotFrame {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixSkeleton(modifier = Modifier.size(PantrixTheme.spacing.xxl), shape = PantrixTheme.shapes.full)
            PantrixSkeleton(modifier = Modifier.weight(1f).height(PantrixTheme.spacing.md))
        }
        PantrixSkeleton(
            modifier = Modifier.fillMaxWidth().height(SKELETON_BLOCK_HEIGHT),
            shape = PantrixTheme.shapes.md
        )
    }
}

/** Still, as it is under reduced motion: a paragraph, and two thinner lines. */
@Composable
internal fun SkeletonTextScene() {
    ScreenshotFrame {
        PantrixSkeletonText(lines = 3)
        PantrixSkeletonText(lines = 2, lineHeight = PantrixTheme.spacing.sm)
    }
}

/** A tinted surface, an outlined one, a raised one, and one filled with an accent, each lending its text a colour. */
@Composable
internal fun SurfaceScene() {
    ScreenshotFrame {
        val colors = PantrixTheme.colors
        val spacing = PantrixTheme.spacing
        PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.primary.container) {
            PantrixText(text = "Tinted", modifier = Modifier.padding(spacing.lg))
        }
        PantrixSurface(modifier = Modifier.fillMaxWidth(), border = colors.divider, shape = PantrixTheme.shapes.lg) {
            PantrixText(text = "Outlined", modifier = Modifier.padding(spacing.lg))
        }
        PantrixSurface(modifier = Modifier.fillMaxWidth(), elevation = 6.dp) {
            PantrixText(text = "Raised", modifier = Modifier.padding(spacing.lg))
        }
        PantrixSurface(color = colors.danger.color, shape = PantrixTheme.shapes.full) {
            PantrixText(text = "Filled", modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.sm))
        }
    }
}

/**
 * A drop zone three ways, and the rows of the files it took. The zone as it waits, in the platform's words, with what
 * it takes under it; as something is dragged over it; and showing a refusal, its edge and its reason in the danger
 * colour. Under them, a file being sent, with its bar, and one that failed, both with their remove buttons.
 */
@Composable
internal fun FileDropScene() {
    val look = DropLook(PantrixTheme.style(FileDropStyle), (null as FileDropColors?).orTheme(), tag = null)
    val words = dropWordsOf(null)
    ScreenshotFrame {
        PantrixFileDrop(onFiles = {}, supportingText = "PDF or a picture, up to 10 MB", picker = { _, _ -> })
        FileDropZone(
            look = look,
            words = words,
            over = true,
            enabled = true,
            errorWords = null,
            source = remember { MutableInteractionSource() },
            onBrowse = {},
            onOver = {},
            onDropped = {}
        )
        PantrixFileDrop(
            onFiles = {},
            supportingText = "This kind is not taken: notes.txt",
            error = true,
            picker = { _, _ -> }
        )
        PantrixFileItem(
            name = "Quarterly report for the board 2026.pdf",
            size = 1_250_000,
            onRemove = {},
            progress = 0.4f
        )
        PantrixFileItem(name = "Scan.png", size = 12_400_000, onRemove = {}, error = "Larger than 10 MB")
    }
}

/**
 * Boxes without a label, in each state; then, with their labels, one that is not checked, a checked one with its
 * supporting text, an indeterminate one, a label that runs to a second line, one in error with its message, and two
 * that are disabled. Every box stands on its label's first line.
 */
@Composable
internal fun CheckboxScene() {
    ScreenshotFrame {
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            ToggleableState.entries.forEach { state ->
                PantrixTriStateCheckbox(state = state, onClick = {}, contentDescription = state.name)
            }
            PantrixCheckbox(checked = true, onCheckedChange = {}, error = true, contentDescription = "Error")
            PantrixCheckbox(checked = true, onCheckedChange = {}, enabled = false, contentDescription = "Disabled")
        }
        PantrixCheckbox(checked = false, onCheckedChange = {}, label = "Not checked")
        PantrixCheckbox(
            checked = true,
            onCheckedChange = {},
            label = "Checked",
            supportingText = "With a line of help under its label"
        )
        PantrixTriStateCheckbox(state = ToggleableState.Indeterminate, onClick = {}, label = "Some of the rows")
        PantrixCheckbox(
            checked = true,
            onCheckedChange = {},
            label = "A label long enough to run on to a second line of the frame it is in"
        )
        PantrixCheckbox(
            checked = false,
            onCheckedChange = {},
            label = "I accept the terms",
            supportingText = "Accept the terms to go on",
            error = true
        )
        PantrixCheckbox(checked = false, onCheckedChange = {}, enabled = false, label = "Disabled")
        PantrixCheckbox(
            checked = true,
            onCheckedChange = {},
            enabled = false,
            label = "Disabled and checked",
            supportingText = "Its help is disabled with it"
        )
    }
}

/**
 * Radio buttons on their own: a row of rings without labels, one in each state, then with labels, with help under a
 * label, with a label that runs to a second line, in error and disabled.
 */
@Composable
internal fun RadioButtonScene() {
    ScreenshotFrame {
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixRadioButton(selected = false, onClick = {}, contentDescription = "Not selected")
            PantrixRadioButton(selected = true, onClick = {}, contentDescription = "Selected")
            PantrixRadioButton(selected = true, onClick = {}, error = true, contentDescription = "Error")
            PantrixRadioButton(selected = false, onClick = {}, enabled = false, contentDescription = "Disabled")
            PantrixRadioButton(selected = true, onClick = {}, enabled = false, contentDescription = "Disabled, on")
        }
        PantrixRadioButton(selected = false, onClick = {}, label = "Not selected")
        PantrixRadioButton(
            selected = true,
            onClick = {},
            label = "Selected",
            supportingText = "With a line of help under its label"
        )
        PantrixRadioButton(
            selected = true,
            onClick = {},
            label = "A label long enough to run on to a second line of the frame it is in"
        )
        PantrixRadioButton(
            selected = false,
            onClick = {},
            label = "Pay by card",
            supportingText = "Choose how to pay",
            error = true
        )
        PantrixRadioButton(selected = false, onClick = {}, enabled = false, label = "Disabled")
        PantrixRadioButton(
            selected = true,
            onClick = {},
            enabled = false,
            label = "Disabled and selected",
            supportingText = "Its help is disabled with it"
        )
    }
}

/**
 * Radio groups: one under a label with help under its options and one option disabled, one laid out side by side
 * that runs on to a second line, one in error with nothing chosen, and one that is disabled.
 */
@Composable
internal fun RadioGroupScene() {
    ScreenshotFrame {
        PantrixRadioGroup(
            options = RADIO_DELIVERIES,
            selected = "standard",
            onSelect = {},
            label = "Delivery",
            supportingText = "You can change it until the order ships"
        )
        PantrixRadioGroup(
            options = RADIO_SIZES,
            selected = "m",
            onSelect = {},
            orientation = Orientation.Horizontal,
            label = "Size"
        )
        PantrixRadioGroup(
            options = RADIO_PAYMENTS,
            selected = null,
            onSelect = {},
            label = "Payment",
            supportingText = "Choose how to pay",
            error = true
        )
        PantrixRadioGroup(
            options = RADIO_PAYMENTS,
            selected = "card",
            onSelect = {},
            orientation = Orientation.Horizontal,
            enabled = false,
            label = "Disabled",
            supportingText = "Its label and its help are disabled with it"
        )
    }
}

/**
 * Switches: a row of tracks without labels, off, on and disabled at each end, then with labels, with help under a
 * label, with a label that runs to a second line, in error and disabled.
 */
@Composable
internal fun SwitchButtonScene() {
    ScreenshotFrame {
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixSwitchButton(checked = false, onCheckedChange = {}, contentDescription = "Off")
            PantrixSwitchButton(checked = true, onCheckedChange = {}, contentDescription = "On")
            PantrixSwitchButton(checked = false, onCheckedChange = {}, enabled = false, contentDescription = "Dimmed")
            PantrixSwitchButton(checked = true, onCheckedChange = {}, enabled = false, contentDescription = "Dim, on")
        }
        PantrixSwitchButton(checked = false, onCheckedChange = {}, label = "Off")
        PantrixSwitchButton(
            checked = true,
            onCheckedChange = {},
            label = "On",
            supportingText = "With a line of help under its label"
        )
        PantrixSwitchButton(
            checked = true,
            onCheckedChange = {},
            label = "A label long enough to run on to a second line of the frame it is in"
        )
        PantrixSwitchButton(
            checked = false,
            onCheckedChange = {},
            label = "Two-step sign-in",
            supportingText = "Your organisation needs it on",
            error = true
        )
        PantrixSwitchButton(checked = false, onCheckedChange = {}, enabled = false, label = "Disabled")
        PantrixSwitchButton(
            checked = true,
            onCheckedChange = {},
            enabled = false,
            label = "Disabled and on",
            supportingText = "Its help is disabled with it"
        )
    }
}

/** A gradient with no size of its own: the avatar makes it as large as itself, and cuts it to its shape. */
@Composable
private fun AvatarGradient() {
    val colors = PantrixTheme.colors
    val gradient = remember(colors) {
        BrushPainter(Brush.linearGradient(listOf(colors.primary.color, colors.danger.color)))
    }
    PantrixImage(painter = gradient, contentScale = ContentScale.Crop)
}

/** A bitmap of 8 pixels a side, scaled up to the avatar without smoothing. */
@Composable
private fun AvatarCheckerboard() {
    val colors = PantrixTheme.colors
    PantrixImage(
        bitmap = rememberCheckerboard(dark = colors.textPrimary, light = colors.divider),
        contentScale = ContentScale.Crop,
        filterQuality = FilterQuality.None
    )
}

/** An 8 by 8 checkerboard, drawn into a bitmap. */
@Composable
private fun rememberCheckerboard(
    dark: Color,
    light: Color
): ImageBitmap = remember(dark, light) {
    ImageBitmap(CHECKER_CELLS, CHECKER_CELLS).also { bitmap ->
        val canvas = Canvas(bitmap)
        val darkPaint = Paint().apply { color = dark }
        val lightPaint = Paint().apply { color = light }
        for (x in 0 until CHECKER_CELLS) {
            for (y in 0 until CHECKER_CELLS) {
                val cell = Rect(x.toFloat(), y.toFloat(), x + 1f, y + 1f)
                canvas.drawRect(cell, if ((x + y) % 2 == 0) darkPaint else lightPaint)
            }
        }
    }
}

/**
 * Text fields on the page: empty under its label with a placeholder, filled with an icon and a clear button, in error,
 * of several lines with a count, a search field named by its description and as wide as its style makes it, disabled,
 * read-only, and one that holds its text as a `String` and shows it as a password's dots.
 */
@Composable
internal fun TextFieldScene() {
    PageFrame {
        PantrixTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Email",
            placeholder = "name@example.com"
        )
        PantrixTextField(
            state = rememberTextFieldState("Ada Lovelace"),
            modifier = Modifier.fillMaxWidth(),
            label = "Name",
            supportingText = "As it is on your card",
            leadingIcon = { TextFieldIcon(PantrixIcons.Person) },
            showClearButton = true
        )
        PantrixTextField(
            state = rememberTextFieldState("ada@"),
            modifier = Modifier.fillMaxWidth(),
            label = "Email",
            supportingText = "Enter a valid email",
            error = true
        )
        PantrixTextField(
            state = rememberTextFieldState(TEXT_FIELD_NOTE),
            modifier = Modifier.fillMaxWidth(),
            label = "About you",
            supportingText = "Shown on your profile",
            maxLength = TEXT_FIELD_NOTE_LIMIT,
            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3)
        )
        PantrixTextField(
            state = rememberTextFieldState(),
            placeholder = "Search orders",
            leadingIcon = { TextFieldIcon(PantrixIcons.Search) },
            contentDescription = "Search orders"
        )
        TextFieldsThatAreNotTypedInto()
        PantrixTextField(
            value = "correct horse",
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Password",
            supportingText = "Held as a String, shown as dots",
            visualTransformation = PasswordVisualTransformation()
        )
    }
}

/** A disabled text field and a read-only one, for [TextFieldScene]. */
@Composable
private fun TextFieldsThatAreNotTypedInto() {
    PantrixTextField(
        state = rememberTextFieldState("Pantrix Ltd"),
        modifier = Modifier.fillMaxWidth(),
        enabled = false,
        label = "Disabled",
        supportingText = "Its label and its help are disabled with it"
    )
    PantrixTextField(
        state = rememberTextFieldState("ORD-2026-0914"),
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        label = "Read-only"
    )
}

/**
 * Filled text fields on the page, none of them with the focus: empty with its label at rest in the text's place,
 * holding a text under its label, in error with a text and without one, disabled, with an icon and a clear button,
 * and with no label; then a box of several lines at rest, and one whose text runs past its lines and shows the bar.
 */
@Composable
internal fun FilledTextFieldScene() {
    PageFrame {
        PantrixFilledTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Label"
        )
        PantrixFilledTextField(
            state = rememberTextFieldState("Input text"),
            modifier = Modifier.fillMaxWidth(),
            label = "Label"
        )
        PantrixFilledTextField(
            state = rememberTextFieldState("ada@"),
            modifier = Modifier.fillMaxWidth(),
            label = "Email",
            supportingText = "Enter a valid email",
            error = true
        )
        PantrixFilledTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Label",
            error = true
        )
        PantrixFilledTextField(
            state = rememberTextFieldState("Input text"),
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = "Disabled"
        )
        FilledTextFieldsWithSlotsAndLines()
    }
}

/** The filled text fields with an icon, with no label and of several lines, for [FilledTextFieldScene]. */
@Composable
private fun FilledTextFieldsWithSlotsAndLines() {
    PantrixFilledTextField(
        state = rememberTextFieldState("Ada Lovelace"),
        modifier = Modifier.fillMaxWidth(),
        label = "Name",
        leadingIcon = { FilledTextFieldIcon(PantrixIcons.Person) },
        showClearButton = true
    )
    PantrixFilledTextField(
        state = rememberTextFieldState(),
        placeholder = "Search orders",
        leadingIcon = { FilledTextFieldIcon(PantrixIcons.Search) },
        contentDescription = "Search orders"
    )
    PantrixFilledTextField(
        state = rememberTextFieldState(),
        modifier = Modifier.fillMaxWidth(),
        label = "Label",
        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3)
    )
    PantrixFilledTextField(
        state = rememberTextFieldState(FILLED_TEXT_FIELD_NOTE),
        modifier = Modifier.fillMaxWidth(),
        label = "About you",
        supportingText = "Shown on your profile",
        maxLength = FILLED_TEXT_FIELD_NOTE_LIMIT,
        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3)
    )
}

/**
 * Secure text fields on the page, each with the button that shows its text unless it says otherwise: empty under its
 * label with a placeholder, holding a password as dots, in error, with a clear button and an icon of the caller's
 * beside the button, a PIN that has no button and counts its digits, disabled, read-only, and one whose caller shows
 * the text itself.
 */
@Composable
internal fun SecureTextFieldScene() {
    PageFrame {
        PantrixSecureTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Password",
            placeholder = "At least 8 characters"
        )
        PantrixSecureTextField(
            state = rememberTextFieldState(SECURE_PASSWORD),
            modifier = Modifier.fillMaxWidth(),
            label = "Password",
            supportingText = "Drawn as dots, kept as typed"
        )
        PantrixSecureTextField(
            state = rememberTextFieldState("horse"),
            modifier = Modifier.fillMaxWidth(),
            label = "Password",
            supportingText = "Use at least 8 characters",
            error = true
        )
        PantrixSecureTextField(
            state = rememberTextFieldState("123"),
            modifier = Modifier.fillMaxWidth(),
            label = "Security code",
            trailingIcon = { TextFieldIcon(PantrixIcons.Info) },
            showClearButton = true
        )
        PantrixSecureTextField(
            state = rememberTextFieldState("1234"),
            modifier = Modifier.fillMaxWidth(),
            label = "PIN",
            showRevealButton = false,
            maxLength = SECURE_PIN_LENGTH,
            textObfuscationMode = TextObfuscationMode.Hidden
        )
        SecureTextFieldsThatAreNotTypedInto()
        PantrixSecureTextField(
            state = rememberTextFieldState(SECURE_PASSWORD),
            modifier = Modifier.fillMaxWidth(),
            label = "Shown by its caller",
            showRevealButton = false,
            textObfuscationMode = TextObfuscationMode.Visible
        )
    }
}

/** A disabled secure text field, which has no button, and a read-only one, which has, for [SecureTextFieldScene]. */
@Composable
private fun SecureTextFieldsThatAreNotTypedInto() {
    PantrixSecureTextField(
        state = rememberTextFieldState(SECURE_PASSWORD),
        modifier = Modifier.fillMaxWidth(),
        enabled = false,
        label = "Disabled",
        supportingText = "It has no button to show its text"
    )
    PantrixSecureTextField(
        state = rememberTextFieldState(SECURE_PASSWORD),
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        label = "Read-only"
    )
}

/**
 * Filled secure text fields on the page, none of them with the focus: empty with its label at rest in the text's
 * place, holding a password as dots under its label, in error, with a clear button and an icon of the caller's beside
 * the button that shows the text, a PIN that has no button and counts its digits, and disabled.
 */
@Composable
internal fun FilledSecureTextFieldScene() {
    PageFrame {
        PantrixFilledSecureTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Password"
        )
        PantrixFilledSecureTextField(
            state = rememberTextFieldState(SECURE_PASSWORD),
            modifier = Modifier.fillMaxWidth(),
            label = "Password",
            supportingText = "Drawn as dots, kept as typed"
        )
        PantrixFilledSecureTextField(
            state = rememberTextFieldState("horse"),
            modifier = Modifier.fillMaxWidth(),
            label = "Password",
            supportingText = "Use at least 8 characters",
            error = true
        )
        PantrixFilledSecureTextField(
            state = rememberTextFieldState("123"),
            modifier = Modifier.fillMaxWidth(),
            label = "Security code",
            trailingIcon = { FilledTextFieldIcon(PantrixIcons.Info) },
            showClearButton = true
        )
        PantrixFilledSecureTextField(
            state = rememberTextFieldState("1234"),
            modifier = Modifier.fillMaxWidth(),
            label = "PIN",
            showRevealButton = false,
            maxLength = SECURE_PIN_LENGTH,
            textObfuscationMode = TextObfuscationMode.Hidden
        )
        PantrixFilledSecureTextField(
            state = rememberTextFieldState(SECURE_PASSWORD),
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = "Disabled"
        )
    }
}

/**
 * Text fields that shrink their text, on the page and as wide as it: an amount at its size, the same box around an
 * amount too long for it, which is drawn smaller, a number too long for the smallest size, which scrolls, a
 * placeholder too long for the box, drawn smaller as a text would be, a number in the body's style between a slot
 * and a clear button, an amount in error, and one that is disabled.
 */
@Composable
internal fun AutoResizeTextFieldScene() {
    val large = PantrixTheme.typography.headline
    PageFrame {
        PantrixAutoResizeTextField(
            state = rememberTextFieldState(FIT_AMOUNT),
            modifier = Modifier.fillMaxWidth(),
            label = "Amount",
            trailingIcon = { PantrixText(text = FIT_CURRENCY) },
            textStyle = large
        )
        PantrixAutoResizeTextField(
            state = rememberTextFieldState(FIT_LONG_AMOUNT),
            modifier = Modifier.fillMaxWidth(),
            label = "Amount",
            supportingText = "The same box, and a text drawn smaller",
            trailingIcon = { PantrixText(text = FIT_CURRENCY) },
            textStyle = large
        )
        PantrixAutoResizeTextField(
            state = rememberTextFieldState(FIT_LONGEST),
            modifier = Modifier.fillMaxWidth(),
            label = "At its smallest",
            supportingText = "It scrolls from here",
            textStyle = large
        )
        PantrixAutoResizeTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Reference",
            placeholder = "The code on your receipt",
            textStyle = large
        )
        PantrixAutoResizeTextField(
            state = rememberTextFieldState(FIT_IBAN),
            modifier = Modifier.fillMaxWidth(),
            label = "IBAN",
            leadingIcon = { TextFieldIcon(PantrixIcons.Info) },
            showClearButton = true,
            maxLength = FIT_IBAN.length
        )
        AutoResizeTextFieldsThatAreNotTypedInto()
    }
}

/** A text field that shrinks its text in error, and a disabled one, for [AutoResizeTextFieldScene]. */
@Composable
private fun AutoResizeTextFieldsThatAreNotTypedInto() {
    val large = PantrixTheme.typography.headline
    PantrixAutoResizeTextField(
        state = rememberTextFieldState(FIT_LONG_AMOUNT),
        modifier = Modifier.fillMaxWidth(),
        label = "Amount",
        supportingText = "More than the account holds",
        error = true,
        textStyle = large
    )
    PantrixAutoResizeTextField(
        state = rememberTextFieldState(FIT_LONG_AMOUNT),
        modifier = Modifier.fillMaxWidth(),
        enabled = false,
        label = "Disabled",
        textStyle = large
    )
}

/**
 * Filled text fields that shrink their text, on the page, none of them with the focus: empty, its label at rest in
 * the middle of a box that a large style makes taller, an amount at its size under its label, the same box around an
 * amount too long for it, a number too long for the smallest size, a number in the field's own style between a slot
 * and a clear button, an amount in error, and one that is disabled.
 */
@Composable
internal fun FilledAutoResizeTextFieldScene() {
    val large = PantrixTheme.typography.headline
    PageFrame {
        PantrixFilledAutoResizeTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Amount",
            textStyle = large
        )
        PantrixFilledAutoResizeTextField(
            state = rememberTextFieldState(FIT_AMOUNT),
            modifier = Modifier.fillMaxWidth(),
            label = "Amount",
            trailingIcon = { PantrixText(text = FIT_CURRENCY) },
            textStyle = large
        )
        PantrixFilledAutoResizeTextField(
            state = rememberTextFieldState(FIT_LONG_AMOUNT),
            modifier = Modifier.fillMaxWidth(),
            label = "Amount",
            supportingText = "The same box, and a text drawn smaller",
            trailingIcon = { PantrixText(text = FIT_CURRENCY) },
            textStyle = large
        )
        PantrixFilledAutoResizeTextField(
            state = rememberTextFieldState(FIT_LONGEST),
            modifier = Modifier.fillMaxWidth(),
            label = "At its smallest",
            supportingText = "It scrolls from here",
            textStyle = large
        )
        PantrixFilledAutoResizeTextField(
            state = rememberTextFieldState(FIT_IBAN),
            modifier = Modifier.fillMaxWidth(),
            label = "IBAN",
            leadingIcon = { FilledTextFieldIcon(PantrixIcons.Info) },
            showClearButton = true,
            maxLength = FIT_IBAN.length
        )
        FilledAutoResizeTextFieldsThatAreNotTypedInto()
    }
}

/** A filled text field that shrinks its text in error, and a disabled one, for [FilledAutoResizeTextFieldScene]. */
@Composable
private fun FilledAutoResizeTextFieldsThatAreNotTypedInto() {
    val large = PantrixTheme.typography.headline
    PantrixFilledAutoResizeTextField(
        state = rememberTextFieldState(FIT_LONG_AMOUNT),
        modifier = Modifier.fillMaxWidth(),
        label = "Amount",
        supportingText = "More than the account holds",
        error = true,
        textStyle = large
    )
    PantrixFilledAutoResizeTextField(
        state = rememberTextFieldState(FIT_LONG_AMOUNT),
        modifier = Modifier.fillMaxWidth(),
        enabled = false,
        label = "Disabled",
        textStyle = large
    )
}

/**
 * Text fields that shrink a text of several lines, on the page and as wide as it: a note at its size in a box that
 * grew to hold its two lines, the same style around a note too long for the box's three lines, which is set smaller
 * with its lines as much closer, a placeholder too long for a box of three lines, set as a text would be, and a note
 * too long for the smallest size, which scrolls.
 */
@Composable
internal fun AutoResizeTextFieldLinesScene() {
    val title = PantrixTheme.typography.title
    PageFrame {
        PantrixAutoResizeTextField(
            state = rememberTextFieldState(FIT_NOTE),
            modifier = Modifier.fillMaxWidth(),
            label = "Note",
            supportingText = "At its size, on the lines it takes",
            textStyle = title,
            lineLimits = FIT_UP_TO_THREE_LINES
        )
        PantrixAutoResizeTextField(
            state = rememberTextFieldState(FILLED_TEXT_FIELD_NOTE),
            modifier = Modifier.fillMaxWidth(),
            label = "Note",
            supportingText = "As tall as three lines, and a text set smaller",
            textStyle = title,
            lineLimits = FIT_UP_TO_THREE_LINES
        )
        PantrixAutoResizeTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Message",
            placeholder = FILLED_TEXT_FIELD_NOTE,
            textStyle = title,
            lineLimits = FIT_THREE_LINES
        )
        PantrixAutoResizeTextField(
            state = rememberTextFieldState(FILLED_TEXT_FIELD_NOTE),
            modifier = Modifier.fillMaxWidth(),
            label = "At its smallest",
            supportingText = "It scrolls from here",
            lineLimits = FIT_TWO_LINES
        )
    }
}

/**
 * Filled text fields that shrink a text of several lines, on the page, none of them with the focus: a note at its
 * size under its label, in a box that grew to hold its two lines, the same style around a note too long for the
 * box's three lines, which is set smaller, a placeholder too long for a box of three lines with no label, and a note
 * too long for the smallest size, which scrolls and shows how far.
 */
@Composable
internal fun FilledAutoResizeTextFieldLinesScene() {
    val title = PantrixTheme.typography.title
    PageFrame {
        PantrixFilledAutoResizeTextField(
            state = rememberTextFieldState(FIT_NOTE),
            modifier = Modifier.fillMaxWidth(),
            label = "Note",
            supportingText = "At its size, on the lines it takes",
            textStyle = title,
            lineLimits = FIT_UP_TO_THREE_LINES
        )
        PantrixFilledAutoResizeTextField(
            state = rememberTextFieldState(FILLED_TEXT_FIELD_NOTE),
            modifier = Modifier.fillMaxWidth(),
            label = "Note",
            supportingText = "As tall as three lines, and a text set smaller",
            textStyle = title,
            lineLimits = FIT_UP_TO_THREE_LINES
        )
        PantrixFilledAutoResizeTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            placeholder = FILLED_TEXT_FIELD_NOTE,
            textStyle = title,
            lineLimits = FIT_THREE_LINES
        )
        PantrixFilledAutoResizeTextField(
            state = rememberTextFieldState(FILLED_TEXT_FIELD_NOTE),
            modifier = Modifier.fillMaxWidth(),
            label = "At its smallest",
            supportingText = "It scrolls from here, and shows how far",
            lineLimits = FIT_TWO_LINES
        )
    }
}

/**
 * Text areas on the page, none of them with the focus: empty under its label at its three least lines, holding a
 * comment with its count, an icon and a clear button at the first line, past its soft limit with the count in words,
 * one whose text runs past its most lines and shows the bar, disabled, and read-only.
 */
@Composable
internal fun TextAreaScene() {
    PageFrame {
        PantrixTextArea(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Comment",
            placeholder = "What did you think of it?"
        )
        PantrixTextArea(
            state = rememberTextFieldState(TEXT_AREA_COMMENT),
            modifier = Modifier.fillMaxWidth(),
            label = "Comment",
            supportingText = "Seen by the whole team",
            leadingIcon = { TextFieldIcon(PantrixIcons.Person) },
            showClearButton = true,
            maxLength = TEXT_AREA_LIMIT
        )
        PantrixTextArea(
            state = rememberTextFieldState(TEXT_AREA_TOO_LONG),
            modifier = Modifier.fillMaxWidth(),
            label = "Summary",
            minLines = 2,
            maxLength = TEXT_AREA_SHORT_LIMIT
        )
        PantrixTextArea(
            state = rememberTextFieldState(TEXT_AREA_LINES),
            modifier = Modifier.fillMaxWidth(),
            label = "Notes",
            maxLines = 3
        )
        TextAreasThatAreNotTypedInto()
    }
}

/** A disabled text area and a read-only one, for [TextAreaScene]. */
@Composable
private fun TextAreasThatAreNotTypedInto() {
    PantrixTextArea(
        state = rememberTextFieldState(TEXT_AREA_KEPT),
        modifier = Modifier.fillMaxWidth(),
        enabled = false,
        label = "Disabled",
        minLines = 2
    )
    PantrixTextArea(
        state = rememberTextFieldState(TEXT_AREA_KEPT),
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        label = "Read-only",
        minLines = 2
    )
}

/**
 * Filled text areas on the page, none of them with the focus: empty with its label at rest in the first line's place,
 * holding a comment under its label with its count, an icon and a clear button at the first line, past its soft limit
 * with the count in words, one whose text runs past its most lines and shows the bar, disabled, and read-only.
 */
@Composable
internal fun FilledTextAreaScene() {
    PageFrame {
        PantrixFilledTextArea(state = rememberTextFieldState(), modifier = Modifier.fillMaxWidth(), label = "Comment")
        PantrixFilledTextArea(
            state = rememberTextFieldState(TEXT_AREA_COMMENT),
            modifier = Modifier.fillMaxWidth(),
            label = "Comment",
            supportingText = "Seen by the whole team",
            leadingIcon = { FilledTextFieldIcon(PantrixIcons.Person) },
            showClearButton = true,
            maxLength = TEXT_AREA_LIMIT
        )
        PantrixFilledTextArea(
            state = rememberTextFieldState(TEXT_AREA_TOO_LONG),
            modifier = Modifier.fillMaxWidth(),
            label = "Summary",
            minLines = 2,
            maxLength = TEXT_AREA_SHORT_LIMIT
        )
        PantrixFilledTextArea(
            state = rememberTextFieldState(TEXT_AREA_LINES),
            modifier = Modifier.fillMaxWidth(),
            label = "Notes",
            maxLines = 3
        )
        FilledTextAreasThatAreNotTypedInto()
    }
}

/** A disabled filled text area and a read-only one, for [FilledTextAreaScene]. */
@Composable
private fun FilledTextAreasThatAreNotTypedInto() {
    PantrixFilledTextArea(
        state = rememberTextFieldState(TEXT_AREA_KEPT),
        modifier = Modifier.fillMaxWidth(),
        enabled = false,
        label = "Disabled",
        minLines = 2
    )
    PantrixFilledTextArea(
        state = rememberTextFieldState(TEXT_AREA_KEPT),
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        label = "Read-only",
        minLines = 2
    )
}

/** An icon at the size a filled text field's slot is made for. */
@Composable
private fun FilledTextFieldIcon(icon: ImageVector) {
    PantrixIcon(
        imageVector = icon,
        contentDescription = null,
        size = PantrixTheme.style(FilledTextFieldStyle).iconSize
    )
}

/** An icon at the size a text field's slot is made for. */
@Composable
private fun TextFieldIcon(icon: ImageVector) {
    PantrixIcon(imageVector = icon, contentDescription = null, size = PantrixTheme.style(TextFieldStyle).iconSize)
}

/** How wide a scene's frame is: a phone's screen. */
internal val FRAME_WIDTH = 360.dp

private val IMAGE_SIZE = 48.dp

private val SKELETON_BLOCK_HEIGHT = 96.dp

private const val ICONS_PER_ROW = 8

private const val CHECKER_CELLS = 8

private val ICONS = listOf(
    PantrixIcons.Check,
    PantrixIcons.Close,
    PantrixIcons.Plus,
    PantrixIcons.Minus,
    PantrixIcons.Menu,
    PantrixIcons.MoreHorizontal,
    PantrixIcons.Search,
    PantrixIcons.Refresh,
    PantrixIcons.ChevronDown,
    PantrixIcons.ChevronBack,
    PantrixIcons.ChevronForward,
    PantrixIcons.FirstPage,
    PantrixIcons.LastPage,
    PantrixIcons.ArrowBack,
    PantrixIcons.ArrowForward,
    PantrixIcons.ZoomIn,
    PantrixIcons.ZoomOut,
    PantrixIcons.Calendar,
    PantrixIcons.Clock,
    PantrixIcons.Info,
    PantrixIcons.Success,
    PantrixIcons.Warning,
    PantrixIcons.Error,
    PantrixIcons.Inbox,
    PantrixIcons.Star,
    PantrixIcons.Folder,
    PantrixIcons.Person,
    PantrixIcons.Eye,
    PantrixIcons.EyeOff,
    PantrixIcons.Pause,
    PantrixIcons.Play,
    PantrixIcons.Copy,
    PantrixIcons.Download,
    PantrixIcons.Upload,
    PantrixIcons.File,
    PantrixIcons.Image,
    PantrixIcons.ExternalLink,
    PantrixIcons.FitScreen,
    PantrixIcons.ChevronUp,
    PantrixIcons.Code,
    PantrixIcons.Settings,
    PantrixIcons.Sun,
    PantrixIcons.Moon,
    PantrixIcons.Clipboard,
    PantrixIcons.History,
    PantrixIcons.Delete,
    PantrixIcons.Share
)

/** A pair of initials for each tone, with the marks Turkish writes above and under its letters among them. */
private val AVATAR_INITIALS = listOf("AL", "GH", "KJ", "MR", "ŞÖ", "WY")

/** A comment's avatar, a dense row's, a row's, a card's, and a profile's. */
private val AVATAR_SIZES = listOf(24.dp, 32.dp, 40.dp, 56.dp, 72.dp)

/** A count of one digit, one of two, one of two wide digits, and the most a badge writes out. */
private const val BADGE_COUNT = 3

private const val BADGE_ONE_DIGIT = 7

private const val BADGE_TWO_DIGITS = 12

private const val BADGE_WIDE_DIGITS = 88

private const val BADGE_MOST = 99

/** Counts from nothing to one past the most, and a count well past it. */
private val BADGE_COUNTS =
    listOf(0, 1, BADGE_ONE_DIGIT, BADGE_TWO_DIGITS, BADGE_WIDE_DIGITS, BADGE_MOST, BADGE_MOST + 1)

private const val BADGE_MANY = 1200

private const val BADGE_LOW_MOST = 9

private const val BADGE_HIGH_MOST = 999

/** A badge half as large again as Android's, and a dot twice as large: what a status on an avatar takes. */
private val BADGE_LARGE = BadgeStyle(dotSize = 12.dp, height = 24.dp, minWidth = 24.dp, horizontalPadding = 6.dp)

private val SEGMENT_SORTS = listOf(
    SegmentOption("newest", "Newest"),
    SegmentOption("cheapest", "Cheapest"),
    SegmentOption("nearest", "Nearest")
)

private val SEGMENT_VIEWS = listOf(
    SegmentOption("list", "List", icon = PantrixIcons.Menu),
    SegmentOption("search", "Search", icon = PantrixIcons.Search)
)

private val SEGMENT_SPANS = listOf("Day", "Week", "Month", "Year").map { span -> SegmentOption(span.lowercase(), span) }

private val SEGMENT_ONE_CLOSED = SEGMENT_SORTS.map { option ->
    if (option.value == "nearest") SegmentOption(option.value, option.label, enabled = false) else option
}

/** Two labels, the first with an icon before it, and an icon alone. */
private val GROUP_CLIPBOARD = listOf(
    GroupButton(text = "Copy", onClick = {}, icon = PantrixIcons.Folder),
    GroupButton(text = "Paste", onClick = {}),
    GroupButton(icon = PantrixIcons.MoreHorizontal, contentDescription = "More", onClick = {})
)

/** What can be done to a record: one action is not open, and one deletes. */
private val GROUP_RECORD = listOf(
    GroupButton(text = "Rename", onClick = {}),
    GroupButton(text = "Archive", onClick = {}, enabled = false),
    GroupButton(text = "Delete", onClick = {}, variant = ButtonVariant.Destructive)
)

/** The two actions under a dialog. */
private val GROUP_FOOTER = listOf(
    GroupButton(text = "Cancel", onClick = {}),
    GroupButton(text = "Delete", onClick = {}, variant = ButtonVariant.Destructive)
)

/** A label that does not fit a chip as wide as the frame. */
private const val CHIP_LONG = "The reports of the third quarter, as they were sent to the board"

/** Ways to deliver an order, each with what it means under its label, and one that cannot be chosen. */
private val RADIO_DELIVERIES = listOf(
    RadioOption("standard", "Standard", supportingText = "Three to five working days"),
    RadioOption("express", "Express", supportingText = "The next working day"),
    RadioOption("pickup", "Pick up in store", supportingText = "Not in your city yet", enabled = false)
)

/** More sizes than the frame is wide, so that the group runs on to a second line. */
private val RADIO_SIZES = listOf("XS", "S", "M", "L", "XL", "XXL").map { size -> RadioOption(size.lowercase(), size) }

private val RADIO_PAYMENTS = listOf(RadioOption("card", "Card"), RadioOption("transfer", "Bank transfer"))

/** The text field scene's note, long enough to run on to a second line, and the limit its count runs to. */
private const val TEXT_FIELD_NOTE = "Mathematician, and the author of the first program written for a machine."
private const val TEXT_FIELD_NOTE_LIMIT = 120

/** The filled text field scene's note, which runs past the three lines of its box, and the limit its count runs to. */
private const val FILLED_TEXT_FIELD_NOTE =
    "Mathematician, and the author of the first program written for a machine: a way to compute the numbers of " +
        "Bernoulli on the engine that Charles Babbage designed and never finished building."
private const val FILLED_TEXT_FIELD_NOTE_LIMIT = 280

/**
 * The text areas' scenes: a comment and the limit its count runs to, a summary past its shorter limit by twelve, notes
 * that run past three lines, and what a disabled and a read-only area hold.
 */
private const val TEXT_AREA_COMMENT = "The new checkout reads well. Could the total stay in view while it scrolls?"
private const val TEXT_AREA_LIMIT = 500
private const val TEXT_AREA_TOO_LONG = "Ships in two days, and the box is recyclable."
private const val TEXT_AREA_SHORT_LIMIT = 33
private const val TEXT_AREA_LINES = "Call before noon\nLeave it with the porter\nThe lift is out on Fridays\nRing twice"
private const val TEXT_AREA_KEPT = "Approved by the finance team on 14 September."

/** The password the secure text fields' scenes hold, and how many digits their PIN may have. */
private const val SECURE_PASSWORD = "correct horse"
private const val SECURE_PIN_LENGTH = 6

/**
 * What the scenes of the text fields that shrink their text hold: an amount that fits a box in the headline style,
 * one too long for it, digits too many for the smallest size, the sign after an amount, and an IBAN.
 */
private const val FIT_AMOUNT = "1250"
private const val FIT_LONG_AMOUNT = "1250000000000000,00"
private const val FIT_LONGEST = "31415926535897932384626433832795028841971693993751058209749445923078"
private const val FIT_CURRENCY = "TL"
private const val FIT_IBAN = "TR330006100519786457841326"

/**
 * What the scenes of the fields that shrink a text of several lines hold: a note that takes two lines in the title
 * style, and the lines of their boxes. The long note is the filled text field scene's.
 */
private const val FIT_NOTE = "Leave it with the neighbour at number 12"
private val FIT_UP_TO_THREE_LINES = TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = 3)
private val FIT_THREE_LINES = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3)
private val FIT_TWO_LINES = TextFieldLineLimits.MultiLine(minHeightInLines = 2, maxHeightInLines = 2)

/**
 * What the scene of the text that shrinks holds: an amount that fits a line in the display style, one too long for
 * it, a line too long for the smallest size, a heading that takes more than two lines in the headline style, and the
 * height of the box its paragraph is fitted to.
 */
private const val AUTO_AMOUNT = "1.250,00 TL"

private const val AUTO_LONG_AMOUNT = "1.250.000.000.000,00 TL"

private const val AUTO_LINE = "A line too long for the smallest size ends in an ellipsis, as any text does"

private const val AUTO_HEADING = "The first program written for a machine that was never built"

private val AUTO_BOX_HEIGHT = 96.dp
