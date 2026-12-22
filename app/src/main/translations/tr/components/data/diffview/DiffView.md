# components/data/diffview/DiffView.kt

> Two texts compared line by line: removed, added and changed lines side by side or in one column, changed words marked, unchanged runs folded, and the changes to go to.
İki metnin satır satır karşılaştırması: çıkan, eklenen ve değişen satırlar yan yana ya da tek sütunda, değişen sözcükler işaretli, değişmeyen satırlar katlanmış, gidilecek değişiklikleriyle.

> diff, compare, side by side, changes, text comparison, merge view, version history
fark, karşılaştırma, yan yana, değişiklikler, metin karşılaştırma, birleştirme görünümü, sürüm geçmişi

> Two texts compared a line at a time: what the second took out of the first, what it put in, and what it wrote otherwise, side by side in a wide view and in one column in a narrow one, the two columns scrolling as one.
İki metnin satır satır karşılaştırması: ikincinin birinciden çıkardığı, eklediği ve başka yazdığı; geniş görünümde yan yana, dar görünümde tek sütunda; iki sütun birlikte kayar.

> A line the text after took out is drawn on the danger role's soft fill with a − before it, a line it put in on the success role's with a +, and of a line it wrote otherwise, which stands across from the line it was, the words that differ are laid on a stronger share of each. Across from a line one text alone has, the other column is crossed with thin lines. The unchanged lines are drawn as a code block draws its lines, in the colours a `highlighter` gives their tokens; the changed lines are written in the one colour that reads on their fill.
Sonraki metnin çıkardığı satır danger rolünün yumuşak dolgusunda, önünde bir − ile çizilir; eklediği satır success rolününkinde, bir + ile; başka yazdığı ve eskiden olduğu satırın karşısında duran satırın farklı sözcükleri her ikisinin daha güçlü bir payının üstüne konur. Yalnızca bir metnin sahip olduğu satırın karşısında öteki sütun ince çizgilerle taranır. Değişmeyen satırlar, bir kod bloğunun satırlarını çizdiği gibi, bir `highlighter`'ın belirteçlerine verdiği renklerle çizilir; değişen satırlar dolgularının üstünde okunan tek renkle yazılır.

> Unchanged lines further than `context` lines from every change fold into one row, which says how many it holds and opens at a press. The lines are numbered as each text numbers them, both numbers in one column, and a line that is too long goes on under itself, the row as tall as its taller side; with `softWrap` off the two columns scroll sideways together.
Her değişiklikten `context` satırdan uzaktaki değişmeyen satırlar tek bir satıra katlanır; o satır kaç satır tuttuğunu söyler ve basınca açılır. Satırlar her metnin numaralandırdığı gibi numaralanır, tek sütunda iki numara birden; fazla uzun bir satır kendi altında sürer ve sıra uzun tarafı kadar yüksek olur; `softWrap` kapalıyken iki sütun yana birlikte kayar.

> `state` holds the changes, the one shown to the reader, drawn with a bar down its start, and the way to bring one into view: `state.scrollToChange(index)`. With the focus in the view, Alt and the down arrow go to the next change, Alt and the up arrow to the one before, and a screen reader is told which it is. Given a height, the view scrolls inside it and builds only the rows on the screen; with no height, in a page that scrolls, it is as tall as its rows up to the window's height.
`state` değişiklikleri, okuyucuya gösterileni, başından inen bir çubukla, ve birini ekrana getirmenin yolunu tutar: `state.scrollToChange(index)`. Odak görünümdeyken Alt ve aşağı ok sonraki değişikliğe, Alt ve yukarı ok öncekine gider, ve ekran okuyucuya hangisi olduğu söylenir. Yükseklik verilen görünüm onun içinde kayar ve yalnızca ekrandaki satırları kurar; yükseklik verilmeyen görünüm, kayan bir sayfada, satırları kadar, en çok pencerenin yüksekliği kadar yüksektir.

> The texts are compared with `diffLines`: two texts of a few thousand lines at once, longer ones away from the main thread, with the comparison before shown until the new one is ready, and a spinner the first time. A screen that has its own comparison, of what a document means rather than of its lines, gives it as `DiffLine`s, to the overload that takes them.
Metinler `diffLines` ile karşılaştırılır: birkaç bin satırlık iki metin hemen, daha uzunları ana iş parçacığının dışında; yenisi hazır olana kadar öncekinin karşılaştırması, ilk seferde bir spinner gösterilir. Satırlarının değil de bir belgenin anlamının kendi karşılaştırmasını yapan bir ekran onu, onları alan biçime, `DiffLine`'lar olarak verir.

