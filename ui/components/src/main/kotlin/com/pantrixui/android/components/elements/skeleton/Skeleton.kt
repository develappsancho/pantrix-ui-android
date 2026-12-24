package com.pantrixui.android.components.elements.skeleton

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * What [PantrixSkeleton] and [PantrixSkeletonText] are painted with, for a placeholder that does not take the theme's:
 * a colour that is set is used, and one that is left out stays the theme's role.
 *
 * ```
 * PantrixSkeletonText(lines = 3, colors = SkeletonColors(base = brand.container))
 * ```
 *
 * @property base The block's own colour, and all of it under reduced motion. The nearest [ProvideSkeletonColors]'s, or
 *   the theme's `disabledContent`.
 * @property highlight The lighter band that moves across the block. The nearest [ProvideSkeletonColors]'s, or the
 *   theme's `divider`.
 */
@Immutable
public data class SkeletonColors(
    public val base: Color = Color.Unspecified,
    public val highlight: Color = Color.Unspecified
)

/**
 * The colours every skeleton takes where it is given none of its own: those of the nearest [ProvideSkeletonColors],
 * and outside one none, which leaves the theme's roles.
 */
public val LocalSkeletonColors: ProvidableCompositionLocal<SkeletonColors> =
    staticCompositionLocalOf { SkeletonColors() }

/**
 * Gives every skeleton in [content] that sets no colours of its own [colors], the ones a component draws for itself
 * while it loads among them: a brand whose placeholders are lighter than the theme's disabled colour gives its own
 * once, around its screens, where it would otherwise give them to every call.
 *
 * ```
 * ProvideSkeletonColors(SkeletonColors(base = brand.placeholder, highlight = brand.placeholderShine)) {
 *     content()
 * }
 * ```
 *
 * @param colors the colours, the ones it sets over those around; what it leaves out stays as it was.
 * @param content what takes them.
 */
@Composable
public fun ProvideSkeletonColors(colors: SkeletonColors, content: @Composable () -> Unit) {
    val around = LocalSkeletonColors.current
    val merged = SkeletonColors(
        base = colors.base.takeOrElse { around.base },
        highlight = colors.highlight.takeOrElse { around.highlight }
    )
    CompositionLocalProvider(LocalSkeletonColors provides merged, content = content)
}

/**
 * These colours with those around and then the theme's roles where one is not set: what a skeleton is drawn in.
 */
@Composable
@ReadOnlyComposable
internal fun SkeletonColors?.orTheme(): SkeletonColors {
    val theme = PantrixTheme.colors
    val own = this ?: SkeletonColors()
    val around = LocalSkeletonColors.current
    return SkeletonColors(
        base = own.base.takeOrElse { around.base.takeOrElse { theme.disabledContent } },
        highlight = own.highlight.takeOrElse { around.highlight.takeOrElse { theme.divider } }
    )
}

/**
 * A placeholder for content still loading: a block in [shape] with a shimmer across it, which keeps still when the
 * system asks for reduced motion. Size it with [modifier]. [colors] are the block's own, where it does not take the
 * theme's. A screen reader hears [contentDescription], the theme's "loading" string by default; pass null where a
 * parent already announces it. [tagKey] is its automation key: the block is `Skeleton_<tagKey>`, and a test knows the
 * content has arrived when it is gone. Without one it has no tag.
 */
