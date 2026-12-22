package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.avatar.AvatarTone
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.badge.BadgeColors
import com.pantrixui.android.components.elements.badge.BadgeOverlap
import com.pantrixui.android.components.elements.badge.BadgeStyle
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.elements.badge.PantrixBadgedBox
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir şeyin üstünde duran küçük bir işaret: bir sayı ya da yalnızca bir nokta. Okunmamış mesajları, bekleyen
 * bildirimleri, bir kişinin çevrimiçi olup olmadığını söyler. Kendi başına bir şey anlatmaz; üstünde durduğu ikonla
 * ya da avatarla birlikte okunur.
 *
 * - **Sayı ya da nokta.** `count` verilirse sayıyı yazan bir haptır, verilmezse bir nokta. Tek haneli sayı bir
 *   dairenin içindedir.
 * - **Taşan sayı.** `maxCount`'u aşan sayı "99+" diye yazılır ve hap orada büyümeyi bırakır.
 * - **Kısa yazılan sayı.** `compact = true` sayıyı bir kartın rakamı gibi, temanın dilinde binlerle kısaltır: "884.4K".
 *   Bir Int'in tutamayacağı sayı Long olarak verilir.
 * - **Sıfır da bir sayıdır.** Sıfır "0" olarak çizilir: sayacak bir şey kalmadığında rozeti kaldırmak çağıranın
 *   işidir. Sıfırın altındaki bir sayı da "0" olur.
 * - **Altı ton.** `tone` rozeti temanın bir rolüyle doldurur; `colors` rol dışı bir renk verir.
 * - **Bir şeyin köşesinde.** `PantrixBadgedBox` rozeti içeriğinin köşesine oturtur; yuvarlak bir içerikte kutunun
 *   değil çemberin üstüne (`BadgeOverlap.Circular`).
 * - **Ekran okuyucu.** `contentDescription` verilmeyen rozet okuyucudan gizlidir: tek başına okunan bir "3" bir şey
 *   anlatmaz, sayıyı üstünde durduğu öğenin açıklaması söyler.
 * - **Yazı ölçeği.** Sayı temanın `caption` stiliyle yazılır ve sistemin yazı boyutuyla birlikte büyür, hap da onunla.
 */
@DemoPage(
    DemoComponent.Badge,
    api = ["PantrixBadge", "PantrixBadgedBox", "BadgeTone", "BadgeOverlap", "BadgeStyle", "BadgeColors"]
)
internal object BadgeDemo

/**
 * `count` verilmeyen rozet bir noktadır; verilen, sayısıyla birlikte genişleyen bir hap. Tek haneli sayı tam bir
 * dairedir, hap hiçbir zaman boyundan dar olmaz.
 */
@DemoExample(DemoComponent.Badge, "Nokta ve sayı")
@Composable
internal fun BadgeDotAndCount() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixBadge()
        PantrixBadge(count = 3)
        PantrixBadge(count = 12)
        PantrixBadge(count = 128)
    }
}

/**
 * `maxCount`'u aşan sayı yazılmaz, yerine sınır ve bir artı yazılır: varsayılan sınır 99'dur. Hap orada büyümeyi
 * bırakır ve üstünde durduğu ikonu örtmez. Son rozetin sınırı 9'dur.
 */
@DemoExample(DemoComponent.Badge, "Taşan sayı")
@Composable
internal fun BadgeMaxCount() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixBadge(count = 99)
        PantrixBadge(count = 100)
        PantrixBadge(count = 2500)
        PantrixBadge(count = 12, maxCount = 9)
    }
}

/**
 * `compact = true` sayıyı binlerle kısaltır, bir kartın rakamı gibi ve temanın dilinde: İngilizcede "884.4K",
 * Türkçede "884,4 B". Binin altındaki sayı tam yazılır, `maxCount` onu kesmez. Bir günlüğün kayıtları ya da bir sayfanın
 * görüntülenmeleri bir Int'in tuttuğunu aşabilir: sayı bir Long olarak da verilir, son rozetteki gibi.
 *
 * Ekran okuyucu yine `contentDescription`'ı duyar; sayının tamamını orada söylemek doğrudur.
 */
