package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.emptystate.EmptyStateColors
import com.pantrixui.android.components.container.emptystate.EmptyStateStyle
import com.pantrixui.android.components.container.emptystate.PantrixEmptyState
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.typography.TypeRole

/**
 * Bir yerin gösterecek bir şeyi yokken gösterdiği: ilk öğesinden önceki bir liste, hiçbir şey bulamayan bir arama,
 * bir belge bekleyen bir bölme. Yerin ne için olduğunu ve orada ne yapılacağını söyler, yapmanın yolunu da verir.
 *
 * - **Parçaları.** Temanın nötr dolgusunda bir dairede `icon`, title yazısında `title`, altında callout yazısında
 *   `description` ve hepsinin altında `action`: uygulamanın kendi düğmesi, uygulamanın etiketlediği ve basışını duyduğu.
 *   Yalnızca başlık gerekir.
 * - **Kutu ve yazı.** `EmptyStateStyle`'ın `iconShape`'i dairenin yerine köşeli bir kutu verir; `titleRole`,
 *   `titleWeight`, `descriptionRole` ve `descriptionWeight` başlığın ve açıklamanın yazısını temanın başka bir
 *   basamağına ve kalınlığına taşır.
 * - **Yeri.** Verilen genişliği doldurur ve ortasında durur. Başlıkla açıklama geniş bir yerde stilin
 *   `maxTextWidth`'inden, 360dp'den, geniş akmaz: bir tabletin bütün genişliği boyunca akan bir satır okunmaz.
 * - **Ekran okuyucu.** Başlıkla açıklama tek parça okunur, eylem onlardan sonra, düğme olarak. İkon okunmaz: ne
 *   gösterdiğini başlık söyler.
 * - **Ölçüler.** Daire 64dp, ikon 32dp, iç boşluk 24dp (`EmptyStateStyle`).
 * - **Kendi renkleri.** `EmptyStateColors` dairenin, ikonun, başlığın ve açıklamanın rengini verir; verilmeyen temada
 *   kalır.
 * - **Otomasyon.** `tagKey` ile boş hâl `EmptyState_<tagKey>` olur; eylemin düğmesi kendi etiketini taşır.
 */
@DemoPage(DemoComponent.EmptyState, api = ["PantrixEmptyState", "EmptyStateStyle", "EmptyStateColors"])
internal object EmptyStateDemo

/**
 * Henüz bir şeyi olmayan bir liste: ikon listenin neyi tuttuğunu, başlık neyin olmadığını, açıklama oraya nasıl bir şey
 * geleceğini söyler. Uzun bir açıklama 360dp'de alt satıra geçer ve ortalı kalır.
 */
@DemoExample(DemoComponent.EmptyState, "Henüz boş bir liste")
@Composable
internal fun EmptyStateList() {
    PantrixEmptyState(
        title = "Henüz bir şey açılmadı",
        description = "Bir belge yapıştırın ya da bir dosya açın; burada, son açılan en üstte tutulur.",
        icon = PantrixIcons.Folder,
        tagKey = "recent"
    )
}

/**
 * Hiçbir şey bulamayan bir arama: eylem okuru bulunacak bir şeye geri götürür. Düğme uygulamanındır; boş hâl onu
 * açıklamanın altına koyar, etiketini ve basışını uygulama verir. Burada süzgeci temizlemek siparişleri geri getirir,
 * "Yeniden ara" boş hâli yeniden gösterir.
 */
@DemoExample(DemoComponent.EmptyState, "Hiçbir şey bulamayan bir arama")
@Composable
internal fun EmptyStateSearch() {
    var query by rememberSaveable { mutableStateOf("kırmızı") }
    if (query.isEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Sipariş 4821", "Sipariş 4822", "Sipariş 4823").forEach { order -> PantrixText(order) }
            PantrixButton(
                text = "Yeniden ara",
                onClick = { query = "kırmızı" },
                variant = ButtonVariant.Text,
                tagKey = "search_again"
            )
        }
    } else {
        PantrixEmptyState(
            title = "Eşleşen sipariş yok",
            description = "\"$query\" hiçbir siparişte geçmiyor. Başka bir sözcük deneyin ya da süzgeci temizleyin.",
            icon = PantrixIcons.Search,
            action = {
                PantrixButton(
                    text = "Süzgeci temizle",
                    onClick = { query = "" },
                    variant = ButtonVariant.Outline,
                    tagKey = "clear_filter"
                )
            },
            tagKey = "orders"
        )
    }
}

/**
 * Bir sayfanın durumu: proje yokken bir panonun yerinde duran kart. İkon dairede değil, `iconShape` ile temanın
 * `Medium` köşeli bir kutusunda, uyarının yumuşak renginde durur. Başlık kalın, açıklama temanın `footnote`'uyla daha
 * küçük yazılır.
 */
@DemoExample(DemoComponent.EmptyState, "Bir sayfanın durumu")
@Composable
internal fun EmptyStatePageState() {
    val warning = PantrixTheme.colors.warning
    PantrixCard(modifier = Modifier.fillMaxWidth()) {
        PantrixEmptyState(
            title = "Bu projenin etkin bir SDK anahtarı yok",
            description = "Analitikler anahtar başına toplanır. Projede bir anahtar oluşturup uygulamaya ekleyin.",
            icon = PantrixIcons.Warning,
            action = { PantrixButton(text = "Projeyi aç", onClick = {}, tagKey = "open_project") },
            style = EmptyStateStyle(
                iconShape = ShapeRole.Medium,
                titleWeight = FontWeight.ExtraBold,
                descriptionRole = TypeRole.Footnote
            ),
            colors = EmptyStateColors(iconContainer = warning.container, icon = warning.color),
            tagKey = "no_key"
        )
    }
}

/**
 * Bir kartın içinde, kartın kendi dolgusunda: daha küçük bir daire ve daha az boşluk (`EmptyStateStyle`), dairesi ve
 * ikonu uygulamanın kendi renginde (`EmptyStateColors`). İkinci kartta yalnızca bir başlık var: daire de açıklama da
 * gerekmez.
 */
@DemoExample(DemoComponent.EmptyState, "Bir kartın içinde, kendi stili ve renkleriyle")
@Composable
internal fun EmptyStateInACard() {
    val own = ownColors()
    PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Filled) {
        PantrixEmptyState(
            title = "Bildirim yok",
            description = "Yeni bir şey olduğunda burada görünür.",
            icon = PantrixIcons.Inbox,
            style = EmptyStateStyle(
                iconContainerSize = 40.dp,
                iconSize = IconSizeRole.Large,
                padding = 8.dp,
                iconGap = 8.dp
            ),
            colors = EmptyStateColors(iconContainer = own.container, icon = own.onContainer),
            tagKey = "notifications"
        )
    }
    PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Filled) {
        PantrixEmptyState(
            title = "Mesaj yok",
            colors = EmptyStateColors(title = PantrixTheme.colors.textSecondary),
            tagKey = "messages"
        )
    }
}
