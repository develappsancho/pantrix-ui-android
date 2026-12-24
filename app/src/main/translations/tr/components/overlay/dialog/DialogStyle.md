# components/overlay/dialog/DialogStyle.kt

> `PantrixDialog`'s geometry.
`PantrixDialog`'un geometrisi.

> The padding and the gaps between the title, the message and the actions come from the theme's spacing, so they follow density, and so do the narrowest width and the margin. The widest width, the corners, the shadow and the icon do not. A dialog's colours are not part of its style: they are the theme's, and `DialogColors` where a call has its own.
İç boşluk ile başlığın, mesajın ve eylemlerin arasındaki aralıklar temanın boşluk ölçeğinden gelir, bu yüzden yoğunlukla ölçeklenir. En az genişlik ve kenar boşluğu da ölçeklenir. En çok genişlik, köşeler, gölge ve ikon ölçeklenmez. Dialog'un renkleri stilinin parçası değildir: temanındır, kendi renkleri olan bir çağrıda `DialogColors`'tan gelir.

> The dialog's corners: large.
Dialog'un köşeleri: büyük.

> The narrowest the dialog gets, however short its title, its message and its actions are.
Dialog'un en az genişliği: başlığı, mesajı ve eylemleri ne kadar kısa olursa olsun bundan dar olmaz.

> The widest the dialog gets: longer text wraps. A dialog that holds content of the caller's is this wide.
Dialog'un en çok genişliği: daha uzun metin alt satıra geçer. Çağıranın içeriğini taşıyan dialog bu genişliktedir.

> Kept clear between the dialog and the window's edges, so the scrim still shows around it in a small window. A window narrower than `minWidth` and two margins gives the dialog what is left.
Dialog ile pencerenin kenarları arasında boş bırakılan yer: böylece küçük bir pencerede de dialog'un çevresinde scrim görünür. `minWidth` ile iki kenar boşluğunun toplamından dar bir pencere dialog'a kalan yeri verir.

> How high the dialog floats over the scrim, which is how large its shadow is.
Dialog'un scrim'in üstünde ne kadar yüksekte durduğu, yani gölgesinin ne kadar büyük olduğu.

> The size of the icon above the title.
Başlığın üstündeki ikonun boyutu.

> The dialog's shadow, drawn as a page draws one, in place of `elevation`. Unspecified keeps the elevation.
Diyaloğun `elevation`'ın yerine bir sayfanın çizdiği gibi çizilen gölgesi. Belirsiz olursa yükseltiyi korur.

> The tile the icon stands in the middle of, its width and its height, in `DialogColors.iconContainer`: unspecified in the preset, which is none, the icon standing bare.
İkonun ortasında durduğu karo, eni ve boyu, `DialogColors.iconContainer` renginde: hazır stilde belirsiz, bu da karo yok, ikon çıplak durur demektir.

> The corners of that tile: unspecified, the medium step of the shape scale.
O karonun köşeleri: belirsizse biçim ölçeğinin orta adımı.

> Where the icon, the title and the message stand across the dialog: unspecified, the title in the middle under an icon and at the start without one; `Alignment.Start` sets the three at the start, as a design that reads a question from its edge does.
İkonun, başlığın ve mesajın diyalog boyunca nerede durduğu: belirsizse bir ikonun altında başlık ortada, ikon yoksa başta; `Alignment.Start` üçünü de başa koyar, bir soruyu kenarından okuyan bir tasarımın yaptığı gibi.

> What a `PantrixDialog` is painted with, for a call that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir çağrı için `PantrixDialog`'un boyandığı renkler: verilen renk kullanılır, verilmeyen temanın kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for the title, the message and the icon, unless those are given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen `container` temanın rol renklerinden biriyse başlık, mesaj ve ikon, kendilerine ayrıca renk verilmedikçe, temanın o renkle eşlediği rengi alır. Hiçbir rolde olmayan bir zeminde bu olmaz: üstünde okunan rengi çağıran verir.

> The dialog's fill. The theme's `surface`.
Dialog'un zemini. Temanın `surface`'ı.

> The title. The theme's `textPrimary`.
Başlık. Temanın `textPrimary`'si.

> The message under the title. The theme's `textSecondary`.
Başlığın altındaki mesaj. Temanın `textSecondary`'si.

> The icon above the title. The primary role's `color`.
Başlığın üstündeki ikon. `primary` rolünün `color`'ı.

> The dimming laid over the app behind the dialog, with its own alpha. The theme's `scrim`.
Dialog'un arkasında, uygulamanın üstüne serilen scrim, kendi alfasıyla. Temanın `scrim`'i.

> The tile under the icon, where the style gives one. The primary role's `container`: a question of another tone gives that tone's, with its colour as `icon`.
Stil bir tane veriyorsa ikonun altındaki karo. Birincil rolün `container`'ı: başka bir tondaki bir soru o tonunkini verir, rengini de `icon` olarak.

> What the dialog holds is written in, where it gives no colour of its own. On the theme's own grounds each thing in it keeps the theme's default; on a fill, the colour the theme pairs with it, and the `title`'s where no role has that fill.
Dialog'un tuttuğunun, kendi rengini vermediği yerde yazıldığı renk. Temanın kendi zeminlerinde içindeki her şey temanın varsayılanında kalır; bir dolguda temanın onunla eşlediği renktir, hiçbir rolün olmayan bir dolguda da `title`'ınki.
