package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.psiUtil.collectDescendantsOfType

/**
 * Reports an automation tag, or the key a tag is made from, that is built from text a person reads: a label, a title,
 * a description. Text changes with the language and with every rewording, and the tests bound to the tag break with
 * it; a tag is made from `tagKey`, which no language changes.
 *
 * It looks at what is given to the functions that build tags and keys, and at what a call is given as its `tagKey`.
 *
 * @param config the rule's configuration. Its `tagFunctions` names the functions that build a tag or a key, and its
 *   `textNames` the names that hold text.
 */
class TagFromVisibleText(config: Config = Config.empty) : PantrixRule(
    config,
    description = "An automation tag is made from tagKey, never from text a person reads.",
    severity = Severity.Defect,
    debt = Debt.FIVE_MINS
) {
    private val tagFunctions: List<String> by lazy { valueOrDefault("tagFunctions", TAG_FUNCTIONS) }
    private val textNames: List<String> by lazy { valueOrDefault("textNames", TEXT_NAMES) }

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val name = expression.calleeName ?: return
        val sources = if (name in tagFunctions) {
            expression.valueArguments.mapNotNull { it.getArgumentExpression() } + listOfNotNull(expression.receiver)
        } else {
            listOfNotNull(expression.argumentNamed(TAG_KEY)?.getArgumentExpression())
        }
        val text = sources.firstNotNullOfOrNull(::textIn) ?: return
        report(
            text,
            "The tag is made from '${text.getReferencedName()}', which is text a person reads: a tag that changes " +
                "with the language breaks the tests bound to it. Make it from $TAG_KEY."
        )
    }

    private fun textIn(source: KtExpression): KtNameReferenceExpression? =
        (listOf(source).filterIsInstance<KtNameReferenceExpression>() + source.collectDescendantsOfType())
            .firstOrNull { it.getReferencedName() in textNames }

    private companion object {
        const val TAG_KEY = "tagKey"
        val TAG_FUNCTIONS = listOf(
            "rememberPantrixTestTag",
            "rememberPartTestTag",
            "rememberPartTestTagAsWritten",
            "derivedTagKey",
            "asTagKey",
            "pantrixTestTag"
        )
        val TEXT_NAMES = listOf(
            "text",
            "label",
            "title",
            "placeholder",
            "supportingText",
            "contentDescription",
            "message",
            "caption"
        )
    }
}
