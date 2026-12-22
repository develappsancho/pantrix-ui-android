# samples/IconButtonSamples.kt

> En yalın hâli
At its plainest

> En az yazılan hâli: bir ikon, ne yaptığını söyleyen bir açıklama ve basılınca olacak iş. Varyantı `Text`, boyutu `Medium`'dur: dolgusuz, 40dp'lik yuvarlak bir düğme.
The least it takes: an icon, a description that says what it does, and the action to run when it is pressed. Its variant is `Text` and its size `Medium`: a round button of 40dp with no fill.

> Düğmeye bas: altındaki satır kaç kez basıldığını söyler. Dolgusu olmadığı için düğmenin yuvarlağı basılıyken ve klavye odağı üstündeyken görünür.
Press the button: the line under it says how many times it was pressed. As it has no fill, the button's circle shows while it is pressed and while the keyboard focus is on it.

> "Yenile"
"Refresh"

> "$refreshed kez yenilendi"
"Times refreshed: $refreshed"

> "${variant.name} varyantında düğme"
"Button in the ${variant.name} variant"

> "${size.name} boyutunda düğme"
"Button in the ${size.name} size"

> "Tam yuvarlak düğme"
"Fully round button"

> "Az yuvarlak düğme"
"Slightly round button"

> "Köşeli düğme"
"Square-cornered button"

> "Küçük ikonlu düğme"
"Button with a small icon"

> "Takvime ekle"
"Add to calendar"

> "Onayla"
"Approve"

> "Reddet"
"Reject"

> "Koleksiyona ekle"
"Add to collection"

> "Gelen kutusu, $unread okunmamış"
"Inbox, $unread unread"

> "Gelen kutusu"
"Inbox"

> "Yeni mesaj"
"New message"

> "Sipariş 8F2A-19C4"
"Order 8F2A-19C4"

> "Yarın teslim edilecek"
"Arrives tomorrow"

> "Sipariş $opened kez açıldı"
"Times the order was opened: $opened"

> Varyantlar
Variants

> `variant` düğmenin renklerini seçer; altısı da `PantrixButton`'ın varyantlarıdır. `Solid` ekrandaki ana iştir, `Outline`, `Soft` ve `Subtle` ikincil işlerdir, `Destructive` geri alınamayan işi söyler.
`variant` picks the button's colours; all six are `PantrixButton`'s variants. `Solid` is the main action on a screen, `Outline`, `Soft` and `Subtle` are secondary actions, and `Destructive` says the action cannot be undone.

> Varsayılan `Text`'tir: yüzeyi yoktur, yalnızca ikonu çizilir. Bir araç çubuğundaki işler içindir.
The default is `Text`: it has no surface, and only its icon is drawn. It is for the actions in a toolbar.

> Boyutlar
Sizes

> `size` beş boyuttan birini seçer: düğme 24, 32, 40, 48 ve 56 dp'lik bir karedir, ikonu 16, 20, 24, 28 ve 32 dp. Varsayılan `Medium`'dur. Aynı boyuttaki bir `PantrixButton` ile yan yana durduğunda ikisi aynı yüksekliktedir.
`size` picks one of five sizes: the button is a square of 24, 32, 40, 48 or 56 dp, and its icon is 16, 20, 24, 28 or 32 dp. The default is `Medium`. Beside a `PantrixButton` of the same size, the two are the same height.

> Küçük düğmelerin çevresindeki boşluk dokunma hedefidir: düğme küçük çizilir ama en küçük dokunma hedefi kadar, 48dp, yer tutar.
The room around the small buttons is the touch target: a button is drawn small but takes up as much room as the least touch target, 48dp.

> Şekil ve stil
Shape and style

> İkon düğmesi tam yuvarlaktır. `shape` onu değiştirir: ikinci düğme temanın orta yuvarlaklığında (`shapes.md`), üçüncüsü köşeli (`shapes.none`).
An icon button is fully round. `shape` changes that: the second button has the theme's medium roundness (`shapes.md`), and the third has square corners (`shapes.none`).

