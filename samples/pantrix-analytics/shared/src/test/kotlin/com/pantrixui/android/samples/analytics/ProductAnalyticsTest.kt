package com.pantrixui.android.samples.analytics

import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.testing.TestClock
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * The connector's decisions: nothing is collected without consent; a batch goes when it is full, when its first event
 * has waited long enough and when the app flushes, one at a time; a send that failed is tried again later and later
 * with the order kept, and one that got through starts the waits over; the oldest is dropped past what is kept, and
 * consent taken back drops what waits.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ProductAnalyticsTest {
    @Test
    fun nothing_is_collected_before_the_user_says_yes() = runTest {
        val product = FakeProduct()
        val analytics = connector(product, consent = Consent.Unknown)
        analytics.track(pay())
        analytics.flush()
        runCurrent()
        assertEquals(emptyList(), product.batches)
        assertEquals(0, analytics.waitingEvents.value)
        assertEquals(listOf(Outcome.NotCollected(pay())), analytics.log.value)
    }

    @Test
    fun a_batch_goes_when_as_many_wait_as_it_holds() = runTest {
        val product = FakeProduct()
        val analytics = connector(product)
        repeat(POLICY.batch - 1) { analytics.track(more()) }
        runCurrent()
        assertEquals(emptyList(), product.batches, "a batch went before it was full")
        analytics.track(pay())
        runCurrent()
        assertEquals(listOf(List(POLICY.batch - 1) { "quantity_increased" } + "checkout_pay_tapped"), product.names())
        assertEquals(0, analytics.waitingEvents.value)
    }

    @Test
    fun what_waits_goes_once_its_first_event_has_waited_long_enough() = runTest {
        val product = FakeProduct()
        val analytics = connector(product)
        analytics.track(more())
        analytics.track(pay())
        advanceTimeBy(POLICY.every - 1.milliseconds)
        runCurrent()
        assertEquals(emptyList(), product.batches, "sent before its time")
        advanceTimeBy(2.milliseconds)
        runCurrent()
        assertEquals(listOf(listOf("quantity_increased", "checkout_pay_tapped")), product.names())
    }

    @Test
    fun a_flush_sends_what_waits_now() = runTest {
        val product = FakeProduct()
        val analytics = connector(product)
        analytics.track(more())
        analytics.flush()
        assertEquals(listOf(listOf("quantity_increased")), product.names())
    }

    /** Nothing waits, so nothing wakes: no timer runs on a screen nobody touches. */
    @Test
    fun nothing_wakes_while_nothing_waits() = runTest {
        val product = FakeProduct(online = false)
        val analytics = connector(product)
        advanceTimeBy(1.hours)
        runCurrent()
        assertEquals(0, product.calls)
        assertEquals(emptyList(), analytics.log.value)
    }

    /** A send that failed is tried again after a second, then after two, and the events reach the product in order. */
    @Test
    fun a_send_that_failed_is_tried_again_later_and_later_in_the_events_order() = runTest {
        val product = FakeProduct(online = false)
        val analytics = connector(product)
        val events = listOf(more(), less(), more(), more(), pay())
        events.forEach(analytics::track)
        runCurrent()
        assertEquals(Outcome.Failed(size = 5, retryIn = 1.seconds), analytics.log.value.last())
        advanceTimeBy(1.seconds)
        runCurrent()
        assertEquals(Outcome.Failed(size = 5, retryIn = 2.seconds), analytics.log.value.last())
        product.online = true
        advanceTimeBy(2.seconds - 1.milliseconds)
        runCurrent()
        assertEquals(emptyList(), product.batches, "tried before its wait was over")
        advanceTimeBy(2.milliseconds)
        runCurrent()
        val names = listOf("quantity_increased", "quantity_decreased", "quantity_increased", "quantity_increased")
        assertEquals(listOf(names + "checkout_pay_tapped"), product.names())
        assertEquals(3, product.calls)
    }

    /** A send that got through starts the waits over: the next failure is tried again after a second. */
    @Test
    fun a_send_that_gets_through_starts_the_waits_over() = runTest {
        val product = FakeProduct(online = false)
        val analytics = connector(product)
        repeat(POLICY.batch) { analytics.track(more()) }
        runCurrent()
        product.online = true
        advanceTimeBy(1.seconds)
        runCurrent()
        assertEquals(1, product.batches.size)
        product.online = false
        repeat(POLICY.batch) { analytics.track(more()) }
        runCurrent()
        assertEquals(Outcome.Failed(size = POLICY.batch, retryIn = 1.seconds), analytics.log.value.last())
    }

    /** One batch is on its way at a time: the next goes once the product has answered for the one before. */
    @Test
    fun one_batch_is_on_its_way_at_a_time() = runTest {
        val answers = mutableListOf<CompletableDeferred<Boolean>>()
        val analytics = connector(Transport { CompletableDeferred<Boolean>().also { answers += it }.await() })
        repeat(POLICY.batch * 2) { analytics.track(more()) }
        runCurrent()
        assertEquals(1, answers.size, "a second batch went while the first was on its way")
        answers.single().complete(true)
        runCurrent()
        assertEquals(2, answers.size)
    }

    /** A batch that went because it was full takes its timer along: what comes next waits from its own first event. */
    @Test
    fun what_comes_after_a_full_batch_waits_from_its_own_first_event() = runTest {
        val product = FakeProduct()
        val analytics = connector(product)
        repeat(POLICY.batch) { analytics.track(more()) }
        runCurrent()
        advanceTimeBy(POLICY.every / 2)
        analytics.track(pay())
        advanceTimeBy(POLICY.every - 1.milliseconds)
        runCurrent()
        assertEquals(1, product.batches.size, "sent before its time")
        advanceTimeBy(2.milliseconds)
        runCurrent()
        assertEquals(listOf("checkout_pay_tapped"), product.names().last())
    }

    /** A flush does not wait for the try again: the app may not get another chance. */
    @Test
    fun a_flush_does_not_wait_for_a_try_again() = runTest {
        val product = FakeProduct(online = false)
        val analytics = connector(product)
        repeat(POLICY.batch) { analytics.track(more()) }
        runCurrent()
        product.online = true
        analytics.flush()
        assertEquals(1, product.batches.size)
        advanceTimeBy(1.hours)
        runCurrent()
        assertEquals(1, product.batches.size, "the try again sent once more")
    }

    /** Past what is kept the oldest event is dropped and told; the rest go in their order. */
    @Test
    fun past_what_is_kept_the_oldest_event_is_dropped() = runTest {
        val product = FakeProduct(online = false)
        val policy = SendPolicy(batch = 3, every = 30.seconds, capacity = 4)
        val clock = TestClock(START)
        val analytics = connector(product, policy = policy, clock = clock)
        repeat(6) { index ->
            clock.now = START + index.seconds
            analytics.track(more())
        }
        assertEquals(policy.capacity, analytics.waitingEvents.value, "more were kept than the policy keeps")
        runCurrent()
        val dropped = analytics.log.value.filterIsInstance<Outcome.Overflowed>().map { it.event.at }
        assertEquals(listOf(START, START + 1.seconds), dropped)
        product.online = true
        analytics.flush()
        assertEquals(listOf(2, 3, 4, 5).map { START + it.seconds }, product.batches.flatten().map { it.at })
    }

    @Test
    fun consent_taken_back_drops_what_waits_and_collects_no_more() = runTest {
        val product = FakeProduct()
        val analytics = connector(product)
        repeat(3) { analytics.track(more()) }
        analytics.consent = Consent.Denied
        assertEquals(Outcome.Withdrawn(count = 3), analytics.log.value.last())
        assertEquals(0, analytics.waitingEvents.value)
        analytics.track(pay())
        analytics.flush()
        assertEquals(emptyList(), product.batches)
        assertEquals(Outcome.NotCollected(pay()), analytics.log.value.last())
    }

    /** A batch on its way when consent is taken back, which then fails, is dropped and not put back to wait. */
    @Test
    fun a_batch_on_its_way_when_consent_is_taken_back_is_not_kept() = runTest {
        val answer = CompletableDeferred<Boolean>()
        var calls = 0
        val analytics = connector(
            Transport {
                calls++
                answer.await()
            }
        )
        repeat(POLICY.batch) { analytics.track(more()) }
        runCurrent()
        assertEquals(1, calls)
        analytics.consent = Consent.Denied
        answer.complete(false)
        runCurrent()
        assertEquals(Outcome.Withdrawn(count = POLICY.batch), analytics.log.value.last())
        assertEquals(0, analytics.waitingEvents.value)
        advanceTimeBy(1.hours)
        runCurrent()
        assertEquals(1, calls, "a batch the user took back was tried again")
    }

    /**
     * Consent given again is another consent. A batch that was on its way when the first was taken back is dropped
     * where it fails, and only what happened since is kept.
     */
    @Test
    fun a_batch_of_a_consent_taken_back_is_not_kept_in_the_next_one() = runTest {
        val answers = Answers()
        val analytics = connector(answers.transport)
        repeat(POLICY.batch) { analytics.track(more()) }
        runCurrent()
        analytics.consent = Consent.Denied
        analytics.consent = Consent.Granted
        analytics.track(pay())
        answers.given[0].complete(false)
        runCurrent()
        assertEquals(Outcome.Withdrawn(count = POLICY.batch), analytics.log.value.last())
        assertEquals(1, analytics.waitingEvents.value, "what happened since waits")
        backgroundScope.launch { analytics.flush() }
        runCurrent()
        assertEquals(listOf("checkout_pay_tapped"), answers.batches.last())
    }

    /**
     * An event that comes while a batch is on its way goes right after it, and its timer goes with it: the event after
     * that waits its own time.
     */
    @Test
    fun an_event_that_went_along_leaves_no_timer_behind() = runTest {
        val answers = Answers()
        val analytics = connector(answers.transport)
        repeat(POLICY.batch) { analytics.track(more()) }
        runCurrent()
        analytics.track(pay())
        repeat(2) { sent ->
            answers.given[sent].complete(true)
            runCurrent()
        }
        assertEquals(0, analytics.waitingEvents.value, "the event went along")
        advanceTimeBy(POLICY.every / 2)
        analytics.track(less())
        advanceTimeBy(POLICY.every - 1.milliseconds)
        runCurrent()
        assertEquals(2, answers.batches.size, "sent at the time of the event that had gone")
        advanceTimeBy(2.milliseconds)
        runCurrent()
        assertEquals(3, answers.batches.size)
    }

    /** A flush called while a batch is on its way returns when that one has got there and what waited has gone too. */
    @Test
    fun a_flush_waits_for_the_batch_that_is_on_its_way() = runTest {
        val answers = Answers()
        val analytics = connector(answers.transport)
        repeat(POLICY.batch) { analytics.track(more()) }
        runCurrent()
        val flush = backgroundScope.launch { analytics.flush() }
        runCurrent()
        assertTrue(flush.isActive, "it returned with a batch on its way")
        analytics.track(pay())
        answers.given[0].complete(true)
        runCurrent()
        assertTrue(flush.isActive, "it returned with an event on its way")
        answers.given[1].complete(true)
        runCurrent()
        assertTrue(flush.isCompleted)
        assertEquals(0, analytics.waitingEvents.value)
    }

    /** A product's call that throws has not got there: its batch waits and is tried again. */
    @Test
    fun a_send_that_throws_is_one_that_failed() = runTest {
        val analytics = connector(Transport { error("the product's call failed") })
        repeat(POLICY.batch) { analytics.track(more()) }
        runCurrent()
        assertEquals(Outcome.Failed(size = POLICY.batch, retryIn = 1.seconds), analytics.log.value.last())
        assertEquals(POLICY.batch, analytics.waitingEvents.value)
    }

    @Test
    fun each_event_is_stamped_with_when_it_happened() = runTest {
        val product = FakeProduct()
        val clock = TestClock(START)
        val analytics = connector(product, clock = clock)
        analytics.track(more())
        clock.advanceBy(3.seconds)
        analytics.track(pay())
        analytics.flush()
        assertEquals(listOf(START, START + 3.seconds), product.batches.single().map { it.at })
    }

    /** The connector, with consent given unless told, sending on the test's own time. */
    private fun TestScope.connector(
        product: FakeProduct,
        policy: SendPolicy = POLICY,
        clock: TestClock = TestClock(START),
        consent: Consent = Consent.Granted
    ): ProductAnalytics = connector(product.transport, policy, clock, consent)

    private fun TestScope.connector(
        transport: Transport,
        policy: SendPolicy = POLICY,
        clock: TestClock = TestClock(START),
        consent: Consent = Consent.Granted
    ): ProductAnalytics = ProductAnalytics(
        plan = CHECKOUT_PLAN,
        transport = transport,
        clock = clock,
        scope = backgroundScope,
        policy = policy,
        sendOn = StandardTestDispatcher(testScheduler)
    ).also { it.consent = consent }
}

