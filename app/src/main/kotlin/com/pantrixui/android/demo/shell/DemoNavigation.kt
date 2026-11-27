package com.pantrixui.android.demo.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.scaffold.ScaffoldNavigationPlacement
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.navigationbar.PantrixNavigationBar
import com.pantrixui.android.components.navigation.sidebar.PantrixSidebar
import com.pantrixui.android.components.navigation.sidebar.SidebarGroup
import com.pantrixui.android.components.navigation.sidebar.SidebarItem
import com.pantrixui.android.components.navigation.sidebar.SidebarSlotScope
import com.pantrixui.android.components.navigation.sidebar.SidebarStyle
import com.pantrixui.android.demo.R
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.LocalDemoLanguage
import com.pantrixui.android.demo.navigation.DemoCategory
import com.pantrixui.android.demo.navigation.DemoRoute
import com.pantrixui.android.demo.navigation.DemoSection
import com.pantrixui.android.demo.navigation.demoRouteForKey
import com.pantrixui.android.demo.navigation.route
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Uygulamanın gezinmesi, scaffold'un söylediği yerde ve o yere uyan bileşenle.
 *
 * - **Alt kenarda**, 600dp'den dar bir pencerede: üç bölümüyle bir [PantrixNavigationBar]. Sayfalara "Bileşenler"deki
 *   katalogdan gidilir.
 * - **Başlangıç kenarında**, daha geniş bir pencerede: bir [PantrixSidebar]. Bölümlerin yanında bütün sayfalar da
 *   içindedir, kategorilerine göre açılıp kapanan başlıkların altında: bir sayfadan ötekine tek basışla geçilir.
 *   Yanında içeriğe yer kalmayınca kendiliğinden ikonlardan bir şeride iner; şeritteki bir kategori, sayfalarını
 *   yanında açılan bir kartta gösterir.
 *
 * Yeri scaffold seçer ([placement]); ikisi de [insets]'in arkasına uzanır ve satırlarını güvenli alanda tutar. Açık
 * sayfa [route]'tur: bar'da bölümü, menüde kendi satırı seçili görünür.
 */
@Composable
internal fun DemoNavigation(
    route: DemoRoute,
    onNavigate: (DemoRoute) -> Unit,
    placement: ScaffoldNavigationPlacement,
    insets: PaddingValues
) {
    val language = LocalDemoLanguage.current
    when (placement) {
        ScaffoldNavigationPlacement.Bottom -> PantrixNavigationBar(
            items = remember(language) { sectionItems(language) },
            selected = route.section.name,
            onSelect = { key -> onNavigate(DemoSection.valueOf(key).route) },
            insets = insets,
            tagKey = "demo"
        )

        ScaffoldNavigationPlacement.Start -> DemoSidebar(route = route, onNavigate = onNavigate, insets = insets)
    }
}

/**
 * Yan menü: üstte uygulamanın adı, altında iki bölüm ve kategoriler, en altta "Ayarlar".
 *
 * Açık sayfanın kategorisi kendiliğinden açılır: menü, bir bağlantıyla ya da katalogdan açılan sayfanın nerede
 * olduğunu gösterir. Aynı anda tek kategori açıktır (`singleExpanded`); elli satırlık bir menüde ikincisi açıldığında
 * birincinin kapanması aranan satırı ekranda tutar.
 */
@Composable
private fun DemoSidebar(
    route: DemoRoute,
    onNavigate: (DemoRoute) -> Unit,
    insets: PaddingValues
) {
    val category = (route as? DemoRoute.Component)?.component?.category
    var expanded by rememberSaveable(stateSaver = listSaver(save = { it.toList() }, restore = { it.toSet() })) {
        mutableStateOf(setOfNotNull(category?.key))
    }
    LaunchedEffect(category) {
        if (category != null) expanded = setOf(category.key)
    }
    val language = LocalDemoLanguage.current
    PantrixSidebar(
        groups = remember(language) { sidebarGroups(language) },
        selected = route.key,
        onSelect = { key -> demoRouteForKey(key)?.let(onNavigate) },
        expanded = expanded,
        onExpandedChange = { expanded = it },
        header = { Brand() },
        footerItems = remember(language) { footerItems(language) },
        insets = insets,
        style = SidebarStyle(width = SIDEBAR_WIDTH),
        tagKey = "demo"
    )
}

