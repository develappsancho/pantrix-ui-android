package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.button.buttonColors
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.shell.LocalDemoDarkTheme
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColorScale
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.PantrixPalette
import com.pantrixui.android.foundation.token.color.contentColorFor
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.color.rememberPantrixColors
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor

/**
 * Temanın renkleri: `PantrixTheme.colors`. Bir bileşen rengini adıyla değil işiyle ister: ana iş `primary`'dir, bir
 * hata `danger`, bir kartın zemini `surface`. O işin hangi renk olduğunu tema söyler; açık temadan koyuya geçildiğinde
 * bileşenin kodu değişmez, rengi değişir.
 *
 * Rollerin, zeminlerin ve çizgilerin örnekleri renklerini `PantrixTheme.colors`'tan okur, bir renk kodu yazmaz:
 * "Ayarlar"da tema açıktan koyuya çevrildiğinde onunla birlikte değişirler. Palet temaya bakmaz: skalaları iki temada
 * da aynıdır.
 *
 * - **Altı rol.** `primary` markanın rolüdür: ana iş ve seçili olan. `success`, `info`, `warning` ve `danger` bir
 *   durumu söyler; `neutral` kendi rengi olmayan, göze batmaması gerekenin rolüdür.
 * - **Bir rolün dört rengi.** Her rol bir `PantrixColor`'dır: `color` rolün tam gücü, `container` yumuşağı; `onColor`
 *   ve `onContainer` onların üstüne çizilen yazının ve ikonun rengi.
 * - **İki zemin.** `background` uygulamanın arka zeminidir; `surface` öne çıkan ya da gruplanan alanın: bir kart, bir
 *   sheet, bir dialog, bir menü.
 * - **Yazı renkleri.** Zeminlerin üstünde asıl metin `textPrimary`, yardım metni `textSecondary`, kullanılamayanın
 *   metni `textDisabled` ile yazılır. `textInverse` temanın tersi tonda bir dolgunun üstündeki yazıdır.
 * - **Kenarlar ve çizgiler.** `border` bir kutunun yumuşak kenarı, `borderHover` imlecin altındaki hâli,
 *   `borderStrong` yalnızca işaretinden ibaret bir kontrolün işareti, `divider` öğelerin arasındaki çizgidir.
 * - **Devre dışı, odak, scrim.** `disabledContainer` ve `disabledContent` kullanılamayan bir kontrolün dolgusu ve
 *   üstündekidir; `focusRing` klavye odağındakinin çevresindeki halka, `scrim` bir modalın arkasına serilen renk.
 * - **İçerik rengi.** Bir dolgu, üstüne ne renkle yazıldığını içindekilere söyler: renk verilmeyen yazı ve ikon onu
 *   alır. `contentColorFor` bir dolgunun eşini temadan bulur.
 * - **Grafik renkleri.** `chart`, bir grafiğin serilerini birbirinden ayırdığı renklerdir, dağıtıldıkları sırayla.
 *   Bir rol değildirler: serinin ne olduğunu söylemezler, yalnızca onu ötekilerden ayırırlar.
 * - **Palet.** `PantrixPalette` on sekiz rengin her birini on bir basamakta verir. Roller basamaklarını oradan seçer;
 *   bileşenler rolleri okur, paleti değil.
 * - **Kendi renklerin.** `PantrixColors` bir `data class`'tır: `PantrixColors.Light` ve `PantrixColors.Dark` hazır
 *   iki settir, `copy` bir setin tek bir rolünü değiştirir, `PantrixTheme(colors = …)` seti temaya verir.
 */
@DemoPage(
    DemoComponent.Colors,
    api = [
        "PantrixColors",
        "PantrixColor",
        "PantrixColors.roles",
        "PantrixColors.contentColorFor",
        "PantrixColors.contentOn",
        "rememberPantrixColors",
        "LocalPantrixContentColor",
        "ProvidePantrixContentColor",
        "PantrixPalette",
        "PantrixColorScale"
    ]
)
internal object ColorsDemo

