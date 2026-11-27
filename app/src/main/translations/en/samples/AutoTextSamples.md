# samples/AutoTextSamples.kt

> Yerine sığan metin
Text that fits its room

> Aynı ad, giderek daralan üç yerde, `title` stiliyle. Yeri yettiği sürece metin stilinin boyutundadır. Yetmeyince tek satırda, bütünü görünecek en büyük boyuta iner. En küçük boyutunda, temanın `footnote` boyutunda da sığmazsa küçülmeyi bırakır ve sığmayan kısmı üç noktayla kesilir.
The same name three times, each with less room than the one before, in the `title` style. While it has room enough, the text is as large as its style says. When it has not, it goes down, on one line, to the largest size in which all of it is in view. If it still does not fit at its smallest size, the theme's `footnote` size, it stops shrinking, and what does not fit is cut with an ellipsis.

> Yeri metne `modifier` verir: burada bir genişlik. Gri zemin o yeri gösterir.
The text gets its room from `modifier`: here a width. The grey ground shows that room.

> "Selim Karaosmanoğlu"
"Selim Karaosmanoğlu"

> ",00 TL"
",00 TL"

> "Hane ekle"
"Add digit"

> "Hane sil"
"Delete digit"

> "Kredi kartı ekstreniz kesildi: son ödeme tarihi ayın yirmi sekizi"
"Your credit card statement is ready: pay by the twenty-eighth"

> "Bir tasarım sistemi, aynı kararı her ekranda yeniden vermemek için vardır: bir kez verilir, her "
"A design system exists so that the same decision is not made again on every screen: it is made once "

> "yerde aynı görünür."
"and looks the same everywhere."

> "Sabiha Gökçen Uluslararası Havalimanı"
"Sabiha Gökçen International Airport"

> "Bu ayki ciro"
"Revenue this month"

> "1.284.500,75 TL"
"1.284.500,75 TL"

> "Sipariş"
"Orders"

> Tek satırda küçülen bakiye
A balance that shrinks on one line

> En büyük stilde bir bakiye. "Hane ekle" tutarı uzatır: tutar satıra sığdığı sürece stilinin boyutundadır, sığmayınca tek satırda kalacak kadar küçülür; "Hane sil" ile yeniden büyür. Altındaki soluk satır aynı metnin küçülmeyen hâlidir, bir `PantrixText`: sığmayınca kesilir.
A balance in the largest style. "Add digit" makes the amount longer: the amount is as large as its style says while it fits the line, and when it does not, it gets as small as it takes to stay on one line; "Delete digit" lets it grow back. The pale line under it is the same text without the shrinking, a `PantrixText`: it is cut when it does not fit.

> Kuruş ve para birimi tutarın yarı boyutundadır. Boyutları `em` ile verildi: çevresindeki yazının payıdır, tutar küçülünce onunla birlikte küçülür ve her boyutta yarısı kadar kalır.
The decimal part and the currency are half the amount's size. Their size is given in `em`: it is a share of the text around it, so it shrinks with the amount when the amount shrinks, and stays half of it at every size.

> En çok iki satırda bir başlık
A heading on two lines at the most

> En çok iki satıra sığdırılan bir başlık: `maxLines = 2`. Metin önce iki satıra bölünür; iki satır yetmeyince küçülür ve satır aralığı da yazıyla birlikte daralır. `minFontSize` temanın `body` boyutudur: başlık ondan küçük yazılmaz, orada da sığmazsa üç noktayla kesilir.
A heading fitted to two lines at the most: `maxLines = 2`. The text first wraps onto two lines; when two lines are not enough it is set smaller, and its lines come as much closer. `minFontSize` is the theme's `body` size: the heading is never set smaller than that, and if it still does not fit there it is cut with an ellipsis.

> Küçülse de bir başlıktır: `role = TextRole.Heading(level = 2)` ekran okuyucuya öyle bildirilir. Sütun en fazla 420dp genişliğindedir, başlık onu doldurur.
It is a heading even when it shrinks: with `role = TextRole.Heading(level = 2)` a screen reader is told so. The column is 420dp wide at the most, and the heading fills it.

> Kutusuna sığan paragraf
A paragraph that fits its box

> Yüksekliği belli bir kutuya sığdırılan bir paragraf. `maxLines = Int.MAX_VALUE` satır sayısını kutunun yüksekliğine bırakır: metin, stilinin boyutunu aşmadan, 96dp'lik kutunun genişliğine ve yüksekliğine birlikte sığacak en büyük boyutta yazılır. Telefonu çevir ya da bölünmüş ekranda pencereyi daralt: kutu daraldıkça yazı küçülür.
A paragraph fitted to a box of a set height. `maxLines = Int.MAX_VALUE` leaves the lines to the box's height: the text is set in the largest size that fits the 96dp box in width and in height at once, and never larger than its style's size. Turn the phone, or narrow the window in split screen: the text gets smaller as the box gets narrower.

> Kutunun zemini ve iç boşluğu metnin kendi `modifier`'ındadır; metin, boşluktan kalan yere sığdırılır.
The box's ground and its padding are in the text's own `modifier`; the text is fitted to the room the padding leaves.

> En küçük boyut
The smallest size