/**
 * Menünün başı: uygulamanın işareti, simgesindeki gibi bir altıgenin içinde P, ve yanında adı. Menü şeride indiğinde
 * yalnızca işaret kalır; başlık, menünün hangi hâlde olduğunu kapsamından öğrenir ([SidebarSlotScope.collapsed]).
 */
@Composable
private fun SidebarSlotScope.Brand() {
    val spacing = PantrixTheme.spacing
    // Satırın içinden okunmaz: satırın kendi kapsamı araya girer.
    val markAlone = collapsed
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.lg, vertical = spacing.md),
        horizontalArrangement = if (markAlone) Arrangement.Center else Arrangement.spacedBy(spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(MARK).background(PantrixTheme.colors.primary.color, PantrixTheme.shapes.md),
            contentAlignment = Alignment.Center
        ) {
            PantrixIcon(
                painter = painterResource(R.drawable.demo_mark),
                contentDescription = null,
                size = MARK,
                tint = PantrixTheme.colors.primary.onColor
            )
        }
        if (!markAlone) {
            Column {
                PantrixText(
                    text = "Pantrix UI",
                    style = PantrixTheme.typography.callout.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1
                )
                PantrixText(
                    text = "Jetpack Compose",
                    style = PantrixTheme.typography.caption,
                    color = PantrixTheme.colors.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

/** Alt bar'ın düğmeleri, [language] dilindeki adlarıyla: üç bölüm. */
private fun sectionItems(language: DemoLanguage): List<NavigationItem> = DemoSection.entries.map { section ->
    NavigationItem(key = section.name, label = section.title[language], icon = section.icon)
}

/**
 * Yan menünün satırları, [language] dilindeki adlarıyla: ilk grupta genel bakış ve katalog, ikincisinde kategoriler
 * ve içlerinde sayfaları. Bir satırın anahtarı açtığı sayfanın anahtarıdır ([DemoRoute.key]); bir kategorininki kendi
 * anahtarıdır. Anahtarlar dilden bağımsızdır: dil değişince açık bölüm ve seçili satır yerinde kalır.
 */
private fun sidebarGroups(language: DemoLanguage): List<SidebarGroup> = listOf(
    SidebarGroup(
        listOf(DemoSection.Overview, DemoSection.Components).map { section ->
            SidebarItem(key = section.route.key, label = section.title[language], icon = section.icon)
        }
    ),
    SidebarGroup(
        DemoCategory.entries.map { category ->
            SidebarItem(
                key = category.key,
                label = category.title[language],
                icon = category.icon,
                children = category.components.map { component ->
                    SidebarItem(key = component.key, label = component.title[language])
                }
            )
        }
    )
)

/** Menünün en altına sabitlenen satır. */
private fun footerItems(language: DemoLanguage): List<SidebarItem> = listOf(
    SidebarItem(
        key = DemoRoute.Settings.key,
        label = DemoSection.Settings.title[language],
        icon = DemoSection.Settings.icon
    )
)

private val MARK = 36.dp

/**
 * Yan menünün genişliği. Kütüphanenin 248dp'si en uzun sayfa adını, "Filled Auto Resize Text Field", üç noktayla
 * kesiyordu; bir bileşenin adı kısaltılmaz, menü genişler. Satırın ikonu ve boşlukları yoğunlukla büyür: ad varsayılan
 * ayarlarla 258dp'de, "Ayarlar"daki en geniş yazı tipi (Poppins) ve en ferah yoğunlukla 281dp'de sığar; kalanı paydır.
 * Menü sütun olarak, yanında 840dp içerik kalan bir pencerede açılır: 1128dp'den başlayarak.
 */
private val SIDEBAR_WIDTH = 288.dp
