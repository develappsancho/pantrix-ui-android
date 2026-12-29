package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.tag.TagColors
import com.pantrixui.android.components.data.tag.TagSize
import com.pantrixui.android.components.data.tag.TagSizeStyle
import com.pantrixui.android.components.data.tag.TagStyle
import com.pantrixui.android.components.data.tag.TagTone
import com.pantrixui.android.components.data.tag.TagVariant
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.typography.TypeRole

/**
 * Bir verinin üstündeki kısa bir etiket: bir durum, bir kategori, bir sürüm. Etiket okunur; kaldırılan ya da seçilen
 * şey bir chip'tir, başka bir öğenin üstündeki sayı ya da nokta bir rozettir.
 *
 * - **Altı ton.** `tone` etiketi temanın bir rolüyle çizer: `Primary`, `Info`, `Success`, `Warning`, `Danger` ve
 *   varsayılan `Neutral`. Marka rengi değişince bütün etiketler onunla değişir.
 * - **Üç biçim.** `Soft` rolün soluk dolgusudur ve varsayılandır; `Solid` rolün dolu rengidir, bir satırın asıl
 *   durumu için; `Outline` dolgusuzdur, kenarı ve yazısı rolün dolu rengindedir. Tema o rengi iki modunda da
 *   zeminlerinde okunacak biçimde seçer.
 * - **İkon ve nokta.** `icon` yazının önünde, yazının renginde durur. `dot` yazının önüne rolün dolu renginde küçük
 *   bir daire koyar: bir satırın içinde bulunduğu durum. İkon verildiyse nokta çizilmez.
 * - **Sözler, renk değil.** Anlamı yazı taşır: kırmızı bir "Gecikmiş", kırmızıyı göremeyen birine de aynı şeyi söyler.
 *   Ekran okuyucu etiketi tek bir şey olarak, sözleriyle duyar; `contentDescription` onların yerine geçer.
 * - **Kendiliğinden basılmaz.** Etiket odak almaz, dokunma hedefi yoktur ve bir chip'ten alçaktır: bir satırın içinde
 *   satırı ele geçirmeden durur. `onClick` verilen etiket bir düğmedir: menüsünü açan bir durum gibi.
 * - **Dört boyut.** `size` etiketin yüksekliğini, iç boşluğunu, ikonunu, noktasını ve yazısını seçer: `Medium` bir
 *   satırın ya da hücrenin etiketidir ve varsayılandır; `ExtraSmall` ve `Small` bir adın, sayının ya da rolün yanında,
 *   `Large` bir panelin üstünde tek başına durur. Her boyutun ölçüleri ve yazısı `TagStyle`'dadır.
 * - **Yazı.** Sözler tek satırdır, boyutunun yazısıyla, `Medium`'da temanın `footnote`'uyla yazılır ve yer bittiği
 *   yerde "…" ile kesilir. `textStyle` verilirse onun üstüne gelir: verdiği alanlar boyutun yazısının yerine geçer.
 *   Yazı büyüyünce etiket de uzar; rengi her zaman etiketinkidir.
 * - **Dolgunun üstünde.** `Soft` ve `Solid` kendi zeminlerini getirir, her yerde rolün renkleriyle çizilir. Temanın
 *   zemini olmayan bir dolgunun üstünde `Outline`'ın kenarı ve yazısı orada yazılan renktedir.
 * - **Kendi renkleri.** `colors` tonun renklerinin yerine geçer: verilen kullanılır, verilmeyen tonun kalır. Bir
 *   rolün dolgusu verilince temanın onunla eşlediği renk de gelir.
 * - **Ölçüler.** `Medium` bir etiket 24dp yüksekliğindedir ve köşeleri az yuvarlaktır: onu tam yuvarlak uçlu chip'ten
 *   ayıran budur.
 */
@DemoPage(
    DemoComponent.Tag,
    api = ["PantrixTag", "TagTone", "TagVariant", "TagSize", "TagStyle", "TagSizeStyle", "TagColors"]
)
internal object TagDemo

