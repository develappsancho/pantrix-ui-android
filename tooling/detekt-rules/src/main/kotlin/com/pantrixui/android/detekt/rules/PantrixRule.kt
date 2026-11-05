package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.com.intellij.psi.PsiElement
import org.jetbrains.kotlin.psi.KtNamedDeclaration

/**
 * A rule of Pantrix UI's set. Its id is its class's name, which is how a configuration turns it on: an id that differed
 * from the name would be a rule nobody could find.
 *
 * @param config the rule's part of the configuration.
 * @param description what the rule asks for, in a sentence.
 * @param severity what kind of fault a finding is.
 * @param debt how long a finding takes to put right.
 */
abstract class PantrixRule(
    config: Config,
    description: String,
    severity: Severity,
    debt: Debt
) : Rule(config) {
    final override val issue: Issue = Issue(javaClass.simpleName, severity, description, debt)

    /** Reports a finding at [element], with [message]. */
    protected fun report(
        element: PsiElement,
        message: String
    ) {
        report(CodeSmell(issue, Entity.from(element), message))
    }

    /** Reports a finding at the name of [declaration], with [message]. */
    protected fun reportAtName(
        declaration: KtNamedDeclaration,
        message: String
    ) {
        report(CodeSmell(issue, Entity.atName(declaration), message))
    }

    /**
     * The pattern of the rule's `allowedPathPattern` setting: the files it leaves alone. A rule reads it from itself, its
     * own part of the configuration, not from the set's, which holds no rule's settings.
     */
    protected val allowedPaths: Regex? by lazy {
        valueOrNull<String>("allowedPathPattern")?.takeIf { it.isNotBlank() }?.toRegex()
    }
}
