package com.pantrixui.android.components

import androidx.compose.ui.input.key.Key
import com.pantrixui.android.components.overlay.commandpalette.CommandList
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommand
import com.pantrixui.android.components.overlay.commandpalette.commandList
import com.pantrixui.android.components.overlay.commandpalette.requireOneKeyEach
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * What a palette lists of its commands while something is typed: which commands, under which groups, in which order,
 * with which letters marked.
 */
@RunWith(RobolectricTestRunner::class)
class CommandSearchTest {
    /** With nothing typed every command is listed, under its group, the groups in the order their first is given. */
    @Test
    fun with_nothing_typed_every_command_is_listed_under_its_group() {
        val list = commandList(COMMANDS, "", "en")
        assertEquals(listOf("File", "View", null), list.sections.map { it.group })
        assertEquals(
            listOf("new", "open", "rename", "delete", "zoom_in", "zoom_out", "appearance", "search"),
            list.listed.map { it.command.key }
        )
        assertTrue(list.listed.all { it.found.isEmpty() }, "nothing is marked")
        val spaces = commandList(COMMANDS, " \t ", "en").listed
        assertEquals(list.listed.map { it.command }, spaces.map { it.command }, "spaces are nothing typed")
    }

    /** A command a group's first came after is listed with its group, where that group stands. */
    @Test
    fun a_command_given_apart_from_its_group_is_listed_with_it() {
        val apart = listOf(
            PantrixCommand(key = "a", label = "Alpha", group = "One"),
            PantrixCommand(key = "b", label = "Beta", group = "Two"),
            PantrixCommand(key = "c", label = "Gamma", group = "One")
        )
        val list = commandList(apart, "", "en")
        assertEquals(listOf("One", "Two"), list.sections.map { it.group })
        assertEquals(listOf("a", "c"), list.sections.first().commands.map { it.command.key })
    }

    /** A command is found when each word typed is in its label, its group or one of its keywords. */
    @Test
    fun each_word_typed_is_looked_for_in_the_label_the_group_and_the_keywords() {
        assertEquals(listOf("zoom_in"), keysFound("zoom in"))
        assertEquals(listOf("zoom_in", "zoom_out"), keysFound("zoom"))
        assertEquals(listOf("appearance"), keysFound("dark"), "by a keyword")
        assertEquals(listOf("zoom_in", "zoom_out", "appearance"), keysFound("view"), "by its group")
        assertEquals(listOf("rename"), keysFound("file ren"), "a word by the group and one by the label")
        assertEquals(emptyList(), keysFound("zoom dark"), "each word, not one of them")
        assertEquals(emptyList(), keysFound("zzz"))
    }

    /**
     * Inside a group: those whose label starts with what was typed, those with a word starting with it, those
     * holding it, those holding each word, and those found by the group or a keyword, each in the order given.
     */
    @Test
    fun inside_a_group_the_better_found_come_first() {
        val group = listOf(
            PantrixCommand(key = "keyword", label = "Settings", group = "G", keywords = listOf("pane")),
            PantrixCommand(key = "words", label = "Open a new pane", group = "G"),
            PantrixCommand(key = "inside", label = "Expanel", group = "G"),
            PantrixCommand(key = "word", label = "Close pane", group = "G"),
            PantrixCommand(key = "start", label = "Pane split", group = "G"),
            PantrixCommand(key = "start2", label = "Panel", group = "G")
        )
        assertEquals(
            listOf("start", "start2", "words", "word", "inside", "keyword"),
            commandList(group, "pane", "en").listed.map { it.command.key }
        )
        val split = commandList(group, "new pane", "en").listed.map { it.command.key }
        assertEquals(listOf("words"), split, "the whole query, at a word's start")
        val apart = listOf(
            PantrixCommand(key = "far", label = "Pane of new glass", group = "G"),
            PantrixCommand(key = "near", label = "New pane", group = "G")
        )
        assertEquals(listOf("near", "far"), commandList(apart, "new pane", "en").listed.map { it.command.key })
    }

    /** A command's supporting text finds it as a keyword does: after those its label found. */
    @Test
    fun a_command_is_found_by_its_supporting_text_after_those_its_label_found() {
        val commands = listOf(
            PantrixCommand(key = "where", label = "Installation", group = "G", supportingText = "/docs/start"),
            PantrixCommand(key = "named", label = "Start", group = "G")
        )
        assertEquals(listOf("named", "where"), commandList(commands, "start", "en").listed.map { it.command.key })
        assertEquals(listOf("where"), commandList(commands, "docs", "en").listed.map { it.command.key })
    }

