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
import com.pantrixui.android.components.container.toolbar.PantrixToolbar
import com.pantrixui.android.components.container.toolbar.ToolbarColors
import com.pantrixui.android.components.container.toolbar.ToolbarItem
import com.pantrixui.android.components.container.toolbar.ToolbarMenuItem
import com.pantrixui.android.components.container.toolbar.ToolbarStyle
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir ekranın ya da bir bölümünün yapabildikleri bir satırda: sözcüklü düğmeler, simge düğmeleri, menü açan düğmeler
 * ve gruplarının arasında çizgiler. Sığmayan, sonundaki "…" düğmesinin menüsüne düşer.
 *
 * - **Öğeler.** `ToolbarItem.Button` sözcüklü bir düğmedir, önünde bir simgesi ve bir `ButtonVariant`'ı olabilir;
 *   `ToolbarItem.IconButton` yalnızca simgedir; `ToolbarItem.Menu` bir seçimin menüsünü açar; `ToolbarItem.Divider`
 *   iki grubun arasındaki çizgidir.
 * - **Sığmayan.** Öğeler en düşük `priority`'den başlayarak, eşitlerden sondaki önce, birer birer yer açar: simgesi
 *   olan sözcüklü düğme simgesine iner, sözcükleri ipucu ve TalkBack'teki adı olur; yine sığmazsa menüye düşer, bir
 *   sonraki ancak ondan sonra bir şey bırakır. Önceliği yüksek düğme, düşük olanın bırakacak yeri oldukça sözcüklerini
 *   korur.
 * - **Menü.** "…" menüsünde düşenler verildikleri sırayla, altlarında `menuItems`, menünün her zaman tuttuğu satırlar.
 *   Bir `ToolbarItem.Menu` orada tek satırdır; satırlarını menünün yerinde, geri dönen bir satırın altında açar.
 *   Düşen olmazsa ve menünün kendi satırı yoksa "…" düğmesi de yoktur.
 * - **Başı ve sonu.** `start` barın başında, `end` sonunda, "…" düğmesi en sonda. Bir çizgi yalnızca iki yanında bir
 *   şey varken çizilir.
 * - **Klavye.** Takılı bir klavyede bar tek bir Tab durağıdır: oklar düğmeler arasında gezer, Home ve End uçlara
 *   gider; sağdan sola düzende oklar tersine.
 * - **TalkBack.** Bar, `contentDescription` adıyla tek bir gruptur.
 * - **Otomasyon.** `tagKey` ile bar `Toolbar_<tagKey>`, öğeleri barda da menüde de `Action_<key>`, "…" düğmesi
 *   `More_actions` olur.
 * - **Stil ve renk.** `ToolbarStyle` öğeler arasını ve çizginin boyunu, `ToolbarColors` çizginin rengini verir;
 *   `buttonSize` düğmelerin boyudur.
 */
@DemoPage(
    DemoComponent.Toolbar,
    api = ["PantrixToolbar", "ToolbarItem", "ToolbarMenuItem", "ToolbarStyle", "ToolbarColors"]
)
internal object ToolbarDemo

/**
 * Bir belgenin eylemleri, seçilen genişlikte: geniş barda hepsi sözcükleriyle; daraldıkça en düşük öncelikli düğme
 * önce simgesine iner, sonra "…" menüsüne düşer, ardından bir sonraki. Kopyala düğmesi en yüksek öncelikte, en son
 * düşer. Bir telefonda 640dp sayfanın genişliğidir.
 */
@DemoExample(DemoComponent.Toolbar, "Bir belgenin eylemleri")
@Composable
internal fun ToolbarDocument() {
    var width by rememberSaveable { mutableIntStateOf(640) }
    var pressed by rememberSaveable { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSegmentButton(
            options = listOf(
                SegmentOption(value = 640, label = "640 dp", tagKey = "640"),
                SegmentOption(value = 360, label = "360 dp", tagKey = "360"),
                SegmentOption(value = 200, label = "200 dp", tagKey = "200")
            ),
            selected = width,
            onSelect = { width = it },
            tagKey = "width"
        )
        PantrixToolbar(
            start = listOf(
                ToolbarItem.Button(
                    key = "format",
                    label = "Biçimle",
                    onClick = { pressed = "Biçimle" },
                    variant = ButtonVariant.Solid,
                    priority = 3
                ),
                ToolbarItem.Button(
                    key = "minify",
                    label = "Küçült",
                    onClick = { pressed = "Küçült" },
                    icon = PantrixIcons.Minus
                ),
                ToolbarItem.Divider(key = "made"),
                ToolbarItem.Button(
                    key = "convert",
                    label = "Dönüştür",
                    onClick = { pressed = "Dönüştür" },
                    icon = PantrixIcons.Code
                ),
                ToolbarItem.Button(
                    key = "history",
                    label = "Geçmiş",
                    onClick = { pressed = "Geçmiş" },
                    icon = PantrixIcons.History,
                    priority = 1
                )
            ),
            end = listOf(
                ToolbarItem.IconButton(
                    key = "copy",
                    icon = PantrixIcons.Copy,
                    label = "Kopyala",
                    onClick = { pressed = "Kopyala" },
                    priority = 5
                )
            ),
            modifier = Modifier.widthIn(max = width.dp).fillMaxWidth(),
            contentDescription = "Belge",
            tagKey = "document"
        )
        PantrixText(
            text = if (pressed.isEmpty()) "Henüz bir eyleme basılmadı." else "Son basılan: $pressed",
            color = PantrixTheme.colors.textSecondary,
            tagKey = "pressed"
        )
    }
}

