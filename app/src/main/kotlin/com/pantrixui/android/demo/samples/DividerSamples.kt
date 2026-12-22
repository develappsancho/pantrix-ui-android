package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.divider.DefaultStartIndent
import com.pantrixui.android.components.elements.divider.DefaultThickness
import com.pantrixui.android.components.elements.divider.DividerAlign
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.components.elements.divider.DividerOrientation
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.divider.PantrixVerticalDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * İçeriği ayıran ince bir çizgi: bir listenin satırları arasında, bir kartın bölümleri arasında, bir araç çubuğunun
 * grupları arasında. Yatay ya da dikey çizilir; yatay olanı üstünde bir etiket taşıyabilir, bir giriş ekranında iki
 * yolun arasındaki "ya da" gibi.
 *
 * Üç composable'dır: `PantrixHorizontalDivider`, `PantrixVerticalDivider` ve yönünü `orientation` ile alan
 * `PantrixDivider`.
 *
 * - **Yatay ve dikey.** Yatay çizgi bulunduğu yerin genişliğini, dikey çizgi yüksekliğini kaplar.
 * - **Etiket.** `label` yatay çizginin üstüne bir yazı koyar. `align` yazının yerini söyler: başta, ortada ya da
 *   sonda. Başa ya da sona yaslanan etiketin o yanında kısa bir çizgi kalır.
 * - **Kalınlık.** `thickness` çizginin kalınlığıdır; varsayılanı 1dp.
 * - **Kesikli.** `dash` çizgiyi `DividerDash`'in kesiklerine ve boşluklarına böler, çizginin başından başlayarak.
 * - **Girinti.** `startIndent` yatay çizginin başında, dikey çizginin üstünde boşluk bırakır. Etiketli bir çizgide
 *   kullanılmaz.
 * - **Bulunduğu yerin rengi.** Renk verilmeyen çizgi temanın kendi zeminlerinde temanın `divider` rengindedir. Bir
 *   dolgunun üstünde, o rengin okunmayacağı yerde, orada yazılan rengin bir payıdır: bir rolün yüzeyinde, dolu bir
 *   kartta, kendi rengi olan bir menünün satırları arasında.
 * - **Kendi rengi.** `color` çizgiyi verilen renkte çizer. Etiketin rengini değiştirmez: etiket temanın zeminlerinde
 *   `textSecondary`, bir dolguda orada yazılan renktedir.
 * - **Ekran okuyucu.** Etiketsiz çizgi süstür ve ekran okuyucudan gizlenir. Etiketli çizginin etiketi okunur.
 * - **Sağdan sola.** `DividerAlign.Start` ve yatay çizginin `startIndent`'i satırın başladığı yana göredir: sağdan
 *   sola bir arayüzde sağdadır.
 */
@DemoPage(
    DemoComponent.Divider,
    api = [
        "PantrixDivider",
        "PantrixHorizontalDivider",
        "PantrixVerticalDivider",
        "DividerOrientation",
        "DividerAlign",
        "DividerDash"
    ]
)
internal object DividerDemo

/**
 * En yalın hâli: parametresiz bir `PantrixDivider`. Yataydır, bulunduğu yerin genişliğini kaplar, 1dp
 * kalınlığındadır ve temanın `divider` rengindedir. Süstür: ekran okuyucu yalnızca satırları okur.
 */
@DemoExample(DemoComponent.Divider, "Satırların arasında")
@Composable
internal fun DividerBetweenRows() {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        PantrixText(text = "Profil")
        PantrixDivider()
        PantrixText(text = "Güvenlik")
        PantrixDivider()
        PantrixText(text = "Bildirimler")
    }
}

/**
 * `label` çizginin üstüne bir yazı koyar: çizgi yazının iki yanında sürer. Bir giriş ekranında iki yolun arasındaki
 * "ya da" böyle yazılır.
 *
 * Etiket temanın `label` stilinde ve ikincil yazı rengindedir. Etiketli çizgi süs değildir: ekran okuyucu etiketi
 * okur.
 */