/**
 * Her satırda bir biçim, her biçimde altı ton: `Soft`, `Solid` ve `Outline`. Her etiketin sözü, tonun ne
 * anlattığını söyler; renk onu yalnızca destekler.
 */
@DemoExample(DemoComponent.Tag, "Tonlar ve biçimler")
@Composable
internal fun TagTonesAndVariants() {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        TagVariant.entries.forEach { variant ->
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
            ) {
                TONE_WORDS.forEach { (tone, words) ->
                    PantrixTag(text = words, tone = tone, variant = variant, tagKey = "${variant.name}_${tone.name}")
                }
            }
        }
    }
}

/**
 * İkon yazının önünde, yazının renginde durur ve ekran okuyucuya bir şey söylemez. Nokta rolün dolu rengindedir ve
 * bir durumu söyler: çevrimiçi, kesinti, çevrimdışı. İkisi birden verildiğinde ikon çizilir.
 */
@DemoExample(DemoComponent.Tag, "İkon ve nokta")
@Composable
internal fun TagIconsAndDots() {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        ) {
            PantrixTag(text = "Doğrulandı", tone = TagTone.Success, icon = PantrixIcons.Check)
            PantrixTag(text = "Beta", tone = TagTone.Info, icon = PantrixIcons.Info)
            PantrixTag(text = "Az stok", tone = TagTone.Warning, icon = PantrixIcons.Warning)
            PantrixTag(text = "Öne çıkan", tone = TagTone.Primary, variant = TagVariant.Solid, icon = PantrixIcons.Star)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        ) {
            PantrixTag(text = "Çevrimiçi", tone = TagTone.Success, dot = true, tagKey = "online")
            PantrixTag(text = "Kesinti", tone = TagTone.Danger, variant = TagVariant.Solid, dot = true)
            PantrixTag(text = "Çevrimdışı", dot = true)
            PantrixTag(text = "Aktif", tone = TagTone.Success, variant = TagVariant.Outline, dot = true)
        }
    }
}

/**
 * Dört boyut: bir adın yanındaki büyük harfli durum `ExtraSmall`, bir rol ya da sayı `Small`, bir satırın etiketi
 * `Medium`, bir panelin üstünde tek başına duran `Large`. Her boyut kendi yüksekliğini, ikonunu, noktasını ve
 * yazısını getirir: küçüklerde temanın `caption`'ı, `Medium`'da `footnote`'u, `Large`'da `label`'ı.
 */
@DemoExample(DemoComponent.Tag, "Boyutlar")
@Composable
internal fun TagSizes() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        PantrixTag(text = "PASİF", size = TagSize.ExtraSmall)
        PantrixTag(text = "Sahip", tone = TagTone.Primary, size = TagSize.Small)
        PantrixTag(text = "Ödendi", tone = TagTone.Success, dot = true)
        PantrixTag(text = "Yayında", tone = TagTone.Success, icon = PantrixIcons.Check, size = TagSize.Large)
    }
}

/**
 * Etiketin asıl yeri bir satırın sonu: faturanın durumu. Satır etiket kadar alçalmaz; etiket satırın içinde, satırı
 * ele geçirmeden durur ve ona basılmaz. Satıra basmak bir şey yapacaksa onu satır yapar.
 */
@DemoExample(DemoComponent.Tag, "Bir satırın durumu")
@Composable
internal fun TagInARow() {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        INVOICES.forEach { invoice ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PantrixText(text = invoice.number, modifier = Modifier.weight(1f), maxLines = 1)
                PantrixText(text = invoice.amount, color = PantrixTheme.colors.textSecondary, maxLines = 1)
                PantrixTag(
                    text = invoice.state.words,
                    tone = invoice.state.tone,
                    dot = true,
                    tagKey = "state_${invoice.key}"
                )
            }
        }
    }
}

/**
 * Bir yazının konuları, başlığının yanında: dolgusuz etiketler, renkli bir sayfada göze batmaz. Sığmayan etiketler
 * alt satıra geçer; bunu `FlowRow` yapar, etiket değil. En alttaki etiketin yeri dardır ve sözü "…" ile kesilir.
 */