/**
 * Bir seçimin menüsü: belgenin biçimi, seçili olan işaretli. Menünün kendi satırları, belgeyi paylaşmak ve kapatmak,
 * her genişlikte "…" düğmesinin arkasındadır; dar barda biçimin düğmesi de oraya düşer ve satırlarını menünün
 * yerinde açar.
 *
 * Biçimin düğmesi yalnızca seçili biçimi yazar, "JSON"; TalkBack onu `contentDescription` ile "Belgenin biçimi" diye
 * okur. "Doğrula" da öyle: barda da "…" menüsünde de "Belgeyi doğrula".
 */
@DemoExample(DemoComponent.Toolbar, "Bir seçimin menüsü ve menünün kendi satırları")
@Composable
internal fun ToolbarMenus() {
    var format by rememberSaveable { mutableStateOf("json") }
    var narrow by rememberSaveable { mutableStateOf(false) }
    var said by rememberSaveable { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSegmentButton(
            options = listOf(
                SegmentOption(value = false, label = "Geniş", tagKey = "wide"),
                SegmentOption(value = true, label = "Dar", tagKey = "narrow")
            ),
            selected = narrow,
            onSelect = { narrow = it },
            tagKey = "room"
        )
        PantrixToolbar(
            start = listOf(
                ToolbarItem.Menu(
                    key = "format",
                    label = FORMATS.getValue(format),
                    items = FORMATS.map { (key, name) ->
                        ToolbarMenuItem(key = key, label = name, onClick = { format = key }, selected = key == format)
                    },
                    priority = 2,
                    contentDescription = "Belgenin biçimi"
                ),
                ToolbarItem.Divider(key = "line"),
                ToolbarItem.Button(
                    key = "validate",
                    label = "Doğrula",
                    onClick = { said = "Doğrulandı" },
                    contentDescription = "Belgeyi doğrula"
                )
            ),
            menuItems = listOf(
                ToolbarMenuItem(
                    key = "share",
                    label = "Paylaş",
                    onClick = { said = "Paylaşıldı" },
                    icon = PantrixIcons.Share
                ),
                ToolbarMenuItem(
                    key = "close",
                    label = "Belgeyi kapat",
                    onClick = { said = "Kapatıldı" },
                    icon = PantrixIcons.Delete,
                    destructive = true
                )
            ),
            modifier = Modifier.widthIn(max = if (narrow) 120.dp else 480.dp),
            tagKey = "editor"
        )
        PantrixText(
            text = "Biçim: ${FORMATS.getValue(format)}" + if (said.isEmpty()) "" else " · $said",
            color = PantrixTheme.colors.textSecondary,
            tagKey = "format"
        )
    }
}

/**
 * Belgenin görünümleri: her biri bir düğme, gösterilen `selected`. Seçili düğme varyantı ne olursa olsun Soft'un açık
 * dolgusuyla çizilir ve TalkBack'e bir sekme gibi seçili olduğu söylenir; dar barda "…" menüsünde işaretli bir
 * satırdır. Seçili olmayan bir düğme ötekiler gibi okunur.
 */
@DemoExample(DemoComponent.Toolbar, "Gösterilen görünümün düğmesi")
@Composable
internal fun ToolbarViews() {
    var view by rememberSaveable { mutableStateOf("tree") }
    PantrixToolbar(
        start = VIEWS.map { (key, name) ->
            ToolbarItem.Button(key = key, label = name, onClick = { view = key }, selected = key == view)
        },
        tagKey = "views"
    )
}

/** Kendi stiliyle: küçük düğmeler, aralarında daha az yer, daha kısa ve uygulamanın renginde bir çizgi. */
@DemoExample(DemoComponent.Toolbar, "Kendi stili ve rengi")
@Composable
internal fun ToolbarOwnLook() {
    PantrixToolbar(
        start = listOf(
            ToolbarItem.IconButton(key = "undo", icon = PantrixIcons.ArrowBack, label = "Geri al", onClick = {}),
            ToolbarItem.IconButton(key = "redo", icon = PantrixIcons.ArrowForward, label = "Yinele", onClick = {}),
            ToolbarItem.Divider(key = "line"),
            ToolbarItem.Button(key = "settings", label = "Ayarlar", onClick = {}, icon = PantrixIcons.Settings)
        ),
        buttonSize = ButtonSize.Small,
        style = ToolbarStyle(gap = 2.dp, dividerHeight = 16.dp),
        colors = ToolbarColors(divider = PantrixTheme.colors.primary.color),
        tagKey = "own"
    )
}

/** Belgenin görünümleri, otomasyon anahtarlarıyla. */
private val VIEWS = linkedMapOf("tree" to "Ağaç", "table" to "Tablo", "raw" to "Ham metin")

/** Belgenin okunabildiği biçimler, otomasyon anahtarlarıyla. */
private val FORMATS = linkedMapOf("json" to "JSON", "yaml" to "YAML", "toml" to "TOML")
