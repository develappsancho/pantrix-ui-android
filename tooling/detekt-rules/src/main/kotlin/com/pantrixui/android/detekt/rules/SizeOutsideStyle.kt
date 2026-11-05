package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.com.intellij.psi.PsiElement
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtConstantExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtPrefixExpression
import org.jetbrains.kotlin.psi.KtProperty

/**
 * Reports a size written into a component as a literal, `12.dp` or `14.sp`, outside its style. A component's sizes live
 * in its style, where each platform has its own and a call can give its own, or in the tokens; a literal in the middle
 * of a component's code is neither.
 *
 * A literal that is the whole value of a named constant, `private val GRIP_WIDTH = 4.dp`, is a size of the component's
 * own geometry, named where it is decided, and is left alone; so are 0 and 1, the hairline.
 *
 * @param config the rule's configuration. Its `allowedPathPattern` names the files a size may be written in: the style
 *   files and the tokens. Its `units` names the units it looks for.
 */
class SizeOutsideStyle(config: Config = Config.empty) : PantrixRule(
    config,
    description = "A component's sizes live in its style or in a named constant, not in a literal in its code.",
    severity = Severity.Style,
    debt = Debt.TEN_MINS
) {
    private val units: List<String> by lazy { valueOrDefault("units", listOf("dp", "sp")) }

    override fun visitDotQualifiedExpression(expression: KtDotQualifiedExpression) {
        super.visitDotQualifiedExpression(expression)
        val unit = (expression.selectorExpression as? KtNameReferenceExpression)?.getReferencedName() ?: return
        if (unit !in units) return
        val number = expression.receiverExpression as? KtConstantExpression ?: return
        val value = number.text.filterNot { it == '_' }.trimEnd('f', 'F').toDoubleOrNull() ?: return
        if (value == 0.0 || value == 1.0) return
        if (expression.isInFileMatching(allowedPaths) || isNamedConstant(expression)) return
        report(
            expression,
            "${expression.text} is a size written into the component: it follows neither the density nor a style. Put " +
                "it in the component's style, or name it as a constant of the component's geometry."
        )
    }

    /** Whether the size is the whole value of a property that is not a local one, a minus sign before it allowed. */
    private fun isNamedConstant(expression: KtDotQualifiedExpression): Boolean {
        val parent = expression.parent
        val value: PsiElement = if (parent is KtPrefixExpression && parent.operationToken == KtTokens.MINUS) parent else expression
        val property = value.parent as? KtProperty ?: return false
        return property.initializer == value && !property.isLocal
    }
}
