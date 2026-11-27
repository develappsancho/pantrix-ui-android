package com.pantrixui.android.demo.samples

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.a11y.rememberPantrixPlatform
import com.pantrixui.android.foundation.platform.PantrixPointerIcons
import com.pantrixui.android.foundation.platform.systemDifferentiatesWithoutColor
import com.pantrixui.android.foundation.platform.systemIsInHighContrast
import com.pantrixui.android.foundation.platform.systemPantrixLocale
import com.pantrixui.android.foundation.platform.systemReduceMotion
import com.pantrixui.android.foundation.platform.systemUtcOffset
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt
import kotlin.time.Clock

/**
 * Ekranın erişilebilirlik kuralları ve Android'in erişilebilirlik ayarları. Tema bunları kendisi okur ve bileşenlere
 * söyler; uygulama da aynı yerden okuyabilir.
 *
 * - **Ekranın kuralları.** `PantrixPlatform` erişilebilirlik kararlarıdır: en küçük dokunma hedefi, 48dp, odak
 *   halkasının kalınlığı ve yalnızca klavyede mi görüneceği. `rememberPantrixPlatform()` bu cihazınkini verir ve
 *   yüksek karşıtlıklı metin açılınca halkayı kalınlaştırır; `PantrixPlatform.of(…)` ya da kurucusu başka kurallar
 *   kurar. `PantrixTheme(platform = …)` onları içindekilere verir.
 * - **Sistem ayarları.** Animasyonları kaldırmak, yüksek karşıtlıklı metin, renk düzeltme, sistemin dili ve saatinin
 *   UTC'den farkı: her biri bir `system…` işlevidir.
 * - **İmleç şekilleri.** `PantrixPointerIcons`, sürüklenince bir şeyi büyüten ya da küçülten bir denetimin üstündeki
 *   imleçtir: yana ve yukarı aşağı, Android'in kendi çift okları. Compose'un kendi dört imlecinde yoktur.
 */
@DemoPage(
    DemoComponent.Platform,
    api = [
        "PantrixPlatform",
        "rememberPantrixPlatform",
        "systemReduceMotion",
        "systemIsInHighContrast",
        "systemDifferentiatesWithoutColor",
        "systemPantrixLocale",
        "systemUtcOffset",
        "PantrixPointerIcons"
    ]
)
internal object PlatformDemo

/**
 * Bu cihazın kuralları (`rememberPantrixPlatform()`): en küçük dokunma hedefi, odak halkasının kalınlığı ve yalnızca
 * klavyede görünüp görünmediği, halkanın öğesinin ne kadar dışına taştığı. Yüksek karşıtlıklı metni aç: halka 3dp
 * olur. Temanın söylediği kurallar (`PantrixTheme.platform`) başka olabilir: bir bölümün teması kendi kurallarını
 * verebilir.
 */
@DemoExample(DemoComponent.Platform, "Bu cihaz", uses = ["Lines"])
@Composable
internal fun PlatformThisDevice() {
    val device = rememberPantrixPlatform()
    Lines(
        "En küçük dokunma hedefi: ${device.minTouchTarget.value.toInt()}dp",
        "Odak halkası: ${device.focusRingWidth.written()}, yalnız klavyede: ${yesNo(device.showFocusRingOnlyForKeyboard)}",
        "Halkanın taştığı yer: ${device.focusRingReach.written()}",
        "Temanın dokunma hedefi: ${PantrixTheme.platform.minTouchTarget.value.toInt()}dp"
    )
}

/**
 * Android'in ayarları, okundukları anda: animasyonları kaldırmak (Erişilebilirlik'te "Animasyonları kaldır"), yüksek
 * karşıtlıklı metin, renk düzeltme, sistemin dili ve saatinin UTC'den farkı. Ayar değişince satırlar da değişir.
 */