/**
 * Her satır bir rol, her kutu o rolün bir dolgusu. Soldaki `color`, rolün tam gücüdür: dolu bir düğmenin dolgusu.
 * Sağdaki `container`, rolün yumuşağıdır: yumuşak bir düğmenin ya da renklendirilmiş bir alanın dolgusu. Kutunun
 * içindeki iki satır o dolgunun üstünde okunan renkle yazıldı: `color`'ın üstünde `onColor`, `container`'ın üstünde
 * `onContainer`.
 *
 * Renklerin hiçbiri burada yazılı değil, hepsi `PantrixTheme.colors`'tan okunur. "Ayarlar"da temayı koyuya çevir: aynı
 * altı rol, koyu zeminde okunan renkleriyle gelir.
 */
@DemoExample(DemoComponent.Colors, "Altı rol", uses = ["ColorSwatch"])
@Composable
internal fun ColorsRoles() {
    val colors = PantrixTheme.colors
    val roles = listOf(
        "primary" to colors.primary,
        "success" to colors.success,
        "info" to colors.info,
        "warning" to colors.warning,
        "danger" to colors.danger,
        "neutral" to colors.neutral
    )
    roles.forEach { (name, role) ->
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixText(text = name, modifier = Modifier.width(72.dp))
            ColorSwatch(
                name = "color",
                fill = role.color,
                ink = role.onColor,
                modifier = Modifier.weight(1f),
                inkName = "onColor"
            )
            ColorSwatch(
                name = "container",
                fill = role.container,
                ink = role.onContainer,
                modifier = Modifier.weight(1f),
                inkName = "onContainer"
            )
        }
    }
}

/**
 * Temanın iki zemini var. `background` uygulamanın arka zeminidir, her şeyin arkasında durur. `surface` öne çıkan ya da
 * gruplanan alanın zeminidir: bir kart, bir sheet, bir dialog, bir menü. İkisinin üstünde de yazı aynı renklerle
 * yazılır: asıl metin `textPrimary`, yardım metni `textSecondary`, kullanılamayan bir şeyin metni
 * `textDisabled`. Yazı olmayan, başka bir şeyin renk vermediği bir ikon gibi, `onSurface` ile çizilir.
 *
 * Alttaki kutu temanın tersi tonda bir dolgudur: üstündeki yazı `textInverse`'tür, açık temada beyaz, koyuda siyaha
 * yakın. Tooltip böyle çizilir: dolgusu `onSurface`, yazısı `textInverse`.
 */
@DemoExample(DemoComponent.Colors, "Zeminler ve yazı renkleri")
@Composable
internal fun ColorsGroundsAndText() {
    val colors = PantrixTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        listOf("background" to colors.background, "surface" to colors.surface).forEach { (name, ground) ->
            PantrixSurface(modifier = Modifier.weight(1f), color = ground, border = colors.border) {
                Column(
                    modifier = Modifier.padding(PantrixTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
                ) {
                    PantrixText(text = name, style = PantrixTheme.typography.callout)
                    PantrixText(text = "textPrimary", color = colors.textPrimary)
                    PantrixText(text = "textSecondary", color = colors.textSecondary)
                    PantrixText(text = "textDisabled", color = colors.textDisabled)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, tint = colors.onSurface)
                        PantrixText(text = "onSurface")
                    }
                }
            }
        }
    }
    ColorSwatch(
        name = "textInverse",
        fill = colors.onSurface,
        ink = colors.textInverse,
        modifier = Modifier.fillMaxWidth(),
        inkName = "onSurface dolgusunun üstünde"
    )
}

/**
 * `border` bir kutunun kenarıdır: bir metin alanının, bir chip'in. Bilerek yumuşaktır: `divider`'dan güçlü, yazıdan çok
 * daha sessiz. `borderHover` aynı kenarın imlecin altındaki hâlidir, bir basamak güçlüsü. `borderStrong` yalnızca
 * işaretinden ibaret bir kontrolün işaretidir: bir checkbox'ın kutusu, bir radio button'ın halkası, kapalı bir switch.
 * Durduğu zemine karşı 3:1'dir (WCAG 1.4.11): kontrol seçilmeden önce de görünür. Alttaki checkbox'ın boş kutusu
 * onunla çizilir.
 *
 * `border` o 3:1'in altındadır. Alanlarının kenarı için bunu karşılaması gereken bir ürün temasına burada daha güçlü
 * bir renk verir.
 *
 * `divider` öğelerin ya da bölümlerin arasındaki çizgidir, `border`'dan açıktır: ayırır, bir kontrolün kenarı
 * değildir. Renk verilmeyen bir `PantrixHorizontalDivider` temanın zeminlerinde onunla çizilir.
 */
