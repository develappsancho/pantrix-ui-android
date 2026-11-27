package com.pantrixui.android.plugins.ai

import kotlin.test.Test
import kotlin.test.assertEquals

/** The guides' English as [AiGuides] gives it among the documents, from guides written here by hand. */
class AiGuidesTest {
    private val testing =
        """
        # 🧪 Guide to Testing a Screen

        Türkçesi: [TESTING_GUIDE.md](./TESTING_GUIDE.md)

        This document explains how a screen
        is tested. More of it.

        ## 1. The Problem

        See the [date guide](../date-time/DATE_TIME_GUIDE.en.md#3-with-pantrix),
        the [same, in Turkish](../date-time/DATE_TIME_GUIDE.md), the
        [Roborazzi guide](../roborazzi/ROBORAZZI_GUIDE.md) (in Turkish),
        [the catalogue](../../../CONTRIBUTING.md#the-demo-catalogue),
        [Maestro](https://maestro.dev), [above](#1-the-problem) and `[code](./CODE.md)`.

        ```kotlin
        // [Not a link](./NONE.md)
        PantrixTheme { }
        ```
        """.trimIndent()

    private val dates = "# 📅 Date and Time Guide\n\nTürkçesi: [DATE_TIME_GUIDE.md](./DATE_TIME_GUIDE.md)\n\nA day.\n"

    private fun guides(baseUrl: String = ""): AiGuides = AiGuides(
        texts = mapOf(
            "docs/guide/testing/TESTING_GUIDE.en.md" to testing,
            "docs/guide/date-time/DATE_TIME_GUIDE.en.md" to dates
        ),
        repositoryUrl = "https://code.example/blob/main/",
        baseUrl = baseUrl
    )

    @Test
    fun a_guide_is_named_by_its_file_and_its_folder_and_said_by_its_title_and_its_first_paragraph() {
        val (date, test) = guides().guides
        assertEquals(listOf("date-time", "testing"), listOf(date.key, test.key))
        assertEquals("guides/testing.md", test.path)
        assertEquals("docs/guide/testing", test.folder)
        assertEquals("Guide to Testing a Screen", test.title)
        assertEquals("This document explains how a screen is tested. More of it.", test.summary)
        assertEquals("guides/ai.md", AiGuide("docs/guide/ai/AI_GUIDE.en.md", "# Coding Assistants Guide\n").path)
        assertEquals("date-time", AiGuides.keyOf("DATE_TIME_GUIDE"))
    }

    @Test
    fun a_guide_s_document_leaves_out_its_turkish_and_leads_its_links_where_the_documents_stand() {
        val guides = guides()
        val expected =
            """
            # Guide to Testing a Screen

            This document explains how a screen
            is tested. More of it.

            ## 1. The Problem

            See the [date guide](../guides/date-time.md#3-with-pantrix),
            the [same, in Turkish](../guides/date-time.md), the
            [Roborazzi guide](https://code.example/blob/main/docs/guide/roborazzi/ROBORAZZI_GUIDE.md) (in Turkish),
            [the catalogue](https://code.example/blob/main/CONTRIBUTING.md#the-demo-catalogue),
            [Maestro](https://maestro.dev), [above](#1-the-problem) and `[code](./CODE.md)`.

            ```kotlin
            // [Not a link](./NONE.md)
            PantrixTheme { }
            ```

            """.trimIndent()
        assertEquals(expected, guides.document(guides.guides.last()))
    }

    /**
     * A guide's Turkish stands under `tr`, leaves out the line to its English, and leads to the Turkish of another
     * guide, whichever of its files its link names.
     */
    @Test
    fun a_guide_s_turkish_stands_under_tr_and_leads_to_the_turkish_of_another() {
        val turkish = AiGuides(
            texts = mapOf(
                "docs/guide/testing/TESTING_GUIDE.md" to
                    "# 🧪 Ekran Test Rehberi\n\nEnglish: [TESTING_GUIDE.en.md](./TESTING_GUIDE.en.md)\n\n" +
                    "Bir ekran test edilir: [tarih](../date-time/DATE_TIME_GUIDE.md), " +
                    "[İngilizcesi](../date-time/DATE_TIME_GUIDE.en.md).\n",
                "docs/guide/date-time/DATE_TIME_GUIDE.md" to
                    "# 📅 Tarih Rehberi\n\nEnglish: [DATE_TIME_GUIDE.en.md](./DATE_TIME_GUIDE.en.md)\n\nBir gün.\n"
            ),
            repositoryUrl = "https://code.example/blob/main/",
            language = GuideLanguage.Turkish
        )
        val testing = turkish.guides.last()
        assertEquals("tr/guides/testing.md", testing.path)
        assertEquals("Bir gün.", turkish.guides.first().summary)
        assertEquals(
            "# Ekran Test Rehberi\n\n" +
                "Bir ekran test edilir: [tarih](../../tr/guides/date-time.md), " +
                "[İngilizcesi](../../tr/guides/date-time.md).\n",
            turkish.document(testing)
        )
    }

    @Test
    fun on_a_site_a_guide_leads_to_another_by_its_address() {
        val guides = guides(baseUrl = "https://ui.example/")
        val document = guides.document(guides.guides.last())
        assertEquals(
            listOf(
                "See the [date guide](https://ui.example/guides/date-time.md#3-with-pantrix),",
                "the [same, in Turkish](https://ui.example/guides/date-time.md), the"
            ),
            document.lines().dropWhile { !it.startsWith("See the") }.take(2)
        )
    }

    @Test
    fun in_the_full_file_a_link_is_its_text() {
        val guides = guides()
        val plain = guides.plain(guides.guides.last())
        assertEquals(
            listOf(
                "See the date guide,",
                "the same, in Turkish, the",
                "Roborazzi guide (in Turkish),",
                "the catalogue,",
                "Maestro, above and `[code](./CODE.md)`."
            ),
            plain.lines().dropWhile { !it.startsWith("See the") }.take(5)
        )
        assertEquals("// [Not a link](./NONE.md)", plain.lines().first { it.startsWith("//") })
    }
}