@DemoExample(DemoComponent.Platform, "Sistem ayarları", uses = ["Lines"])
@Composable
internal fun PlatformSystemSettings() {
    val offset = systemUtcOffset(Clock.System.now())
    val hours = offset.inWholeMinutes / 60.0
    Lines(
        "Animasyonları kaldır: ${yesNo(systemReduceMotion())}",
        "Yüksek karşıtlıklı metin: ${yesNo(systemIsInHighContrast())}",
        "Renk düzeltme: ${yesNo(systemDifferentiatesWithoutColor())}",
        "Sistemin dili: ${systemPantrixLocale().languageTag}",
        "UTC'den fark: ${if (hours >= 0) "+" else ""}${if (hours % 1.0 == 0.0) hours.toInt() else hours} saat"
    )
}

/**
 * Bir bölümün kendi kuralları: içteki temaya bir `PantrixPlatform` verildi. "Olağan" Android'in kurallarıdır,
 * `PantrixPlatform.of()`: 48dp ve 2dp'lik halka. "Yüksek karşıtlık" halkayı 3dp yapar,
 * `PantrixPlatform.of(highContrast = true)`. "Büyük hedefler" bir kiosk ya da eldivenle kullanılan bir uygulama
 * içindir: `PantrixPlatform(minTouchTarget = 56.dp)`. Birini seç ve metin alanıyla düğmenin yüksekliğine bak.
 */