@DemoExample(DemoComponent.Divider, "Etiketli")
@Composable
internal fun DividerWithALabel() {
    Column(
        modifier = Modifier.widthIn(max = 360.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixButton(text = "E-postayla giriş yap", onClick = {}, fullWidth = true, tagKey = "email")
        PantrixHorizontalDivider(label = "ya da")
        PantrixButton(
            text = "Telefonla giriş yap",
            onClick = {},
            variant = ButtonVariant.Outline,
            fullWidth = true,
            tagKey = "phone"
        )
    }
}

/**
 * `align` etiketin çizginin neresinde duracağını söyler; varsayılanı `Center`'dır. `Start` ve `End` etiketi bir yana
 * yaslar ama kenara yapıştırmaz: o yanda kısa bir çizgi kalır.
 */
@DemoExample(DemoComponent.Divider, "Etiketin yeri")
@Composable
internal fun DividerLabelAlign() {
    PantrixHorizontalDivider(label = "Başta", align = DividerAlign.Start)
    PantrixHorizontalDivider(label = "Ortada", align = DividerAlign.Center)
    PantrixHorizontalDivider(label = "Sonda", align = DividerAlign.End)
}

/**
 * `thickness` çizginin kalınlığıdır: sırayla 1dp (varsayılan, `DefaultThickness`), iki katı ve dört katı. Etiketli
 * çizgide yazının iki yanındaki çizgiler de o kalınlıktadır.
 */
@DemoExample(DemoComponent.Divider, "Kalınlık")
@Composable
internal fun DividerThickness() {
    PantrixHorizontalDivider(thickness = DefaultThickness)
    PantrixHorizontalDivider(thickness = DefaultThickness * 2)
    PantrixHorizontalDivider(thickness = DefaultThickness * 4)
    PantrixHorizontalDivider(label = "Etiketli", thickness = DefaultThickness * 2)
}

/**
 * `dash` çizgiyi kesiklere böler: `DividerDash` bir kesiğin ve arkasındaki boşluğun uzunluğudur, boşluk verilmezse
 * kesik kadar. Bir formun eylemlerini ya da bir listenin satırlarını ayıran kesikli çizgi böyle çizilir. Kesikler
 * çizginin başından başlar; etiketli çizgide yazının iki yanı, dikey çizgide üstten aşağısı kesiklidir.
 */
@DemoExample(DemoComponent.Divider, "Kesikli")
@Composable
internal fun DividerDashed() {
    PantrixHorizontalDivider(dash = DividerDash(dash = 3.dp))
    PantrixHorizontalDivider(thickness = DefaultThickness * 2, dash = DividerDash(dash = 8.dp, gap = 4.dp))
    PantrixHorizontalDivider(label = "Ya da", dash = DividerDash(dash = 4.dp))
    Row(modifier = Modifier.height(PantrixTheme.spacing.xl)) {
        PantrixVerticalDivider(dash = DividerDash(dash = 3.dp))
    }
}

/**
 * `startIndent` çizginin başında boşluk bırakır: çizgi ikonun altından değil, yazının hizasından başlar. Burada ikon
 * 24dp, yazıyla arası 16dp; girinti ikisinin toplamıdır, 40dp.
 *
 * Listenin sonundaki çizgi girintisizdir (`DefaultStartIndent`, 0dp): liste orada biter.
 *
 * Etiketli bir çizgide `startIndent` kullanılmaz. Dikey çizgide boşluk çizginin üstünde kalır.
 */
@DemoExample(DemoComponent.Divider, "Girinti", uses = ["DividerListRow"])
@Composable
internal fun DividerStartIndent() {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        DividerListRow(icon = PantrixIcons.Inbox, text = "Gelen kutusu")
        PantrixHorizontalDivider(startIndent = 40.dp)
        DividerListRow(icon = PantrixIcons.Star, text = "Yıldızlılar")
        PantrixHorizontalDivider(startIndent = 40.dp)
        DividerListRow(icon = PantrixIcons.Folder, text = "Arşiv")
        PantrixHorizontalDivider(startIndent = DefaultStartIndent)
    }
}

/**
 * `PantrixVerticalDivider` bulunduğu yerin yüksekliğini kaplar; bu yüzden yüksekliği belli bir yere konur. Üst
 * satırda yüksekliği satır verir: `Modifier.height(IntrinsicSize.Min)` satırı içindeki yazının boyuna indirir, çizgi
 * de o kadar olur. Alt satırda yükseklik çizginin kendisine verildi: `PantrixTheme.spacing.xl`, varsayılan yoğunlukta
 * 24dp.
 *
 * Dikey çizgi etiket taşımaz ve ekran okuyucudan gizlidir.
 */
