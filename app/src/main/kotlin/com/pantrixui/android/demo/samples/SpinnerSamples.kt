package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.spinner.PantrixSpinner
import com.pantrixui.android.components.elements.spinner.SpinnerStyle
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles

/**
 * Bir işin sürdüğünü söyleyen, dönen bir yay: bir sayfa yüklenirken, bir kayıt sürerken. İşin ne kadarının bittiğini
 * söylemez, bir ilerleme değeri almaz; yalnızca beklenmesi gerektiğini söyler.
 *
 * - **Boyut.** `size` spinner'ın bir kenarıdır; spinner karedir. Verilmezse stilin boyutudur: 18dp.
 * - **Kalınlık boyutla büyür.** Yayın kalınlığı boyutun dokuzda biridir: bir düğmenin içindeki 16dp'lik spinner ile
 *   boş bir sayfadaki 48dp'lik aynı ağırlıkta okunur.
 * - **Renk.** `color` verilmezse spinner bulunduğu yerin içerik rengindedir, dolu bir düğmenin içinde olduğu gibi.
 *   İçerik rengi yoksa temanın `primary` rengindedir: temanın kendi zeminleri içerik rengi vermez; sayfada, bir
 *   surface'te ve bir kartta spinner markanın rengiyle döner.
 * - **Ekran okuyucu.** `contentDescription` araya girmeyen bir canlı bölge olarak duyurulur
 *   (`LiveRegionMode.Polite`). Varsayılanı temanın dilindeki "Yükleniyor"dur.
 * - **Zaten söyleniyorsa.** Yüklendiğini kendisi söyleyen bir şeyin içinde `contentDescription = null` verilir.
 *   `PantrixButton`'ın `loading`'i içine koyduğu spinner'a böyle yapar.
 * - **Hareketi azalt.** Android animasyonları kaldırdığında yay dönmez, yerinde durur.
 * - **Stil.** `SpinnerStyle` boyut verilmeyen spinner'ın boyutunu taşır. Bir marka `spinner.size` değeriyle, bir tema
 *   `styles` ile, ağacın bir bölümü `ProvidePantrixStyles` ile değiştirir. Uygulamanın yoğunluğu onu ölçeklemez.
 * - **Otomasyon.** `tagKey` test etiketini kurar: `tagKey = "orders_loading"` verilen spinner'ın etiketi
 *   `Spinner_orders_loading`'dir.
 */
@DemoPage(DemoComponent.Spinner, api = ["PantrixSpinner", "SpinnerStyle"])
internal object SpinnerDemo

/**
 * En yalın hâli: hiçbir parametre verilmedi. Spinner stilin boyutundadır (18dp) ve TalkBack'e "Yükleniyor" diye
 * duyurulur.
 *
 * Renk de verilmedi. Örnek temanın zemini üstünde duruyor ve zemin içerik rengi vermiyor: spinner kendi
 * varsayılanında, markanın renginde döner.
 */
@DemoExample(DemoComponent.Spinner, "Tek başına")
@Composable
internal fun SpinnerPlain() {
    PantrixSpinner()
}

/**
 * `size` spinner'ın kenarıdır: burada 16, 24, 32 ve 48 dp. Yayın kalınlığı boyutla birlikte büyür, bu yüzden hepsi
 * aynı ağırlıkta okunur.
 *
 * İkincisinin boyutu bir sayı değil, temanın aralık ölçeğinden bir adım: `PantrixTheme.spacing.xl`, 24dp. Ölçekten
 * alınan boyut uygulamanın yoğunluğuyla birlikte ölçeklenir, sayıyla verilen ölçeklenmez.
 */
@DemoExample(DemoComponent.Spinner, "Boyutlar")
@Composable
internal fun SpinnerSizes() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixSpinner(size = 16.dp)
        PantrixSpinner(size = PantrixTheme.spacing.xl)
        PantrixSpinner(size = 32.dp)
        PantrixSpinner(size = 48.dp)
    }
}

/**
 * `color` yayı verilen renkte çizer. Sırayla: temanın `success` ve `danger` rolleri, ikincil yazı rengi ve temanın
 * hiçbir rolünde olmayan, uygulamanın kendi moru.
 */
