package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression

/**
 * Reports a Pantrix control that is given no `tagKey`. Without one, its automation tag is made from the place it is
 * called from, which changes when the code around it moves, and a test bound to it breaks for no change of its own.
 *
 * A control bound to a form field takes the field's id instead, and one whose `modifier` sets its tag itself, with
 * `Modifier.pantrixTestTag` or Compose's `Modifier.testTag`, keeps that tag. One given `onClick = null`, such as a chip
 * that only shows a word, is not a control and is left alone, and neither is a list's row, a card or a tag given no
 * `onClick` at all, which is read and not pressed, or a chart given no `onSelect`. A list's row that is a switch or a
 * checkbox as a whole is a control by its `onCheckedChange`.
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
        if (expression.given(ON_CLICK) == NULL) return
        // What is pressed by an argument that is not given, or is given as null, is not pressed.
        if (PRESSED_ONLY_BY[name]?.all { (expression.given(it) ?: NULL) == NULL } == true) return
        if (modifierSetsItsTag(expression)) return
        report(
            expression,
            "$name is given no $TAG_KEY: its automation tag is made from where it is called, and it changes when the " +
                "code around it moves. Give it a $TAG_KEY."
        )
    }

    /** What the call gives [parameter] by its name, as written, or null where it gives nothing. */
    private fun KtCallExpression.given(parameter: String): String? =
        argumentNamed(parameter)?.getArgumentExpression()?.text

    /** Whether the modifier the call is given, by name or by position, sets a tag; not a lambda of its content. */
    private fun modifierSetsItsTag(expression: KtCallExpression): Boolean =
        expression.valueArguments.any { argument ->
            val parameter = argument.getArgumentName()?.asName?.asString()
            val text = argument.getArgumentExpression()?.text.orEmpty()
            val isModifier = parameter == MODIFIER || (parameter == null && text.startsWith(MODIFIER_TYPE))
            isModifier && TAG_SETTERS.any { it in text }
        }

    private companion object {
        const val TAG_KEY = "tagKey"
        const val FIELD = "field"
        const val ON_CLICK = "onClick"
        const val ON_CHECKED_CHANGE = "onCheckedChange"
        const val ON_SELECT = "onSelect"
        const val NULL = "null"
        const val MODIFIER = "modifier"
        const val MODIFIER_TYPE = "Modifier"

        /** The modifiers that set a tag: Compose's, and the library's own, which keeps to the theme's tag policy. */
        val TAG_SETTERS = listOf("testTag(", "pantrixTestTag(")

        /** The charts whose places can be chosen: controls where an `onSelect` is given, and pictures without. */
        val CHARTS = listOf(
            "PantrixChart",
            "PantrixLineChart",
            "PantrixAreaChart",
            "PantrixBarChart",
            "PantrixRangeChart",
            "PantrixWaterfallChart",
            "PantrixCandlestickChart",
            "PantrixPieChart",
            "PantrixScatterChart",
            "PantrixRadarChart",
            "PantrixPolarChart",
            "PantrixHeatmap",
            "PantrixTreemap",
            "PantrixFunnelChart",
            "PantrixSankeyChart",
            "PantrixGanttChart",
            "PantrixStatusTracker"
        )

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
            "PantrixCard",
            "PantrixTag",
            "PantrixCodeEditor",
            "PantrixGraph",
            "PantrixToolbar",
            "PantrixStatusBar"
        ) + CHARTS

        /** The controls that are pressed only where one of the arguments named here is given, and are read without. */
        val PRESSED_ONLY_BY = CHARTS.associateWith { listOf(ON_SELECT) } + mapOf(
            "PantrixListItem" to listOf(ON_CLICK, ON_CHECKED_CHANGE),
            "PantrixCard" to listOf(ON_CLICK),
            "PantrixTag" to listOf(ON_CLICK)
        )
    }
}
