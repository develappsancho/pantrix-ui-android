package com.pantrixui.android.foundation.testing

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId

/**
 * Shows the test tags under this node to UI automation: a Maestro flow or UI Automator finds a component by its tag,
 * `Button_save`, in every language.
 *
 * A tag becomes the node's resource id only under a node that says so, and each window has its own nodes: the
 * outermost `PantrixTheme` says so for the app's window, and Pantrix's own dialogs, sheets, menus and popovers for
 * theirs. A window of the app's own, a `Popup` or a `Dialog` it opens itself, is out of reach of both: what it shows
 * puts this on its root, and its tags reach the automation as the app's do.
 *
 * It shows every test tag under it, a `Modifier.testTag` of the app's own too. Where the theme keeps Pantrix's tags out
 * of the semantics tree (`TestTagPolicy.Off`) there are none of those to show.
 */
public fun Modifier.pantrixAutomationRoot(): Modifier = semantics { testTagsAsResourceId = true }
