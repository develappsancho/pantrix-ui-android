package com.pantrixui.android.demo.navigation

import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import com.pantrixui.android.demo.catalog.Bilingual
import com.pantrixui.android.demo.shell.DemoIcons
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/**
 * Uygulamanın üç bölümü: dar pencerede alt bar'ın üç düğmesi, geniş pencerede yan menünün en üstündeki iki satır ve
 * en altındaki "Ayarlar".
 */
enum class DemoSection(
    val title: Bilingual,
    val icon: ImageVector
) {
    Overview(title = Bilingual(tr = "Genel Bakış", en = "Overview"), icon = DemoIcons.Home),
    Components(title = Bilingual(tr = "Bileşenler", en = "Components"), icon = DemoIcons.Grid),
    Settings(title = Bilingual(tr = "Ayarlar", en = "Settings"), icon = DemoIcons.Sliders)
}

/**
 * Uygulamanın sayfaları ve onları açan Navigation 3 anahtarları: genel bakış, katalog, her bileşenin kendi sayfası ve
 * ayarlar.
 *
 * Anahtarlar serileştirilebilir: geri yığını ekran dönünce ve sistem uygulamayı arka planda kapatıp yeniden açınca
 * kaybolmaz. Bir bileşenin sayfası bileşenin kendisini değil adını taşır.
 *
 * Yığının kökü her zaman [Overview]'dur. Katalog onun, bir bileşenin sayfası kataloğun üstüne açılır: bir sayfadan
 * geri hep kataloğa, katalogdan geri genel bakışa döner. "Ayarlar" ne açıksa onun üstüne açılır ve kapanınca altındaki
 * yine görünür: bir bileşene bakarken tema değiştirilip aynı sayfaya dönülür.
 */
@Serializable
sealed interface DemoRoute : NavKey {
    /** Üst bar'da yazan başlık, iki dilde. */
    val title: Bilingual

    /** Dilden bağımsız anahtar: sayfayı açan bağlantının, `pantrixui-android://page/<key>`, ve yan menüdeki satırının. */
    val key: String

    /** Sayfanın bölümü: navigasyonda o bölümün düğmesi seçili görünür. */
    val section: DemoSection

    /** Genel bakış: yığının kökü, uygulamanın açıldığı sayfa. */
    @Serializable
    data object Overview : DemoRoute {
        override val title: Bilingual get() = Bilingual(tr = "Pantrix UI", en = "Pantrix UI")
        override val key: String get() = "overview"
        override val section: DemoSection get() = DemoSection.Overview
    }

    /** Katalog: bütün sayfaların aranabilen listesi. */
    @Serializable
    data object Components : DemoRoute {
        override val title: Bilingual get() = DemoSection.Components.title
        override val key: String get() = "components"
        override val section: DemoSection get() = DemoSection.Components
    }

    /** Bir bileşenin sayfası. [name], [DemoComponent]'teki adıdır. */
    @Serializable
    data class Component(val name: String) : DemoRoute {
        /** Sayfanın bileşeni, adından bulunur. */
        val component: DemoComponent get() = DemoComponent.valueOf(name)

        override val title: Bilingual get() = component.title
        override val key: String get() = component.key
        override val section: DemoSection get() = DemoSection.Components
    }

    /** Görünüş ayarları. */
    @Serializable
    data object Settings : DemoRoute {
        override val title: Bilingual get() = DemoSection.Settings.title
        override val key: String get() = "settings"
        override val section: DemoSection get() = DemoSection.Settings
    }
}

/** Bölümün ilk sayfası: navigasyondaki düğmesinin açtığı anahtar. */
val DemoSection.route: DemoRoute
    get() = when (this) {
        DemoSection.Overview -> DemoRoute.Overview
        DemoSection.Components -> DemoRoute.Components
        DemoSection.Settings -> DemoRoute.Settings
    }

/** [DemoRoute.key]'i [key] olan sayfa, ya da öyle bir sayfa yoksa null. */
fun demoRouteForKey(key: String): DemoRoute? = DemoSection.entries.map { it.route }.firstOrNull { it.key == key }
    ?: DemoComponent.entries.firstOrNull { it.key == key }?.let { DemoRoute.Component(it.name) }

/**
 * Geri yığınının nasıl saklandığı: her sayfa türü kendi serileştiricisiyle kaydedilir. Bir anahtarın serileştiricisi
 * yansımayla aranmaz; küçültülmüş bir sürüm derlemesinde de bulunur.
 */
