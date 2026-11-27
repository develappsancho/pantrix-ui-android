package com.pantrixui.android.plugins.quality

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** The line coverage the demo's overview shows: read from Kover's report, kept in a file, rounded to a tenth. */
class LineCoverageTest {
    /** The report's own counter stands after its packages; a package's, a class's and a method's come before it. */
    @Test
    fun the_report_s_own_counter_of_lines_is_read_and_not_a_package_s() {
        val report =
            """
            <?xml version="1.0" ?>
            <!DOCTYPE report PUBLIC "-//JACOCO//DTD Report 1.1//EN" "report.dtd">
            <report name="Kover Gradle Plugin XML report for :">
            <package name="com/pantrixui/android/foundation">
            <class name="com/pantrixui/android/foundation/Theme" sourcefilename="Theme.kt">
            <method name="theme" desc="()V" line="3">
            <counter type="LINE" missed="1" covered="2"/>
            </method>
            <counter type="LINE" missed="1" covered="2"/>
            </class>
            <counter type="INSTRUCTION" missed="4" covered="9"/>
            <counter type="LINE" missed="1" covered="2"/>
            </package>
            <counter type="INSTRUCTION" missed="23824" covered="445011"/>
            <counter type="LINE" missed="754" covered="38307"/>
            <counter type="CLASS" missed="16" covered="1738"/>
            </report>
            """.trimIndent()
        assertEquals(LineCoverage(covered = 38307, total = 39061), LineCoverage.ofReport(report))
    }

    @Test
    fun a_report_without_a_counter_of_its_lines_is_refused() {
        val report =
            """
            <report name="r">
            <package name="p"><counter type="LINE" missed="0" covered="1"/></package>
            </report>
            """.trimIndent()
        assertFailsWith<IllegalArgumentException> { LineCoverage.ofReport(report) }
    }

    @Test
    fun the_coverage_is_rounded_half_up_to_a_tenth_of_a_percent() {
        assertEquals(981, LineCoverage(covered = 38307, total = 39061).tenths)
        assertEquals(667, LineCoverage(covered = 2, total = 3).tenths)
        assertEquals(63, LineCoverage(covered = 1, total = 16).tenths, "6.25 percent")
        assertEquals(1000, LineCoverage(covered = 7, total = 7).tenths)
        assertEquals(0, LineCoverage(covered = 0, total = 7).tenths)
        assertEquals("98.1%", LineCoverage(covered = 38307, total = 39061).percent)
    }

    @Test
    fun what_is_written_is_read_back_and_says_where_it_comes_from() {
        val coverage = LineCoverage(covered = 38307, total = 39061)
        val text = coverage.written()
        assertEquals(coverage, LineCoverage.read(text))
        assertTrue(text.endsWith("\n38307 39061\n"), text)
        assertTrue(text.lines().dropLast(2).all { it.startsWith("# ") }, text)
        assertTrue("./gradlew :updateLineCoverage" in text, text)
    }

    @Test
    fun a_file_without_its_two_counts_says_how_they_are_written() {
        listOf("# A comment alone\n", "38307\n", "38307 all\n", "-1 7\n").forEach { text ->
            val refused = assertFailsWith<IllegalArgumentException>(text) { LineCoverage.read(text) }
            assertTrue(":updateLineCoverage" in refused.message.orEmpty(), refused.message)
        }
    }

    @Test
    fun more_covered_lines_than_lines_is_no_coverage() {
        assertFailsWith<IllegalArgumentException> { LineCoverage(covered = 8, total = 7) }
        assertFailsWith<IllegalArgumentException> { LineCoverage(covered = 0, total = 0) }
    }
}