> Aynı metin, aynı 200dp'lik yerde üç kez; yalnızca `minFontSize` farklı. Metin o boyuta inince küçülmeyi bırakır: en küçük boyut ne kadar küçükse metin o kadar küçülebilir ve o kadar çoğu görünür.
The same text three times, in the same 200dp room; only `minFontSize` differs. The text stops shrinking when it gets down to that size: the smaller the smallest size, the further the text can shrink and the more of it is in view.

> İlkinin en küçük boyutu `16.sp`'dir. İkincisine verilmedi: temanın `footnote` boyutudur. Üçüncüsününki `0.4.em`: `em` stilin kendi boyutunun payıdır, burada `title` boyutunun onda dördü.
The first one's smallest size is `16.sp`. The second is given none: it is the theme's `footnote` size. The third one's is `0.4.em`: `em` is a share of the style's own size, here four tenths of the `title` size.

> Yan yana kutularda, bir dolgunun üstünde
In boxes side by side, on a fill

> Yan yana iki kutuda birer sayı, `headline` stiliyle. Kutular genişliği `weight` ile paylaşır ve her sayı kendi kutusuna sığdırılır: kısa olan stilinin boyutunda kalır, uzun olan küçülür.
A number in each of two boxes side by side, in the `headline` style. The boxes share the width by `weight`, and each number is fitted to its own box: the short one stays as large as its style says, and the long one shrinks.

> Renk verilmedi. `PantrixText` gibi, metin durduğu yerin içerik rengini alır: `primary` ile doldurulmuş kutuda o dolgunun üstünde okunan renkle yazılır.
No colour is given. Like `PantrixText`, the text takes the content colour of where it sits: in the box filled with `primary` it is written in the colour that reads on that fill.

> Görünür kalmak için küçülen metin: bir tutar, bir başlık, bir ad. Yerine sığdığı sürece stilinin boyutundadır; sığmadığında, bütünü görünecek en büyük boyuta iner ve kısaldıkça yeniden büyür.
Text that gets smaller to stay in view: an amount, a title, a name. It is as large as its style says while it fits its room; when it does not, it goes down to the largest size in which all of it is in view, and it grows back as it is shortened.

> Geri kalan her şeyde `PantrixText`'tir: temanın yazı ölçeği, durduğu yerin rengi, ekran okuyucuya söylediği rol.
In everything else it is `PantrixText`: the theme's type scale, the colour of where it sits, the role it tells a screen reader.

> **Tek satır.** Aksi söylenmedikçe metin tek satırdır (`maxLines = 1`) ve verilen genişliğe sığdırılır.
**One line.** The text is one line unless told (`maxLines = 1`), and is fitted to the width it is given.

> **Birden çok satır.** `maxLines` büyütülünce metin önce satırlara bölünür, satırlar yetmeyince küçülür. Küçülen metnin satırları da birbirine o kadar yaklaşır: satır yüksekliği yazının boyutunu izler.
**More than one line.** With a larger `maxLines` the text wraps first, and is set smaller when its lines run out. The lines of a text that is set smaller are as much closer: the line height follows the text's size.

> **Kutusuna sığan metin.** `maxLines = Int.MAX_VALUE` satır sayısını yüksekliğe bırakır: metin verilen genişliğe ve yüksekliğe birlikte sığdırılır.
**Text that fits its box.** `maxLines = Int.MAX_VALUE` leaves the lines to the height: the text is fitted to the width and the height it is given, both at once.

> **En küçük boyut.** Metin `minFontSize`'a inince küçülmeyi bırakır ve sığmayan kısmı `overflow`'un dediği gibi kesilir. Verilmezse temanın `footnote` boyutudur; `sp` ile ya da stilin boyutunun payı olarak `em` ile verilir.
**The smallest size.** At `minFontSize` the text stops shrinking, and what does not fit is cut as `overflow` says. It is the theme's `footnote` size unless given; it is given in `sp`, or in `em` as a share of the style's size.

> **Sığacağı yer.** Metne bir genişlik verilmelidir: `fillMaxWidth()`, bir `weight` ya da bir boyut; satır sayısı serbestse bir yükseklik de. Önüne istediği kadar genişlik konan metin hiç küçülmez.
**A room to fit.** The text has to be given a width: `fillMaxWidth()`, a `weight` or a size; and a height too, where it may take any number of lines. A text that is offered all the width it wants never shrinks.

> **Biçimli metin.** `AnnotatedString` alan ikinci bir `PantrixAutoText` vardır. Bir parçanın `em` ile verilen boyutu metinle birlikte küçülür; `sp` ile verilen olduğu gibi kalır.
**Styled text.** There is a second `PantrixAutoText`, which takes an `AnnotatedString`. A span's size given in `em` shrinks with the text; one given in `sp` is kept as it is.

> **İlk karede.** Boyut metin yerleştirilirken bulunur: metin ilk karede de sığmış hâliyle çizilir.
**In the first frame.** The size is found while the text is laid out: the first frame already shows the text fitted.

> **Otomasyon.** `tagKey` verilen metin `AutoText_<tagKey>` etiketini taşır. Anahtar verilmeyen metin etiketlenmez.
**Automation.** A text that is given a `tagKey` carries the tag `AutoText_<tagKey>`. A text without a key is not tagged.
