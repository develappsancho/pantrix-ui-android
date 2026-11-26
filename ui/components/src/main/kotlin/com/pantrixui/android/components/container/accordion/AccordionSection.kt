package com.pantrixui.android.components.container.accordion

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

/** How the sections of a [PantrixAccordion] are told apart. */
public enum class AccordionVariant {
    /** A line between one section and the next, and nothing around the set: for a page's own column. */
    Plain,

    /** One edge around the whole set, with a line between the sections inside it. */
    Bordered,

    /** Each section a card of its own, with a gap between one and the next. */
    Separated
}

/**
 * One section of a [PantrixAccordion]: its header, and what the header opens.
 *
 * ```
 * AccordionSection(key = "delivery", title = stringResource(R.string.when_will_it_arrive)) {
 *     PantrixText(stringResource(R.string.delivery_answer))
 * }
 * ```
 *
 * @property key What the accordion's `expanded` holds for this section. It is the same in every language, so a
 *   translated screen opens the same section, and no two sections of an accordion have one key.
 * @property title The header's text, and the section's name for a screen reader.
 * @property subtitle A second line under the title, or null for none.
 * @property icon Drawn before the title, in the title's colour, or null for none. A screen reader passes over it.
 * @property enabled Whether the header can be pressed. One that cannot is written in the disabled text's colour, and
 *   its section stays open or closed as the accordion's `expanded` has it.
 * @property trailing What stands between the title and the chevron, or null for nothing: a count, a badge. It is a
 *   part of the header's button and is read with it: a control of its own does not belong there.
 * @property tagKey The section's automation key, the same in every language, where it is to be another than [key]:
 *   the header is `Header_<tagKey>` and what it opens `Content_<tagKey>`, inside the tag of an accordion that has a
 *   key, as `Accordion_faq.Header_delivery`.
 * @property content What the section shows while it is open, one thing under another with the theme's small spacing
 *   between them, as in a card. A closed section composes none of it.
 */
@Immutable
public class AccordionSection(
    public val key: String,
    public val title: String,
    public val subtitle: String? = null,
    public val icon: ImageVector? = null,
    public val enabled: Boolean = true,
    public val trailing: (@Composable () -> Unit)? = null,
    public val tagKey: String? = null,
    public val content: @Composable ColumnScope.() -> Unit
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is AccordionSection &&
            key == other.key && title == other.title && subtitle == other.subtitle && icon == other.icon &&
            enabled == other.enabled && trailing == other.trailing && tagKey == other.tagKey &&
            content == other.content
    }

    override fun hashCode(): Int =
        arrayOf(key, title, subtitle, icon, enabled, trailing, tagKey, content).contentHashCode()

    override fun toString(): String = "AccordionSection(key=$key, title=$title, subtitle=$subtitle, " +
        "enabled=$enabled, tagKey=$tagKey)"
}

/** Refuses sections that share a key: the accordion's `expanded` could not say which of the two is open. */
internal fun requireOneKeyEach(sections: List<AccordionSection>) {
    val twice = sections.groupingBy { it.key }.eachCount().filterValues { it > 1 }.keys
    require(twice.isEmpty()) { "No two sections of an accordion have one key: $twice" }
}