@DemoExample(DemoComponent.Badge, "Kısa yazılan sayı")
@Composable
internal fun BadgeCompact() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixBadge(count = 999, compact = true)
        PantrixBadge(count = 884_400, compact = true)
        PantrixBadge(count = 1_250_000, tone = BadgeTone.Info, compact = true)
        PantrixBadge(
            count = 3_200_000_000L,
            tone = BadgeTone.Neutral,
            contentDescription = "3.200.000.000 istek",
            compact = true,
            tagKey = "requests"
        )
    }
}

/**
 * `tone` rozeti temanın bir rolünün rengiyle doldurur ve sayıyı o rengin üstünde okunan renkle yazar. Varsayılan ton
 * `Danger`'dır: bir rozet çoğunlukla bakılması gereken bir şeyi söyler. Üst satırda her tonda bir sayı, altta her
 * tonda bir nokta var.
 */
@DemoExample(DemoComponent.Badge, "Tonlar")
@Composable
internal fun BadgeTones() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        BadgeTone.entries.forEachIndexed { index, tone ->
            PantrixBadge(count = TONE_COUNTS[index], tone = tone, tagKey = "tone_${tone.name}")
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        BadgeTone.entries.forEach { tone -> PantrixBadge(tone = tone) }
    }
}

/**
 * `PantrixBadgedBox` rozeti içeriğinin köşesine oturtur: varsayılan köşe, satırın bittiği yandaki üst köşedir.
 *
 * Rozet okuyucudan gizlidir; sayıyı ikonun kendi açıklaması söyler ("Gelen kutusu, 5 okunmamış"). Sayı sıfıra inince
 * rozet hiç konmaz: bunu rozet değil, çağıran yapar. Düğmelerle sayıyı artır: 99'u geçince "99+" olur ve hap ikonun
 * dışına doğru uzar.
 */
@DemoExample(DemoComponent.Badge, "Bir ikonun köşesinde")
@Composable
internal fun BadgeOnAnIcon() {
    var unread by rememberSaveable { mutableIntStateOf(START_UNREAD) }
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixBadgedBox(badge = { if (unread > 0) PantrixBadge(count = unread, tagKey = "unread") }) {
            PantrixIcon(
                imageVector = PantrixIcons.Inbox,
                contentDescription = if (unread > 0) "Gelen kutusu, $unread okunmamış" else "Gelen kutusu",
                tagKey = "inbox"
            )
        }
        PantrixButton(
            text = "+1",
            onClick = { unread += 1 },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Small,
            tagKey = "one_more"
        )
        PantrixButton(
            text = "+50",
            onClick = { unread += MANY },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Small,
            tagKey = "many_more"
        )
        PantrixButton(
            text = "Okundu",
            onClick = { unread = 0 },
            variant = ButtonVariant.Text,
            size = ButtonSize.Small,
            tagKey = "read"
        )
    }
}

/**
 * Yuvarlak bir içerikte rozet kutunun köşesinde değil çemberin üstünde durur: `overlap = BadgeOverlap.Circular`.
 * `alignment` hangi köşe olduğunu söyler; durum noktası altta, satırın bittiği yandadır.
 *
 * Durum noktaları `BadgeStyle(dotSize = 12.dp)` ile büyütüldü: bir avatarın üstünde seçilecek kadar. Noktanın ne
 * anlama geldiğini avatarın açıklaması söyler ("İbrahim Öztürk, çevrimiçi"); nokta okuyucudan gizlidir.
 */
