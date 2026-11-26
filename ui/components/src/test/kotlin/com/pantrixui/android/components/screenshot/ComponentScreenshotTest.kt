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

    @Test
    fun date_picker() = capture("PantrixDatePicker") { DatePickerScene() }

    @Test
    fun date_text_field() = capture("PantrixDateTextField") { DateTextFieldScene() }

    @Test
    fun date_filled_text_field() = capture("PantrixDateFilledTextField") { DateFilledTextFieldScene() }

    @Test
    fun time_picker() = capture("PantrixTimePicker") { TimePickerScene() }

    @Test
    fun time_text_field() = capture("PantrixTimeTextField") { TimeTextFieldScene() }

    @Test
    fun time_filled_text_field() = capture("PantrixTimeFilledTextField") { TimeFilledTextFieldScene() }

    @Test
    fun elastic_date_picker() = capture("PantrixElasticDatePicker") { ElasticDatePickerScene() }

    @Test
    fun carousel() = capture("PantrixCarousel") { CarouselScene() }

    @Test
    fun code_block() = capture("PantrixCodeBlock") { CodeBlockScene() }

    @Test
    fun code_editor() = capture("PantrixCodeEditor") { CodeEditorScene() }

    @Test
    fun code_editor_wrapped() = capture("PantrixCodeEditorWrapped") { CodeEditorWrapScene() }

    @Test
    fun data_table() = capture("PantrixDataTable") { DataTableScene() }

    @Test
    fun diff_view() = capture("PantrixDiffView") { DiffViewScene() }

    @Test
    fun graph() = capture("PantrixGraph") { GraphScene() }

    @Test
    fun json_view() = capture("PantrixJsonView") { JsonViewScene() }

    @Test
    fun lazy_tree_view() = capture("PantrixLazyTreeView") { LazyTreeViewScene() }

    @Test
    fun list_item() = capture("PantrixListItem") { ListItemScene() }

    @Test
    fun page_jump() = capture("PantrixPageJump") { PageJumpScene() }

    @Test
    fun page_size() = capture("PantrixPageSize") { PageSizeScene() }

    @Test
    fun pagination() = capture("PantrixPagination") { PaginationScene() }

    @Test
    fun tag() = capture("PantrixTag") { TagScene() }

    @Test
    fun tree_view() = capture("PantrixTreeView") { TreeViewScene() }

    @Test
    fun accordion() = capture("PantrixAccordion") { AccordionScene() }

    @Test
    fun alert() = capture("PantrixAlert") { AlertScene() }

    @Test
    fun breadcrumb() = capture("PantrixBreadcrumb") { BreadcrumbScene() }

    @Test
    fun card() = capture("PantrixCard") { CardScene() }

    @Test
    fun card_skeleton() = capture("PantrixCardSkeleton") { CardSkeletonScene() }

    @Test
    fun command_palette() = capture("PantrixCommandPalette") { CommandPaletteScene() }

    @Test
    fun diagnostics_inspector() = capture("PantrixDiagnosticsInspector") { DiagnosticsInspectorScene() }

    @Test
    fun dialog() = capture("PantrixDialog") { DialogScene() }

    @Test
    fun empty_state() = capture("PantrixEmptyState") { EmptyStateScene() }

    @Test
    fun list_detail_scaffold() = capture("PantrixListDetailScaffold") { ListDetailScaffoldScene() }

    @Test
    fun menu() = capture("PantrixMenu") { MenuScene() }

    @Test
    fun modal() = capture("PantrixModal") { ModalScene() }

    @Test
    fun multi_select() = capture("PantrixMultiSelect") { MultiSelectScene() }

    @Test
    fun navigation_bar() = capture("PantrixNavigationBar") { NavigationBarScene() }

    @Test
    fun navigation_rail() = capture("PantrixNavigationRail") { NavigationRailScene() }

    @Test
    fun page_scaffold() = capture("PantrixPageScaffold") { PageScaffoldScene() }

    @Test
    fun popover() = capture("PantrixPopover") { PopoverScene() }

    @Test
    fun scaffold() = capture("PantrixScaffold") { ScaffoldScene() }

    @Test
    @Config(qualifiers = WIDE_QUALIFIERS)
    fun scaffold_wide() = capture("PantrixScaffoldWide") { ScaffoldWideScene() }

    @Test
    fun select() = capture("PantrixSelect") { SelectScene() }

    @Test
    fun sheet() = capture("PantrixSheet") { SheetScene() }

    @Test
    fun showcase_scaffold() = capture("PantrixShowcaseScaffold") { ShowcaseScaffoldScene() }

    @Test
    fun sidebar() = capture("PantrixSidebar") { SidebarScene() }

    @Test
    fun sidebar_on_a_fill() = capture("PantrixSidebarOnAFill") { SidebarOnAFillScene() }

    @Test
    fun sidebar_rail() = capture("PantrixSidebarRail") { SidebarRailScene() }

    @Test
    fun sidebar_rail_panel() = capture("PantrixSidebarRailPanel") { SidebarRailPanelScene() }

    @Test
    fun snackbar_host() = capture("PantrixSnackbarHost") { SnackbarHostScene() }

    @Test
    fun status_bar() = capture("PantrixStatusBar") { StatusBarScene() }

    @Test
    fun supporting_pane_scaffold() = capture("PantrixSupportingPaneScaffold") { SupportingPaneScaffoldScene() }

    @Test
    fun tabletop_layout() = capture("PantrixTabletopLayout") { TabletopLayoutScene() }

    @Test
    fun tabs() = capture("PantrixTabs") { TabsScene() }

    @Test
    fun toolbar() = capture("PantrixToolbar") { ToolbarScene() }

    @Test
    fun tooltip() = capture("PantrixTooltip") { TooltipScene() }

    @Test
    fun top_bar() = capture("PantrixTopBar") { TopBarScene() }

    @Test
    fun top_bar_collapsing() = capture("PantrixTopBarCollapsing") { TopBarCollapsingScene() }

    @Test
    fun two_pane() = capture("PantrixTwoPane") { TwoPaneScene() }

    @Test
    fun two_pane_handle() = capture("PantrixTwoPaneHandle") { TwoPaneHandleScene() }

    @Test
    fun lines_on_a_fill() = capture("PantrixLinesOnAFill") { LinesOnAFillScene() }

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

/** A window for the scaffold's wide scene, 840dp by 480dp, which the phone's would cut off. */
private const val WIDE_QUALIFIERS = "w900dp-h600dp-mdpi"
