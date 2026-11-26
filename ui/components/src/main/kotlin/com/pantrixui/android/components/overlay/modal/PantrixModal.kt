package com.pantrixui.android.components.overlay.modal

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/** Where [PantrixModal]'s content sits in the window, which also says how it enters and leaves. */
public enum class ModalPosition {
    /** In the middle of the window's safe area, fading and growing in, as a dialog does. */
    Center,

    /**
     * Near the top of the window's safe area, in the middle across, fading and growing in: a search or a palette,
     * whose field stays where it is while what is under it grows and shrinks.
     */
    Top
}

/**
 * A modal layer of the app's own: a scrim over the whole window, and over it content the app draws, with everything
 * a modal of Pantrix does. It is what `PantrixDialog` and `PantrixCommandPalette` stand on, for a layer neither of
 * them draws: a search with filters of its own, a picture shown large, an editor that fills a phone.
 *
 * ```
 * var searching by rememberSaveable { mutableStateOf(false) }
 * PantrixModal(
 *     visible = searching,
 *     onDismissRequest = { searching = false },
 *     position = ModalPosition.Top,
 *     paneTitle = stringResource(R.string.search)
 * ) {
 *     PantrixSurface(Modifier.widthIn(max = 640.dp), shape = PantrixTheme.shapes.lg) { SearchPanel() }
 * }
 * ```
 *
 * The modal never hides itself. Back, Escape and a press on the scrim call [onDismissRequest], and the caller sets
 * [visible] to false; the content leaves with the theme's motion, and once it has gone nothing of the modal is
 * composed. It enters a frame after its window has first drawn, so that the motion is seen.
 *
 * Focus follows the WAI-ARIA dialog pattern. Opened from the keyboard, the modal moves the focus to the first control
 * of the content, and Tab then goes round inside it and never reaches the app under it; opened by touch, the focus
 * stays where it was, so that no software keyboard rises unasked. Once the modal has closed the focus is where it
 * was. Under the modal the app draws no focus ring. A screen reader hears [paneTitle] as the modal appears, then the
 * content, and last the scrim, as one action called by the theme's word for closing where a press on it dismisses.
 *
 * The modal gives its content no fill, no shape and no width: the content draws itself, as large as it is, in the
 * room [margin] leaves. Where a fold divides the window, the content keeps to the half it was opened from; opened
 * inside a `PantrixWindowFrame`, the modal takes the frame for its window.
 *
 * @param visible whether the modal is shown. Set to false, the content leaves with its motion, and then nothing is
 *   composed.
 * @param onDismissRequest called when the user asks to close the modal: back, Escape, or a press on the scrim.
 * @param modifier applied to the content, inside [margin]: the node it tags is the content as it is drawn, and a press
 *   anywhere on it is the content's, never the scrim's.
 * @param position where the content sits: in the middle of the window, or near its top.
 * @param margin the room kept between the content and the window's safe area, side by side. It is part of the scrim:
 *   a press in it, right beside the content, dismisses as one anywhere else on the scrim does. None, with content
 *   that fills what it is given, makes the content the whole safe area, as an editor on a phone is.
 * @param paneTitle what a screen reader announces as the modal appears: what it is, in a word or two.
 * @param dismissOnScrimClick whether a press on the scrim asks to dismiss. Where it does not, the scrim is a fill a
 *   screen reader passes over.
 * @param dismissOnBack whether back and Escape ask to dismiss.
 * @param scrimColor what is drawn over the app while the modal is shown, fading with the content: the theme's scrim
 *   unless given. The theme's background makes the modal a page of its own, the window's bars and all.
 * @param tagKey the modal's automation key: the content is `Modal_<tagKey>`. A dismissal is reported as a `Modal`
 *   event, `dismiss`, which says whether it came by the scrim or by back.
 * @param content what the modal shows, drawn by the app.
 */
@PantrixComponent(
    name = "Modal",
    category = "overlay",
    description = "A modal layer of the app's own over a scrim, in the middle of the window or near its top: back, " +
        "Escape and the scrim dismiss it, the focus stays inside it, and it keeps to one half of a fold.",
    keywords = ["overlay", "scrim", "lightbox", "custom dialog", "focus trap", "full screen modal", "backdrop"]
)
@PantrixExample(
    title = "A search of the app's own, near the top",
    code = """
var searching by rememberSaveable { mutableStateOf(false) }
PantrixModal(
    visible = searching,
    onDismissRequest = { searching = false },
    position = ModalPosition.Top,
    paneTitle = stringResource(R.string.search),
    tagKey = "search"
) {
    PantrixSurface(Modifier.widthIn(max = 640.dp), shape = PantrixTheme.shapes.lg, elevation = 8.dp) {
        SearchPanel(onOpen = { searching = false })
    }
}
"""
)
@PantrixExample(
    title = "A page of its own on a phone",
    code = """
PantrixModal(
    visible = editing,
    onDismissRequest = { editing = false },
    margin = PaddingValues(),
    paneTitle = stringResource(R.string.edit_note),
    scrimColor = PantrixTheme.colors.background,
    tagKey = "editor"
) {
    NoteEditor(Modifier.fillMaxSize(), onDone = { editing = false })
}
"""
)
@Composable
public fun PantrixModal(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    position: ModalPosition = ModalPosition.Center,
    margin: PaddingValues = PaddingValues(PantrixTheme.spacing.xl),
    paneTitle: String? = null,
    dismissOnScrimClick: Boolean = true,
    dismissOnBack: Boolean = true,
    scrimColor: Color = PantrixTheme.colors.scrim,
    tagKey: String? = null,
    content: @Composable () -> Unit
) {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val tag = rememberPantrixTestTag(COMPONENT, tagKey = tagKey)
    ModalHost(
        visible = visible,
        onDismissRequest = { dismissal ->
            val via = mapOf("via" to dismissal.name.lowercase())
            analytics.track(PantrixUiEvent(COMPONENT, "dismiss", testTag = tag, screen = screen, props = via))
            onDismissRequest()
        },
        scrimColor = scrimColor,
        placement = when (position) {
            ModalPosition.Center -> ModalPlacement.Center
            ModalPosition.Top -> ModalPlacement.Top
        },
        margin = margin,
        dismissOnScrimClick = dismissOnScrimClick,
        dismissOnBack = dismissOnBack,
        paneTitle = paneTitle,
        modifier = modifier.pantrixTestTag(tag),
        content = content
    )
}

/** The name the modal's tag and its events carry. */
private const val COMPONENT = "Modal"
