# components/elements/chip/ChipStyle.kt

> `PantrixChip`'s geometry.
`PantrixChip`'in geometrisi.

> An icon stands nearer the chip's edge than text does: on a side that has one, `iconPadding` is the room to the edge in place of `horizontalPadding`. It is Material 3's rule.
İkon çipin kenarına metinden daha yakın durur: ikonu olan yanda kenara kadar olan boşluk `horizontalPadding` değil, `iconPadding`'dir. Bu Material 3'ün kuralıdır.

> The numbers are Material 3's: 32dp tall with corners of 8dp, the medium step of the shape scale.
Ölçüler Material 3'ünkilerdir: 32dp yüksekliğinde, köşeleri 8dp, şekil ölçeğinin orta adımı.

> An icon goes by the buttons': a small button's, the icon size scale's `lg`, since the chip is as tall as one. That is the largest the chip has room for: the remove button's focus ring goes around the cross, inside the chip, and in high contrast it reaches 6dp past it.
İkonun boyutu düğmelerinkine uyar: çip küçük bir düğme kadar yüksek olduğu için küçük düğmeninki, ikon boyutu ölçeğinin `lg`'si. Bu, çipe sığan en büyük boyuttur: çıkarma düğmesinin odak halkası çarpının çevresine, çipin içine çizilir ve yüksek kontrastta çarpının 6dp dışına uzanır.

> The height and the two paddings follow the density, since they are the room around the label. The icon's size, the edge's width and the shape do not.
Yükseklik ve iki iç boşluk yoğunlukla ölçeklenir, çünkü bunlar etiketin çevresindeki yerdir. İkonun boyutu, kenarın kalınlığı ve şekil ölçeklenmez.

> The chip's shape: a step of the brand's shape scale, or a fixed shape.
Çipin şekli: markanın şekil ölçeğinin bir adımı ya da sabit bir şekil.

> The chip's height. A label set larger than it has room for, at a large font scale, makes the chip taller.
Çipin yüksekliği. Büyük bir yazı ölçeğinde bu yüksekliğe sığmayan etiket çipi yükseltir.

> The room between the label and the chip's edge, on a side that has no icon.
İkonu olmayan yanda, etiketle çipin kenarı arasındaki boşluk.

> The room between an icon and the chip's edge, and between an icon and the label.
İkonla çipin kenarı arasındaki ve ikonla etiket arasındaki boşluk.

> The width and height of the leading icon, of a selected chip's tick and of the remove button's cross.
Baştaki ikonun, seçili bir çipin onay işaretinin ve çıkarma düğmesindeki çarpının genişliği ve yüksekliği.

> The width of the edge of a chip that is not selected. The edge is drawn inside the chip, which is as large with it as without.
Seçili olmayan bir çipin kenarının kalınlığı. Kenar çipin içine çizilir: çip kenarlıyken de kenarsızken de aynı boyuttadır.

> The role of the type scale the label is set in: the label's role unless given.
Etiketin dizildiği yazı ölçeğinin rolü: verilmedikçe label rolü.

> The label's weight and a count's: their roles' own unless given, as a design whose controls are bold gives it.
Etiketin ve bir sayının kalınlığı: verilmedikçe rollerinin kendisi; kontrolleri kalın olan bir tasarımın verdiği gibi.

> The role text in what follows a chip's label is set in, a count: the label's unless given, as a design that writes the count smaller than its label gives it.
Bir çipin etiketinin ardındaki yazının, bir sayının, dizildiği rol: verilmedikçe etiketinki. Sayıyı etiketinden küçük yazan bir tasarım verir.

> Whether a chip lower than the theme's touch target takes the whole target in the layout: yes unless given. Set to false, the chip takes its own size, and a press in the target around it still reaches it, as an inline button's does: rows of chips stand as close as a design draws them, a few points apart.
Temanın dokunma hedefinden alçak bir çipin yerleşimde bütün hedefi kaplayıp kaplamadığı: verilmedikçe evet. false verilirse çip kendi boyunu kaplar ve çevresindeki hedefe bir basış yine ona ulaşır, satır içi bir düğmeninki gibi: çip satırları bir tasarımın çizdiği kadar yakın, birkaç nokta arayla durur.

> How the edge is broken into dashes: a solid edge unless given. A chip that offers to add something, "+ Add rule" after the rules it adds to, is drawn dashed where a design sets it apart so. Neither length follows the density, as a divider's dashes do not.
Kenarın nasıl kesiklere bölündüğü: verilmedikçe düz bir kenar. Bir şey eklemeyi öneren bir çip, eklediği kuralların ardındaki "+ Kural ekle", bir tasarım onu böyle ayırıyorsa kesikli çizilir. Bir ayırıcının kesikleri gibi, iki uzunluk da yoğunluğu izlemez.

> What `PantrixChip` is painted with, for a chip that does not take the theme's: a colour that is set is used, and one that is left out stays the theme's role. A product gives the colours it changes and no others:
Temanın renklerini almayan bir çip için `PantrixChip`'in boyandığı renkler: verilen renk kullanılır, verilmeyen temanın rolünde kalır. Bir ürün yalnızca değiştirdiği renkleri verir:

> They are the colours of a chip that can be pressed. A disabled one is drawn in the theme's disabled roles whatever is given here, so that a disabled chip looks the same across a product.
Bunlar basılabilen bir çipin renkleridir. Devre dışı bir çip, burada ne verilirse verilsin, temanın devre dışı rolleriyle çizilir: devre dışı bir çip bir üründe her yerde aynı görünsün diye.

> A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen dolgu temanın kendi renklerinden biriyse, üstüne çizilenlerin rengi de ayrıca verilmediği sürece, temanın o dolguyla eşleştirdiği rengi getirir. Hiçbir rolde olmayan bir dolgu getirmez: üstünde okunan rengi çağıran verir.

> The chip's fill while it is not selected. None by default: the chip is its edge and its label.
Seçili olmayan çipin dolgusu. Varsayılan olarak yoktur: çip kenarından ve etiketinden ibarettir.

> The label while the chip is not selected. The theme's `textPrimary`.
Seçili olmayan çipin etiketi. Temanın `textPrimary` rengi.

> The icon before the label and the cross of the remove button, while the chip is not selected. The theme's `textSecondary`.
Seçili olmayan çipte etiketin önündeki ikon ve çıkarma düğmesinin çarpısı. Temanın `textSecondary` rengi.

> The chip's edge while it is not selected. The theme's `border`.
Seçili olmayan çipin kenarı. Temanın `border` rengi.

> The fill of a filter that is on, and of a choice that is chosen. The primary role's `container`.
Açık bir süzgecin ve seçili bir seçimin dolgusu. Ana rolün `container`'ı.

> The label and the tick of a filter that is on, and the label of a choice that is chosen: the colour that reads on `selectedContainer`. The primary role's `onContainer`.
Açık bir süzgecin etiketi ve onay işareti ile seçili bir seçimin etiketi: `selectedContainer` üzerinde okunan renk. Ana rolün `onContainer`'ı.

> The edge of a filter that is on and of a choice that is chosen: none, by default, as the fill marks it; a product whose chosen chip is outlined gives one.
Açık bir süzgecin ve seçili bir seçimin kenarı: varsayılan olarak yok, çünkü onu dolgu işaretler; seçili çipi kenarlı olan bir ürün bir tane verir.
