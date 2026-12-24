package com.pantrixui.android.plugins.ai

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** What [GuideCheck] finds wrong in the guides' two languages, in guides written here by hand. */
class GuideCheckTest {
    private val turkish =
        """
        # 🧪 Bir Ekranı Test Etmek Rehberi

        English: [TESTING_GUIDE.en.md](./TESTING_GUIDE.en.md)

        Bu belge bir ekranın nasıl sınandığını anlatır. Tarih için [tarih rehberi](../date-time/DATE_TIME_GUIDE.md).

        ## 1. Sorun

        | Ne | Nerede |
        | :--- | :--- |
        | Tema | `PantrixTestTheme` |

        *   **Etiket.** `Button_save` aranır.
            1.  İlk adım.

        ```kotlin
        // Kaydet düğmesine basılır.
        onPantrixNode("Button", "kaydet").performClick()
        ```

        ### 1.1. İç İçe

        Bkz. [İçeriğin Genişliği](#11-i̇ç-i̇çe) ve [katkı](../../../CONTRIBUTING.md#the-demo-catalogue).
        """.trimIndent()

    private val english =
        """
        # 🧪 Guide to Testing a Screen

        Türkçesi: [TESTING_GUIDE.md](./TESTING_GUIDE.md)

        This document explains how a screen is tested. For dates, the [date guide](../date-time/DATE_TIME_GUIDE.en.md).

        ## 1. The Problem

        | What | Where |
        | :--- | :--- |
        | The theme | `PantrixTestTheme` |

        *   **The tag.** `Button_save` is looked for.
            1.  The first step.

        ```kotlin
        // The save button is pressed.
        onPantrixNode("Button", "save").performClick()
        ```

        ### 1.1. Nested

        See [Nested](#11-nested), [the catalogue](../../../CONTRIBUTING.md#the-demo-catalogue) and
        [Maestro](https://maestro.dev).
        """.trimIndent()

    private val dates = mapOf(
        "$DATES/DATE_TIME_GUIDE.md" to
            "# Tarih\n\nEnglish: [DATE_TIME_GUIDE.en.md](./DATE_TIME_GUIDE.en.md)\n\nBir gün.\n",
        "$DATES/DATE_TIME_GUIDE.en.md" to
            "# Dates\n\nTürkçesi: [DATE_TIME_GUIDE.md](./DATE_TIME_GUIDE.md)\n\nA day.\n"
    )

    private val repository = mapOf(
        "CONTRIBUTING.md" to "# Contributing\n\n## The demo catalogue\n\nPages.\n",
        "samples/pantrix-analytics" to ""
    )

    private fun problemsOf(
        guides: Map<String, String>,
        repositoryGuides: Set<String> = setOf("ROBORAZZI_GUIDE")
    ): List<String> = GuideCheck(guides, repositoryGuides, repository::get).problems()

    private fun pair(
        turkish: String = this.turkish,
        english: String = this.english
    ): Map<String, String> =
        dates + mapOf("$TESTING/TESTING_GUIDE.md" to turkish, "$TESTING/TESTING_GUIDE.en.md" to english)

    @Test
    fun a_guide_and_its_english_of_the_same_shape_in_the_folder_of_its_key_have_no_problem() {
        assertEquals(emptyList(), problemsOf(pair() + ("$ROBORAZZI/ROBORAZZI_GUIDE.md" to "# Roborazzi\n\nTürkçe.\n")))
    }

    @Test
    fun a_guide_without_its_english_an_english_without_its_turkish_and_an_english_of_the_repository_s_own_are_named() {
        val problems = problemsOf(
            mapOf(
                "$TESTING/TESTING_GUIDE.md" to turkish,
                "docs/guide/fonts/FONTS_GUIDE.en.md" to "# Fonts\n",
                "$ROBORAZZI/ROBORAZZI_GUIDE.md" to "# Roborazzi\n",
                "$ROBORAZZI/ROBORAZZI_GUIDE.en.md" to "# Roborazzi\n",
                "docs/OPEN_ITEMS.md" to "# Not a guide\n"
            )
        )
        assertEquals(3, problems.size, problems.joinToString("\n"))
        assertTrue(problems[0].startsWith("docs/guide/fonts/FONTS_GUIDE.en.md: the English of a guide stands beside"))
        assertTrue(problems[1].startsWith("$ROBORAZZI/ROBORAZZI_GUIDE.en.md: ROBORAZZI_GUIDE is a guide for the"))
        assertTrue(problems[2].startsWith("$TESTING/TESTING_GUIDE.md: a guide for apps has its English beside it"))
    }

    @Test
    fun a_guide_stands_in_the_folder_of_its_key() {
        val problems = problemsOf(
            mapOf("docs/TESTING_GUIDE.md" to turkish, "docs/guide/tests/TESTING_GUIDE.en.md" to english)
        )
        assertEquals(
            listOf(
                "docs/TESTING_GUIDE.md: a guide stands in the folder of its key, with its other language beside it: " +
                    "$TESTING/TESTING_GUIDE.md",
                "docs/guide/tests/TESTING_GUIDE.en.md: a guide stands in the folder of its key, with its other " +
                    "language beside it: $TESTING/TESTING_GUIDE.en.md"
            ),
            problems
        )
    }

