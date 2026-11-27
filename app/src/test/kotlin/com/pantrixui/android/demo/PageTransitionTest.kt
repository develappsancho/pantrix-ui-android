package com.pantrixui.android.demo

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.pantrixui.android.demo.navigation.PageDisplay
import com.pantrixui.android.demo.navigation.PageTransitions
import com.pantrixui.android.demo.navigation.back
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Sayfalar arasındaki geçişler, Robolectric'te çizilerek. Uygulamanın geçişlerinin yerine burada ölçülebilen geçişler
 * verilir: ileride sayfa sağdan gelir ve alttaki çeyrek genişlik sola kayar, geride tersi olur. Düğmeyle dönüş ağır başlar, parmakla dönüş parmağın gittiği kadar gider: hangisinin
 * oynadığı sayfanın yerinden okunur.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PageTransitionTest {
    private data object Root : NavKey

    private data object Page : NavKey

    private data object Detail : NavKey

    private val swipes = DirectNavigationEventInput()

    @Test
    fun a_page_arrives_from_the_end_and_the_one_under_it_moves_a_quarter_as_far_away() = runComposeUiTest {
        val backStack = pages()
        backStack.add(Page)
        advanceTimeBy(DURATION / 2L)
        // Geçiş, yığın değiştikten bir iki kare sonra başlar: sayfanın yeri saate değil, öteki sayfaya göre sınanır.
        val travelled = WIDTH - left("Page")
        assertTrue(travelled > WIDTH / 4 && travelled < WIDTH * 3 / 4, "the page is $travelled of the way in")
        assertClose(-travelled / 4, left("Root"))
    }

    /** Altında başka sayfalar olan bir sayfadan açılan sayfa da öyle gelir: bu bir dönüş değildir. */
    @Test
    fun a_page_opened_from_a_page_arrives_as_one_opened_from_the_root_does() = runComposeUiTest {
        val backStack = pages()
        backStack.add(Page)
        advanceTimeBy(DURATION * 2L)
        backStack.add(Detail)
        advanceTimeBy(DURATION / 2L)
        val travelled = WIDTH - left("Detail")
        assertTrue(travelled > WIDTH / 4 && travelled < WIDTH * 3 / 4, "the page is $travelled of the way in")
        assertClose(-travelled / 4, left("Page"))
    }

    @Test
    fun a_back_by_button_moves_the_page_out_by_the_end_it_came_from() = runComposeUiTest {
        val backStack = pages()
        backStack.add(Page)
        advanceTimeBy(DURATION * 2L)
        backStack.back()
        advanceTimeBy(DURATION / 2L)
        // Düğmeyle dönüşün ağır başlangıcı: sürenin yarısında yolun çeyreğine varmamıştır.
        val travelled = left("Page")
        assertTrue(travelled > 0.dp && travelled < WIDTH / 4, "the page is $travelled of the way out")
        assertClose(-(WIDTH - travelled) / 4, left("Root"))
    }

    @Test
    fun a_swipe_back_moves_the_page_with_the_finger_and_uncovers_the_one_under_it() = runComposeUiTest {
        val backStack = pages()
        backStack.add(Page)
        advanceTimeBy(DURATION * 2L)
        swipes.backStarted(swipeAt(0f))
        swipes.backProgressed(swipeAt(0.5f))
        advanceTimeBy(DURATION * 2L)
        assertEquals(WIDTH / 2, left("Page"))
        assertEquals(-WIDTH / 8, left("Root"))
    }

    /**
     * Sayfa gelirken başlayan bir kaydırma da sayfayı parmakla birlikte götürür. Kütüphane yarıda kesilen geçişte
     * çıkan sayfanın görünüşünü ileri geçişten alıyordu: sayfa parmağın tersine, çeyrek genişlik sola kayıyordu.
     *
     * Alttaki sayfanın dönüşünü kütüphane kendi yayıyla oynatır: parmaktan önce yerine varır, burada yalnızca yolda
     * olduğu sınanır.
     */
    @Test
    fun a_swipe_back_begun_while_the_page_is_still_arriving_moves_it_with_the_finger_too() = runComposeUiTest {
        val backStack = pages()
        backStack.add(Page)
        advanceTimeBy(DURATION / 5L)
        swipes.backStarted(swipeAt(0f))
        listOf(0.25f, 0.5f, 0.75f).forEach { progress ->
            swipes.backProgressed(swipeAt(progress))
            // Gelişin kendi hareketi biter; parmak olduğu yerde durur.
            advanceTimeBy(DURATION * 2L)
            assertEquals(WIDTH * progress, left("Page"), "the page, with the finger at $progress")
            assertTrue(left("Root") > -WIDTH / 4 && left("Root") <= 0.dp, "the page under is at ${left("Root")}")
        }
    }

    @Test
    fun a_swipe_from_the_other_edge_moves_the_page_the_other_way_arriving_or_not() = runComposeUiTest {
        val backStack = pages()
        backStack.add(Page)
        advanceTimeBy(DURATION * 2L)
        swipes.backStarted(swipeAt(0f, NavigationEvent.EDGE_RIGHT))
        swipes.backProgressed(swipeAt(0.5f, NavigationEvent.EDGE_RIGHT))
        advanceTimeBy(DURATION * 2L)
        assertEquals(-WIDTH / 2, left("Page"))
        swipes.backCompleted()
        advanceTimeBy(DURATION * 2L)
        // Bir kez daha, bu kez sayfa gelirken.
        backStack.add(Page)
        advanceTimeBy(DURATION / 5L)
        swipes.backStarted(swipeAt(0f, NavigationEvent.EDGE_RIGHT))
        swipes.backProgressed(swipeAt(0.5f, NavigationEvent.EDGE_RIGHT))
        advanceTimeBy(DURATION * 2L)
        assertEquals(-WIDTH / 2, left("Page"))
    }

    @Test
    fun a_swipe_begun_while_the_page_is_still_arriving_ends_as_any_other() = runComposeUiTest {
        val backStack = pages()
        backStack.add(Page)
        advanceTimeBy(DURATION / 5L)
        swipes.backStarted(swipeAt(0f))
        swipes.backProgressed(swipeAt(0.5f))
        advanceTimeBy(DURATION * 2L)
        // Bırakılan hareket geri alınır: sayfa yerine oturur.
        swipes.backCancelled()
        advanceTimeBy(DURATION * 2L)
        assertEquals(listOf<NavKey>(Root, Page), backStack.toList())
        assertEquals(0.dp, left("Page"))
        // Sonuna kadar götürülen hareket sayfayı kapatır.
        swipes.backStarted(swipeAt(0f))
        swipes.backProgressed(swipeAt(0.75f))
        swipes.backCompleted()
        advanceTimeBy(DURATION * 2L)
        assertEquals(listOf<NavKey>(Root), backStack.toList())
        assertEquals(0.dp, left("Root"))
        onNodeWithTag("Page").assertDoesNotExist()
    }

    /** Geri düğmesiyle de öyle: sayfa gelirken basılan geri, gelişi olduğu yerden geri sarar. */
    @Test
    fun a_back_by_button_while_the_page_is_still_arriving_sends_it_back_the_way_it_came() = runComposeUiTest {
        val backStack = pages()
        backStack.add(Page)
        advanceTimeBy(DURATION / 5L)
        val arriving = left("Page")
        backStack.back()
        repeat(FRAMES_TO_TURN) { advanceTimeByFrame() }
        assertTrue(left("Page") > arriving, "the page went from $arriving to ${left("Page")}")
        advanceTimeBy(DURATION * 2L)
        assertEquals(0.dp, left("Root"))
        onNodeWithTag("Page").assertDoesNotExist()
    }

    /**
     * Tersi de: sayfa çıkarken yeniden açılırsa geri gelir. Altındaki sayfa ileri geçişteki gibi uzakta kalır; dönüş
     * geçişindeki çıkan sayfa gibi öteki kenara doğru gitmez.
     */
    @Test
    fun a_page_opened_again_while_it_is_still_leaving_comes_back_over_the_one_under_it() = runComposeUiTest {
        val backStack = pages()
        backStack.add(Page)
        advanceTimeBy(DURATION * 2L)
        backStack.back()
        advanceTimeBy(DURATION / 5L)
        backStack.add(Page)
        repeat(FRAMES_OF_A_TRANSITION) {
            advanceTimeByFrame()
            val lists = onAllNodesWithTag("Root").fetchSemanticsNodes()
            if (lists.isNotEmpty()) assertTrue(left("Root") <= 0.dp, "the page under is at ${left("Root")}")
        }
        advanceTimeBy(DURATION * 2L)
        assertEquals(listOf<NavKey>(Root, Page), backStack.toList())
        assertEquals(0.dp, left("Page"))
    }

    /** Parmakla kapatılan sayfa çıkarken yeniden açılırsa da öyle. */
    @Test
    fun a_page_opened_again_while_a_swipe_is_still_taking_it_away_comes_back_the_same() = runComposeUiTest {
        val backStack = pages()
        backStack.add(Page)
        advanceTimeBy(DURATION * 2L)
        swipes.backStarted(swipeAt(0f))
        swipes.backProgressed(swipeAt(0.5f))
        advanceTimeBy(DURATION / 5L)
        swipes.backCompleted()
        repeat(FRAMES_TO_TURN) { advanceTimeByFrame() }
        assertEquals(listOf<NavKey>(Root), backStack.toList())
        backStack.add(Page)
        repeat(FRAMES_OF_A_TRANSITION) {
            advanceTimeByFrame()
            val lists = onAllNodesWithTag("Root").fetchSemanticsNodes()
            if (lists.isNotEmpty()) assertTrue(left("Root") <= 0.dp, "the page under is at ${left("Root")}")
        }
        advanceTimeBy(DURATION * 2L)
        assertEquals(0.dp, left("Page"))
    }

    /**
     * Kök sayfayı gösteren bir [com.pantrixui.android.demo.navigation.PageDisplay] kurar ve geri yığınını döner.
     * Saat elle ilerler.
     */
    private fun ComposeUiTest.pages(): SnapshotStateList<NavKey> {
        val backStack = mutableStateListOf<NavKey>(Root)
        mainClock.autoAdvance = false
        setContent {
            Swipes()
            PageDisplay(
                backStack = backStack,
                transitions = Measurable,
                onBack = { backStack.back() },
                modifier = Modifier.size(WIDTH),
                entryProvider = { key ->
                    NavEntry(key) {
                        Box(
                            Modifier.fillMaxSize().testTag(key.toString())
                        )
                    }
                }
            )
        }
        advanceTimeBy(DURATION * 2L)
        return backStack
    }

    /** Testin geri hareketlerini, sistemin hareketleri gibi, uygulamanın dinlediği yere bağlar. */
    @Composable
    private fun Swipes() {
        val dispatcher = checkNotNull(LocalNavigationEventDispatcherOwner.current).navigationEventDispatcher
        DisposableEffect(dispatcher) {
            dispatcher.addInput(swipes)
            onDispose { dispatcher.removeInput(swipes) }
        }
    }

    private fun ComposeUiTest.left(tag: String): Dp = onNodeWithTag(tag).getUnclippedBoundsInRoot().left

    /** [edge] kenarından başlamış bir geri hareketinin, yolun [progress] kadarındaki olayı. */
    private fun swipeAt(
        progress: Float,
        edge: Int = NavigationEvent.EDGE_LEFT
    ) = NavigationEvent(swipeEdge = edge, progress = progress)

    /** İki ölçü bir pikselin içinde aynı: bir kayma tam piksele yuvarlanır. */
    private fun assertClose(
        expected: Dp,
        actual: Dp
    ) = assertTrue((expected - actual).value in -1f..1f, "expected $expected, was $actual")

    private companion object {
        const val DURATION = 500

        /** Yarıda kesilen bir geçişin yön değiştirmesi için geçen kare sayısı: bir iki kare eski yönde sürer. */
        const val FRAMES_TO_TURN = 5

        /** Bir geçişin tamamı, kare kare: [DURATION] kadar 16 milisaniyelik kare. */
        const val FRAMES_OF_A_TRANSITION = DURATION / 16

        val WIDTH = 400.dp

        val Steady = tween<IntOffset>(DURATION, easing = LinearEasing)

        /** Ağır başlayan bir hareket: yarı sürede yolun sekizde biri. */
        val SlowStart = tween<IntOffset>(DURATION, easing = { it * it * it })

        val Measurable = PageTransitions(
            forward = {
                ContentTransform(
                    slideIntoContainer(SlideDirection.Left, Steady),
                    slideOutOfContainer(SlideDirection.Left, Steady) { it / 4 }
                )
            },
            back = {
                ContentTransform(
                    slideIntoContainer(SlideDirection.Right, SlowStart) { it / 4 },
                    slideOutOfContainer(SlideDirection.Right, SlowStart)
                )
            },
            // Sayfa, parmağın geldiği kenardan uzağa çıkar.
            swipeBack = { edge ->
                val away =
                    if (edge == NavigationEvent.EDGE_LEFT) SlideDirection.Right else SlideDirection.Left
                ContentTransform(
                    slideIntoContainer(away, Steady) { it / 4 },
                    slideOutOfContainer(away, Steady)
                )
            }
        )
    }
}
