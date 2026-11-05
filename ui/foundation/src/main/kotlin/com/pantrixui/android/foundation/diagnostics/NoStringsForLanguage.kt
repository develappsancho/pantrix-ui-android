package com.pantrixui.android.foundation.diagnostics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.geometry.Rect
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings

/**
 * Raises a suspicion while [diagnostics] are on and the theme speaks English in a language that is not: its [strings]
 * are Pantrix's English ones, which a theme falls back to for a language Pantrix has no strings in, and its [locale]
 * is another language.
 */
@Composable
internal fun CheckThemeStrings(
    locale: PantrixLocale,
    strings: PantrixStrings,
    diagnostics: PantrixDiagnostics,
    desk: DiagnosticsDesk,
    screen: String?
) {
    if (!diagnostics.isOn) return
    val speaksEnglishInAnother = locale.language != ENGLISH && strings == PantrixStrings.English
    if (!speaksEnglishInAnother) return
    DisposableEffect(locale.language, diagnostics, desk, screen) {
        val holder = StringsHolder(diagnostics, locale.language, screen)
        desk.raise(holder.key, holder)
        onDispose { desk.drop(holder.key, holder) }
    }
}

/** A theme whose language has no strings of its own. */
private class StringsHolder(
    override val sink: PantrixDiagnostics,
    private val language: String,
    private val screen: String?
) : SuspicionHolder {
    val key: Any = StringsKey(language)

    override val reportAfterNanos: Long
        get() = 0L

    override fun finding(): PantrixFinding = PantrixFinding(
        check = PantrixCheck.NoStringsForLanguage,
        component = null,
        testTag = null,
        screen = screen,
        message = "The theme's language, $language, has no strings of its own, and the components speak English in " +
            "it. Give the theme strings in that language: PantrixTheme(strings = …).",
        values = mapOf(LANGUAGE to language)
    )

    override fun boundsInWindow(): Rect? = null
}

/** What a theme that speaks English in [language] suspects. */
private data class StringsKey(val language: String)

private const val ENGLISH = "en"
private const val LANGUAGE = "language"
