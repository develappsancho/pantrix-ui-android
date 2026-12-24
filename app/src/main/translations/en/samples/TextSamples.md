# samples/TextSamples.kt

> Stil verilmeyen metin
A text given no style

> En az yazılan hâli: yalnızca metin. Stil verilmediği için temanın `label` stilinde, renk verilmediği için temanın `textPrimary` rengiyle yazılır. İkinci satır aynı metnin `label` stili açıkça verilmiş hâlidir: ikisi aynıdır.
The least there is to write: the text alone. Given no style, it is set in the theme's `label` style; given no colour, it is drawn in the theme's `textPrimary` colour. The second line is the same text with the `label` style given outright: the two are the same.

> `label` bir kontrolün etiketinin stilidir. Bir paragrafa `body`, bir başlığa `title` ya da `headline` stilini sen verirsin: üçüncü satır `body` ile yazıldı.
`label` is the style of a control's label. Giving a paragraph `body`, or a heading `title` or `headline`, is up to you: the third line is set in `body`.

> "Siparişin yola çıktı"
"Your order is on its way"

> "display: sayfanın başlığı"
"display: the page's title"

> "headline: bölüm başlığı"
"headline: a section heading"

> "title: kartın, panelin, dialog'un başlığı"
"title: the title of a card, a panel, a dialog"

> "callout: öne çıkan gövde metni, boş bir ekranın açıklaması"
"callout: emphasised body text, the description of an empty screen"

> "body: gövde metni, bir paragraf, bir açıklama"
"body: body text, a paragraph, a description"

> "label: bir kontrolün etiketi, stil verilmeyen metin"
"label: a control's label, a text given no style"

> "footnote: yardımcı metin, bir alanın altındaki açıklama"
"footnote: supporting text, the description under a field"

> "caption: küçük bilgi, bir saat, bir sayaç"
"caption: a small detail, a time, a counter"

> "code: order_id = 8F2A-19C4"
"code: order_id = 8F2A-19C4"

> "Hesap"
"Account"

> "Depolama"
"Storage"

> "%72"
"72%"

> "Depolama alanının yüzde 72'si dolu."
"72 per cent of the storage is full."

> "Plan"
"Plan"

> "Aylık, 50 GB"
"Monthly, 50 GB"

> "Renk verilmedi"
"No colour given"

> "Son güncelleme: 2 dakika önce"
"Last updated: 2 minutes ago"

> "Kart numarası geçersiz"
"Invalid card number"

> "primary dolgusunda"
"On the primary fill"

> "success.container dolgusunda"
"On the success.container fill"

> "Temanın yüzeyinde"
"On the theme's surface"

> "Siparişin kargoya verildi. Teslimat adresine yarın 09:00 ile 18:00 arasında ulaşacak; kurye "
"Your order has been shipped. It will reach the delivery address tomorrow between 09:00 and 18:00; the courier "

> "kapıya gelmeden önce seni arayacak."
"will call you before coming to the door."

> "Dar yer"
"Narrow room"

> "Üçüncü çeyrek yönetim kurulu raporu.pdf"
"Third quarter report for the board.pdf"

> "projeler/pantrix/belgeler/raporlar"
"projects/pantrix/documents/reports"

> "Çay"
"Tea"

> "45,00 TL"
"45,00 TL"

> "Soğuk demlenmiş, tarçınlı ve portakallı filtre kahve"
"Cold-brewed filter coffee with cinnamon and orange"

> "120,00 TL"
"120,00 TL"

> "Başa hizalı"
"Aligned to the start"

> "Ortalanmış"
"Centred"

> "Sona hizalı"
"Aligned to the end"

> "Sipariş numarası"
"Order number"

> "PX-2026-0001-8F2A-19C4"
"PX-2026-0001-8F2A-19C4"

> ",00 TL"
",00 TL"

> "Ödemen "
"On "

> "28 Ekim"
"28 October"

> " tarihinde alınacak. "
" your payment will be taken. "

> "Kartının süresi dolmak üzere."
"Your card is about to expire."

> "Devam ederek "
"By continuing you agree that the "

> "Kullanım koşulları açıldı"
"Terms of use opened"

