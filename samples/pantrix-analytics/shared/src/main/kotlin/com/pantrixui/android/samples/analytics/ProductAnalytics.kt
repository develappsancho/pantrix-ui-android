package com.pantrixui.android.samples.analytics

import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import kotlin.time.Clock

/**
 * The app's connector between Pantrix's events and its analytics product: what `PantrixTheme(analytics = …)` is given.
 * Each decision an app makes about its analytics is made here, in one place:
 *
 * - **What is sent, and under which name:** the [TrackingPlan]. A planned event goes by the plan's name with the values
 *   the plan keeps; any other goes as the one [GENERIC_EVENT].
 * - **Whether anything is collected:** the user's [consent]. Until it is [Consent.Granted] no event is kept, and when
 *   it is taken back what waits is dropped.
 * - **When it is sent:** [track] keeps the event and returns, on the UI thread. Batches of [SendPolicy.batch] go when
 *   that many wait, when an event has waited [SendPolicy.every], and when the app calls [flush], as it does when it
 *   goes into the background. Nothing wakes while nothing waits. Sending runs on `sendOn`, never on the UI thread,
 *   one batch at a time.
 * - **What happens while it cannot be sent:** the events wait, [SendPolicy.capacity] of them at most, the oldest
 *   dropped past it. A send that failed is tried again after [SendPolicy.firstRetry], doubled after each failure up to
 *   [SendPolicy.longestRetry], and the events reach the product in the order they happened.
 *
 * Text the user typed is never in a Pantrix event, so nothing this sends holds it either; the keys an app gave its
 * components go only where the plan says they are no personal data.
 *
 * @param plan which events are sent, under which names and with which values.
 * @param transport what hands a batch to the product.
 * @param clock what stamps each event with the moment it happened.
 * @param scope where the timer, the sending and the try again run: the screen's, so that they stop with it. Its
 *   dispatcher is the UI's: the events are handed between [track] and the sending on that one thread.
 * @param policy when it sends, how many events it keeps and how long it waits after a failure.
 * @param sendOn where [transport] is called: off the UI thread.
 */
class ProductAnalytics(
    private val plan: TrackingPlan,
    private val transport: Transport,
    private val clock: Clock,
    private val scope: CoroutineScope,
    private val policy: SendPolicy = SendPolicy(),
    private val sendOn: CoroutineDispatcher = Dispatchers.Default
) : PantrixAnalytics {
    private val waiting = ArrayDeque<ProductEvent>()
    private val outcomes = MutableStateFlow<List<Outcome>>(emptyList())
    private val waitingCount = MutableStateFlow(0)

    /** Held while batches are on their way: one at a time, so that the events reach the product in their order. */
    private val sending = Mutex()

    /** How many times the consent was taken back: a batch is kept only in the consent it was collected in. */
    private var withdrawals = 0

    /** How many sends in a row have failed: what the next try again waits by. */
    private var failures = 0

    /** The try again that waits after a send that failed, or null while none does. */
    private var retry: Job? = null

    /** What sends the events that wait once the first of them has waited long enough, or null while none waits. */
    private var timer: Job? = null

    /** What it did, the latest last: [LOG_LENGTH] outcomes at most. */
    val log: StateFlow<List<Outcome>> = outcomes.asStateFlow()

    /** How many events wait to be sent. */
    val waitingEvents: StateFlow<Int> = waitingCount.asStateFlow()

    /** What the user said of analytics. Anything but [Consent.Granted] drops what waits, and collects nothing more. */
    var consent: Consent = Consent.Unknown
        set(value) {
            if (field == Consent.Granted && value != Consent.Granted) withdrawals++
            field = value
            if (value != Consent.Granted && waiting.isNotEmpty()) {
                val count = waiting.size
                waiting.clear()
                changed()
                stopTimers()
                record(Outcome.Withdrawn(count))
            }
        }

    override fun track(event: PantrixUiEvent) {
        if (consent != Consent.Granted) {
            record(Outcome.NotCollected(event))
            return
        }
        val product = plan.productEventOf(event, clock.now())
        if (waiting.size >= policy.capacity) record(Outcome.Overflowed(waiting.removeFirst()))
        waiting.addLast(product)
        changed()
        record(Outcome.Waiting(product))
        if (waiting.size >= policy.batch) scope.launch { sendWhatWaits(now = false) } else startTimer()
    }

    /**
     * Sends what waits now, a batch at a time, without waiting for the timer or for a try again: what an app calls when
     * it goes into the background, where it may not get another chance. It returns once all of it has been tried, with
     * the batch that was on its way as it was called.
     */
    suspend fun flush() {
        sendWhatWaits(now = true)
    }

    /**
     * Sends batches until nothing waits or a send fails. What is on its way takes along what waits, and a try again is
     * left to its time; a flush, [now], waits for the first to end and not for the second.
     */
    private suspend fun sendWhatWaits(now: Boolean) {
        when {
            now -> sending.lock()
            retry != null || !sending.tryLock() -> return
        }
        try {
            stopTimers()
            while (waiting.isNotEmpty()) {
                val batch = List(minOf(policy.batch, waiting.size)) { waiting.removeFirst() }
                val collectedIn = withdrawals
                changed()
                if (sent(batch)) {
                    failures = 0
                    record(Outcome.Sent(batch))
                } else {
                    tryAgainLater(batch, collectedIn)
                    return
                }
            }
            // What came while a batch was on its way started a timer and has gone with the next batch: the event after
            // it waits its own time.
            stopTimers()
        } finally {
            sending.unlock()
        }
    }

    /** Whether [batch] got to the product: a send that throws did not get there. */
    @Suppress("TooGenericExceptionCaught") // A product's call may fail in any way: the batch waits and is tried again.
    private suspend fun sent(batch: List<ProductEvent>): Boolean = try {
        withContext(sendOn) { transport.send(batch) }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        false
    }

    /**
     * Puts [batch] back before what waits, in its order, and tries again after the wait its failures come to. A batch
     * the user took their consent back from while it was on its way is dropped instead, whether they have given it
     * again or not: it belongs to the consent that [collectedIn] withdrawals had come before.
     */
    private fun tryAgainLater(
        batch: List<ProductEvent>,
        collectedIn: Int
    ) {
        if (withdrawals != collectedIn) {
            record(Outcome.Withdrawn(batch.size))
            return
        }
        stopTimers()
        batch.asReversed().forEach { waiting.addFirst(it) }
        while (waiting.size > policy.capacity) record(Outcome.Overflowed(waiting.removeFirst()))
        changed()
        failures++
        val wait = policy.retryAfter(failures)
        record(Outcome.Failed(batch.size, wait))
        retry = scope.launch {
            delay(wait)
            retry = null
            sendWhatWaits(now = false)
        }
    }

    /** Sends what waits once it has waited [SendPolicy.every], unless a timer or a try again is on its way already. */
    private fun startTimer() {
        if (timer != null || retry != null) return
        timer = scope.launch {
            delay(policy.every)
            timer = null
            sendWhatWaits(now = false)
        }
    }

    /** Stops the timer and the try again: what they were to send is being sent now, or is gone. */
    private fun stopTimers() {
        retry?.cancel()
        retry = null
        timer?.cancel()
        timer = null
    }

    private fun changed() {
        waitingCount.value = waiting.size
    }

    private fun record(outcome: Outcome) {
        outcomes.value = (outcomes.value + outcome).takeLast(LOG_LENGTH)
    }

    private companion object {
        /** How many outcomes the log keeps. */
        const val LOG_LENGTH = 50
    }
}
