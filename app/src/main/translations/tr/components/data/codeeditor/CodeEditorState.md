# components/data/codeeditor/CodeEditorState.kt

> What a code editor holds: its text, its selection, and the steps the text went through, to be undone and made again.
Bir kod editörünün tuttukları: metni, seçimi ve metnin geçtiği, geri alınacak ve yinelenecek adımlar.

> The text is kept a line at a time, in chunks of lines, so that a keystroke in a text of many megabytes costs the lines of one chunk and not the whole text. `text` is the whole of it, made when it is asked for and kept until the next change: a screen that reads it on every change of a long text listens to `revision` instead, and reads `text` once the typing has paused.
Metin satır satır, satır öbekleri hâlinde tutulur; böylece megabaytlarca bir metinde bir tuş basışı metnin tamamına değil, bir öbeğin satırlarına mal olur. `text` metnin tamamıdır; istendiğinde kurulur ve bir sonraki değişikliğe kadar tutulur: uzun bir metnin her değişikliğinde onu okuyacak bir ekran bunun yerine `revision`'ı dinler ve `text`'i yazma durunca okur.

> A place in the text counts its characters from nought. A line ends at a line feed, and every line feed starts a line: a text that ends with one has an empty line after it. A carriage return, alone or before a line feed, is kept as a line feed, in the text the state starts with and in every text put in later.
Metindeki bir yer, metnin karakterleri sıfırdan sayılarak verilir. Bir satır bir satır beslemede biter ve her satır besleme yeni bir satır başlatır: satır beslemeyle biten bir metnin ardında boş bir satır vardır. Tek başına ya da bir satır beslemenin önünde duran satır başı, durumun başladığı metinde de sonradan konan her metinde de satır besleme olarak tutulur.

> Every change of the text is a step of its history, undone by `undo` and made again by `redo`. Typing is undone a word at a time, and so are characters taken out a key at a time; `edit` makes one step of any number of changes.
Metnin her değişikliği geçmişinin bir adımıdır; `undo` onu geri alır, `redo` yineler. Yazılan sözcük sözcük geri alınır, tuş tuş silinen karakterler de öyle; `edit` istenen sayıda değişikliği tek bir adımda yapar.

> Create it with `rememberCodeEditorState`.
Onu `rememberCodeEditorState` ile oluştur.

> the text the editor starts with.
Editörün başladığı metin.

> where the selection starts: the caret at the text's start by default.
Seçimin başladığı yer: verilmezse imleç metnin başındadır.

> How many times the text has changed since the state was made: by typing, by `edit` and the calls made with it, by `undo` and `redo`. A selection that moves does not count. It is what a screen listens to where it does something after each change, and reads `text` only then.
Durum kurulduğundan bu yana metnin kaç kez değiştiği: yazarak, `edit` ve onunla yapılan çağrılarla, `undo` ve `redo` ile. Yer değiştiren bir seçim sayılmaz. Her değişiklikten sonra bir şey yapan ekranın dinlediği budur; `text`'i de ancak o zaman okur.

> How many lines the text has: one at least, for a text of nothing.
Metnin kaç satırı olduğu: boş bir metin için de en az bir.

> How many characters the text has, its line feeds among them.
Metnin, satır beslemeleri de içinde olmak üzere, kaç karakteri olduğu.

> The whole text, its lines joined by line feeds.
Metnin tamamı; satırları satır beslemelerle birleştirilmiş.

> The selection: from `TextRange.start`, where it was started, to `TextRange.end`, where the caret is. The two are one place where nothing is selected, and the start is after the end in a selection made backwards. A place outside the text is set as the text's nearest end.
Seçim: başlatıldığı yer olan `TextRange.start`'tan imlecin bulunduğu `TextRange.end`'e kadar. Hiçbir şey seçili değilken ikisi aynı yerdir; geriye doğru yapılan bir seçimde başlangıç sondan sonradır. Metnin dışındaki bir yer, metnin en yakın ucu olarak ayarlanır.

