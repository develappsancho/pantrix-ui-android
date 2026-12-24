package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression

/**
 * Reports what a chart draws that the file of the chart does not keep. One drawing makes the screen, the PNG and the
 * vector file, and the vector file keeps paths, fills, lines, clips and straight runs of colour: a text drawn by
 * `drawText` is not in it, nor is an image, a layer drawn as one or a round run of colour. A chart's text goes through
 * `drawWords`.
 *
 * @param config the rule's configuration. Its `allowedPathPattern` names the files that may draw by them: the export
 *   itself. The rule is for the library's charts, so its `includes` names their folder.
 */
class DrawnPastTheFile(config: Config = Config.empty) : PantrixRule(
    config,
    description = "What a chart draws is kept in the file it is taken out as.",
    severity = Severity.Defect,
    debt = Debt.TEN_MINS
) {
    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val name = expression.calleeName ?: return
        val instead = NOT_KEPT[name] ?: return
        if (expression.isInFileMatching(allowedPaths)) return
        report(expression, "'$name' draws what a chart's vector file does not keep: $instead.")
    }

    private companion object {
        const val NO_WAY = "the picture has to say it in paths, or the file's writers have to learn it first"

        /** The calls whose drawing is not in the file, each with what to do instead. */
        val NOT_KEPT = mapOf(
            "drawText" to "a text goes through `drawWords`",
            "drawImage" to NO_WAY,
            "saveLayer" to NO_WAY,
            "radialGradient" to NO_WAY,
            "sweepGradient" to NO_WAY
        )
    }
}