@DemoExample(DemoComponent.Colors, "Kenarlar ve çizgiler")
@Composable
internal fun ColorsBordersAndDividers() {
    val colors = PantrixTheme.colors
    var checked by rememberSaveable { mutableStateOf(false) }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        listOf(
            "border" to colors.border,
            "borderHover" to colors.borderHover,
            "borderStrong" to colors.borderStrong
        ).forEach { (name, edge) ->
            PantrixSurface(border = edge) {
                PantrixText(text = name, modifier = Modifier.padding(PantrixTheme.spacing.md))
            }
        }
    }
    PantrixCheckbox(
        checked = checked,
        onCheckedChange = { checked = it },
        label = "Boş kutunun kenarı: borderStrong",
        tagKey = "border_strong"
    )
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixText(text = "Profil")
        PantrixHorizontalDivider()
        PantrixText(text = "Güvenlik")
        PantrixHorizontalDivider()
        PantrixText(text = "Aradaki çizgiler: divider", color = colors.textSecondary)
    }
}

/**
 * Kullanılamayan bir kontrolün dolgusu `disabledContainer`, üstündeki yazı ve ikon `disabledContent`'tir: yanındaki
 * devre dışı düğme o ikisiyle çizilir. Bir dolgunun üstünde durmayan devre dışı metin `textDisabled`'dır: devre dışı
 * bir checkbox'ın etiketi.
 *
 * `focusRing` klavye odağını alan bileşenin çevresindeki halkanın rengidir. Buradaki kutunun kenarı o renkle ve
 * halkanın kalınlığıyla (`PantrixTheme.platform.focusRingWidth`) çizildi. `scrim` bir modalın, bir dialog'un ya da bir
 * sheet'in arkasında uygulamanın üstüne serilen renktir: son kutunun yazısı onun altında kalır.
 */
@DemoExample(DemoComponent.Colors, "Devre dışı, odak halkası ve scrim", uses = ["ColorSwatch"])
@Composable
internal fun ColorsDisabledFocusAndScrim() {
    val colors = PantrixTheme.colors
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        ColorSwatch(
            name = "disabledContainer",
            fill = colors.disabledContainer,
            ink = colors.disabledContent,
            inkName = "disabledContent"
        )
        PantrixButton(text = "Devre dışı düğme", onClick = {}, enabled = false, tagKey = "disabled_button")
    }
    PantrixCheckbox(
        checked = false,
        onCheckedChange = {},
        enabled = false,
        label = "Devre dışı etiket: textDisabled",
        tagKey = "disabled_label"
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixText(
            text = "focusRing",
            modifier = Modifier
                .border(PantrixTheme.platform.focusRingWidth, colors.focusRing, PantrixTheme.shapes.md)
                .padding(PantrixTheme.spacing.md)
        )
        Box {
            PantrixText(text = "scrim'in altındaki yazı", modifier = Modifier.padding(PantrixTheme.spacing.md))
            Box(modifier = Modifier.matchParentSize().background(colors.scrim, PantrixTheme.shapes.md))
        }
    }
}

/**
 * Bir dolgu, üstüne ne renkle yazıldığını içindekilere söyler. `PantrixSurface` bir rolün rengiyle doldurulduğunda
 * temanın o renkle eşlediğini içerik rengi olarak verir: `color` için `onColor`, `container` için `onContainer`.
 * İlk iki kutunun içindeki ikona, yazıya ve çizgiye renk verilmedi; üçü de o rengi aldı. Çizgi o rengin yüzde otuzudur.
 *
 * Temanın kendi zeminleri bir içerik rengi vermez. Üçüncü kutu `surface` ile dolu: içindeki her bileşen kendi
 * varsayılanıyla çizilir, yazı `textPrimary`, ikon `onSurface`, çizgi `divider` ile.
 *
 * Son kutunun dolgusu temanın hiçbir rolünde yok. Tema onun üstünde neyin okunduğunu bilemez: içerik rengini çağıran
 * verir, `contentColor` ile.
 */
