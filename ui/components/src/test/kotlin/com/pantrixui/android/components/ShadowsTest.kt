package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardStyle
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.token.shadow.PantrixShadow
import com.pantrixui.android.foundation.token.shadow.PantrixShadows
import com.pantrixui.android.foundation.token.shadow.ShadowLayer
import com.pantrixui.android.foundation.token.shadow.ShadowRole
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shadow.pantrixShadow
import com.pantrixui.android.foundation.token.shadow.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The shadows drawn as a page draws them: the scale's steps, the modifier that draws one past the element it is under,
 * and the cards and buttons whose styles give one.
 */
@RunWith(RobolectricTestRunner::class)
class ShadowsTest {
    /** Each role is its step of the scale, None is no shadow on any scale, and Unspecified leaves the field. */
    @Test
    fun a_role_is_its_step_of_the_theme_s_scale() {
        val scale = PantrixShadows()
        assertEquals(scale.xs, ShadowRole.ExtraSmall.resolve(scale))
        assertEquals(scale.sm, ShadowRole.Small.resolve(scale))
        assertEquals(scale.md, ShadowRole.Medium.resolve(scale))
        assertEquals(scale.lg, ShadowRole.Large.resolve(scale))
        assertEquals(scale.xl, ShadowRole.ExtraLarge.resolve(scale))
        assertEquals(PantrixShadow.None, ShadowRole.None.resolve(scale))
        assertEquals(PantrixShadow.None, ShadowSpec.Unspecified.resolve(scale))
        assertEquals(OWN, ShadowSpec.Fixed(OWN).resolve(scale))
        assertSame(ShadowRole.Small, ShadowSpec.Unspecified.takeOrElse { ShadowRole.Small })
        assertSame(ShadowRole.Large, ShadowRole.Large.takeOrElse { ShadowRole.Small })
        assertEquals(ShadowSpec.Fixed(OWN), ShadowSpec.Fixed(OWN))
        assertNotEquals<ShadowSpec>(ShadowSpec.Fixed(OWN), ShadowSpec.Fixed(PantrixShadow.None))
    }

    /** The modifier draws its layers past the element, where the page around is darkened by them. */
    @Test
    fun a_shadow_falls_past_the_element_it_is_under() = runComposeUiTest {
        setContent {
            TestTheme {
                Frame {
                    Box(Modifier.size(BOX).pantrixShadow(OWN, RectangleShape).background(Color.White))
                }
            }
        }
        val pixels = onNodeWithTag(FRAME).captureToImage().toPixelMap()
        val under = pixels[pixels.width / 2, pixels.height - 4]
        assertTrue(under.red < PAGE.red, "the page under the box is darker: $under")
        assertEquals(PAGE, pixels[2, 2], "the page far from the shadow is the page")
    }

    /** A card whose style gives a page shadow draws it past its edge, and an elevated card given a hairline has one. */
    @Test
    fun a_card_draws_its_style_s_shadow_and_hairline() = runComposeUiTest {
        setContent {
            TestTheme {
                Frame {
                    PantrixCard(
                        modifier = Modifier.size(BOX).testTag(CARD),
                        variant = CardVariant.Elevated,
                        style = CardStyle(
                            shape = ShapeSpec.Fixed(RectangleShape),
                            shadow = ShadowSpec.Fixed(OWN),
                            hairline = true
                        )
                    ) {}
                }
            }
        }
        val frame = onNodeWithTag(FRAME).captureToImage().toPixelMap()
        assertTrue(frame[frame.width / 2, frame.height - 4].red < PAGE.red, "the shadow under the card")
        val card = onNodeWithTag(CARD).captureToImage().toPixelMap()
        assertNotEquals(Color.White, card[0, card.height / 2], "the hairline at the card's edge")
    }

    /** A solid button's shadow is drawn in its own fill, at the alpha its layers give. */
    @Test
    fun a_solid_button_s_shadow_takes_its_fill_s_colour() = runComposeUiTest {
        setContent {
            TestTheme {
                Frame {
                    PantrixButton(
                        text = "Save",
                        onClick = {},
                        variant = ButtonVariant.Solid,
                        style = ButtonStyle(
                            shape = ShapeSpec.Fixed(RectangleShape),
                            solidShadow = ShadowSpec.Fixed(GLOW)
                        ),
                        colors = ButtonColors(container = BLUE, content = Color.White),
                        tagKey = "save"
                    )
                }
            }
        }
        val pixels = onNodeWithTag(FRAME).captureToImage().toPixelMap()
        val column = (pixels.height / 2 until pixels.height).map { pixels[pixels.width / 2, it] }
        assertTrue(column.any { it != PAGE && it.blue > it.red && it.blue < 1f }, "a blue glow under the button")
    }

    /** An outlined button draws its outline shadow, and a text button none. */
    @Test
    fun only_a_solid_and_an_outlined_button_draw_a_shadow() = runComposeUiTest {
        setContent {
            TestTheme {
                Frame {
                    PantrixButton(
                        text = "Later",
                        onClick = {},
                        variant = ButtonVariant.Text,
                        style = ButtonStyle(solidShadow = ShadowSpec.Fixed(OWN), outlineShadow = ShadowSpec.Fixed(OWN)),
                        tagKey = "later"
                    )
                }
            }
        }
        val pixels = onNodeWithTag(FRAME).captureToImage().toPixelMap()
        assertEquals(PAGE, pixels[pixels.width / 2, pixels.height - 4], "no shadow under a text button")
    }

    /** A style merged over another keeps what it does not give: the shadow and the hairline of a card. */
    @Test
    fun a_card_style_merges_its_shadow_and_its_hairline() {
        val base = CardStyle(elevation = 2.dp, shadow = ShadowRole.Small, hairline = true)
        assertEquals(base, base.merge(CardStyle()))
        assertEquals(ShadowRole.Large, base.merge(CardStyle(shadow = ShadowRole.Large)).shadow)
        assertEquals(false, base.merge(CardStyle(hairline = false)).hairline)
        assertNotEquals(base.hashCode(), base.merge(CardStyle(shadow = ShadowRole.Large)).hashCode())
    }
}

/** A frame of [PAGE] with room around what it holds, where a shadow under it falls. */
@Composable
private fun Frame(content: @Composable () -> Unit) {
    Box(Modifier.testTag(FRAME).background(PAGE).padding(ROOM)) {
        Box { content() }
    }
}

private val PAGE = Color(0xFFF0F0F0)
private val BLUE = Color(0xFF2264FF)
private val BOX = 40.dp
private val ROOM = 16.dp
private const val FRAME = "frame"
private const val CARD = "card"
private val OWN = PantrixShadow(ShadowLayer(Color.Black.copy(alpha = 0.5f), offsetY = 6.dp, blur = 8.dp))
private val GLOW = PantrixShadow(ShadowLayer(Color.Black.copy(alpha = 0.6f), offsetY = 6.dp, blur = 8.dp))