    @Test
    fun the_third_line_of_each_leads_to_the_other_language() {
        val problems = problemsOf(
            pair(
                turkish = turkish.replace("English: [TESTING_GUIDE.en.md]", "English: [TESTING.en.md]"),
                english = english.replace("Türkçesi: [TESTING_GUIDE.md](./TESTING_GUIDE.md)\n\n", "")
                    .replace("This document", "\nThis document")
            )
        )
        assertTrue(
            "$TESTING/TESTING_GUIDE.md:3: the third line, after the title, leads to the other language: " +
                "`English: [TESTING_GUIDE.en.md](./TESTING_GUIDE.en.md)`" in problems,
            problems.joinToString("\n")
        )
        assertTrue(
            problems.any { it.startsWith("$TESTING/TESTING_GUIDE.en.md:3: the third line") },
            problems.joinToString("\n")
        )
    }

    @Test
    fun a_heading_a_table_line_an_item_or_an_image_the_translation_leaves_out_or_adds_is_found() {
        val problems = problemsOf(
            pair(
                english = english
                    .replace("### 1.1. Nested", "## 1.1. Nested")
                    .replace(
                        "| The theme | `PantrixTestTheme` |",
                        "| The theme | `PantrixTestTheme` |\n| More | `More` |"
                    )
                    .replace("    1.  The first step.", "    *   The first step.")
                    .replace("See [Nested]", "![A picture](picture.png)\n\nSee [Nested]")
            )
        )
        listOf(
            "$TESTING/TESTING_GUIDE.en.md:22: a heading of level 2 numbered 1.1., where the Turkish has a heading of " +
                "level 3",
            "$TESTING/TESTING_GUIDE.en.md:9: a table of 4 lines, where the Turkish has a table of 3 lines",
            "$TESTING/TESTING_GUIDE.en.md:15: a bullet indented by 4, where the Turkish has a numbered item",
            "$TESTING/TESTING_GUIDE.en.md:24: the image `picture.png` that the Turkish"
        ).forEach { start ->
            assertTrue(problems.any { it.startsWith(start) }, "$start\n" + problems.joinToString("\n"))
        }
    }

    @Test
    fun an_image_may_have_its_english_beside_it() {
        val pictured = { text: String, picture: String -> text.replace("## 1.", "![A picture]($picture)\n\n## 1.") }
        val own = pair(pictured(turkish, "rules.png"), pictured(english, "rules.en.png"))
        assertEquals(emptyList(), problemsOf(own).filter { "image" in it })
        val another = problemsOf(pair(pictured(turkish, "rules.png"), pictured(english, "other.en.png")))
        assertTrue(another.any { "the image `other.png`" in it }, another.joinToString("\n"))
    }

    @Test
    fun kotlin_is_read_without_its_comments_and_the_insides_of_its_strings() {
        val renamed = english.replace(".performClick()", ".performTextInput(\"save\")")
        val problems = problemsOf(pair(english = renamed))
        assertEquals(
            listOf(
                "$TESTING/TESTING_GUIDE.en.md:16: the Kotlin of this block is not that of the Turkish's, " +
                    "$TESTING/TESTING_GUIDE.md:16, once their comments and the insides of their strings are left out"
            ),
            problems
        )
    }

    @Test
    fun a_link_leads_from_the_guide_s_folder_to_a_file_and_a_heading_and_the_english_to_the_english_of_a_guide() {
        val problems = problemsOf(
            pair(
                english = english
                    .replace("(#11-nested)", "(#nested)")
                    .replace("(../../../CONTRIBUTING.md#the-demo-catalogue)", "(../../CONTRIBUTING.md)")
                    .replace(
                        "[date guide](../date-time/DATE_TIME_GUIDE.en.md)",
                        "[date guide](../date-time/DATE_TIME_GUIDE.md), `[x](./NONE.md)`"
                    )
            )
        )
        assertEquals(
            listOf(
                "$TESTING/TESTING_GUIDE.en.md:5: `../date-time/DATE_TIME_GUIDE.md` is the Turkish of a guide that " +
                    "has its English: `../date-time/DATE_TIME_GUIDE.en.md`",
                "$TESTING/TESTING_GUIDE.en.md:23: `#nested` leads to no heading of $TESTING/TESTING_GUIDE.en.md",
                "$TESTING/TESTING_GUIDE.en.md:23: `../../CONTRIBUTING.md` leads to no file of the repository"
            ),
            problems
        )
    }

    private companion object {
        const val TESTING = "docs/guide/testing"
        const val DATES = "docs/guide/date-time"
        const val ROBORAZZI = "docs/guide/roborazzi"
    }
}
