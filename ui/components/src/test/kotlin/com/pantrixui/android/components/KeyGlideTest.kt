package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.common.KeyGlide
import kotlinx.coroutines.CoroutineScope
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A view scrolled by a key goes as far as the presses ask in all, however fast they come. */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class KeyGlideTest {
    @Test
    fun presses_that_come_faster_than_the_glide_all_count() = runComposeUiTest {
        mainClock.autoAdvance = false
        val scroll = ScrollState(0)
        val glide = KeyGlide(scroll)
        lateinit var scope: CoroutineScope
        setContent {
            scope = rememberCoroutineScope()
            Box(Modifier.height(100.dp).verticalScroll(scroll)) { Box(Modifier.height(5_000.dp)) }
        }
        repeat(5) {
            runOnUiThread { glide.by(40f, scope) }
            mainClock.advanceTimeBy(A_FAST_PRESS)
        }
        mainClock.advanceTimeBy(A_SECOND)
        assertEquals(200, scroll.value, "five steps down")
        // A press back starts from where the view is, and what was left of the way down is given up.
        runOnUiThread { glide.by(400f, scope) }
        mainClock.advanceTimeBy(A_FAST_PRESS)
        runOnUiThread { glide.by(-40f, scope) }
        val turned = scroll.value
        mainClock.advanceTimeBy(A_SECOND)
        assertTrue(scroll.value <= turned, "back up from $turned, at ${scroll.value}")
        // At rest a press goes one step.
        val rest = scroll.value
        runOnUiThread { glide.by(40f, scope) }
        mainClock.advanceTimeBy(A_SECOND)
        assertEquals(rest + 40, scroll.value, "one step")
    }

    private companion object {
        /** About how far apart a key that is held down presses. */
        const val A_FAST_PRESS = 32L
        const val A_SECOND = 2_000L
    }
}
