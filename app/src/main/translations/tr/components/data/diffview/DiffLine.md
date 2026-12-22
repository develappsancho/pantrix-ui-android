# components/data/diffview/DiffLine.kt

> One line of a comparison of two texts, as a `PantrixDiffView` shows it: on one row, the line of the text before and the line of the text after that stands for it, or only one of them.
İki metnin karşılaştırmasının bir satırı, bir `PantrixDiffView`'in gösterdiği gibi: bir sırada önceki metnin satırı ve sonraki metinde onun yerini tutan satır, ya da yalnızca biri.

> Each side can carry what is said about it, as a line of a code block does: a finding a review reports on a line a change put in, the line a reader was sent to. An app marks the lines `diffLines` gives it with `copy`.
Her taraf, bir kod bloğunun satırı gibi, kendisi hakkında söyleneni taşıyabilir: bir incelemenin, bir değişikliğin eklediği satırda bildirdiği bulgu, okuyanın yönlendirildiği satır. Uygulama `diffLines`'ın verdiği satırları `copy` ile işaretler.

> What the line is: in both texts, taken out, put in, or written otherwise.
Satırın ne olduğu: iki metinde de var, çıkarılmış, eklenmiş ya da başka yazılmış.

> The line as the text before writes it, without its line feed: null for a line that was put in.
Satır, önceki metnin yazdığı gibi, satır sonu olmadan: eklenmiş bir satır için null.

> The line as the text after writes it: null for a line that was taken out.
Satır, sonraki metnin yazdığı gibi: çıkarılmış bir satır için null.

> The line's number in the text before, from one: null where `before` is.
Satırın önceki metindeki numarası, birden: `before`'un null olduğu yerde null.

> The line's number in the text after: null where `after` is.
Satırın sonraki metindeki numarası: `after`'ın null olduğu yerde null.

> The stretches of `before` that the text after does not have, the changed words of a `DiffKind.Changed` line: each by the characters it starts at and ends before. None by default.
`before`'un sonraki metinde olmayan parçaları, bir `DiffKind.Changed` satırın değişen sözcükleri: her biri başladığı ve bittiği karakterle. Varsayılanı yok.

> The stretches of `after` that the text before does not have.
`after`'ın önceki metinde olmayan parçaları.

> What is said about `before`: drawn as a code block draws a line's mark, a bar down the side's start and the mark's message and its actions under the line, and on an unchanged line its band behind it too. A line that was taken out or put in keeps its side's fill. A marked line is never folded away. Nothing by default.
`before` hakkında söylenen: bir kod bloğunun bir satırın işaretini çizdiği gibi çizilir, tarafın başında bir çubuk, satırın altında işaretin mesajı ve eylemleri, değişmeyen bir satırda arkasında bandı da. Çıkarılan ya da eklenen bir satır kendi tarafının dolgusunu korur. İşaretli bir satır hiç katlanmaz. Varsayılanı yoktur.

> What is said about `after`. In one column an unchanged line is shown once, with its `afterMark`, or its `beforeMark` where it has no other.
`after` hakkında söylenen. Tek sütunda değişmeyen bir satır bir kez gösterilir: `afterMark`'ıyla, başkası yoksa `beforeMark`'ıyla.

> This line with what is given in place of its own: each of `kind`, `before`, `after`, `beforeNumber`, `afterNumber`, `beforeMarks`, `afterMarks`, `beforeMark` and `afterMark` is this line's unless it is given. An app marks the lines of a comparison with it.
Bu satır, verilenler kendisininkilerin yerinde: `kind`, `before`, `after`, `beforeNumber`, `afterNumber`, `beforeMarks`, `afterMarks`, `beforeMark` ve `afterMark`'ın her biri verilmedikçe bu satırınkidir. Uygulama bir karşılaştırmanın satırlarını bununla işaretler.

> the line.
satır.

> What a `DiffLine` is in the comparison of two texts.
Bir `DiffLine`'ın iki metnin karşılaştırmasında ne olduğu.

> The line is in both texts, as it is.
Satır iki metinde de olduğu gibi var.

> The line is in the text before alone: the text after took it out.
Satır yalnızca önceki metinde var: sonraki onu çıkarmış.

> The line is in the text after alone: it was put in.
Satır yalnızca sonraki metinde var: eklenmiş.

> A line of the text before that the text after wrote otherwise: the two stand side by side.
Önceki metnin, sonrakinin başka yazdığı bir satırı: ikisi yan yana durur.