> `style` düğmenin ölçülerini değiştirir: ikon düğmesinin kendi stili `IconButtonStyle`'dır, metin düğmelerinin `ButtonStyle`'ından ayrı. Son düğme yine `Medium`'dur, ama ikonu ölçeğin `xl`'i (24dp) yerine `md`'si (16dp) çizildi. Yalnızca verilen alan değişir, gerisi temanın stilinden gelir.
`style` changes the button's dimensions: an icon button's own style is `IconButtonStyle`, apart from the text buttons' `ButtonStyle`. The last button is still `Medium`, but its icon is drawn at the scale's `md` (16dp) instead of its `xl` (24dp). Only the field that is set changes, and the rest comes from the theme's style.

> Devre dışı
Disabled

> `enabled = false` düğmeyi soluk çizer ve düğme basış almaz. Dolgusu olan varyant temanın devre dışı dolgusunu alır; dolgusu olmayan `Text` ve `Outline` devre dışıyken de dolgusuz kalır, gri bir şekle dönüşmez.
`enabled = false` draws the button faded, and the button takes no press. A variant with a fill takes the theme's disabled fill; `Text` and `Outline`, which have no fill, stay without one when disabled, and do not turn into a grey shape.

> Başka bir rolde ve kendi renginde
In another role and in a colour of its own

> Bir varyantın renkleri temanın `primary` rolünden gelir, `Destructive`'inkiler `danger` rolünden. `PantrixColor.buttonColors(variant)` aynı varyantı başka bir rolde verir: ilk iki düğme `success` ve `danger` rolünde.
A variant's colours come from the theme's `primary` role, and `Destructive`'s from the `danger` role. `PantrixColor.buttonColors(variant)` gives the same variant in another role: the first two buttons are in the `success` and `danger` roles.

> Son düğmenin rengi temanın hiçbir rolünde yok: `ButtonColors` dolguyu ve ikonun rengini doğrudan alır. İkon rengi ayrıca verilmez: düğmenin içerik rengini kendiliğinden alır.
The last button's colour is in none of the theme's roles: `ButtonColors` takes the fill and the icon's colour directly. The icon is given no colour of its own: it takes the button's content colour by itself.

> Kendi içeriği: rozetli ikon
Its own content: an icon with a badge

> İkon yerine içerik alan `PantrixIconButton`: burada köşesinde rozet olan bir ikon. İçerik düğmenin içerik rengiyle çizilir.
The `PantrixIconButton` that takes content in place of an icon: here an icon with a badge at its corner. The content is drawn in the button's content colour.

> Düğmenin içindekiler, açıklamanın söylediği şeyin resmidir: ekran okuyucu yalnızca açıklamayı duyar. Bu yüzden rozetin sayısı açıklamaya yazılır, "Gelen kutusu, 3 okunmamış"; rozetin kendisi okunmaz. "Yeni mesaj" sayıyı artırır, ikon düğmesine basmak sıfırlar.
What is in the button is a picture of what the description says: a screen reader hears the description alone. So the badge's count is written in the description, "Inbox, 3 unread"; the badge itself is not read. "New message" raises the count, and a press on the icon button resets it.

> Açıklaması olmayan düğme
A button without a description

> `contentDescription = null` yalnızca, başka bir şeyin zaten yaptığını yineleyen düğmeye verilir. Burada kartın tamamı basılır ve siparişi açar; sonundaki ok aynı işi yapar ve yalnızca gözle görene bir işarettir.
`contentDescription = null` is given only to a button that repeats what something else already does. Here the whole card is pressed and opens the order; the arrow at its end does the same thing and is a sign for the eye alone.

