# components/elements/checkbox/CheckboxStyle.kt

> `PantrixCheckbox`'s box: its size, its corners, its edge and its tick, and the type of the words beside it.
`PantrixCheckbox`'un kutusu: boyu, köşeleri, kenarı ve işareti, ve yanındaki sözlerin yazısı.

> The box is a square of 18dp, as Android's own checkbox is, with the small step of the shape scale for its corners, 4dp by default. It is not round: a circle is a radio button, and an empty one would say that only one of the boxes can be chosen.
Kutu, Android'in kendi onay kutusu gibi 18dp'lik bir karedir ve köşeleri şekil ölçeğinin küçük adımıdır, varsayılan olarak 4dp. Yuvarlak değildir: daire bir radyo düğmesidir, boş bir daire de kutulardan yalnızca birinin seçilebileceğini söylerdi.

> None of them follows the density: a box, its corners, its edge and its tick are not air, and its words are set in roles of the theme's type, which scale by themselves. The space between the box and its label does, since it comes from the theme's spacing. A checkbox's colours are not part of its style: they come from its state, and from `CheckboxColors` where a checkbox has its own.
Hiçbiri yoğunlukla ölçeklenmez: kutu, köşeleri, kenarı ve işareti hava değildir, sözleri de temanın yazısının kendiliğinden ölçeklenen rollerinde dizilir. Kutuyla etiketi arasındaki boşluk ölçeklenir, çünkü temanın boşluk ölçeğinden gelir. Onay kutusunun renkleri stilinin parçası değildir: durumundan gelir, kendi renkleri olan bir kutuda `CheckboxColors`'tan da.

> The box's width and height, its edge included.
Kutunun genişliği ve yüksekliği, kenarıyla birlikte.

> The box's corners: a step of the brand's shape scale, so a brand with square corners has square boxes.
Kutunun köşeleri: markanın şekil ölçeğinin bir adımı. Böylece köşeleri keskin olan bir markanın kutuları da keskin köşeli olur.

> How thick the box's edge is, and the tick's and the dash's line unless `checkStrokeWidth` is given.
Kutunun kenarının kalınlığı; `checkStrokeWidth` verilmedikçe işaretin ve çizginin de.

> How thick the tick's and the dash's line is: `strokeWidth` unless given, as a design whose box has a thin edge and a bolder tick gives it.
İşaretin ve çizginin kalınlığı: verilmedikçe `strokeWidth`; kutusunun kenarı ince, işareti daha kalın olan bir tasarımın verdiği gibi.

> The role of the type scale the label is set in: the label's role unless given.
Etiketin dizildiği yazı ölçeğinin rolü: verilmedikçe label rolü.

> The label's weight: its role's own unless given, as a design whose checkbox has a title in bold gives it.
Etiketin kalınlığı: verilmedikçe rolünün kendisi; onay kutusunun kalın bir başlığı olan bir tasarımın verdiği gibi.

> The role the help under the label and an error's message are set in: the footnote's unless given.
Etiketin altındaki yardımın ve bir hata mesajının dizildiği rol: verilmedikçe footnote'unki.

> What `PantrixCheckbox` is painted with, for a checkbox that does not take the theme's: a colour that is set is used, and one that is left out stays the theme's role. A product gives the colours it changes and no others:
Temanın renklerini almayan bir onay kutusu için `PantrixCheckbox`'un boyandığı renkler: verilen renk kullanılır, verilmeyen temanın rolünde kalır. Bir ürün yalnızca değiştirdiği renkleri verir:

> They are the colours of a checkbox that can be toggled and is not in error. A disabled one is drawn in the theme's disabled roles and one in error in its danger role, whatever is given here, so that both look the same across a product.
Bunlar basılabilen ve hatasız bir onay kutusunun renkleridir. Burada ne verilirse verilsin, devre dışı bir kutu temanın devre dışı rolleriyle, hatalı bir kutu da temanın danger rolüyle çizilir: ikisi de bir üründe her yerde aynı görünsün diye.

> A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen dolgu temanın kendi renklerinden biriyse, üstüne çizilenlerin rengi de ayrıca verilmediği sürece, temanın o dolguyla eşleştirdiği rengi getirir. Hiçbir rolde olmayan bir dolgu getirmez: üstünde okunan rengi çağıran verir.

> The box's fill when it is checked or indeterminate. The theme's `primary`.
İşaretli ya da belirsiz kutunun dolgusu. Temanın `primary` rengi.

> The tick and the dash on the fill: the colour that reads on `checked`. The primary role's `onColor`.
Dolgunun üstündeki işaret ve çizgi: `checked`'in üstünde okunan renk. Primary rolünün `onColor`'ı.

> The box's edge when it is not checked. The theme's `borderStrong`: an empty box is nothing but its edge.
İşaretli olmayan kutunun kenarı. Temanın `borderStrong` rengi: boş bir kutu kenarından ibarettir.

> What this style's label is set in: its `CheckboxStyle.labelRole`, the label's where unset, in its weight.
Bu stilin etiketinin dizildiği yazı: `CheckboxStyle.labelRole`'ü, verilmemişse label'ınki, kalınlığıyla.