    /** The groups keep their order, whatever is best found inside them. */
    @Test
    fun the_groups_keep_their_order() {
        val list = commandList(COMMANDS, "e", "en")
        assertEquals(listOf("File", "View", null), list.sections.map { it.group })
        // The label holds it, before the two that only their group's name does.
        assertEquals(listOf("appearance", "zoom_in", "zoom_out"), list.sections[1].commands.map { it.command.key })
    }

    /** The letters are folded as the theme's language folds them: Turkish has a dotted and a dotless I. */
    @Test
    fun letters_are_folded_as_the_language_folds_them() {
        val turkish = listOf(
            PantrixCommand(key = "istanbul", label = "İstanbul"),
            PantrixCommand(key = "irmak", label = "Irmak"),
            PantrixCommand(key = "isik", label = "ışık")
        )
        assertEquals(listOf("istanbul"), keysIn(turkish, "i", "tr"), "dotted: the capital İ is one in Turkish")
        assertEquals(listOf("irmak", "isik"), keysIn(turkish, "ı", "tr"), "dotless: and the capital I")
        assertEquals(listOf("istanbul", "irmak"), keysIn(turkish, "i", "en"), "in English the capital I is an i")
        assertEquals(listOf("istanbul"), keysIn(turkish, "İST", "tr"))
    }

    /**
     * The places of the label that were found are marked: the whole of what was typed where the label holds it, at a
     * word's start where one starts with it, and else each word, the places that touch made one.
     */
    @Test
    fun the_places_found_are_marked() {
        assertEquals(listOf(5..6), foundIn("Join in", "in"), "at the word that starts with it, not inside join")
        assertEquals(listOf(0..6), foundIn("Zoom in", "zoom in"))
        assertEquals(listOf(2..3), foundIn("Expanel", "pa"), "inside, where no word starts with it")
        assertEquals(listOf(0..3, 8..10), foundIn("Pane of new glass", "new pane"), "each word, in their order")
        assertEquals(listOf(0..5), foundIn("abcdef", "abc def"), "two that touch are one")
        assertEquals(listOf(0..4), foundIn("abcde", "abcd bcde"), "two that overlap are one")
        assertEquals(emptyList(), foundIn("Settings", "pane", keywords = listOf("pane")), "found by a keyword alone")
    }

    /**
     * A label that holds each word, apart, comes before a command that only its group or a keyword finds; a label
     * that holds the whole of what was typed, inside a word, is marked as a whole.
     */
    @Test
    fun the_words_held_apart_come_before_the_elsewhere_and_the_whole_is_marked_whole() {
        val two = listOf(
            PantrixCommand(key = "keyword", label = "New window", group = "G", keywords = listOf("pane")),
            PantrixCommand(key = "apart", label = "Pane of new glass", group = "G")
        )
        assertEquals(listOf("apart", "keyword"), commandList(two, "new pane", "en").listed.map { it.command.key })
        assertEquals(listOf(2..8), foundIn("Expane lmn", "pane lm"), "inside a word: the whole of it")
    }

    /** Commands with the same fields are equal, hash alike and name their fields. */
    @Test
    fun commands_with_the_same_fields_are_equal() {
        val one = PantrixCommand(key = "a", label = "A", group = "G", keywords = listOf("k"), tagKey = "t")
        val same = PantrixCommand(key = "a", label = "A", group = "G", keywords = listOf("k"), tagKey = "t")
        assertEquals(one, same)
        assertEquals(one.hashCode(), same.hashCode())
        val others = listOf(
            PantrixCommand(key = "b", label = "A", group = "G", keywords = listOf("k"), tagKey = "t"),
            PantrixCommand(key = "a", label = "B", group = "G", keywords = listOf("k"), tagKey = "t"),
            PantrixCommand(key = "a", label = "A", group = "H", keywords = listOf("k"), tagKey = "t"),
            PantrixCommand(
                key = "a",
                label = "A",
                group = "G",
                icon = PantrixIcons.Plus,
                keywords = listOf("k"),
                tagKey = "t"
            ),
            PantrixCommand(
                key = "a",
                label = "A",
                group = "G",
                shortcut = PantrixShortcut(Key.A, ctrl = true),
                keywords = listOf("k"),
                tagKey = "t"
            ),
            PantrixCommand(key = "a", label = "A", group = "G", keywords = listOf("j"), tagKey = "t"),
            PantrixCommand(key = "a", label = "A", group = "G", keywords = listOf("k"), enabled = false, tagKey = "t"),
            PantrixCommand(key = "a", label = "A", group = "G", keywords = listOf("k"), tagKey = "u"),
            PantrixCommand(
                key = "a",
                label = "A",
                group = "G",
                keywords = listOf("k"),
                tagKey = "t",
                supportingText = "S"
            ),
            PantrixCommand(
                key = "a",
                label = "A",
                group = "G",
                keywords = listOf("k"),
                alwaysListed = true,
                tagKey = "t"
            ),
            PantrixCommand(key = "a", label = "A", group = "G", keywords = listOf("k"), monospace = true, tagKey = "t")
        )
        others.forEach { assertTrue(one != it, "$it") }
        assertEquals(others.size + 1, (others + one).map { it.hashCode() }.toSet().size, "two hash alike")
        assertTrue(one != Any())
        assertEquals(
            "PantrixCommand(key=a, label=A, group=G, shortcut=null, keywords=[k], enabled=true, " +
                "supportingText=null, alwaysListed=false, ends=false/false, monospace=false, tagKey=t)",
            one.toString()
        )
    }

