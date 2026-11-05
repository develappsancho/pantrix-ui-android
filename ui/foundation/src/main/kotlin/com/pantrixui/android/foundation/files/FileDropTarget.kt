package com.pantrixui.android.foundation.files

import android.app.Activity
import android.content.ClipData
import android.content.ClipDescription
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragAndDropTargetModifierNode
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalContext

/**
 * Takes the files dropped on this element, from another app beside it in a split screen or in a window of its own,
 * as [PantrixFile]s.
 *
 * Compose hands a drop over as a `DragEvent` whose `ClipData` holds content `Uri`s: this turns them into files. It
 * asks the activity for the right to read what another app dropped, which a drop that is not asked for loses.
 *
 * Dragging a file in needs another app beside this one, which a phone seldom has. A drop target is never the only way
 * to give an app a file: put a [FilePicker] beside it, on the same press.
 *
 * ```
 * Box(Modifier.fileDropTarget(onOver = { over = it }) { files -> attach(files) })
 * ```
 *
 * @param enabled whether a drop is taken. A target that is not does not light up either: it is never told
 *   something is over it.
 * @param onOver told true when something that may hold files is dragged over this element, and false when it leaves,
 *   is dropped or the drag ends somewhere else.
 * @param onFiles handed the files of a drop, on the main thread. It is not called for a drop that held none.
 */
public fun Modifier.fileDropTarget(
    enabled: Boolean = true,
    onOver: (Boolean) -> Unit = {},
    onFiles: (List<PantrixFile>) -> Unit
): Modifier = this then FileDropElement(enabled, onOver, onFiles)

internal data class FileDropElement(
    val enabled: Boolean,
    val onOver: (Boolean) -> Unit,
    val onFiles: (List<PantrixFile>) -> Unit
) : ModifierNodeElement<FileDropNode>() {
    override fun create(): FileDropNode = FileDropNode(enabled, onOver, onFiles)

    override fun update(node: FileDropNode) {
        node.callbacks.enabled = enabled
        node.callbacks.onOver = onOver
        node.callbacks.onFiles = onFiles
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "fileDropTarget"
        properties["enabled"] = enabled
    }
}

/** A drop target for files: Compose's own, told what to do with a drop by [takeFiles]. */
internal class FileDropNode(
    enabled: Boolean,
    onOver: (Boolean) -> Unit,
    onFiles: (List<PantrixFile>) -> Unit
) : DelegatingNode(),
    CompositionLocalConsumerModifierNode {
    val callbacks = FileDropCallbacks(enabled, onOver, onFiles) { event, deliver -> event.takeFiles(this, deliver) }

    init {
        delegate(
            DragAndDropTargetModifierNode(
                shouldStartDragAndDrop = { event -> callbacks.enabled && event.mayHoldFiles() },
                target = callbacks
            )
        )
    }

    override fun onDetach() {
        callbacks.detached()
    }
}

/**
 * What a drop target does as a drag comes, goes and drops: tells [onOver] once each time something comes over it or
 * leaves, and hands [onFiles] what [take] takes of a drop, where it takes drops at all and the drop held files.
 */
internal class FileDropCallbacks(
    var enabled: Boolean,
    var onOver: (Boolean) -> Unit,
    var onFiles: (List<PantrixFile>) -> Unit,
    private val take: (DragAndDropEvent, (List<PantrixFile>) -> Unit) -> Boolean
) : DragAndDropTarget {
    /** Whether something is over the element: told once each time it changes, not on every move. */
    private var over = false

    override fun onEntered(event: DragAndDropEvent) = tell(true)

    override fun onExited(event: DragAndDropEvent) = tell(false)

    override fun onEnded(event: DragAndDropEvent) = tell(false)

    override fun onDrop(event: DragAndDropEvent): Boolean {
        tell(false)
        return enabled && take(event) { files -> if (files.isNotEmpty()) onFiles(files) }
    }

    /** A target taken away while something is over it is told nothing more by Compose: what watches it is told here. */
    fun detached() = tell(false)

    private fun tell(now: Boolean) {
        if (over == now) return
        over = now
        onOver(now)
    }
}

/**
 * Whether what this drag carries may be files, as far as can be told before the drop: what is dragged has kinds, and
 * the files of another app carry theirs (`image/png`). A drag of nothing but text, a word from a page, has only a
 * text's kinds, and is no file.
 */
internal fun DragAndDropEvent.mayHoldFiles(): Boolean = mayHoldFiles(toAndroidDragEvent().clipDescription)

/** Whether a drag of [description]'s kinds may be files: it has a kind that is not a text's. */
internal fun mayHoldFiles(description: ClipDescription?): Boolean =
    description != null && (0 until description.mimeTypeCount).any { description.getMimeType(it) !in TEXT_KINDS }

/**
 * Takes the files this drop holds and hands them to [deliver], on the main thread: the content addresses its items
 * hold. True when the drop held something to take, which the system then shows as taken. Those of another app may be
 * read only with the activity's leave, asked for of [node]'s activity while the drop lasts: it is kept until the
 * activity ends.
 */
internal fun DragAndDropEvent.takeFiles(
    node: CompositionLocalConsumerModifierNode,
    deliver: (List<PantrixFile>) -> Unit
): Boolean {
    val event = toAndroidDragEvent()
    val uris = urisOf(event.clipData)
    if (uris.isEmpty()) return false
    val context = node.currentValueOf(LocalContext)
    context.activity()?.requestDragAndDropPermissions(event)
    deliver(uris.map { pantrixFileOf(context.contentResolver, it) })
    return true
}

/** The content addresses [clip]'s items hold: those of its files. An item of text holds none. */
internal fun urisOf(clip: ClipData?): List<Uri> =
    if (clip == null) emptyList() else (0 until clip.itemCount).mapNotNull { clip.getItemAt(it).uri }

/** The kinds a drag of text has: none of them is a file's. */
private val TEXT_KINDS = setOf(
    ClipDescription.MIMETYPE_TEXT_PLAIN,
    ClipDescription.MIMETYPE_TEXT_HTML,
    ClipDescription.MIMETYPE_TEXT_INTENT
)

private fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}
