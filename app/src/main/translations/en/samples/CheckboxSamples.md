# samples/CheckboxSamples.kt

> Etiket ve yardım metni
Label and supporting text

> En yalın hâli: `checked` durumu okur, `onCheckedChange` istenen değeri bildirir. `label` kutunun yanında, `supportingText` altında durur ve üçü tek bir hedeftir. Yazıya bas: kutu yine değişir.
Its plainest form: `checked` reads the state, and `onCheckedChange` reports the value that is asked for. `label` stands beside the box and `supportingText` under it, and the three are one target. Press the text: the box still changes.

> "Haftalık bülten"
"Weekly newsletter"

> "Haftada bir e-posta; istediğiniz zaman bırakabilirsiniz"
"One email a week; you can unsubscribe at any time"

> "Kargo durumu"
"Shipping status"

> "Kampanyalar"
"Promotions"

> "Hesap güvenliği"
"Account security"

> "Tüm bildirimler"
"All notifications"

> "Gizlilik bildirimini okudum"
"I have read the privacy notice"

> "Teşekkürler"
"Thank you"

> "Devam etmek için bu kutuyu işaretleyin"
"Check this box to continue"

> "Devam etmek için koşulları kabul edin"
"Accept the terms to continue"

> "Kullanım koşullarını kabul ediyorum"
"I accept the terms of use"

> "Göndermeden önce okuyabilirsiniz"
"You can read them before sending"

> "Gönder"
"Send"

> "Form gönderildi"
"Form sent"

> "Devre dışı"
"Disabled"

> "Salt okunur"
"Read-only"

> "Basılmaz; yalnızca durumunu gösterir"
"Cannot be pressed; it only shows its state"

> "$number numaralı siparişi seç"
"Select order $number"

> "Sipariş $number"
"Order $number"

> "Hazırlanıyor"
"Preparing"

> "${selected.size} sipariş seçili"
"Orders selected: ${selected.size}"

> "Hediye paketi"
"Gift wrap"

> "Kutunun dolgusu ve işareti dışarıdan verildi"
"The box's fill and tick were given by the caller"

> "Hediye notu"
"Gift note"

> "Aynı renkler verildi; devre dışı kutu temanın renginde kalır"
"The same colours were given; a disabled box stays in the theme's colour"

> "Büyük kutu, kalın çizgi"
"Large box, thick line"

> "Köşeli kutu"
"Square box"

> "Fotoğrafları yedekle"
"Back up photos"

> "Kişileri yedekle"
"Back up contacts"

> Üç durum: tümünü seç
Three states: select all

> `PantrixTriStateCheckbox` üçüncü bir durumu çizer. Altındaki kutuların bir kısmı seçiliyken "Tüm bildirimler" ne işaretli ne boştur: bir çizgi gösterir ve ekran okuyucuya öyle okunur.
`PantrixTriStateCheckbox` draws a third state. While some of the boxes under it are selected, "All notifications" is neither checked nor unchecked: it shows a dash, and that is how a screen reader reads it.

> Durumu kutu değil, çağıran hesaplar: hepsi seçiliyse `On`, hiçbiri seçili değilse `Off`, arada `Indeterminate`. `onClick` yalnızca basıldığını bildirir; burada hepsini seçer, hepsi seçiliyken hepsini bırakır.
The caller works out the state, not the box: `On` if all are selected, `Off` if none is selected, `Indeterminate` in between. `onClick` only reports that it was pressed; here it selects them all, and when all are selected it clears them all.

> Hata
Error

> `error` kutuyu ve yardım metnini temanın `danger` rolüne çevirir ve ekran okuyucuya girdinin geçersiz olduğu söylenir. Hata sürerken yardım metni mesajın kendisidir: neyin düzeltileceğini o söyler.
`error` turns the box and the supporting text to the theme's `danger` role, and a screen reader is told the input is invalid. While the error lasts, the supporting text is the message itself: it says what to put right.

> Burada hatayı örnek kendisi hesaplar: kutu boşken `error` true'dur. Kutuyu işaretle: renk ve metin eski hâline döner.
Here the example works out the error itself: `error` is true while the box is unchecked. Check the box: the colour and the text go back to what they were.

> Bir forma bağlı onay
Consent bound to a form

> `field` alan `PantrixCheckbox` bir formun alanına bağlıdır: değerini, hatasını ve adını alandan alır; `checked` ve `onCheckedChange` verilmez. Alanın kimliği otomasyon anahtarıdır: bu kutu `Checkbox_terms`'tir.
The `PantrixCheckbox` that takes a `field` is bound to a field of a form: it gets its value, its error and its name from the field; `checked` and `onCheckedChange` are not given. The field's id is the automation key: this box is `Checkbox_terms`.

