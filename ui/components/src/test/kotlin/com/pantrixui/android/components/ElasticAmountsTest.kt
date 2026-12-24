package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.date.elasticdatepicker.AutoRefreshUnit
import com.pantrixui.android.components.date.elasticdatepicker.PantrixAutoRefresh
import com.pantrixui.android.components.date.elasticdatepicker.PantrixElasticDatePicker
import com.pantrixui.android.components.date.elasticdatepicker.amountTyped
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Minutes
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The amounts of the Elastic picker, the quick select's, a relative end's and the refresh's, are written in the
 * language's own digits as the rest of the picker is, whichever digits they are typed in.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ElasticAmountsTest {
    private val changes = mutableListOf<PantrixTimeRange>()
    private val refreshes = mutableListOf<PantrixAutoRefresh>()

    /** The quick select opens at the range on show in Arabic's digits, and counts what is typed in either script. */
    @Test
    fun the_quick_select_s_amount_is_in_the_language_s_digits() = runComposeUiTest {
        show()
        onNodeWithTag("ElasticDatePicker_$KEY.Button_quick_menu").performClick()
        val amount = onNodeWithTag("TextField_${KEY}_amount")
        amount.assert(hasText("١٥"))
        amount.performTextReplacement("4x5")
        amount.assert(hasText("٤٥"))
        amount.performTextReplacement("٣٠")
        amount.assert(hasText("٣٠"))
        onNodeWithTag("Button_${KEY}_quick_apply").performClick()
        assertEquals(listOf(PantrixTimeRange(Relative(-30, Minutes), Now)), changes)
    }

    /** A relative end's amount, as its panel opens and as each digit typed makes the end anew. */
    @Test
    fun a_relative_end_s_amount_is_in_the_language_s_digits() = runComposeUiTest {
        show()
        onNodeWithTag("ElasticDatePicker_$KEY.Button_name").performClick()
        val amount = onNodeWithTag("TextField_${KEY}_start_amount")
        amount.assert(hasText("١٥"))
        amount.performTextReplacement("120")
        amount.assert(hasText("١٢٠"))
        amount.performTextReplacement("٩٠")
        amount.assert(hasText("٩٠"))
        onNodeWithTag("Button_${KEY}_update").performClick()
        assertEquals(listOf(PantrixTimeRange(Relative(-90, Minutes), Now)), changes)
    }

    /** The refresh's amount, and the refresh each script's digits hand over. */
    @Test
    fun the_refresh_s_amount_is_in_the_language_s_digits() = runComposeUiTest {
        show()
        onNodeWithTag("ElasticDatePicker_$KEY.Button_quick_menu").performClick()
        val amount = onNodeWithTag("TextField_${KEY}_auto_refresh_amount")
        amount.assert(hasText("٥"))
        amount.performTextReplacement("10")
        amount.assert(hasText("١٠"))
        amount.performTextReplacement("٢٠")
        amount.assert(hasText("٢٠"))
        assertEquals(listOf(10, 20), refreshes.map { it.every })
    }

    /** What is typed, in each language's digits: its digits alone, no more than four of them, a nought at its start. */
    @Test
    fun what_is_typed_is_written_in_each_language_s_digits() {
        assertEquals("45", PantrixStrings.English.amountTyped("4x5"))
        assertEquals("45", PantrixStrings.Turkish.amountTyped("٤٥"))
        assertEquals("٤٥", PantrixStrings.Arabic.amountTyped("45"))
        assertEquals("٠٧", PantrixStrings.Arabic.amountTyped("٠7"))
        assertEquals("1234", PantrixStrings.English.amountTyped("-12345"))
        assertEquals("", PantrixStrings.Arabic.amountTyped("س"))
        assertEquals(45, PantrixStrings.Arabic.amountTyped("45").toIntOrNull())
    }

    private fun ComposeUiTest.show() {
        var refresh by mutableStateOf(PantrixAutoRefresh(every = 5, unit = AutoRefreshUnit.Minutes))
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                PantrixElasticDatePicker(
                    range = PantrixTimeRange(Relative(-15, Minutes), Now),
                    onRangeChange = { changes += it },
                    autoRefresh = refresh,
                    onAutoRefreshChange = {
                        refreshes += it
                        refresh = it
                    },
                    tagKey = KEY
                )
            }
        }
    }
}

private const val KEY = "amounts"
