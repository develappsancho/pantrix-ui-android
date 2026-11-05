package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtElement
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtReferenceExpression

/**
 * Reports layout that keeps to the left and the right in every language: `absolutePadding`, `absoluteOffset`,
 * `AbsoluteAlignment` and `Arrangement.Absolute`. Where a language is written from the right, what such layout puts at
 * the start lands at the end; padding, offsets, alignment and arrangement by start and end follow the language.
 *
 * Where a side is fixed on purpose, as a document laid out from the left is in every language, a suppression says so
 * with its reason.
 *
 * @param config the rule's configuration.
 */
class FixedSideLayout(config: Config = Config.empty) : PantrixRule(
    config,
    description = "Layout follows the language's direction: start and end, not left and right.",
    severity = Severity.Defect,
    debt = Debt.FIVE_MINS
) {
    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        expression.calleeName?.takeIf { it in FIXED_SIDE_CALLS }?.let { reportFixed(expression, it) }
    }

    override fun visitReferenceExpression(expression: KtReferenceExpression) {
        super.visitReferenceExpression(expression)
        if (expression !is KtNameReferenceExpression || expression.isInImportOrPackage) return
        when (expression.getReferencedName()) {
            ABSOLUTE_ALIGNMENT -> {
                reportFixed(expression, ABSOLUTE_ALIGNMENT)
            }

            ABSOLUTE -> {
                val qualified = expression.parent as? KtDotQualifiedExpression
                if (qualified?.selectorExpression == expression && qualified.receiverExpression.text == ARRANGEMENT) {
                    reportFixed(qualified, "$ARRANGEMENT.$ABSOLUTE")
                }
            }
        }
    }

    private fun reportFixed(
        element: KtElement,
        what: String
    ) {
        report(
            element,
            "$what keeps to the left and the right in every language: where a language is written from the right, it " +
                "lands on the wrong side. Lay it out by start and end, or say in a suppression why the side is fixed."
        )
    }

    private companion object {
        const val ABSOLUTE_ALIGNMENT = "AbsoluteAlignment"
        const val ABSOLUTE = "Absolute"
        const val ARRANGEMENT = "Arrangement"
        val FIXED_SIDE_CALLS = setOf("absolutePadding", "absoluteOffset")
    }
}
