# components/elements/image/Image.kt

> A picture in its own colours, such as a photo, an illustration or a logo; decorative unless it is given a content description.
Kendi renkleriyle bir resim: fotoğraf, çizim ya da logo; bir içerik açıklaması verilmedikçe süs sayılır.

> picture, photo, illustration, logo, bitmap, painter
resim, görsel, fotoğraf, çizim, logo, bitmap

> A picture: a photo, an illustration, a logo. Unlike `PantrixIcon`, it keeps its own colours unless `colorFilter` changes them. `contentDescription` describes it for screen readers; leave it null for a decorative picture, which is then hidden from them.
Bir resim: bir fotoğraf, bir çizim, bir logo. `PantrixIcon`'dan farklı olarak, `colorFilter` değiştirmedikçe kendi renklerini korur. `contentDescription` resmi ekran okuyucuya anlatır. Süs olan bir resimde null bırakılır ve resim ekran okuyucudan gizlenir.

> the picture.
resim.

> the image's modifier: its size, above all.
görselin modifier'ı: her şeyden önce boyutu.

> what a screen reader says the picture shows, or null for a decorative picture, which is then hidden from them.
ekran okuyucunun resmin ne gösterdiğini söylediği metin, ya da süs olan bir resim için null; süs olan resim ekran okuyuculardan gizlenir.

> what changes the picture's colours, or null to keep its own.
resmin renklerini değiştiren, ya da kendi renklerini korumak için null.

> where the picture stands in its bounds where it does not fill them.
resmin, sınırlarını doldurmadığında bu sınırlar içinde nerede durduğu.

> how the picture is fitted into its bounds: whole and within them unless told.
resmin sınırlarına nasıl sığdırıldığı: başka bir şey söylenmedikçe bütünüyle ve sınırların içinde.

> how opaque the picture is drawn, from 0 to 1.
resmin ne kadar opak çizildiği, 0'dan 1'e.

> the image's automation key: the image is `Image_<tagKey>`. Without one it has no tag.
görselin otomasyon anahtarı: görsel `Image_<tagKey>`'dır. Anahtar yoksa etiketi olmaz.

> `PantrixImage` from a vector.
Bir vektörden `PantrixImage`.

> the picture, a vector.
resim, bir vektör.

> `PantrixImage` from a bitmap; `filterQuality` is how it is sampled when it is drawn larger or smaller.
Bir bitmap'ten `PantrixImage`. `filterQuality`, bitmap daha büyük ya da daha küçük çizilirken nasıl örnekleneceğini söyler.

> the picture, a bitmap.
resim, bir bitmap.
