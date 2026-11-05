package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtElement
import org.jetbrains.kotlin.psi.KtImportDirective

/**
 * Reports a Compose Foundation text primitive, `BasicText`, `BasicTextField` or `BasicSecureTextField`, used by an
 * import or a fully qualified name in place of the Pantrix wrapper that carries its contract: line height, text scale,
 * right-to-left layout, the accessibility target.
 *
 * @param config the rule's configuration. Its `allowedPathPattern` names the files that may use a primitive: the
 *   wrappers' own.
 */
class NoFoundationPrimitive(config: Config = Config.empty) : PantrixRule(
    config,
    description = "Components do not use a Foundation text primitive directly; a Pantrix wrapper is written first.",
    severity = Severity.Defect,
    debt = Debt.TEN_MINS
) {
    override fun visitImportDirective(importDirective: KtImportDirective) {
        super.visitImportDirective(importDirective)
        importDirective.importedFqName?.asString()?.let { check(importDirective, it) }
    }

    override fun visitDotQualifiedExpression(expression: KtDotQualifiedExpression) {
        super.visitDotQualifiedExpression(expression)
        val outer = expression.parent as? KtDotQualifiedExpression
        if (outer?.receiverExpression == expression || expression.isInImportOrPackage) return
        check(expression, expression.qualifiedText('('))
    }

    private fun check(
        element: KtElement,
        path: String
    ) {
        val wrapper = WRAPPERS[path] ?: return
        if (element.isInFileMatching(allowedPaths)) return
        report(
            element,
            "'${path.substringAfterLast('.')}' is used directly: use $wrapper. Without the wrapper, the contract the " +
                "primitive carries (line height, text scale, right-to-left layout, the accessibility target) is lost " +
                "without a word."
        )
    }

    private companion object {
        val WRAPPERS = mapOf(
            "androidx.compose.foundation.text.BasicText" to "PantrixText",
            "androidx.compose.foundation.text.BasicTextField" to "PantrixTextField",
            "androidx.compose.foundation.text.BasicSecureTextField" to "PantrixSecureTextField"
        )
    }
}
