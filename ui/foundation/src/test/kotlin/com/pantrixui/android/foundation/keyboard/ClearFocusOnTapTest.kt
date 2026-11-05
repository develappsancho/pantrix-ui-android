package com.pantrixui.android.foundation.keyboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.InspectableValue
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A root that clears the focus on a tap: a tap on what takes no tap puts a field's focus away, and a tap that a field,
 * a button or a scroll takes leaves it where it is.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ClearFocusOnTapTest {
    @Test
    fun a_tap_on_what_takes_no_tap_clears_a_field_s_focus() = runComposeUiTest {
        var pressed = 0
        setContent {
            Column(Modifier.fillMaxSize().clearFocusOnTap()) {
                BasicTextField(rememberTextFieldState(), Modifier.testTag(FIELD).size(200.dp, 40.dp))
                // A control that takes no focus of its own, as a field's clear button: a button that took the focus
                // would take it from the field by itself.
                Box(Modifier.testTag(BUTTON).size(80.dp).focusProperties { canFocus = false }.clickable { pressed++ })
                Box(Modifier.testTag(EMPTY).size(80.dp))
            }
        }
        onNodeWithTag(FIELD).performClick().assertIsFocused()
        // A press in the field moves its caret and keeps its focus.
        onNodeWithTag(FIELD).performTouchInput { click(centerRight) }
        onNodeWithTag(FIELD).assertIsFocused()
        // A button does what it does, and the keyboard stays up for the field.
        onNodeWithTag(BUTTON).performClick()
        assertEquals(1, pressed)
        onNodeWithTag(FIELD).assertIsFocused()

        onNodeWithTag(EMPTY).performClick()
        onNodeWithTag(FIELD).assertIsNotFocused()
    }

    /** A mouse's click in a field is the field's as a touch is: the field keeps the focus it took. */
    @Test
    fun a_mouse_click_in_a_field_keeps_its_focus() = runComposeUiTest {
        setContent {
            Column(Modifier.fillMaxSize().clearFocusOnTap()) {
                BasicTextField(rememberTextFieldState("Ada"), Modifier.testTag(FIELD).size(200.dp, 40.dp))
                Box(Modifier.testTag(EMPTY).size(80.dp))
            }
        }
        onNodeWithTag(FIELD).performMouseInput { click(center) }
        onNodeWithTag(FIELD).assertIsFocused()
        onNodeWithTag(FIELD).performMouseInput { click(centerLeft) }
        onNodeWithTag(FIELD).assertIsFocused()
        onNodeWithTag(EMPTY).performMouseInput { click(center) }
        onNodeWithTag(FIELD).assertIsNotFocused()
    }

    @Test
    fun a_drag_that_scrolls_leaves_the_focus_where_it_is() = runComposeUiTest {
        setContent {
            Column(Modifier.size(200.dp).clearFocusOnTap().verticalScroll(rememberScrollState()).testTag(PAGE)) {
                BasicTextField(rememberTextFieldState(), Modifier.testTag(FIELD).size(200.dp, 40.dp))
                Box(Modifier.height(600.dp))
            }
        }
        onNodeWithTag(FIELD).performClick().assertIsFocused()
        onNodeWithTag(PAGE).performTouchInput { swipeUp() }
        onNodeWithTag(FIELD).assertIsFocused()
    }

    @Test
    fun the_modifier_names_itself_to_the_inspector() {
        val inspected = Modifier.clearFocusOnTap() as InspectableValue
        assertEquals("clearFocusOnTap", inspected.nameFallback)
    }

    private companion object {
        const val FIELD = "field"
        const val BUTTON = "button"
        const val EMPTY = "empty"
        const val PAGE = "page"
    }
}
