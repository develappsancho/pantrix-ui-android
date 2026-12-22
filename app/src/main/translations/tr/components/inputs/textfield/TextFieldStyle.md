# components/inputs/textfield/TextFieldStyle.kt

> `PantrixTextField`'s box: its shape, how tall and how wide it is at the least, the room around its text, its icons and its border.
`PantrixTextField`'ın kutusu: şekli, en az yüksekliği ve genişliği, metninin çevresindeki boşluk, ikonları ve kenarlığı.

> `height` is the box alone. The label sits above the box and not inside it, so one height serves a field with a label and one without. It is a minimum: a field of several lines, or a large font scale, makes the box taller and never cuts the text. The preset's `verticalPadding` leaves at least the body's line of its height, at every density, so a field of one line is exactly as tall as its style says.
`height` yalnızca kutunun yüksekliğidir. Etiket kutunun içinde değil üstünde durur, bu yüzden tek bir yükseklik hem etiketli hem etiketsiz alana uyar. Bu, en az yüksekliktir: birkaç satırlı bir alan ya da büyük bir yazı ölçeği kutuyu uzatır ve metni asla kesmez. Hazır ayarın `verticalPadding`'i, her yoğunlukta, yüksekliğinden geriye en az body rolünün bir satırını bırakır. Böylece tek satırlı bir alan tam stilinin söylediği yüksekliktedir.

> An icon sits in a slot of `iconSize + 2 × iconPadding`, flush with the box's edge, and the text beside a slot starts `horizontalPadding − iconPadding` from it: a 44dp slot with the icon 10dp from the edge and the text 48dp from it.
İkon, kutunun kenarına yaslı, `iconSize + 2 × iconPadding` boyutunda bir yuvada durur. Yuvanın yanındaki metin ondan `horizontalPadding − iconPadding` uzakta başlar: 44dp'lik bir yuva, ikon kenardan 10dp, metin 48dp uzakta.

> The box has the medium step of the shape scale for its corners.
Kutunun köşeleri şekil ölçeğinin orta adımıdır.

> The box's shape. A fully round one, `ShapeRole.Full`, is a pill only while the field holds one line: a field of several lines takes `ShapeRole.Large` instead, since a capsule's curve runs into the first line of its text.
Kutunun şekli. Tam yuvarlak bir şekil, `ShapeRole.Full`, yalnızca alan tek satır tutarken bir haptır: birkaç satırlı bir alan onun yerine `ShapeRole.Large` alır, çünkü bir kapsülün eğrisi metninin ilk satırına girer.

> The least the box is tall.
Kutunun en az yüksekliği.

> The least the box is wide, which keeps an empty field from growing as the user types into it.
Kutunun en az genişliği: boş bir alanın, kullanıcı içine yazdıkça genişlemesini önler.

> The room between the box's edge and its text, where no icon is.
İkon olmayan yerde, kutunun kenarı ile metni arasındaki boşluk.

> The room above the first line of the text and below the last.
Metnin ilk satırının üstündeki ve son satırının altındaki boşluk.

> The room around an icon in its slot.
Yuvasındaki bir ikonun çevresindeki boşluk.

> The size an icon in a slot should take. A slot does not size what is put in it.
Yuvadaki bir ikonun alması gereken boyut. Yuva, içine konanı boyutlandırmaz.

> How thick the box's border is.
Kutunun kenarlığının kalınlığı.

> How thick the border is while the field has the focus: the border is what shows it.
Alan odaktayken kenarlığın kalınlığı: odağı gösteren kenarlıktır.

> The role of the type scale the text is typed in, and its placeholder set in: the body's, 16sp, as Material 3 types a field. A select's box and the fields made on this style take it as well.
Metnin yazıldığı, yer tutucunun da yazıldığı yazı ölçeği rolü: body, 16sp, Material 3'ün bir alana yazdığı gibi. Bir select'in kutusu ve bu stille kurulan alanlar da onu alır.

> The role of the type scale the label is set in: the label's role unless given.
Etiketin dizildiği yazı ölçeğinin rolü: verilmedikçe label rolü.

> The label's weight: its role's own unless given, as a design whose labels are bold gives it.
Etiketin kalınlığı: verilmedikçe rolünün kendisi; etiketleri kalın olan bir tasarımın verdiği gibi.

> The room between the label and the box: the theme's `xs` step unless given, the room between the box and what is under it.
Etiketle kutu arasındaki boşluk: verilmedikçe temanın `xs` adımı, kutuyla altındaki arasındaki boşluk.

> The role the help under the box and an error's message are set in: the footnote's unless given.
Kutunun altındaki yardımın ve bir hata mesajının dizildiği rol: verilmedikçe footnote'unki.

> The weight of an error's message under the box: its role's own unless given, as a design whose errors are written heavier than its help gives it.
Kutunun altındaki bir hata mesajının kalınlığı: verilmedikçe rolünün kendisi; hatalarını yardımından kalın yazan bir tasarımın verdiği gibi.

> The weight of the typed text, and of what a select's or a picker's box shows: its role's own unless given, as a design that types its fields a step heavier than its body gives it. The placeholder keeps its role's weight, so that what is typed and what only stands for it are told apart.
Yazılan metnin ve bir seçimin ya da bir seçicinin kutusunda gösterdiğinin kalınlığı: verilmedikçe rolünün kendisi; alanlarını gövdesinden bir adım kalın yazan bir tasarımın verdiği gibi. Yer tutucu rolünün kalınlığını korur; böylece yazılanla yalnızca onun yerini tutan birbirinden ayrılır.

