package com.pantrixui.android.components.overlay.commandpalette

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import com.pantrixui.android.components.overlay.common.keptWhileOpen
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.adaptive.rememberOverlayWindow

/**
 * What a [PantrixCommandPalette] says of one of its groups besides its commands: a count at its heading's end, whether
 * its commands are still being searched, and a note under them.
 *
 * A group is the [PantrixCommand.group] its commands name. A group given here that none of the commands listed names
 * is listed too while it is [loading] or has a [note], after the groups that have commands, in the order the palette is
 * given them: a viewer's Actions, whose note says why nothing is there. It is listed only while the palette lists
 * something else: where nothing at all matches, the palette's empty place says so.
 *
 * ```
 * PantrixCommandPalette(
 *     …,
 *     groups = listOf(
 *         CommandGroup(name = "Crashes", loading = searchingCrashes, count = "3 matches"),
 *         CommandGroup(name = "Actions", note = "Viewers cannot change projects.")
 *     )
 * )
 * ```
 *
 * @property name the group, as its commands' [PantrixCommand.group] names it.
 * @property note a line under the group's commands, in the quieter colour and the footnote type: why something is not
 *   there, as what a viewer may not do. A screen reader hears it after them.
 * @property noteLeading what stands before the [note]: a mark of the app's own, as a lock. It is given the note's
 *   colour as its content colour, and is a picture to a screen reader unless it says something of its own.
 * @property loading whether the group's commands are still being searched: rows of placeholders stand under its
 *   heading, after the commands it has, and a screen reader hears that it is loading.
 * @property count what the heading writes at its end, as the app words it, "3 matches": a count the palette cannot
 *   make itself, as one a server answered with.
 */
@Immutable
public class CommandGroup(
    public val name: String,
    public val note: String? = null,
    public val loading: Boolean = false,
    public val count: String? = null,
    public val noteLeading: (@Composable () -> Unit)? = null
) {
    override fun equals(other: Any?): Boolean = this === other ||
        (
            other is CommandGroup && name == other.name && note == other.note && loading == other.loading &&
                count == other.count && noteLeading == other.noteLeading
        )

    override fun hashCode(): Int = listOf(name, note, loading, count, noteLeading).hashCode()

    override fun toString(): String = "CommandGroup(name=$name, note=$note, loading=$loading, count=$count)"
}

/** How a [PantrixCommandPalette] is shown. */
public enum class CommandPalettePresentation {
    /** A panel near the top of the window, over a scrim, within the style's margins. The default. */
    Panel,

    /**
     * Over the whole window, the field at its top with a button beside it that closes the palette, in the theme's
     * word for leaving without doing anything: as a phone's search fills its screen.
     */
    FullScreen,

    /**
     * [FullScreen] in a narrow window, the `Compact` width class, and a [Panel] in every wider one. The window is asked
     * as the palette opens, and what it is shown as stays until it has closed.
     */
    Adaptive
}

/**
 * Whether a palette asked to be shown so fills the window while it is [visible] and while it leaves: as it was asked,
 * or where it is [CommandPalettePresentation.Adaptive], as narrow as the window was when it opened.
 */
@Composable
internal fun CommandPalettePresentation.fillsTheWindow(visible: Boolean): Boolean {
    val compact = rememberOverlayWindow().window.widthClass == WindowWidthClass.Compact
    return keptWhileOpen(
        visible,
        when (this) {
            CommandPalettePresentation.Panel -> false
            CommandPalettePresentation.FullScreen -> true
            CommandPalettePresentation.Adaptive -> compact
        }
    )
}
