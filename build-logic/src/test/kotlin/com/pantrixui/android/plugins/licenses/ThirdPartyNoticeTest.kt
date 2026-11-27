package com.pantrixui.android.plugins.licenses

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A jar's notice of what it bundles, read against what it bundles, from a notice written here by hand. */
class ThirdPartyNoticeTest {
    private val text =
        """
        # Third-party software

        The texts of the licences are in `META-INF/licenses/`, and Kotlin's `kotlin.io:x` is no module.

        ## Kotlin

        The Apache License 2.0.

        - `org.jetbrains.kotlin:kotlin-stdlib`

        ## SLF4J

        The MIT License: `META-INF/licenses/org.slf4j/slf4j-api/LICENSE.txt`.

        - `org.slf4j:slf4j-api`
        - `org.slf4j:slf4j-nop`
        """.trimIndent()

    private val notice = ThirdPartyNotice("ai/mcp/licenses/THIRD-PARTY.md", text)

    private val bundled = listOf(
        "org.slf4j:slf4j-api:2.0.18",
        "org.jetbrains.kotlin:kotlin-stdlib:2.4.21",
        "org.slf4j:slf4j-nop:2.0.18"
    )

    private val held = setOf("META-INF/licenses/org.slf4j/slf4j-api/LICENSE.txt")

    @Test
    fun the_lists_name_the_modules_and_the_texts_are_the_paths_under_meta_inf_licenses() {
        assertEquals(
            listOf("org.jetbrains.kotlin:kotlin-stdlib", "org.slf4j:slf4j-api", "org.slf4j:slf4j-nop"),
            notice.modules
        )
        assertEquals(listOf("META-INF/licenses/org.slf4j/slf4j-api/LICENSE.txt"), notice.texts)
    }

    @Test
    fun a_notice_that_names_what_the_jar_bundles_and_holds_has_no_problem() {
        assertEquals(emptyList(), notice.problems(bundled, held))
    }

    @Test
    fun a_module_no_list_names_a_listed_module_not_bundled_and_a_text_not_held_are_named() {
        val problems = notice.problems(
            bundled = listOf(
                "org.jetbrains.kotlin:kotlin-stdlib:2.4.21",
                "org.slf4j:slf4j-api:2.0.18",
                "io.ktor:ktor-io-jvm:3.5.1"
            ),
            held = emptySet()
        )
        assertEquals(
            listOf(
                "ai/mcp/licenses/THIRD-PARTY.md: `io.ktor:ktor-io-jvm` is bundled into the jar, and no list names " +
                    "it: its library's section says its licence and lists `io.ktor:ktor-io-jvm`",
                "ai/mcp/licenses/THIRD-PARTY.md: `org.slf4j:slf4j-nop` is not bundled into the jar: its item goes, " +
                    "or the module is taken out of it",
                "ai/mcp/licenses/THIRD-PARTY.md: `META-INF/licenses/org.slf4j/slf4j-api/LICENSE.txt` is not in the " +
                    "jar: the text is written beside the notice, under the same path after `META-INF/licenses/`, or " +
                    "the jar that holds it is bundled"
            ),
            problems
        )
    }

    @Test
    fun the_jar_s_copy_lists_each_module_it_bundles_with_its_version() {
        val written = notice.written(bundled)
        assertTrue(written.startsWith(text), written)
        assertEquals(
            listOf(
                "## In this jar",
                "",
                "The modules this jar bundles, with their versions:",
                "",
                "- `org.jetbrains.kotlin:kotlin-stdlib:2.4.21`",
                "- `org.slf4j:slf4j-api:2.0.18`",
                "- `org.slf4j:slf4j-nop:2.0.18`"
            ),
            written.lines().dropWhile { !it.startsWith("## In") }.dropLastWhile { it.isEmpty() }
        )
    }

    @Test
    fun a_jar_s_licences_are_its_licence_and_notice_files_where_it_keeps_them_each_given_a_place_of_its_own() {
        listOf("META-INF/LICENSE", "META-INF/LICENSE.txt", "META-INF/NOTICE", "LICENSE", "COPYING.md", "LICENCE")
            .forEach { assertTrue(ThirdPartyNotice.isLicense(it), it) }
        listOf("META-INF/MANIFEST.MF", "META-INF/maven/x/LICENSE", "io/ktor/License.class", "META-INF/license.txt")
            .forEach { assertFalse(ThirdPartyNotice.isLicense(it), it) }
        assertEquals(
            "META-INF/licenses/org.slf4j/slf4j-api/LICENSE.txt",
            ThirdPartyNotice.placeOf("org.slf4j:slf4j-api:2.0.18", "META-INF/LICENSE.txt")
        )
    }
}
