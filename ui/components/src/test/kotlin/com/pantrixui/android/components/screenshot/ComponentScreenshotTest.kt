package com.pantrixui.android.components.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/**
 * Every component as Android draws it, on Robolectric's JVM: an image in the light theme, named after the component,
 * and one in the dark theme, named `…Dark`, in `screenshots/`. Each scene is the one Pantrix UI's Compose
 * Multiplatform library draws under the same name, so that the parity check can lay the two images side by side.
 * `./gradlew :ui:components:recordRoborazziDebug` writes the images, and `verifyRoborazziDebug` compares with them.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = QUALIFIERS)
class ComponentScreenshotTest {
    @Test
    fun button() = capture("PantrixButton") { ButtonScene() }

    @Test
    fun icon_button() = capture("PantrixIconButton") { IconButtonScene() }

    @Test
    fun checkbox() = capture("PantrixCheckbox") { CheckboxScene() }

    @Test
    fun radio_button() = capture("PantrixRadioButton") { RadioButtonScene() }

    @Test
    fun radio_group() = capture("PantrixRadioGroup") { RadioGroupScene() }

    @Test
    fun switch_button() = capture("PantrixSwitchButton") { SwitchButtonScene() }

    @Test
    fun text_field() = capture("PantrixTextField") { TextFieldScene() }

    @Test
    fun filled_text_field() = capture("PantrixFilledTextField") { FilledTextFieldScene() }

    @Test
    fun secure_text_field() = capture("PantrixSecureTextField") { SecureTextFieldScene() }

    @Test
    fun filled_secure_text_field() = capture("PantrixFilledSecureTextField") { FilledSecureTextFieldScene() }

    @Test
    fun auto_resize_text_field() = capture("PantrixAutoResizeTextField") { AutoResizeTextFieldScene() }

    @Test
    fun filled_auto_resize_text_field() = capture("PantrixFilledAutoResizeTextField") {
        FilledAutoResizeTextFieldScene()
    }

    @Test
    fun auto_resize_text_field_lines() = capture("PantrixAutoResizeTextFieldLines") {
        AutoResizeTextFieldLinesScene()
    }

    @Test
    fun filled_auto_resize_text_field_lines() = capture("PantrixFilledAutoResizeTextFieldLines") {
        FilledAutoResizeTextFieldLinesScene()
    }

    @Test
    fun text_area() = capture("PantrixTextArea") { TextAreaScene() }

    @Test
    fun filled_text_area() = capture("PantrixFilledTextArea") { FilledTextAreaScene() }

    @Test
    fun text() = capture("PantrixText") { TextScene() }

    @Test
    fun auto_text() = capture("PantrixAutoText") { AutoTextScene() }

    @Test
    fun icon() = capture("PantrixIcon") { IconScene() }

    @Test
    fun image() = capture("PantrixImage") { ImageScene() }

    @Test
    fun avatar() = capture("PantrixAvatar") { AvatarScene() }

    @Test
    fun badge() = capture("PantrixBadge") { BadgeScene() }

    @Test
    fun keycaps() = capture("PantrixKeycaps") { KeycapsScene() }

    @Test
    fun badged_box() = capture("PantrixBadgedBox") { BadgedBoxScene() }

    @Test
    fun chip() = capture("PantrixChip") { ChipScene() }

    @Test
    fun segment_button() = capture("PantrixSegmentButton") { SegmentButtonScene() }

    @Test
    fun button_group() = capture("PantrixButtonGroup") { ButtonGroupScene() }

    @Test
    fun link() = capture("PantrixLink") { LinkScene() }

    @Test
    fun divider() = capture("PantrixDivider") { DividerScene() }

    @Test
    fun spinner() = capture("PantrixSpinner") { SpinnerScene() }

    @Test
    fun skeleton() = capture("PantrixSkeleton") { SkeletonScene() }

    @Test
    fun skeleton_text() = capture("PantrixSkeletonText") { SkeletonTextScene() }

    @Test
    fun surface() = capture("PantrixSurface") { SurfaceScene() }

    @Test
    fun file_drop() = capture("PantrixFileDrop") { FileDropScene() }

    private fun capture(
        name: String,
        scene: @Composable () -> Unit
    ) {
        draw(file = "$name.png", dark = false, scene = scene)
        draw(file = "${name}Dark.png", dark = true, scene = scene)
    }

    /** Draws [scene] in a composition of its own, in the light theme or the [dark] one, and writes its frame. */
    private fun draw(
        file: String,
        dark: Boolean,
        scene: @Composable () -> Unit
    ) = runComposeUiTest {
        setContent { SceneTheme(dark = dark, content = scene) }
        onNodeWithTag(FRAME).captureRoboImage(file)
    }
}

/**
 * Wide enough for the 360dp frame, where Robolectric's default window is 320dp, and tall enough for the tallest scene;
 * mdpi, so that a dp is a pixel.
 */
private const val QUALIFIERS = "w400dp-h800dp-mdpi"
