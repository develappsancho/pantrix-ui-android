package com.pantrixui.android.foundation.token.typography

import androidx.compose.runtime.Stable
import androidx.compose.ui.text.TextStyle

/**
 * A role of the type scale, by its job: what a component's style names where it says which type a text of it is set
 * in, without holding a typeface. The theme's [PantrixTypography] says what each one is: `typography[TypeRole.Body]`.
 */
public enum class TypeRole {
    /** [PantrixTypography.display]. */
    Display,

    /** [PantrixTypography.headline]. */
    Headline,

    /** [PantrixTypography.title]. */
    Title,

    /** [PantrixTypography.callout]. */
    Callout,

    /** [PantrixTypography.body]. */
    Body,

    /** [PantrixTypography.label]. */
    Label,

    /** [PantrixTypography.footnote]. */
    Footnote,

    /** [PantrixTypography.caption]. */
    Caption,

    /** [PantrixTypography.code]. */
    Code
}

/** The style of [role] on this scale. */
@Stable
public operator fun PantrixTypography.get(role: TypeRole): TextStyle = when (role) {
    TypeRole.Display -> display
    TypeRole.Headline -> headline
    TypeRole.Title -> title
    TypeRole.Callout -> callout
    TypeRole.Body -> body
    TypeRole.Label -> label
    TypeRole.Footnote -> footnote
    TypeRole.Caption -> caption
    TypeRole.Code -> code
}
