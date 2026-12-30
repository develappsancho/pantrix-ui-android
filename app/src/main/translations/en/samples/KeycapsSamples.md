# samples/KeycapsSamples.kt

> Bir komutun kısayolu
A command's shortcut

> Komutların listesi: adı solda, kısayolu sağda kapaklarda.
A list of commands: the name on the left, the shortcut on the right on its caps.

> "Ya da bu ekranın herhangi bir yerinde "
"Or press "

> " tuşlarına bas."
" anywhere on this screen."

> "Biçimlendir"
"Format"

> "Palet"
"Palette"

> "Kaydet"
"Save"

> "Kopyala"
"Copy"

> "Gönder"
"Send"

> "Duraklat"
"Pause"

> "Yardım"
"Help"

> Tuşların sırası ve yazılışı
The keys' order and how they are written

> Değiştiriciler, kısayol hangi sırayla yazılmış olursa olsun, basıldıkları sırayla çizilir: önce `Ctrl`, sonra `Alt`, sonra `Shift`, en sonda tuş. Kapakların sözleri `keys()`'ten gelir; altındaki satır `written()`'ın yazdığıdır, ekran okuyucunun okuduğu da odur.
The modifiers are drawn in the order they are pressed, whatever order the shortcut was written in: `Ctrl` first, then `Alt`, then `Shift`, and the key last. The caps' words come from `keys()`; the line under them is what `written()` writes, and it is what a screen reader reads too.

> Bir cümlenin içinde
In a sentence

> Küçük kapaklar bir cümlenin içinde: üç parça da `alignByBaseline` ile aynı taban çizgisinde durur. Uzun bir paragraf kırılırken kapakları yanına almaz; kısa bir ipucu içindir.
Small caps in a sentence: all three parts stand on one baseline with `alignByBaseline`. A long paragraph that breaks does not take the caps along; this is for a short hint.

> Kendi renkleri ve ölçüleri
Colours and sizes of its own

> Kendi renkleri ve ölçüleriyle: bilgi dolgusunun üstünde, dolgusuz ve kenarı yazının renginde kapaklar; kapaklar arasında daha az yer, daha geniş kapaklar.
In colours and sizes of their own: caps on the info fill, without a fill of their own and edged in the words' colour; less room between the caps, and wider caps.

> Bir klavye kısayolunun tuşları, her biri kendi kapağında: bir menünün, bir kısayol listesinin ya da bir ipucunun kısayolu yazdığı gibi. Kısayol bir `PantrixShortcut`'tır; bir tabletin ya da bir telefonun klavyesi takılıyken çalışan kısayollar böyle gösterilir.
The keys of a keyboard shortcut, each on a cap of its own: as a menu, a list of shortcuts or a hint writes a shortcut. The shortcut is a `PantrixShortcut`; this is how the shortcuts that work while a keyboard is plugged into a tablet or a phone are shown.

> **Tuşların sırası.** Değiştiriciler basıldıkları sırayla, tuştan önce gelir: `Ctrl` `Alt` `Shift` `F`. Sıra ve adlar kısayolun `keys()`'indendir.
**The keys' order.** The modifiers come before the key, in the order they are pressed: `Ctrl` `Alt` `Shift` `F`. The order and the names are the shortcut's `keys()`.

> **Bir karakter.** `PantrixShortcut('?')` bir tuş değil, bir karakterdir: kapağında kendisi yazar.
**A character.** `PantrixShortcut('?')` is not a key but a character: its cap has the character itself.

> **Boşluk.** Tuşların adları her dilde üstlerinde yazandır; üstünde adı olmayan boşluk tuşu temanın dilinde yazılır: "Space", "Boşluk".
**The space bar.** The keys' names are what is written on them, in every language; the space bar, with no name on it, is written in the theme's language: "Space", "Boşluk".

> **Ekran okuyucu.** Kısayol bir kez, yazıldığı gibi okunur (`written()`): "Ctrl+K". Kapaklar basılmaz ve Tab'ın durağı değildir.
**Screen reader.** The shortcut is read once, as it is written (`written()`): "Ctrl+K". The caps are not pressed and are no stop of Tab.

> **İki boyut.** `KeycapsSize.Medium` bir satırın sonu için (footnote), `KeycapsSize.Small` bir alanın ya da bir başlatıcının sonu için (caption).
**Two sizes.** `KeycapsSize.Medium` for the end of a row (footnote), `KeycapsSize.Small` for the end of a field or a launcher (caption).

> **Cümlenin içinde.** Kapakların ilk taban çizgisi tuşlarınındır: `Modifier.alignByBaseline()` ile hizalanan bir satırda yanındaki yazıyla aynı çizgide durur.
**In a sentence.** The caps' first baseline is their keys': in a row lined up with `Modifier.alignByBaseline()` they stand on the line of the words beside them.

> **Renk ve stil.** `KeycapsColors` ile verilen renk kullanılır, verilmeyen temanınki kalır: dolgu `background`, kenar `border`, tuş `textSecondary`. `KeycapsStyle` köşeyi, kenarı, kapaklar arasını ve her boyutun ölçüsünü değiştirir.
**Colour and style.** A colour given with `KeycapsColors` is used, one left out stays the theme's: the fill `background`, the edge `border`, the key `textSecondary`. `KeycapsStyle` changes the corners, the edge, the room between the caps and each size's room.

> **Otomasyon.** `tagKey` ile kapaklar `Keycaps_<tagKey>` olur; anahtar verilmezse etiketlenmez.
**Automation.** With `tagKey` the caps are `Keycaps_<tagKey>`; without a key they are not tagged.