    /**
     * A command the app found itself is listed whatever is typed, first in its group and in the order it was given,
     * with the words typed that its label holds marked.
     */
    @Test
    fun a_command_the_app_found_is_listed_whatever_is_typed_first_in_its_group() {
        val commands = listOf(
            PantrixCommand(key = "page", label = "Secret settings", group = "Pages"),
            PantrixCommand(key = "list", label = "Secret issues", group = "Issues"),
            PantrixCommand(key = "4211", label = "Hard-coded secret in a.kt", group = "Issues", alwaysListed = true),
            PantrixCommand(key = "4212", label = "Token in a log line", group = "Issues", alwaysListed = true)
        )
        val list = commandList(commands, "secret", "en")
        assertEquals(listOf("Pages", "Issues"), list.sections.map { it.group })
        assertEquals(listOf("page", "4211", "4212", "list"), list.listed.map { it.command.key })
        assertEquals(listOf(11..16), list.listed[1].found, "the words its label holds are marked")
        assertEquals(emptyList(), list.listed[2].found)
        assertEquals(listOf("4211", "4212"), keysIn(commands, "#4211 zzz", "en"), "whatever is typed")
        assertTrue(commandList(commands, "", "en").listed.all { it.found.isEmpty() }, "nothing typed, nothing marked")
    }

    /** Only commands that can be run are walked; a disabled one is listed. */
    @Test
    fun the_runnable_are_the_listed_that_can_be_run() {
        val list = commandList(COMMANDS, "", "en")
        assertTrue("delete" in list.listed.map { it.command.key })
        assertEquals(list.listed.map { it.command }.filter { it.enabled }, list.runnable)
        assertTrue(list.runnable.none { it.key == "delete" })
    }

    @Test
    fun two_commands_with_one_key_are_refused() {
        val twice = COMMANDS + PantrixCommand(key = "open", label = "Open again")
        val refused = assertFailsWith<IllegalArgumentException> { requireOneKeyEach(twice) }
        assertEquals("No two commands of a palette have one key: [open]", refused.message)
        requireOneKeyEach(COMMANDS)
    }

    private fun keysFound(query: String): List<String> = keysIn(COMMANDS, query, "en")

    private fun keysIn(
        commands: List<PantrixCommand>,
        query: String,
        language: String
    ): List<String> = commandList(commands, query, language).listed.map { it.command.key }

    private fun foundIn(
        label: String,
        query: String,
        keywords: List<String> = emptyList()
    ): List<IntRange> {
        val list: CommandList = commandList(listOf(PantrixCommand("x", label, keywords = keywords)), query, "en")
        return list.listed.single().found
    }
}

private val COMMANDS = listOf(
    PantrixCommand(key = "new", label = "New file", group = "File"),
    PantrixCommand(key = "open", label = "Open file", group = "File"),
    PantrixCommand(key = "rename", label = "Rename", group = "File"),
    PantrixCommand(key = "delete", label = "Delete", group = "File", enabled = false),
    PantrixCommand(key = "zoom_in", label = "Zoom in", group = "View"),
    PantrixCommand(key = "zoom_out", label = "Zoom out", group = "View"),
    PantrixCommand(key = "appearance", label = "Appearance", group = "View", keywords = listOf("theme", "dark")),
    PantrixCommand(key = "search", label = "Search files")
)