> Each side of a line can carry what is said about it, its `DiffLine.beforeMark` and `DiffLine.afterMark`: a finding a review reports, the line a reader was sent to. A mark is drawn as a code block draws one, with its bar down the side's start and its message and its actions under the line; an unchanged line is drawn on the mark's band, and a line taken out or put in keeps its side's fill. A marked line is never folded away: it stands with `context` lines around it, as a change does. A screen marks the lines `diffLines` gives it and hands them to the overload that takes lines.
Bir satırın her tarafı kendisi hakkında söyleneni taşıyabilir, `DiffLine.beforeMark`'ı ve `DiffLine.afterMark`'ı: bir incelemenin bildirdiği bulgu, okuyanın yönlendirildiği satır. İşaret, bir kod bloğunun çizdiği gibi, tarafın başındaki çubuğuyla, satırın altındaki mesajı ve eylemleriyle çizilir; değişmeyen bir satır işaretin bandında çizilir, çıkarılan ya da eklenen bir satır kendi tarafının dolgusunu korur. İşaretli bir satır hiç katlanmaz: bir değişiklik gibi çevresinde `context` kadar satırla durur. Ekran `diffLines`'ın verdiği satırları işaretler ve satır alan aşırı yüklemeye verir.

> Lines of code are laid out from the left in every language.
Kod satırları her dilde soldan dizilir.

> the text before, a line to each line feed.
Önceki metin, her satır sonu bir satır.

> the text after.
Sonraki metin.

> the view's modifier. A height given here is the room the rows scroll in.
Görünümün modifier'ı. Burada verilen yükseklik satırların içinde kaydığı yerdir.

> how the two texts are set out: side by side or in one column by the view's width, or always one way.
İki metnin nasıl dizildiği: görünümün genişliğine göre yan yana ya da tek sütunda, ya da hep bir türlü.

> how many unchanged lines stand before and after each change before the rest fold: three by default, and none folds where it is null.
Kalanı katlanmadan önce her değişikliğin önünde ve ardında kaç değişmeyen satır durduğu: varsayılan üç; null olduğu yerde hiçbiri katlanmaz.

> whether two lines that differ only in their spaces are the same: each is shown as written.
Yalnızca boşluklarında ayrılan iki satırın aynı sayılıp sayılmadığı: her biri yazıldığı gibi gösterilir.

> whether a line too long for its column goes on under itself. False keeps every line on one line, and the columns scroll sideways together.
Sütununa fazla uzun gelen satırın kendi altında sürüp sürmediği. False her satırı tek satırda tutar ve sütunlar yana birlikte kayar.

> whether each line carries its number in its text, before its sign.
Her satırın, işaretinden önce, kendi metnindeki numarasını taşıyıp taşımadığı.

> whether what the lines say can be selected, by a pointer drawn over it or a finger held on it, and copied by the system's own means. The numbers and the signs are not selected.
Satırların yazdığının, bir imleçle üstünden sürüklenerek ya da parmakla basılı tutularak seçilip sistemin kendi yoluyla kopyalanıp kopyalanamadığı. Numaralar ve işaretler seçilmez.

> what colours the tokens of the unchanged lines, as a code editor's does: none by default, and the lines are written in the text's colour.
Değişmeyen satırların belirteçlerini ne boyadığı, bir kod düzenleyicisininki gibi: varsayılanı yok, satırlar metnin rengiyle yazılır.

> the name of the text before, over its column: a file's name, a version. With `afterTitle` it makes a row of titles over the rows, with how many lines were put in and taken out at its end; with neither the view has no such row.
Önceki metnin adı, sütununun üstünde: bir dosyanın adı, bir sürüm. `afterTitle` ile satırların üstünde bir başlık satırı kurar, sonunda kaç satırın eklenip çıkarıldığıyla; ikisi de yoksa görünümün böyle bir satırı olmaz.

> the name of the text after, over its column.
Sonraki metnin adı, sütununun üstünde.

> the changes, the one shown, and where the rows are scrolled to.
Değişiklikler, gösterilen, ve satırların nereye kaydırıldığı.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: kapsayan her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this view's own colours, where they are not the theme's: the ones set here, with the theme's for the rest.
Bu görünümün, temanınkiler olmadığı yerdeki kendi renkleri: burada verilenler, gerisi için temanınkiler.