@PantrixComponent(
    name = "Skeleton",
    category = "elements",
    description = "A placeholder shaped like the content that is loading, with a shimmer that keeps still under " +
        "reduced motion.",
    keywords = ["placeholder", "shimmer", "loading placeholder", "ghost", "content loader"]
)
@PantrixExample(
    title = "Avatar placeholder",
    code = """PantrixSkeleton(modifier = Modifier.size(PantrixTheme.spacing.xxl), shape = PantrixTheme.shapes.full)"""
)
@PantrixExample(
    title = "A loading row, announced once",
    code = """
val loading = PantrixTheme.strings.loading
Row(Modifier.semantics(mergeDescendants = true) { contentDescription = loading }) {
    PantrixSkeleton(
        modifier = Modifier.size(PantrixTheme.spacing.xxl),
        shape = PantrixTheme.shapes.full,
        contentDescription = null
    )
    PantrixSkeletonText(lines = 2, modifier = Modifier.weight(1f), contentDescription = null)
}
"""
)
@PantrixExample(
    title = "On a surface in a colour of its own",
    code = """
val info = PantrixTheme.colors.info
PantrixSurface(color = info.container) {
    PantrixSkeletonText(
        lines = 2,
        colors = SkeletonColors(base = info.onContainer.copy(alpha = 0.3f), highlight = info.container)
    )
}
"""
)
@Composable
public fun PantrixSkeleton(
    modifier: Modifier = Modifier,
    shape: Shape = PantrixTheme.shapes.xs,
    colors: SkeletonColors? = null,
    contentDescription: String? = PantrixTheme.strings.loading,
    tagKey: String? = null
) {
    val own = colors.orTheme()
    val shimmer = if (PantrixTheme.motion.reduceMotion) null else rememberShimmer()
    val tag = if (tagKey != null) rememberPantrixTestTag(component = "Skeleton", tagKey = tagKey) else null

    Box(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("Skeleton", contentDescription)
            .clip(shape)
            // The shimmer's place is read here, where it is drawn: the block is drawn again for each frame of it and
            // composed once. Read in composition, it composed every block on screen sixty times a second.
            .drawBehind { drawRect(own.brushAt(shimmer?.value)) }
            .semantics {
                if (contentDescription != null) this.contentDescription = contentDescription
            }
    )
}

/** Where the lighter band is across a block, from 0 at its start to 1 at its end and back, for as long as it shows. */
@Composable
private fun rememberShimmer(): State<Float> {
    val transition = rememberInfiniteTransition(label = "PantrixSkeleton")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(SHIMMER_DURATION_MS),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PantrixSkeletonShimmer"
    )
}

/** What a block is filled with: its own colour with the band at [progress] across it, or its own colour alone. */
private fun SkeletonColors.brushAt(progress: Float?): Brush = if (progress == null) {
    Brush.horizontalGradient(listOf(base, base))
} else {
    Brush.horizontalGradient(
        colorStops = arrayOf(
            0f to base,
            progress.coerceIn(HIGHLIGHT_MARGIN, 1f - HIGHLIGHT_MARGIN) to highlight,
            1f to base
        )
    )
}

/**
 * A placeholder for a paragraph: [lines] skeleton lines [lineHeight] tall, the last one shorter, each in [colors]
 * where they are not the theme's. The column carries one [contentDescription] for all of them.
 *
 * @param lines how many lines the placeholder has, one or more.
 * @param modifier the column's modifier: its width, above all.
 * @param tagKey the column's automation key: it is `SkeletonText_<tagKey>`, and its lines have no tags of their own.
 *   Without one it has no tag.
 */
@PantrixComponent(
    name = "SkeletonText",
    category = "elements",
    description = "Placeholder lines for loading prose, the last one shorter so that it reads as text.",
    keywords = ["placeholder text", "loading lines", "shimmer text", "text placeholder"]
)
@PantrixExample(
    title = "Paragraph placeholder",
    code = """PantrixSkeletonText(lines = 3)"""
)
@PantrixExample(
    title = "Inside a larger placeholder that announces itself",
    code = """PantrixSkeletonText(lines = 2, lineHeight = PantrixTheme.spacing.sm, contentDescription = null)"""
)
@Composable
public fun PantrixSkeletonText(
    lines: Int,
    modifier: Modifier = Modifier,
    lineHeight: Dp = PantrixTheme.spacing.md,
    colors: SkeletonColors? = null,
    contentDescription: String? = PantrixTheme.strings.loading,
    tagKey: String? = null
) {
    require(lines > 0) { "lines must be positive, was $lines" }
    val tag = if (tagKey != null) rememberPantrixTestTag(component = "SkeletonText", tagKey = tagKey) else null
    Column(
        modifier = modifier.pantrixTestTag(tag).checkName("SkeletonText", contentDescription).semantics {
            if (contentDescription != null) this.contentDescription = contentDescription
        },
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        repeat(lines) { index ->
            val isLast = index == lines - 1
            PantrixSkeleton(
                modifier = Modifier
                    .fillMaxWidth(if (isLast) LAST_LINE_FRACTION else 1f)
                    .height(lineHeight),
                colors = colors,
                contentDescription = null
            )
        }
    }
}

private const val SHIMMER_DURATION_MS = 900
private const val HIGHLIGHT_MARGIN = 0.1f
private const val LAST_LINE_FRACTION = 0.6f
