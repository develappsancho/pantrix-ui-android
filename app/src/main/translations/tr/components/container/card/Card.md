# components/container/card/Card.kt

> A container for one subject, with header, media and footer slots; one button when it has an onClick.
Tek bir konu için bir kap: başlık, görsel ve alt bilgi yerleriyle; onClick'i olunca tek bir düğmedir.

> panel, tile, container, content card, clickable card
kart, panel, kutucuk, kap, içerik kartı, tıklanabilir kart

> A container for one subject: a header, a body and actions on a surface of their own, with media edge to edge above them.
Tek bir konuyu toplayan kapsayıcı: kendi yüzeyinde bir başlık, bir gövde ve eylemler, üstlerinde kenardan kenara duran bir görsel.

> Given `onClick`, the whole card is one button. That is the accessible way to build a card that opens something: a screen reader announces one target, with the card's text or its `contentDescription`, rather than leaving the user to find which of the card's children is the real link. A button in the `footer` keeps its own press.
`onClick` verilen kartın tamamı tek bir düğmedir. Bir şey açan bir kartı kurmanın erişilebilir yolu budur: ekran okuyucu tek bir hedef duyurur, kartın yazısıyla ya da `contentDescription`'ıyla; kartın çocuklarından hangisinin gerçek bağlantı olduğunu bulmak kullanıcıya bırakılmaz. `footer`'daki bir düğme kendi basışını korur.

> On the theme's surface, where an elevated and an outlined card stand, the card gives what it holds no colour: each child draws in its own default, a text in `textPrimary`. A `CardVariant.Filled` card, and one given a role's colour as its fill, gives the colour that reads on that fill. A card that cannot be pressed, one with `onClick` and `enabled` false, gives its content the disabled colour instead, so its text and icons say that it cannot; a child that sets a colour of its own keeps it.
Temanın yüzeyi üstünde, yani yükseltilmiş ve kenarlı kartın durduğu yerde, kart içindekilere renk vermez: her çocuk kendi varsayılanıyla çizilir, bir metin `textPrimary` ile. Bir `CardVariant.Filled` kart ve dolgu olarak bir rolün rengi verilen kart, o dolguda okunan rengi verir. Basılamayan bir kart, yani `onClick`'i olan ve `enabled`'ı false olan kart, içeriğine bunun yerine devre dışı rengi verir; böylece yazısı ve ikonları basılamadığını söyler. Kendi rengini veren bir çocuk o rengi korur.

> A card is as wide as its widest part, whether or not it has a footer. Given a width, usually with `fillMaxWidth()`, its media spans it and its footer reaches its end edge. Given a height, as the cards of a row are given the height of the tallest with `fillMaxHeight()`, its body fills it: the footer stands at the card's foot, and a child of the body given `Modifier.weight(1f)` takes the room between, with what follows it at the bottom.
Kart, eylemleri olsun olmasın, en geniş parçası kadar geniştir. Genişlik verildiğinde, çoğunlukla `fillMaxWidth()` ile, görseli o genişliğe yayılır ve eylemleri bitiş kenarına yaslanır. Yükseklik verildiğinde, bir satırın kartlarına `fillMaxHeight()` ile en uzununun boyu verildiği gibi, gövdesi onu doldurur: eylemleri kartın dibinde durur, gövdede `Modifier.weight(1f)` verilen bir çocuk aradaki yeri alır ve ondan sonra gelenler en altta kalır.

> the card's modifier.
Kartın modifier'ı.

> how the card stands off what it sits on: its fill, its shadow and its edge.
Kartın durduğu yerden nasıl ayrıldığı: dolgusu, gölgesi ve kenarı.

> when given, the whole card becomes one button, and a click is reported as a `Card` event that carries the variant.
Verildiğinde kartın tamamı tek bir düğme olur ve bir basış, varyantı taşıyan bir `Card` olayı olarak bildirilir.

> whether a card with `onClick` can be pressed. A card without one ignores it.
`onClick`'i olan bir karta basılıp basılamayacağı. `onClick`'i olmayan kart buna bakmaz.

> this call's own style: over every enclosing one. Only the fields it sets change. A card's corners and depth are not scaled by the density.
Bu çağrının kendi stili: çevresindeki her stili ezer. Yalnızca verdiği alanlar değişir. Kartın köşeleri ve derinliği yoğunlukla ölçeklenmez.

> the card's corners: by default the resolved style's. Given here, it wins over `style`'s.
Kartın köşeleri: varsayılanı, geçerli stilin köşeleridir. Burada verilen şekil, `style`'ın köşelerinin önüne geçer.

> this card's own colours: the ones it sets, with the variant's for the rest.
Bu kartın kendi renkleri: verdiği renkler kullanılır, gerisi varyantınki kalır.

> the room around the header, the body and the footer. The media takes none.
Başlığın, gövdenin ve eylemlerin çevresindeki boşluk. Görsel bu boşluğu almaz.

> drawn above the body: usually the card's title.
Gövdenin üstüne çizilir: çoğunlukla kartın başlığıdır.

> drawn edge to edge above the padded content, because a picture inset by the card's padding reads as a mistake.
İç boşluğu olan içeriğin üstüne, kenardan kenara çizilir; çünkü kartın iç boşluğu kadar içeri çekilmiş bir resim hata gibi görünür.

> the card's actions in a row at the end edge, the main one last: closest to the thumb, and where the eye finishes on a wide card. In a card taller than what it holds, they stand at its foot.
Kartın eylemleri; bitiş kenarında bir satırda durur, ana eylem sondadır: orası başparmağa en yakın yer, geniş bir kartta da gözün okumayı bitirdiği yerdir. İçindekilerden uzun bir kartta kartın dibinde dururlar.

> what a screen reader says for the card. For a card with `onClick`, name what it opens.
Ekran okuyucunun kart için söylediği. `onClick`'i olan bir kartta, kartın neyi açtığı yazılır.

> the card's interactions, hoisted. The card keeps a source of its own when this is null.
Kartın dışarı taşınan etkileşimleri. Null olduğunda kart kendi kaynağını tutar.

> the card's automation key: the card is `Card_<tagKey>`.
Kartın otomasyon anahtarı: kart `Card_<tagKey>` olarak etiketlenir.

> the card's body, in a column whose children stand `spacing.sm` apart. A child given a weight takes the room a card's height leaves. A text in it that is given no style is set in the theme's `body`.
Kartın gövdesi: çocuklarının arasında `spacing.sm` olan bir sütunda durur. Ağırlık verilen bir çocuk, kartın yüksekliğinin bıraktığı yeri alır. İçindeki, stili verilmeyen bir metin temanın `body`'siyle yazılır.

> How a `PantrixCard` stands off what it sits on.
Bir `PantrixCard`'ın durduğu yerden nasıl ayrıldığı.

> Lifted off the page by a shadow, on the surface colour. The default.
Yüzey rengindedir ve sayfadan bir gölgeyle yükselir. Varsayılandır.

> Tinted rather than lifted, in the neutral role's container: for a card on a surface that is already raised.
Yükselmez, nötr rolün dolgusuyla renklenir: zaten yükselmiş bir yüzeyin üstündeki kart içindir.

> Edged by a hairline in the divider colour: for dense lists of cards, where many shadows become noise.
Temanın çizgi renginde ince bir kenarla çevrilir: çok gölgenin gürültüye dönüştüğü sık kart listeleri içindir.
