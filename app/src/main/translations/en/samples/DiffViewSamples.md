# samples/DiffViewSamples.kt

> Bir dosyanın iki sürümü
Two versions of a file

> Bir ayar dosyasının iki sürümü, adlarıyla. `age` satırı başka yazılmış, `city` çıkmış, `team` eklenmiş; artık son satır olmayan `active` bir virgül almış. Geri kalanı aynı. Değişmeyen satırlar demo'nun JSON boyayıcısıyla renklenir. Görünüm genişse yan yana, darsa tek sütundur.
Two versions of a settings file, with their names. The `age` line is written otherwise, `city` is taken out and `team` put in; `active`, no longer the last line, has taken a comma. The rest is the same. The unchanged lines are coloured by the demo's JSON highlighter. A wide view sets them side by side, a narrow one in one column.

> "saved.json"
"saved.json"

> "edited.json"
"edited.json"

> "Satır ${change.afterLines.first}"
"Line ${change.afterLines.first}"

> "Değişiklik ${at + 1}: +${change.added} −${change.removed}"
"Change ${at + 1}: +${change.added} −${change.removed}"

> "\"id\": 4821,"
"\"id\": 4821,"

> "\"total\": 249.90,"
"\"total\": 249.90,"

> "\"total\": 259.90,"
"\"total\": 259.90,"

> "\"note\": \"gift\""
"\"note\": \"gift\""

> "name"
"name"

> "İnceleyen buraya yönlendirildi."
"The reviewer was sent here."

> "team"
"team"

> "Ekip, incelemeden geçmeden eklenmiş."
"The team was put in without a review."

> "policy"
"policy"

> "Sorunu aç"
"Open the issue"

> "Sorun açıldı: team"
"Issue opened: team"

> "Boşlukları yok say: $changed değişen satır"
"Ignore spaces: $changed changed lines"

> "Satırlar bölünsün"
"Wrap the lines"

> "12:${it.toString().padStart(2, '0')} job ${it + 1} done"
"12:${it.toString().padStart(2, '0')} job ${it + 1} done"

> "\n"
"\n"

> "12:09 job 10 failed"
"12:09 job 10 failed"

> "12:50 job 51 retried"
"12:50 job 51 retried"

> Tek sütun
One column

> Aynı iki sürüm tek sütunda: bir değişikliğin önce çıkan satırları, altında eklenenler; her satırda iki metnin numarası birden.
The same two versions in one column: each change's lines taken out first, the lines it put in under them; every line with both texts' numbers.

> Değişikliklere gitmek
Going to the changes

> Uzun bir metin, yüksekliği verilmiş bir yerde: altmış satırda üç değişiklik. Her değişikliğin önünde ve ardında üç satır kalır, arada kalanlar "Değişmeyen satır" satırına katlanır; birine bas, açılır.
A long text in a room given a height: three changes in sixty lines. Three lines stay before and after each change, and those between fold into an "Unchanged lines" row; press one and it opens.

> Düğmeler durumun `changes` listesindendir: birine bas, görünüm o değişikliğe en kısa yoldan kayar ve onu başında bir çubukla gösterir. Odak görünümdeyken Alt ve aşağı ok da sonrakine gider.
The buttons come from the state's `changes` list: press one and the view scrolls to that change the shorter way and shows it with a bar at its start. With the focus in the view, Alt and the down arrow go to the next one too.

> Uygulamanın kendi farkı
The app's own comparison

> Uygulamanın kendi farkı: iki belgenin anlamını karşılaştıran bir uygulama, satırları `DiffLine` olarak verir. Burada anahtarların sırası fark sayılmamış; yalnızca `total`'ın değeri değişmiş ve `note` eklenmiş.
The app's own comparison: an app that compares what two documents mean gives the lines as `DiffLine`s. Here the order of the keys is no difference; only the value of `total` changed and `note` was put in.

> Satırlardaki bulgular
Findings on the lines

> Bir incelemenin bulguları, satırlarında. `diffLines`'ın verdiği satırlar `copy` ile işaretlenir: eklenen `team` satırının başında danger çubuğu, altında mesajı, kaynağı ve bir eylemi; değişmeyen `name` satırı info bandında, mesajıyla. Eyleme bas, olay aşağıya yazılır.
A review's findings, on their lines. The lines `diffLines` gives are marked with `copy`: the `team` line put in carries a danger bar, with its message, what said so and an action under it; the unchanged `name` line stands on an info band, with its message. Press the action, and the event is written below.

> Boşluklar ve bölünmeyen satırlar
Spaces and lines that do not wrap