val demoNavigationConfiguration: SavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(DemoRoute.Overview::class, DemoRoute.Overview.serializer())
            subclass(DemoRoute.Components::class, DemoRoute.Components.serializer())
            subclass(DemoRoute.Component::class, DemoRoute.Component.serializer())
            subclass(DemoRoute.Settings::class, DemoRoute.Settings.serializer())
        }
    }
}

/**
 * Bir bileşenin sayfasını açar: katalogdan, yan menüden ya da genel bakıştan. Sayfa kataloğun üstünde tek başına
 * durur; açık olan başka bir bileşenin sayfasının yerini alır, üstüne yığılmaz. Zaten açıksa bir şey olmaz.
 *
 * Yığındaki tek bir değişikliktir: geçiş bir kez oynar.
 */
fun MutableList<NavKey>.open(component: DemoComponent) {
    val page = DemoRoute.Component(component.name)
    if (lastOrNull() != page) become(DemoRoute.Overview, DemoRoute.Components, page)
}

/**
 * Navigasyondaki bir bölüm düğmesine basılınca olan:
 * - Açık bölümün kendi düğmesi o bölümün başına döner: bir bileşenin sayfasından kataloğa. Başındaysa bir şey olmaz.
 * - "Ayarlar" ne açıksa onun üstüne açılır.
 * - "Ayarlar"dan başka bir bölüme geçmek önce onu kapatır. Altında istenen bölümün bir sayfası varsa o görünür:
 *   "Bileşenler"de bir bileşenin sayfası açıkken ayarlara gidip dönülünce yine o sayfadır. Yoksa bölümün başı açılır.
 *
 * Kök, yani genel bakış, yığında hep kalır: yığın beklenmedik bir şekle girmiş olsa da.
 */
fun MutableList<NavKey>.select(section: DemoSection) {
    val open = (lastOrNull() as? DemoRoute)?.section
    Snapshot.withMutableSnapshot {
        when {
            section == open -> {
                if (section == DemoSection.Components) startOf(section)
            }

            section == DemoSection.Settings -> {
                add(DemoRoute.Settings)
            }

            else -> {
                remove(DemoRoute.Settings)
                if ((lastOrNull() as? DemoRoute)?.section != section) startOf(section)
            }
        }
        if (firstOrNull() != DemoRoute.Overview) add(0, DemoRoute.Overview)
    }
}

/** Yan menüde ya da bir bağlantıda seçilen sayfaya gider: bir bölümün başına [select] ile, bir bileşene [open] ile. */
fun MutableList<NavKey>.go(route: DemoRoute) {
    when (route) {
        is DemoRoute.Component -> open(route.component)
        else -> select(route.section)
    }
}

/** Bir önceki sayfaya döner: üst bar'daki geri düğmesi ve sistemin geri hareketi. Kökte bir şey yapmaz. */
fun MutableList<NavKey>.back() {
    if (size > 1) removeAt(lastIndex)
}

/**
 * Bir bağlantının gösterdiği sayfayı açar ([DemoLinks]):
 * - Genel bakış, ve tanınmayan bir bağlantı ([route] null): yığında yalnızca genel bakış kalır.
 * - Katalog: genel bakışın üstünde.
 * - Bir bileşenin sayfası: kataloğun üstünde, tek başına. Bağlantı hangi sayfadayken gelmiş olursa olsun geri düğmesi
 *   kataloğa döner.
 * - Ayarlar: düğmesine basılmış gibi, açık olanın üstüne.
 *
 * Yığındaki tek bir değişikliktir.
 */
fun MutableList<NavKey>.show(route: DemoRoute?) {
    when (route) {
        null, DemoRoute.Overview -> become(DemoRoute.Overview)
        DemoRoute.Components -> become(DemoRoute.Overview, DemoRoute.Components)
        is DemoRoute.Component -> become(DemoRoute.Overview, DemoRoute.Components, route)
        DemoRoute.Settings -> select(DemoSection.Settings)
    }
}

/** Yığını [section]'ın başına getirir: genel bakış, ve katalog isteniyorsa onun üstünde katalog. */
private fun MutableList<NavKey>.startOf(section: DemoSection) {
    val catalogue = listOfNotNull(DemoRoute.Components.takeIf { section == DemoSection.Components })
    become(DemoRoute.Overview, *catalogue.toTypedArray())
}

/** Yığını [pages] yapar, tek bir değişiklikte. */
private fun MutableList<NavKey>.become(vararg pages: NavKey) {
    Snapshot.withMutableSnapshot {
        clear()
        addAll(pages)
    }
}