@DemoExample(DemoComponent.Tag, "Bir başlığın yanında")
@Composable
internal fun TagTopics() {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            PantrixText(text = "Jetpack Compose'da tema", style = PantrixTheme.typography.title)
            TOPICS.forEach { topic -> PantrixTag(text = topic, variant = TagVariant.Outline) }
        }
        PantrixTag(
            text = "Onay bekleyen üç değişiklik var",
            modifier = Modifier.widthIn(max = NARROW_WIDTH.dp),
            tone = TagTone.Warning,
            tagKey = "narrow"
        )
    }
}

/**
 * Temanın zemini olmayan bir dolgunun üstünde, burada birincil rolün dolu renginde: `Soft` ve `Solid` kendi
 * zeminlerini getirir, rolün renkleriyle çizilir. Dolgusuz `Outline` ise orada yazılan renkte, burada beyazdır:
 * rolün kendi rengi o dolgunun üstünde okunmayabilir.
 */
@DemoExample(DemoComponent.Tag, "Bir dolgunun üstünde")
@Composable
internal fun TagOnAFill() {
    PantrixSurface(color = PantrixTheme.colors.primary.color) {
        FlowRow(
            modifier = Modifier.padding(PantrixTheme.spacing.md),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        ) {
            PantrixTag(text = "Yeni", tone = TagTone.Success)
            PantrixTag(text = "Sınırlı", tone = TagTone.Warning, variant = TagVariant.Solid)
            PantrixTag(text = "Sürüm 2.4", variant = TagVariant.Outline, tagKey = "outline_on_fill")
            PantrixTag(text = "Canlı", variant = TagVariant.Outline, dot = true)
        }
    }
}

/**
 * `colors`, temanın hiçbir rolünde olmayan bir renk verir: burada uygulamanın kendi moru. Verilmeyen renkler tonun
 * kalır. Son etiketin `contentDescription`'ı vardır: TalkBack "Gecikmiş" yerine "Ödeme durumu: gecikmiş" der.
 */
@DemoExample(DemoComponent.Tag, "Kendi renkleri ve kendi açıklaması")
@Composable
internal fun TagOwnColors() {
    val own = ownColors()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixTag(
            text = "Kampanya",
            colors = TagColors(container = own.container, content = own.onContainer, dot = own.color),
            dot = true,
            tagKey = "own"
        )
        PantrixTag(
            text = "Kampanya",
            variant = TagVariant.Outline,
            colors = TagColors(content = own.onContainer, border = own.color)
        )
        PantrixTag(
            text = "Gecikmiş",
            tone = TagTone.Danger,
            contentDescription = "Ödeme durumu: gecikmiş",
            tagKey = "described"
        )
    }
}

/**
 * Basılan bir durum: `onClick` etiketi bir düğme yapar, `trailingIcon` sonuna bir ok koyar. Burada durumu değiştiren bir
 * menüyü açar. Etiket küçük kalır, basılan yeri 48dp'lik dokunma hedefi kadardır; klavye odağında bir halkası olur ve
 * TalkBack onu bir düğme olarak, durumu ile okur.
 */
@DemoExample(DemoComponent.Tag, "Menü açan bir durum")
@Composable
internal fun TagWithAMenu() {
    var open by rememberSaveable { mutableStateOf(false) }
    var status by rememberSaveable { mutableStateOf(TagTone.Warning) }
    val words = mapOf(TagTone.Success to "Yayında", TagTone.Warning to "Taslak", TagTone.Danger to "Kaldırıldı")
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        anchor = {
            PantrixTag(
                text = words.getValue(status),
                tone = status,
                dot = true,
                trailingIcon = PantrixIcons.ChevronDown,
                onClick = { open = true },
                tagKey = "status"
            )
        },
        title = "Durum",
        tagKey = "status"
    ) {
        words.forEach { (tone, word) ->
            PantrixMenuItem(text = word, onClick = { status = tone }, selected = tone == status, tagKey = tone.name)
        }
    }
}

