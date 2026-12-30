# samples/ClipboardSamples.kt

> Bir metni kopyalamak
Copying a text

> Bir metni kopyalamak. Düğme IBAN'ı panoya koyar ve sonucu kartın "Son olay" satırına yazar. Sistem kopyalananı kendisi gösteriyorsa (Android 13 ve sonrası) uygulama bir şey söylemez: başarıyı ikinci kez duyurmak gürültüdür. Üstteki satır bu cihazın panosunu anlatır (`currentClipboardTraits()`).
Copying a text. The button puts the IBAN on the clipboard and writes the outcome on the card's "Last event" line. Where the system shows what was copied itself (Android 13 and later) the app says nothing: announcing a success twice is noise. The line above describes this device's clipboard (`currentClipboardTraits()`).

> "Yazılabilir: ${if (traits.writable) "evet" else "hayır"} · "
"Writable: ${if (traits.writable) "yes" else "no"} · "

> "sistem duyuruyor: ${if (traits.announcedBySystem) "evet" else "hayır"}"
"announced by the system: ${if (traits.announcedBySystem) "yes" else "no"}"

> "IBAN'ı kopyala"
"Copy the IBAN"

> "IBAN kopyalandı"
"IBAN copied"

> "IBAN kopyalanamadı"
"The IBAN could not be copied"

> "Okunabilir: ${if (clipboard.traits.readable) "evet" else "hayır"}"
"Readable: ${if (clipboard.traits.readable) "yes" else "no"}"

> "Panodakini oku"
"Read the clipboard"

> "Panoda metin yok"
"No text on the clipboard"

> "Panoda: ${text.take(SHOWN)}"
"On the clipboard: ${text.take(SHOWN)}"

> "Yapıştırıldı: ${text.take(SHOWN)}"
"Pasted: ${text.take(SHOWN)}"

> "Yapıştırılan: ${it.take(SHOWN)}"
"Pasted here: ${it.take(SHOWN)}"

> "Şimdi Ctrl+V"
"Now Ctrl+V"

> "Bas, sonra Ctrl+V"
"Press, then Ctrl+V"

> "./gradlew :app:installDebug"
"./gradlew :app:installDebug"

> "Shell"
"Shell"

> "Paylaşım sayfası olmasaydı"
"Were there no share sheet"

> "siparis-4821.csv"
"order-4821.csv"

> "Siparişi gönder"
"Send the order"

> "Sipariş 4821 ekte."
"Order 4821 is attached."

> "Dosya: $result"
"File: $result"

> "Siparişi kaydet"
"Save the order"

> "Başka bir uygulamayla gönder"
"Send with another app"

> "Sipariş 4821"
"Order 4821"

> "Gönderildi"
"Sent"

> "Sayfa kapatıldı"
"The sheet was closed"

> "Paylaşım sayfası açıldı"
"The share sheet opened"

> "Sayfa gösterilemedi"
"The sheet could not be shown"

> "Bağlantıyı kopyala"
"Copy the link"

> "Kopyalandı"
"Copied"

> "Kopyalanamadı"
"Not copied"

> "https://formatico.pantrixui.com/s/2f9"
"https://formatico.pantrixui.com/s/2f9"

> "Ürün,Adet\nDefter,3\nKalem,12\n"
"Item,Count\nNotebook,3\nPencil,12\n"

> "TR33 0006 1005 1978 6457 8413 26"
"TR33 0006 1005 1978 6457 8413 26"

> // Dokunulan ekranda basılabilen bir kart odak almaz; bu kart her zaman alır, bir dokunuş da onu verir.
// On a touch screen a card that is pressed takes no focus; this card always does, and a touch gives it.

> Panodan yapıştırmak
Pasting from the clipboard

> Panodan yapıştırmak. Düğme panodaki metni okur (`readText()`): üstteki örnekte kopyalanan IBAN'ı bulur. Alttaki kart bir yapıştırmayı duyar (`Modifier.onPaste`): bir klavye bağlıyken karta bas, sonra Ctrl+V'ye. İkisi de okuduğunu kartın "Son olay" satırına yazar.
Pasting from the clipboard. The button reads the text on the clipboard (`readText()`): it finds the IBAN copied in the example above. The card below hears a paste (`Modifier.onPaste`): with a keyboard plugged in, press the card, then Ctrl+V. Both write what they read on the card's "Last event" line.

> Yazılamayan bir pano
A clipboard that cannot be written

> Yazılamayan bir pano: içteki bölüm `LocalClipboardTraits`'e `ClipboardTraits(writable = false)` verdi, bir testin panosu olmayan bir cihazı göstermesi gibi. Kod bloğunun kopyalama düğmesine bas: düğme bir başarı göstermez, blok kopyalayamadığını `onCopy(false)` ile söyler ve örnek onu kartın "Son olay" satırına yazar.
A clipboard that cannot be written: the inner section gave `LocalClipboardTraits` a `ClipboardTraits(writable = false)`, as a test shows a device with no clipboard. Press the code block's copy button: the button shows no success, the block says it could not copy with `onCopy(false)`, and the example writes that on the card's "Last event" line.

> Başka bir uygulamaya göndermek
Sending to another app