/** A product behind the connector: it keeps what it is sent, and answers false while it is offline. */
private class FakeProduct(var online: Boolean = true) {
    val batches = mutableListOf<List<ProductEvent>>()
    var calls = 0
    val transport = Transport { batch ->
        calls++
        if (online) batches += batch
        online
    }

    /** The names of what each batch held. */
    fun names(): List<List<String>> = batches.map { batch -> batch.map { it.name } }
}

private fun pay() = PantrixUiEvent("Button", "click", "Checkout.Button_pay", CHECKOUT, mapOf("variant" to "Solid"))

private fun more() = PantrixUiEvent("IconButton", "click", "Checkout.IconButton_more", CHECKOUT)

private fun less() = PantrixUiEvent("IconButton", "click", "Checkout.IconButton_less", CHECKOUT)

private val POLICY = SendPolicy(batch = 5, every = 30.seconds, capacity = 50)

private val START = Instant.parse("2026-10-24T09:00:00Z")

/** A product that answers when the test says: the events of each batch by name, and what each of them waits for. */
private class Answers {
    val batches = mutableListOf<List<String>>()
    val given = mutableListOf<CompletableDeferred<Boolean>>()
    val transport = Transport { batch ->
        batches += batch.map { it.name }
        CompletableDeferred<Boolean>().also { given += it }.await()
    }
}
