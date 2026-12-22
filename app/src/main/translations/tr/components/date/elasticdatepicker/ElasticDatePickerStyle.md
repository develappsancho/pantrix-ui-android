# components/date/elasticdatepicker/ElasticDatePickerStyle.kt

> `PantrixElasticDatePicker`'s field: how tall it is, its corners, the room inside it, the gap between it and the button beside it, and how wide it gets.
`PantrixElasticDatePicker`'ın alanı: ne kadar yüksek olduğu, köşeleri, içindeki boşluk, yanındaki düğmeyle arası ve ne kadar genişlediği.

> The field is as tall as a text field and has its corners, 48dp, since it stands beside a form's fields and a screen's search box. It fills the width it is given up to `maxWidth`, room for both ends of a range written as moments: Elastic UI's restricted width, unless `fillsWidth` says otherwise. What it opens is drawn with the styles of a popover, a sheet, a calendar and tabs.
Alan bir metin alanı kadar yüksektir ve onun köşelerine sahiptir, 48dp; çünkü bir formun alanlarının ve bir ekranın arama kutusunun yanında durur. `fillsWidth` başka bir şey söylemedikçe, verilen genişliği `maxWidth`'e kadar doldurur; bu, an olarak yazılmış iki uca yetecek yerdir: Elastic UI'ın "restricted" genişliği. Açtıkları bir popover'ın, bir sheet'in, bir takvimin ve sekmelerin stilleriyle çizilir.

> The height, the room and the gap follow the density, as a text field's do; the corners and the width do not.
Yükseklik, boşluk ve ara, bir metin alanınınkiler gibi yoğunluğa uyar; köşeler ve genişlik uymaz.

> How tall the field is.
Alanın yüksekliği.

> The field's corners.
Alanın köşeleri.

> The room between the field's edge and what is in it, at either end.
Alanın kenarı ile içindekiler arasındaki boşluk, iki uçta da.

> Between the field and the button beside it, and between the parts in the field.
Alan ile yanındaki düğme arasındaki ve alanın içindeki parçalar arasındaki ara.

> The widest the field and its button get; `Dp.Infinity` for as wide as they are given.
Alanın ve düğmesinin en geniş hâli; verildiği kadar geniş olması için `Dp.Infinity`.

> Whether the field fills the width it is given, up to `maxWidth`: yes unless given. Set to false, the field is as wide as what it shows, the quick menu's button and the range's name or its two ends, and grows and shrinks with them: a pill among a filter bar's others, where a field of a fixed width would leave room after a short name and cut a long one.
Alanın verilen genişliği `maxWidth`'e kadar doldurup doldurmadığı: verilmedikçe evet. false verilince alan gösterdiği kadar geniştir, hızlı menünün düğmesi ve aralığın adı ya da iki ucu kadar, ve onlarla büyüyüp küçülür: bir süzgeç çubuğunun öteki hapları arasında bir hap; orada sabit genişlikte bir alan kısa bir addan sonra boşluk bırakır, uzun birini keserdi.

> What a `PantrixElasticDatePicker`'s field is painted with, in place of the theme's colours: a colour that is set is used, and one that is left out stays the theme's. What the field opens is painted with the colours of a popover, a sheet, a calendar and tabs.
Bir `PantrixElasticDatePicker`'ın alanının temanın renkleri yerine boyandığı renkler: verilen renk kullanılır, verilmeyen temanın kalır. Alanın açtıkları bir popover'ın, bir sheet'in, bir takvimin ve sekmelerin renkleriyle boyanır.

> The field's ground. The theme's `surface`, as a text field's.
Alanın zemini. Bir metin alanınınki gibi temanın `surface`'ı.

> The field's edge, and the line between the quick menu's button and the range. The theme's `border`.
Alanın kenarı ve hızlı menünün düğmesi ile aralık arasındaki çizgi. Temanın `border`'ı.

> The words of the range and of its ends. The theme's `textPrimary`.
Aralığın ve uçlarının sözleri. Temanın `textPrimary`'si.

> The field's icons: the quick menu's calendar and the arrow between the ends. The theme's `textSecondary`.
Alanın simgeleri: hızlı menünün takvimi ve uçlar arasındaki ok. Temanın `textSecondary`'si.

> The edge drawn round the end whose panel is open. The primary role's `color`.
Paneli açık olan ucun çevresine çizilen kenar. Birincil rolün `color`'ı.

> The field's ground while an edit waits for Update. The success role's `container`.
Bir düzenleme Güncelle'yi beklerken alanın zemini. Başarı rolünün `container`'ı.

> The words, the arrow and the mark on it. The success role's `onContainer`.
Üstündeki sözler, ok ve işaret. Başarı rolünün `onContainer`'ı.

> The field's ground while its end comes before its start. The danger role's `container`.
Sonu başlangıcından önce geldiğinde alanın zemini. Tehlike rolünün `container`'ı.

> The words, the arrow and the mark on it. The danger role's `onContainer`.
Üstündeki sözler, ok ve işaret. Tehlike rolünün `onContainer`'ı.

> The words and icons of a field that takes no choice. The theme's `textDisabled`.
Seçim almayan bir alanın sözleri ve simgeleri. Temanın `textDisabled`'ı.
