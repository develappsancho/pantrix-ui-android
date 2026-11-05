package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtNamedFunction

/**
 * Reports a public `Pantrix…` composable that no overload in its file marks as a component or as a part of one, and a
 * component that shows fewer than two examples.
 *
 * A component carries `@PantrixComponent` on its primary overload, with two or more `@PantrixExample`s, and a part of a
 * component, such as a menu's item, carries `@PantrixComponentPart` in their place: tooling reads them, and the demo
 * catalogue counts the components by them. A component's overloads are declared in one file, where the rule looks.
 *
 * @param config the rule's configuration.
 */
class UnmarkedComponent(config: Config = Config.empty) : PantrixRule(
    config,
    description = "A public Pantrix composable is marked as a component, with two examples, or as a part of one.",
    severity = Severity.Maintainability,
    debt = Debt.TEN_MINS
) {
    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)
        file.declarations
            .filterIsInstance<KtNamedFunction>()
            .filter { it.isPublic && it.carries(COMPOSABLE) && NAME.matches(it.name.orEmpty()) }
            .groupBy { it.name.orEmpty() }
            .forEach { (name, overloads) -> check(name, overloads) }
    }

    private fun check(
        name: String,
        overloads: List<KtNamedFunction>
    ) {
        if (overloads.none { it.carries(COMPONENT) || it.carries(PART) }) {
            reportAtName(
                overloads.first(),
                "$name is a public composable that is marked neither as a component nor as a part of one. Give its " +
                    "primary overload @$COMPONENT with two or more @$EXAMPLE, or mark it @$PART(of = …)."
            )
        }
        overloads.filter { it.carries(COMPONENT) }.forEach { component ->
            val examples = component.annotations(EXAMPLE)
            if (examples < MIN_EXAMPLES) {
                reportAtName(component, "$name shows $examples @$EXAMPLE: a component shows two or more.")
            }
        }
    }

    private companion object {
        const val COMPOSABLE = "Composable"
        const val COMPONENT = "PantrixComponent"
        const val PART = "PantrixComponentPart"
        const val EXAMPLE = "PantrixExample"
        const val MIN_EXAMPLES = 2
        val NAME = Regex("""Pantrix[A-Z]\w*""")
    }
}
