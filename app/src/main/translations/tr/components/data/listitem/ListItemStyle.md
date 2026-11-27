# components/data/listitem/ListItemStyle.kt

> `PantrixListItem`'s geometry and type: how tall a row of one, two and three lines is at the least, the room around and between what it holds, the corners of its fill and the types it writes in.
`PantrixListItem`'ın geometrisi ve yazısı: bir, iki ve üç satırlık bir satırın en az ne kadar yüksek olduğu, içindekilerin çevresindeki ve arasındaki boşluk, dolgusunun köşeleri ve yazdığı yazılar.

> The rows are Material 3's: 56, 72 and 88dp, 16dp in from the sides, the title in the body type. A row is taller where what it holds needs more, as a larger type does. Its fill runs to the row's edges.
Satırlar Material 3'ünkilerdir: 56, 72 ve 88dp, kenarlardan 16dp içeride, başlık gövde yazısıyla. İçindekiler daha çok yer istediğinde, daha büyük bir yazının istediği gibi, satır uzar. Dolgusu satırın kenarlarına kadar uzanır.

> The heights and the room follow the density. The corners, the chevron and the types do not.
Yükseklikler ve boşluklar yoğunluğa uyar. Köşeler, ok başı ve yazılar uymaz.

> The least height of a row of its title alone.
Yalnızca başlığından oluşan bir satırın en az yüksekliği.

> The least height of a row of a title and one other line: an overline or a supporting text.
Bir başlık ve bir satırdan daha oluşan bir satırın en az yüksekliği: bir üst satır ya da bir açıklama.

> The least height of a row of a title, an overline and a supporting text.
Bir başlık, bir üst satır ve bir açıklamadan oluşan bir satırın en az yüksekliği.

> The room between the row's sides and what it holds.
Satırın kenarlarıyla içindekiler arasındaki boşluk.

> The room over and under what the row holds, where it is taller than the least height.
Satır en az yüksekliğinden uzun olduğunda, içindekilerin üstündeki ve altındaki boşluk.

> The room between what leads the row, its text and what ends it.
Satırı başlatan, yazısı ve onu bitiren arasındaki boşluk.

> The corners of the row's fill: none.
Satırın dolgusunun köşeleri: yok.

> The width and height of the chevron at the end of a row that leads on.
Başka bir yere götüren bir satırın sonundaki ok başının genişliği ve yüksekliği.

> The type the title is set in: the body.
Başlığın yazısı: gövde.

> The type the supporting text and the trailing text are set in: the label.
Açıklamanın ve sondaki yazının yazısı: etiket.

> What a `PantrixListItem` is painted with, where it is not the theme's: a colour that is set is used, and one that is left out stays the theme's.
Bir `PantrixListItem`'ın, temanınki olmayan yerlerde boyandığı renkler: verilen bir renk kullanılır, bırakılan temanınki kalır.

> A row has no fill of its own unless `container` is given: it stands on what holds it, and is written in what is written there, the theme's text on the theme's grounds and the colour a fill around it gives on one.
`container` verilmedikçe satırın kendi dolgusu yoktur: onu tutanın üstünde durur ve orada yazılan renkle yazılır; temanın zeminlerinde temanın yazısıyla, çevresindeki bir dolgunun üstünde o dolgunun verdiği renkle.

> The row's own fill: none, by default.
Satırın kendi dolgusu: varsayılanı yok.

> The title and the trailing text: the theme's primary text on its grounds, what reads on a fill.
Başlık ve sondaki yazı: temanın zeminlerinde temanın birincil yazısı, bir dolgunun üstünde orada okunan renk.

> The overline, the supporting text and the chevron: the theme's secondary text on its grounds, and on a fill `content`.
Üst satır, açıklama ve ok başı: temanın zeminlerinde temanın ikincil yazısı, bir dolgunun üstünde `content`.

> The fill of a selected row: the primary role's `container`.
Seçili bir satırın dolgusu: ana rolün `container`'ı.

> What a selected row is written in: what the theme pairs with `selectedContainer`.
Seçili bir satırın yazıldığı renk: temanın `selectedContainer` ile eşlediği.

> The line under a row that draws one: the theme's divider on its grounds, a share of `content` on a fill.
Çizgi çizen bir satırın altındaki çizgi: temanın zeminlerinde temanın ayırıcısı, bir dolgunun üstünde `content`'in bir payı.
