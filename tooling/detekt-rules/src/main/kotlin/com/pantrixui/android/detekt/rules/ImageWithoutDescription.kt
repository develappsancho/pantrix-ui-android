package com.pantrixui.android.detekt.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression

/**
 * Reports a picture that does not say what it shows: a `PantrixImage` given no `contentDescription`, and a
 * `PantrixImage` or a `PantrixIcon` given a blank one. A screen reader says the description in the picture's place; a
 * picture that is only decoration says so with `contentDescription = null`, which a screen reader then passes by.
 *
 * @param config the rule's configuration.
 */
class ImageWithoutDescription(config: Config = Config.empty) : PantrixRule(
    config,
    description = "A picture says what it shows, or says with null that it is decoration.",
    severity = Severity.Defect,
    debt = Debt.FIVE_MINS
) {
    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val name = expression.calleeName ?: return
        val place = DESCRIPTION_PLACE[name] ?: return
        val description = expression.argumentNamed(CONTENT_DESCRIPTION)?.getArgumentExpression()
            ?: expression.positionalArguments.getOrNull(place)?.getArgumentExpression()
        when {
            description == null && name in MAY_LEAVE_OUT -> report(
                expression,
                "$name is given no $CONTENT_DESCRIPTION: say what the picture shows, or pass null where it is decoration."
            )

            description?.literalText?.isBlank() == true -> report(
                description,
                "The $CONTENT_DESCRIPTION of $name is blank, and a screen reader says nothing for it. Say what it " +
                    "shows, or pass null where it is decoration."
            )
        }
    }

    private companion object {
        const val CONTENT_DESCRIPTION = "contentDescription"

        /** Where each picture takes its description when it is given by position. */
        val DESCRIPTION_PLACE = mapOf("PantrixImage" to 2, "PantrixIcon" to 1)

        /** The pictures whose description has a default, and so can be left out. */
        val MAY_LEAVE_OUT = setOf("PantrixImage")
    }
}
