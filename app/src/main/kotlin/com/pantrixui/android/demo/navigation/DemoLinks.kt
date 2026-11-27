package com.pantrixui.android.demo.navigation

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel

/**
 * Uygulamayı dışarıdan bir sayfada açan bağlantılar: `pantrixui-android://page/<key>`, [DemoRoute.key] ile. Sistem
 * bağlantıyı uygulamanın etkinliğine verir ve etkinlik onu [open]'a iletir; uygulama sayfayı açar ([show]).
 * Maestro'nun flow'ları bir sayfayı böyle açar (app/maestro).
 *
 * Bağlantı, uygulama henüz kurulmadan da gelebilir: onu açan bağlantı `onCreate`'tedir. O yüzden bekler; uygulama
 * kurulunca alır. Aynı anda birden çok bağlantı gelirse yalnızca sonuncusu açılır.
 */
object DemoLinks {
    private val links = Channel<String>(Channel.CONFLATED)

    /** Uygulamanın almadığı bağlantılar, geldikleri sırayla. Uygulama tek bir yerde okur. */
    internal val opened: ReceiveChannel<String> get() = links

    /** Sistemin uygulamaya verdiği [link]'i uygulamaya iletir: tanınmayan bir bağlantı genel bakışı açar. */
    fun open(link: String) {
        links.trySend(link)
    }
}

/** Bağlantılarda sayfadan önceki kısım: düzen ve sunucu. */
const val DEMO_LINK_PREFIX = "pantrixui-android://page/"

/**
 * Hata ayıklama derlemesinin bağlantılarında aynı kısım: sürüm derlemesinin yanına kurulur ve kendi düzenini dinler
 * (app/build.gradle.kts).
 */
const val DEMO_DEBUG_LINK_PREFIX = "pantrixui-android-debug://page/"

/** [route]'u açan bağlantı: `pantrixui-android://page/<key>`. */
val DemoRoute.link: String get() = DEMO_LINK_PREFIX + key

/**
 * [link]'in açtığı sayfa, ya da bağlantı bir sayfanın değilse null. Sonundaki `/`, `?…` ve `#…` sayfayı değiştirmez;
 * düzen ve sunucu büyük harfle de yazılabilir. Hata ayıklama derlemesinin düzeni de aynı sayfayı açar.
 */
fun demoRouteAtLink(link: String): DemoRoute? {
    val prefix = listOf(DEMO_LINK_PREFIX, DEMO_DEBUG_LINK_PREFIX).firstOrNull { link.startsWith(it, ignoreCase = true) }
    val key = prefix?.let { link.drop(it.length).substringBefore('?').substringBefore('#').trimEnd('/') }
    return key?.let(::demoRouteForKey)
}
