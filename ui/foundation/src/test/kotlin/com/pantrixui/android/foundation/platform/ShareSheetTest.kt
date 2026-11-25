package com.pantrixui.android.foundation.platform

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * A screen's sheet for sending a text is the one [LocalShareSheet] gives, or none where it gives none; by default
 * Android's chooser over `Intent.ACTION_SEND`, started from the activity the screen is in. Robolectric keeps what an
 * activity starts. The chooser tells the app nothing of what its reader chose, so the answer is that it was shown.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ShareSheetTest {
    /** The sheet given is the one a screen remembers, and a sheet of none is none: a platform without one. */
    @Test
    fun the_sheet_given_is_the_one_a_screen_remembers() = runComposeUiTest {
        val sent = mutableListOf<String>()
        val given = ShareSheet { text, _, onResult ->
            sent += text
            onResult(ShareResult.Shared)
        }
        var remembered: ShareSheet? = null
        var none: ShareSheet? = given
        setContent {
            CompositionLocalProvider(LocalShareSheet provides given) { remembered = rememberShareSheet() }
            CompositionLocalProvider(LocalShareSheet provides null) { none = rememberShareSheet() }
        }
        waitForIdle()
        assertSame(given, remembered)
        assertNull(none)
        val results = mutableListOf<ShareResult>()
        remembered?.share("A link", title = null) { results += it }
        assertEquals(listOf("A link"), sent)
        assertEquals(listOf(ShareResult.Shared), results)
    }

    /** The chooser is started with the text as plain text, its title as the subject and as the chooser's heading. */
    @Test
    fun the_chooser_is_started_with_the_text_and_its_title() = runComposeUiTest {
        var sheet: ShareSheet? = null
        lateinit var activity: ComponentActivity
        setContent {
            sheet = rememberShareSheet()
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        val results = mutableListOf<ShareResult>()
        runOnIdle { checkNotNull(sheet).share(LINK, "Orders") { results += it } }
        val chooser = checkNotNull(shadowOf(activity).nextStartedActivity)
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        assertEquals("Orders", chooser.getCharSequenceExtra(Intent.EXTRA_TITLE)?.toString())
        val send = checkNotNull(chooser.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java))
        assertEquals(Intent.ACTION_SEND, send.action)
        assertEquals("text/plain", send.type)
        assertEquals(LINK, send.getStringExtra(Intent.EXTRA_TEXT))
        assertEquals("Orders", send.getStringExtra(Intent.EXTRA_SUBJECT))
        assertEquals(listOf(ShareResult.Started), results)
    }

    /** A text with no title is sent with no subject. */
    @Test
    fun a_text_with_no_title_has_no_subject() = runComposeUiTest {
        var sheet: ShareSheet? = null
        lateinit var activity: ComponentActivity
        setContent {
            sheet = rememberShareSheet()
            activity = LocalView.current.context.activity() as ComponentActivity
        }
        runOnIdle { checkNotNull(sheet).share(LINK, null) {} }
        val chooser = checkNotNull(shadowOf(activity).nextStartedActivity)
        val send = checkNotNull(chooser.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java))
        assertEquals(false, send.hasExtra(Intent.EXTRA_SUBJECT))
    }
}

private const val LINK = "https://formatico.pantrixui.com/s/2f9"
