package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeMarkAction
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeeditor.CodeEditorColors
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeEditorStyle
import com.pantrixui.android.components.data.codeeditor.CodeHighlight
import com.pantrixui.android.components.data.codeeditor.CodeHighlighter
import com.pantrixui.android.components.data.codeeditor.CodeKey
import com.pantrixui.android.components.data.codeeditor.CodeRangeMark
import com.pantrixui.android.components.data.codeeditor.CodeRangeStyle
import com.pantrixui.android.components.data.codeeditor.CodeSearch
import com.pantrixui.android.components.data.codeeditor.CodeSyntax
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import com.pantrixui.android.components.data.codeeditor.findAll
import com.pantrixui.android.components.data.codeeditor.findNext
import com.pantrixui.android.components.data.codeeditor.rememberCodeEditorState
import com.pantrixui.android.components.data.codeeditor.replaceAll
import com.pantrixui.android.components.data.codeeditor.replaceNext
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.JsonHighlighter
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/**
 * Yazılan ve değiştirilen kod: her uzunlukta bir metin, satır satır, her parçası ne olduğunun renginde, satırları
 * numaralı. Bir ayar dosyası, bir sorgu kutusu, bir betik, bir JSON belgesi böyle düzenlenir.
 *
 * Editör gösterdiği dili bilmez. Kodu renklendiren, çağıranın verdiği okuyucudur (`highlighter`): bir satırı, önceki
 * satırın bittiği durumdan okur ve parçalarını söyler. Bu sayfada çoğu örneği uygulamanın kendi JSON okuyucusu
 * renklendirir.
 *
 * - **Durum.** Metin, seçim ve geçmiş `CodeEditorState`'tedir; onu `rememberCodeEditorState` kurar. Metin satır
 *   satır tutulur: megabaytlarca bir metin hemen açılır ve kısa bir metin gibi yazılır. Durum metni (`text`), satır
 *   sayısını (`lineCount`), bir satırı (`line`), bir yerin satırını (`lineOf`) ve bir satırın başını (`lineStart`)
 *   söyler; `revision` her değişiklikte artar. `revealLines` satırları imleci taşımadan ekrana getirir.
 * - **Uygulamanın değişiklikleri.** `replace` bir yeri değiştirir, `setText` metnin tamamını, `edit` birkaç yeri tek
 *   adımda; hepsi geri alınır. `undo` ve `redo` bir sözcüklük yazıyı birden geri alır ve yineler; `canUndo` ve
 *   `canRedo` yapılacak bir şey olup olmadığını söyler.
 * - **Okuyucu.** `CodeHighlighter`, bir satırı ve önceki satırın bittiği durumu alır, satırın parçalarını ve bittiği
 *   durumu (`CodeHighlight`) verir. Editör satırları ana iş parçacığından uzakta okur; bir değişiklikten sonra yalnızca
 *   değişikliğin, sonraki satırın okunduğu durumu değiştirdiği yere kadar.
 * - **Sözdizimi.** `CodeSyntax` dilin parantezlerini, tırnaklarını ve yorumlarını söyler: yazılan parantez ve tırnak
 *   hemen kapanır (`closesPairs`), editörün koyduğu kapanış yazılınca üstünden geçilir; Ctrl+/ satırları yoruma alır.
 * - **Girinti.** `indent` bir girinti adımıdır: iki boşluk ya da bir sekme. Tab girer, Shift+Tab çıkar, bir seçimin
 *   satırları birlikte; satır besleme satırın girintisini taşır, açılan bir parantezden sonra bir adım fazlasını.
 * - **Satır tuşları.** Bir klavyede Alt+Yukarı ve Alt+Aşağı satırları taşır, Shift ile kopyalar; Ctrl+Shift+K siler;
 *   Ctrl+Shift+\ eşleşen paranteze gider.
 * - **İşaretler.** Bir satırın işareti (`lineMarks`) satırın arkasına tonunun dolgusunu, kenarına bir çubuk çizer;
 *   çubuğun kendi tonu (`bar`) olabilir ya da hiç çubuğu olmayabilir (`showBar`), numarasının önünde bir işareti
 *   (`gutter`) olabilir. İmleç işaretli bir satıra gelince satır kendi bandında kalır. Bir parçanın işareti
 *   (`CodeRangeMark`) altına dalgalı bir çizgi, satırının başına bir nokta koyar, ya da arkasını bir dolguyla boyar
 *   (`CodeRangeStyle`); mesajı imleç oradayken ya da fare üstündeyken görünür.
 * - **Bul ve değiştir.** Ctrl+F bul çubuğunu açar, Ctrl+H değiştirme satırıyla; büyük-küçük harf, tam sözcük ve
 *   düzenli ifade seçilir. Bütün eşleşmeler metinde ve kaydırma çubuğunda işaretlenir. Uygulama çubuğu `find` ile açar,
 *   aynı işleri çubuksuz `findNext`, `findAll`, `replaceNext` ve `replaceAll` ile yapar.
 * - **Tuş satırı.** Editör odaktayken altında, klavye orayı örtüyorsa klavyenin üst kenarında bir tuş satırı durur:
 *   Tab, kod yazılan parantez ve işaretler, geri al, yinele ve oklar. Telefonun klavyesinin bir iki sayfa uzakta
 *   tuttuğu şeylerdir. Uygulama kendi satırını `keyRow` ile verir (`CodeKey`).
 * - **Uzun satırlar.** Sığmayan satır bölünmez: kod yana kayar, satır numaraları yerinde durur. `softWrap` ile satır
 *   editörün genişliğinde alttan devam eder, numarası ilk sırasının yanında durur. On bin karakterden uzun bir satır
 *   oraya kadar gösterilir, sonunda ne kadar kaldığını söyleyen bir işaretle; satır bütün olarak tutulur.
 * - **Renk ve stil.** `CodeEditorColors` ile verilen renk kullanılır, verilmeyen temanınki kalır; `CodeEditorStyle`
 *   köşeleri, boşlukları ve kenarın kalınlığını değiştirir.
 * - **Klavye.** Tab girinti ekler; Escape'ten sonra Tab odağı ileri, Shift+Tab geri taşır: klavye editörden her zaman
 *   çıkar.
 * - **Ekran okuyucu.** Editörün adı `contentDescription`'dır, verilmezse temanın sözü ("Code editor"). Bir işaretin
 *   mesajı ve bul çubuğunun sayacı değiştikçe söylenir; satır numaraları okunmaz.
 * - **Otomasyon.** `tagKey` ile editörün alanı `CodeEditor_<tagKey>`, pencerenin dışındaki bir satır
 *   `CodeEditor_<tagKey>.Line_<number>`, bir işaretin mesajı `CodeEditor_<tagKey>.Note_<number>`, bul alanı
 *   `CodeEditor_<tagKey>.TextField_find` olur.
 */
