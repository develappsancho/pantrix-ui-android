package com.pantrixui.android.plugins.democatalog

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The other language of what the app shows from sources: kept in files of pairs, and found entry by entry. */
class TranslationsTest {
    private val badge = "/repo/ui/components/src/main/kotlin/com/pantrixui/android/components/elements/badge/Badge.kt"
    private val badgeFile = "components/elements/badge/Badge.md"

    private fun memory(vararg pairs: Pair<String, String>) = buildString {
        appendLine("# components/elements/badge/Badge.kt")
        pairs.forEach { (source, translation) ->
            appendLine()
            appendLine("> $source")
            if (translation.isNotEmpty()) appendLine(translation)
        }
    }

    @Test
    fun a_source_s_translations_are_kept_at_the_source_s_own_place() {
        val library = Translations(emptyMap())
        assertEquals(badgeFile, library.fileOf(badge))
        assertEquals(
            "foundation/theme/PantrixTheme.md",
            library.fileOf("ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/theme/PantrixTheme.kt")
        )
        // The app's own sources stand under another folder, and so do the files of their English.
        val demo = Translations(emptyMap(), under = Translations.DEMO)
        assertEquals(
            "samples/BadgeSamples.md",
            demo.fileOf("app/src/main/kotlin/com/pantrixui/android/demo/samples/BadgeSamples.kt")
        )
    }

    @Test
    fun a_file_is_pairs_and_what_is_neither_half_of_one_is_a_note() {
        val pairs = Translations.parse(
            """
            # components/elements/badge/Badge.kt

            A note for whoever reads the file.

            > The badge's modifier.
            Rozetin modifier'ı.

            > A count or a status dot.
            Bir sayı
              ya da bir durum noktası.
            > The next one starts without a blank line.
            Sıradaki.

            > Not translated yet.

            Another note, under an entry that was closed.
            """.trimIndent()
        )
        assertEquals(
            mapOf(
                "The badge's modifier." to "Rozetin modifier'ı.",
                // A translation written over several lines is one entry.
                "A count or a status dot." to "Bir sayı ya da bir durum noktası.",
                "The next one starts without a blank line." to "Sıradaki.",
                "Not translated yet." to ""
            ),
            pairs
        )
    }

    @Test
    fun a_text_is_translated_block_by_block_and_code_is_the_same_in_every_language() {
        val english = listOf("A badge.", "- **Dot.** No number.", "```\nPantrixBadge(count = 3)\n```", "Its end.")
            .joinToString("\n\n")
        val translations = Translations(
            mapOf(
                badgeFile to memory(
                    "A badge." to "Bir rozet.",
                    // An item is kept without its mark, which is not a part of what it says.
                    "**Dot.** No number." to "**Nokta.** Sayı yok.",
                    "Its end." to "Sonu."
                )
            )
        )
        assertEquals(
            listOf("Bir rozet.", "- **Nokta.** Sayı yok.", "```\nPantrixBadge(count = 3)\n```", "Sonu.")
                .joinToString("\n\n"),
            translations.of(badge, english)
        )
        assertTrue(translations.untranslated.isEmpty())
        assertEquals(0, translations.unused)
    }

    @Test
    fun an_entry_without_a_translation_is_given_as_its_source_has_it_and_is_reported() {
        val translations = Translations(
            mapOf(
                badgeFile to memory(
                    "A badge." to "Bir rozet.",
                    "Left empty." to "",
                    "Nothing asks for this." to "Kimse sormuyor."
                )
            )
        )
        assertEquals(
            "Bir rozet.\n\nLeft empty.\n\nNever written.",
            translations.of(badge, "A badge.\n\nLeft empty.\n\nNever written.")
        )
        assertEquals(mapOf(badgeFile to listOf("Left empty.", "Never written.")), translations.untranslated)
        assertEquals(1, translations.unused)
    }