> Whether there is a step of the text to undo.
Metnin geri alınacak bir adımı olup olmadığı.

> Whether there is an undone step to make again.
Geri alınmış, yinelenecek bir adım olup olmadığı.

> The editor's find bar: whether it is open, what it looks for, and what it puts in place of a match.
Editörün bul çubuğu: açık olup olmadığı, neyi aradığı ve bir eşleşmenin yerine ne koyduğu.

> Scrolls the editor that shows this state so that `lines`, counted from nought, are on its screen, as little as that takes, and the first of them at the top where they are more than the screen holds. An empty range shows the line at its first: where a difference of a comparison has no lines on one side, the line it would come before. Lines past the text's end are its last.
Bu durumu gösteren editörü, sıfırdan sayılan `lines` ekranında olacak kadar az kaydırır; satırlar ekranın aldığından fazlaysa ilki üstte durur. Boş bir aralık ilk yerindeki satırı gösterir: bir karşılaştırmanın farkının bir yanda satırı yoksa, önüne geleceği satırı. Metnin sonundan öteki satırlar metnin son satırıdır.

> The caret and the selection stay where they are: a comparison that goes from one difference to the next shows each, marked on its lines, and moves nothing of the reader's.
İmleç ve seçim yerinde kalır: bir farktan ötekine geçen bir karşılaştırma her farkı satırlarında işaretli gösterir ve okuyanın hiçbir şeyini taşımaz.

> An editor that is not laid out yet brings the lines on once it is.
Henüz yerleşmemiş bir editör satırları yerleşince getirir.

> The line at `index`, counted from nought, without the line feed that ends it.
Sıfırdan sayılarak `index` sırasındaki satır; onu bitiren satır besleme olmadan.

> `IllegalArgumentException` when the text has no such line.
`IllegalArgumentException`, metnin böyle bir satırı yoksa.

> The place of the first character of the line at `index`, counted from nought: with `lineOf`, how a line and a column that a check reports become a place in the text, and back.
Sıfırdan sayılarak `index` sırasındaki satırın ilk karakterinin yeri: `lineOf` ile birlikte, bir denetimin bildirdiği satırı ve sütunu metindeki bir yere, o yeri de yeniden satıra ve sütuna çevirmenin yolu.

> The place, counted from nought, of the line that `offset` is on. The place at a line's end, before its line feed, is on that line; the one after the line feed is on the next.
`offset`'in bulunduğu satırın sıfırdan sayılan yeri. Bir satırın sonundaki, satır beslemesinden önceki yer o satırdadır; satır beslemeden sonraki yer bir sonraki satırdadır.

> `IllegalArgumentException` when `offset` is outside the text.
`IllegalArgumentException`, `offset` metnin dışındaysa.

> Takes out the characters from `start` up to `end` and puts `text` in their place, as one step of the history. The selection moves with the text around it, as `CodeEditorBuffer.replace` moves it.
`start`'tan `end`'e kadarki karakterleri çıkarır ve yerlerine `text`'i koyar; geçmişin tek bir adımı olarak. Seçim, `CodeEditorBuffer.replace`'in kaydırdığı gibi, çevresindeki metinle birlikte kayar.

> `IllegalArgumentException` when the range is outside the text.
`IllegalArgumentException`, aralık metnin dışındaysa.

> Puts `text` in place of the whole text, as one step of the history: a text that was made from this one, as a formatter makes one, is undone as the user's own changes are. The caret stays at the place it was at, or at the new text's end where that is shorter.
Metnin tamamının yerine `text`'i koyar; geçmişin tek bir adımı olarak: bir biçimlendiricinin yaptığı gibi bundan üretilmiş bir metin, kullanıcının kendi değişiklikleri gibi geri alınır. İmleç bulunduğu yerde kalır; yeni metin daha kısaysa onun sonuna gider.

> Makes the changes `block` makes, as one step of the history: a fix of several places is undone at once.
`block`'un yaptığı değişiklikleri geçmişin tek bir adımı olarak yapar: birkaç yeri düzelten bir düzeltme tek seferde geri alınır.