@DemoExample(DemoComponent.Colors, "Dolgunun söylediği içerik rengi", uses = ["FillContent"])
@Composable
internal fun ColorsContentColor() {
    val colors = PantrixTheme.colors
    val own = ownColors()
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.primary.color) {
        FillContent(name = "primary.color")
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.success.container) {
        FillContent(name = "success.container")
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.surface, border = colors.divider) {
        FillContent(name = "surface")
    }
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = own.color, contentColor = own.onColor) {
        FillContent(name = "Temada olmayan bir renk")
    }
}

/**
 * `chart`, bir grafiğin serilerine dağıttığı renklerdir: ilk seri ilkini alır, ikinci ikincisini. Seri sayısı renk
 * sayısını geçerse `chartColor(index)` baştan başlar. Varsayılan setlerde on renk vardır.
 *
 * Üç şey gözetilerek seçildiler. Her biri temanın iki zemininde de bir çizginin ya da bir çubuğun görünmesine yetecek
 * kadar ayrışır: en az 3:1. Açık set ile koyu set aynı renk ailelerini aynı sırada taşır: tema değişince bir seri
 * rengini değil, yalnızca tonunu değiştirir. Sıra da, yan yana gelen iki rengin kırmızıyla yeşili ya da maviyle
 * sarıyı ayırmayan bir göz için de ayrı kalacağı biçimde kuruldu; basamakların bir kısmının komşusundan bir açık ya
 * da bir koyu olması bundandır.
 *
 * Yine de on seriyi yalnızca renk taşımaz, hiçbir göz için: çok serili bir grafik serilerini renkten fazlasıyla
 * işaretler. Kendi markanın renkleri için `PantrixTheme.colors.copy(chart = listOf(…))` yeter.
 */
@DemoExample(DemoComponent.Colors, "Grafik renkleri")
@Composable
internal fun ColorsChart() {
    val strings = PantrixTheme.strings
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        PantrixTheme.colors.chart.forEachIndexed { index, color ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(40.dp).background(color, PantrixTheme.shapes.sm))
                PantrixText(text = strings.number(index + 1), style = PantrixTheme.typography.caption)
            }
        }
    }
}

/**
 * `PantrixPalette` temanın renklerinin seçildiği ham skalalardır: on sekiz renk, her biri on bir basamakta, soldan sağa
 * 50, 100, 200 ve yüzer yüzer 900'e, sonra 950. Hepsi `PantrixPalette.all` ile adlarıyla birlikte gelir.
 *
 * Varsayılan temalarda bir rolün `color`'ı açık temada skalasının 600'ü ya da 700'üdür, koyuda 400'ü; `container`'ı
 * açık temada 100'ü, koyuda 900'üdür, `neutral` için 800'ü. Orada `primary` rolü `Blue`, `success` rolü `Green`,
 * `info` rolü `Cyan`, `warning` rolü `Amber`, `danger` rolü `Red` skalasındandır; `neutral` rolü, zeminler, yazı ve
 * çizgiler `Slate` skalasından. Açık temadaki beyazlar hiçbir skalanın basamağı değildir: `surface`, `textInverse` ve
 * rollerin `onColor`'ı.
 *
 * Bir bileşen paleti okumaz, rolleri okur. Palet, bir temanın rollerini kurarken basamak seçmek içindir.
 */
@DemoExample(DemoComponent.Colors, "Paletin skalaları", uses = ["shades"])
@Composable
internal fun ColorsPalette() {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        PantrixPalette.all.forEach { (name, scale) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                PantrixText(text = name, modifier = Modifier.width(64.dp), style = PantrixTheme.typography.footnote)
                scale.shades().forEach { shade ->
                    Box(modifier = Modifier.weight(1f).height(24.dp).background(shade))
                }
            }
        }
    }
}

/**
 * Temanın altı rolünde olmayan bir renk gerektiğinde rol paletten kurulur: bir `PantrixColor`, dört rengiyle. Burada
 * `Violet` skalasından, temanın kendi rollerinin basamaklarıyla: açık temada 600 ve üstünde beyaz, koyu temada 400 ve
 * üstünde 950. Böylece renk iki temada da zeminden ayrılır ve üstündeki yazı okunur. Uygulama temasının koyu olup
 * olmadığını kendisi bilir; bu uygulamada `LocalDemoDarkTheme` söyler.
 *
 * Kurulan rol temanın rolleri gibi kullanılır: `buttonColors(variant)` ondan bir düğmenin renklerini çıkarır. Öteki
 * sayfalardaki "uygulamanın kendi rengi" örnekleri bu mordur.
 */