    /** An entry that is to be in both languages says it has none, and is reported as any other. */
    @Test
    fun an_entry_that_is_to_be_translated_is_null_where_it_is_not() {
        val translations = Translations(mapOf(badgeFile to memory("toast, notification" to "bildirim, uyarı")))
        assertEquals("bildirim, uyarı", translations.find(badge, "toast, notification"))
        assertEquals(null, translations.find(badge, "A badge."))
        assertEquals(mapOf(badgeFile to listOf("A badge.")), translations.untranslated)
        assertEquals(0, translations.unused)
    }

    @Test
    fun an_entry_is_looked_up_in_its_own_source_s_file_alone() {
        val other = "ui/components/src/main/kotlin/com/pantrixui/android/components/elements/chip/Chip.kt"
        val translations = Translations(mapOf(badgeFile to memory("The modifier." to "Rozetin modifier'ı.")))
        assertEquals("Rozetin modifier'ı.", translations.of(badge, "The modifier."))
        assertEquals("The modifier.", translations.of(other, "The modifier."))
        assertEquals(mapOf("components/elements/chip/Chip.md" to listOf("The modifier.")), translations.untranslated)
    }

    /** A string of an example's code and a line comment are entries as they are written, on one line. */
    @Test
    fun a_line_of_code_is_an_entry_as_it_is_written() {
        val samples = "app/src/main/kotlin/com/pantrixui/android/demo/samples/BadgeSamples.kt"
        val memory =
            """
            > "${'$'}{it.size} proje işaretli"
            "${'$'}{it.size} projects selected"

            > // YANLIŞ: alan iki ayrı yerden çağrılıyor.
            // WRONG: the field is called from two places.

            > - bir liste değil, bir satır
            - not a list, a line
            """.trimIndent()
        val english = Translations(mapOf("samples/BadgeSamples.md" to memory), under = Translations.DEMO)
        assertEquals("\"\${it.size} projects selected\"", english.ofLine(samples, "\"\${it.size} proje işaretli\""))
        assertEquals(
            "// WRONG: the field is called from two places.",
            english.ofLine(samples, "// YANLIŞ: alan iki ayrı yerden çağrılıyor.")
        )
        // A line is looked up whole: what a comment's block would read as an item's mark is a part of it.
        assertEquals("- not a list, a line", english.ofLine(samples, "- bir liste değil, bir satır"))
        assertEquals("\"Kaydet\"", english.ofLine(samples, "\"Kaydet\""))
        assertEquals(mapOf("samples/BadgeSamples.md" to listOf("\"Kaydet\"")), english.untranslated)
    }

    @Test
    fun a_text_that_says_nothing_is_itself_and_asks_for_nothing() {
        val translations = Translations(emptyMap())
        assertEquals("", translations.of(badge, ""))
        assertTrue(Bilingual.None.isEmpty)
        assertTrue(translations.untranslated.isEmpty())
        assertTrue(translations.asIsWanted().isEmpty())
    }

    /** What the task writes for a translator: copied over the file there is, nothing that was written is lost. */
    @Test
    fun a_file_as_it_is_to_be_holds_what_is_asked_for_in_order_with_the_translations_there_are() {
        val kept = memory("Second." to "İkinci.", "Gone from the library." to "Gitti.", "First." to "Birinci.")
        val translations = Translations(mapOf(badgeFile to kept))
        translations.of(badge, "First.\n\nSecond.\n\nNew.")
        // Asked for twice, written once.
        translations.of(badge, "Second.")
        val wanted = translations.asIsWanted()
        assertEquals(setOf(badgeFile), wanted.keys)
        // What the file holds stays in the file's order, whatever was asked for first; what is new follows what it was
        // asked for after.
        assertEquals(
            "# components/elements/badge/Badge.kt\n\n> Second.\nİkinci.\n\n> New.\n\n> First.\nBirinci.\n",
            wanted.getValue(badgeFile)
        )
        // Read again, it is the same pairs: the file the task writes is one it reads.
        assertEquals(
            mapOf("First." to "Birinci.", "Second." to "İkinci.", "New." to ""),
            Translations.parse(wanted.getValue(badgeFile))
        )
    }
}