/**
 * Kendi stiliyle: `TagStyle` etiketin köşesini, her boyutunun da yüksekliğini, iç boşluğunu, noktasını ve yazısını
 * verir. Burada `Medium` etiketler hap biçiminde, 32dp yüksekliğinde, 10dp'lik noktalı ve temanın `label`'ıyla, kalın
 * yazılır; verilmeyen her alan temanın ön ayarıdır. Bir tema aynı stili `TagStyle.override` ile bütün etiketlerine
 * verir.
 *
 * `borderDash` etiketin kenarını kesiklere böler: gerçeğinin yerine duran bir şeyi, bir emülatörü ya da bir taslağı
 * işaretleyen etiket böyle ayrılır.
 */
@DemoExample(DemoComponent.Tag, "Kendi stiliyle")
@Composable
internal fun TagOwnStyle() {
    val style = TagStyle(
        shape = ShapeRole.Full,
        medium = TagSizeStyle(
            height = 32.dp,
            horizontalPadding = 14.dp,
            dotSize = 10.dp,
            textRole = TypeRole.Label,
            textWeight = FontWeight.Bold
        )
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixTag(
            text = "Çevrimiçi",
            tone = TagTone.Success,
            dot = true,
            style = style,
            tagKey = "online_pill"
        )
        PantrixTag(
            text = "Bakımda",
            tone = TagTone.Warning,
            dot = true,
            style = style,
            tagKey = "maintenance_pill"
        )
        PantrixTag(
            text = "Emülatör",
            variant = TagVariant.Outline,
            style = TagStyle(borderDash = DividerDash(dash = 3.dp)),
            tagKey = "emulator_dashed"
        )
    }
}

/** Bir faturanın durumu: sözü ve tonu. */
private enum class InvoiceState(val words: String, val tone: TagTone) {
    Paid("Ödendi", TagTone.Success),
    Due("Vadesi yakın", TagTone.Warning),
    Overdue("Gecikmiş", TagTone.Danger),
    Draft("Taslak", TagTone.Neutral)
}

private class Invoice(val key: String, val number: String, val amount: String, val state: InvoiceState)

private val INVOICES = listOf(
    Invoice("1042", "Fatura #1042", "940 ₺", InvoiceState.Paid),
    Invoice("1043", "Fatura #1043", "860 ₺", InvoiceState.Due),
    Invoice("1044", "Fatura #1044", "325 ₺", InvoiceState.Overdue),
    Invoice("1045", "Fatura #1045", "410 ₺", InvoiceState.Draft)
)

/** Her ton, ne anlattığını söyleyen bir sözle. */
private val TONE_WORDS = listOf(
    TagTone.Primary to "Öne çıkan",
    TagTone.Info to "Bilgi",
    TagTone.Success to "Ödendi",
    TagTone.Warning to "Süresi doluyor",
    TagTone.Danger to "Gecikmiş",
    TagTone.Neutral to "Taslak"
)

private val TOPICS = listOf("Kotlin", "Tasarım", "Erişilebilirlik")

/** Sözü sığmayan etiketin yeri, dp olarak. */
private const val NARROW_WIDTH = 160

/**
 * Etiketin kendi işareti (`leading`): bir çalışma alanının baş harfleri küçük bir karonun üstünde. Canlı bir durumun
 * noktası atar (`pulse`): noktadan büyüyüp solan bir halka. Sistem daha az hareket isterse nokta durur.
 */
@DemoExample(DemoComponent.Tag, "Kendi işareti ve canlı nokta")
@Composable
internal fun TagMarkAndLive() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixTag(
            text = "Pantrix Shop",
            leading = { PantrixAvatar(initials = "PS", size = 16.dp, contentDescription = null) },
            tagKey = "workspace"
        )
        PantrixTag(text = "Canlı", tone = TagTone.Success, dot = true, pulse = true, tagKey = "live")
    }
}
