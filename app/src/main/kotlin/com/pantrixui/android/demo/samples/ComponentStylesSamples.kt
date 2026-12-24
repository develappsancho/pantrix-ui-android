package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.pantrixui.android.components.container.card.CardStyle
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.IconStyle
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.opacity.PantrixOpacity
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.PantrixStyles
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.foundation.token.style.scaledForDensity
import com.pantrixui.android.foundation.token.style.toShape

/**
 * Bir bileşenin ölçüleri ve biçimi, stilidir: yüksekliği, iç boşluğu, köşesi, ikonunun boyu. Her stilin bir hazır
 * ayarı vardır; üstüne sırayla markanınki, temanınki ve bir bölümünki biner. Bir bileşenin kendi parametresi hepsinden
 * önce gelir.
 *
 * - **Uygulamanın tamamı.** `PantrixTheme(styles = pantrixStyles(…))` stilleri içindeki her yere verir. Bir stilin
 *   ezmesini anahtarı kurar: `ButtonStyle.override(ButtonStyle(…))`; her biri yalnızca değiştirdiği alanları söyler.
 * - **Bir bölüm.** `ProvidePantrixStyles(styles) { … }` stilleri yalnızca içindekilere verir, dıştakilerin üstüne.
 * - **Markanın yolları.** `ComponentTokenOverrides` bir markanın değişikliklerini yolla söyler: `"button.shape"`,
 *   `"icon.size"`. Bir hazır ayar onları taşır; `PantrixTheme(componentOverrides = …)` da verir.
 * - **Okumak.** `PantrixTheme.style(ButtonStyle)` bir stilin o yerde geçerli hâlidir: hazır ayar, marka, tema, bölüm ve
 *   yoğunluk birlikte.
 * - **Kendi bileşenin.** Bir `PantrixStyle` ve onun `PantrixStyleKey`'i uygulamanın kendi bileşenini de aynı düzene
 *   sokar: bir hazır ayarı olur, temada ve bölümde ezilir, yoğunlukla ölçeklenir.
 */
@DemoPage(
    DemoComponent.ComponentStyles,
    api = [
        "PantrixStyles",
        "pantrixStyles",
        "ProvidePantrixStyles",
        "PantrixStyle",
        "PantrixStyleKey",
        "ComponentTokenOverrides",
        "PantrixOpacity"
    ]
)
internal object ComponentStylesDemo

/**
 * Uygulamanın tamamına stiller: dıştaki `PantrixTheme`'e `styles = pantrixStyles(…)` verilir. Burada içteki tema aynı
 * şeyi bir bölüme yapıyor: düğmelerin köşesi küçük (`ShapeRole.Small`), ikonlar 28dp. Hiçbir bileşene parametre
 * verilmedi; ikinci satır stilleri değişmemiş hâliyle aynı bileşenler.
 */
@DemoExample(DemoComponent.ComponentStyles, "Uygulamanın stilleri", uses = ["StyledRow"])
@Composable
internal fun ComponentStylesForTheApp() {
    val styles: PantrixStyles = remember {
        pantrixStyles(
            ButtonStyle.override(ButtonStyle(shape = ShapeRole.Small)),
            IconStyle.override(IconStyle(size = IconSizeSpec.Fixed(28.dp)))
        )
    }
    PantrixTheme(styles = styles) { StyledRow("styled") }
    StyledRow("plain")
}

/**
 * Bir bölüm. `ProvidePantrixStyles` stilleri yalnızca içindekilere verir, dıştaki stillerin üstüne: içteki kartın
 * köşesi küçük (`ShapeRole.Small`), dıştaki kart stilin orta köşesini korur.
 */
