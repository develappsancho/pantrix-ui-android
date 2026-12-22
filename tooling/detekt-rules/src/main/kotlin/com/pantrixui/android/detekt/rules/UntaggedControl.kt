package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression

/**
 * Reports a Pantrix control that is given no `tagKey`. Without one, its automation tag is made from the place it is
 * called from, which changes when the code around it moves, and a test bound to it breaks for no change of its own.
 *
 * A control bound to a form field takes the field's id instead, and one whose `modifier` sets its tag itself with
 * `Modifier.testTag` keeps that tag. One given `onClick = null`, such as a chip that only shows a word, is not a control
 * and is left alone, and neither is a list's row given no `onClick` at all, which is read and not pressed.
 *
 * @param config the rule's configuration. Its `components` names the controls it looks at.
 */
class UntaggedControl(config: Config = Config.empty) : PantrixRule(
    config,
    description = "A control a person acts on has a tagKey, so that tests find it by a name that does not move.",
    severity = Severity.Maintainability,
    debt = Debt.FIVE_MINS
) {
    private val components: List<String> by lazy { valueOrDefault("components", CONTROLS) }

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val name = expression.calleeName?.takeIf { it in components } ?: return
        if (expression.argumentNamed(TAG_KEY) != null || expression.argumentNamed(FIELD) != null) return
        val onClick = expression.argumentNamed(ON_CLICK)
        if (onClick?.getArgumentExpression()?.text == NULL) return
        if (name in PRESSED_ONLY_BY_ON_CLICK && onClick == null) return
        if (modifierSetsItsTag(expression)) return
        report(
            expression,
            "$name is given no $TAG_KEY: its automation tag is made from where it is called, and it changes when the " +
                "code around it moves. Give it a $TAG_KEY."
        )
    }

    /** Whether the modifier the call is given, by name or by position, sets a tag; not a lambda of its content. */
    private fun modifierSetsItsTag(expression: KtCallExpression): Boolean =
        expression.valueArguments.any { argument ->
            val parameter = argument.getArgumentName()?.asName?.asString()
            val text = argument.getArgumentExpression()?.text.orEmpty()
            (parameter == MODIFIER || (parameter == null && text.startsWith(MODIFIER_TYPE))) && TEST_TAG in text
        }

    private companion object {
        const val TAG_KEY = "tagKey"
        const val FIELD = "field"
        const val ON_CLICK = "onClick"
        const val NULL = "null"
        const val TEST_TAG = "testTag("
        const val MODIFIER = "modifier"
        const val MODIFIER_TYPE = "Modifier"

        /** The controls a person acts on: a new control of the library joins this list. */
        val CONTROLS = listOf(
            "PantrixButton",
            "PantrixIconButton",
            "PantrixLink",
            "PantrixChip",
            "PantrixChoiceChip",
            "PantrixCheckbox",
            "PantrixTriStateCheckbox",
            "PantrixSwitchButton",
            "PantrixRadioButton",
            "PantrixRadioGroup",
            "PantrixSegmentButton",
            "PantrixTextField",
            "PantrixFilledTextField",
            "PantrixSecureTextField",
            "PantrixFilledSecureTextField",
            "PantrixAutoResizeTextField",
            "PantrixFilledAutoResizeTextField",
            "PantrixTextArea",
            "PantrixFilledTextArea",
            "PantrixDateTextField",
            "PantrixDateFilledTextField",
            "PantrixTimeTextField",
            "PantrixTimeFilledTextField",
            "PantrixSelect",
            "PantrixMultiSelect",
            "PantrixDatePicker",
            "PantrixTimePicker",
            "PantrixElasticDatePicker",
            "PantrixFileDrop",
            "PantrixMenuItem",
            "PantrixCommandPalette",
            "PantrixBackButton",
            "PantrixTabs",
            "PantrixPagination",
            "PantrixPageJump",
            "PantrixPageSize",
            "PantrixBreadcrumb",
            "PantrixNavigationBar",
            "PantrixNavigationRail",
            "PantrixSidebar",
            "PantrixAccordion",
            "PantrixTreeView",
            "PantrixLazyTreeView",
            "PantrixDataTable",
            "PantrixCarousel",
            "PantrixListItem",
            "PantrixCodeEditor",
            "PantrixGraph",
            "PantrixToolbar",
            "PantrixStatusBar"
        )

        /** The controls that are pressed only where an `onClick` is given: without one they are read, not pressed. */
        val PRESSED_ONLY_BY_ON_CLICK = setOf("PantrixListItem")
    }
}