> Where the count of a field with a limit stands: under the box at its end unless given, or at the label's end, over the box, as a form that writes "Optional" there writes the count too. A field with no label keeps it under the box.
Sınırı olan bir alanın sayacının durduğu yer: verilmezse kutunun altında sonunda, ya da etiketin sonunda, kutunun üstünde; oraya "İsteğe bağlı" yazan bir formun sayacı da oraya yazması gibi. Etiketi olmayan alan onu kutunun altında tutar.

> Where the label stands: over the box unless given, or in a column at the box's start, the box beside it, as a wide form lines its names up. The word for a field that may stay empty and a count at the label stand under the label in that column.
Etiketin durduğu yer: verilmezse kutunun üstünde, ya da kutunun başında bir sütunda, kutu yanında; geniş bir formun adlarını hizalaması gibi. Boş kalabilen bir alanın sözü ve etikette bir sayaç o sütunda etiketin altında durur.

> How wide the column at the box's start is, where the label stands there: 160dp unless given. The label wraps inside it.
Etiket kutunun başında duruyorsa oradaki sütunun genişliği: verilmezse 160dp. Etiket onun içinde kaydırılır.

> What `PantrixTextField` is painted with, for a field that does not take the theme's: a colour that is set is used, and one that is left out stays the theme's role. A product gives the colours it changes and no others:
Temanın renklerini almayan bir alan için `PantrixTextField`'ın boyandığı renkler: verilen renk kullanılır, verilmeyen temadaki rolünde kalır. Bir ürün yalnızca değiştirdiği renkleri verir, başkasını vermez:

> They are the colours of an enabled field, read-only or not. A disabled one is drawn in the theme's disabled roles whatever is given here, so that a disabled field looks the same across a product.
Bunlar, salt okunur olsun olmasın, etkin bir alanın renkleridir. Devre dışı bir alan, burada ne verilirse verilsin temanın devre dışı rolleriyle çizilir: devre dışı bir alan ürünün her yerinde aynı görünsün diye.

> The box's fill. The theme's `surface`.
Kutunun dolgusu. Temanın `surface` rengi.

> The box's border at rest. The theme's `border`.
Dinlenirken kutunun kenarlığı. Temanın `border` rengi.

> The border under a pointer. The theme's `borderHover`, a notch stronger than `border`.
Fare üstündeyken kenarlık. Temanın `borderHover` rengi: `border`'dan bir basamak güçlüsü.

> The border while the field has the focus. The theme's `primary`.
Alan odaktayken kenarlık. Temanın `primary` rengi.

> What says the text is wrong: the border, the label, the message under the box, the caret, and the count once it is past its limit. The theme's `danger`.
Metnin yanlış olduğunu söyleyenler: kenarlık, etiket, kutunun altındaki mesaj, imleç ve sınırını aştığında sayaç. Temanın `danger` rengi.

> The typed text. The theme's `textPrimary`.
Yazılan metin. Temanın `textPrimary` rengi.

> The label above the box. Left out, it is drawn as any text is where the field stands, since it is outside the box on whatever the field is put on: in `textPrimary` on the theme's own ground, and in the content colour of a fill.
Kutunun üstündeki etiket. Verilmezse, alanın durduğu yerde herhangi bir metin nasıl çiziliyorsa öyle çizilir, çünkü etiket kutunun dışında, alan neyin üstüne konmuşsa onun üstündedir: temanın kendi zemininde `textPrimary` ile, bir dolgunun üstünde o dolgunun içerik rengiyle.

> The placeholder. The theme's `textSecondary`.
Yer tutucu. Temanın `textSecondary` rengi.

> The help under the box, and the count. The theme's `textSecondary`.
Kutunun altındaki yardım metni ve sayaç. Temanın `textSecondary` rengi.

> What an icon in a slot is drawn in unless it sets a tint of its own, and the clear button's cross. The theme's `textSecondary`.
Yuvadaki bir ikonun, kendi rengini vermedikçe çizildiği renk ve temizleme düğmesinin çarpısı. Temanın `textSecondary` rengi.

> The caret, and with it the handles and the highlight of a selection. The theme's `primary`.
İmleç ve onunla birlikte bir seçimin tutamaçları ile zemini. Temanın `primary` rengi.

> The bar that shows how far the text of a box of several lines is scrolled. The theme's `borderStrong`: it is a mark beside the text, and the box's soft edge would not be seen there.
Birkaç satırlı bir kutunun metninin ne kadar kaydığını gösteren çubuk. Temanın `borderStrong`'u: metnin yanında bir işarettir ve kutunun yumuşak kenarı orada görünmezdi.

> The label of a field whose text is wrong. `error`, unless given: a design that says the error with the border and the message alone gives the label's own colour.
Metni yanlış olan bir alanın etiketi. Verilmezse `error`: hatayı yalnızca kenarla ve mesajla söyleyen bir tasarım etiketin kendi rengini verir.

> Where a field's count of its limit stands.
Bir alanın sınırının sayacının durduğu yer.

> Under the box, at its end, after the help. The default.
Kutunun altında, sonunda, yardımın ardından. Varsayılandır.

> At the label's end, over the box, where a field that may stay empty writes the word for it.
Etiketin sonunda, kutunun üstünde; boş kalabilen bir alanın sözünü yazdığı yerde.

> Where a field's label stands.
Bir alanın etiketinin durduğu yer.

> Over the box. The default.
Kutunun üstünde. Varsayılandır.

> In a column at the box's start, as wide as the style's `labelWidth`, the box beside it.
Kutunun başında, stilin `labelWidth`'i kadar geniş bir sütunda; kutu yanında.
