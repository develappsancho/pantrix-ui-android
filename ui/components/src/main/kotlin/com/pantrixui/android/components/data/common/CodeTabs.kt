package com.pantrixui.android.components.data.common

import android.content.ClipData
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import com.pantrixui.android.components.elements.text.SelectableIf

/** How many spaces a tab of code is as wide as, and a step of indent that is a tab takes out of a line of spaces. */
internal const val TAB_SPACES = 4

/**
 * How a tab of code is laid out, so that it is as wide as [TAB_SPACES] of the type's spaces.
 *
 * Android lays a tab out at stops of twenty pixels, whatever the screen, and adds no spacing to one. A space of
 * another kind, one to one, is drawn in its place and given the room it lacks as spacing: the text is as long as it
 * was, and every place in it, the caret's, a selection's, a mark's, is where the layout puts it. What is copied is the
 * tab again ([CopiesTabs]).
 *
 * @property spacing How much wider than it is drawn what stands in a tab's place is laid out: nothing where it is that
 *   wide already.
 * @property drawnAs What is drawn in a tab's place, or null for the tab.
 */
@Immutable
internal data class TabRoom(
    val spacing: TextUnit,
    val drawnAs: Char? = null
) {
    /** Tabs as Android draws them. */
    companion object {
        val Own = TabRoom(TextUnit.Unspecified)
    }
}

/** The room of a tab of code written in [type]. */
@Composable
internal fun rememberTabRoom(type: TextStyle): TabRoom {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(type, density, measurer) {
        // Where the text ends, not the width of its layout, which is rounded up to a whole pixel.
        val spaces = measurer.measure(" ".repeat(TAB_SPACES), type).getHorizontalPosition(TAB_SPACES, true)
        val drawn = measurer.measure("$TAB_AS_DRAWN", type).getHorizontalPosition(1, true)
        val missing = spaces - drawn
        TabRoom(if (missing <= 0f) TextUnit.Unspecified else with(density) { missing.toSp() }, TAB_AS_DRAWN)
    }
}

/** This text with each run of tabs in it laid out as [room] says, with all that was laid over the text where it was. */
internal fun AnnotatedString.withTabs(room: TabRoom): AnnotatedString {
    if (room == TabRoom.Own || TAB_CHARACTER !in text) return this
    val text = this
    return buildAnnotatedString {
        append(if (room.drawnAs == null) text else text.drawnWith(room.drawnAs))
        if (room.spacing.isSpecified) {
            forEachTabRun(text.text, 0, text.length) { start, end ->
                addStyle(SpanStyle(letterSpacing = room.spacing), start, end)
            }
        }
    }
}

/** This text with [tab] in the place of each tab, one for one: its spans and the rest stay where they were. */
private fun AnnotatedString.drawnWith(tab: Char): AnnotatedString {
    // The annotations are handed out one by one where they are mapped, and nowhere as a list.
    val annotations = mutableListOf<AnnotatedString.Range<out AnnotatedString.Annotation>>()
    mapAnnotations { annotation -> annotation.also(annotations::add) }
    return AnnotatedString(text.replace(TAB_CHARACTER, tab), annotations)
}

/**
 * Lays out each run of tabs in the first [shown] characters of [text], which the buffer holds from [start] on, as
 * [room] says.
 */
internal fun TextFieldBuffer.layTabsOut(
    room: TabRoom,
    start: Int,
    text: CharSequence,
    shown: Int
) {
    if (room == TabRoom.Own) return
    forEachTabRun(text, 0, minOf(shown, text.length)) { from, to ->
        // One at a time: a run replaced at once would be one place to the caret, and it could not stand in it.
        room.drawnAs?.let { tab -> for (at in from until to) replace(start + at, start + at + 1, tab.toString()) }
        if (room.spacing.isSpecified) {
            addStyle(SpanStyle(letterSpacing = room.spacing), start + from, start + to)
        }
    }
}

/**
 * [content], the text of code, whose selection is copied with the tabs it has: another character is drawn in a tab's
 * place, and that one would be copied for it.
 */
@Composable
internal fun CopiesTabs(content: @Composable () -> Unit) {
    val clipboard = LocalClipboard.current
    val withTabs = remember(clipboard) { TabsBack(clipboard) }
    CompositionLocalProvider(LocalClipboard provides withTabs, content = content)
}

/** [content], lines of code that can be selected where [selectable], and are copied with their tabs. */
@Composable
internal fun SelectableCode(
    selectable: Boolean,
    content: @Composable () -> Unit
) {
    CopiesTabs { SelectableIf(selectable, content) }
}

/** A clipboard that puts a tab where [TAB_AS_DRAWN] is copied, and is [clipboard] otherwise. */
private class TabsBack(private val clipboard: Clipboard) : Clipboard by clipboard {
    override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        clipboard.setClipEntry(clipEntry?.withText { it.replace(TAB_AS_DRAWN, TAB_CHARACTER) })
    }
}

/** This entry with its text as [change] writes it, or as it is where it is no plain text or nothing changes in it. */
internal fun ClipEntry.withText(change: (String) -> String): ClipEntry {
    val text = if (clipData.itemCount == 1) clipData.getItemAt(0).text?.toString() else null
    val changed = text?.let(change)
    val same = changed == null || changed == text
    return if (same) this else ClipEntry(ClipData.newPlainText(clipData.description.label, changed))
}

/** Calls [each] with the start and the end of every run of tabs in [text] from [from] up to [to]. */
private inline fun forEachTabRun(
    text: CharSequence,
    from: Int,
    to: Int,
    each: (start: Int, end: Int) -> Unit
) {
    var at = from
    while (at < to) {
        if (text[at] != TAB_CHARACTER) {
            at++
            continue
        }
        val start = at
        while (at < to && text[at] == TAB_CHARACTER) at++
        each(start, at)
    }
}

private const val TAB_CHARACTER = '\t'

/**
 * What is drawn in a tab's place: a space of a width of its own, which a line may break after, which Android's fonts
 * have, and which no code is written with.
 */
private const val TAB_AS_DRAWN = '\u2008'