> `ignoreWhitespace` açıkken yalnızca girintisi değişen satırlar aynı sayılır, ama yazıldıkları gibi gösterilir. `softWrap` kapalıyken uzun satırlar tek satırda kalır ve iki sütun yana birlikte kayar. `diffLines` aynı farkı görünümün dışında hesaplar: burada kaç değişiklik olduğunu söylemek için.
With `ignoreWhitespace` on, lines whose indent alone changed count as the same, but are shown as written. With `softWrap` off, long lines stay on one line and the two columns scroll sideways together. `diffLines` makes the same comparison outside the view: here to say how many lines changed.

> Kendi renkleri ve stili
Its own colours and style

> Kendi renkleri ve stili: çıkan ve eklenen satırlar uygulamanın rengiyle, gösterilen değişikliğin çubuğu daha kalın, satır numaraları yok.
Its own colours and style: the lines taken out and put in in the app's colours, the bar of the change shown thicker, and no line numbers.

> İki metnin satır satır karşılaştırması: ikincinin birinciden çıkardığı, eklediği ve başka yazdığı satırlar, geniş görünümde yan yana, dar görünümde tek sütunda. İki sütun birlikte kayar. Bir dosyanın iki sürümü, bir ayarın değişikliği, bir yanıtın önceki hâliyle farkı böyle okunur.
Two texts compared line by line: the lines the second took out of the first, put in and wrote otherwise, side by side in a wide view and in one column in a narrow one. The two columns scroll together. Two versions of a file, a change to a setting, a response against the one before it are read this way.

> **Satırlar.** Çıkan satır danger rolünün yumuşak dolgusunda, önünde −; eklenen success rolününkinde, önünde +. Başka yazılan satır karşısındaki satırın hizasında durur; değişen sözcükleri aynı rolün daha koyu dolgusundadır. Bir metnin tek başına sahip olduğu satırın karşısı ince çizgilerle taranır.
**Lines.** A line taken out is on the danger role's soft fill with a − before it; one put in on the success role's, with a +. A line written otherwise stands across from the line it was; its changed words are on a stronger fill of the same role. Across from a line one text alone has, the room is crossed with thin lines.

> **Düzen.** `layout` görünümün kendi genişliğine göre, pencerenin eşikleriyle, Medium'dan genişte yan yana, daha darda tek sütun dizer (`DiffLayout.Adaptive`); `SideBySide` ve `Unified` her zaman öyle dizer. Tek sütunda bir değişikliğin önce çıkan satırları, altında eklenenleri durur.
**Layout.** `layout` sets the texts out by the view's own width, at the window's breakpoints: side by side from Medium, in one column below it (`DiffLayout.Adaptive`); `SideBySide` and `Unified` always set them out so. In one column a change's lines taken out come first, and the lines it put in under them.

> **Katlanan satırlar.** Her değişikliğin önünde ve ardında `context` kadar, varsayılan üç, değişmeyen satır kalır; gerisi kaç satır olduğunu söyleyen tek bir satıra katlanır, ona basmak açar. `context = null` hiçbir şeyi katlamaz.
**Folded lines.** `context` unchanged lines, three by default, stay before and after each change; the rest fold into one row that says how many there are, and a press opens it. `context = null` folds nothing.

> **Numaralar ve renkler.** Her satır kendi metnindeki numarasını taşır, tek sütunda iki numarayı birden. `highlighter` değişmeyen satırları bir kod düzenleyicisinin renkleriyle boyar; değişen satırlar dolgularının üstünde okunan tek renkle yazılır.
**Numbers and colours.** Each line carries its number in its own text, both numbers in one column. `highlighter` colours the unchanged lines as a code editor's does; the changed lines are written in the one colour that reads on their fill.

> **Uzun satırlar.** Sütununa sığmayan satır kendi altında sürer ve sıra uzun tarafın boyunu alır. `softWrap = false` iki sütunu yana birlikte kaydırır.
**Long lines.** A line too long for its column goes on under itself, and the row takes the taller side's height. `softWrap = false` scrolls the two columns sideways together.

> **Değişiklikler.** `rememberDiffViewState` görünümün durumudur: `changes` değişiklikleri, her biri için iki metnin satırlarıyla verir; `scrollToChange(i)` bir değişikliği en kısa yoldan ekrana getirir ve başında birincil renkte bir çubukla gösterir (`shownChange`). Odak görünümdeyken Alt ve aşağı ok sonraki, Alt ve yukarı ok önceki değişikliğe gider; ekran okuyucuya hangisi olduğu söylenir.
**Changes.** `rememberDiffViewState` is the view's state: `changes` gives the changes, each with the lines of both texts it takes; `scrollToChange(i)` brings a change into view the shorter way and shows it with a bar in the primary colour at its start (`shownChange`). With the focus in the view, Alt and the down arrow go to the next change, Alt and the up arrow to the one before, and a screen reader is told which it is.