@DemoPage(
    DemoComponent.CodeEditor,
    api = [
        "PantrixCodeEditor",
        "CodeEditorState",
        "rememberCodeEditorState",
        "CodeEditorBuffer",
        "CodeHighlighter",
        "CodeHighlight",
        "CodeSyntax",
        "CodeRangeMark",
        "CodeRangeStyle",
        "CodeMarkAction",
        "CodeSearch",
        "CodeEditorState.findNext",
        "CodeEditorState.findAll",
        "CodeEditorState.replaceNext",
        "CodeEditorState.replaceAll",
        "CodeFind",
        "CodeKey",
        "CodeEditorStyle",
        "CodeEditorColors"
    ]
)
internal object CodeEditorDemo

/**
 * Yorumlu bir JSON belgesi, uygulamanın kendi okuyucusuyla renklendirilmiş. Sözdizimi JSON'un parantezlerini, tek
 * tırnağını ve satır yorumunu söyler: `{` yazınca `}` hemen gelir, Enter ikisinin arasına girintili bir satır açar,
 * Ctrl+/ satırı yoruma alır.
 *
 * Dördüncü satır bir uyarıyla işaretli, uygulamanın adı ise bir hatayla: imleci üstlerine getir ya da fareyle üstlerine
 * gel, mesajları altlarında görünür.
 *
 * Hatanın mesajının altında iki eylem var (`CodeMark.actions`, `CodeMarkAction`): "Adı kısalt" adı düzeltir ve hata
 * kalkar, "Kuralı göster" kuralı söyler. Fare notun üstündeyken not yerinde kalır; bir klavyeyle, imleç hatanın
 * içindeyken Ctrl+. odağı ilk eyleme götürür, Escape metne geri getirir.
 */
