package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeMarkAction
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.diffview.DiffChange
import com.pantrixui.android.components.data.diffview.DiffKind
import com.pantrixui.android.components.data.diffview.DiffLayout
import com.pantrixui.android.components.data.diffview.DiffLine
import com.pantrixui.android.components.data.diffview.DiffViewColors
import com.pantrixui.android.components.data.diffview.DiffViewStyle
import com.pantrixui.android.components.data.diffview.PantrixDiffView
import com.pantrixui.android.components.data.diffview.diffLines
import com.pantrixui.android.components.data.diffview.rememberDiffViewState
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.JsonHighlighter
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.launch

/**
 * İki metnin satır satır karşılaştırması: ikincinin birinciden çıkardığı, eklediği ve başka yazdığı satırlar, geniş
 * görünümde yan yana, dar görünümde tek sütunda. İki sütun birlikte kayar. Bir dosyanın iki sürümü, bir ayarın
 * değişikliği, bir yanıtın önceki hâliyle farkı böyle okunur.
 *
 * - **Satırlar.** Çıkan satır danger rolünün yumuşak dolgusunda, önünde −; eklenen success rolününkinde, önünde +.
 *   Başka yazılan satır karşısındaki satırın hizasında durur; değişen sözcükleri aynı rolün daha koyu dolgusundadır.
 *   Bir metnin tek başına sahip olduğu satırın karşısı ince çizgilerle taranır.
 * - **Düzen.** `layout` görünümün kendi genişliğine göre, pencerenin eşikleriyle, Medium'dan genişte yan yana, daha
 *   darda tek sütun dizer (`DiffLayout.Adaptive`); `SideBySide` ve `Unified` her zaman öyle dizer. Tek sütunda bir
 *   değişikliğin önce çıkan satırları, altında eklenenleri durur.
 * - **Katlanan satırlar.** Her değişikliğin önünde ve ardında `context` kadar, varsayılan üç, değişmeyen satır kalır;
 *   gerisi kaç satır olduğunu söyleyen tek bir satıra katlanır, ona basmak açar. `context = null` hiçbir şeyi katlamaz.
 * - **Numaralar ve renkler.** Her satır kendi metnindeki numarasını taşır, tek sütunda iki numarayı birden.
 *   `highlighter` değişmeyen satırları bir kod düzenleyicisinin renkleriyle boyar; değişen satırlar dolgularının
 *   üstünde okunan tek renkle yazılır.
 * - **Uzun satırlar.** Sütununa sığmayan satır kendi altında sürer ve sıra uzun tarafın boyunu alır.
 *   `softWrap = false` iki sütunu yana birlikte kaydırır.
 * - **Değişiklikler.** `rememberDiffViewState` görünümün durumudur: `changes` değişiklikleri, her biri için iki metnin
 *   satırlarıyla verir; `scrollToChange(i)` bir değişikliği en kısa yoldan ekrana getirir ve başında birincil renkte bir
 *   çubukla gösterir (`shownChange`). Odak görünümdeyken Alt ve aşağı ok sonraki, Alt ve yukarı ok önceki değişikliğe
 *   gider; ekran okuyucuya hangisi olduğu söylenir.
 * - **Başlıklar.** `beforeTitle` ve `afterTitle` iki metnin adlarını sütunlarının üstüne yazar; satırın sonunda kaç
 *   satırın eklendiği ve çıktığı durur.
 * - **Hesap.** Fark `diffLines` ile, Myers'ın en kısa düzenlemesiyle bulunur: birkaç bin satırlık metinler hemen,
 *   daha uzunları ana iş parçacığının dışında. Uygulama kendi farkını, örneğin bir belgenin anlamının karşılaştırmasını,
 *   `DiffLine` listesi olarak verir. `ignoreWhitespace` yalnızca boşlukları değişen satırları aynı sayar.
 * - **İşaretler.** Bir satırın iki tarafı da kendi işaretini taşır, `DiffLine.beforeMark` ve `afterMark`: bir
 *   incelemenin bulduğu sorun, okuyanın yönlendirildiği satır. İşaret bir kod bloğundaki gibi çizilir: tarafın başında
 *   bir çubuk, satırın altında mesajı, kaynağı ve eylemleri; değişmeyen satır işaretin bandında durur, çıkan ve
 *   eklenen satır kendi dolgusunu korur. İşaretli satır katlanmaz, bir değişiklik gibi `context` kadar satırla durur.
 *   Uygulama `diffLines`'ın verdiği satırları `copy` ile işaretler.
 * - **Seçme.** Satırların yazısı seçilir ve sistemin yoluyla kopyalanır; numaralar ve işaretler seçilmez.
 * - **Ekran okuyucu.** Değişen satırın yazısından sonra hangi tarafı olduğu ve numarası söylenir: "Çıkan, satır 4".
 *   Değişmeyen satır bir kez okunur. Başlıkların özeti temanın sözleriyle okunur.
 * - **Otomasyon.** `tagKey` ile görünüm `DiffView_<tagKey>`, bir satır `Row_<sıra>`, tek sütunda bir değişen satırın
 *   iki tarafı `Row_<sıra>_before` ve `Row_<sıra>_after`, katlanan satır `Fold_<sıra>`, başlıklar `Header_titles`,
 *   bir işaretin mesajı `Note_<sıra>_before` ya da `Note_<sıra>_after`, eylemleri `NoteAction_<sıra>_<taraf>_<n>`
 *   olur. Açılan katlanmış satır `expand`, tuşlarla gidilen değişiklik `change` olarak bildirilir.
 * - **Stil ve renk.** `DiffViewStyle` boşlukları, kenarı ve çubuğu, `DiffViewColors` dolguları, yazıları ve kod
 *   renklerini verir; verilmeyen temanınki kalır.
 */
