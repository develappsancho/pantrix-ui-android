package com.pantrixui.android.components.overlay.commandpalette

import androidx.compose.runtime.Immutable
import com.pantrixui.android.components.common.folded

/** A command as the list shows it: the command, and the places in its label that a search found. */
@Immutable
internal class ListedCommand(
    val command: PantrixCommand,
    val found: List<IntRange>
)

/** The commands of one group as the list shows them: under the group's heading, or under none. */
@Immutable
internal class CommandSection(
    val group: String?,
    val commands: List<ListedCommand>
)

/**
 * What the list of a palette shows: its groups, each with the commands in it that what was typed finds.
 *
 * @property sections the groups, in the order their first command was given.
 * @property listed every command shown, in the order it is shown.
 * @property runnable the commands shown that can be run, in the order they are shown: what the arrows walk.
 */
@Immutable
internal class CommandList(val sections: List<CommandSection>) {
    val listed: List<ListedCommand> = sections.flatMap { it.commands }
    val runnable: List<PantrixCommand> = listed.map { it.command }.filter { it.enabled }
}

/**
 * What a palette lists of [commands] while [query] is typed, its letters folded as [language] folds them.
 *
 * With nothing typed every command is listed. Otherwise a command is listed when each word typed is in its label,
 * its group, one of its keywords or its supporting text. The groups keep the order their first command was given in,
 * and inside a group the commands are listed in this order, each in the order it was given among its like: those
 * whose label starts with what was typed, those with a word in the label that starts with it, those whose label holds
 * it, those whose label holds each word of it, and those that its group, a keyword or its supporting text found. The
 * places of the label that were found are marked.
 *
 * A command that is [PantrixCommand.alwaysListed] is listed whatever is typed, first in its group and in the order it
 * was given: the app found it, by what this search does not read. The words typed that its label holds are marked.
 */
internal fun commandList(
    commands: List<PantrixCommand>,
    query: String,
    language: String
): CommandList {
    val words = query.folded(language).split(' ', '\t', '\n').filter { it.isNotEmpty() }
    val groups = LinkedHashMap<String?, MutableList<Match>>()
    commands.forEach { command ->
        val match = if (command.alwaysListed) {
            listedAnyway(command, words, language)
        } else {
            matchOf(command, words, language)
        }
        match?.let { groups.getOrPut(command.group) { mutableListOf() } += it }
    }
    return CommandList(
        groups.map { (group, matches) ->
            CommandSection(group, matches.sortedBy { it.rank }.map { ListedCommand(it.command, it.found) })
        }
    )
}

/** How well a command was found: the lower [rank], the better; and the places of its label that were. */
private class Match(
    val command: PantrixCommand,
    val rank: Int,
    val found: List<IntRange>
)

/**
 * How [command] is found by [words], or null where one of them is not in its label, its group, a keyword or its
 * supporting text.
 */
private fun matchOf(
    command: PantrixCommand,
    words: List<String>,
    language: String
): Match? {
    val label = command.label.folded(language)
    val elsewhere = (listOfNotNull(command.group, command.supportingText) + command.keywords)
        .map { it.folded(language) }
    val held = words.all { word -> word in label || elsewhere.any { word in it } }
    // With nothing typed every command is held, as it is given, and nothing of it is marked.
    if (words.isEmpty() || !held) return Match(command, rank = 0, found = emptyList()).takeIf { held }
    val whole = words.joinToString(" ")
    val rank = when {
        label.startsWith(whole) -> RANK_START
        label.wordStartOf(whole) >= 0 -> RANK_WORD
        whole in label -> RANK_INSIDE
        words.all { it in label } -> RANK_WORDS
        else -> RANK_ELSEWHERE
    }
    val found = if (rank <= RANK_INSIDE) {
        listOfNotNull(label.placeOf(whole))
    } else {
        merged(words.mapNotNull { label.placeOf(it) })
    }
    return Match(command, rank, found)
}

/** [command], which the app found itself: first in its group, with the words typed that its label holds marked. */
private fun listedAnyway(
    command: PantrixCommand,
    words: List<String>,
    language: String
): Match {
    val label = command.label.folded(language)
    val whole = words.joinToString(" ")
    val found = label.placeOf(whole)?.let(::listOf) ?: merged(words.mapNotNull { label.placeOf(it) })
    return Match(command, RANK_LISTED, if (words.isEmpty()) emptyList() else found)
}

/** Where [part] is in this text: where a word of it starts with [part] if one does, and else where it is first. */
private fun String.placeOf(part: String): IntRange? {
    val start = wordStartOf(part).takeIf { it >= 0 } ?: indexOf(part).takeIf { it >= 0 } ?: return null
    return start until start + part.length
}

/** Where a word of this text starts with [part], or -1. A word starts after anything that is no letter or digit. */
private fun String.wordStartOf(part: String): Int {
    var at = indexOf(part)
    while (at > 0 && this[at - 1].isLetterOrDigit()) at = indexOf(part, at + 1)
    return at
}

/** [places] in the order they are in, those that overlap or touch made one. */
private fun merged(places: List<IntRange>): List<IntRange> {
    val kept = mutableListOf<IntRange>()
    places.sortedBy { it.first }.forEach { place ->
        val last = kept.lastOrNull()
        if (last != null && place.first <= last.last + 1) {
            kept[kept.lastIndex] = last.first..maxOf(last.last, place.last)
        } else {
            kept += place
        }
    }
    return kept
}

private const val RANK_LISTED = -1
private const val RANK_START = 0
private const val RANK_WORD = 1
private const val RANK_INSIDE = 2
private const val RANK_WORDS = 3
private const val RANK_ELSEWHERE = 4