> "kullanım koşullarını"
"terms of use"

> " kabul etmiş olursun."
" apply."

> "Bir ürün bulmak için "
"To find a product, press the "

> "arama"
"search"

> " düğmesine bas."
" button."

> Yazı ölçeği
Type scale

> Temanın dokuz stili, büyükten küçüğe: her satır kendi stiliyle yazıldı ve o stilin ne için olduğunu söylüyor. Bir stil yazının boyutunu, satır yüksekliğini, ağırlığını ve harf aralığını birlikte taşır.
The theme's nine styles, largest to smallest: each line is set in its own style and says what that style is for. A style carries the type's size, its line height, its weight and its letter spacing together.

> `code` eş aralıklı bir yazıyla yazılır. Stillerin ölçüleri "Tipografi" sayfasında, temadan okunarak yazar.
`code` is set in a monospace face. The styles' metrics are written on the "Typography" page, read from the theme.

> Roller
Roles

> `role` metnin ne olduğunu söyler; nasıl göründüğünü `style` söyler. `TextRole.Heading` metni TalkBack'e başlık olarak bildirir: TalkBack'le başlıktan başlığa gezen kullanıcı ona uğrar. `level` başlığın derinliğidir: 1 sayfanın başlığı, 2 bölümleri. Büyük ve kalın yazılmış ama rolü verilmemiş bir metin TalkBack için düz yazıdır.
`role` says what the text is; `style` says how it looks. `TextRole.Heading` reports the text to TalkBack as a heading: a user who moves from heading to heading with TalkBack stops at it. `level` is the heading's depth: 1 for the page's title, 2 for its sections. A text set large and bold but given no role is plain prose to TalkBack.

> `Paragraph` ve `Label` oldukları gibi okunur. `Decorative` metin TalkBack'ten gizlenir ve sözleri hiç okunmaz: başka bir şeyin zaten söylediğini yineleyen metin içindir. Burada büyük "%72", altındaki cümlenin resmidir; TalkBack yalnızca cümleyi okur.
`Paragraph` and `Label` are read as they are. A `Decorative` text is hidden from TalkBack and its words are never read: it is for text that repeats what something else already says. Here the large "%72" is a picture of the sentence under it; TalkBack reads only the sentence.

> Renk ve durduğu yerin rengi
Colour, and the colour of where it stands

> Renk verilmeyen metin sayfada temanın `textPrimary` rengiyle yazılır. `color` onu değiştirir: ikincil bir bilgiye `textSecondary`, bir hataya `danger` rolünün rengi.
On the page, a text given no colour is drawn in the theme's `textPrimary` colour. `color` changes that: `textSecondary` for a secondary detail, the `danger` role's colour for an error.

> Bir dolgunun üstünde renk yine verilmez. `PantrixSurface` bir rolün rengiyle doldurulunca içindeki metin, o dolgunun üstünde okunan rengi kendiliğinden alır: ilk kutuda `primary.onColor`, ikincisinde `success.onContainer`. Temanın kendi yüzeyi bir dolgu değil, bir zemindir: üçüncü kutudaki metin yine `textPrimary` ile yazılır.
On a fill, still no colour is given. When a `PantrixSurface` is filled with a role's colour, the text inside takes the colour that reads on that fill by itself: `primary.onColor` in the first box, `success.onContainer` in the second. The theme's own surface is not a fill but a ground: the text in the third box is drawn in `textPrimary` again.

> En çok satır ve taşma
Maximum lines and overflow

> Aynı paragraf üç kez, en fazla 320dp genişliğinde bir sütunda. İlki istediği kadar satır tutar. İkincisi `maxLines = 2` ile iki satırda kalır ve sığmayan kısmı üç noktayla biter: `overflow`'un varsayılanı `TextOverflow.Ellipsis`'tir. Üçüncüsü tek satırdır ve `TextOverflow.Clip` ile, üç nokta konmadan kesilir.
The same paragraph three times, in a column at most 320dp wide. The first takes as many lines as it wants. The second stays at two lines with `maxLines = 2`, and what does not fit ends in an ellipsis: the default of `overflow` is `TextOverflow.Ellipsis`. The third is one line and, with `TextOverflow.Clip`, is cut without an ellipsis.

