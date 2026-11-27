package com.pantrixui.android.demo.page

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.a11y.scrollPadding
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Yana kayan bir çerçeve: içeriği yerine sığmadığında altında bir kaydırma çubuğu çizer.
 *
 * Bir tablete takılan bir fareyle yana kaymanın tek yolu Shift ile tekerlektir ve bir şeyin yana kaydığını söyleyen
 * hiçbir şey yoktur. Çubuk ikisini de çözer: içeriğin ne kadarının göründüğünü ve nerede olunduğunu gösterir,
 * fareyle ya da parmakla sürüklenince içeriği kaydırır. İçerik sığdığında çubuk yoktur ve yer de tutmaz.
 *
 * Kod blokları, örnek kartının pencere seçicisi, sabit bir pencerenin genişliğinde çizilen örnekler ve kendi geniş
 * çerçevesini kuran örnekler bunu kullanır.
 *
 * Çerçeve iki yanında bir odak halkasının yeri kadar taşar ve içeriğine o kadar boşluk verir: içerik çevresindeki
 * yazıyla aynı hizada başlar, ama kayan alanın kenarı ondan bir halka uzaktadır. Kütüphanenin halkası öğenin dışına
 * çizilir; kayan bir alan kenarında çizileni keser ve içeriğin en başındaki ya da en sonundaki öğenin ötesinde
 * kaydırılacak yer yoktur. O yer burada verilir, ve içerik onu bıraktığını söyler (`Modifier.scrollPadding`): odağı
 * alan öğe o yerin içine getirilir, baştaki öğeye dönülünce de çerçeve en başına kadar geri kayar.
 *
 * @param state kaydırmanın durumu; çağıran onu okuyacaksa ya da kaydıracaksa verir.
 * @param tagKey çubuğun test anahtarı: çubuk, kütüphanenin bileşenleri gibi, `ScrollBar_<tagKey>` etiketini taşır
 *   (anahtar küçük harfe çevrilir ve ilk 32 harfi kalır). Verilmezse etiketi yoktur.
 */
@Composable
internal fun HorizontalScrollFrame(
    modifier: Modifier = Modifier,
    state: ScrollState = rememberScrollState(),
    tagKey: String? = null,
    content: @Composable () -> Unit
) {
    // Bir halkanın öğeden taştığı kadar: halka ve öğeyle arasındaki boşluk.
    val ring = PaddingValues(horizontal = PantrixTheme.platform.focusRingReach)
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .widerBy(PantrixTheme.platform.focusRingReach)
                .horizontalScroll(state)
                // İçerik iki ucunda bir halkanın yerini bıraktığını söyler: odağı alan öğe o yerin içine getirilir.
                // Baştaki öğeye klavyeyle dönülünce çerçeve en başına kadar geri kayar; halkayı gösterip bir halka
                // içeride kalmaz.
                .scrollPadding(ring)
                .padding(ring)
        ) {
            content()
        }
        // İlk ölçümden önce en uzak yer bilinmez ve sonsuz görünür: o karede çubuk çizilmez.
        if (state.maxValue in 1 until Int.MAX_VALUE) ScrollBar(state = state, tagKey = tagKey)
    }
}

/**
 * Çubuğun kendisi: çerçevenin eninde ince bir yol ve üstünde, içeriğin görünen payı kadar bir tutamak. Yolun neresinden
 * tutulursa tutulsun sürüklemek içeriği aynı oranda kaydırır: tutamak yolun bir ucundan ötekine giderken içerik de
 * başından sonuna gider. Sağdan sola düzende tutamak sağdan başlar.
 *
 * Ekran okuyucuya bir şey söylemez: kaydırma, içeriğin kendi kaydırma eylemleriyle ona zaten açıktır.
 */
@Composable
private fun ScrollBar(
    state: ScrollState,
    tagKey: String?
) {
    val colors = PantrixTheme.colors
    // Anahtarsız bir çubuk etiket taşımaz: kütüphane anahtarsız bir bileşene çağrıldığı yerden bir etiket üretir.
    val tag = if (tagKey == null) null else rememberPantrixTestTag("ScrollBar", tagKey)
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    var track by remember { mutableIntStateOf(0) }
    // İçeriğin görünen payı: tutamak yolun bu kadarıdır.
    val shown = state.viewportSize.toFloat() / (state.viewportSize + state.maxValue)
    val dragged = rememberDraggableState { moved ->
        val travel = track * (1f - shown)
        if (travel > 0f) state.dispatchRawDelta(moved * state.maxValue / travel)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = PantrixTheme.spacing.xs)
            .height(TOUCH_HEIGHT)
            .pantrixTestTag(tag)
            .onSizeChanged { track = it.width }
            .draggable(state = dragged, orientation = Orientation.Horizontal, reverseDirection = rightToLeft)
            .clearAndSetSemantics {}
            .drawBehind {
                val thickness = THICKNESS.toPx()
                val top = (size.height - thickness) / 2
                val round = CornerRadius(thickness / 2)
                drawRoundRect(colors.border, Offset(0f, top), Size(size.width, thickness), round)
                val thumb = size.width * shown
                val gone = state.value.toFloat() / state.maxValue
                val start = (size.width - thumb) * gone
                val left = if (rightToLeft) size.width - thumb - start else start
                drawRoundRect(colors.textSecondary, Offset(left, top), Size(thumb, thickness), round)
            }
    )
}

/**
 * İki yanında [room] kadar taşar: yerinden o kadar geniş ölçülür ve o kadar geriden başlar. Yerini tutan genişlik
 * değişmez; altındaki ve üstündeki hiçbir şey kaymaz.
 */
private fun Modifier.widerBy(room: Dp): Modifier = layout { measurable, constraints ->
    val more = room.roundToPx()
    val widest = if (constraints.hasBoundedWidth) constraints.maxWidth + more * 2 else constraints.maxWidth
    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = widest))
    layout(placeable.width - more * 2, placeable.height) { placeable.place(-more, 0) }
}

/** Çubuğun tutulduğu yükseklik: çizilen yoldan geniştir, parmakla ve fareyle tutturmak kolay olsun diye. */
private val TOUCH_HEIGHT = 16.dp
private val THICKNESS = 6.dp
