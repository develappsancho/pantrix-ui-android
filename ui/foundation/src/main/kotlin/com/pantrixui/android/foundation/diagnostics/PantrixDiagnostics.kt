package com.pantrixui.android.foundation.diagnostics

import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

/** A kind of defect that only a running screen shows, which a theme's diagnostics look for while they are on. */
public enum class PantrixCheck {
    /**
     * Two nodes of one window carry the same automation tag, and a test that looks for it cannot tell which of them
     * it found.
     */
    DuplicateTestTag,

    /**
     * A colour is hard to read on the colour it is drawn on: text under 4.5:1, large text and the mark of a control
     * under 3:1, as WCAG 2.2 measures them.
     */
    LowContrast,

    /** A control is laid out in less room than Android's touch target, and answers to a press in less than it. */
    SmallTouchTarget,

    /** What a screen reader says for a control or a picture is blank. */
    MissingName,

    /** The theme's language has no strings of its own, and the components speak English in it. */
    NoStringsForLanguage,

    /** A keyboard shortcut is heard first by a node around the one it is on, and never runs there. */
    ShadowedShortcut,

    /**
     * A graph's links run in a circle: the link that closes it is drawn backwards and lays nothing out, where the
     * graph was most likely meant to have none.
     */
    GraphCycle
}

/**
 * What a check found: which check, where, and why.
 *
 * @property check The check that found it.
 * @property component The component it was found in, e.g. `Button`, or null where no component is known.
 * @property testTag The automation tag of the node it was found on, or null where the node carries none.
 * @property screen The enclosing `TestScope` chain, e.g. `Checkout.PaymentForm`, or null outside one.
 * @property message What is wrong and how it is put right, in English: a developer reads it, not the app's user.
 * @property values The measured values the message speaks of, such as the `ratio` a contrast has and the one it needs.
 */
@Immutable
public data class PantrixFinding(
    public val check: PantrixCheck,
    public val component: String?,
    public val testTag: String?,
    public val screen: String?,
    public val message: String,
    public val values: Map<String, String> = emptyMap()
)

/**
 * Where a theme's diagnostics send what they find.
 *
 * [Off], the default, turns the checks off as well: they return at their first line, and a release build pays next to
 * nothing for them. Pantrix does not know what kind of build it runs in, so an app turns them on in its debug build:
 * `PantrixTheme(diagnostics = if (BuildConfig.DEBUG) PantrixDiagnostics.Log else PantrixDiagnostics.Off)`. A test or an
 * inspector keeps them with [PantrixFindings].
 *
 * A finding is reported once while it lasts, and again if it comes back after it was put right. A squeezed touch
 * target, which a layout makes, is reported once it has lasted half a second: a row that opens squeezes what it holds
 * for a moment. Two nodes with one tag are reported once they have lasted a second and a half, longer than a page
 * transition, which shows the page that goes and the one that comes together.
 */
public fun interface PantrixDiagnostics {
    /** Called with each [finding] on the UI thread, outside composition and layout. */
    public fun report(finding: PantrixFinding)

    /** Holds [Off] and [Log]. */
    public companion object {
        /** Turns the checks off: nothing is looked for, and nothing is reported. */
        public val Off: PantrixDiagnostics = PantrixDiagnostics { }

        /** Writes each finding to Logcat, as a warning under the tag `Pantrix`. */
        public val Log: PantrixDiagnostics = PantrixDiagnostics { finding -> logFinding(finding.written()) }
    }
}

/**
 * Where the checks of the components inside a theme send what they find: the theme's `diagnostics`.
 *
 * A theme whose diagnostics change while its content is shown turns the checks of that content on or off at once.
 */
public val LocalPantrixDiagnostics: ProvidableCompositionLocal<PantrixDiagnostics> =
    compositionLocalOf { PantrixDiagnostics.Off }

/** Whether these diagnostics look for anything: all but [PantrixDiagnostics.Off] do. */
internal val PantrixDiagnostics.isOn: Boolean
    get() = this !== PantrixDiagnostics.Off

/** The finding as a line of a log: `Pantrix LowContrast: message (component Button, tag Pay.Button_go, ratio 2.9)`. */
internal fun PantrixFinding.written(): String {
    val where = listOfNotNull(
        component?.let { "component $it" },
        testTag?.let { "tag $it" },
        screen?.let { "screen $it" }
    ) + values.map { (name, value) -> "$name $value" }
    return if (where.isEmpty()) "Pantrix $check: $message" else "Pantrix $check: $message (${where.joinToString()})"
}

/** Writes [line] to Logcat, as a warning under the tag `Pantrix`. */
private fun logFinding(line: String) {
    Log.w(LOG_TAG, line)
}

private const val LOG_TAG = "Pantrix"
