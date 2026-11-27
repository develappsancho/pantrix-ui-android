# components/data/codeeditor/CodeHighlighter.kt

> Reads the code of a language a line at a time and says what each run of a line is, for a code editor to colour it by.
Bir dilin kodunu satır satır okur ve bir satırın her parçasının ne olduğunu söyler; bir kod editörü de kodu buna göre renklendirir.

> A line is read from the state the line before it ended in: inside a comment of several lines, inside a string, in a table of a file that has tables, whatever the language carries from one line to the next. The first line is read from `initialState`. The editor keeps the state each line ended in, and reads a line again only when the line changed or the state before it did: after an edit it reads on from the edited line until a line ends in the state it ended in before, and keeps what follows as it was.
Bir satır, ondan önceki satırın bittiği durumdan okunur: birkaç satırlık bir yorumun içinde, bir metin değerinin içinde, tabloları olan bir dosyanın bir tablosunda; dilin bir satırdan ötekine taşıdığı her neyse. İlk satır `initialState`'ten okunur. Editör her satırın bittiği durumu tutar ve bir satırı yalnızca satırın kendisi ya da ondan önceki durum değiştiyse yeniden okur: bir değişiklikten sonra, değişen satırdan başlayarak, bir satır önceden bittiği durumda bitene kadar okur ve ardından geleni olduğu gibi bırakır.

> States are told apart by `equals`: a state is a value, an enum, an object or a data class, and two states that read the next line alike are equal. A state that holds more than the next line needs, a count of the lines read or the text of the line, is never equal to the one before, and an edit is then read on to the text's end.
Durumlar `equals` ile ayırt edilir: bir durum bir değerdir, bir enum, bir object ya da bir data class; sonraki satırın aynı okunmasını sağlayan iki durum eşittir. Sonraki satırın gerektirdiğinden fazlasını, okunan satırların sayısını ya da satırın metnini tutan bir durum öncekine hiçbir zaman eşit olmaz; o zaman bir değişiklikten sonra metnin sonuna kadar okunur.

> The editor reads the lines away from the main thread, some thousands at a time from the first, and a line that comes on the screen before its turn is read from `initialState` until its turn comes. `highlight` is called from any thread, and keeps nothing from one call to the next: what one line hands the next is in the state.
Editör satırları ana iş parçacığının dışında, ilk satırdan başlayarak birkaç binlik gruplar hâlinde okur; sırası gelmeden ekrana gelen bir satır, sırası gelene kadar `initialState`'ten okunur. `highlight` herhangi bir iş parçacığından çağrılır ve bir çağrıdan ötekine hiçbir şey tutmaz: bir satırın sonrakine verdiği, durumdadır.

> The state the first line is read from.
İlk satırın okunduğu durum.

> the line, without the line feed that ends it, and whole however long it is.
Satır; onu bitiren satır besleme olmadan ve ne kadar uzun olursa olsun bütün olarak.

> the state the line before ended in, or `initialState` for the first line.
Önceki satırın bittiği durum; ilk satır için `initialState`.

> The runs of `line` that have a colour, and the state the line ends in.
`line`'ın rengi olan parçaları ve satırın bittiği durum.

> What a `CodeHighlighter` read in a line: the runs that have a colour, and the state the line ends in.
Bir `CodeHighlighter`'ın bir satırda okuduğu: rengi olan parçalar ve satırın bittiği durum.

> The runs of the line that have a colour, placed by the line's own characters. Where two lie over the same characters the later one colours them.
Satırın rengi olan parçaları; yerleri satırın kendi karakterleriyle sayılır. İki parça aynı karakterlerin üstündeyse sonra gelen boyar.

> What the line hands the next.
Satırın sonrakine verdiği.
