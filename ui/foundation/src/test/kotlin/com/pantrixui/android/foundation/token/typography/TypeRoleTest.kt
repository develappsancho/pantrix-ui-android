package com.pantrixui.android.foundation.token.typography

import androidx.compose.ui.text.font.FontFamily
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

/** A role of the type scale is read off a typography: each one its own style, the nine of them nine. */
class TypeRoleTest {
    private val scale = buildPantrixTypography(FontFamily.Serif)

    @Test
    fun each_role_is_its_own_style_of_the_scale() {
        assertSame(scale.display, scale[TypeRole.Display])
        assertSame(scale.headline, scale[TypeRole.Headline])
        assertSame(scale.title, scale[TypeRole.Title])
        assertSame(scale.callout, scale[TypeRole.Callout])
        assertSame(scale.body, scale[TypeRole.Body])
        assertSame(scale.label, scale[TypeRole.Label])
        assertSame(scale.footnote, scale[TypeRole.Footnote])
        assertSame(scale.caption, scale[TypeRole.Caption])
        assertSame(scale.code, scale[TypeRole.Code])
    }

    @Test
    fun there_are_as_many_roles_as_the_scale_has() {
        assertEquals(9, TypeRole.entries.size)
        assertEquals(9, TypeRole.entries.map { scale[it] }.toSet().size, "nine styles, none twice")
    }
}
