package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtConstantExpression
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtPrefixExpression

/**
 * Reports a colour written into a component by its numbers, `Color(0xFFB3261E)`, outside the tokens and the styles. A
 * component's colours come from the theme's roles or from its own colours, which follow the brand, dark mode and high
 * contrast; a colour by numbers follows none of them.
 *
 * @param config the rule's configuration. Its `allowedPathPattern` names the files a colour may be written in: the
 *   tokens and the style files.
 */
class ColorOutsideTokens(config: Config = Config.empty) : PantrixRule(
    config,
    description = "A component's colours come from the theme or its own colours, not from numbers in its code.",
    severity = Severity.Defect,
    debt = Debt.TEN_MINS
) {
    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        if (expression.calleeName != COLOR) return
        val arguments = expression.valueArguments.mapNotNull { it.getArgumentExpression() }
        if (arguments.isEmpty() || !arguments.all { it.isNumber() } || expression.isInFileMatching(allowedPaths)) return
        report(
            expression,
            "${expression.text} is a colour written into the component: it follows neither the theme nor dark mode. " +
                "Take it from PantrixTheme.colors or from the component's colours."
        )
    }

    private fun KtExpression.isNumber(): Boolean = this is KtConstantExpression ||
        (this is KtPrefixExpression && operationToken == KtTokens.MINUS && baseExpression is KtConstantExpression)

    private companion object {
        const val COLOR = "Color"
    }
}
