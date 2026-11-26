package com.pantrixui.android.material3

import androidx.compose.material3.Typography
import com.pantrixui.android.foundation.token.typography.PantrixTypography

/**
 * Pantrix's type scale from this Material one: what Pantrix's text is set in inside a Material app.
 *
 * Each Pantrix role takes the Material style of its size: display the small display (36 in Material's own scale),
 * headline the medium headline (28), title the large title (22), body the large body (16), label the large label
 * (14), footnote the small body (12) and caption the small label (11). Material has no style of a callout's size: the
 * callout is the large body's face and weight at [base]'s callout size. Nor has it a monospace style: the code is
 * [base]'s.
 *
 * @param base the Pantrix scale the callout's size and the code come from.
 */
public fun Typography.toPantrixTypography(base: PantrixTypography): PantrixTypography =
    PantrixTypography(
        display = displaySmall,
        headline = headlineMedium,
        title = titleLarge,
        callout = bodyLarge.copy(
            fontSize = base.callout.fontSize,
            lineHeight = base.callout.lineHeight,
            letterSpacing = base.callout.letterSpacing
        ),
        body = bodyLarge,
        label = labelLarge,
        footnote = bodySmall,
        caption = labelSmall,
        code = base.code
    )

/**
 * A Material type scale from this Pantrix one: what Material's text is set in inside a Pantrix app.
 *
 * Each Material style takes the Pantrix role of its size, and where Pantrix has no role that large, its largest: the
 * three displays are the display, the large and the medium headline the headline, the small headline and the large
 * title the title, the medium title and the large body the body, the small title, the medium body and the large label
 * the label, the small body and the medium label the footnote, and the small label the caption. Material's emphasized
 * styles are its plain ones, as Material's own scale gives them for a scale of an app's.
 */
public fun PantrixTypography.toMaterialTypography(): Typography =
    Typography(
        displayLarge = display,
        displayMedium = display,
        displaySmall = display,
        headlineLarge = headline,
        headlineMedium = headline,
        headlineSmall = title,
        titleLarge = title,
        titleMedium = body,
        titleSmall = label,
        bodyLarge = body,
        bodyMedium = label,
        bodySmall = footnote,
        labelLarge = label,
        labelMedium = footnote,
        labelSmall = caption
    )
