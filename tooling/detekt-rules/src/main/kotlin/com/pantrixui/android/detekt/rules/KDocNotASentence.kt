package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.kdoc.psi.api.KDoc
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.psiUtil.collectDescendantsOfType

/**
 * Reports a KDoc whose summary, its first paragraph, is not a sentence: it starts with a small letter or ends without
 * a full stop. KDoc says in full sentences what something is for, and a heading or a fragment does neither.
 *
 * A summary may start with code, a link or a quotation, and with a name written with a small letter, such as `iOS`; it
 * may end with a colon that a list follows.
 *
 * @param config the rule's configuration. Its `lowerCaseWords` names the words a sentence may start with in small
 *   letters.
 */
class KDocNotASentence(config: Config = Config.empty) : PantrixRule(
    config,
    description = "A KDoc's summary is a sentence: a capital letter at its start and a full stop at its end.",
    severity = Severity.Style,
    debt = Debt.FIVE_MINS
) {
    private val lowerCaseWords: List<String> by lazy { valueOrDefault("lowerCaseWords", LOWER_CASE_WORDS) }

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)
        file.collectDescendantsOfType<KDoc>().forEach { doc ->
            val summary = summaryOf(doc.text) ?: return@forEach
            if (opensASentence(summary) && closesASentence(summary)) return@forEach
            report(
                doc,
                "The KDoc's summary is not a sentence: \"${summary.take(QUOTED)}\". KDoc says in full sentences what " +
                    "something is for."
            )
        }
    }

    private fun opensASentence(summary: String): Boolean {
        val first = summary.first()
        return first.isUpperCase() || first.isDigit() || first in OPENINGS || lowerCaseWords.any(summary::startsWith)
    }

    private fun closesASentence(summary: String): Boolean = summary.trimEnd(*CLOSINGS).lastOrNull() in ENDINGS

    /** The first paragraph of a KDoc: its lines up to a blank one, a tag or a block of code; null where it has none. */
    private fun summaryOf(kdoc: String): String? = kdoc.removePrefix("/**").removeSuffix("*/").lines()
        .map { it.trim().removePrefix("*").trim() }
        .dropWhile { it.isEmpty() }
        .takeWhile { it.isNotEmpty() && !it.startsWith("@") && !it.startsWith(FENCE) }
        .joinToString(" ")
        .trim()
        .ifEmpty { null }

    private companion object {
        const val FENCE = "```"
        const val QUOTED = 80
        val OPENINGS = setOf('`', '[', '"', '\'', '(', '“', '‘')
        val CLOSINGS = charArrayOf(')', ']', '`', '"', '\'', '”', '’')
        val ENDINGS = setOf('.', '!', '?', ':')
        val LOWER_CASE_WORDS = listOf("iOS", "iPadOS", "macOS", "watchOS", "tvOS", "visionOS", "iPhone", "iPad")
    }
}
