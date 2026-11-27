# components/elements/filedrop/FileItem.kt

> A row for a file the app took: its name, its size or error, how far it is sent, and a button that removes it.
Uygulamanın aldığı bir dosyanın satırı: adı, boyutu ya da hatası, ne kadarının gönderildiği ve onu kaldıran bir düğme.

> upload progress, attachment row, file row, uploaded file, remove file
yükleme ilerlemesi, ek satırı, dosya satırı, yüklenen dosya, dosyayı kaldır

> A file the app took, in a row: its icon, its name, its size or what went wrong with it, how far it is sent, and the button that takes it away. The rows stand under a `PantrixFileDrop`, each for a file the app keeps.
Uygulamanın aldığı bir dosya, bir satırda: ikonu, adı, boyutu ya da onunla ilgili neyin yanlış gittiği, ne kadarının gönderildiği ve onu kaldıran düğme. Satırlar bir `PantrixFileDrop`'un altında, her biri uygulamanın tuttuğu bir dosya için durur.

> A long name is cut in its middle, so that its start and its extension both show: `Quarterly rep….pdf`. The size is written as the language writes one, `1,2 MB` in Turkish; an `error` stands in its place, in the danger colour, and the row's edge turns that colour too. A `progress` draws a bar under the words, filled from the start of the reading direction, and a screen reader hears it as one.
Uzun bir ad ortasından kısaltılır, böylece hem başı hem uzantısı görünür: `Quarterly rep….pdf`. Boyut dilin yazdığı gibi yazılır, Türkçede `1,2 MB`; bir `error` onun yerinde, tehlike renginde durur ve satırın kenarı da o renge döner. Bir `progress` sözlerin altına, okuma yönünün başından dolan bir çubuk çizer; ekran okuyucu onu bir ilerleme çubuğu olarak duyar.

> A screen reader hears the row as one thing, its name and its size or error, and the button apart from it, named for what it removes: `Remove report.pdf`.
Ekran okuyucu satırı tek bir şey olarak duyar, adını ve boyutunu ya da hatasını; düğmeyi ondan ayrı, kaldırdığının adıyla: `Remove report.pdf`.

> what the file is called.
dosyanın adı.

> the row's modifier. The row fills the width it is given.
satırın modifier'ı. Satır kendisine verilen genişliği doldurur.

> how many bytes the file has, or null to say nothing of it.
dosyanın kaç bayt olduğu ya da hiçbir şey söylememek için null.

> what the remove button does, or null for a row with no button.
kaldırma düğmesinin yaptığı ya da düğmesiz bir satır için null.

> how much of the file is sent, from nought to one, or null for no bar.
dosyanın ne kadarının gönderildiği, sıfırdan bire, ya da çubuk olmaması için null.

> what went wrong with the file, in the place of its size, or null.
dosyayla ilgili neyin yanlış gittiği, boyutunun yerinde, ya da null.

> what stands before the name: a file by default.
adın önünde duran: varsayılan olarak bir dosya.

> whether the remove button can be pressed. A row that cannot is drawn faint.
kaldırma düğmesine basılıp basılamayacağı. Basılamayan satır soluk çizilir.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> the row's automation key: it is `FileItem_<tagKey>`, and its button's `IconButton_remove` inside it. Tagged only when given one.
satırın otomasyon anahtarı: `FileItem_<tagKey>` olur, düğmesininki de onun içinde `IconButton_remove`. Yalnızca anahtar verildiğinde etiketlenir.
