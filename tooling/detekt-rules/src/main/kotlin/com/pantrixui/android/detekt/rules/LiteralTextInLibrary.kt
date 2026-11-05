package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtBinaryExpression
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtNameReferenceExpression

/**
 * Reports text a person reads or hears that is written into a library component as a literal: the same in every
 * language, and so English for a reader of any other. What a component says comes from `PantrixStrings`.
 *
 * It looks at the text given to a Pantrix component, by the name of a text parameter or as the first argument of a
 * component that takes its text first, and at the text a component gives its semantics: its description, its state,
 * its pane's title. A name for tools, such as an animation's label, is not read by a person and is left alone.
 *
 * @param config the rule's configuration. Its `textParameters` names the parameters that take text, and its
 *   `textFirst` the components whose first argument is their text.
 */
class LiteralTextInLibrary(config: Config = Config.empty) : PantrixRule(
    config,
    description = "What a component says comes from PantrixStrings, not from a literal.",
    severity = Severity.Defect,
    debt = Debt.TEN_MINS
) {
    private val textParameters: List<String> by lazy { valueOrDefault("textParameters", TEXT_PARAMETERS) }
    private val textFirst: List<String> by lazy { valueOrDefault("textFirst", TEXT_FIRST) }

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val name = expression.calleeName?.takeIf(COMPONENT::matches) ?: return
        expression.valueArguments.forEachIndexed { index, argument ->
            val parameter = argument.getArgumentName()?.asName?.asString()
            val isText = parameter in textParameters || (parameter == null && index == 0 && name in textFirst)
            if (isText) argument.getArgumentExpression()?.let(::check)
        }
    }

    override fun visitBinaryExpression(expression: KtBinaryExpression) {
        super.visitBinaryExpression(expression)
        if (expression.operationToken != KtTokens.EQ) return
        val property = (expression.left as? KtNameReferenceExpression)?.getReferencedName() ?: return
        if (property in SEMANTICS) expression.right?.let(::check)
    }

    private fun check(expression: KtExpression) {
        val text = expression.literalText ?: return
        if (text.none(Char::isLetter)) return
        report(
            expression,
            "\"$text\" is text a person reads or hears, written into the library: it is the same in every language. " +
                "Take it from PantrixStrings."
        )
    }

    private companion object {
        val COMPONENT = Regex("""Pantrix[A-Z]\w*""")
        val SEMANTICS = setOf("contentDescription", "stateDescription", "paneTitle")
        val TEXT_PARAMETERS = listOf(
            "text",
            "label",
            "title",
            "placeholder",
            "supportingText",
            "contentDescription",
            "message",
            "actionLabel"
        )
        val TEXT_FIRST = listOf("PantrixText", "PantrixAutoText", "PantrixButton", "PantrixLink", "PantrixMenuItem")
    }
}
