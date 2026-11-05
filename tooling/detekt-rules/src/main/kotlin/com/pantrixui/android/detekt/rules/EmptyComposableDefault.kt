package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtLambdaExpression
import org.jetbrains.kotlin.psi.KtNamedDeclaration
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtTypeReference

/**
 * Reports an empty lambda given where the type says a composable one goes: a parameter's default,
 * `content: @Composable () -> Unit = {}`, or a property's value. The compiler keeps such a lambda in a public
 * `ComposableSingletons` class, which then stands in the ABI dumps as API nobody wrote; a nullable lambda with a null
 * default says the same, "nothing unless given", and adds nothing to the ABI.
 *
 * @param config the rule's configuration.
 */
class EmptyComposableDefault(config: Config = Config.empty) : PantrixRule(
    config,
    description = "A composable lambda's default is null, not an empty lambda, which puts a class in the ABI.",
    severity = Severity.Maintainability,
    debt = Debt.FIVE_MINS
) {
    override fun visitParameter(parameter: KtParameter) {
        super.visitParameter(parameter)
        check(parameter, parameter.typeReference, parameter.defaultValue)
    }

    override fun visitProperty(property: KtProperty) {
        super.visitProperty(property)
        check(property, property.typeReference, property.initializer)
    }

    private fun check(
        declaration: KtNamedDeclaration,
        type: KtTypeReference?,
        value: KtExpression?
    ) {
        if (type?.text?.contains(COMPOSABLE) != true) return
        val lambda = value as? KtLambdaExpression ?: return
        if (!lambda.bodyExpression?.statements.isNullOrEmpty()) return
        report(
            lambda,
            "The default of '${declaration.name}' is an empty composable lambda, which the compiler keeps in a public " +
                "ComposableSingletons class. Make it nullable with a null default, and draw nothing where it is null."
        )
    }

    private companion object {
        const val COMPOSABLE = "@Composable"
    }
}
