package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtClassOrObject
import org.jetbrains.kotlin.psi.KtDeclaration
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.psiUtil.parents

/**
 * Reports a public component whose `tagKey` is not its last parameter. What a component gains goes right before its
 * key, so that the key stands last in every component, and only the content it draws comes after it: the lambda a call
 * writes outside its brackets.
 *
 * A component is a composable function or a public class's constructor. Its content is one lambda that is composable or
 * is called on a scope: `content: @Composable () -> Unit`, `image: (@Composable () -> Unit)?`,
 * `content: LazyListScope.() -> Unit`. A function that takes a key to work on, such as `pantrixTestTagOf`, is no
 * composable and no component. What overrides a member keeps the order of what it overrides, and what is declared
 * inside a class no other module sees is seen by none either.
 *
 * @param config the rule's configuration.
 */
class TagKeyLast(config: Config = Config.empty) : PantrixRule(
    config,
    description = "A component's tagKey is its last parameter; only the content lambda it draws comes after it.",
    severity = Severity.Maintainability,
    debt = Debt.FIVE_MINS
) {
    override fun visitNamedFunction(function: KtNamedFunction) {
        super.visitNamedFunction(function)
        if (function.isLocal || !function.isSeenOutside || !function.carries(COMPOSABLE)) return
        if (function.hasModifier(KtTokens.OVERRIDE_KEYWORD)) return
        check(function.name, function.valueParameters)
    }

    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)
        if (klass.isLocal || !klass.isSeenOutside) return
        klass.primaryConstructor?.takeIf { it.isPublic }?.let { check(klass.name, it.valueParameters) }
        klass.secondaryConstructors.filter { it.isPublic }.forEach { check(klass.name, it.valueParameters) }
    }

    private fun check(
        owner: String?,
        parameters: List<KtParameter>
    ) {
        val tag = parameters.indexOfFirst { it.name == TAG_KEY }
        if (tag < 0) return
        val after = parameters.drop(tag + 1)
        if (after.isEmpty() || after.singleOrNull()?.isContent() == true) return
        val names = after.filterNot { it == after.last() && it.isContent() }.joinToString { "`${it.name}`" }
        report(
            parameters[tag],
            "The `tagKey` of `$owner` is followed by $names: a component's key is its last parameter, and only the " +
                "content lambda it draws comes after it. A new parameter goes right before `tagKey`."
        )
    }

    /** Whether the declaration, and every class it is declared in, is public. */
    private val KtDeclaration.isSeenOutside: Boolean
        get() = isPublic && parents.filterIsInstance<KtClassOrObject>().all { it.isPublic }

    /** Whether the parameter is content a component draws: a lambda that is composable or is called on a scope. */
    private fun KtParameter.isContent(): Boolean {
        val type = typeReference?.text?.filterNot(Char::isWhitespace)?.removeSuffix("?")?.removeSurrounding("(", ")")
            ?: return false
        return ARROW in type && (type.startsWith("@$COMPOSABLE") || ON_A_SCOPE.containsMatchIn(type))
    }

    private companion object {
        const val TAG_KEY = "tagKey"
        const val COMPOSABLE = "Composable"
        const val ARROW = "->"

        /** A lambda called on a scope, its type written without room: `LazyListScope.()->Unit`. */
        val ON_A_SCOPE = Regex("""^[\w.<>,]+\.\(""")
    }
}