@DemoExample(DemoComponent.Platform, "Bir bölümün kuralları", uses = ["RULES", "RuleSet"])
@Composable
internal fun PlatformOtherRules() {
    var rules by remember { mutableStateOf(RuleSet.Large) }
    Column(
        modifier = Modifier.widthIn(max = 400.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixSegmentButton(options = RULES, selected = rules, onSelect = { rules = it }, tagKey = "platform")
        val platform = when (rules) {
            RuleSet.Usual -> PantrixPlatform.of()
            RuleSet.HighContrast -> PantrixPlatform.of(highContrast = true)
            RuleSet.Large -> PantrixPlatform(minTouchTarget = 56.dp)
        }
        PantrixTheme(platform = platform) {
            PantrixText(
                text = "Dokunma hedefi: ${PantrixTheme.platform.minTouchTarget.value.toInt()}dp · " +
                    "odak halkası: ${PantrixTheme.platform.focusRingWidth.written()}",
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
            PantrixTextField(
                state = rememberTextFieldState(),
                modifier = Modifier.fillMaxWidth(),
                label = "Ad",
                tagKey = "platform_name"
            )
            PantrixSwitchButton(checked = true, onCheckedChange = {}, label = "Bildirimler", tagKey = "platform_notify")
            PantrixButton(text = "Kaydet", onClick = {}, tagKey = "platform_save")
        }
    }
}

/**
 * Bir paneli kenarından sürükleyerek genişletmek, alt kenarından sürükleyerek uzatmak. Tutamacın üstünde işaretçi,
 * sürükleyince neyin değişeceğini söyleyen imleçtir: `pointerHoverIcon(PantrixPointerIcons.ResizeHorizontal)` ve
 * `ResizeVertical`. İmleç bir fareyle ya da bir dokunmatik yüzeyle görünür; üstünde gezinen bir kalem onu
 * `stylusHoverIcon`'dan alır, parmağın altında imleç yoktur, tutamaç yine sürüklenir. Gerçek bir tutamaç klavyeye ve ekran okuyucuya da açık olmalıdır:
 * `PantrixListDetailScaffold(resizable = true)`'nun tutamacı öyledir.
 */
@DemoExample(
    DemoComponent.Platform,
    "Yeniden boyutlandırma imleci",
    uses = ["ResizeGrip", "PANEL_LEAST", "PANEL_MOST", "GRIP", "MARK_LONG", "MARK_THICK"]
)
@Composable
internal fun PlatformResizePointer() {
    var size by remember { mutableStateOf(DpSize(240.dp, 120.dp)) }
    // Sağdan okunan bir dilde panelin sonu sol kenarıdır; panel sola doğru büyür.
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    PantrixSurface(modifier = Modifier.size(size), border = PantrixTheme.colors.border) {
        PantrixText(
            text = "${size.width.value.roundToInt()} × ${size.height.value.roundToInt()} dp",
            modifier = Modifier.align(Alignment.Center),
            style = PantrixTheme.typography.footnote
        )
        ResizeGrip(
            orientation = Orientation.Horizontal,
            modifier = Modifier.align(Alignment.CenterEnd).width(GRIP).fillMaxHeight()
        ) { by ->
            val wider = size.width + if (rtl) -by else by
            size = size.copy(width = wider.coerceIn(PANEL_LEAST.width, PANEL_MOST.width))
        }
        ResizeGrip(
            orientation = Orientation.Vertical,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(GRIP)
        ) { by ->
            size = size.copy(height = (size.height + by).coerceIn(PANEL_LEAST.height, PANEL_MOST.height))
        }
    }
}

/**
 * Bir kenar boyunca ince bir şerit: üstünde boyutlandırma imleci, ortasında kısa bir çizgi. Sürüklenince ne kadar
 * gittiğini [onDrag]'e söyler.
 */
@Composable
private fun ResizeGrip(
    orientation: Orientation,
    modifier: Modifier,
    onDrag: (by: Dp) -> Unit
) {
    val density = LocalDensity.current
    val drag by rememberUpdatedState(onDrag)
    val across = orientation == Orientation.Horizontal
    val color = PantrixTheme.colors.textSecondary
    Box(
        modifier = modifier
            .pointerHoverIcon(if (across) PantrixPointerIcons.ResizeHorizontal else PantrixPointerIcons.ResizeVertical)
            .draggable(state = rememberDraggableState { drag(with(density) { it.toDp() }) }, orientation = orientation)
            .drawBehind {
                val long = MARK_LONG.toPx()
                val thick = MARK_THICK.toPx()
                val mark = if (across) Size(thick, long) else Size(long, thick)
                drawRoundRect(
                    color = color,
                    topLeft = Offset((size.width - mark.width) / 2, (size.height - mark.height) / 2),
                    size = mark,
                    cornerRadius = CornerRadius(thick / 2)
                )
            }
    )
}

/** Panelin en küçük ve en büyük boyu: en büyüğü bir telefonun genişliğine sığar. */
private val PANEL_LEAST = DpSize(160.dp, 80.dp)
private val PANEL_MOST = DpSize(320.dp, 200.dp)

/** Tutamacın şeridi ne kadar kalın: imlecin değiştiği yer. */
private val GRIP = 12.dp

/** Şeridin ortasındaki çizginin boyu ve kalınlığı. */
private val MARK_LONG = 24.dp
private val MARK_THICK = 4.dp

/** Alt alta küçük satırlar. */
@Composable
private fun Lines(vararg lines: String) {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        lines.forEach { line -> PantrixText(text = line, style = PantrixTheme.typography.footnote) }
    }
}

/** Bir ölçü, en çok bir ondalıkla: `2dp`, `2.5dp`. */
private fun Dp.written(): String {
    val tenths = (value * 10).roundToInt()
    return if (tenths % 10 == 0) "${tenths / 10}dp" else "${tenths / 10}.${tenths % 10}dp"
}

/** "evet" ya da "hayır". */
private fun yesNo(value: Boolean): String = if (value) "evet" else "hayır"

/** Bir bölüme verilebilecek kurallar. */
private enum class RuleSet { Usual, HighContrast, Large }

/** Kural seçicisinin üç seçeneği. */
private val RULES = listOf(
    SegmentOption(RuleSet.Usual, "Olağan", tagKey = "usual"),
    SegmentOption(RuleSet.HighContrast, "Yüksek karşıtlık", tagKey = "high_contrast"),
    SegmentOption(RuleSet.Large, "Büyük hedefler", tagKey = "large")
)