> Ortasından ve başından kesilen metin
A text cut in its middle and at its start

> Tek satırlık bir metin sonundan başka bir yerden de kesilebilir: `TextOverflow.MiddleEllipsis` ortasından keser, dosya adının uzantısı görünür kalır; `TextOverflow.StartEllipsis` başından keser, yolun sonundaki klasör kalır. TalkBack metnin tamamını okur.
A text on one line can be cut elsewhere than at its end: `TextOverflow.MiddleEllipsis` cuts it in the middle, and a file name's extension stays in view; `TextOverflow.StartEllipsis` cuts it at the start, and the folder a path ends in stays. TalkBack reads the whole text.

> Anahtarı kapat: yer genişleyince metinler bütün olarak yazılır.
Turn the switch off: with more room the texts are written whole.

> En az satır
Minimum lines

> `minLines` kısa bir metne de o kadar satırlık yer tutturur. Yan yana duran iki kutunun başlıkları `minLines = 2` ve `maxLines = 2` ile yazıldı: biri tek satıra sığar, öteki iki satırdan uzundur, ama ikisi de iki satır yer tutar. Böylece altlarındaki fiyatlar aynı hizada durur ve kutular aynı boydadır.
`minLines` makes even a short text take the room of that many lines. The titles of the two boxes that stand side by side are set with `minLines = 2` and `maxLines = 2`: one fits on one line and the other is longer than two, but both take two lines of room. So the prices under them line up, and the boxes are the same height.

> Hizalama
Alignment

> `textAlign` satırları metnin kendi genişliği içinde hizalar. Bu yüzden metinlere `fillMaxWidth()` verildi: yalnızca sözleri kadar geniş bir metnin içinde hizalanacak yer yoktur.
`textAlign` aligns the lines within the text's own width. That is why the texts are given `fillMaxWidth()`: a text only as wide as its words has no room to align them in.

> Seçilebilir metin
Selectable text

> `selectable = true` ile kullanıcı metni seçer ve kopyalar. Başka bir yere taşınacak metin içindir: bir sipariş numarası, bir IBAN, bir hata kodu. TalkBack onu öteki metinler gibi okur.
With `selectable = true` the user can select the text and copy it. It is for text that will be taken somewhere else: an order number, an IBAN, an error code. TalkBack reads it as it reads any other text.

> İkinci satırdaki numaraya uzun bas ve seç; üstündeki etiket seçilemez.
Press long on the number on the second line and select it; the label above it cannot be selected.

> Biçimli metin
Styled text

> `AnnotatedString` alan `PantrixText`: tek bir metnin içinde ayrı biçimde parçalar. Stili, rengi, satırları ve rolü düz metindekiyle aynıdır.
The `PantrixText` that takes an `AnnotatedString`: parts styled differently inside one text. Its style, its colour, its lines and its role are the same as a plain text's.

> İlk satırda tutarın kuruşu `0.6.em` ile yazıldı: `em`, çevresindeki yazının boyutunun payıdır. İkinci satırda bir parça kalın, bir parça `danger` rolünün renginde. Üçüncü satırda bir bağlantı var; altı çizilidir, çünkü cümlesinden yalnızca renkle ayrılan bir bağlantıyı renkleri ayırt edemeyen göremez. Bağlantıya bas: uygulamanın snackbar'ı haber verir.
In the first line the decimal part of the amount is set at `0.6.em`: an `em` is a share of the size of the text around it. In the second line one part is bold, and one is in the `danger` role's colour. The third line has a link; it is underlined, because someone who cannot tell colours apart cannot see a link that differs from its sentence by colour alone. Press the link: the app's snackbar reports it.

> Satırın içinde bir ikon
An icon inside the line

> `inlineContent` satırın içine metin olmayan bir şey koyar. Metinde `appendInlineContent` ile bir yer ayrılır; `inlineContent` o yerin anahtarına ne çizileceğini ve ne kadar yer tutacağını söyler. Burada cümlenin ortasında bir ikon var: yazıyla aynı satırda durur.
`inlineContent` puts something that is not text inside the line. A place is kept in the text with `appendInlineContent`; `inlineContent` says, for that place's key, what is drawn there and how much room it takes. Here there is an icon in the middle of the sentence: it stands on the same line as the words.

