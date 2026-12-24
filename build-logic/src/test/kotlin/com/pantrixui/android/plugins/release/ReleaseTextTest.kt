package com.pantrixui.android.plugins.release

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ReleaseTextTest {
    @Test
    fun the_version_is_changed_and_what_is_said_of_it_stays() {
        val text = "# The version of the library's modules.\nversion=1.0.0-SNAPSHOT\n"
        assertEquals("1.0.0-SNAPSHOT", ReleaseText.versionIn(text))
        assertEquals("# The version of the library's modules.\nversion=1.0.0\n", ReleaseText.properties(text, "1.0.0"))
        assertNull(ReleaseText.versionIn("# nothing"))
    }

    @Test
    fun only_the_library_s_own_artifacts_take_the_new_version() {
        val text =
            """
            implementation("com.pantrixui.android:components:1.0.0")
            detektPlugins("com.pantrixui.android:detekt-rules:1.0.0")
            implementation("com.pantrixui:components:1.0.0")
            implementation("org.example:thing:1.0.0")
            implementation("com.pantrixui.android:components:1.0.0-SNAPSHOT")
            """.trimIndent()
        val expected =
            """
            implementation("com.pantrixui.android:components:1.1.0")
            detektPlugins("com.pantrixui.android:detekt-rules:1.1.0")
            implementation("com.pantrixui:components:1.0.0")
            implementation("org.example:thing:1.0.0")
            implementation("com.pantrixui.android:components:1.0.0-SNAPSHOT")
            """.trimIndent()
        assertEquals(expected, ReleaseText.coordinates(text, from = "1.0.0", to = "1.1.0"))
    }

    @Test
    fun a_release_names_the_unreleased_part_and_the_next_version_opens_a_new_one() {
        val released = ReleaseText.released(CHANGELOG, "Unreleased", "1.1.0", "2027-01-05")
        assertEquals(CHANGELOG.replace("## [Unreleased]", "## [1.1.0] - 2027-01-05"), released)
        val reopened = ReleaseText.reopened(released, "Unreleased")
        assertEquals(released.replace("## [1.1.0]", "## [Unreleased]\n\n## [1.1.0]"), reopened)
        assertEquals(reopened, ReleaseText.reopened(reopened, "Unreleased"))
    }

    @Test
    fun a_release_with_nothing_unreleased_or_one_that_is_out_is_turned_down() {
        val released = ReleaseText.released(CHANGELOG, "Unreleased", "1.1.0", "2027-01-05")
        assertFailsWith<IllegalArgumentException> {
            ReleaseText.released(released, "Unreleased", "1.2.0", "2027-02-01")
        }
        assertFailsWith<IllegalArgumentException> {
            ReleaseText.released(CHANGELOG, "Unreleased", "1.0.0", "2027-01-05")
        }
    }

    @Test
    fun the_notes_are_the_version_s_part_and_its_links_lead_to_the_repository() {
        val part = ReleaseText.partOf(CHANGELOG, "1.0.0")
        assertEquals("The first release ([promise](./CONTRIBUTING.md#compatibility)).", part)
        assertEquals(
            "The first release ([promise](https://example.org/blob/v1.0.0/CONTRIBUTING.md#compatibility)).",
            ReleaseText.ledTo(checkNotNull(part), "https://example.org/blob/v1.0.0")
        )
        assertNull(ReleaseText.partOf(CHANGELOG, "0.9.0"))
    }

    private companion object {
        val CHANGELOG =
            """
            # Changelog

            ## [Unreleased]

            ### Added

            - Something new.

            ## [1.0.0] - 2026-12-24

            The first release ([promise](./CONTRIBUTING.md#compatibility)).
            """.trimIndent() + "\n"
    }
}
