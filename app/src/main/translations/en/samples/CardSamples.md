# samples/CardSamples.kt

> En yalın hâli
At its plainest

> En az yazılan hâli: bir `PantrixCard` ve gövdesi. Varyant verilmedi, `Elevated`'dır. Gövdedeki satırlar alt alta durur, aralarında temanın küçük boşluğu vardır.
Its shortest form: a `PantrixCard` and its body. No variant was given, so it is `Elevated`. The lines of the body stand one under another, with the theme's small spacing between them.

> İlk karta genişlik verilmedi: en geniş satırı kadar geniştir. İkincisine `fillMaxWidth()` verildi ve bulunduğu yeri doldurur.
The first card was given no width: it is as wide as its widest line. The second was given `fillMaxWidth()` and fills the space it is in.

> "Haftalık özet"
"Weekly summary"

> "Üç yeni sipariş, bir iade"
"Three new orders, one return"

> "Aylık özet"
"Monthly summary"

> "Genişlik verildi: kart bulunduğu yeri doldurur"
"A width was given: the card fills the space it is in"

> "Yükseltilmiş kart"
"Elevated card"

> "Varsayılan varyant: gölgeyle ayrılır"
"The default variant: set apart by a shadow"

> "Dolgulu kart"
"Filled card"

> "Gölge yerine renkle ayrılır"
"Set apart by colour instead of a shadow"

> "Kenarlı kart"
"Outlined card"

> "İnce bir kenarla ayrılır"
"Set apart by a hairline"

> "Jetpack Compose"
"Jetpack Compose"

> "Sonra"
"Later"

> "Oku"
"Read"

> "Telefon, tablet ve katlanan telefon için tek bir tasarım sistemi."
"One design system for the phone, the tablet and the folding phone."

> "Seç"
"Choose"

> "Tek kişi"
"Solo"

> "Bir uygulama için."
"For one app."

> "Ücretsiz"
"Free"

> "Ekip"
"Team"

> "Beş kişiye kadar bir ekip, ortak bir tema ve paylaşılan bileşenler için."
"For a team of up to five, with a shared theme and shared components."

> "Aylık 400 ₺"
"400 ₺ a month"

> "Sipariş #1043 açıldı"
"Order #1043 opened"

> "Sipariş 1043'ü aç"
"Open order 1043"

> "Sipariş #1043"
"Order #1043"

> "Kartın tamamı tek bir düğme"
"The whole card is one button"

> "Sipariş #1039"
"Order #1039"

> "İptal edildi, açılamaz"
"Cancelled, cannot be opened"

> "Yeni özellik"
"New feature"

> "Yalnızca dolgu verildi, yazının rengini tema eşleştirdi"
"Only the fill was given; the theme paired the text's colour with it"

> "Üyelik"
"Membership"

> "Dolgu da içeriğin rengi de verildi"
"Both the fill and the content colour were given"

> "Seçili plan"
"Selected plan"

> "Yalnızca kenarın rengi verildi"
"Only the edge's colour was given"

> "Köşeli"
"Square corners"

> "shape = PantrixTheme.shapes.none"
"shape = PantrixTheme.shapes.none"

> "Dar iç boşluk"
"Tight padding"

> "contentPadding = PaddingValues(PantrixTheme.spacing.sm)"
"contentPadding = PaddingValues(PantrixTheme.spacing.sm)"

> "Daha derin gölge"
"Deeper shadow"

> "style = CardStyle(elevation = 8.dp)"
"style = CardStyle(elevation = 8.dp)"

> "Sipariş #1042"
"Order #1042"

> "Yenile"
"Refresh"

> "Takip et"
"Track"

> "İki ürün, perşembe günü teslim"
"Two items, delivery on Thursday"

> "Kampanya"
"Campaign"

> "Dolgusu ve içeriğinin rengi dışarıdan verildi"
"Its fill and content colour were given by the caller"

> Üç varyant
Three variants

