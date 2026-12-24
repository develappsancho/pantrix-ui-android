package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtNamedDeclaration
import org.jetbrains.kotlin.psi.KtTypeReference

/**
 * Reports a member of a strings pack that is not a word. A strings pack holds words; a setting, such as a clock of 24
 * hours or the day a week starts on, is a component's parameter or a locale's, and a strings function takes the choice
 * as an argument.
 *
 * A word is a `String`, a list of them, or a pack of words of its own, a type whose name ends in `Words` or `Strings`.
 * A public function of the pack returns a `String`, or a pack like it, as a copy with other words is.
 *
 * @param config the rule's configuration. Its `classNames` names the strings packs: `PantrixStrings`.
 */
class SettingInStrings(config: Config = Config.empty) : PantrixRule(
    config,
    description = "A strings pack holds words only; a setting is a component's parameter.",
    severity = Severity.Maintainability,
    debt = Debt.TWENTY_MINS
) {
    private val classNames: List<String> by lazy { valueOrDefault("classNames", listOf("PantrixStrings")) }

    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)
        val pack = klass.name?.takeIf { it in classNames } ?: return
        klass.primaryConstructorParameters.filter { it.hasValOrVar() && it.isPublic }.forEach { check(pack, it, it.typeReference) }
        klass.body?.properties.orEmpty().filter { it.isPublic }.forEach { check(pack, it, it.typeReference) }
        val own = klass.body?.functions.orEmpty().filter { it.isPublic && !it.hasModifier(KtTokens.OVERRIDE_KEYWORD) }
        own.forEach { function ->
            val type = function.typeReference ?: return@forEach
            if (type.written() !in setOf("String", pack)) report(function, "$pack.${function.name} returns ${type.text}")
        }
    }

    private fun check(
        pack: String,
        member: KtNamedDeclaration,
        type: KtTypeReference?
    ) {
        if (type == null || type.isWord()) return
        report(member, "$pack.${member.name} is a ${type.text}")
    }

    private fun report(
        member: KtNamedDeclaration,
        what: String
    ) {
        reportAtName(
            member,
            "$what: a strings pack holds words only. A setting is a component's parameter or a locale's, and a " +
                "strings function takes the choice as an argument."
        )
    }

    private fun KtTypeReference.written(): String = text.filterNot(Char::isWhitespace).removeSuffix("?")

    private fun KtTypeReference.isWord(): Boolean {
        val type = written()
        val name = type.substringBefore('<').substringAfterLast('.')
        return type == "String" || type == "List<String>" || name.endsWith("Words") || name.endsWith("Strings")
    }
}