> One change of a comparison: the lines that stand together between two runs of unchanged ones, which a `DiffViewState` scrolls to and shows.
Bir karşılaştırmanın bir değişikliği: iki değişmeyen satır dizisi arasında birlikte duran satırlar; bir `DiffViewState` ona kaydırır ve onu gösterir.

> The place of the change's first line among the comparison's `DiffLine`s.
Değişikliğin ilk satırının karşılaştırmanın `DiffLine`'ları arasındaki sırası.

> How many of those lines the change takes: one for each row of a view that shows the two texts side by side.
Değişikliğin o satırlardan kaçını tuttuğu: iki metni yan yana gösteren bir görünümün her sırası için bir.

> The numbers of the lines of the text before that the change takes out or writes otherwise, from one. Where it takes none, an empty range that starts at the line it comes after: `5..4` for a change that puts lines in after the fourth.
Değişikliğin çıkardığı ya da başka yazdığı önceki metin satırlarının numaraları, birden. Hiçbirini tutmadığı yerde, ardından geldiği satırdan başlayan boş bir aralık: dördüncüden sonra satır ekleyen bir değişiklik için `5..4`.

> The numbers of the lines of the text after that the change puts in or writes otherwise; an empty range where it puts none.
Değişikliğin eklediği ya da başka yazdığı sonraki metin satırlarının numaraları; hiçbirini eklemediği yerde boş bir aralık.

> How many lines of the text before the change takes out, those it writes otherwise among them.
Değişikliğin önceki metinden kaç satır çıkardığı, başka yazdıkları da içinde.

> How many lines of the text after the change puts in, those it writes otherwise among them.
Değişikliğin sonraki metne kaç satır eklediği, başka yazdıkları da içinde.

> The lines of `before` and `after` compared one with another: the shortest edit that makes the one the other, a line at a time, as the `DiffLine`s a `PantrixDiffView` shows.
`before` ve `after`'ın satırları birbiriyle karşılaştırılmış: birini ötekine çeviren en kısa düzenleme, satır satır, bir `PantrixDiffView`'in gösterdiği `DiffLine`'lar olarak.

> The lines that stand between two runs of unchanged ones are a change. Of the lines it takes out and puts in, the ones most alike stand side by side as `DiffKind.Changed` lines, the words that differ marked in each; between those the rest stand side by side from the first, and what one side has more of stands alone, `DiffKind.Removed` or `DiffKind.Added`.
İki değişmeyen satır dizisi arasında duran satırlar bir değişikliktir. Çıkardığı ve eklediği satırlardan en çok benzeyenleri, her birinde farklı sözcükler işaretli, `DiffKind.Changed` satırlar olarak yan yana durur; onların arasında kalanlar baştan başlayarak yan yana durur, bir tarafın fazlası tek başına durur: `DiffKind.Removed` ya da `DiffKind.Added`.

> The edit is Myers'. Its time grows with the length of the texts times how much they differ: two texts of thousands of lines that differ by a few are compared at once, and two that differ in every line take longer. The view that is given two long texts compares them away from the main thread; a screen that compares in its own place, as a model, gives the view what this returns.
Düzenleme Myers'ınkidir. Süresi metinlerin uzunluğu çarpı ne kadar farklı oldukları kadar büyür: birkaç satırla ayrılan binlerce satırlık iki metin hemen karşılaştırılır, her satırında ayrılan ikisi daha uzun sürer. İki uzun metin verilen görünüm onları ana iş parçacığının dışında karşılaştırır; kendi yerinde, bir model olarak karşılaştıran bir ekran görünüme bunun döndürdüğünü verir.

> the text before, a line to each line feed; a carriage return before one is no part of the line, and a line feed at the text's end starts no line after it.
Önceki metin, her satır sonu bir satır; bir satır sonundan önceki satır başı satırın parçası değildir, metnin sonundaki satır sonu da ardından bir satır başlatmaz.

> the text after.
Sonraki metin.

> whether two lines that differ only in their spaces are the same: at their ends, and in how many stand together between their words. Each is shown as it is written all the same, and a changed line marks no space.
Yalnızca boşluklarında ayrılan iki satırın aynı olup olmadığı: uçlarında ve sözcükleri arasında kaç boşluğun birlikte durduğunda. Her biri yine yazıldığı gibi gösterilir, değişen bir satır hiçbir boşluğu işaretlemez.

> the lines, in the order the texts have them.
Satırlar, metinlerin onları tuttuğu sırayla.