> Böyle bir düğme ekran okuyucudan gizlenir ve klavyeyle üstünde durulmaz: okuyucunun hiç okumayacağı bir yerde odağın durması, hiç durmamasından kötüdür. Parmak ve fare ona yine basar. Bir işe giden tek yol olan düğmenin her zaman bir açıklaması olur.
Such a button is hidden from screen readers and is no stop for the keyboard: a stop on something the reader will never read is worse than no stop at all. A finger and a mouse still press it. A button that is the only way to its action always has a description.

> Yalnızca bir ikondan oluşan düğme: kapat, yenile, ara. Karedir, aynı boyuttaki bir `PantrixButton` kadar yüksektir ve varsayılan olarak tam yuvarlaktır. Bir etiketi olmadığı için ne yaptığını `contentDescription` söyler.
A button that is only an icon: close, refresh, search. It is square, as tall as a `PantrixButton` of the same size, and fully round by default. As it has no label, `contentDescription` says what it does.

> **Altı varyant.** `variant` düğmenin renklerini seçer: `PantrixButton`'ın varyantlarıdır. Varsayılanı `ButtonVariant.Text`'tir: yüzeyi yoktur, bir araç çubuğundaki işler içindir.
**Six variants.** `variant` picks the button's colours: they are `PantrixButton`'s variants. The default is `ButtonVariant.Text`: it has no surface, and is for the actions in a toolbar.

> **Beş boyut.** `size` düğmenin kenarını ve ikonunun boyutunu birlikte seçer: düğme 24dp'den 56dp'ye, ikonu 16dp'den 32dp'ye.
**Five sizes.** `size` picks the button's side and its icon's size together: the button from 24dp to 56dp, its icon from 16dp to 32dp.

> **Dokunma hedefi.** Düğmenin çevresinde en küçük dokunma hedefi kadar (48dp) yer ayrılır: küçük çizilen düğmeye de parmakla basılır.
**Touch target.** As much room as the least touch target (48dp) is kept around the button: a button that is drawn small can be pressed with a finger too.

> **Şekil.** Tam yuvarlaktır; `shape` temanın şekillerinden birini ya da herhangi bir `Shape`'i verir.
**Shape.** It is fully round; `shape` gives it one of the theme's shapes, or any `Shape`.

> **Açıklama.** `contentDescription` ekran okuyucunun okuduğu addır ve işi söyler, ikonu değil: "Kapat", "çarpı" değil.
**Description.** `contentDescription` is the name a screen reader reads, and it names the action, not the icon: "Close", not "cross".

> **Açıklamasız düğme.** Null yalnızca, ekran okuyucunun ve klavyenin zaten ulaştığı bir şeyin yaptığını yineleyen düğmeye verilir. Öyle bir düğme okuyucudan gizlenir ve klavyeyle üstünde durulmaz; parmak ve fare ona yine basar.
**A button without a description.** Null is given only to a button that repeats what something a screen reader and the keyboard already reach does. Such a button is hidden from the reader and is no stop for the keyboard; a finger and a mouse still press it.

> **Kendi içeriği.** İkon yerine içerik alan ikinci bir `PantrixIconButton` vardır: rozetli bir ikon, hareketli bir ikon. Okuyucu yalnızca açıklamayı duyar.
**Its own content.** There is a second `PantrixIconButton` that takes content in place of an icon: an icon with a badge, an animated icon. A screen reader hears the description alone.

> **Renkler.** `colors` varsayılan olarak varyantın `primary` rolündeki renkleridir, `Destructive`'te `danger` rolündeki; `PantrixColor.buttonColors(variant)` başka bir rolde, `ButtonColors` tamamen kendi renginde verir.
**Colours.** By default `colors` is the variant's colours in the `primary` role, and for `Destructive` in the `danger` role; `PantrixColor.buttonColors(variant)` gives them in another role, and `ButtonColors` in a colour entirely its own.

> **Devre dışı.** `enabled = false` düğmeyi soluk çizer ve düğme basış almaz. Dolgusu olmayan varyant devre dışıyken de dolgusuz kalır.
**Disabled.** `enabled = false` draws the button faded, and the button takes no press. A variant with no fill stays without one when disabled.