@DemoExample(DemoComponent.Colors, "Paletten kurulan kendi rolün", uses = ["ColorSwatch"])
@Composable
internal fun ColorsOwnRole() {
    val violet = PantrixPalette.Violet
    val own = if (LocalDemoDarkTheme.current) {
        PantrixColor(
            color = violet.shade400,
            onColor = violet.shade950,
            container = violet.shade900,
            onContainer = violet.shade100
        )
    } else {
        PantrixColor(
            color = violet.shade600,
            onColor = Color.White,
            container = violet.shade100,
            onContainer = violet.shade900
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        ColorSwatch(
            name = "color",
            fill = own.color,
            ink = own.onColor,
            modifier = Modifier.weight(1f),
            inkName = "onColor"
        )
        ColorSwatch(
            name = "container",
            fill = own.container,
            ink = own.onContainer,
            modifier = Modifier.weight(1f),
            inkName = "onContainer"
        )
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixButton(
            text = "Kampanyaya katıl",
            onClick = {},
            colors = own.buttonColors(ButtonVariant.Solid),
            tagKey = "own_solid"
        )
        PantrixButton(
            text = "Ayrıntılar",
            onClick = {},
            colors = own.buttonColors(ButtonVariant.Soft),
            tagKey = "own_soft"
        )
        PantrixButton(
            text = "Vazgeç",
            onClick = {},
            colors = own.buttonColors(ButtonVariant.Outline),
            tagKey = "own_outline"
        )
    }
}

/**
 * Markanın rengi `primary` rolüdür ve onu tema verir. `PantrixColors` bir `data class` olduğu için `copy` ile tek bir
 * rol değiştirilir; `PantrixTheme(colors = …)` yeni seti içindekilere verir. Buradaki düğmelere, checkbox'a ve
 * switch'e renk verilmedi: `primary`'yi okurlar ve temanın verdiği morla çizilirler.
 *
 * Uygulamanın tamamı için aynı şey en dıştaki temada yapılır. `focusRing` ayrı bir renktir: `primary` değişince o
 * değişmez, istenirse o da verilir.
 */
@DemoExample(DemoComponent.Colors, "Markanın rengini değiştiren tema")
@Composable
internal fun ColorsOwnBrand() {
    val own = ownColors()
    var agreed by rememberSaveable { mutableStateOf(true) }
    var notify by rememberSaveable { mutableStateOf(true) }
    PantrixTheme(colors = PantrixTheme.colors.copy(primary = own)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        ) {
            PantrixButton(text = "Kaydet", onClick = {}, tagKey = "brand_save")
            PantrixButton(text = "Önizle", onClick = {}, variant = ButtonVariant.Soft, tagKey = "brand_preview")
            PantrixButton(text = "Vazgeç", onClick = {}, variant = ButtonVariant.Outline, tagKey = "brand_cancel")
        }
        PantrixCheckbox(
            checked = agreed,
            onCheckedChange = { agreed = it },
            label = "Koşulları kabul ediyorum",
            tagKey = "brand_agree"
        )
        PantrixSwitchButton(
            checked = notify,
            onCheckedChange = { notify = it },
            label = "Bildirim gönder",
            tagKey = "brand_notify"
        )
    }
}

/**
 * Uygulamanın kendi bileşeni de içerik rengini temadan bulur. `Pill` bir dolgu alır ve üstüne çizeceğinin rengini
 * `contentOn` ile sorar: dolgu bir rolün rengiyse onunla eşlenen renk (`contentColorFor`'un bulduğu), temanın
 * zeminiyse `textPrimary`, temanın bilmediği bir renkse bileşenin kendi varsayılanı. `ProvidePantrixContentColor`
 * o rengi içindekilere verir: yazıya ve ikona renk verilmedi, ikisi de onu aldı.
 *
 * Alttaki satır `contentColorFor`'u doğrudan sorar: başarının dolgusunda `onColor` verir.
 */
