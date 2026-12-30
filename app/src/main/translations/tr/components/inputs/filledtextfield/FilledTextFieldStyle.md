# components/inputs/filledtextfield/FilledTextFieldStyle.kt

> `PantrixFilledTextField`'s box: its shape, how tall and how wide it is at the least, the room around what it holds, its icons and its outline.
`PantrixFilledTextField`'ın kutusu: şekli, en az yüksekliği ve genişliği, içindekilerin çevresindeki boşluk, ikonları ve çerçevesi.

> The box holds two lines between its paddings: the label's, in the footnote role, and the text's under it, in its `textRole`. `height` is a minimum: a field of several lines, or a large font scale, makes the box taller and never cuts the text. The preset's `verticalPadding` leaves those two lines of its height, at every density, so a field of one line is exactly as tall as its style says.
Kutu, iç boşluklarının arasında iki satır tutar: footnote rolündeki etiketin satırı ve onun altında metnin, kendi `textRole`'ündeki satırı. `height` en az yüksekliktir: birkaç satırlı bir alan ya da büyük bir yazı ölçeği kutuyu uzatır ve metni asla kesmez. Hazır ayarın `verticalPadding`'i, her yoğunlukta, yüksekliğinden geriye bu iki satırı bırakır. Böylece tek satırlı bir alan tam stilinin söylediği yüksekliktedir.

> An icon sits in a slot of `iconSize + 2 × iconPadding`, flush with the box's edge, and the label and the text beside a slot start `horizontalPadding − iconPadding` from it.
İkon, kutunun kenarına yaslı, `iconSize + 2 × iconPadding` boyutunda bir yuvada durur. Yuvanın yanındaki etiket ve metin ondan `horizontalPadding − iconPadding` uzakta başlar.

> The box's shape. A fully round one, `ShapeRole.Full`, is a pill only while the field holds one line: a field of several lines takes `ShapeRole.Large` instead, since a capsule's curve runs into the first line of its text.
Kutunun şekli. Tam yuvarlak bir şekil, `ShapeRole.Full`, yalnızca alan tek satır tutarken bir haptır: birkaç satırlı bir alan onun yerine `ShapeRole.Large` alır, çünkü bir kapsülün eğrisi metninin ilk satırına girer.

> The least the box is tall.
Kutunun en az yüksekliği.

> The least the box is wide, which keeps an empty field from growing as the user types into it.
Kutunun en az genişliği: boş bir alanın, kullanıcı içine yazdıkça genişlemesini önler.

> The room between the box's edge and its label and text, where no icon is.
İkon olmayan yerde, kutunun kenarı ile etiketi ve metni arasındaki boşluk.

> The room above the label's line and below the last line of the text.
Etiketin satırının üstündeki ve metnin son satırının altındaki boşluk.

> The room around an icon in its slot.
Yuvasındaki bir ikonun çevresindeki boşluk.

> The size an icon in a slot should take. A slot does not size what is put in it.
Yuvadaki bir ikonun alması gereken boyut. Yuva, içine konanı boyutlandırmaz.

> How thick the outline is that the box takes with the focus, in error and under a pointer. At rest it has none, unless the field's colours have an `outline`.
Kutunun odakta, hatada ve fare üstündeyken aldığı çerçevenin kalınlığı. Dinlenirken, alanın renklerinde bir `outline` yoksa, çerçevesi yoktur.

> The role of the type scale the text is typed in, the label rests in and the placeholder is set in: the body's, 16sp, as Material 3 types a field.
Metnin yazıldığı, etiketin dinlendiği ve yer tutucunun yazıldığı yazı ölçeği rolü: body, 16sp, Material 3'ün bir alana yazdığı gibi.

> What `PantrixFilledTextField` is painted with, for a field that does not take the theme's: a colour that is set is used, and one that is left out stays the theme's role. A product gives the colours it changes and no others:
Temanın renklerini almayan bir alan için `PantrixFilledTextField`'ın boyandığı renkler: verilen renk kullanılır, verilmeyen temadaki rolünde kalır. Bir ürün yalnızca değiştirdiği renkleri verir, başkasını vermez:

