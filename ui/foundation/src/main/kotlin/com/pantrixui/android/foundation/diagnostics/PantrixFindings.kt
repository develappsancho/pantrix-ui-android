package com.pantrixui.android.foundation.diagnostics

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.requireLayoutCoordinates

/**
 * Keeps what a theme's diagnostics find, for a test to read and for an inspector to show, and hands each finding on to
 * [then] as well.
 *
 * ```
 * val findings = PantrixFindings()
 * setContent { PantrixTheme(diagnostics = findings) { CheckoutScreen() } }
 * assertEquals(emptyList(), findings.all)
 * ```
 *
 * @param then Where each finding goes on to once it is kept: [PantrixDiagnostics.Log] writes it to the log too.
 */
@Stable
public class PantrixFindings(
    private val then: PantrixDiagnostics = PantrixDiagnostics.Off
) : PantrixDiagnostics {
    private val kept = mutableStateListOf<PantrixFinding>()
    private val places = mutableMapOf<PantrixFinding, FindingPlace>()

    /**
     * What has been found since this was made or last cleared, in the order it was found: the list as it is when read,
     * which equals any list of the same findings. A finding that comes back after it was put right is kept once; read
     * in a composition, the list is followed as it grows.
     */
    public val all: List<PantrixFinding>
        get() = kept.toList()

    override fun report(finding: PantrixFinding) {
        if (finding !in kept) kept += finding
        then.report(finding)
    }

    /** Forgets what has been found. */
    public fun clear() {
        kept.clear()
        places.clear()
    }

    /**
     * Where the node [finding] was made on is now, in the coordinates of the window it is drawn in: what an inspector
     * outlines. Null where that node is gone, and for a finding made on no node, as one about a theme's colours.
     */
    public fun boundsOf(finding: PantrixFinding): Rect? = places[finding]?.boundsInWindow()

    /** Keeps [finding] with the [place] it was last made at: where it came back, that is where it is now. */
    internal fun report(
        finding: PantrixFinding,
        place: FindingPlace
    ) {
        places[finding] = place
        report(finding)
    }
}

/** What a finding was made on, as an inspector finds it on the screen. */
internal fun interface FindingPlace {
    /** Where it is in its window now, in pixels, or null where it is no longer there or is not a node. */
    fun boundsInWindow(): Rect?
}

/** Where this node is in its window now, or null where it is not attached or not laid out yet. */
internal fun DelegatableNode.boundsInWindowOrNull(): Rect? =
    if (node.isAttached) requireLayoutCoordinates().takeIf { it.isAttached }?.boundsInWindow() else null
