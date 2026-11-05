package com.pantrixui.android.plugins.parity

/**
 * The comparison of this library's ABI with the Compose Multiplatform library's, apart from Gradle so that it can be
 * tested (docs/JETPACK_COMPOSE_LIBRARY.md, 6).
 *
 * The Compose Multiplatform library's dump is first written in this library's names ([toAndroidNames]). Then:
 *
 * - a declaration it has and this library has not is **missing**: a part not yet written, and the work still to do. It
 *   fails the check only in a package the module has declared complete.
 * - a declaration this library has and it has not is **extra**: a mistake, or a known difference.
 *
 * A known difference is a line of the module's `parity/known-differences.txt` that names a declaration and says why;
 * a known difference that matches nothing any more is stale, and fails the check too, so that the list stays true.
 */
internal object Parity {
    /** The packages of the Compose Multiplatform library, in a dump's form, and where this library has them. */
    const val CMP_ROOT: String = "com/pantrixui/"
    const val ANDROID_ROOT: String = "com/pantrixui/android/"

    /**
     * [dump], the Compose Multiplatform library's, written with this library's names: its packages, and the classes of
     * its Android files.
     *
     * The other library keeps a top-level declaration of its Android source set in a file named `X.android.kt`, and
     * the JVM puts it in a class `X_androidKt`. This library is an Android library alone and names its files `X.kt`:
     * such a class is read as `XKt`, and where the other library has an `XKt` of its common code too, the two are one
     * class here.
     */
    fun toAndroidNames(dump: String): String = dump.replace(CMP_ROOT, ANDROID_ROOT).replace(ANDROID_FILE, "$1Kt")

    /** The class of a top-level declaration of the other library's Android source set: `PlatformDetection_androidKt`. */
    private val ANDROID_FILE = Regex("([A-Za-z0-9]+)_androidKt\\b")

    /**
     * How [actual], this library's dump, stands against [expected], the Compose Multiplatform library's already in this
     * library's packages, with the module's [known] differences and the packages it has declared [complete].
     */
    fun compare(
        expected: AbiDump,
        actual: AbiDump,
        known: KnownDifferences,
        complete: Set<String>
    ): ParityReport {
        val wanted = expected.declarations
        val have = actual.declarations
        val missing = wanted.filterKeys { it !in have }.values.toList()
        val extra = have.filterKeys { it !in wanted }.values.toList()
        val explained = (missing + extra).filter { known.covers(it) }
        val used = known.entries.filter { entry -> (missing + extra).any { entry.covers(it) } }
        return ParityReport(
            written = wanted.size - missing.size,
            total = wanted.size,
            missing = missing.filter { !known.covers(it) },
            extra = extra.filter { !known.covers(it) },
            explained = explained,
            stale = known.entries - used.toSet(),
            complete = complete
        )
    }
}

/**
 * What [Parity.compare] found.
 *
 * @property written how many of the Compose Multiplatform library's declarations this library has.
 * @property total how many it has in all.
 * @property missing the declarations still to write, the known differences left out.
 * @property extra the declarations this library has and the other has not, the known differences left out.
 * @property explained the differences a known difference accounts for.
 * @property stale the known differences that account for none.
 * @property complete the packages declared complete, where nothing may be missing.
 */