> **Başlıklar.** `beforeTitle` ve `afterTitle` iki metnin adlarını sütunlarının üstüne yazar; satırın sonunda kaç satırın eklendiği ve çıktığı durur.
**Titles.** `beforeTitle` and `afterTitle` write the two texts' names over their columns; at the row's end stands how many lines were put in and taken out.

> **Hesap.** Fark `diffLines` ile, Myers'ın en kısa düzenlemesiyle bulunur: birkaç bin satırlık metinler hemen, daha uzunları ana iş parçacığının dışında. Uygulama kendi farkını, örneğin bir belgenin anlamının karşılaştırmasını, `DiffLine` listesi olarak verir. `ignoreWhitespace` yalnızca boşlukları değişen satırları aynı sayar.
**Comparison.** The difference is found by `diffLines`, Myers' shortest edit: texts of a few thousand lines at once, longer ones away from the main thread. An app gives its own comparison, of what a document means for example, as a list of `DiffLine`s. `ignoreWhitespace` counts lines that differ only in their spaces as the same.

> **İşaretler.** Bir satırın iki tarafı da kendi işaretini taşır, `DiffLine.beforeMark` ve `afterMark`: bir incelemenin bulduğu sorun, okuyanın yönlendirildiği satır. İşaret bir kod bloğundaki gibi çizilir: tarafın başında bir çubuk, satırın altında mesajı, kaynağı ve eylemleri; değişmeyen satır işaretin bandında durur, çıkan ve eklenen satır kendi dolgusunu korur. İşaretli satır katlanmaz, bir değişiklik gibi `context` kadar satırla durur. Uygulama `diffLines`'ın verdiği satırları `copy` ile işaretler.
**Marks.** Each side of a line carries a mark of its own, `DiffLine.beforeMark` and `afterMark`: a finding a review reports, the line a reader was sent to. A mark is drawn as in a code block: a bar at the side's start, and its message, what said so and its actions under the line; an unchanged line stands on the mark's band, and a line taken out or put in keeps its own fill. A marked line does not fold: like a change, it stands with `context` lines. An app marks the lines `diffLines` gives it with `copy`.

> **Seçme.** Satırların yazısı seçilir ve sistemin yoluyla kopyalanır; numaralar ve işaretler seçilmez.
**Selecting.** What the lines say can be selected and copied by the system's own means; the numbers and the signs are not selected.

> **Ekran okuyucu.** Değişen satırın yazısından sonra hangi tarafı olduğu ve numarası söylenir: "Çıkan, satır 4". Değişmeyen satır bir kez okunur. Başlıkların özeti temanın sözleriyle okunur.
**Screen reader.** After a changed line's words it is told which side it is and its number: "Removed, line 4". An unchanged line is read once. The titles' summary is read in the theme's words.

> **Otomasyon.** `tagKey` ile görünüm `DiffView_<tagKey>`, bir satır `Row_<sıra>`, tek sütunda bir değişen satırın iki tarafı `Row_<sıra>_before` ve `Row_<sıra>_after`, katlanan satır `Fold_<sıra>`, başlıklar `Header_titles`, bir işaretin mesajı `Note_<sıra>_before` ya da `Note_<sıra>_after`, eylemleri `NoteAction_<sıra>_<taraf>_<n>` olur. Açılan katlanmış satır `expand`, tuşlarla gidilen değişiklik `change` olarak bildirilir.
**Automation.** With `tagKey` the view is `DiffView_<tagKey>`, a row `Row_<line>`, in one column a changed line's two sides `Row_<line>_before` and `Row_<line>_after`, a row of folded lines `Fold_<line>`, the titles `Header_titles`, a mark's message `Note_<line>_before` or `Note_<line>_after`, and its actions `NoteAction_<line>_<side>_<n>`. A folded row opened is reported as `expand`, a change gone to by its keys as `change`.

> **Stil ve renk.** `DiffViewStyle` boşlukları, kenarı ve çubuğu, `DiffViewColors` dolguları, yazıları ve kod renklerini verir; verilmeyen temanınki kalır.
**Style and colour.** `DiffViewStyle` gives the room, the edge and the bar, `DiffViewColors` the fills, the writing and the code's colours; what is not given stays the theme's.
