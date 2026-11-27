package com.pantrixui.android.demo.page

import com.pantrixui.android.foundation.platform.ClipboardTraits
import kotlin.test.Test
import kotlin.test.assertEquals

/** Bir kopyalamadan sonra snackbar'ın ne dediği: olanı söyler ve sistemin söylediğini yinelemez. */
class CopyMessageTest {
    @Test
    fun a_copy_is_told_where_the_system_does_not_tell_it() {
        assertEquals(DONE, copyMessage(copied = true, traits = ClipboardTraits(), done = DONE, failed = FAILED))
    }

    @Test
    fun a_copy_the_system_shows_itself_is_not_told() {
        val shown = ClipboardTraits(announcedBySystem = true)
        assertEquals(null, copyMessage(copied = true, traits = shown, done = DONE, failed = FAILED))
    }

    /** Kopyalanamayanı sistem göstermez: her platformda uygulama söyler. */
    @Test
    fun a_copy_that_failed_is_told_everywhere() {
        listOf(ClipboardTraits(), ClipboardTraits(announcedBySystem = true), ClipboardTraits(writable = false))
            .forEach { traits ->
                assertEquals(FAILED, copyMessage(copied = false, traits = traits, done = DONE, failed = FAILED))
            }
    }

    private companion object {
        const val DONE = "kopyalandı"
        const val FAILED = "kopyalanamadı"
    }
}
