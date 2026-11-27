package com.pantrixui.android.demo.samples

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.scrollbar.pantrixScrollBar
import com.pantrixui.android.components.elements.scrollbar.pantrixVerticalScroll
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.a11y.PantrixModalLayer
import com.pantrixui.android.foundation.overlay.PantrixTransient
import com.pantrixui.android.foundation.overlay.pantrixTransientsRoot
import com.pantrixui.android.foundation.primitives.PantrixPressIndication
import com.pantrixui.android.foundation.primitives.pantrixPressIndication
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIfElse
import com.pantrixui.android.foundation.testing.pantrixAutomationRoot
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Kütüphanenin bileşenlerinin kurulduğu yapı taşları: kendi katmanını, kendi ipucunu ya da kendi kontrolünü yazan bir
 * uygulama da onları kullanır.
 *
 * - **Modal katman.** `PantrixModalLayer { … }` içindekinin, kapanana kadar tuşları ve basışları alan bir katman
 *   olduğunu söyler: altındaki odak halkaları gizlenir (`PantrixTheme.isUnderModal`).
 * - **Kendiliğinden çıkan.** `PantrixTransient(shown, onDismiss)` bir şeyin kimse açmadan çıktığını söyler, bir ipucu
 *   gibi: Escape onu, odak nerede olursa olsun kaldırır. Bir katman kendi içinde Escape'i `pantrixTransientsRoot()` ile
 *   duyar.
 * - **Otomasyon kökü.** `Modifier.pantrixAutomationRoot()` altındaki etiketleri Android'in otomasyonuna açar. Tema
 *   bunu uygulamanın penceresi için, Pantrix'in katmanları kendi pencereleri için yapar; kendi başına bir pencere olan
 *   kendi `Popup`'ın ya da `Dialog`'un kökü de bunu taşır.
 * - **Basış göstergesi.** `pantrixPressIndication()` basılınca içerik renginde hafif bir örtü çizer,
 *   `pantrixPressIndicationWithColor(color)` verilen renkte; ikisi de bir `PantrixPressIndication`'dır.
 * - **Koşullu değiştirici.** `thenIfElse(condition, ifTrue, ifFalse)` bir değiştirici zincirini koşula göre sürdürür.
 * - **Kaydırma çubuğu.** `Modifier.pantrixVerticalScroll(state)` bir sütunu Pantrix'in kaydırma çubuğuyla kaydırır,
 *   `Modifier.pantrixScrollBar(listState)` tembel bir listeye çubuğunu verir.
 */
@DemoPage(
    DemoComponent.BuildingBlocks,
    api = [
        "PantrixModalLayer",
        "PantrixTransient",
        "Modifier.pantrixTransientsRoot",
        "Modifier.pantrixAutomationRoot",
        "PantrixPressIndication",
        "pantrixPressIndication",
        "pantrixPressIndicationWithColor",
        "Modifier.thenIfElse",
        "Modifier.pantrixVerticalScroll",
        "Modifier.pantrixScrollBar"
    ]
)
internal object BuildingBlocksDemo

/**
 * Kendi katmanın: düğme pencerenin ortasında bir `Popup` açar. Popup'ın içi bir modal katmandır (`PantrixModalLayer`)
 * ve Escape'i kendi içinde duyar (`pantrixTransientsRoot()`). Katman açıkken altındaki sayfanın odak halkaları
 * görünmez: düğmenin altındaki satır sayfanın bir modalın altında olduğunu (`PantrixTheme.isUnderModal`) yazar.
 * Katmanın kendi içi onun altında değildir.
 *
 * Android'de popup kendi başına bir penceredir: temanın etiketleri otomasyona açan işareti oraya ulaşmaz. Katmanın kökü
 * bunu kendisi söyler (`pantrixAutomationRoot()`): "Kapat" düğmesini bir Maestro akışı `Button_close_layer` diye
 * bulur.
 */
@DemoExample(DemoComponent.BuildingBlocks, "Kendi katmanın")
@Composable
internal fun BuildingBlocksOwnLayer() {
    var open by remember { mutableStateOf(false) }
    PantrixButton(text = "Katmanı aç", onClick = { open = true }, variant = ButtonVariant.Outline, tagKey = "open_layer")
    PantrixText(
        text = "Sayfa bir modalın altında mı: ${if (PantrixTheme.isUnderModal) "evet" else "hayır"}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
    if (open) {
        Popup(
            alignment = Alignment.Center,
            onDismissRequest = { open = false },
            properties = PopupProperties(focusable = true)
        ) {
            PantrixModalLayer {
                PantrixSurface(
                    modifier = Modifier.pantrixTransientsRoot().pantrixAutomationRoot(),
                    elevation = PantrixTheme.elevation.xl
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 280.dp).padding(PantrixTheme.spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
                    ) {
                        PantrixText(text = "Uygulamanın kendi katmanı", style = PantrixTheme.typography.title)
                        PantrixText(text = "Geri hareketi, Escape ya da dışarı basmak katmanı kapatır.")
                        PantrixButton(text = "Kapat", onClick = { open = false }, tagKey = "close_layer")
                    }
                }
            }
        }
    }
}

