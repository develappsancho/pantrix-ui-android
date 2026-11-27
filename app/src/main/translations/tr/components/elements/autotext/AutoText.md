# components/elements/autotext/AutoText.kt

> Text that shrinks to fit the width, the height and the lines it is given and grows back as it is shortened, on one line or several, down to a smallest size.
Kendisine verilen genişliğe, yüksekliğe ve satırlara sığmak için küçülen, kısaldıkça yeniden büyüyen yazı; tek satırda ya da birkaçında, en küçük bir boyuta kadar.

> auto size, autosize, shrink to fit, fit text, responsive text, amount
otomatik boyut, sığdır, küçülen yazı, sığan yazı, duyarlı yazı, tutar

> Text that gets smaller to stay in view: an amount, a title or a name that is read whole in the room it has.
Görünür kalmak için küçülen metin: kendisine verilen yerde bütünüyle okunan bir tutar, bir başlık ya da bir ad.

> The text is as large as its `style` says while it fits. A text too long for its room is set in a smaller size, the largest in which all of it is in view: no wider than the width it is given, no taller than the height, and on no more than `maxLines` lines. It is one line unless told. With more lines the text wraps first, and is set smaller when its lines run out. At `minFontSize` it stops shrinking, and what still does not fit is cut as `overflow` says.
Metin, sığdığı sürece `style`'ın dediği boyuttadır. Yerine sığmayacak kadar uzun metin daha küçük bir boyutta yazılır: bütününün göründüğü en büyük boyutta. Bu boyutta metin verilen genişlikten geniş, verilen yükseklikten yüksek değildir ve `maxLines` satırdan fazla tutmaz. Aksi söylenmedikçe tek satırdır. Birden çok satır verilince metin önce satırlara bölünür, satırlar yetmeyince küçülür. `minFontSize`'a inince küçülmeyi bırakır ve hâlâ sığmayan kısmı `overflow`'un dediği gibi kesilir.

> It needs a room to fit: a width from its parent or its `modifier`, and a height too where it may take any number of lines. A text that is offered all the width there is has room for any line, and is never set smaller.
Metne sığacağı bir yer gerekir: üst öğesinden ya da `modifier`'ından gelen bir genişlik, satır sayısı serbestse bir yükseklik de. Önüne istediği kadar genişlik konan metin her satırı sığdırır ve hiç küçülmez.

> The lines of a text that is set smaller are as much closer: the style's line height follows the size. So do the sizes its spans give in em, and one given in sp is kept. In everything else it is `PantrixText`: the theme's type, the colour of where it sits, and what a screen reader is told of it. The size is found while the text is laid out, so the first frame shows it fitted, and so does every frame in which its room gets narrower, wider or lower. A room that only gets taller is followed a frame later.
Küçülen metnin satırları da birbirine o kadar yaklaşır: stilin satır yüksekliği boyutu izler. Parçalarının em ile verdiği boyutlar da onu izler, sp ile verilen boyut olduğu gibi kalır. Geri kalan her şeyde `PantrixText`'tir: temanın yazı ölçeği, durduğu yerin rengi ve ekran okuyucuya söylenenler. Boyut metin yerleştirilirken bulunur: metin ilk karede de, yerinin daraldığı, genişlediği ya da alçaldığı her karede de sığmış hâliyle görünür. Yeri yalnızca yükseldiğinde metin buna bir kare sonra uyar.

> the text.
Metin.

> the text's modifier: `fillMaxWidth()`, a `weight` or a size gives it the room it is fitted to.
Metnin modifier'ı: metne sığdırılacağı yeri `fillMaxWidth()`, bir `weight` ya da bir boyut verir.

> the style of the text at its largest: a role of the theme's typography, and the base text unless given, `LocalPantrixTextStyle`, as a `PantrixText`'s is. A style whose size is not in sp has no smaller size to be set in, and its text is not shrunk.
Metnin en büyük hâlindeki stili: temanın tipografisinin stillerinden biri. Verilmezse, `PantrixText`'te olduğu gibi, temel yazıdır, `LocalPantrixTextStyle`. Boyutu sp ile verilmeyen bir stilde metnin yazılacağı daha küçük bir boyut yoktur ve metin küçültülmez.

> the smallest the text gets: a size in sp, or one in em, which is a share of the style's own. It is the theme's footnote size unless told. At the style's own size or above it the text never shrinks, and at zero it shrinks until it fits, as far as a 256th of the style's size.
Metnin ineceği en küçük boyut: sp ile ya da stilin kendi boyutunun payı olan em ile verilir. Verilmezse temanın footnote boyutudur. Stilin kendi boyutunda ya da onun üstünde metin hiç küçülmez, sıfırda ise sığana kadar, en çok stilin boyutunun 256'da birine kadar küçülür.

> the text's colour. Unset, it is the style's, or the content colour of where the text sits, or the primary text colour.
Metnin rengi. Verilmezse stilin rengi, metnin durduğu yerin içerik rengi ya da birincil yazı rengidir.

> how the lines are aligned in the text's width.
Satırların metnin genişliği içinde nasıl hizalandığı.

> the most lines the text takes: one unless told. `Int.MAX_VALUE` leaves the lines to the height the text is given.
Metnin en çok kaç satır tutacağı: aksi söylenmedikçe bir. `Int.MAX_VALUE` satır sayısını metne verilen yüksekliğe bırakır.

> the least lines the text is tall, at its largest size.
Metnin, en büyük boyutunda, en az kaç satır yüksekliğinde olacağı.

> how a text that does not fit at its smallest size is cut.
En küçük boyutunda da sığmayan metnin nasıl kesileceği.

> whether the text wraps where its width ends. A text that does not is fitted to its longest line.
Metnin, genişliğinin bittiği yerde satırlara bölünüp bölünmediği. Bölünmeyen metin en uzun satırına göre sığdırılır.

> what the text is, for a screen reader: prose, a heading, a label or decoration.
Metnin ekran okuyucu için ne olduğu: düz yazı, başlık, etiket ya da süs.

> whether the user can select the text and copy it.
Kullanıcının seçip kopyalayabileceği bir metin olup olmadığı.

> called with the text as it is laid out, in the size it is set in.
Metnin, yazıldığı boyutta yerleştirilmiş hâliyle çağrılır.

> the text's automation key: the text is `AutoText_<tagKey>`. Without one it has no tag.
Metnin otomasyon anahtarı: metin `AutoText_<tagKey>` etiketini taşır. Anahtar verilmeyen metin etiketlenmez.

> `PantrixAutoText` for an `AnnotatedString`, with its spans and links, and `inlineContent` for the placeholders it names. A span's size in em follows the text's, and one in sp is kept as it is.
Parçaları ve bağlantılarıyla bir `AnnotatedString` alan `PantrixAutoText`. `inlineContent`, bu metnin adını verdiği yer tutucular içindir. Bir parçanın em ile verilen boyutu metnin boyutunu izler, sp ile verilen olduğu gibi kalır.

> the text, with its spans and links.
metin, aralıkları ve bağlantılarıyla.

> what stands in each placeholder `text` names, by its id.
`text`'in adını verdiği her yer tutucuda, kimliğine göre duran.