> the view's automation key: the view is `DiffView_<tagKey>`, a row of lines in it `DiffView_<tagKey>.Row_<line>` with the line's place among the comparison's lines, in one column `Row_<line>_before` and `Row_<line>_after` for a changed line's two sides, a row of folded lines `DiffView_<tagKey>.Fold_<line>` with the place of its first line, the row of titles `DiffView_<tagKey>.Header_titles`, a mark's message under a line `DiffView_<tagKey>.Note_<line>_before` or `Note_<line>_after` by its side, and its actions `NoteAction_<line>_<side>_<n>` from one. A row opened is reported as a `DiffView` event, `expand`, with how many lines it held; a change gone to by its keys as `change`, with its place. Nothing of the texts is reported.
Görünümün otomasyon anahtarı: görünüm `DiffView_<tagKey>`, içindeki bir satır satırı, karşılaştırmanın satırları arasındaki sırasıyla `DiffView_<tagKey>.Row_<line>`, tek sütunda değişen bir satırın iki tarafı `Row_<line>_before` ve `Row_<line>_after`, katlanan satırların satırı ilk satırının sırasıyla `DiffView_<tagKey>.Fold_<line>`, başlıkların satırı `DiffView_<tagKey>.Header_titles`, bir satırın altındaki işaretin mesajı tarafına göre `DiffView_<tagKey>.Note_<line>_before` ya da `Note_<line>_after`, eylemleri de birden başlayarak `NoteAction_<line>_<side>_<n>` olur. Açılan bir satır kaç satır tuttuğuyla `DiffView` olayı `expand`, tuşlarla gidilen bir değişiklik sırasıyla `change` olarak bildirilir. Metinlerden hiçbir şey bildirilmez.

> `PantrixDiffView` for a comparison its caller made: what a document means compared rather than its lines, or `diffLines`' lines made away from the screen, or marked by the screen.
Çağıranının yaptığı bir karşılaştırma için `PantrixDiffView`: satırlarının değil bir belgenin anlamının karşılaştırması, `diffLines`'ın ekranın dışında yapılmış satırları ya da ekranın işaretlediği satırlar.

> the comparison's lines, in the order the texts have them; the changes are the runs of lines that are not `DiffKind.Unchanged`. A line's marks, `DiffLine.beforeMark` and `DiffLine.afterMark`, are drawn with it.
Karşılaştırmanın satırları, metinlerin onları tuttuğu sırayla; değişiklikler `DiffKind.Unchanged` olmayan satırların dizileridir. Bir satırın işaretleri, `DiffLine.beforeMark` ve `DiffLine.afterMark`, onunla birlikte çizilir.

> how the two texts are set out.
İki metnin nasıl dizildiği.

> how many unchanged lines stand before and after each change before the rest fold; null folds none.
Kalanı katlanmadan önce her değişikliğin önünde ve ardında kaç değişmeyen satır durduğu; null hiçbirini katlamaz.

> whether a line too long for its column goes on under itself.
Sütununa fazla uzun gelen satırın kendi altında sürüp sürmediği.

> whether each line carries its number in its text.
Her satırın kendi metnindeki numarasını taşıyıp taşımadığı.

> whether what the lines say can be selected and copied by the system's own means.
Satırların yazdığının seçilip sistemin kendi yoluyla kopyalanıp kopyalanamadığı.

> what colours the tokens of the unchanged lines; it reads each text's lines in their order.
Değişmeyen satırların belirteçlerini ne boyadığı; her metnin satırlarını sırayla okur.

> the name of the text before, over its column.
Önceki metnin adı, sütununun üstünde.

> this call's own style: over every enclosing one and under the density.
Bu çağrının kendi stili: kapsayan her stilin üstünde, yoğunluğun altında.

> this view's own colours, where they are not the theme's.
Bu görünümün, temanınkiler olmadığı yerdeki kendi renkleri.

> the view's automation key, as the other overload has it.
Görünümün otomasyon anahtarı, öteki biçimdeki gibi.

> How a `PantrixDiffView` sets the two texts out.
Bir `PantrixDiffView`'in iki metni nasıl dizdiği.

> Side by side where the view is as wide as the window's medium breakpoint or wider, in one column below it.
Görünüm en az pencerenin medium eşiği kadar genişse yan yana, altında tek sütunda.

> The text before in one column and the text after beside it, each line across from the one standing for it.
Önceki metin bir sütunda, sonraki yanında; her satır, onun yerini tutan satırın karşısında.

> One column: each change's lines of the text before, and under them its lines of the text after.
Tek sütun: her değişikliğin önceki metindeki satırları, altlarında sonraki metindeki satırları.