@DemoPage(
    DemoComponent.DiffView,
    api = [
        "PantrixDiffView",
        "DiffLine",
        "DiffKind",
        "DiffChange",
        "diffLines",
        "DiffLayout",
        "DiffViewState",
        "rememberDiffViewState",
        "DiffViewStyle",
        "DiffViewColors"
    ]
)
internal object DiffViewDemo

/**
 * Bir ayar dosyasının iki sürümü, adlarıyla. `age` satırı başka yazılmış, `city` çıkmış, `team` eklenmiş; artık son
 * satır olmayan `active` bir virgül almış. Geri kalanı aynı. Değişmeyen satırlar demo'nun JSON boyayıcısıyla renklenir.
 * Görünüm genişse yan yana, darsa tek sütundur.
 */
@DemoExample(DemoComponent.DiffView, "Bir dosyanın iki sürümü")
@Composable
internal fun DiffViewTwoVersions() {
    PantrixDiffView(
        before = SAVED,
        after = EDITED,
        highlighter = JsonHighlighter,
        beforeTitle = "saved.json",
        afterTitle = "edited.json",
        tagKey = "versions"
    )
}

/**
 * Aynı iki sürüm tek sütunda: bir değişikliğin önce çıkan satırları, altında eklenenler; her satırda iki metnin
 * numarası birden.
 */
@DemoExample(DemoComponent.DiffView, "Tek sütun")
@Composable
internal fun DiffViewUnified() {
    PantrixDiffView(before = SAVED, after = EDITED, layout = DiffLayout.Unified, tagKey = "unified")
}

/**
 * Uzun bir metin, yüksekliği verilmiş bir yerde: altmış satırda üç değişiklik. Her değişikliğin önünde ve ardında üç
 * satır kalır, arada kalanlar "Değişmeyen satır" satırına katlanır; birine bas, açılır.
 *
 * Düğmeler durumun `changes` listesindendir: birine bas, görünüm o değişikliğe en kısa yoldan kayar ve onu başında
 * bir çubukla gösterir. Odak görünümdeyken Alt ve aşağı ok da sonrakine gider.
 */
@DemoExample(DemoComponent.DiffView, "Değişikliklere gitmek")
@Composable
internal fun DiffViewChanges() {
    val report = LocalExampleEvents.current
    val compare = rememberDiffViewState()
    val scope = rememberCoroutineScope()
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            compare.changes.forEachIndexed { at, change: DiffChange ->
                PantrixButton(
                    text = "Satır ${change.afterLines.first}",
                    onClick = {
                        scope.launch { compare.scrollToChange(at) }
                        report("Değişiklik ${at + 1}: +${change.added} −${change.removed}")
                    },
                    variant = if (compare.shownChange == at) ButtonVariant.Solid else ButtonVariant.Outline,
                    size = ButtonSize.Small,
                    tagKey = "change_$at"
                )
            }
        }
        PantrixDiffView(
            before = LOG_BEFORE,
            after = LOG_AFTER,
            modifier = Modifier.height(320.dp),
            state = compare,
            tagKey = "log"
        )
    }
}

/**
 * Uygulamanın kendi farkı: iki belgenin anlamını karşılaştıran bir uygulama, satırları `DiffLine` olarak verir.
 * Burada anahtarların sırası fark sayılmamış; yalnızca `total`'ın değeri değişmiş ve `note` eklenmiş.
 */
@DemoExample(DemoComponent.DiffView, "Uygulamanın kendi farkı")
@Composable
internal fun DiffViewOwnLines() {
    val lines = remember {
        listOf(
            DiffLine(DiffKind.Unchanged, "\"id\": 4821,", "\"id\": 4821,", beforeNumber = 2, afterNumber = 3),
            DiffLine(DiffKind.Changed, "\"total\": 249.90,", "\"total\": 259.90,", beforeNumber = 3, afterNumber = 2),
            DiffLine(DiffKind.Added, before = null, after = "\"note\": \"gift\"", afterNumber = 4)
        )
    }
    PantrixDiffView(lines = lines, layout = DiffLayout.SideBySide, context = null, tagKey = "meaning")
}