> `variant` kartın durduğu yerden nasıl ayrıldığını seçer. `Elevated` temanın `surface` rengindedir ve bir gölgeyle yükselir. `Filled` yükselmez, nötr rolün dolgusuyla ayrılır: zaten yükselmiş bir yüzeyin üstündeki kart içindir. `Outlined` temanın `divider` renginde ince bir kenarla çevrilir: çok gölgenin gürültüye dönüştüğü sık kart listeleri içindir.
`variant` picks how the card is set apart from what it stands on. `Elevated` is in the theme's `surface` colour and is lifted by a shadow. `Filled` is not lifted and is set apart by the neutral role's fill: it is for a card on a surface that is already raised. `Outlined` is edged by a hairline in the theme's `divider` colour: it is for dense lists of cards, where many shadows become noise.

> Görsel, başlık ve eylemler
Media, header and actions

> Kartın üç yuvası. `media` en üstte, başlığın da üstünde durur ve kartın iç boşluğunu almaz: kartın kenarlarına kadar uzanır, köşelerini kart keser. `header` gövdenin üstündedir, çoğunlukla kartın başlığıdır. `footer` eylemleri bir satırda, kartın bitiş kenarında toplar; ana eylem sonda durur.
The card's three slots. `media` stands at the very top, above the header too, and takes none of the card's padding: it reaches the card's edges, and the card cuts its corners. `header` is above the body and is usually the card's title. `footer` gathers the actions in a row at the card's end edge; the main action stands last.

> Karta genişlik verildiği için görsel o genişliğe yayılır ve eylemler bitiş kenarına yaslanır.
Since the card was given a width, the media spans that width and the actions sit against the end edge.

> Bir satırda aynı boyda
Of one height in a row

> Bir satırdaki kartlar en uzununun boyunda: satıra `height(IntrinsicSize.Min)`, her karta `weight(1f)` ve `fillMaxHeight()` verildi. Yükseklik verilen kartın gövdesi onu doldurur: `footer` kartın dibinde durur, kısa açıklamalı planın düğmesi de. Gövdede `Modifier.weight(1f)` alan bir çocuk aradaki yeri alır ve fiyatı düğmenin üstüne iter.
The cards of a row are as tall as the tallest: the row is given `height(IntrinsicSize.Min)`, and each card `weight(1f)` and `fillMaxHeight()`. A card given a height is filled by its body: the `footer` stands at the card's foot, the button of the plan with the short summary too. A child of the body given `Modifier.weight(1f)` takes the room between and pushes the price down to the button.

> Yükseklik verilmeyen bir kart içindekiler kadar uzundur ve `footer` gövdenin hemen altında durur.
A card given no height is as tall as what it holds, and its `footer` stands right under its body.

> Tamamı tek bir düğme
The whole card as one button

> `onClick` verilen kartın tamamı tek bir düğmedir. Bir şey açan kartı kurmanın erişilebilir yolu budur: ekran okuyucu tek bir hedef duyar, kartın yazısıyla ya da verildiyse `contentDescription` ile. İlk karta bas: uygulamanın snackbar'ı haber verir.
Given `onClick`, the whole card is one button. That is the accessible way to build a card that opens something: a screen reader hears one target, with the card's text or, if one is given, with `contentDescription`. Press the first card: the app's snackbar lets you know.

> İkinci kartın `enabled`'ı false: basılamaz ve içindekilere temanın devre dışı rengini verir; basılamadığını yazısının bu rengi söyler. `onClick`'i olmayan bir kart `enabled`'a bakmaz.
The second card's `enabled` is false: it cannot be pressed and gives its content the theme's disabled colour; this colour of its text is what says that it cannot be pressed. A card without `onClick` ignores `enabled`.

> Kendi renkleriyle
In its own colours

> `colors` karta varyantının değil, verilen renkleri verir; verilmeyen alan varyantınki kalır.
With `colors` the card takes the given colours, not its variant's; a field that is left out stays the variant's.

> İlk karta yalnızca dolgu verildi ve o dolgu temanın bir rolünün rengi: tema, üstünde okunan rengi kendisi eşleştirir. İkincinin dolgusu temanın hiçbir rolünde yok, uygulamanın kendi moru: üstünde ne okunacağını tema bilemez, `content` de verilir. Üçüncü `Outlined` kartın yalnızca kenarı değişti.
The first card was given only a fill, and that fill is the colour of one of the theme's roles: the theme itself pairs it with the colour that reads on it. The second card's fill is in none of the theme's roles; it is the app's own purple, and the theme cannot know what reads on it, so `content` is given too. On the third card, which is `Outlined`, only the edge changed.

