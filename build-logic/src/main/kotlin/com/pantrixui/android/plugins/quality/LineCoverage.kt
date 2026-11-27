package com.pantrixui.android.plugins.quality

import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

/**
 * The library's line coverage as the demo's overview shows it: what Kover's report of the merged modules counts,
 * measured by the tests that run on Robolectric.
 *
 * It is kept in [FILE_NAME] at the root, as the ABI dumps and the size budgets are kept beside their modules: the
 * demo's build reads it without running every test, and a change of it arrives as a line in a diff.
 *
 * @property covered the lines the tests ran.
 * @property total all the lines the report counts.
 */
internal data class LineCoverage(
    val covered: Int,
    val total: Int
) {
    init {
        require(total > 0 && covered in 0..total) { "$covered covered lines of $total" }
    }

    /** The coverage in tenths of a percent, rounded half up: 843 is 84.3 percent. */
    val tenths: Int = ((covered * TENTHS_IN_ALL * 2 + total) / (total * 2L)).toInt()

    /** The coverage as Kover's log writes it: `84.3%`. */
    val percent: String = "${tenths / 10}.${tenths % 10}%"

    /** The text of [FILE_NAME]: what it is and where it comes from, then the two counts. */
    fun written(): String = HEADER + "$covered $total\n"

    companion object {
        /** The file, at the root, that holds the coverage. */
        const val FILE_NAME = "line-coverage.txt"

        /** A percent's tenths in a whole: what [tenths] counts. */
        private const val TENTHS_IN_ALL = 1000L

        private val HEADER = """
            |# The library's line coverage: the lines its tests ran, and all its lines.
            |# Written by ./gradlew :updateLineCoverage from Kover's report of the merged modules, which measures the
            |# tests that run on Robolectric. The demo's overview shows it.
            |
        """.trimMargin()

        /** The coverage [text] says, as [written] writes it: its first line that is not a comment. */
        fun read(text: String): LineCoverage {
            val line = text.lineSequence().map(String::trim).firstOrNull { it.isNotEmpty() && !it.startsWith("#") }
            val counts = line?.split(Regex("\\s+"))?.map { it.toIntOrNull() ?: -1 }.orEmpty()
            require(counts.size == 2 && counts.all { it >= 0 }) {
                "$FILE_NAME has no line of two counts, the covered lines and all of them: run ./gradlew " +
                    ":updateLineCoverage"
            }
            return LineCoverage(covered = counts[0], total = counts[1])
        }

        /**
         * The line coverage of a whole Kover report in its XML form, [xml]: the counter of lines that stands in the
         * report itself, not one of a package's, a class's or a method's.
         */
        fun ofReport(xml: String): LineCoverage {
            val factory = DocumentBuilderFactory.newInstance().apply {
                // The report names its DTD, which is not beside it: it is read without one.
                setFeature(LOAD_EXTERNAL_DTD, false)
            }
            val report = factory.newDocumentBuilder().parse(InputSource(StringReader(xml))).documentElement
            val nodes = report.childNodes
            val lines = (0 until nodes.length).map(nodes::item)
                .filterIsInstance<Element>()
                .singleOrNull { it.tagName == "counter" && it.getAttribute("type") == "LINE" }
            requireNotNull(lines) { "The report has no counter of its lines" }
            val covered = lines.getAttribute("covered").toInt()
            return LineCoverage(covered = covered, total = covered + lines.getAttribute("missed").toInt())
        }

        private const val LOAD_EXTERNAL_DTD = "http://apache.org/xml/features/nonvalidating/load-external-dtd"
    }
}