@DemoExample(DemoComponent.Divider, "Dikey")
@Composable
internal fun DividerVertical() {
    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
    ) {
        PantrixText(text = "12 gönderi")
        PantrixVerticalDivider()
        PantrixText(text = "340 takipçi")
        PantrixVerticalDivider()
        PantrixText(text = "28 takip")
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixButton(text = "Kalın", onClick = {}, variant = ButtonVariant.Text, size = ButtonSize.Small, tagKey = "bold")
        PantrixButton(text = "Eğik", onClick = {}, variant = ButtonVariant.Text, size = ButtonSize.Small, tagKey = "italic")
        PantrixVerticalDivider(modifier = Modifier.height(PantrixTheme.spacing.xl))
        PantrixButton(text = "Bağlantı", onClick = {}, variant = ButtonVariant.Text, size = ButtonSize.Small, tagKey = "link")
    }
}

/**
 * `PantrixDivider` yönünü bir değer olarak alır: `DividerOrientation.Horizontal` bir `PantrixHorizontalDivider`,
 * `DividerOrientation.Vertical` bir `PantrixVerticalDivider` çizer. Yön bir koşula bağlı olduğunda tek bir çağrı
 * ikisini de karşılar.
 *
 * Burada iki sütunun içindeki çizgiler yatay, sütunların arasındaki dikey. `label` ve `align` yalnızca yatay çizgide
 * geçerlidir.
 */
@DemoExample(DemoComponent.Divider, "Yönü parametreyle")
@Composable
internal fun DividerByOrientation() {
    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        ) {
            PantrixText(text = "Teslimat adresi")
            PantrixDivider(orientation = DividerOrientation.Horizontal)
            PantrixText(text = "Atatürk Cad. No: 12, İzmir", color = PantrixTheme.colors.textSecondary)
        }
        PantrixDivider(orientation = DividerOrientation.Vertical)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        ) {
            PantrixText(text = "Fatura adresi")
            PantrixDivider(orientation = DividerOrientation.Horizontal)
            PantrixText(text = "Teslimat adresiyle aynı", color = PantrixTheme.colors.textSecondary)
        }
    }
}

/**
 * `color` çizgiyi verilen renkte çizer: üstteki temanın hiçbir rolünde olmayan, uygulamanın kendi morunda; alttaki
 * temanın `danger` rolünde.
 *
 * `color` yalnızca çizgiyi boyar. Alttaki çizginin etiketi yine temanın ikincil yazı rengindedir.
 */
@DemoExample(DemoComponent.Divider, "Kendi renginde")
@Composable
internal fun DividerOwnColor() {
    PantrixHorizontalDivider(color = ownColors().color, thickness = 2.dp)
    PantrixHorizontalDivider(color = PantrixTheme.colors.danger.color, label = "Geri alınamayan işler")
}

/**
 * Hiçbir çizgiye renk verilmedi. Temanın `divider` rengi temanın kendi zeminleri içindir; bir dolgunun üstünde çizgi,
 * orada yazılan rengin bir payıdır (yüzde otuzu), etiket de o rengin kendisi.
 *
 * Üstteki yüzey temanın `primary` renginde: çizgi rolün `onColor`'ından türer. Alttaki dolu bir kart
 * (`CardVariant.Filled`): çizgi kartın içerik renginden türer.
 */
@DemoExample(DemoComponent.Divider, "Bir dolgunun üstünde")
@Composable
internal fun DividerOnAFill() {
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = PantrixTheme.colors.primary.color) {
        Column(
            modifier = Modifier.padding(PantrixTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
        ) {
            PantrixText(text = "Aylık plan")
            PantrixHorizontalDivider()
            PantrixText(text = "Yıllık plan")
            PantrixHorizontalDivider(label = "ya da")
            PantrixText(text = "Ömür boyu")
        }
    }
    PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Filled) {
        PantrixText(text = "Sipariş özeti")
        PantrixHorizontalDivider()
        PantrixText(text = "Toplam: 240 TL")
    }
}

/**
 * `DividerAlign.Start` ve `startIndent` satırın başladığı yana göredir, sola göre değil. Bu örnek yazı yönünü kendi
 * içinde sağdan sola çevirir: etiket sağda durur, ikinci çizginin girintisi sağdan bırakılır.
 */
@DemoExample(DemoComponent.Divider, "Sağdan sola")
@Composable
internal fun DividerRightToLeft() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            PantrixHorizontalDivider(label = "Başta", align = DividerAlign.Start)
            PantrixHorizontalDivider(startIndent = 56.dp)
        }
    }
}

/** Bir liste satırı: 24dp'lik bir ikon ve 16dp sonra satırın adı. */
@Composable
private fun DividerListRow(
    icon: ImageVector,
    text: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(imageVector = icon, contentDescription = null, size = 24.dp)
        PantrixText(text = text)
    }
}