internal class ParityReport(
    val written: Int,
    val total: Int,
    val missing: List<Declaration>,
    val extra: List<Declaration>,
    val explained: List<Declaration>,
    val stale: List<KnownDifference>,
    val complete: Set<String>
) {
    /** What is missing in a package declared complete: a package is complete with all the packages under it. */
    val missingWhereComplete: List<Declaration>
        get() = missing.filter { declaration ->
            complete.any { declaration.packageName == it || declaration.packageName.startsWith("$it.") }
        }

    /** Whether the check fails: anything extra, a known difference that is stale, or a gap in a complete package. */
    val fails: Boolean
        get() = extra.isNotEmpty() || stale.isNotEmpty() || missingWhereComplete.isNotEmpty()

    /** The report, for a person: the summary, then what fails, then the work still to do, by package. */
    fun text(module: String): String = buildString {
        appendLine("Parity of $module with Pantrix UI's Compose Multiplatform library")
        appendLine("$written of $total declarations written, ${missing.size} still to write, ${explained.size} known differences.")
        section("Missing in a package declared complete", missingWhereComplete.map { it.key })
        section("Extra: in this library and not in the other", extra.map { it.key })
        section("Stale known differences: they match nothing", stale.map { it.line })
        missing.groupBy { it.packageName }.toSortedMap().forEach { (pkg, declarations) ->
            section("Still to write in $pkg", declarations.map { it.key })
        }
    }

    private fun StringBuilder.section(title: String, lines: List<String>) {
        if (lines.isEmpty()) return
        appendLine()
        appendLine("$title (${lines.size}):")
        lines.forEach { appendLine("  $it") }
    }
}

/**
 * A module's known differences: each line names a class (`com/pantrixui/android/foundation/Foo`), or a member of one
 * (`com/pantrixui/android/foundation/Foo :: public static final fun bar ()V`), and says why after ` # `. A line
 * without a reason is refused: a difference is a decision, and its reason is part of it. Blank lines and lines that
 * start with `#` are comments.
 *
 * A `*` in either part stands for any run of characters, so that one decision that reaches many classes is one line:
 * `* :: *Lcom/pantrixui/android/foundation/platform/PlatformType;* # …` is every member that takes or gives a
 * platform, in every class.
 */
internal class KnownDifferences(
    val entries: List<KnownDifference>
) {
    /** Whether one of the entries accounts for [declaration]. */
    fun covers(declaration: Declaration): Boolean = entries.any { it.covers(declaration) }

    companion object {
        const val FILE: String = "parity/known-differences.txt"

        /** The entries of [text]; an entry without a reason fails with its line. */
        fun parse(text: String): KnownDifferences = KnownDifferences(
            text.lines().map(String::trim).filter { it.isNotEmpty() && !it.startsWith("#") }.map { line ->
                val reason = line.substringAfter(" # ", "").trim()
                require(reason.isNotEmpty()) { "A known difference says why after \" # \": $line" }
                val subject = line.substringBefore(" # ").trim()
                KnownDifference(
                    owner = subject.substringBefore(" :: ").trim(),
                    member = subject.substringAfter(" :: ", "").trim().ifEmpty { null },
                    line = line
                )
            }
        )
    }
}

/**
 * A line of [KnownDifferences]: a class, all of whose declarations it accounts for, or one [member] of it. Either may
 * hold `*`, any run of characters.
 *
 * @property owner the class's name, in a dump's form.
 * @property member the member's line, or null for the whole class.
 * @property line the line as the file writes it, reason and all.
 */
internal data class KnownDifference(
    val owner: String,
    val member: String?,
    val line: String
) {
    private val ownerPattern = patternOf(owner)
    private val memberPattern = member?.let(::patternOf)

    /** Whether it accounts for [declaration]. A member's line accounts for no class's own line. */
    fun covers(declaration: Declaration): Boolean {
        if (!ownerPattern.matches(declaration.owner)) return false
        if (memberPattern == null) return true
        val declared = declaration.member ?: return false
        return memberPattern.matches(declared)
    }

    private fun patternOf(text: String): Regex = Regex(text.split('*').joinToString(".*") { Regex.escape(it) })
}

/** The packages a module has declared complete: one a line, in a Kotlin package's form, `#` starting a comment. */
internal object CompletePackages {
    const val FILE: String = "parity/complete.txt"

    fun parse(text: String): Set<String> =
        text.lines().map { it.substringBefore('#').trim() }.filter { it.isNotEmpty() }.toSet()
}