@DemoExample(DemoComponent.Badge, "Avatarların üstünde")
@Composable
internal fun BadgeOnAvatars() {
    val statusDot = BadgeStyle(dotSize = 12.dp)
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        PantrixBadgedBox(
            badge = { PantrixBadge(count = 2, tagKey = "messages") },
            overlap = BadgeOverlap.Circular
        ) {
            PantrixAvatar(contentDescription = "Ayşe Yılmaz, 2 yeni mesaj", initials = "AY", tagKey = "badged_ayse")
        }
        PantrixBadgedBox(
            badge = { PantrixBadge(tone = BadgeTone.Success, style = statusDot, tagKey = "online") },
            alignment = Alignment.BottomEnd,
            overlap = BadgeOverlap.Circular
        ) {
            PantrixAvatar(
                contentDescription = "İbrahim Öztürk, çevrimiçi",
                initials = "İÖ",
                tone = AvatarTone.Info,
                tagKey = "badged_ibrahim"
            )
        }
        PantrixBadgedBox(
            badge = { PantrixBadge(tone = BadgeTone.Neutral, style = statusDot, tagKey = "offline") },
            alignment = Alignment.BottomEnd,
            overlap = BadgeOverlap.Circular
        ) {
            PantrixAvatar(
                contentDescription = "ilker kaya, çevrimdışı",
                initials = "ik",
                tone = AvatarTone.Success,
                tagKey = "badged_ilker"
            )
        }
        PantrixBadgedBox(
            badge = { PantrixBadge(count = MANY * 3, tagKey = "team") },
            overlap = BadgeOverlap.Circular
        ) {
            PantrixAvatar(
                contentDescription = "Ekip, 99'dan fazla yeni mesaj",
                icon = PantrixIcons.Person,
                tone = AvatarTone.Primary,
                tagKey = "badged_team"
            )
        }
    }
}

/**
 * `colors` rozete bir tonun değil, verilen rengin dolgusunu verir: burada temanın hiçbir rolünde olmayan, uygulamanın
 * kendi moru. Yalnızca verilen alanlar değişir; verilmeyeni yine ton belirler.
 *
 * Bu rozetler tek başına durur, bir ikonun üstünde değil. Bu yüzden ne söylediklerini kendileri söyler:
 * `contentDescription` verildi ve ekran okuyucu "4 yeni teklif" diye okur.
 */
@DemoExample(DemoComponent.Badge, "Kendi rengi ve kendi açıklaması")
@Composable
internal fun BadgeOwnColors() {
    val own = ownColors()
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixBadge(count = 3, contentDescription = "3 yeni bildirim", tagKey = "described")
        PantrixBadge(
            count = 4,
            colors = BadgeColors(container = own.color, content = own.onColor),
            contentDescription = "4 yeni teklif",
            tagKey = "own_colors"
        )
    }
}

/**
 * Rozet bir yazının üstünde de durabilir. `PantrixBadgedBox` içeriğinin satır çizgisini korur: `alignByBaseline` ile
 * "yeni" etiketi yanındaki başlıkla aynı satırda durur, nokta da etiketin köşesinde.
 */
@DemoExample(DemoComponent.Badge, "Bir yazının yanında")
@Composable
internal fun BadgeBesideText() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixText(
            text = "Kampanyalar",
            modifier = Modifier.alignByBaseline(),
            style = PantrixTheme.typography.callout
        )
        PantrixBadgedBox(
            badge = { PantrixBadge(tone = BadgeTone.Primary, tagKey = "new") },
            modifier = Modifier.alignByBaseline()
        ) {
            PantrixText(text = "yeni", style = PantrixTheme.typography.footnote)
        }
    }
}

/** Her ton için bir sayı: tek hane, iki hane ve yazılan en büyük sayıyı aşan biri de aralarında. */
private val TONE_COUNTS = listOf(1, 12, 5, 8, 120, 0)

private const val START_UNREAD = 5
private const val MANY = 50

/**
 * Atan bir nokta (`pulse`): canlı bir şeyin işareti, akan bir kayıt gibi. Halka yer kaplamaz; sistem daha az hareket
 * isterse çizilmez. Sayılı bir rozet atmaz.
 */
@DemoExample(DemoComponent.Badge, "Canlı nokta")
@Composable
internal fun BadgeLive() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixBadge(tone = BadgeTone.Success, contentDescription = "Canlı", pulse = true, tagKey = "live")
        PantrixText(text = "Kayıtlar akıyor")
    }
}