> Şekil, iç boşluk ve stil
Shape, padding and style

> `shape` tek bir kartın köşelerini değiştirir ve stilin köşesinin önüne geçer. `contentPadding` başlığın, gövdenin ve eylemlerin çevresindeki boşluktur; varsayılanı `spacing.lg`'dir, ikinci kartta `spacing.sm` verildi.
`shape` changes the corners of one card and wins over the style's corners. `contentPadding` is the room around the header, the body and the actions; its default is `spacing.lg`, and the second card was given `spacing.sm`.

> `style` kartın geometrisini değiştirir: son kartta `CardStyle(elevation = 8.dp)` ile daha derin bir gölge. Yalnızca verilen alan değişir: kartın köşesi stilin orta köşesi kalır.
`style` changes the card's geometry: on the last card, a deeper shadow with `CardStyle(elevation = 8.dp)`. Only the field that is given changes: the card's corner stays the style's medium one.

> Veri gelene kadar: iskelet
Until the data arrives: the skeleton

> "Yenile"ye bas: iki kart iki saniyeliğine iskeletleriyle yer değiştirir. `PantrixCardSkeleton` bir karta benzetilerek çizilmez, kartın kendi şekli, dolgusu, gölgesi, iç boşluğu ve aralıklarıyla kurulur. Çubukları, yerini tuttukları şeyin kapladığı yeri kaplar: veri gelince kartın yüksekliği değişmez ve altındaki hiçbir şey yerinden oynamaz.
Press "Refresh": for two seconds the two cards are replaced by their skeletons. `PantrixCardSkeleton` is not drawn to look like a card: it is built from the card's own shape, fill, shadow, padding and spacing. Its bars take the room of what they stand in for: when the data arrives the card's height does not change, and nothing below it moves.

> İskelet kartın içinde ne olduğunu bilemez: `showHeader`, `lines`, `footerButtons` ve `mediaHeight` yerine geçtiği karta göre verilir. İlk kartın bir başlığı, bir satırı ve iki düğmesi var: `lines = 1`, `footerButtons = 2`.
The skeleton cannot know what is in the card: `showHeader`, `lines`, `footerButtons` and `mediaHeight` are given to match the card it stands in for. The first card has a header, one line and two buttons: `lines = 1`, `footerButtons = 2`.

> "Kampanya" kartının dolgusu ve içeriğinin rengi dışarıdan verildi. İskeleti de kartın renklerini `colors` ile alır; çubukları `skeletonColors` ile verilen renkte çizilir.
The fill and the content colour of the "Campaign" card were given by the caller. Its skeleton takes the card's colours with `colors` too; its bars are drawn in the colour given with `skeletonColors`.

> Yüklenen liste
A loading list

> Yüklenen bir liste: iki kenarlı kartın iskeleti. `mediaHeight` kartın göstereceği görselin yerini tutar, `lines` gövdenin satırlarının, `footerButtons` eylemlerin.
A loading list: the skeletons of two outlined cards. `mediaHeight` stands in for the media the card will show, `lines` for the lines of the body, and `footerButtons` for the actions.

> Tek başına duran iskelet ekran okuyucuya bir kez, kartın tamamı için duyurulur: temanın "yükleniyor" sözüyle. Zaten yüklendiğini söyleyen bir şeyin içinde bu söz kapatılır: burada yüklendiğini liste bir kez söyler, iskeletlere `contentDescription = null` verildi.
A skeleton that stands alone is announced to a screen reader once, for the whole card: with the theme's word, "Loading". Inside something that already says it is loading, this announcement is turned off: here the list says once that it is loading, and the skeletons were given `contentDescription = null`.

> Tek bir konuyu toplayan kapsayıcı: kendi yüzeyinde bir başlık, bir gövde ve eylemler, üstlerinde kenardan kenara duran bir görsel. Bir sipariş, bir makale, bir ayar grubu.
A container for one subject: a header, a body and actions on a surface of their own, with media edge to edge above them. An order, an article, a group of settings.