> `appendInlineContent`'in ikinci değeri o yerin metindeki karşılığıdır: TalkBack ikonu bu sözle okur.
The second value of `appendInlineContent` is what stands for that place in the text: TalkBack reads the icon by this word.

> Temanın yazı ölçeğinde bir metin: bir paragraf, bir başlık, bir etiket. `style` metnin nasıl yazıldığını, `role` TalkBack'in onu ne olarak duyurduğunu söyler: ikisi ayrı şeylerdir ve biri ötekinin yerini tutmaz.
A text in the theme's type scale: a paragraph, a heading, a label. `style` says how the text is set, and `role` what TalkBack announces it as: they are two things, and neither stands in for the other.

> Metin stilinin boyutunda yazılır; yerine sığmayan kısmı kesilir. Sığmak için küçülmesi gereken metin `PantrixAutoText`'tir.
The text is set in the size its style says; what does not fit its room is cut. A text that has to get smaller to fit is `PantrixAutoText`.

> **Yazı ölçeği.** `style` temanın dokuz stilinden birini alır: büyükten küçüğe `display`'den `caption`'a sekiz stil, ve eş aralıklı `code`. Stil verilmeyen metin `label` stilinde yazılır.
**Type scale.** `style` takes one of the theme's nine styles: eight from `display` down to `caption`, largest to smallest, and the monospace `code`. A text given no style is set in the `label` style.

> **Rol.** `role` metnin ne olduğunu söyler: düz yazı (`Paragraph`, varsayılan), başlık (`Heading`), etiket (`Label`) ya da süs (`Decorative`). Başlık gibi yazılmış ama başlık olarak işaretlenmemiş bir metne, TalkBack'le başlıktan başlığa gezen kullanıcı uğramaz.
**Role.** `role` says what the text is: prose (`Paragraph`, the default), a heading (`Heading`), a label (`Label`) or decoration (`Decorative`). A user who moves from heading to heading with TalkBack does not stop at a text that is set like a heading but not marked as one.

> **Renk.** Sırayla: `color`, stilin kendi rengi, metnin durduğu yerin içerik rengi, temanın `textPrimary`'si. Sayfada, bir yüzeyde ve bir kartta metin `textPrimary` ile yazılır; bir dolgunun üstünde, orada okunan rengi kendiliğinden alır.
**Colour.** In order: `color`, the style's own colour, the content colour of where the text stands, the theme's `textPrimary`. On the page, on a surface and on a card a text is drawn in `textPrimary`; on a fill it takes the colour that reads there by itself.

> **Satırlar ve taşma.** `maxLines` metnin en çok, `minLines` en az kaç satır tutacağını söyler. Sığmayan kısım `overflow`'un dediği gibi kesilir: varsayılanı üç noktadır.
**Lines and overflow.** `maxLines` says the most lines the text takes, and `minLines` the least. What does not fit is cut as `overflow` says: with an ellipsis by default.

> **Hizalama.** `textAlign` satırları metnin kendi genişliği içinde hizalar.
**Alignment.** `textAlign` aligns the lines within the text's own width.

> **Seçilebilir metin.** `selectable` ile kullanıcı metni seçer ve kopyalar.
**Selectable text.** With `selectable` the user can select the text and copy it.

> **Biçimli metin.** `AnnotatedString` alan ikinci bir `PantrixText` vardır: bir cümlenin içinde kalın, renkli ya da başka boyda parçalar, bağlantılar, ve `inlineContent` ile satırın içine yerleşen bir ikon.
**Styled text.** There is a second `PantrixText` that takes an `AnnotatedString`: parts of a sentence that are bold, coloured or of another size, links, and an icon placed inside the line with `inlineContent`.

> **Otomasyon.** `tagKey` verilen metin `Text_<tagKey>` etiketini taşır. Anahtar verilmeyen metin etiketlenmez.
**Automation.** A text given a `tagKey` carries the tag `Text_<tagKey>`. A text given no key is not tagged.
