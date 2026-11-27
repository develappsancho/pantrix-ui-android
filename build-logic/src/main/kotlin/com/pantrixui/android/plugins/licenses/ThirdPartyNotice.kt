package com.pantrixui.android.plugins.licenses

/**
 * The notice of the other projects' code a jar that runs by itself bundles, read against what the jar bundles.
 *
 * The notice is written by hand, in Markdown: a section for each library, which says its licence, with the path under
 * `META-INF/licenses` of a licence's text that the jar carries for it, and lists its modules, one `group:artifact` in
 * code a list item. The jar's own copy has, after it, each module the jar bundles with its version.
 *
 * @param path where the notice stands, from the root of the repository: what its problems name it by.
 * @param text what it says.
 */
internal class ThirdPartyNotice(
    private val path: String,
    private val text: String
) {
    /** The modules the notice's lists name, `org.slf4j:slf4j-api`, in its order. */
    val modules: List<String> = text.lines()
        .filter { it.trimStart().startsWith(ITEM) }
        .flatMap { item -> spansOf(item).filter { MODULE.matches(it) } }

    /**
     * The texts the notice says the jar carries, by their paths in it: `META-INF/licenses/org.slf4j/…`. The folder
     * they stand in, `META-INF/licenses/`, is none of them.
     */
    val texts: List<String> = spansOf(text).filter { it.startsWith(LICENSES) && !it.endsWith("/") }

    /**
     * What is wrong with the notice for a jar that bundles [bundled], `group:artifact:version` each, and holds the
     * texts [held] under `META-INF/licenses`: a module the jar bundles and no list names, a module a list names and the
     * jar does not bundle, and a text the notice names and the jar does not hold.
     */
    fun problems(
        bundled: List<String>,
        held: Set<String>
    ): List<String> {
        val inJar = bundled.map { it.substringBeforeLast(':') }.toSet()
        val named = modules.toSet()
        return inJar.filter { it !in named }.sorted().map { module ->
            "$path: `$module` is bundled into the jar, and no list names it: its library's section says its licence " +
                "and lists `$module`"
        } + modules.filter { it !in inJar }.map { module ->
            "$path: `$module` is not bundled into the jar: its item goes, or the module is taken out of it"
        } + texts.filter { it !in held }.map { text ->
            "$path: `$text` is not in the jar: the text is written beside the notice, under the same path after " +
                "`$LICENSES`, or the jar that holds it is bundled"
        }
    }

    /** The notice as the jar carries it: [text], and after it each module of [bundled] with its version. */
    fun written(bundled: List<String>): String = buildString {
        append(text.trimEnd())
        appendLine()
        appendLine()
        appendLine("## $IN_THE_JAR")
        appendLine()
        appendLine("The modules this jar bundles, with their versions:")
        appendLine()
        bundled.sorted().forEach { appendLine("- `$it`") }
    }

    companion object {
        /** Where the jar carries the licences' texts: `META-INF/licenses/<group>/<name>/<file>`. */
        const val LICENSES = "META-INF/licenses/"

        /** Where the jar carries the notice. */
        const val NOTICE = "META-INF/THIRD-PARTY.md"

        /** The section of the jar's copy that lists the modules it bundles with their versions. */
        const val IN_THE_JAR = "In this jar"

        private const val ITEM = "- "

        /** A module as a list item names it: `group:artifact`. */
        private val MODULE = Regex("""[\w.-]+:[\w.-]+""")

        private val SPAN = Regex("""`([^`]+)`""")

        /**
         * A licence or a notice of a jar: a file whose name starts with `LICENSE`, `LICENCE`, `NOTICE` or `COPYING`, at
         * its root or in its `META-INF`, as the patterns of [BundleLicensesTask.LICENSE_FILES] find them.
         */
        private val LICENSE = Regex("""(META-INF/)?(LICENSE|LICENCE|NOTICE|COPYING)[^/]*""")

        /** Whether [entry], a path in a jar, is a licence or a notice of the jar. */
        fun isLicense(entry: String): Boolean = LICENSE.matches(entry)

        /**
         * Where the jar that bundles [module], `group:artifact:version`, carries its licence or notice [entry]:
         * `META-INF/licenses/<group>/<artifact>/<file>`, so that no two jars' `META-INF/LICENSE` stand in one place.
         */
        fun placeOf(
            module: String,
            entry: String
        ): String {
            val (group, artifact) = module.split(':')
            return "$LICENSES$group/$artifact/${entry.substringAfterLast('/')}"
        }

        private fun spansOf(text: String): List<String> = SPAN.findAll(text).map { it.groupValues[1] }.toList()
    }
}