@DemoExample(DemoComponent.CodeEditor, "Bir JSON belgesi")
@Composable
internal fun CodeEditorJson() {
    val state = rememberCodeEditorState(initialText = SETTINGS)
    val report = LocalExampleEvents.current
    val name = remember(state.revision) { state.text.indexOf("\"Formatico\"") }
    PantrixCodeEditor(
        state = state,
        modifier = Modifier.height(320.dp),
        highlighter = JsonHighlighter,
        syntax = CodeSyntax(quotes = "\"", lineComment = "//", blockCommentStart = "/*", blockCommentEnd = "*/"),
        lineMarks = mapOf(3 to CodeMark(CodeTone.Warning, message = "Bu sürüm artık desteklenmiyor.")),
        rangeMarks = if (name < 0) {
            emptyList()
        } else {
            val end = name + "\"Formatico\"".length
            listOf(
                CodeRangeMark(
                    start = name,
                    end = end,
                    mark = CodeMark(
                        CodeTone.Danger,
                        message = "Ad en çok 8 harf olabilir.",
                        source = "şema",
                        actions = listOf(
                            CodeMarkAction("Adı kısalt") { state.replace(name, end, "\"Formati\"") },
                            CodeMarkAction("Kuralı göster") { report("Şema: name en çok 8 harf") }
                        )
                    )
                )
            )
        },
        tagKey = "settings"
    )
}

/**
 * Bul çubuğunu uygulama da açar: "Bul" yalnızca arama alanını, "Değiştir" değiştirme satırıyla, aranacak `TODO` ve
 * yerine yazılacak `DONE` hazır. Çubuk açıkken bütün eşleşmeler metinde ve kaydırma çubuğunda işaretlidir.
 *
 * Aynı işleri durum çubuksuz da yapar: "Sonraki" bir sonraki eşleşmeyi seçer, "Bitir" seçili eşleşmeyi değiştirip
 * sonrakini seçer, "Hepsini bitir" hepsini tek bir geri alınacak adımda değiştirir. Altındaki sayı `findAll`'ındır.
 */
@DemoExample(DemoComponent.CodeEditor, "Uygulamanın düğmeleriyle bul ve değiştir")
@Composable
internal fun CodeEditorFind() {
    val state = rememberCodeEditorState(initialText = TASKS)
    val todo = CodeSearch("TODO", matchCase = true, wholeWord = true)
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
            PantrixButton(
                text = "Bul",
                onClick = { state.find.open() },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Small,
                tagKey = "find"
            )
            PantrixButton(
                text = "Değiştir",
                onClick = {
                    state.find.search = todo
                    state.find.replacement = "DONE"
                    state.find.open(replacing = true)
                },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Small,
                tagKey = "replace"
            )
            PantrixButton(
                text = "Kapat",
                onClick = { state.find.close() },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Small,
                enabled = state.find.isOpen,
                tagKey = "close"
            )
            PantrixButton(
                text = "Sonraki",
                onClick = { state.findNext(todo) },
                variant = ButtonVariant.Soft,
                size = ButtonSize.Small,
                tagKey = "next"
            )
            PantrixButton(
                text = "Bitir",
                onClick = { state.replaceNext(todo, "DONE") },
                variant = ButtonVariant.Soft,
                size = ButtonSize.Small,
                tagKey = "done"
            )
            PantrixButton(
                text = "Hepsini bitir",
                onClick = { state.replaceAll(todo, "DONE") },
                variant = ButtonVariant.Soft,
                size = ButtonSize.Small,
                tagKey = "doneAll"
            )
        }
        PantrixCodeEditor(state = state, modifier = Modifier.height(240.dp), tagKey = "tasks")
        PantrixText(text = "Kalan TODO: ${state.findAll(todo).size}", color = PantrixTheme.colors.textSecondary)
    }
}

