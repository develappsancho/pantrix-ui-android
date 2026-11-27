# foundation/files/PantrixFileType.kt

> A kind of file an app takes: a MIME type, whose subtype may be a wildcard (`image` with any subtype is `Images`'s), and the extensions files of that kind are named with.
Bir uygulamanın aldığı bir dosya türü: alt türü joker olabilen bir MIME türü (`image` ve her alt türü `Images`'ındır) ve o türdeki dosyaların adlandırıldığı uzantılar.

> The system's picker is told the kind by its MIME type. A file fits the kind when its MIME type does or its extension is one of `extensions`, so a file whose provider could not say what it holds is still known by its name.
Sistemin seçicisine tür MIME türüyle söylenir. Bir dosya, MIME türü uyduğunda ya da uzantısı `extensions`'tan biri olduğunda türe uyar; böylece sağlayıcısı ne tuttuğunu söyleyemeyen bir dosya da adıyla tanınır.

> the kind's MIME type: `type/subtype`, either of which may be `*`.
türün MIME türü: `type/subtype`, ikisinden biri `*` olabilir.

> the extensions files of the kind are named with, without their dot, in any case.
o türdeki dosyaların adlandırıldığı uzantılar, noktasız, büyük ya da küçük harfle.

> Whether `file` is of this kind: its MIME type is, or its name ends in one of the extensions.
`file`'ın bu türden olup olmadığı: MIME türü uyuyorsa ya da adı uzantılardan biriyle bitiyorsa.

> Every file.
Her dosya.

> Pictures: photos, screenshots, drawings. Where only these are taken, the phone opens its photo picker.
Resimler: fotoğraflar, ekran görüntüleri, çizimler. Yalnızca bunlar alınıyorsa telefon fotoğraf seçicisini açar.

> Films and recordings with pictures.
Filmler ve görüntülü kayıtlar.

> Sound: music, voice notes.
Ses: müzik, sesli notlar.

> PDF documents.
PDF belgeleri.

> Plain text, of any kind: notes, logs, comma-separated values.
Her türden düz metin: notlar, günlükler, virgülle ayrılmış değerler.
