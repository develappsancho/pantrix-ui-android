package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtElement
import org.jetbrains.kotlin.psi.KtImportDirective
import org.jetbrains.kotlin.psi.KtUserType

/**
 * Reports Compose Material in the library or the demo, by an import, a fully qualified name or a type: Pantrix is built
 * on Compose Foundation, and Material is a dependency of the Material 3 bridge alone.
 *
 * @param config the rule's configuration.
 */
class NoMaterialImport(config: Config = Config.empty) : PantrixRule(
    config,
    description = "Pantrix is built on Compose Foundation; Material is not one of its dependencies.",
    severity = Severity.Defect,
    debt = Debt.FIVE_MINS
) {
    override fun visitImportDirective(importDirective: KtImportDirective) {
        super.visitImportDirective(importDirective)
        importDirective.importedFqName?.asString()?.let { check(importDirective, it) }
    }

    override fun visitDotQualifiedExpression(expression: KtDotQualifiedExpression) {
        super.visitDotQualifiedExpression(expression)
        // A name such as androidx.compose.material3.Text is a chain of these: only the outermost is read.
        val outer = expression.parent as? KtDotQualifiedExpression
        if (outer?.receiverExpression == expression || expression.isInImportOrPackage) return
        check(expression, expression.qualifiedText('('))
    }

    override fun visitUserType(type: KtUserType) {
        super.visitUserType(type)
        if (type.parent is KtUserType || type.isInImportOrPackage) return
        check(type, type.qualifiedText('<'))
    }

    private fun check(
        element: KtElement,
        path: String
    ) {
        val pkg = MATERIAL.firstOrNull { isIn(path, it) } ?: return
        report(element, "'$path' comes from Material ($pkg). Use Pantrix's own components: the library does not resolve Material.")
    }

    private companion object {
        /** Material's packages, in Google's Compose: a name in one of them, or below it, is Material's. */
        val MATERIAL = listOf("androidx.compose.material", "androidx.compose.material3")
    }
}
