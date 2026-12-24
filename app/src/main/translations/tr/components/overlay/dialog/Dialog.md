# components/overlay/dialog/Dialog.kt

> A modal decision or message over the app: a title, a message or content, and actions; focus stays inside until it closes.
Uygulamanın üstünde modal bir karar ya da mesaj: bir başlık, bir mesaj ya da içerik ve eylemler; kapanana kadar odak içinde kalır.

> modal, alert dialog, confirmation, popup, prompt, confirm
dialog, diyalog, onay, uyarı penceresi, açılır pencere, onayla

> A decision or a message that stops the app until the user deals with it.
Kullanıcı onunla ilgilenene kadar uygulamayı durduran bir karar ya da mesaj.

> The dialog sits in the middle of the window, above a scrim, and is modal: nothing behind it takes a click, Tab never leaves it, and TalkBack stays inside it. It is shown while `visible` is true and enters and leaves with the theme's motion; it never hides itself. Back, Escape and a click on the scrim call `onDismissRequest` unless `dismissible` is false. The actions the caller puts in `actions` call only their own `onClick`: an action that ends the dialog sets `visible` to false there.
Dialog pencerenin ortasında, bir scrim'in üstünde durur ve modaldır: arkasındaki hiçbir şeye basılamaz, Tab içinden çıkmaz, TalkBack içinde kalır. `visible` true olduğu sürece gösterilir, temanın hareketiyle girer ve çıkar. Kendini hiçbir zaman gizlemez. Geri tuşu, Escape ve scrim'e basmak, `dismissible` false olmadıkça `onDismissRequest`'i çağırır. Çağıranın `actions`'a koyduğu eylemler yalnızca kendi `onClick`'lerini çağırır: dialog'u bitiren bir eylem `visible`'ı orada false yapar.

> A keyboard user starts on the first control, usually the first action, so put the safe choice first: "Cancel" before "Delete". The title is announced when the dialog appears and is its heading. A dialog without one, a `title` that is null or blank, has nothing in its place: what it holds starts at the top.
Klavye kullanan biri ilk kontrolde, çoğunlukla ilk eylemde başlar, bu yüzden güvenli seçeneği başa koy: "Vazgeç", "Sil"den önce. Başlık dialog açılınca duyurulur ve içindekilerin başlığıdır. Başlığı olmayan bir dialog'da, `title` null ya da boşsa, onun yerinde bir şey kalmaz: tuttukları en üstten başlar.

> **Close it to see it leave.** A dialog that has closed composes nothing, so leaving it in the tree with `visible = false` is free, and it leaves with the theme's motion. An open one that is taken out of the composition is gone without it, and that is all it costs: its window closes with it.
**Çıkışını görmek için kapat.** Kapanmış bir dialog hiçbir şey kurmaz, bu yüzden onu ağaçta `visible = false` ile bırakmak hiçbir şeye mal olmaz ve dialog temanın hareketiyle çıkar. Açıkken kompozisyondan çıkarılan dialog bu hareket olmadan gider ve kaybedilen yalnızca budur: penceresi de onunla birlikte kapanır.

> Its corners, its widths and its shadow are its style's (`DialogStyle`). A dialog of a title, a message and actions is as wide as its widest part, between the style's two widths: a short question is narrow, and a long message wraps at the widest. A dialog that holds `content` is as wide as it may be, so that a field or a list in it has room.
Köşeleri, genişlikleri ve gölgesi stilinindir (`DialogStyle`). Başlık, mesaj ve eylemlerden oluşan bir dialog, stilin iki genişliği arasında, en geniş parçası kadar geniştir: kısa bir soru dardır, uzun bir mesaj en geniş hâlinde alt satıra geçer. `content` taşıyan bir dialog olabildiğince geniştir, böylece içindeki bir alana ya da listeye yer kalır.

> whether the dialog is shown. It enters and leaves with the theme's motion.
Dialog'un gösterilip gösterilmediği. Temanın hareketiyle girer ve çıkar.

> called for back, Escape and a click on the scrim while `dismissible`. The dialog stays until `visible` is false.
`dismissible` iken geri tuşunda, Escape'te ve scrim'e basılınca çağrılır. Dialog, `visible` false olana kadar kalır.

> end-aligned buttons, which wrap onto another line when they do not fit. They keep their own test tags.
Sona yaslı, sığmadıklarında alt satıra geçen düğmeler. Kendi test etiketlerini korurlar.

> applied to the dialog itself. The margin it keeps to the window is no part of it.
Dialog'un kendisine uygulanır. Pencereyle arasında bıraktığı boşluk dialog'un parçası değildir.

> what the dialog is about, as a short question or statement: "Delete this file?". Null or blank for none: no line is kept for it, and a screen reader announces no name when the dialog appears.
Dialog'un ne hakkında olduğu, kısa bir soru ya da cümle olarak: "Bu dosya silinsin mi?". Olmayacaksa null ya da boş: ona satır ayrılmaz ve dialog açılınca ekran okuyucu bir ad duyurmaz.

> the explanation under the title. It scrolls with `content` when the window is short.
Başlığın altındaki açıklama. Pencere kısaysa `content` ile birlikte kayar.

> a decorative icon above the title, which then centres.
Başlığın üstünde duran, süs olan bir ikon; verilince başlık ortalanır.

> whether back, Escape and a click on the scrim ask to close. Turn it off only when the user must choose one of `actions`.
Geri tuşunun, Escape'in ve scrim'e basmanın kapatmayı isteyip istemediği. Yalnızca kullanıcının `actions`'tan birini seçmesi gereken yerde false ver.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours. Only the ones it sets change; the rest stay the theme's.
Bu çağrının kendi renkleri. Yalnızca verdikleri değişir, gerisi temanınki kalır.

> a locale-independent key for automation: the dialog's tag is `Dialog_<tagKey>`, on the dialog as it is drawn.
Otomasyon için, dilden bağımsız bir anahtar: dialog'un test etiketi `Dialog_<tagKey>` olur ve çizildiği hâliyle dialog'un kendisine verilir.

> anything else the dialog holds, under the message: a form field, a list of choices. A text in it that is given no style is set in the theme's `body`, as the message is.
Dialog'un taşıdığı başka her şey, mesajın altında: bir form alanı, bir seçenek listesi. İçindeki, stili verilmeyen bir metin, mesaj gibi temanın `body`'siyle yazılır.