> Kutuyu işaretlemeden "Gönder"e bas: `Rules.mustBeTrue` kuralının mesajı yardım metninin yerine geçer ve odak kutuya gider. Kutu işaretlenince mesaj kalkar; form gönderilince uygulamanın snackbar'ı haber verir.
Press "Send" without checking the box: the message of the `Rules.mustBeTrue` rule takes the place of the supporting text, and the focus goes to the box. When the box is checked the message goes away; when the form is submitted, the app's snackbar lets you know.

> Devre dışı ve salt okunur
Disabled and read-only

> `enabled = false` kutuyu devre dışı renklerle çizer: kutu basış almaz ve ekran okuyucuya devre dışı olduğu söylenir.
`enabled = false` draws the box in the disabled colours: the box takes no press, and a screen reader is told it is disabled.

> `onCheckedChange = null` ise kutu salt okunurdur: basış ve odak almaz, renkleri değişmez, adını ve durumunu yine söyler. Yalnızca neyin seçildiğini göstermek içindir.
With `onCheckedChange = null` the box is read-only: it takes no press and no focus, its colours do not change, and it still says its name and its state. It is only for showing what was selected.

> Etiketsiz: bir listenin satırında
Without a label: in a row of a list

> Etiketi olmayan kutu: bir tablonun ya da bir listenin satırında yazı zaten satırın içindedir. Kutunun adını ekran okuyucuya `contentDescription` söyler: "1042 numaralı siparişi seç".
A box without a label: in a row of a table or a list, the text is already in the row. `contentDescription` tells a screen reader the box's name: "Select order 1042".

> Satırdaki yazı kutunun parçası değildir: basılan yer kutu ve çevresinde ayrılan dokunma hedefidir.
The text in the row is no part of the box: what is pressed is the box and the touch target reserved around it.

> Kendi renkleri
Its own colours

> `colors` yalnızca verilen alanları değiştirir: "Hediye paketi" kutusunun dolgusu uygulamanın kendi morundadır, işareti o morun üstünde okunan renktedir; kenarı temanın renginde kalır. Kutuyu boşalt: kenarı öteki kutularınkiyle aynıdır.
`colors` changes only the fields that are given: the fill of the "Gift wrap" box is in the app's own purple, and its tick in the colour that reads on that purple; its edge stays in the theme's colour. Uncheck the box: its edge is the same as the other boxes'.

> Bu renkler basılabilen ve hatasız bir kutunundur. İkinci kutuya da aynı renkler verildi, ama devre dışıdır: temanın devre dışı renkleriyle çizilir. Hatalı bir kutu da temanın `danger` rolünde kalır.
These are the colours of a box that can be pressed and is not in error. The second box was given the same colours too, but it is disabled: it is drawn in the theme's disabled colours. A box in error stays in the theme's `danger` role as well.

> Stil
Style

> `style` tek bir kutunun geometrisini değiştirir: `size` kutunun boyu, `shape` köşeleri, `strokeWidth` kenarın ve işaretin çizgi kalınlığıdır. Yalnızca verilen alanlar değişir; gerisi temanın stilinden gelir.
`style` changes the geometry of one box: `size` is the box's size, `shape` its corners, and `strokeWidth` the thickness of the lines of the edge and the tick. Only the fields that are given change; the rest comes from the theme's style.

> İlk kutu 24dp'dir ve çizgisi 3dp; ikincinin köşeleri yuvarlatılmamıştır. Kutunun rengi stilin parçası değildir: o durumdan ve `colors`'tan gelir.
The first box is 24dp and its line is 3dp; the second has square corners. The box's colour is no part of the style: it comes from the state and from `colors`.

> Kutu sonda
The box at the end

> Kutu etiketin sonunda (`controlPosition = ControlPosition.End`): bir listenin seçenekleri, kutular sütunun sonunda alt alta. Satırlar sütunun genişliğini alır (`Modifier.fillMaxWidth()`).
The box at the end of the label (`controlPosition = ControlPosition.End`): a list's options, the boxes one under another at the column's end. The rows take the column's width (`Modifier.fillMaxWidth()`).

> İşaretli ya da boş bir kutu ve yanındaki etiket. Birbirinden bağımsız seçenekler içindir: bir bültene abone olmak, bir koşulu kabul etmek, bir listeden birkaç satırı seçmek. `PantrixTriStateCheckbox` üçüncü bir durumu da gösterir: altındaki satırların bir kısmı seçiliyken ne işaretli ne boş olan "tümünü seç" kutusu.
A box that is checked or not, and the label beside it. It is for options that are independent of each other: subscribing to a newsletter, accepting a condition, selecting a few rows of a list. `PantrixTriStateCheckbox` shows a third state too: the "select all" box, which is neither checked nor unchecked while some of the rows under it are selected.