@DemoExample(DemoComponent.Colors, "Kendi bileşeninin içerik rengi", uses = ["Pill"])
@Composable
internal fun ColorsOwnComponentContent() {
    val colors = PantrixTheme.colors
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        Pill(text = "Kaydedildi", fill = colors.success.color)
        Pill(text = "Taslak", fill = colors.warning.container)
        Pill(text = "Zeminde", fill = colors.surface)
    }
    val onFill = colors.contentColorFor(colors.success.color)
    PantrixText(
        text = "contentColorFor(success.color) onColor mı: " +
            if (onFill == colors.success.onColor) "evet" else "hayır",
        style = PantrixTheme.typography.footnote,
        color = colors.textSecondary
    )
}

/**
 * Pantrix'in kendi iki seti: `rememberPantrixColors(darkTheme)` açık ya da koyu olanı verir, uygulamanın markası ne
 * olursa olsun. İkisi `PantrixColors.Light` ve `PantrixColors.Dark` olarak da okunur: bir uygulama kendi setini
 * onlardan `copy` ile kurar. Burada iki bölüm iki seti alıyor; her biri zeminini kendi `surface`'iyle çizer.
 */
@DemoExample(DemoComponent.Colors, "Pantrix'in iki seti")
@Composable
internal fun ColorsTwoSets() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        listOf(false, true).forEach { dark ->
            val set = rememberPantrixColors(darkTheme = dark)
            PantrixTheme(darkTheme = dark, colors = set) {
                PantrixSurface(border = PantrixTheme.colors.divider) {
                    Column(
                        modifier = Modifier.padding(PantrixTheme.spacing.md),
                        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
                    ) {
                        PantrixText(text = if (set == PantrixColors.Dark) "PantrixColors.Dark" else "PantrixColors.Light")
                        PantrixButton(text = "Devam", onClick = {}, tagKey = if (dark) "dark_set" else "light_set")
                    }
                }
            }
        }
    }
}

/**
 * Kendi dolgusunu alan küçük bir hap: üstündekilerin rengini temadan sorar ve içindekilere verir. Temanın bilmediği
 * bir dolguda kendi varsayılanıyla, `textPrimary` ile çizer.
 */
@Composable
private fun Pill(
    text: String,
    fill: Color
) {
    val colors = PantrixTheme.colors
    val content = colors.contentOn(given = fill, usual = colors.surface, otherwise = colors.textPrimary)
    Row(
        modifier = Modifier
            .background(fill, PantrixTheme.shapes.full)
            .border(1.dp, colors.divider, PantrixTheme.shapes.full)
            .padding(horizontal = PantrixTheme.spacing.md, vertical = PantrixTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProvidePantrixContentColor(content) {
            PantrixIcon(imageVector = PantrixIcons.Check, contentDescription = null, size = 16.dp)
            PantrixText(text = text, style = PantrixTheme.typography.footnote)
        }
    }
}

/** Bir renk kutusu: [fill] ile dolu, üstünde [ink] rengiyle yazılmış adı ve, verildiyse, o yazı renginin adı. */
@Composable
private fun ColorSwatch(
    name: String,
    fill: Color,
    ink: Color,
    modifier: Modifier = Modifier,
    inkName: String? = null
) {
    Column(
        modifier = modifier
            .background(fill, PantrixTheme.shapes.md)
            .padding(PantrixTheme.spacing.md)
    ) {
        PantrixText(text = name, color = ink)
        if (inkName != null) PantrixText(text = inkName, style = PantrixTheme.typography.caption, color = ink)
    }
}

/** Renk verilmemiş bir ikon, bir yazı ve bir çizgi: üçü de içinde durdukları dolgunun söylediği renkle çizilir. */
@Composable
private fun FillContent(name: String) {
    Column(
        modifier = Modifier.padding(PantrixTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null)
            PantrixText(text = name)
        }
        PantrixHorizontalDivider()
        PantrixText(text = "Bu yazıya, ikona ve çizgiye renk verilmedi.", style = PantrixTheme.typography.footnote)
    }
}

/** Bir skalanın on bir basamağı, açıktan koyuya. */
private fun PantrixColorScale.shades(): List<Color> = listOf(
    shade50,
    shade100,
    shade200,
    shade300,
    shade400,
    shade500,
    shade600,
    shade700,
    shade800,
    shade900,
    shade950
)
