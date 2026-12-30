package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.skeleton.PantrixSkeleton
import com.pantrixui.android.components.elements.skeleton.PantrixSkeletonText
import com.pantrixui.android.components.elements.skeleton.SkeletonColors
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Henüz gelmemiş içeriğin yerini tutan soluk bir blok: yüklenen bir paragrafın satırları, bir avatarın dairesi, bir
 * resmin dikdörtgeni. Gelecek içeriğin şeklini ve yerini önceden gösterir; üstünden geçen bir bant, bir şeyin
 * yüklendiğini söyler.
 *
 * İki bileşendir: `PantrixSkeleton` tek bir blok, `PantrixSkeletonText` bir paragrafın satırları. Bir kartın
 * tamamının yer tutucusu ayrı bir bileşendir: `PantrixCardSkeleton`.
 *
 * - **Boyutu çağıran verir.** `PantrixSkeleton`'ın kendi boyutu yoktur: `modifier` ile, yerini tuttuğu içeriğin
 *   boyutunda verilir.
 * - **Şekil.** `shape` bloğun köşeleridir. Varsayılanı temanın en küçük yuvarlağıdır (`shapes.xs`); bir avatarın
 *   yerinde `shapes.full` bir daire çizer.
 * - **Satırlar.** `PantrixSkeletonText` `lines` kadar satır çizer. Son satır ötekilerden kısadır: blok bir paragraf
 *   gibi okunur. `lineHeight` satırların yüksekliğidir.
 * - **Bant.** Bloğun üstünden başka tonda bir bant geçer, bir uçtan ötekine gidip gelir: açık temada bloktan açık, koyu
 *   temada ondan koyu. Android animasyonları kaldırdığında bant durur ve blok yalnızca kendi rengindedir.
 * - **Renkler.** `SkeletonColors` iki renktir: bloğun kendi rengi (`base`) ve üstünden geçen bant (`highlight`).
 *   Verilmeyen renk temanın rolünde kalır: `disabledContent` ve `divider`.
 * - **Dolgunun üstünde.** İskelet çevresindeki içerik rengine bakmaz: temanın zemini olmayan bir dolguda renklerini
 *   çağıran verir.
 * - **Ekran okuyucu.** Her iskelet `contentDescription`'ını söyler; varsayılanı temanın dilindeki "Yükleniyor"dur.
 *   `PantrixSkeletonText` bütün satırları için bir kez söyler.
 * - **Bir kez duyurmak.** Birkaç iskeletten oluşan bir yer tutucuda parçalara `contentDescription = null` verilir ve
 *   yüklendiğini onları saran öğe bir kez söyler.
 */
@DemoPage(DemoComponent.Skeleton, api = ["PantrixSkeleton", "PantrixSkeletonText", "SkeletonColors"])
internal object SkeletonDemo

/**
 * En yalın hâli: yüklenen bir paragrafın yerini tutan üç satır. `lines` satır sayısıdır; son satır ötekilerden
 * kısadır, böylece blok bir paragraf gibi okunur.
 *
 * Üstünden geçen bant bir şeyin yüklendiğini söyler; Android animasyonları kaldırdığında bant durur. TalkBack üç satır
 * için bir kez "Yükleniyor" der.
 */
@DemoExample(DemoComponent.Skeleton, "Bir paragrafın yerinde")
@Composable
internal fun SkeletonParagraph() {
    PantrixSkeletonText(lines = 3, modifier = Modifier.fillMaxWidth())
}

/**
 * `colors` iskelete temanın değil, verilen renkleri verir. İki renk vardır: `base` bloğun kendi rengi, `highlight`
 * üstünden geçen bant. Burada ikisi de uygulamanın kendi morunun soluk birer hâli: zemin ne olursa olsun görünür.
 * Android animasyonları kaldırdığında bant durur ve yalnızca `base` görünür.
 *
 * Yalnızca verilen renk değişir; verilmeyen temanın rolünde kalır.
 */
@DemoExample(DemoComponent.Skeleton, "Kendi renginde")
@Composable
internal fun SkeletonOwnColors() {
    val own = ownColors()
    PantrixSkeletonText(
        lines = 3,
        modifier = Modifier.fillMaxWidth(),
        colors = SkeletonColors(base = own.color.copy(alpha = 0.35f), highlight = own.color.copy(alpha = 0.15f))
    )
}

/**
 * `PantrixSkeleton` tek bir bloktur ve kendi boyutu yoktur: boyutunu `modifier` verir, yerini tuttuğu içeriğinki
 * kadar. `shape` bloğun köşeleridir.
 *
 * Sırayla: bir avatarın dairesi (`shapes.full`), bir resmin dikdörtgeni (`shapes.md`), bir düğmenin hapı ve şekil
 * verilmeyen bir satır. Varsayılan şekil temanın en küçük yuvarlağıdır: `shapes.xs`.
 */
