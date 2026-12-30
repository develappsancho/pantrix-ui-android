package com.pantrixui.android.components.data.listitem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import com.pantrixui.android.components.elements.checkbox.CheckboxMark
import com.pantrixui.android.components.elements.checkbox.checkboxSemantics
import com.pantrixui.android.components.elements.switchbutton.SwitchMark
import com.pantrixui.android.components.elements.switchbutton.switchSemantics
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.theme.PantrixTheme

/** Which control a [PantrixListItem] that takes `checked` is as a whole. */
public enum class ListItemControl {
    /** A switch: a setting that is on or off and takes effect at once. */
    Switch,

    /** A checkbox: one of several rows of which any may be chosen, or a choice a form is submitted with. */
    Checkbox
}

/** The control as it is drawn, for the row that is it: it takes no press and says nothing by itself. */
@Composable
internal fun ControlMark(
    control: ListItemControl,
    checked: Boolean,
    enabled: Boolean
) {
    when (control) {
        ListItemControl.Switch -> SwitchMark(checked, enabled)
        ListItemControl.Checkbox -> CheckboxMark(ToggleableState(checked), enabled)
    }
}

/** The row said to TalkBack as the one [control] it is, with its state in the theme's language. */
@Composable
internal fun Modifier.saidAs(
    control: ListItemControl,
    checked: Boolean,
    enabled: Boolean
): Modifier {
    val strings = PantrixTheme.strings
    val state = ToggleableState(checked)
    return when (control) {
        ListItemControl.Switch -> switchSemantics(checked, strings, enabled, error = false, contentDescription = null)
        ListItemControl.Checkbox -> checkboxSemantics(state, strings, enabled, error = false, contentDescription = null)
    }
}

/**
 * What a press on a row that is a control does: it is felt, reported as a `ListItem` event, `toggle`, with the value
 * asked for, and then [onCheckedChange] is called with it.
 */
@Composable
internal fun ListItemControl.toggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String?
): ListItemPress.Toggle {
    val analytics = PantrixTheme.analytics
    val haptics = PantrixTheme.haptics
    val screen = LocalTestScope.current
    val current by rememberUpdatedState(onCheckedChange)
    val change: (Boolean) -> Unit = remember(analytics, haptics, screen, tag) {
        { asked ->
            haptics.perform(if (asked) HapticType.ToggleOn else HapticType.ToggleOff)
            val props = mapOf("checked" to asked.toString())
            analytics.track(PantrixUiEvent(LIST_ITEM, "toggle", testTag = tag, screen = screen, props = props))
            current(asked)
        }
    }
    val role = when (this) {
        ListItemControl.Switch -> Role.Switch
        ListItemControl.Checkbox -> Role.Checkbox
    }
    return ListItemPress.Toggle(checked, role, change)
}