/**
 * Tek satırlık bir sorgu kutusu: satır numarası yok, sorgu yazı durduktan 300 ms sonra çalışır. Editör odaktayken
 * altında sorgunun kendi tuşları durur: JSONPath'in işaretleri, iki ok ve geri al.
 */
@DemoExample(DemoComponent.CodeEditor, "Kendi tuş satırıyla bir sorgu")
@Composable
internal fun CodeEditorQuery() {
    val query = rememberCodeEditorState("$.store.book[*].author")
    var ran by remember { mutableStateOf(query.text) }
    LaunchedEffect(query) {
        snapshotFlow { query.revision }.collectLatest {
            delay(300)
            ran = query.text
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixCodeEditor(
            state = query,
            modifier = Modifier.height(96.dp),
            keyRow = PATH_KEYS,
            lineNumbers = false,
            contentDescription = "JSONPath sorgusu",
            tagKey = "query"
        )
        PantrixText(text = "Çalışan sorgu: $ran", color = PantrixTheme.colors.textSecondary)
    }
}

/** JSONPath'in işaretleri, ardından iki ok ve geri al. */
private val PATH_KEYS: List<CodeKey> =
    listOf("$", ".", "[", "]", "*", "?", "@", "'").map { CodeKey.Text(it) } +
        listOf(CodeKey.Left, CodeKey.Right, CodeKey.Undo)

/**
 * Durum uygulamanın elindedir. "Geri al" ve "Yinele" editörün geçmişini kullanır ve yapılacak bir şey yokken
 * kapalıdır. "Ayıklama ekle" iki yeri tek adımda değiştirir (`edit`), "Başa yorum" bir yere yazar (`replace`),
 * "Sıfırla" metnin tamamını değiştirir (`setText`); üçü de geri alınır.
 *
 * Altındaki satır imlecin satırını, sütununu ve satırın kendisini söyler: durum bunları satır satır tuttuğu metinden
 * hemen verir.
 */
@DemoExample(DemoComponent.CodeEditor, "Durum uygulamanın elinde")
@Composable
internal fun CodeEditorAppState() {
    val state = rememberCodeEditorState(initialText = SETTINGS)
    val caret = state.selection.end
    val line = state.lineOf(caret)
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
            PantrixButton(
                text = "Geri al",
                onClick = { state.undo() },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Small,
                enabled = state.canUndo,
                tagKey = "undo"
            )
            PantrixButton(
                text = "Yinele",
                onClick = { state.redo() },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Small,
                enabled = state.canRedo,
                tagKey = "redo"
            )
            PantrixButton(
                text = "Ayıklama ekle",
                onClick = {
                    val last = state.text.lastIndexOf("null") + "null".length
                    val member = ",\n  \"debug\": true"
                    val note = "  // Debugging is on.\n"
                    state.edit {
                        // İki yer, tek bir geri alınacak adımda: önce sondaki, öndekinin yeri kaymasın diye.
                        replace(last, last, member)
                        replace(2, 2, note)
                        selection = TextRange(last + member.length + note.length)
                    }
                },
                variant = ButtonVariant.Soft,
                size = ButtonSize.Small,
                tagKey = "debug"
            )
            PantrixButton(
                text = "Başa yorum",
                onClick = { state.replace(0, 0, "// Formatico's settings.\n") },
                variant = ButtonVariant.Soft,
                size = ButtonSize.Small,
                tagKey = "comment"
            )
            PantrixButton(
                text = "Sıfırla",
                onClick = { state.setText(SETTINGS) },
                variant = ButtonVariant.Soft,
                size = ButtonSize.Small,
                tagKey = "reset"
            )
        }
        PantrixCodeEditor(
            state = state,
            modifier = Modifier.height(280.dp),
            highlighter = JsonHighlighter,
            tagKey = "state"
        )
        PantrixText(
            text = "Satır ${line + 1} / ${state.lineCount}, sütun ${caret - state.lineStart(line) + 1}: " +
                state.line(line).trim(),
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/**
 * Okunan ve kopyalanan ama değiştirilmeyen bir dosya: seçilir, aranır (Ctrl+F), kopyalanır. Değiştirme satırı yoktur,
 * tuş satırı da çıkmaz; Tab odağı taşır.
 */
@DemoExample(DemoComponent.CodeEditor, "Salt okunur bir dosya")
@Composable
internal fun CodeEditorReadOnly() {
    PantrixCodeEditor(
        state = rememberCodeEditorState(initialText = SETTINGS),
        modifier = Modifier.height(240.dp),
        highlighter = JsonHighlighter,
        readOnly = true,
        tagKey = "readOnly"
    )
}

/**
 * Bir siparişin iki sürümünün farkı, tek metinde, okunmak için: değişen satır `Warning`, eklenen `Success`, çıkarılan
 * `Danger` tonunda, oluğunda işaretiyle (`~`, `+`, `−`). Değişen değerin kendisi satırın içinde bir dolguyla durur
 * (`CodeRangeStyle.Highlight`). Gösterilen farkın satırı kendi tonunda kalır, çubuğu birincil renktedir (`bar`);
 * öteki farkların satırları yalnızca bantlarındadır (`showBar`).
 *
 * "Sonraki fark" ve "Önceki fark" farkı gösterir: `revealLines` satırlarını ekrana getirir, imleci ve seçimi
 * taşımadan. İmleç işaretli bir satıra gelince satır kendi bandında kalır. Gösterilen farkın değeri ayrıca bir
 * çerçeveyle durur (`CodeRangeStyle.Current`).
 *
 * Oluğun işaretini ekran okuyucu okumaz; her farkın satırı ona `CodeMark.description` ile söylenir: "durum değişti".
 */
@DemoExample(DemoComponent.CodeEditor, "İki sürümün farkı")
@Composable
internal fun CodeEditorCompare() {
    val state = rememberCodeEditorState(initialText = ORDER)
    var shown by remember { mutableIntStateOf(0) }
    val lineMarks = remember(shown) {
        ORDER_CHANGES.withIndex().associate { (index, change) ->
            // Gösterilen fark kendi bandında kalır, çubuğu birincil renkte; ötekilerin çubuğu yoktur.
            val now = index == shown
            change.line to CodeMark(
                change.tone,
                bar = CodeTone.Primary,
                gutter = change.sign,
                showBar = now,
                description = change.what
            )
        }
    }
    val values = remember(state, shown) {
        ORDER_CHANGES.withIndex().mapNotNull { (index, change) ->
            val value = change.value ?: return@mapNotNull null
            val start = state.lineStart(change.line) + state.line(change.line).indexOf(value)
            // Gösterilen farkın değeri çerçeveli, ötekiler yalnızca dolgulu.
            val style = if (index == shown) CodeRangeStyle.Current else CodeRangeStyle.Highlight
            CodeRangeMark(start, start + value.length, CodeMark(change.tone), style = style)
        }
    }
    LaunchedEffect(shown) {
        val line = ORDER_CHANGES[shown].line
        state.revealLines(line..line)
    }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
        ) {
            PantrixButton(
                text = "Önceki fark",
                onClick = { shown = (shown + ORDER_CHANGES.size - 1) % ORDER_CHANGES.size },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Small,
                tagKey = "previousChange"
            )
            PantrixButton(
                text = "Sonraki fark",
                onClick = { shown = (shown + 1) % ORDER_CHANGES.size },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Small,
                tagKey = "nextChange"
            )
        }
        PantrixCodeEditor(
            state = state,
            modifier = Modifier.height(240.dp),
            highlighter = JsonHighlighter,
            lineMarks = lineMarks,
            rangeMarks = values,
            readOnly = true,
            tagKey = "compare"
        )
        PantrixText(
            text = "Fark ${shown + 1} / ${ORDER_CHANGES.size}: ${ORDER_CHANGES[shown].what}",
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/**
 * Bir fark: satırı, ne olduğu (tonu ve oluktaki işareti), sözle ne olduğu ve değiştiyse satırdaki yeni değer.
 */
private class OrderChange(
    val line: Int,
    val tone: CodeTone,
    val sign: String,
    val what: String,
    val value: String? = null
)

/**
 * Satırları uzun bir dosya: tek satırlık bir JSON ve uzun bir açıklama. Satır kaydırma kapalıyken kod yana kayar;
 * açıkken (`softWrap`) uzun satır editörün genişliğinde alttan devam eder, devamı kodun başladığı yerden başlar ve
 * oluğunda numara olmaz. Yukarı ve Aşağı okları imleci görünen sıra sıra taşır.
 */
@DemoExample(DemoComponent.CodeEditor, "Uzun satırlar alttan devam eder")
@Composable
internal fun CodeEditorSoftWrap() {
    var wraps by remember { mutableStateOf(true) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSwitchButton(
            checked = wraps,
            onCheckedChange = { wraps = it },
            label = "Uzun satırları kaydır",
            tagKey = "wrap"
        )
        PantrixCodeEditor(
            state = rememberCodeEditorState(initialText = LONG_LINES),
            modifier = Modifier.height(240.dp),
            highlighter = JsonHighlighter,
            readOnly = true,
            softWrap = wraps,
            tagKey = "softWrap"
        )
    }
}

/**
 * Kendi sözdizimiyle bir INI dosyası: köşeli parantez bölümün adını, `#` yorumu açar; okuyucusu örneğin kendisindedir.
 * Girinti dört boşluktur, yazılan parantez kapanmaz. Tuş satırı Tab'ı, oklarla geri alı tutar ve `=` ekler.
 *
 * Renkleri kendisinin: zemin temanın yumuşak `info` dolgusu, imlecin satırı daha belirgin. Stili köşesiz ve kalın
 * kenarlıdır.
 */
@DemoExample(DemoComponent.CodeEditor, "Kendi sözdizimi, renkleri ve stiliyle")
@Composable
internal fun CodeEditorOwnLook() {
    val colors = PantrixTheme.colors
    PantrixCodeEditor(
        state = rememberCodeEditorState(initialText = INI),
        modifier = Modifier.height(220.dp),
        highlighter = IniHighlighter,
        syntax = CodeSyntax(brackets = "[]", quotes = "\"", lineComment = "#"),
        indent = "    ",
        closesPairs = false,
        keyRow = CodeKey.DefaultRow.filterNot { it is CodeKey.Text } + CodeKey.Text("="),
        style = CodeEditorStyle(shape = ShapeSpec.Fixed(RectangleShape), borderWidth = 2.dp),
        colors = CodeEditorColors(
            container = colors.info.container,
            currentLine = colors.info.color.copy(alpha = 0.15f)
        ),
        tagKey = "ini"
    )
}

/**
 * Elli bin satırlık bir belge: hemen açılır, kayar ve yazılır. Yalnızca ekrandaki satırlar kurulur; klavyenin yazdığı
 * alan imlecin çevresindeki birkaç yüz satırı tutar, gerisini editör kendisi çizer. Okuyucu satırları arka planda,
 * önce ekrandakileri okur.
 */
@DemoExample(DemoComponent.CodeEditor, "Büyük bir belge")
@Composable
internal fun CodeEditorLarge() {
    val state = remember { CodeEditorState(LARGE) }
    PantrixCodeEditor(
        state = state,
        modifier = Modifier.height(420.dp),
        highlighter = JsonHighlighter,
        tagKey = "large"
    )
}

/** Bir INI dosyasının satırı: bölümün adı, yorum ya da anahtar ve değeri. Bir satır bir öncekinden bir şey taşımaz. */
private object IniHighlighter : CodeHighlighter<Unit> {
    override val initialState = Unit

    override fun highlight(
        line: String,
        state: Unit
    ): CodeHighlight<Unit> {
        val code = line.trimStart()
        val start = line.length - code.length
        val equals = line.indexOf('=')
        val tokens = when {
            code.startsWith("#") -> {
                listOf(CodeToken(start, line.length, CodeTokenKind.Comment))
            }

            code.startsWith("[") -> {
                listOf(CodeToken(start, line.length, CodeTokenKind.Tag))
            }

            equals > 0 -> {
                listOf(
                    CodeToken(start, equals, CodeTokenKind.Property),
                    CodeToken(equals + 1, line.length, CodeTokenKind.StringLiteral)
                )
            }

            else -> {
                emptyList()
            }
        }
        return CodeHighlight(tokens, state)
    }
}

private val SETTINGS = """
{
  // What the app opens with.
  "name": "Formatico",
  "version": 3,
  /* The themes it offers,
     the first one by default. */
  "themes": ["light", "dark"],
  "fontSize": 14.5,
  "telemetry": false,
  "lastOpened": null
}
""".trimStart()

/** Satırları uzun bir belge: bir açıklama ve tek satıra sığdırılmış bir JSON nesnesi. */
private val LONG_LINES = """
{
  "description": "Formatico reads JSON, YAML, TOML and XML, checks them against their schemas, and converts one into another without losing a comment or the order of the keys.",
  "settings": {"theme": "dark", "fontSize": 14.5, "wrapLongLines": true, "telemetry": false, "lastOpened": ["order.json", "order-v2.json", "settings.toml"]},
  "notes": "A line too long for the window goes on under itself when lines wrap, and the code scrolls sideways when they do not."
}
""".trimStart()

/** Bir siparişin iki sürümü tek metinde: yeni sürüm, çıkarılan satırıyla. */
private val ORDER = """
{
  "id": "ord_8842",
  "status": "delivered",
  "createdAt": "2026-10-28T14:32:00Z",
  "deliveredAt": "2026-11-01T10:05:00Z",
  "customer": {
    "name": "Deniz Kaya",
    "email": "deniz@example.com"
  },
  "shipping": {
    "method": "standard",
    "carrier": "Kargo Ekspres",
    "tracking": "KE-4471-0093",
    "address": {
      "street": "Moda Caddesi 12",
      "district": "Kadıköy",
      "city": "İstanbul",
      "postalCode": "34710",
      "country": "TR"
    }
  },
  "payment": {
    "method": "card",
    "installments": 1,
    "captured": true
  },
  "coupon": "AUTUMN10",
  "items": [
    { "sku": "TS-001", "name": "Tişört", "qty": 2, "price": 34.90 },
    { "sku": "MG-014", "name": "Kupa", "qty": 2, "price": 14.00 },
    { "sku": "ST-220", "name": "Çıkartma", "qty": 5, "price": 1.20 }
  ],
  "subtotal": 103.80,
  "shippingCost": 0.00,
  "total": 103.80,
  "notes": "Kapıya bırakılabilir."
}
""".trimStart()

/** Sürümlerin farkları, metindeki sıralarıyla. */
private val ORDER_CHANGES = listOf(
    OrderChange(2, CodeTone.Warning, "~", "durum değişti", value = "\"delivered\""),
    OrderChange(4, CodeTone.Success, "+", "teslim tarihi eklendi"),
    OrderChange(12, CodeTone.Success, "+", "takip numarası eklendi"),
    OrderChange(26, CodeTone.Danger, "−", "kupon çıkarıldı"),
    OrderChange(29, CodeTone.Warning, "~", "kupanın fiyatı değişti", value = "14.00"),
    OrderChange(30, CodeTone.Success, "+", "bir ürün eklendi"),
    OrderChange(32, CodeTone.Warning, "~", "ara toplam değişti", value = "103.80"),
    OrderChange(34, CodeTone.Warning, "~", "toplam değişti", value = "103.80")
)

private val TASKS = """
# Before the release
TODO: write the changelog
TODO: record the screenshots again
DONE: raise the version
TODO: push the tag
""".trimStart()

private val INI = """
# Formatico
[editor]
indent = 2
theme = "dark"

[files]
recent = 10
""".trimStart()

private val LARGE: String = buildString {
    append("[\n")
    for (index in 0 until 50_000) {
        append("  {\"id\": ").append(index).append(", \"name\": \"item number ").append(index)
        append("\", \"active\": ").append(index % 3 == 0).append(", \"score\": ").append(index * 7 % 1000)
        append(if (index < 49_999) "},\n" else "}\n")
    }
    append("]")
}
