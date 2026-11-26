package com.pantrixui.android.components.container.listdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * What a [PantrixListDetailScaffold] shows: which item of the list is open, whether its extra pane is shown, and how
 * wide the list was dragged. An app reads it, changes it, and keeps it across a change of configuration and a
 * process's death: [rememberListDetailState] saves it.
 *
 * ```
 * val inbox = rememberListDetailState()
 * PantrixListDetailScaffold(
 *     state = inbox,
 *     list = { Messages(onOpen = { id -> inbox.select(id) }) },
 *     detail = { id -> Message(id) }
 * )
 * ```
 *
 * An item is named by a key the app gives it: a string, the same in every language, that can be saved.
 *
 * @param initialSelectedKey the item open at first, or none.
 */
@Stable
public class ListDetailState(initialSelectedKey: String? = null) {
    /** The key of the item open in the detail pane, or null while none is. */
    public var selectedKey: String? by mutableStateOf(initialSelectedKey)
        private set

    /**
     * Whether the extra pane is shown, the one beside the detail. A scaffold given no extra pane shows none
     * whatever this says.
     */
    public var isExtraVisible: Boolean by mutableStateOf(false)
        private set

    /**
     * How wide the list was made by its handle, or [Dp.Unspecified] while it is as wide as the scaffold's style
     * says. Kept with the rest of the state, and set by an app that remembers a reader's width itself.
     */
    public var listWidth: Dp by mutableStateOf(Dp.Unspecified)

    /** Opens the item [key] in the detail pane: in one pane at a time, the detail takes the list's place. */
    public fun select(key: String) {
        selectedKey = key
    }

    /**
     * Goes back to the list: closes the detail and the extra pane, and no item is open. What the back button, the
     * back gesture and Escape do while the scaffold shows one pane at a time.
     */
    public fun back() {
        isExtraVisible = false
        selectedKey = null
    }

    /** Shows the extra pane: beside the detail where there is room for three panes, in a side sheet elsewhere. */
    public fun showExtra() {
        isExtraVisible = true
    }

    /** Hides the extra pane. */
    public fun hideExtra() {
        isExtraVisible = false
    }

    /** Saves the state as what is open, whether the extra pane is, and the list's width in dp. */
    public companion object {
        /** What [rememberListDetailState] saves a state with. */
        public val Saver: Saver<ListDetailState, *> = listSaver(
            save = { listOf(it.selectedKey, it.isExtraVisible, it.listWidth.value) },
            restore = { saved ->
                ListDetailState(initialSelectedKey = saved[0] as String?).apply {
                    isExtraVisible = saved[1] as Boolean
                    listWidth = (saved[2] as Number).toFloat().dp
                }
            }
        )
    }
}

/**
 * A [ListDetailState] remembered and saved, so that the open item, the extra pane and the list's width come back
 * after a change of configuration and a process's death.
 *
 * @param initialSelectedKey the item open at first, or none.
 */
@Composable
public fun rememberListDetailState(initialSelectedKey: String? = null): ListDetailState =
    rememberSaveable(saver = ListDetailState.Saver) { ListDetailState(initialSelectedKey) }
