package com.pantrixui.android.foundation.diagnostics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * The diagnostics of one window: what its checks suspect, and when each suspicion is reported. The outermost theme
 * keeps one for the window its content is drawn in, and the checks inside it report to it, an overlay's among them.
 *
 * A check raises a suspicion on what it is found on, under a key that says what is suspected, and drops it when it no
 * longer holds. Many holders can raise one key, as buttons of the same colours do, and it is one suspicion. It is
 * reported on a frame after it was raised, outside composition and layout, to the diagnostics of each of its holders
 * once, and only once it has held as long as the holder asks ([SuspicionHolder.reportAfterNanos]): what a layout
 * raises half a second ([LASTING_NANOS]), a tag two nodes carry longer than a page transition
 * ([DUPLICATE_TAG_NANOS]). Dropped by all of its holders and raised again, it is reported again.
 *
 * @param scope The coroutine scope of the outermost theme, whose frames the desk waits on.
 */
internal class DiagnosticsDesk(private val scope: CoroutineScope) {
    private val open = mutableMapOf<Any, Suspicion>()
    private var watch: Job? = null

    /** The automation tags of the window's nodes, as the duplicates among them are found. */
    val tags: TagRegister = TagRegister(this)

    /** Whether it is waiting on frames now: while a suspicion it holds is still to be reported. */
    val isWatching: Boolean
        get() = watch?.isActive == true

    /** Raises what [holder] suspects under [key]. */
    fun raise(
        key: Any,
        holder: SuspicionHolder
    ) {
        val suspicion = open.getOrPut(key) { Suspicion() }
        if (suspicion.holders.add(holder)) watchUntilReported()
    }

    /** Drops what [holder] suspected under [key]: it no longer holds there. */
    fun drop(
        key: Any,
        holder: SuspicionHolder
    ) {
        val suspicion = open[key] ?: return
        suspicion.holders.remove(holder)
        if (suspicion.holders.isEmpty()) open.remove(key) else suspicion.forgetTheUnheld()
    }

    /** Waits on frames while a suspicion is still to be reported, and on none after. */
    private fun watchUntilReported() {
        if (isWatching) return
        watch = scope.launch {
            while (open.values.any { it.isPending }) {
                withFrameNanos { now -> open.values.toList().forEach { it.reportDue(now) } }
            }
        }
    }
}

/** What a check suspects on the [SuspicionHolder] it was found on. */
internal interface SuspicionHolder : FindingPlace {
    /** The diagnostics in effect where the holder is. */
    val sink: PantrixDiagnostics

    /**
     * How long it has to hold before it is reported: 0 for at once, [LASTING_NANOS] for what a layout raises, which a
     * row that opens squeezes for a moment, [DUPLICATE_TAG_NANOS] for a tag two nodes carry.
     */
    val reportAfterNanos: Long

    /** The finding as it stands now, or null where it no longer holds. */
    fun finding(): PantrixFinding?
}

/** One key's holders, since when it has been seen, and the diagnostics it has been reported to. */
private class Suspicion {
    val holders = LinkedHashSet<SuspicionHolder>()
    private var since: Long? = null
    private val told = mutableSetOf<PantrixDiagnostics>()

    /** Whether the diagnostics of a holder have yet to be told. */
    val isPending: Boolean
        get() = holders.any { it.sink !in told }

    /** Tells the diagnostics of each holder that are due and not told yet: each once it has held as long as it asks. */
    fun reportDue(now: Long) {
        val first = since ?: now.also { since = it }
        holders.toList().forEach { holder ->
            val sink = holder.sink
            if (sink in told || now - first < holder.reportAfterNanos) return@forEach
            told += sink
            holder.finding()?.let { finding -> sink.deliver(finding, holder) }
        }
    }

    /** Forgets that it told diagnostics no holder is under any longer, so that they are told again if it comes back. */
    fun forgetTheUnheld() {
        told.retainAll(holders.map { it.sink }.toSet())
    }
}

/** Reports [finding] here, with the [place] it was made at where these keep places. */
private fun PantrixDiagnostics.deliver(
    finding: PantrixFinding,
    place: FindingPlace
) {
    if (this is PantrixFindings) report(finding, place) else report(finding)
}

/** The desk of the window the content is drawn in, from its outermost theme; null outside a theme. */
internal val LocalDiagnosticsDesk: ProvidableCompositionLocal<DiagnosticsDesk?> = staticCompositionLocalOf { null }

/** A desk for the window this theme stands for: the outermost theme's. */
@Composable
internal fun rememberDiagnosticsDesk(): DiagnosticsDesk {
    val scope = rememberCoroutineScope()
    return remember(scope) { DiagnosticsDesk(scope) }
}

/** How long a suspicion a layout raises has to hold before it is reported: half a second. */
internal const val LASTING_NANOS: Long = 500_000_000L
