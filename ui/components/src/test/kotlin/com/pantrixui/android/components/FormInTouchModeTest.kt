package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * In touch mode Android gives no focus to what is only pressed, a select's box, so a form that sends the focus to its
 * first field in error would leave a user with an error out of sight: the field is brought into view all the same.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FormInTouchModeTest {
    @Test
    fun a_select_in_error_comes_into_view_in_touch_mode() = runComposeUiTest {
        lateinit var form: FormState
        lateinit var input: InputModeManager
        setContent {
            PantrixTheme(darkTheme = false) {
                input = LocalInputModeManager.current
                form = rememberFormState()
                val plan = form.field<String?>("plan", null, Rules.required("Choose a plan"))
                Column(Modifier.testTag(PAGE).height(200.dp).verticalScroll(rememberScrollState())) {
                    Spacer(Modifier.height(600.dp))
                    PantrixSelect(field = plan, options = listOf(SelectOption("free", "Free")), label = "Plan")
                    Spacer(Modifier.height(600.dp))
                }
            }
        }
        runOnUiThread { input.requestInputMode(InputMode.Touch) }
        waitForIdle()
        assertEquals(InputMode.Touch, input.inputMode)
        val page = onNodeWithTag(PAGE).fetchSemanticsNode().boundsInRoot
        runOnUiThread {
            form.validateAll()
            assertTrue(form.focusFirstError(), "a field in error is found")
        }
        waitForIdle()
        val select = onNodeWithTag("Select_plan").assertIsNotFocused().fetchSemanticsNode().boundsInRoot
        assertTrue(select.height >= 40f && select.top >= page.top && select.bottom <= page.bottom, "$select in $page")
    }

    private companion object {
        const val PAGE = "page"
    }
}
