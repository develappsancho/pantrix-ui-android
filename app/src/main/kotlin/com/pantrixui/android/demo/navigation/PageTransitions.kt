package com.pantrixui.android.demo.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import androidx.navigation3.ui.defaultPredictivePopTransitionSpec
import androidx.navigation3.ui.defaultTransitionSpec
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner

/**
 * Bir sayfadan ötekine geçişin üç görünüşü.
 *
 * @property forward yeni bir sayfa açılırken: giren sayfa ile altında kalan sayfa.
 * @property back bir sayfadan altındakine dönülürken, düğmeyle ya da tuşla.
 * @property swipeBack aynı dönüş parmakla yapılırken, hareketin başladığı kenar verilerek. Bu geçişi saat değil
 *   parmağın ilerleyişi oynatır.
 */
class PageTransitions(
    val forward: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform,
    val back: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform,
    val swipeBack: AnimatedContentTransitionScope<Scene<NavKey>>.(Int) -> ContentTransform
) {
    companion object {
        /**
         * Navigation 3'ün Android'deki geçişleri: sayfa solarak değişir, sistemin geri hareketi altındaki sayfayı
         * parmağın ilerleyişiyle gösterir.
         */
        val Default: PageTransitions = PageTransitions(
            forward = defaultTransitionSpec(),
            back = defaultPopTransitionSpec(),
            swipeBack = defaultPredictivePopTransitionSpec()
        )

        /** Hiçbir şeyin oynamadığı geçişler: sistem hareketi azalt dediğinde. */
        val InPlace: PageTransitions = PageTransitions(
            forward = { inPlace() },
            back = { inPlace() },
            swipeBack = { inPlace() }
        )
    }
}

/** Yerinde değişim: giren sayfa belirir, çıkan kaybolur, hiçbiri oynamaz. */
fun inPlace(): ContentTransform = ContentTransform(EnterTransition.None, ExitTransition.None)

/**
 * Yığının en üstündeki sayfa, Navigation 3'ün [NavDisplay]'i ile; geçişler [transitions]'tan.
 *
 * [NavDisplay] üç geçiş alır ve hangisini soracağına geçiş başlarken karar verir. Yarıda kesilen bir geçişte bu karar
 * eskir: sayfa gelirken parmakla geri dönülürse, çıkan sayfanın görünüşü yine ileri geçişten sorulur ve sayfa parmağı
 * izlemek yerine, ileri geçişte altta kalan sayfa gibi, öteki yana kayar. Bu yüzden ileri geçiş olarak verilen,
 * kendisine ne sorulduğuna bakar: gidilen sayfa çıkılanın altındaysa bu bir dönüştür ve dönüşün görünüşünü verir, o
 * sırada bir geri hareketi sürüyorsa parmakla yapılanınkini.
 */
@Composable
fun PageDisplay(
    backStack: List<NavKey>,
    transitions: PageTransitions,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    entryProvider: (NavKey) -> NavEntry<NavKey>
) {
    // Geri hareketinin şimdiki hâli. Geçiş her sorulduğunda yeniden okunur: sorana daha önce verilmiş bir değer değil.
    val gesture = checkNotNull(LocalNavigationEventDispatcherOwner.current).navigationEventDispatcher.transitionState
    val forwardOrBack: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform =
        remember(transitions, gesture) {
            {
                val swipe = gesture.value as? NavigationEventTransitionState.InProgress
                when {
                    !targetState.isUnder(initialState) -> transitions.forward(this)
                    swipe != null -> transitions.swipeBack(this, swipe.latestEvent.swipeEdge)
                    else -> transitions.back(this)
                }
            }
        }
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = onBack,
        transitionSpec = forwardOrBack,
        popTransitionSpec = transitions.back,
        predictivePopTransitionSpec = transitions.swipeBack,
        entryProvider = entryProvider
    )
}

/** Bu sahnenin sayfası [other]'ın altındaki sayfalardan biri mi: [other]'dan buraya geçiş bir dönüş mü. */
private fun Scene<NavKey>.isUnder(other: Scene<NavKey>): Boolean {
    val page = entries.lastOrNull()?.contentKey
    return other.previousEntries.any { it.contentKey == page }
}