@DemoExample(DemoComponent.Spinner, "Renkler")
@Composable
internal fun SpinnerInOtherColors() {
    val colors = PantrixTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixSpinner(size = 24.dp, color = colors.success.color)
        PantrixSpinner(size = 24.dp, color = colors.danger.color)
        PantrixSpinner(size = 24.dp, color = colors.textSecondary)
        PantrixSpinner(size = 24.dp, color = ownColors().color)
    }
}

/**
 * Renk verilmeyen spinner bulunduğu yerin içerik rengini alır. İlk yüzey temanın `primary` renginde: spinner rolün
 * `onColor`'ıyla döner. İkincisi `success` rolünün `container`'ında: spinner `onContainer`'dadır. Hiçbirine `color`
 * verilmedi.
 *
 * Düğmenin spinner'ı düğmenin kendisinindir: `loading = true` onu öndeki ikonun yerine, düğmenin içerik renginde
 * koyar.
 */
@DemoExample(DemoComponent.Spinner, "Bir dolgunun üstünde")
@Composable
internal fun SpinnerOnAFill() {
    val colors = PantrixTheme.colors
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        PantrixSurface(color = colors.primary.color) {
            PantrixSpinner(modifier = Modifier.padding(PantrixTheme.spacing.md), size = 24.dp)
        }
        PantrixSurface(color = colors.success.container) {
            PantrixSpinner(modifier = Modifier.padding(PantrixTheme.spacing.md), size = 24.dp)
        }
        PantrixButton(text = "Kaydediliyor", onClick = {}, loading = true, tagKey = "saving")
    }
}

/**
 * İçerik gelene kadar onun yerinde, ortada duran büyük bir spinner: `size = PantrixTheme.spacing.xxl`, 32dp.
 *
 * `contentDescription` neyin yüklendiğini söyler: TalkBack "Yükleniyor" yerine "Siparişler yükleniyor" der. `tagKey`
 * de verildi: otomasyon spinner'ı `Spinner_orders_loading` etiketiyle bulur. Düğmeye bas: içerik gelir, spinner
 * kalkar.
 */
@DemoExample(DemoComponent.Spinner, "Bir sayfa yüklenirken")
@Composable
internal fun SpinnerLoadingAPage() {
    var loading by rememberSaveable { mutableStateOf(true) }
    PantrixSurface(
        modifier = Modifier.fillMaxWidth().height(160.dp),
        border = PantrixTheme.colors.divider
    ) {
        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                PantrixSpinner(
                    size = PantrixTheme.spacing.xxl,
                    contentDescription = "Siparişler yükleniyor",
                    tagKey = "orders_loading"
                )
            }
        } else {
            PantrixText(text = "Üç sipariş yolda.", modifier = Modifier.padding(PantrixTheme.spacing.lg))
        }
    }
    PantrixButton(
        text = if (loading) "Yüklemeyi bitir" else "Yeniden yükle",
        onClick = { loading = !loading },
        variant = ButtonVariant.Outline,
        size = ButtonSize.Small,
        tagKey = "toggle_orders"
    )
}

/**
 * `contentDescription = null` verilen spinner ekran okuyucuya bir şey söylemez. Yanındaki yazı işin sürdüğünü zaten
 * söylüyor: spinner'ın ayrıca söylemesi gerekmez.
 */
@DemoExample(DemoComponent.Spinner, "Yüklendiğini söyleyen bir yazının yanında")
@Composable
internal fun SpinnerBesideItsText() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixSpinner(size = 16.dp, contentDescription = null)
        PantrixText(text = "Değişiklikler kaydediliyor", color = PantrixTheme.colors.textSecondary)
    }
}

/**
 * `SpinnerStyle` boyut verilmeyen spinner'ın boyutunu taşır. `ProvidePantrixStyles` onu ağacın bir bölümü için
 * değiştirir; aynı değişiklik `PantrixTheme`'in `styles` parametresiyle uygulamanın tamamına verilir.
 *
 * İlk spinner boyutunu stilden alır: burada 28dp. İkincisine `size` verildi: parametre stilin üstündedir.
 */
@DemoExample(DemoComponent.Spinner, "Stille varsayılan boyut")
@Composable
internal fun SpinnerStyleOverride() {
    val styles = remember { pantrixStyles(SpinnerStyle.override(SpinnerStyle(size = 28.dp))) }
    ProvidePantrixStyles(styles = styles) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixSpinner()
            PantrixSpinner(size = 16.dp)
        }
    }
}