@DemoExample(DemoComponent.ComponentStyles, "Bir bölümün stilleri")
@Composable
internal fun ComponentStylesForAPart() {
    val styles = remember { pantrixStyles(CardStyle.override(CardStyle(shape = ShapeRole.Small))) }
    PantrixCard {
        PantrixText(text = "Bölümün dışında")
        PantrixText(
            text = "Kartın köşesi stilin kendisinden",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
    ProvidePantrixStyles(styles) {
        PantrixCard {
            PantrixText(text = "Bölümün içinde")
            PantrixText(
                text = "Kartın köşesi bu bölümün stilinden",
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

/**
 * Bir markanın değişiklikleri yolla söylenir: ilk parça stilin adı, gerisi alanı. `ComponentTokenOverrides` onları
 * şekiller, ölçüler, açılıp kapananlar (`flags`) ve süreler (`millis`) olarak taşır; bir markanın hazır ayarı
 * (`DesignPreset`) da böyle verir. Burada düğmeler `"button.shape"` ile orta yuvarlak, ikonlar `"icon.size"` ile 16dp,
 * anahtarın topu `"switch.thumbAlwaysLight"` ile her durumda beyaz. `PantrixTheme.style(ButtonStyle)` geçerli stili
 * okur.
 */
@DemoExample(DemoComponent.ComponentStyles, "Markanın yolları", uses = ["StyledRow", "BRAND"])
@Composable
internal fun ComponentStylesBrandPaths() {
    PantrixTheme(componentOverrides = BRAND) {
        StyledRow("brand")
        var on by rememberSaveable { mutableStateOf(false) }
        PantrixSwitchButton(checked = on, onCheckedChange = { on = it }, label = "Bildirimler", tagKey = "brand_switch")
        val button = PantrixTheme.style(ButtonStyle)
        PantrixText(
            text = "Orta düğmenin yüksekliği: ${button.medium.height.value.toInt()}dp",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/**
 * Uygulamanın kendi bileşeni de stillenir. `PromoStyle` bir `PantrixStyle`'dır: her alanının bir "verilmedi" değeri
 * vardır, `merge` verilenleri üstüne alır, `scaled` havasını yoğunlukla çarpar (`scaledForDensity`). Eşlik eden nesnesi
 * `PantrixStyleKey`'idir: hazır ayarını (`preset`) ve markanın yollarını (`"promo.padding"`) okur. Bileşen stilini
 * `PantrixTheme.style(PromoStyle)` ile alır, şeklini `toShape()` ile.
 *
 * Üstteki kutu hazır ayarındadır; alttakinin bölümü onu `PromoStyle.override(…)` ile hap biçimine sokar.
 */
@DemoExample(DemoComponent.ComponentStyles, "Kendi bileşenin stili", uses = ["PromoStyle", "Promo"])
@Composable
internal fun ComponentStylesOwnComponent() {
    Promo("Kış indirimi: kargo bedava")
    ProvidePantrixStyles(remember { pantrixStyles(PromoStyle.override(PromoStyle(shape = ShapeRole.Full))) }) {
        Promo("Bugün sipariş verene ertesi gün teslim")
    }
}

/** Stillerden ölçü alan bir sıra: iki düğme ve bir ikon. */
@Composable
private fun StyledRow(tagKey: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixButton(text = "Kaydet", onClick = {}, tagKey = "${tagKey}_save")
        PantrixButton(text = "Vazgeç", onClick = {}, variant = ButtonVariant.Outline, tagKey = "${tagKey}_cancel")
        PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = "Yıldız")
    }
}

/**
 * Kendi çizdiğin bir kontrol bir basışa ve bir fareye kütüphaneninkiler gibi yanıt verir: `PantrixOpacity` onların
 * kullandığı payları verir. Kutunun içerik rengi, basılıyken `Press`, takılı bir fare üstündeyken `Hover` kadar üstüne
 * serilir; kenarı bir dolgunun üstündeki çizgiler gibi `LineOnFill` kadardır. Kutuya bas.
 */
@DemoExample(DemoComponent.ComponentStyles, "Kendi kontrolünün hâlleri")
@Composable
internal fun ComponentStylesOwnStates() {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val pressed by source.collectIsPressedAsState()
    var count by rememberSaveable { mutableIntStateOf(0) }
    val role = PantrixTheme.colors.primary
    val share = when {
        pressed -> PantrixOpacity.Press
        hovered -> PantrixOpacity.Hover
        else -> 0f
    }
    Box(
        modifier = Modifier
            .clip(PantrixTheme.shapes.md)
            .background(role.container)
            .border(1.dp, role.onContainer.copy(alpha = PantrixOpacity.LineOnFill), PantrixTheme.shapes.md)
            .clickable(interactionSource = source, indication = null) { count++ }
            .testTag("own_control")
            .background(role.onContainer.copy(alpha = share))
            .padding(PantrixTheme.spacing.lg)
    ) {
        PantrixText(text = "Basıldı: $count", color = role.onContainer)
    }
}

/** Bir markanın değişiklikleri, yollarıyla. */
private val BRAND = ComponentTokenOverrides(
    shapes = mapOf("button.shape" to ShapeRole.Medium),
    dimensions = mapOf("icon.size" to 16.dp),
    flags = mapOf("switch.thumbAlwaysLight" to true),
    millis = mapOf("tooltip.pointerRestMillis" to 100)
)

/**
 * Uygulamanın kendi duyuru kutusunun stili: iç boşluğu ve şekli. Alanları verilmediğinde altındaki stilinkiler
 * kalır.
 */
@Immutable
private data class PromoStyle(
    val padding: Dp = Dp.Unspecified,
    val shape: ShapeSpec = ShapeSpec.Unspecified
) : PantrixStyle<PromoStyle> {
    override fun merge(other: PromoStyle?): PromoStyle = if (other == null) {
        this
    } else {
        PromoStyle(
            padding = if (other.padding.isSpecified) other.padding else padding,
            shape = other.shape.takeOrElse { shape }
        )
    }

    override fun scaled(scale: Float): PromoStyle = copy(padding = padding.scaledForDensity(scale))

    /** Stilin anahtarı: adı `"promo"`, hazır ayarı ve markanın yolları. */
    companion object Key : PantrixStyleKey<PromoStyle>("promo") {
        override val preset: PromoStyle = PromoStyle(padding = 16.dp, shape = ShapeRole.Large)

        override fun brandOverride(overrides: ComponentTokenOverrides): PromoStyle? =
            if (overrides.hasOverridesFor(name)) {
                PromoStyle(padding = overrides.dimension("promo.padding"), shape = overrides.shape("promo.shape"))
            } else {
                null
            }
    }
}

/** Stilini temadan alan bir duyuru kutusu. */
@Composable
private fun Promo(text: String) {
    val style = PantrixTheme.style(PromoStyle)
    PantrixSurface(color = PantrixTheme.colors.success.container, shape = style.shape.toShape()) {
        Column(modifier = Modifier.padding(style.padding)) {
            PantrixText(text = text, color = PantrixTheme.colors.success.onContainer)
        }
    }
}
