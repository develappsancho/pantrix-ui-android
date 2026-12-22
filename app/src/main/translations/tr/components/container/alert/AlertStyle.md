# components/container/alert/AlertStyle.kt

> `PantrixAlert`'s geometry: its corners, the room around what it holds and between its parts, and the two lines its variants draw, an edge all the way round or a bar down the leading edge.
`PantrixAlert`'in geometrisi: köşeleri, içindekilerin çevresindeki ve parçalarının arasındaki boşluk, bir de çizimlerinin çektiği iki çizgi, yani çepeçevre bir kenar ya da baş kenar boyunca bir çubuk.

> The room follows the density; the corners and the lines do not: they are not air. An alert's colours are not part of its style: they come from its `AlertTone` and its `AlertVariant`, and from `AlertColors` where an alert has its own.
Boşluk yoğunlukla ölçeklenir; köşeler ve çizgiler ölçeklenmez: onlar hava değildir. Bir alert'in renkleri stilinin parçası değildir: `AlertTone`'undan ve `AlertVariant`'ından, kendi renkleri olan bir alert'te ise `AlertColors`'tan gelir.

> The alert's corners: medium.
Alert'in köşeleri: orta.

> The room between the alert's edge and what it holds: 12dp.
Alert'in kenarı ile içindekiler arasındaki boşluk: 12dp.

> The room between the icon and the text, and between the text and the close button: 8dp.
İkon ile metin arasındaki ve metin ile kapatma düğmesi arasındaki boşluk: 8dp.

> How thick the edge of `AlertVariant.Outline` is: 1dp.
`AlertVariant.Outline`'ın kenarının kalınlığı: 1dp.

> How wide the bar of `AlertVariant.Accent` is: 4dp.
`AlertVariant.Accent`'in çubuğunun genişliği: 4dp.

> The room between the alert's start and end edges and what it holds, where it is not `padding`: unspecified in the preset, which takes `padding`.
Alert'in baş ve son kenarlarıyla içindekiler arasındaki boşluk, `padding` değilse: hazır ayarda belirtilmemiştir, bu da `padding`'i alır.

> The room between the alert's top and bottom edges and what it holds, where it is not `padding`: unspecified in the preset, which takes `padding`.
Alert'in üst ve alt kenarlarıyla içindekiler arasındaki boşluk, `padding` değilse: hazır ayarda belirtilmemiştir, bu da `padding`'i alır.

> How large the icon is, and how tall the text's first line, which the icon and the close button stand on: unspecified in the preset, which takes an icon's own size (`IconStyle`), the icon size scale's largest step. An alert in a small type takes a smaller step. It is a mark and not air: the density leaves it as it is.
İkonun ne kadar büyük olduğu ve ikonla kapatma düğmesinin üzerinde durduğu, metnin ilk satırının ne kadar yüksek olduğu: hazır stilde belirsiz; bu da bir ikonun kendi boyutunu (`IconStyle`), ikon boyutu ölçeğinin en büyük adımını alır. Küçük bir yazıdaki alert daha küçük bir adım alır. Boşluk değil bir işarettir: yoğunluk onu olduğu gibi bırakır.

> What `PantrixAlert` is painted with, for an alert that does not take its tone's colours: a colour that is set is used, and one that is left out stays the tone's.
Tonunun renklerini almayan bir `PantrixAlert`'in boyandığı renkler: verilen renk kullanılır, verilmeyen tonunki kalır.

> A tone still gives an alert its icon and the way it is announced: only what it is painted in changes.
Alert'in ikonu ve duyurulma biçimi yine tonundan gelir: değişen yalnızca neyle boyandığıdır.

> A fill given here that is a role's own brings the colour the theme pairs with it, for what is written on it and for the icon and the lines, unless those are given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen dolgu bir rolün kendi dolgusuysa, temanın onunla eşleştirdiği rengi getirir: üstüne yazılanlar için de, ikon ve çizgiler için de, bunlar da ayrıca verilmediği sürece. Hiçbir rolde olmayan bir dolgu ise getirmez: üstünde okunan rengi çağıran verir.

> The alert's fill. The `container` of its tone's role; none in `AlertVariant.Outline`, which shows what the alert stands on.
Alert'in dolgusu. Tonunun rolünün `container`'ıdır; `AlertVariant.Outline`'da yoktur: o, alert'in üstünde durduğu şeyi gösterir.

> The title and the message, what the action is drawn in unless it has a colour of its own, and the close button's cross: the colour that reads on `container`. The `onContainer` of its tone's role. None in `AlertVariant.Outline`, where the alert has no fill: its text is drawn as a text is where the alert stands, `textPrimary` on the page and the content colour of a fill around it.
Başlığın, mesajın, kapatma düğmesindeki çarpının ve kendi rengi yoksa eylemin rengi: `container` üstünde okunan renk. Tonunun rolünün `onContainer`'ıdır. Alert'in dolgusu olmayan `AlertVariant.Outline`'da yoktur: metni, alert'in durduğu yerdeki herhangi bir metin gibi çizilir; sayfada `textPrimary` ile, çevresindeki bir dolgunun üstünde o dolgunun içerik rengiyle.

> What marks the tone: the icon, the edge of `AlertVariant.Outline` unless `border` is given, and the bar of `AlertVariant.Accent`. The `color` of its tone's role.
Tonu işaretleyen: ikon, `border` verilmedikçe `AlertVariant.Outline`'ın kenarı ve `AlertVariant.Accent`'in çubuğu. Tonunun rolünün `color`'ı.

> The edge all the way round the alert, at the style's `borderWidth`, where it is not the icon's colour: an alert of any variant given one draws it, over its fill and beside the bar of `AlertVariant.Accent`. Left out, `AlertVariant.Outline`'s edge is `accent` and the other two variants draw none.
Alert'in çevresini saran kenar, stilin `borderWidth` kalınlığında, ikonun renginde değilse: bir renk verilen her biçimdeki alert onu çizer, dolgusunun üstünde ve `AlertVariant.Accent`'in çubuğunun yanında. Verilmezse `AlertVariant.Outline`'ın kenarı `accent`'tir, öteki iki biçim kenar çizmez.

> The title, where it is written in a colour of its own: `content` unless given. A design that sets its titles in the page's darkest text over a quieter message gives that colour.
Kendi renginde yazıldığı yerde başlık: verilmezse `content`. Başlıklarını daha sessiz bir mesajın üstünde sayfanın en koyu metninde yazan bir tasarım o rengi verir.
