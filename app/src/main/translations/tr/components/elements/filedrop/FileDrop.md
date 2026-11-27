# components/elements/filedrop/FileDrop.kt

> A zone that opens Android's file picker when pressed and takes the files dropped on it, screened by kind, size and number.
Basınca Android'in dosya seçicisini açan ve üstüne bırakılan dosyaları türüne, boyutuna ve sayısına göre süzerek alan bir alan.

> upload, dropzone, file picker, drag and drop, file input, attachment
dosya yükleme, yükle, bırakma alanı, dosya seçici, sürükle bırak, ek

> Somewhere to give the app a file: a zone with a dashed edge that opens Android's picker when it is pressed, and takes the files dropped on it from another app or another window.
Uygulamaya dosya verilen yer: basılınca Android'in seçicisini açan, üstüne başka bir uygulamadan ya da başka bir pencereden bırakılan dosyaları alan, kesik kenarlı bir bölge.

> The press is the way in a phone is used by, and the only one where nothing is dragged in: a keyboard, a screen reader. The zone says so in its words, which put the picker first and the drop after it. Where only pictures are taken (`PantrixFileType.Images`), the press opens Android's photo picker.
Basmak bir telefonun kullanıldığı giriş yoludur ve hiçbir şeyin sürüklenmediği yerde tek yoldur: bir klavye, bir ekran okuyucu. Bölge bunu sözleriyle de söyler: önce seçiciyi, sonra bırakmayı söyler. Yalnızca görsel alınıyorsa (`PantrixFileType.Images`) basmak Android'in fotoğraf seçicisini açar.

> What is chosen or dropped is screened before the app is handed it: a file of a kind not in `accept`, one larger than `maxSize`, and, where only one is taken, every one after the first go to `onRejected` with the reason, and the rest to `onFiles`. The zone keeps nothing: what was taken is the app's to list, with `PantrixFileItem`s under the zone, and what was not is the app's to say, in `supportingText` with `error`. A screen reader is told politely how many files the zone took and how many it did not.
Seçilen ya da bırakılan, uygulamaya verilmeden önce elenir: `accept`'te olmayan türden bir dosya, `maxSize`'tan büyük olan ve yalnızca bir dosya alınıyorsa ilkinden sonraki her biri nedeniyle `onRejected`'a gider, gerisi `onFiles`'a. Bölge hiçbir şey tutmaz: alınanı bölgenin altında `PantrixFileItem`'larla listelemek de, alınmayanı `supportingText` ve `error` ile söylemek de uygulamanın işidir. Ekran okuyucuya bölgenin kaç dosya aldığı ve kaçını almadığı kibarca söylenir.

> Nothing is read here: a `PantrixFile` reads its bytes when the app asks it to, which a large file should be read for off the screen's work, and sent where it goes as it is read.
Burada hiçbir şey okunmaz: bir `PantrixFile` baytlarını uygulama isteyince okur; büyük bir dosya ekranın işinin dışında okunmalı ve okundukça gideceği yere gönderilmelidir.

> handed the files the zone took, at least one, in the order they came.
bölgenin aldığı dosyalar, en az bir tane, geldikleri sırayla ona verilir.

> the zone's modifier, with its supporting text. The zone fills the width it is given.
bölgenin modifier'ı, yardım metniyle birlikte. Bölge kendisine verilen genişliği doldurur.

> the kinds of file the zone takes. The picker shows only these.
bölgenin aldığı dosya türleri. Seçici yalnızca bunları gösterir.

> whether the zone takes more than one file at a time.
bölgenin bir seferde birden fazla dosya alıp almadığı.

> the most bytes a file the zone takes may have, or null for any size.
bölgenin aldığı bir dosyanın en çok kaç bayt olabileceği ya da her boyut için null.

> handed the files the zone did not take, each with why, at least one.
bölgenin almadığı dosyalar, her biri nedeniyle, en az bir tane, ona verilir.

> what the zone says first, or null for the theme's "Choose files". A screen reader names the zone by it.
bölgenin ilk söylediği, ya da temanın "Choose files" sözü için null. Ekran okuyucu bölgeyi onunla adlandırır.

> a line under the zone: what it takes and how large, or what was wrong.
bölgenin altında bir satır: ne aldığı ve ne büyüklükte, ya da neyin yanlış olduğu.

> whether the zone takes anything: a press or a drop. A zone that does not is drawn faint.
bölgenin bir şey alıp almadığı: bir basış ya da bir bırakma. Almayan bölge soluk çizilir.

> whether the zone shows that what it was given was not right: its edge and its supporting text in the danger colour. A screen reader hears the supporting text as the error.
bölgenin, kendisine verilenin doğru olmadığını gösterip göstermediği: kenarı ve yardım metni tehlike renginde. Ekran okuyucu yardım metnini hata olarak duyar.

> what a press opens: Android's own picker, or a test's.
bir basışın açtığı: Android'in kendi seçicisi ya da bir testinki.

> the zone's interactions: its press, its hover and its focus.
bölgenin etkileşimleri: basışı, üstüne gelinmesi ve odağı.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this zone's own colours: the ones it sets, with the theme's for the rest.
bu bölgenin kendi renkleri: verdikleri, gerisi temanın.

> what the zone says under its `label`, or null for the theme's words: the other way in, "or drop them here".
bölgenin `label`'ının altında söylediği, ya da temanın sözleri için null: öteki yol, "or drop them here".

> what the zone says in place of its `label` while something is dragged over it, or null for the theme's "Drop to add".
üstüne bir şey sürüklenirken bölgenin `label`'ı yerine söylediği, ya da temanın "Drop to add"'i için null.

> the zone's automation key: it is `FileDrop_<tagKey>`.
bölgenin otomasyon anahtarı: `FileDrop_<tagKey>` olur.