@DemoExample(DemoComponent.Skeleton, "Tek bir blok ve şekli")
@Composable
internal fun SkeletonShapes() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        PantrixSkeleton(modifier = Modifier.size(48.dp), shape = PantrixTheme.shapes.full)
        PantrixSkeleton(modifier = Modifier.size(width = 96.dp, height = 64.dp), shape = PantrixTheme.shapes.md)
        PantrixSkeleton(modifier = Modifier.size(width = 88.dp, height = 32.dp), shape = PantrixTheme.shapes.full)
        PantrixSkeleton(modifier = Modifier.size(width = 120.dp, height = 12.dp))
    }
}

/**
 * `lineHeight` her satırın yüksekliğidir; varsayılanı `PantrixTheme.spacing.md`, 12dp. Yerini tuttuğu yazının boyuna
 * göre seçilir: üstte küçük bir yazı için 8dp, ortada varsayılan, altta bir başlık için 20dp. Satırların arasındaki
 * boşluk değişmez.
 */
@DemoExample(DemoComponent.Skeleton, "Satır yüksekliği")
@Composable
internal fun SkeletonLineHeight() {
    PantrixSkeletonText(lines = 2, modifier = Modifier.fillMaxWidth(), lineHeight = PantrixTheme.spacing.sm)
    PantrixSkeletonText(lines = 2, modifier = Modifier.fillMaxWidth())
    PantrixSkeletonText(lines = 2, modifier = Modifier.fillMaxWidth(), lineHeight = 20.dp)
}

/**
 * Bir avatar ve iki satır: bir liste satırının iskeleti. İki parçanın ikisi de "Yükleniyor" deseydi TalkBack aynı
 * satır için iki kez söylerdi.
 *
 * Parçalara `contentDescription = null` verildi. Yüklendiğini satırın tamamı bir kez söyler, temanın kendi metniyle:
 * `PantrixTheme.strings.loading`.
 */
@DemoExample(DemoComponent.Skeleton, "Bir kez duyurulan satır")
@Composable
internal fun SkeletonAnnouncedOnce() {
    val loading = PantrixTheme.strings.loading
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = loading },
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixSkeleton(modifier = Modifier.size(40.dp), shape = PantrixTheme.shapes.full, contentDescription = null)
        PantrixSkeletonText(lines = 2, modifier = Modifier.weight(1f), contentDescription = null)
    }
}

/**
 * İskelet çevresindeki içerik rengine bakmaz: temanın zemini olmayan bir dolguda renklerini çağıran verir. Buradaki
 * yüzey `info` rolünün `container`'ında.
 *
 * `base` o yüzeyde yazılan rengin (`onContainer`) soluk bir hâli, `highlight` yüzeyin kendi rengi: bant, satırların
 * içinden geçen bir açıklık gibi görünür.
 */
@DemoExample(DemoComponent.Skeleton, "Bir dolgunun üstünde")
@Composable
internal fun SkeletonOnAFill() {
    val info = PantrixTheme.colors.info
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = info.container) {
        PantrixSkeletonText(
            lines = 2,
            modifier = Modifier.fillMaxWidth().padding(PantrixTheme.spacing.lg),
            colors = SkeletonColors(base = info.onContainer.copy(alpha = 0.3f), highlight = info.container)
        )
    }
}

/**
 * İskelet, yerini tuttuğu içeriğe benzer: avatarın yerinde aynı boyda bir daire, iki satır yazının yerinde iki satır.
 * Düğmeye bas: içerik gelir ve iskeletin yerini alır. İkisinden hangisinin çizileceğine çağıran karar verir.
 *
 * Yüklenirken dairenin açıklaması yoktur; "Yükleniyor"u yanındaki satırlar bir kez söyler. Satırların etiketi
 * (`tagKey`) bir testin beklediğidir: `SkeletonText_profile` gidince içerik gelmiştir.
 */
@DemoExample(DemoComponent.Skeleton, "İçerik gelene kadar")
@Composable
internal fun SkeletonUntilContentArrives() {
    var loading by rememberSaveable { mutableStateOf(true) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            PantrixSkeleton(
                modifier = Modifier.size(40.dp),
                shape = PantrixTheme.shapes.full,
                contentDescription = null
            )
            PantrixSkeletonText(lines = 2, modifier = Modifier.weight(1f), tagKey = "profile")
        } else {
            PantrixAvatar(contentDescription = null, initials = "AY", size = 40.dp)
            Column(modifier = Modifier.weight(1f)) {
                PantrixText(text = "Ayşe Yılmaz", tagKey = "profile_name")
                PantrixText(
                    text = "Tasarım ekibi",
                    style = PantrixTheme.typography.footnote,
                    color = PantrixTheme.colors.textSecondary
                )
            }
        }
    }
    PantrixButton(
        text = if (loading) "İçeriği getir" else "Yeniden yükle",
        onClick = { loading = !loading },
        variant = ButtonVariant.Outline,
        size = ButtonSize.Small,
        tagKey = "toggle_profile"
    )
}
