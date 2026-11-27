# samples/StatusBarSamples.kt

> Bir belgenin durumu
A document's status

> Bir belgenin durumu, seçilen genişlikte: geçerli olduğu bir etiketle, boyutu özetini açan bir düğmeyle; sonunda imlecin yeri ve metnin düzeni. Daraldıkça önce metnin düzeni, sonra imlecin yeri "…" menüsüne düşer.
A document's status, at the width chosen: that it is valid, in a tag, and its size, in a button that opens its summary; at the end the caret's place and the text's layout. As the bar narrows, the text's layout falls into the "…" menu first, and then the caret's place.

> "640 dp"
"640 dp"

> "320 dp"
"320 dp"

> "Özet açık."
"The summary is open."

> "Özet kapalı: boyuta bas."
"The summary is closed: press the size."

> "Geçerli"
"Valid"

> "41 satır · 742 B"
"41 lines · 742 B"

> "Özeti kapat, 742 B"
"Close the summary, 742 B"

> "Özeti göster, 742 B"
"Show the summary, 742 B"

> "Sat 12, Süt 4"
"Ln 12, Col 4"

> "UTF-8 · LF · 2 boşluk"
"UTF-8 · LF · 2 spaces"

> "Bitir"
"Finish"

> "Kaydet"
"Save"

> "Kaydediliyor…"
"Saving…"

> "Kaydedildi"
"Saved"

> "Düzenleyicinin durumu"
"Editor status"

> "main"
"main"

> "3 değişiklik"
"3 changes"

> Değişince söylenen bir durum
A status said when it changes

> Okuyucunun beklediği bir durum: kaydedilirken "Kaydediliyor…", bitince "Kaydedildi". `live` verildiği için TalkBack her değişikliği söyler. Barın adı burada "Düzenleyicinin durumu"dur.
A status the reader waits on: "Saving…" while it saves, "Saved" when it is done. Since it is given `live`, TalkBack says each change. The bar's name here is "Editor status".

> Kendi stili ve renkleri
Its own style and colours

> Kendi stiliyle ve renkleriyle: daha alçak bir bar, uygulamanın dolgusu ve çizgisi, seçili düğmenin rengi.
In its own style and colours: a lower bar, the app's fill and line, and the selected button's colour.

> Bir ekranın ya da bir bölmenin altında, işlerin nasıl durduğunu söyleyen kısa bar: başında bir belgenin geçerliliği ve boyutu, sonunda imlecin satırı ve sütunu, metnin kodlaması. Düğmeleri barın boyunda kalır ve barın dışından da basılır.
The short bar at the bottom of a screen or a pane that says how things stand: at its start a document's validity and size, at its end the caret's line and column and the text's encoding. Its buttons keep the bar's height and are pressed past it too.

> **Öğeler.** `start` ve `end` bir `StatusBarScope`'un öğeleriyle yazılır: `text` sözcükler, `button` bir düğme, `item` uygulamanın kendi öğesi, menüdeki sözcüğüyle.
**Items.** `start` and `end` are written as the items of a `StatusBarScope`: `text` words, `button` a button, `item` the app's own item, with its words for the menu.

> **Basış.** Bar 32dp, düğmeleri 24dp yüksekliğindedir. 48dp'lik dokunma hedefinden küçük bir düğme, çizdiğinin dışından, barın altından ve üstünden, yanlarındaki boşluğun yarısından da basılır. Bu yüzden barın üstündekinin birkaç dp'si düğmenindir.
**Pressing.** The bar is 32dp tall and its buttons 24dp. A button smaller than the 48dp touch target is pressed past what it draws too, above and under the bar and in half of the room beside it. So a few dp of what stands above the bar are the button's.

> **Sığmayan.** En düşük `priority`'den başlayarak sondaki "…" düğmesinin menüsüne düşer, eşitlerden sondaki önce; menüde bir düğme basılan, sözcükler okunan bir satırdır.
**What does not fit.** It falls into the menu of the "…" button at the end, the lowest `priority` first, and of two alike the later one; in the menu a button is a row that is pressed, words a row that is read.

> **Ekran okuyucu.** Bar tek bir gruptur, adı `contentDescription` ya da temanın "Durum" sözü. `live` verilen sözcükler her değiştiğinde söylenir; imlecin konumu gibi her tuşta değişene verilmez. Seçili bir düğme seçili olarak okunur.
**Screen reader.** The bar is one group, named `contentDescription` or the theme's word "Status". Words given `live` are said each time they change; it is not given to what changes with every key, as a caret's place. A selected button is read as selected.

> **Tanılama.** Tanılama, düğmenin basıldığı alanı ölçer; yanındakilerin hedefinden az yer bıraktığı bir düğmeyi `SmallTouchTarget` olarak bildirir.
**Diagnostics.** The diagnostics measure the room a button is pressed in, and report a button its neighbours leave less than the target as `SmallTouchTarget`.

> **Otomasyon.** `tagKey` ile bar `StatusBar_<tagKey>`, öğeleri barda da menüde de `Item_<key>`, "…" düğmesi `More_items` olur.
**Automation.** With `tagKey` the bar is `StatusBar_<tagKey>`, its items `Item_<key>` in the bar and in the menu alike, and the "…" button `More_items`.

> **Stil ve renk.** `StatusBarStyle` yüksekliği, uçlardaki ve öğeler arasındaki yeri, `StatusBarColors` dolguyu, üstteki çizgiyi, sözcükleri ve seçili düğmenin rengini verir.
**Style and colour.** `StatusBarStyle` gives the height and the room at the ends and between items, `StatusBarColors` the fill, the line over the bar, the words and the selected button's colour.
