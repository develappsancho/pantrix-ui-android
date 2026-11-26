package com.pantrixui.android.material3

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** The type scales, both ways: each style takes the one of its size, and Pantrix's scale there and back is the same. */
@RunWith(RobolectricTestRunner::class)
class MaterialTypographyTest {
    @Test
    fun each_pantrix_role_takes_the_material_style_of_its_size() {
        val material = Typography()
        val scale = material.toPantrixTypography(base = PANTRIX)
        assertEquals(material.displaySmall, scale.display)
        assertEquals(material.headlineMedium, scale.headline)
        assertEquals(material.titleLarge, scale.title)
        assertEquals(material.bodyLarge, scale.body)
        assertEquals(material.labelLarge, scale.label)
        assertEquals(material.bodySmall, scale.footnote)
        assertEquals(material.labelSmall, scale.caption)
        assertEquals(PANTRIX.code, scale.code)
    }

    /** Material has no style of a callout's size: the callout is its large body, at the base's callout size. */
    @Test
    fun the_callout_is_material_s_large_body_at_the_callout_s_size() {
        val material = Typography()
        val callout = material.toPantrixTypography(base = PANTRIX).callout
        assertEquals(material.bodyLarge.fontFamily, callout.fontFamily)
        assertEquals(material.bodyLarge.fontWeight, callout.fontWeight)
        assertEquals(PANTRIX.callout.fontSize, callout.fontSize)
        assertEquals(PANTRIX.callout.lineHeight, callout.lineHeight)
    }

    /** Each Material style, largest first, and the Pantrix role it takes. */
    @Test
    fun each_material_style_takes_the_pantrix_role_of_its_size() {
        val material = PANTRIX.toMaterialTypography()
        val styles = with(material) {
            listOf(
                displayLarge,
                displayMedium,
                displaySmall,
                headlineLarge,
                headlineMedium,
                headlineSmall,
                titleLarge,
                titleMedium,
                titleSmall,
                bodyLarge,
                bodyMedium,
                bodySmall,
                labelLarge,
                labelMedium,
                labelSmall
            )
        }
        val roles = with(PANTRIX) {
            listOf(
                display,
                display,
                display,
                headline,
                headline,
                title,
                title,
                body,
                label,
                body,
                label,
                footnote,
                label,
                footnote,
                caption
            )
        }
        assertEquals(roles, styles)
    }

    @Test
    fun pantrix_s_scale_there_and_back_is_the_same_scale() {
        assertEquals(PANTRIX, PANTRIX.toMaterialTypography().toPantrixTypography(base = PANTRIX))
    }

    private companion object {
        /** A scale of Pantrix's sizes, each role told apart by its size, the code by its family. */
        val PANTRIX = PantrixTypography(
            display = style(36, 42),
            headline = style(28, 34),
            title = style(22, 28),
            callout = style(18, 26),
            body = style(16, 24),
            label = style(14, 20),
            footnote = style(12, 16),
            caption = style(11, 14),
            code = style(14, 20).copy(fontFamily = FontFamily.Monospace)
        )

        fun style(
            size: Int,
            lineHeight: Int
        ) = TextStyle(fontWeight = FontWeight.Medium, fontSize = size.sp, lineHeight = lineHeight.sp)
    }
}