> Başka bir uygulamaya göndermek: düğme bağlantıyı Android'in paylaşım seçicisine verir, sonucu kartın "Son olay" satırına yazar. Seçici ne seçildiğini söylemez: "açıldı" der, "gönderildi" demez. Anahtarı aç: içteki bölüm `LocalShareSheet`'e hiçbirini vermez, ve düğme bağlantıyı kopyalar.
Sending to another app: the button hands the link to Android's share chooser, and writes what came of it on the card's "Last event" line. The chooser does not say what was chosen: it says "opened", never "sent". Turn the switch on: the section inside gives `LocalShareSheet` none, and the button copies the link.

> Bir dosya göndermek
Sending a file

> Bir dosyayı yanında bir metinle göndermek: uygulamanın kendi yaptığı küçük bir tablo, bir `PantrixFile` olarak. Dosyayı seçilen uygulamaya kütüphanenin kendi sağlayıcısı ödünç verir: uygulamanın manifestine bir şey yazması gerekmez. Dosya almayan bir sayfada (`takesFiles`) düğme dosyayı kaydeder (`rememberFileSaver`).
Sending a file with a text beside it: a small table the app made itself, as a `PantrixFile`. The library's own provider lends the file to the app that is chosen: the app has nothing to write in its manifest. Where the sheet takes no files (`takesFiles`) the button saves the file (`rememberFileSaver`).

> Pano, düz metin için. Compose'un panosu bir `ClipEntry` alır ve verir; `PantrixClipboard` bir metni tek bir çağrıyla koyar, oraya varıp varmadığını söyler ve panodaki metni okur.
The clipboard, for plain text. Compose's clipboard takes and gives a `ClipEntry`; `PantrixClipboard` puts a text there with one call, says whether it got there, and reads the text on the clipboard.

> **Kopyalamak.** `rememberPantrixClipboard()` panoyu verir; `copyText(text, label)` metni koyar ve vardıysa `true` döner. `label`, Android'in panodaki kaydının adıdır.
**Copying.** `rememberPantrixClipboard()` gives the clipboard; `copyText(text, label)` puts the text there and returns `true` if it got there. The `label` is the name of Android's entry on the clipboard.

> **Okumak.** `readText()` panodaki düz metni verir, yoksa `null`. Android 12 ve sonrası, uygulama panoyu okuyunca bunu ekranın altında kısa bir bildirimle söyler.
**Reading.** `readText()` gives the plain text on the clipboard, or `null` where there is none. From Android 12 on, the system says so in a short note at the bottom of the screen when the app reads the clipboard.

> **Yapıştırmayı duymak.** `Modifier.onPaste` odak düğümün içindeyken bir klavyenin Ctrl+V'sini duyar, içteki bir metin alanı yapıştırmayı kendisi almadıkça.
**Hearing a paste.** `Modifier.onPaste` hears a keyboard's Ctrl+V while the focus is inside the node, unless a text field inside takes the paste itself.

> **Panonun huyu.** `ClipboardTraits` panonun nasıl olduğunu söyler: yazılabilir mi (`writable`), okunabilir mi (`readable`), sistem kopyalananı kendisi gösteriyor mu (`announcedBySystem`). Android 13 ve sonrası kopyalananı kendisi gösterir ve uygulamadan bir daha söylememesini ister.
**The clipboard's traits.** `ClipboardTraits` says what the clipboard is like: whether it can be written (`writable`), whether it can be read (`readable`), whether the system shows what was copied itself (`announcedBySystem`). Android 13 and later show what was copied themselves and ask the app not to say it again.

> **Bir testte.** `LocalClipboardTraits` panonun huyunu verir: bir test ya da önizleme başka bir huy verir, örneğin hiç yazılamayan bir pano.
**In a test.** `LocalClipboardTraits` gives the clipboard's traits: a test or a preview gives other traits, a clipboard that can never be written, say.

> **Başka bir uygulamaya göndermek.** `rememberShareSheet()` Android'in paylaşım seçicisini verir (`Intent.ACTION_SEND`). Seçici okuyucunun neyi seçtiğini uygulamaya söylemez: `share(text, title)` açıldığını `ShareResult.Started` ile, açılamadığını `ShareResult.Failed` ile söyler. `LocalShareSheet` bir test ya da önizlemede başka bir sayfa, ya da hiçbirini verir; sayfa yoksa `rememberShareSheet()` `null` döner ve ekran kopyalamayı önerir.
**Sending to another app.** `rememberShareSheet()` gives Android's share chooser (`Intent.ACTION_SEND`). The chooser does not tell the app what the reader chose: `share(text, title)` says that it opened with `ShareResult.Started`, and that it could not open with `ShareResult.Failed`. `LocalShareSheet` gives a test or a preview another sheet, or none; where there is no sheet `rememberShareSheet()` gives `null`, and the screen offers to copy instead.

> **Bir dosya göndermek.** `share(files, text, title)` resimleri ve dosyaları (`PantrixFile`) yanlarında bir metinle gönderir. `takesFiles` sayfanın dosya alıp almadığını söyler: Android'in seçicisi alır, bir fonksiyondan yapılan sayfa almaz.
**Sending a file.** `share(files, text, title)` sends pictures and files (`PantrixFile`) with a text beside them. `takesFiles` says whether the sheet takes files: Android's chooser does, and a sheet made of a function does not.
