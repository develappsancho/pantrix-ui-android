package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression

/**
 * Reports a library component that sets its automation tag with Compose's `Modifier.testTag`. Such a tag answers to
 * neither the theme's tag policy, which can turn the tags off, nor the test scope that qualifies them:
 * `Modifier.pantrixTestTag`, given a tag from `rememberPantrixTestTag`, answers to both.
 *
 * @param config the rule's configuration. Its `allowedPathPattern` names the files that may call `testTag`: the tag
 *   functions' own.
 */
class RawTestTag(config: Config = Config.empty) : PantrixRule(
    config,
    description = "A component's tag goes through Modifier.pantrixTestTag, which follows the tag policy and scope.",
    severity = Severity.Defect,
    debt = Debt.FIVE_MINS
) {
    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        if (expression.calleeName != TEST_TAG || expression.isInFileMatching(allowedPaths)) return
        report(
            expression,
            "Modifier.testTag sets a tag that answers to neither the tag policy nor the test scope. Use " +
                "Modifier.pantrixTestTag with a tag from rememberPantrixTestTag."
        )
    }

    private companion object {
        const val TEST_TAG = "testTag"
    }
}
