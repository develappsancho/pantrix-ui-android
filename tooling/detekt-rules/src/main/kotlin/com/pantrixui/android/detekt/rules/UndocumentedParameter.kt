package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.kdoc.psi.api.KDoc
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtClassOrObject
import org.jetbrains.kotlin.psi.KtDeclaration
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtFunction
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtObjectDeclaration
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.KtSecondaryConstructor
import org.jetbrains.kotlin.psi.psiUtil.containingClassOrObject

/**
 * Reports a parameter of a public function or constructor that nothing describes: the declaration's KDoc neither links
 * it in its text, `[name]`, nor names it in a `@param` or `@property` tag, and it has no KDoc of its own. What a
 * parameter is for is what its name and type cannot say; the demo's API tab, a coding assistant and a reader of the
 * source learn it there.
 *
 * A declaration with no KDoc at all is left to detekt's `UndocumentedPublicFunction` and `UndocumentedPublicClass`,
 * which report it once. An override, a constructor's `override val` among them, is described by what it overrides. Of a
 * constructor only the class itself calls, such as an enum's, only the parameters that are public properties count.
 *
 * @param config the rule's configuration.
 */
class UndocumentedParameter(config: Config = Config.empty) : PantrixRule(
    config,
    description = "Each parameter of a public function or constructor is described in its KDoc.",
    severity = Severity.Maintainability,
    debt = Debt.FIVE_MINS
) {
    override fun visitNamedFunction(function: KtNamedFunction) {
        super.visitNamedFunction(function)
        if (!function.isApi() || function.hasModifier(KtTokens.OVERRIDE_KEYWORD)) return
        val doc = function.docComment ?: return
        function.valueParameters.forEach { check(it, doc, function.name.orEmpty()) }
    }

    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)
        if (!klass.isApi()) return
        val constructor = klass.primaryConstructor ?: return
        val doc = klass.docComment ?: return
        val called = constructor.isPublic && !klass.isEnum()
        constructor.valueParameters
            .filter { called || (it.hasValOrVar() && it.isPublic) }
            .filterNot { it.hasModifier(KtTokens.OVERRIDE_KEYWORD) }
            .forEach { check(it, doc, klass.name.orEmpty()) }
    }

    override fun visitSecondaryConstructor(constructor: KtSecondaryConstructor) {
        super.visitSecondaryConstructor(constructor)
        val klass = constructor.containingClassOrObject as? KtClass ?: return
        if (!klass.isApi() || !constructor.isPublic || klass.isEnum()) return
        val doc = constructor.docComment ?: return
        constructor.valueParameters.forEach { check(it, doc, klass.name.orEmpty()) }
    }

    private fun check(
        parameter: KtParameter,
        doc: KDoc,
        owner: String
    ) {
        val name = parameter.name ?: return
        if (parameter.docComment != null || "[$name]" in doc.text) return
        val tagged = doc.getAllSections().any { section ->
            TAGS.any { tag -> section.findTagsByName(tag).any { it.getSubjectName() == name } }
        }
        if (tagged) return
        report(
            parameter,
            "`$name` of `$owner` is described nowhere: its KDoc neither links `[$name]` nor has a `@param $name`, and " +
                "it has no KDoc of its own. Say what it is for."
        )
    }

    /**
     * Whether callers outside the module see it: it is public, and so is every class it stands in. A declaration inside
     * a function or an object expression is seen by nobody else.
     */
    private fun KtDeclaration.isApi(): Boolean {
        if (!isPublic) return false
        var around = parent
        while (around != null && around !is KtFile) {
            when (around) {
                is KtFunction -> return false
                is KtObjectDeclaration -> if (around.isObjectLiteral() || !around.isPublic) return false
                is KtClassOrObject -> if (!around.isPublic) return false
            }
            around = around.parent
        }
        return true
    }

    private companion object {
        /** The tags that describe a parameter: `@property` says it of a constructor's property. */
        val TAGS = listOf("param", "property")
    }
}
