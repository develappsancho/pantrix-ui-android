package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.statusbar.PantrixStatusBar
import com.pantrixui.android.components.container.statusbar.StatusBarColors
import com.pantrixui.android.components.container.statusbar.StatusBarStyle
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.tag.TagTone
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir ekranın ya da bir bölmenin altında, işlerin nasıl durduğunu söyleyen kısa bar: başında bir belgenin
 * geçerliliği ve boyutu, sonunda imlecin satırı ve sütunu, metnin kodlaması. Düğmeleri barın boyunda kalır ve
 * barın dışından da basılır.
 *
 * - **Öğeler.** `start` ve `end` bir `StatusBarScope`'un öğeleriyle yazılır: `text` sözcükler, `button` bir düğme,
 *   `item` uygulamanın kendi öğesi, menüdeki sözcüğüyle.
 * - **Basış.** Bar 32dp, düğmeleri 24dp yüksekliğindedir. 48dp'lik dokunma hedefinden küçük bir düğme, çizdiğinin
 *   dışından, barın altından ve üstünden, yanlarındaki boşluğun yarısından da basılır. Bu yüzden barın üstündekinin
 *   birkaç dp'si düğmenindir.
 * - **Sığmayan.** En düşük `priority`'den başlayarak sondaki "…" düğmesinin menüsüne düşer, eşitlerden sondaki önce;
 *   menüde bir düğme basılan, sözcükler okunan bir satırdır.
 * - **Ekran okuyucu.** Bar tek bir gruptur, adı `contentDescription` ya da temanın "Durum" sözü. `live` verilen
 *   sözcükler her değiştiğinde söylenir; imlecin konumu gibi her tuşta değişene verilmez. Seçili bir düğme seçili
 *   olarak okunur.
 * - **Tanılama.** Tanılama, düğmenin basıldığı alanı ölçer; yanındakilerin hedefinden az yer bıraktığı bir düğmeyi
 *   `SmallTouchTarget` olarak bildirir.
 * - **Otomasyon.** `tagKey` ile bar `StatusBar_<tagKey>`, öğeleri barda da menüde de `Item_<key>`, "…" düğmesi
 *   `More_items` olur.
 * - **Stil ve renk.** `StatusBarStyle` yüksekliği, uçlardaki ve öğeler arasındaki yeri, `StatusBarColors` dolguyu,
 *   üstteki çizgiyi, sözcükleri ve seçili düğmenin rengini verir.
 */
@DemoPage(
    DemoComponent.StatusBar,
    api = ["PantrixStatusBar", "StatusBarScope", "StatusBarStyle", "StatusBarColors"]
)
internal object StatusBarDemo

/**
 * Bir belgenin durumu, seçilen genişlikte: geçerli olduğu bir etiketle, boyutu özetini açan bir düğmeyle; sonunda
 * imlecin yeri ve metnin düzeni. Daraldıkça önce metnin düzeni, sonra imlecin yeri "…" menüsüne düşer.
 */
@DemoExample(DemoComponent.StatusBar, "Bir belgenin durumu")
@Composable
internal fun StatusBarDocument() {
    var width by rememberSaveable { mutableIntStateOf(640) }
    var summary by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSegmentButton(
            options = listOf(
                SegmentOption(value = 640, label = "640 dp", tagKey = "640"),
                SegmentOption(value = 320, label = "320 dp", tagKey = "320")
            ),
            selected = width,
            onSelect = { width = it },
            tagKey = "width"
        )
        PantrixText(
            text = if (summary) "Özet açık." else "Özet kapalı: boyuta bas.",
            color = PantrixTheme.colors.textSecondary,
            tagKey = "summary"
        )
        PantrixStatusBar(
            start = {
                item(key = "valid", label = "Geçerli", priority = 3) {
                    PantrixTag(text = "Geçerli", tone = TagTone.Success, tagKey = "valid")
                }
                button(
                    key = "size",
                    text = "41 satır · 742 B",
                    onClick = { summary = !summary },
                    selected = summary,
                    contentDescription = if (summary) "Özeti kapat, 742 B" else "Özeti göster, 742 B",
                    priority = 2
                )
            },
            end = {
                text(key = "caret", text = "Sat 12, Süt 4", priority = 1)
                text(key = "layout", text = "UTF-8 · LF · 2 boşluk")
            },
            modifier = Modifier.widthIn(max = width.dp).fillMaxWidth(),
            tagKey = "document"
        )
    }
}

/**
 * Okuyucunun beklediği bir durum: kaydedilirken "Kaydediliyor…", bitince "Kaydedildi". `live` verildiği için TalkBack
 * her değişikliği söyler. Barın adı burada "Düzenleyicinin durumu"dur.
 */
@DemoExample(DemoComponent.StatusBar, "Değişince söylenen bir durum")
@Composable
internal fun StatusBarLive() {
    var saving by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixButton(text = if (saving) "Bitir" else "Kaydet", onClick = { saving = !saving }, tagKey = "save")
        PantrixStatusBar(
            start = { text(key = "saved", text = if (saving) "Kaydediliyor…" else "Kaydedildi", live = true) },
            contentDescription = "Düzenleyicinin durumu",
            tagKey = "editor"
        )
    }
}

/** Kendi stiliyle ve renkleriyle: daha alçak bir bar, uygulamanın dolgusu ve çizgisi, seçili düğmenin rengi. */
@DemoExample(DemoComponent.StatusBar, "Kendi stili ve renkleri")
@Composable
internal fun StatusBarOwnLook() {
    val colors = PantrixTheme.colors
    PantrixStatusBar(
        start = {
            button(key = "branch", text = "main", onClick = {}, selected = true)
            text(key = "changes", text = "3 değişiklik")
        },
        end = { text(key = "time", text = "14:32") },
        style = StatusBarStyle(height = 24.dp, gap = 12.dp),
        colors = StatusBarColors(
            container = colors.primary.container,
            line = colors.primary.color,
            content = colors.primary.onContainer,
            selected = colors.primary.onContainer
        ),
        tagKey = "own"
    )
}