/**
 * Kendiliğinden çıkan bir ipucu. "İpucunu göster" bir ipucu çıkarır ve `PantrixTransient` onun çıktığını pencereye
 * söyler: bağlı bir klavyede Escape'e bas, odak nerede olursa olsun ipucu kalkar ve tuş başka bir şeye gitmez.
 */
@DemoExample(DemoComponent.BuildingBlocks, "Kendiliğinden çıkan bir ipucu")
@Composable
internal fun BuildingBlocksTransient() {
    var shown by remember { mutableStateOf(false) }
    PantrixTransient(shown = shown, onDismiss = { shown = false })
    PantrixButton(
        text = if (shown) "İpucunu gizle" else "İpucunu göster",
        onClick = { shown = !shown },
        variant = ButtonVariant.Outline,
        tagKey = "show_hint"
    )
    if (shown) {
        PantrixSurface(color = PantrixTheme.colors.info.container) {
            PantrixText(
                text = "Escape'e bas: ipucu kalkar.",
                modifier = Modifier.padding(PantrixTheme.spacing.sm),
                color = PantrixTheme.colors.info.onContainer
            )
        }
    }
}

/**
 * Basış göstergeleri ve koşullu bir kenar. Üç kare üç göstergeyle basılır: içerik renginde
 * (`pantrixPressIndication()`), markanın renginde (`pantrixPressIndicationWithColor`) ve elle kurulmuş bir
 * `PantrixPressIndication` ile, kırmızı ve daha koyu. Bir kareye bas: seçilir ve kenarı `thenIfElse` ile kalınlaşır.
 */
@DemoExample(DemoComponent.BuildingBlocks, "Basış göstergeleri ve koşullu bir değiştirici")
@Composable
internal fun BuildingBlocksPressAndModifier() {
    var selected by remember { mutableIntStateOf(0) }
    val colors = PantrixTheme.colors
    val shape = PantrixTheme.shapes.md
    val indications = listOf(
        pantrixPressIndication(),
        pantrixPressIndicationWithColor(PantrixTheme.colors.primary.color),
        PantrixPressIndication(pressColor = PantrixTheme.colors.danger.color, pressAlpha = 0.3f)
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        indications.forEachIndexed { index, indication ->
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .thenIfElse(
                        condition = index == selected,
                        ifTrue = { border(2.dp, colors.primary.color, shape) },
                        ifFalse = { border(1.dp, colors.border, shape) }
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = indication
                    ) { selected = index },
                contentAlignment = Alignment.Center
            ) {
                PantrixText(text = "${index + 1}", style = PantrixTheme.typography.title)
            }
        }
    }
}

/**
 * Penceresinden uzun bir sütun: bir sayfanın metni, bir ayarlar ekranı. `Modifier.pantrixVerticalScroll(state)`
 * `verticalScroll` gibi kaydırır ve yanına Pantrix'in kaydırma çubuğunu koyar: kendi belge görünümlerinin çizdiği
 * çubuk. Tutamağı ekrandaki payın uzunluğundadır ve o payın yerinde durur.
 *
 * Çubuk içerik kayarken görünür, sonra solar: içeriği parmak kaydırır. Bağlı bir fare üstüne gelince koyulaşır ve onu
 * sürükler. İçeriğin üstüne çizilir: içerik genişliğini korur.
 */
@DemoExample(DemoComponent.BuildingBlocks, "Kaydırma çubuğu olan bir sütun")
@Composable
internal fun BuildingBlocksScrollColumn() {
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .border(1.dp, PantrixTheme.colors.border, PantrixTheme.shapes.md)
            .pantrixVerticalScroll(scroll)
            .padding(PantrixTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        repeat(times = 24) { index ->
            PantrixText(text = "Paragraf ${index + 1}: kaydırma çubuğu bu sütunun penceresinin kenarında durur.")
        }
    }
}

/**
 * Tembel bir liste kendi durumuyla kendisi kayar; çubuğunu kendi değiştiricisinde alır:
 * `Modifier.pantrixScrollBar(listState)`. Liste ekrandaki satırları ve kaç satır olduğunu bilir, ötekilerin boyunu
 * bilmez: tutamak onları gördükleri kadar uzun sayar.
 */
@DemoExample(DemoComponent.BuildingBlocks, "Kaydırma çubuğu olan bir liste")
@Composable
internal fun BuildingBlocksScrollList() {
    val list = rememberLazyListState()
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .border(1.dp, PantrixTheme.colors.border, PantrixTheme.shapes.md)
            .pantrixScrollBar(list),
        state = list,
        contentPadding = PaddingValues(PantrixTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        items(count = 200) { index -> PantrixText(text = "Sipariş ${index + 1}") }
    }
}