/**
 * Bir incelemenin bulguları, satırlarında. `diffLines`'ın verdiği satırlar `copy` ile işaretlenir: eklenen `team`
 * satırının başında danger çubuğu, altında mesajı, kaynağı ve bir eylemi; değişmeyen `name` satırı info bandında,
 * mesajıyla. Eyleme bas, olay aşağıya yazılır.
 */
@DemoExample(DemoComponent.DiffView, "Satırlardaki bulgular")
@Composable
internal fun DiffViewMarks() {
    val report = LocalExampleEvents.current
    val lines = remember(report) {
        diffLines(SAVED, EDITED).map { line ->
            when {
                line.after?.contains("name") == true -> line.copy(
                    afterMark = CodeMark(CodeTone.Info, message = "İnceleyen buraya yönlendirildi.")
                )

                line.after?.contains("team") == true -> line.copy(
                    afterMark = CodeMark(
                        CodeTone.Danger,
                        message = "Ekip, incelemeden geçmeden eklenmiş.",
                        source = "policy",
                        actions = listOf(CodeMarkAction("Sorunu aç") { report("Sorun açıldı: team") })
                    )
                )

                else -> line
            }
        }
    }
    PantrixDiffView(
        lines = lines,
        highlighter = JsonHighlighter,
        beforeTitle = "saved.json",
        afterTitle = "edited.json",
        tagKey = "marks"
    )
}

/**
 * `ignoreWhitespace` açıkken yalnızca girintisi değişen satırlar aynı sayılır, ama yazıldıkları gibi gösterilir.
 * `softWrap` kapalıyken uzun satırlar tek satırda kalır ve iki sütun yana birlikte kayar. `diffLines` aynı farkı
 * görünümün dışında hesaplar: burada kaç değişiklik olduğunu söylemek için.
 */
@DemoExample(DemoComponent.DiffView, "Boşluklar ve bölünmeyen satırlar")
@Composable
internal fun DiffViewWhitespace() {
    var ignore by rememberSaveable { mutableStateOf(true) }
    var wrap by rememberSaveable { mutableStateOf(false) }
    val changed = remember(ignore) {
        diffLines(CODE_BEFORE, CODE_AFTER, ignoreWhitespace = ignore).count { it.kind != DiffKind.Unchanged }
    }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSwitchButton(
            checked = ignore,
            onCheckedChange = { ignore = it },
            label = "Boşlukları yok say: $changed değişen satır",
            tagKey = "ignore"
        )
        PantrixSwitchButton(
            checked = wrap,
            onCheckedChange = { wrap = it },
            label = "Satırlar bölünsün",
            tagKey = "wrap"
        )
        PantrixDiffView(
            before = CODE_BEFORE,
            after = CODE_AFTER,
            layout = DiffLayout.SideBySide,
            ignoreWhitespace = ignore,
            softWrap = wrap,
            tagKey = "code"
        )
    }
}

/**
 * Kendi renkleri ve stili: çıkan ve eklenen satırlar uygulamanın rengiyle, gösterilen değişikliğin çubuğu daha
 * kalın, satır numaraları yok.
 */
@DemoExample(DemoComponent.DiffView, "Kendi renkleri ve stili")
@Composable
internal fun DiffViewOwnLook() {
    val colors = PantrixTheme.colors
    PantrixDiffView(
        before = SAVED,
        after = EDITED,
        layout = DiffLayout.Unified,
        lineNumbers = false,
        style = DiffViewStyle(barWidth = 4.dp, gutterGap = 12.dp),
        colors = DiffViewColors(removed = colors.warning.container, added = colors.info.container),
        tagKey = "own"
    )
}

private val SAVED =
    """
    {
      "name": "Ada",
      "age": 36,
      "city": "London",
      "active": true
    }
    """.trimIndent()

private val EDITED =
    """
    {
      "name": "Ada",
      "age": 37,
      "active": true,
      "team": "engines"
    }
    """.trimIndent()

/** Altmış satırlık bir kayıt: her satırda bir saat ve bir iş. */
private val LOG_BEFORE = List(60) { "12:${it.toString().padStart(2, '0')} job ${it + 1} done" }.joinToString("\n")

/** Aynı kayıt üç değişiklikle: biri başka yazılmış, biri çıkmış, biri eklenmiş. */
private val LOG_AFTER = LOG_BEFORE.lines().toMutableList().apply {
    set(9, "12:09 job 10 failed")
    removeAt(30)
    add(50, "12:50 job 51 retried")
}.joinToString("\n")

private val CODE_BEFORE =
    """
    fun total(items: List<Item>): Double {
        return items.sumOf { it.price * it.count }
    }
    """.trimIndent()

private val CODE_AFTER =
    """
    fun total(items: List<Item>): Double {
            return items.sumOf { it.price * it.count }
    }
    fun totalWithTax(items: List<Item>, rate: Double): Double = total(items) * (1 + rate)
    """.trimIndent()