> Kart en geniş parçası kadar geniştir. Genişlik verildiğinde, çoğunlukla `fillMaxWidth()` ile, görseli o genişliğe yayılır ve eylemleri kartın bitiş kenarına yaslanır.
A card is as wide as its widest part. Given a width, usually with `fillMaxWidth()`, its media spans that width and its actions sit against the card's end edge.

> **Üç varyant.** `variant` kartın durduğu yerden nasıl ayrıldığını söyler: `Elevated` bir gölgeyle, `Filled` bir dolguyla, `Outlined` ince bir kenarla.
**Three variants.** `variant` says how the card is set apart from what it stands on: `Elevated` by a shadow, `Filled` by a fill, `Outlined` by a hairline.

> **Yuvalar.** `header` gövdenin üstünde, `footer` altında durur; `media` hepsinin üstünde, kartın iç boşluğunu almadan kenardan kenara çizilir. Gövdedeki satırların arasında temanın küçük boşluğu (`spacing.sm`) vardır.
**Slots.** `header` stands above the body and `footer` below it; `media` is drawn above them all, edge to edge, and takes none of the card's padding. The lines of the body have the theme's small spacing (`spacing.sm`) between them.

> **Yükseklik.** Yükseklik verilen kartın gövdesi onu doldurur: `footer` kartın dibinde durur ve gövdede `weight` alan bir çocuk aradaki yeri alır. Bir satırın kartları böylece aynı boyda olur.
**Height.** A card given a height is filled by its body: the `footer` stands at the card's foot, and a child of the body given a `weight` takes the room between. The cards of a row are of one height this way.

> **Tek bir düğme.** `onClick` verilen kartın tamamı tek bir düğmedir: ekran okuyucu tek bir hedef duyar. `footer`'daki bir düğme kendi basışını korur.
**One button.** Given `onClick`, the whole card is one button: a screen reader hears one target. A button in the `footer` keeps its own press.

> **Basılamayan kart.** `onClick`'i olan ve `enabled`'ı false olan kart, içindekilere temanın devre dışı rengini verir; kendi rengini veren bir çocuk onu korur.
**A card that cannot be pressed.** A card that has `onClick` and whose `enabled` is false gives its content the theme's disabled colour; a child that sets a colour of its own keeps it.

> **İçerik rengi.** Temanın `surface`'ı üstünde, yani `Elevated` ve `Outlined` kartta, kart içindekilere renk vermez: her çocuk kendi varsayılanıyla çizilir. `Filled` kart ve bir rolün dolgusu verilen kart, o dolguda okunan rengi verir.
**Content colour.** On the theme's `surface`, that is, in an `Elevated` and an `Outlined` card, the card gives its content no colour: each child is drawn in its own default. A `Filled` card, and a card given a role's fill, gives the colour that reads on that fill.

> **Kendi renkleri.** `CardColors` dolguyu, içeriğin rengini ve kenarı verir; verilmeyen varyantınki kalır.
**Colours of its own.** `CardColors` gives the fill, the content's colour and the edge; one that is left out stays the variant's.

> **Köşeler ve gölge.** İkisi de stilden gelir (`CardStyle`): orta köşe ve `Elevated` kartın altında 2dp gölge.
**Corners and shadow.** Both come from the style (`CardStyle`): a medium corner, and a 2dp shadow under an `Elevated` card.

> **İskelet.** `PantrixCardSkeleton` verisi gelmemiş bir kartın yerini tutar: kartın kendi yüzeyi, içinde başlığın, satırların ve düğmelerin yerinde çubuklar. Ekran okuyucuya bir kez, kartın tamamı için duyurulur.
**Skeleton.** `PantrixCardSkeleton` stands in for a card whose data has not arrived: the card's own surface, with bars in it where the header, the lines and the buttons will be. It is announced to a screen reader once, for the whole card.

> **Otomasyon.** `tagKey` karta `Card_<tagKey>` etiketini verir; bir basış, varyantıyla birlikte `Card` olayı olarak bildirilir.
**Automation.** `tagKey` gives the card the tag `Card_<tagKey>`; a press is reported as a `Card` event, along with the card's variant.