> They are the colours of an enabled field, read-only or not. A disabled one has no fill and is drawn in the theme's disabled text colour whatever is given here, so that a disabled field looks the same across a product.
Bunlar, salt okunur olsun olmasın, etkin bir alanın renkleridir. Devre dışı bir alanın dolgusu yoktur ve burada ne verilirse verilsin temanın devre dışı yazı rengiyle çizilir: devre dışı bir alan ürünün her yerinde aynı görünsün diye.

> The box's fill at rest. The theme's neutral container.
Dinlenirken kutunun dolgusu. Temanın neutral rolünün container'ı.

> The box's fill under an outline: with the focus, and in error. The theme's `surface`.
Çerçeveliyken kutunun dolgusu: odakta ve hatada. Temanın `surface` rengi.

> The outline under a pointer. The theme's `borderHover`.
Fare üstündeyken çerçeve. Temanın `borderHover` rengi.

> The outline while the field has the focus. The theme's `primary`.
Alan odaktayken çerçeve. Temanın `primary` rengi.

> What says the text is wrong: the outline, the message under the box, the caret, and the count once it is past its limit. The theme's `danger`.
Metnin yanlış olduğunu söyleyenler: çerçeve, kutunun altındaki mesaj, imleç ve sınırını aştığında sayaç. Temanın `danger` rengi.

> The typed text. The theme's `textPrimary`.
Yazılan metin. Temanın `textPrimary` rengi.

> The label, at rest in the text's place and on its own line above the text. The theme's `textSecondary`.
Etiket: hem dinlenirken yazının yerinde, hem yazının üstündeki kendi satırında. Temanın `textSecondary` rengi.

> The placeholder. The theme's `textSecondary`.
Yer tutucu. Temanın `textSecondary` rengi.

> The help under the box, and the count. The theme's `textSecondary`.
Kutunun altındaki yardım metni ve sayaç. Temanın `textSecondary` rengi.

> What an icon in a slot is drawn in unless it sets a tint of its own, and the clear button's cross. The theme's `textSecondary`.
Yuvadaki bir ikonun, kendi rengini vermedikçe çizildiği renk ve temizleme düğmesinin çarpısı. Temanın `textSecondary` rengi.

> The caret, and with it the handles and the highlight of a selection. The theme's `primary`.
İmleç ve onunla birlikte bir seçimin tutamaçları ile zemini. Temanın `primary` rengi.

> The bar that shows how far the text of a box of several lines is scrolled. The theme's `borderStrong`: it is a mark on the box's fill, and a box's soft edge would not be seen there.
Birkaç satırlı bir kutunun metninin ne kadar kaydığını gösteren çubuk. Temanın `borderStrong` rengi: çubuk, kutunun dolgusunun üstünde bir işarettir ve bir kutunun yumuşak kenarı orada görünmezdi.

> The weight of the typed text: medium unless given, whatever a typography of an app's own gives the `textRole`, so that the text stands out from its label.
Yazılan metnin kalınlığı: verilmezse orta (`Medium`), uygulamanın kendi tipografisi `textRole`'e ne verirse versin; metin etiketinden böyle ayrılır.

> The weight of the placeholder: its role's own unless given. The label at rest keeps its role's.
Yer tutucunun kalınlığı: verilmezse rolünün kendi kalınlığı. Dinlenen etiket rolününkinde kalır.

> Whether the label stays on its own line over an empty field too, with the placeholder under it, and does not rest in the text's place. A design whose labels are always small gives it.
Etiketin boş bir alanın üstünde de kendi satırında durup durmadığı: yer tutucu altında kalır, etiket metnin yerinde dinlenmez. Etiketleri hep küçük olan bir tasarım bunu verir.

> The outline at rest: none unless given. The other outlines take its place under a pointer, with the focus and in error.
Dinlenirken çizilen çerçeve: verilmezse yoktur. İşaretçinin altında, odakta ve hatada yerini öteki çerçeveler alır.
