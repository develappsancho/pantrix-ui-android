package com.pantrixui.android.foundation.platform

import android.content.ContentResolver
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.pantrixui.android.foundation.l10n.PantrixLocale

/**
 * Android's "high contrast text" accessibility setting, read from the secure settings: what thickens the focus ring.
 *
 * Dark mode is deliberately absent from this file: Compose already provides `isSystemInDarkTheme()`, and
 * reimplementing it would be a worse copy of something maintained upstream.
 */
@Composable
public fun systemIsInHighContrast(): Boolean {
    // Not in the public Settings.Secure constants, but stable since API 21 and the only
    // signal Android exposes for the "high contrast text" toggle.
    return systemSetting(Settings.Secure.getUriFor("high_text_contrast_enabled")) { resolver ->
        Settings.Secure.getInt(resolver, "high_text_contrast_enabled", 0) == 1
    }
}

/**
 * Whether animations are off system-wide: the animator duration scale set to zero, Android's nearest thing to a
 * "reduce motion" setting.
 *
 * Feeds `PantrixMotion.reduceMotion`, which collapses every duration to zero. Components never
 * check this themselves; they ask `motion.duration(...)`, so honouring the setting is one
 * decision instead of a rule each component has to remember.
 */
@Composable
public fun systemReduceMotion(): Boolean {
    // Android has no single "reduce motion" switch; animations being disabled system-wide is
    // the signal apps are expected to honour.
    return systemSetting(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)) { resolver ->
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/**
 * Whether the system is set to tell things apart by more than their colour: the colour correction a colour-blind user
 * turns on, read from the secure settings.
 *
 * Feeds a chart's patterns, where its style leaves them to the system: a series that colour alone tells apart from the
 * next is told by a texture too.
 */
@Composable
public fun systemDifferentiatesWithoutColor(): Boolean {
    // Like "high contrast text", not in the public Settings.Secure constants: the switch of Accessibility > Colour
    // correction, which a user who cannot tell some colours apart turns on.
    return systemSetting(Settings.Secure.getUriFor("accessibility_display_daltonizer_enabled")) { resolver ->
        Settings.Secure.getInt(resolver, "accessibility_display_daltonizer_enabled", 0) == 1
    }
}

/**
 * A setting of the system as [read] reads it now, and again whenever Android says the one at [uri] has changed: a
 * user may turn it on in the quick settings or in the system's own screens while the app is running.
 */
@Composable
private fun systemSetting(
    uri: Uri,
    read: (ContentResolver) -> Boolean
): Boolean {
    val resolver = LocalContext.current.contentResolver
    var on by remember(resolver, uri) { mutableStateOf(read(resolver)) }
    DisposableEffect(resolver, uri) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                on = read(resolver)
            }
        }
        resolver.registerContentObserver(uri, false, observer)
        // What changed between the first reading and the observer's registration told nobody.
        on = read(resolver)
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return on
}

/** The system's locale, including writing direction: the configuration's first locale, followed when it changes. */
@Composable
public fun systemPantrixLocale(): PantrixLocale {
    // Read through LocalConfiguration so a locale change recomposes rather than going stale.
    // Configuration.locales is API 24, which is minSdk, so the deprecated `locale` is never needed.
    val locale = LocalConfiguration.current.locales[0]
    return PantrixLocale.forLanguageTag(locale.toLanguageTag())
}