> Kutu kendiliğinden bir şey değiştirmez: `checked` ne diyorsa odur. Basış, istenen değeri `onCheckedChange` ile bildirir; durumu çağıran tutar.
The box changes nothing by itself: it is whatever `checked` says. A press reports the value that is asked for with `onCheckedChange`; the caller keeps the state.

> **Tek hedef.** Kutu, etiket ve yardım metni tek bir hedeftir: yazıya basmak da kutuyu değiştirir. Kutu ne kadar küçük olursa olsun satır, dokunma hedefi kadar (48dp) yer tutar.
**One target.** The box, the label and the supporting text are one target: a press on the text changes the box too. However small the box is, the row takes as much room as the touch target (48dp).

> **Etiket ve yardım metni.** `label` kutunun yanında, `supportingText` onun altında daha küçük bir yazıyla durur. Kutu, yazı kaç satır sürerse sürsün, etiketin ilk satırındadır.
**Label and supporting text.** `label` stands beside the box, and `supportingText` under it in smaller text. The box is on the label's first line, however many lines the text runs to.

> **Üç durum.** `PantrixTriStateCheckbox` bir `ToggleableState` alır: işaretli, boş ya da belirsiz. Belirsiz kutu bir çizgi çizer ve ekran okuyucuya boş diye değil, belirsiz diye okunur. Basışın neye yol açacağını çağıran söyler.
**Three states.** `PantrixTriStateCheckbox` takes a `ToggleableState`: checked, unchecked or indeterminate. An indeterminate box draws a dash, and is read to a screen reader as indeterminate, not as unchecked. What a press leads to is the caller's to say.

> **Hata.** `error` kutuyu ve yardım metnini temanın `danger` rolüne çevirir; ekran okuyucuya girdinin geçersiz olduğu söylenir.
**Error.** `error` turns the box and the supporting text to the theme's `danger` role; a screen reader is told the input is invalid.

> **Form.** `field` alan `PantrixCheckbox` değerini, hatasını ve adını formun alanından alır. Kuralın mesajı ilk değişiklikten sonra ya da form gönderilmek istendiğinde görünür ve yardım metninin yerine geçer.
**Form.** The `PantrixCheckbox` that takes a `field` gets its value, its error and its name from the form's field. The rule's message shows after the first change or on an attempt to submit the form, and takes the place of the supporting text.

> **Salt okunur ve devre dışı.** `onCheckedChange` null ise kutu salt okunurdur: basış ve odak almaz, adını ve durumunu yine söyler. `enabled = false` kutuyu devre dışı renklerle çizer.
**Read-only and disabled.** If `onCheckedChange` is null the box is read-only: it takes no press and no focus, and still says its name and its state. `enabled = false` draws the box in the disabled colours.

> **Kendi renkleri.** `CheckboxColors` dolguyu, işareti ve kenarı ayrı ayrı alır; verilmeyen temanın rolünde kalır. Devre dışı ve hatalı kutu, renk verilse de temanın renkleriyle çizilir.
**Colours of its own.** `CheckboxColors` takes the fill, the tick and the edge separately; one that is left out stays in the theme's role. A disabled box and a box in error are drawn in the theme's colours even when colours are given.

> **Stil.** `CheckboxStyle` kutunun boyunu, köşelerini ve çizgi kalınlığını değiştirir. Kutu 18dp'dir, köşeleri şekil ölçeğinin küçük adımıdır.
**Style.** `CheckboxStyle` changes the box's size, its corners and the thickness of its lines. The box is 18dp; its corners are the small step of the shape scale.

> **Kutu sonda.** `controlPosition = ControlPosition.End` kutuyu etiketin sonuna koyar: satıra bir genişlik verilince kutu onun sonunda durur.
**The box at the end.** `controlPosition = ControlPosition.End` puts the box at the end of the label: given a width, the row has the box at its end.

> **Ekran okuyucu.** Tek bir onay kutusu okunur: adı etiketidir, durumu temanın diliyle söylenir. Etiketi olmayan kutunun adını `contentDescription` verir.
**Screen reader.** One checkbox is read: its name is its label, and its state is said in the theme's language. A box without a label gets its name from `contentDescription`.

> **Hareket.** İşaret çizilerek gelir ve gider, dolgu onunla birlikte belirir ve solar. Hareketin azaltıldığı temada ikisi de bir anda olur.
**Motion.** The tick is drawn on and off, and the fill fades in and out with it. Where the theme's motion is reduced, both happen at once.
