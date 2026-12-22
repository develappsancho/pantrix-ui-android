package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.alert.AlertColors
import com.pantrixui.android.components.container.alert.AlertTone
import com.pantrixui.android.components.container.alert.AlertVariant
import com.pantrixui.android.components.container.alert.orToneOf
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentButtonColors
import com.pantrixui.android.components.elements.segmentbutton.SegmentButtonStyle
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.segmentbutton.labelled
import com.pantrixui.android.components.elements.skeleton.PantrixSkeleton
import com.pantrixui.android.components.elements.skeleton.ProvideSkeletonColors
import com.pantrixui.android.components.elements.skeleton.SkeletonColors
import com.pantrixui.android.components.inputs.textfield.ProvideTextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.erring
import com.pantrixui.android.components.inputs.textfield.orTheme
import com.pantrixui.android.components.inputs.textfield.placeholderType
import com.pantrixui.android.components.inputs.textfield.supporting
import com.pantrixui.android.components.inputs.textfield.typed
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.typography.TypeRole
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a theme gives every part at once, and what a part's style or colours add: a segment button's edge, gap and
 * type, skeletons' and fields' colours from around them, a field's help type and an alert's title colour.
 */
@RunWith(RobolectricTestRunner::class)
class ThemedPartsTest {
    /** The gap stands between the segments and the edge is drawn inside the track. */
    @Test
    fun a_segment_button_draws_its_edge_and_its_gap() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.testTag(PLAIN)) { Segments(SegmentButtonStyle(shape = ShapeSpec.Fixed(RectangleShape))) }
                Box(Modifier.testTag(GAPPED)) {
                    Segments(
                        SegmentButtonStyle(
                            shape = ShapeSpec.Fixed(RectangleShape),
                            borderWidth = 1.dp,
                            segmentGap = GAP
                        )
                    )
                }
            }
        }
        val plain = onNodeWithTag(PLAIN).fetchSemanticsNode().size.width
        val gapped = onNodeWithTag(GAPPED).fetchSemanticsNode().size.width
        val gaps = with(density) { (GAP * (OPTIONS.size - 1)).roundToPx() }
        assertEquals(plain + gaps, gapped, "the segments stand apart by the gaps")
        val pixels = onNodeWithTag(GAPPED).captureToImage().toPixelMap()
        assertTrue((0 until pixels.height).any { pixels[pixels.width / 2, it] == EDGE }, "the edge is drawn")
    }

    /** The labels take the style's role and weight where the call gives no type of its own. */
    @Test
    fun a_segment_button_s_labels_take_its_style_s_type() = runComposeUiTest {
        var labelled: TextStyle? = null
        var footnote: TextStyle? = null
        setContent {
            TestTheme {
                labelled = SegmentButtonStyle(labelRole = TypeRole.Footnote, labelWeight = FontWeight.Bold).labelled()
                footnote = PantrixTheme.typography.footnote
            }
        }
        assertEquals(footnote?.copy(fontWeight = FontWeight.Bold), labelled)
    }

    /** A skeleton given no colours takes those provided around it. */
    @Test
    fun a_skeleton_takes_the_colours_provided_around_it() = runComposeUiTest {
        setContent {
            TestTheme {
                ProvideSkeletonColors(SkeletonColors(base = FILL)) {
                    PantrixSkeleton(modifier = Modifier.size(40.dp).testTag(SKELETON), shape = RectangleShape)
                }
            }
        }
        val pixels = onNodeWithTag(SKELETON).captureToImage().toPixelMap()
        assertEquals(FILL, pixels[pixels.width / 2, pixels.height / 2])
    }

    /** A field given no colours takes those around it, its own over them, and a wrong field's label its error label. */
    @Test
    fun a_field_takes_the_colours_provided_around_it() = runComposeUiTest {
        var around: TextFieldColors? = null
        var own: TextFieldColors? = null
        var none: TextFieldColors? = null
        var danger = Color.Unspecified
        setContent {
            TestTheme {
                danger = PantrixTheme.colors.danger.color
                none = TextFieldColors().orTheme()
                ProvideTextFieldColors(TextFieldColors(placeholder = FILL, errorLabel = EDGE)) {
                    around = TextFieldColors().orTheme()
                    own = TextFieldColors(placeholder = EDGE).orTheme()
                }
            }
        }
        assertEquals(FILL, around?.placeholder)
        assertEquals(EDGE, around?.errorLabel)
        assertEquals(EDGE, own?.placeholder, "a field's own colour goes over the one around")
        assertEquals(danger, none?.errorLabel, "without one, a wrong field's label is the error's colour")
    }

    /** The help under a field takes the style's role, and an error's message that type at the error weight. */
    @Test
    fun a_field_s_help_and_error_take_its_style_s_type() = runComposeUiTest {
        var help: TextStyle? = null
        var error: TextStyle? = null
        var caption: TextStyle? = null
        var plain: TextStyle? = null
        var footnote: TextStyle? = null
        setContent {
            TestTheme {
                val style = TextFieldStyle(supportingRole = TypeRole.Caption, errorWeight = FontWeight.SemiBold)
                help = style.supporting()
                error = style.erring()
                caption = PantrixTheme.typography.caption
                plain = TextFieldStyle().supporting()
                footnote = PantrixTheme.typography.footnote
            }
        }
        assertEquals(caption, help)
        assertEquals(caption?.copy(fontWeight = FontWeight.SemiBold), error)
        assertEquals(footnote, plain)
    }

    /** A field types its text in its style's weight, and sets its placeholder in its role's own. */
    @Test
    fun a_field_types_in_its_style_s_weight_and_keeps_its_placeholder_s() = runComposeUiTest {
        var typed: TextStyle? = null
        var placeholder: TextStyle? = null
        var plain: TextStyle? = null
        var label: TextStyle? = null
        setContent {
            TestTheme {
                val style = TextFieldStyle(textRole = TypeRole.Label, textWeight = FontWeight.SemiBold)
                typed = style.typed()
                placeholder = style.placeholderType()
                plain = TextFieldStyle(textRole = TypeRole.Label).typed()
                label = PantrixTheme.typography.label
            }
        }
        assertEquals(label?.copy(fontWeight = FontWeight.SemiBold), typed)
        assertEquals(label, placeholder)
        assertEquals(label, plain)
    }

    /** An alert's title keeps the colour it is given, and without one it is written as the message is. */
    @Test
    fun an_alert_s_title_takes_its_own_colour() = runComposeUiTest {
        var own: AlertColors? = null
        var none: AlertColors? = null
        setContent {
            TestTheme {
                own = AlertColors(title = EDGE).orToneOf(AlertTone.Info, AlertVariant.Soft)
                none = AlertColors().orToneOf(AlertTone.Info, AlertVariant.Soft)
            }
        }
        assertEquals(EDGE, own?.title)
        assertEquals(Color.Unspecified, none?.title)
    }
}

/** The options in [style], in colours that tell the edge from the track. */
@Composable
private fun Segments(style: SegmentButtonStyle) {
    PantrixSegmentButton(
        options = OPTIONS,
        selected = OPTIONS.first().value,
        onSelect = {},
        fullWidth = false,
        style = style,
        colors = SegmentButtonColors(track = Color.White, border = EDGE)
    )
}

private val OPTIONS = listOf(SegmentOption("a", "One"), SegmentOption("b", "Two"), SegmentOption("c", "Three"))
private val GAP = 6.dp
private val EDGE = Color(0xFF00695C)
private val FILL = Color(0xFFE65100)
private const val PLAIN = "plain"
private const val GAPPED = "gapped"
private const val SKELETON = "skeleton"