> A block that changes nothing makes no step, and the selection it sets is the state's all the same.
Hiçbir şeyi değiştirmeyen bir blok adım oluşturmaz; yine de ayarladığı seçim durumun seçimi olur.

> Takes back the last step of the text, and puts the selection back where it was before it.
Metnin son adımını geri alır ve seçimi o adımdan önceki yerine koyar.

> Makes the last step that was undone again, and puts the selection where it was after it.
Geri alınan son adımı yineler ve seçimi o adımdan sonraki yerine koyar.

> A `CodeEditorState` that lasts as long as the screen that made it.
Onu kuran ekran kadar yaşayan bir `CodeEditorState`.

> It is not kept across a process that is brought back: a text of many megabytes does not fit where Android keeps a screen's state. A screen whose text must outlive its process keeps the text itself, as it keeps a file.
Geri getirilen bir süreçte korunmaz: megabaytlarca bir metin, Android'in bir ekranın durumunu tuttuğu yere sığmaz. Metni sürecinden uzun yaşaması gereken bir ekran, bir dosyayı tuttuğu gibi metni kendisi tutar.

> the text the editor starts with. It is read once, when the state is made.
Editörün başladığı metin. Bir kez, durum kurulurken okunur.

> The text of a `CodeEditorState` while `CodeEditorState.edit` changes it: what it holds now, with the changes made so far, and the calls that change it.
`CodeEditorState.edit` onu değiştirirken bir `CodeEditorState`'in metni: şimdiye kadar yapılan değişikliklerle şu an tuttuğu ve onu değiştiren çağrılar.

> Each place a call is given counts the characters of the text as the changes before it left it.
Bir çağrıya verilen her yer, metnin karakterlerini, ondan önceki değişikliklerin bıraktığı hâliyle sayar.

> The selection the state will have after the block: as it was, moved along by each change. Setting it says where it is to be; a place outside the text is set as the text's nearest end.
Durumun bloktan sonra sahip olacağı seçim: olduğu gibi, her değişiklikle birlikte kaydırılmış. Onu ayarlamak nerede olacağını söyler; metnin dışındaki bir yer, metnin en yakın ucu olarak ayarlanır.

> How many lines the text has now.
Metnin şu an kaç satırı olduğu.

> How many characters the text has now, its line feeds among them.
Metnin şu an, satır beslemeleri de içinde olmak üzere, kaç karakteri olduğu.

> The line at `index` as the text is now, without its line feed.
Metnin şu anki hâlinde `index` sırasındaki satır; satır beslemesi olmadan.

> The place of the first character of the line at `index`, as the text is now.
Metnin şu anki hâlinde `index` sırasındaki satırın ilk karakterinin yeri.

> The place of the line that `offset` is on, as the text is now.
Metnin şu anki hâlinde `offset`'in bulunduğu satırın yeri.

> Takes out the characters from `start` up to `end` and puts `text` in their place. A carriage return in `text`, alone or before a line feed, goes in as a line feed.
`start`'tan `end`'e kadarki karakterleri çıkarır ve yerlerine `text`'i koyar. `text`'teki, tek başına ya da bir satır beslemenin önünde duran satır başı, satır besleme olarak girer.

> The selection moves with the text around it: an end of it before `start` stays, one at or after `end` moves by as many characters as the text grew or shrank, and one inside the characters taken out goes to the end of what was put in. A caret at `start` where nothing is taken out ends up after what was put in, as it does when the same text is typed there.
Seçim çevresindeki metinle birlikte kayar: `start`'tan önceki bir ucu yerinde kalır, `end`'de ya da ondan sonraki bir ucu metin ne kadar uzadıysa ya da kısaldıysa o kadar karakter kayar, çıkarılan karakterlerin içindeki bir ucu da konanın sonuna gider. Hiçbir şeyin çıkarılmadığı yerde `start`'taki bir imleç, aynı metin oraya yazıldığında olduğu gibi, konanın ardına geçer.
