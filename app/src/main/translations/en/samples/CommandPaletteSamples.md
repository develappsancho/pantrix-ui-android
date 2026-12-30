# samples/CommandPaletteSamples.kt

> // Çökmeler sunucuda aranır: yazmayı bırakınca bir an sürer ve biter.
// Crashes are searched on the server: once the typing stops it takes a moment, and ends.

> Gruplar, kısayollar ve anahtar sözcükler
Groups, shortcuts and keywords

> Bir dosya düzenleyicisinin komutları, gruplarıyla. Düğmeyle açılır; yazdıkça liste daralır, oklarla gezilir, Enter vurgulanan komutu çalıştırır ve palet kapanır. "Sil" şu an çalıştırılamaz: listededir ama oklar onu atlar. "Görünüm"ü "tema" ya da "karanlık" yazarak da bulursun: anahtar sözcükleri bunlardır. İki komutun etiketinin altında ne yaptığını söyleyen ikinci bir satır var (`supportingText`); arama onu da okur: "adres" yaz.
A file editor's commands, with their groups. A button opens it; typing narrows the list, the arrows walk it, and Enter runs the highlighted command and closes the palette. "Delete" cannot be run now: it is listed, but the arrows pass it by. "Appearance settings" is found by "theme" or "dark" too: those are its keywords. Two commands have a second line under their label that says what they do (`supportingText`); the search reads it too: type "address".

> "Komut paletini aç"
"Open the command palette"

> "Son çalıştırılan: ${ran ?: "yok"}"
"Last run: ${ran ?: "none"}"

> "Not"
"Note"

> "Buraya yaz, sonra Ctrl+B"
"Type here, then Ctrl+B"

> "Biçim komutları"
"Formatting commands"

> "Sorunlarda ara"
"Search the issues"

> "Son açılan: ${ran ?: "yok"}"
"Last opened: ${ran ?: "none"}"

> "Bir sorunun numarası ya da bir sözü"
"An issue's number or a word of it"

> "Bir yere git"
"Go somewhere"

> "Bir sayfanın adını yaz…"
"Type the name of a page…"

> "Bu adla bir sayfa yok"
"No page has that name"

> "Dar paleti aç"
"Open the narrow palette"

> "Konsolda ara"
"Search the console"

> "Çökmeler"
"Crashes"

> "aranıyor"
"searching"

> "Huniler"
"Funnels"

> "1 eşleşme"
"1 match"

> "Eylemler"
"Actions"

> "İzleyiciler projeleri değiştiremez."
"Viewers cannot change projects."

> "↑ ↓ ile gez · ↵ ile aç · esc ile kapat"
"↑ ↓ to move · ↵ to open · esc to close"

> "“$typed” için bir şey yok"
"Nothing for “$typed”"

> "Başka bir söz dene ya da aramayı temizle."
"Try another word, or clear the search."

> "Aramayı temizle"
"Clear search"

> "Ödeme hunisi"
"Checkout funnel"

> "HUNİ"
"FUNNEL"

> "/v1/orders"
"/v1/orders"

> "İstekler"
"Requests"

> "POST"
"POST"

> "usr_8f2a91"
"usr_8f2a91"

> "Kullanıcılar"
"Users"

> "Ortam"
"Environment"

> "Ayarlar"
"Settings"

> "Production"
"Production"

> "Üye davet et"
"Invite a member"

> "Yeni dosya"
"New file"

> "Dosya"
"File"

> "Dosya aç"
"Open file"

> "Yeniden adlandır"
"Rename"

> "Sil"
"Delete"

> "Bağlantıyı kopyala"
"Copy the link"

> "link"
"link"

> "paylaş"
"share"

> "Dosyayı görebilenler için bir adres"
"An address for those who can see the file"

> "Yakınlaştır"
"Zoom in"

> "Görünüm"
"View"

> "Uzaklaştır"
"Zoom out"

> "Görünüm ayarları"
"Appearance settings"

> "tema"
"theme"

> "karanlık"
"dark"

> "açık"
"light"

> "Tema, yazı boyutu, satır aralığı"
"Theme, text size, line spacing"

> "Dosyalarda ara"
"Search the files"

> "Kalın"
"Bold"

> "Biçim"
"Format"

> "İtalik"
"Italic"

> "Biçimi temizle"
"Clear the formatting"

> "Sorunlar"
"Issues"

> "Kodda açık bir API anahtarı"
"An API key left in the code"

> "Günlüğe yazılan bir token"
"A token written to the log"

> "Ana iş parçacığında dosya okuma"
"A file read on the main thread"

> "Kapatılmayan bir akış"
"A stream that is never closed"

> "Ana sayfa"
"Home"

> "Profil"
"Profile"

> "Favoriler"
"Favourites"

> "Takvim"
"Calendar"

> Komutların kendi kısayolları
The commands' own shortcuts

> Komutların kendi kısayolları: aynı liste hem paletin gösterdiği hem klavyenin çalıştırdığıdır. Bir klavye bağlıyken alana yazarken Ctrl+B "Kalın"ı, Ctrl+I "İtalik"i çalıştırır; harf alana yazılmaz. Odak bu kartın içindeyken duyulurlar: bütün pencere için kökte durmaları gerekir.
The commands' own shortcuts: one list is what the palette shows and what the keyboard runs. With a keyboard plugged in, while typing in the field, Ctrl+B runs "Bold" and Ctrl+I "Italic"; the letter is not typed in the field. They are heard while the focus is inside this card: for the whole window they belong on its root.

> Sunucunun bulduğu komutlar
Commands a server finds

> Paletin bulamadığını uygulama arar: yazılan `query`'dedir, uygulama onu okur ve sunucusuna sorar. Buradaki sunucu yarım saniyede yanıtlayan bir taklittir. Yanıt beklenirken alanın sonunda bir spinner durur ve boş liste arandığını söyler (`searching`). Sunucunun bulduğu sorunlar `alwaysListed`'dir: palet onları yazılana göre süzmez, grubunun başında, geldikleri sırayla listeler. "4211" ya da "anahtar" yaz; sayfalar her zamanki gibi süzülür.
What the palette cannot find, the app searches for: what is typed is in `query`, which the app reads and asks its server about. The server here is a stand-in that answers in half a second. While the answer is awaited, a spinner stands at the field's end and the empty list says that it is being searched (`searching`). The issues the server finds are `alwaysListed`: the palette does not narrow them by what is typed, and lists them first in their group, in the order they came. Type "4211" or "key"; the pages are narrowed as always.

> Kendi sözleri ve kendi renkleri
Words of its own and colours of its own

> Paletin kendi sözleri ve kendi renkleri: alanın yer tutucusu ve hiçbir şey eşleşmediğinde yazılan söz çağıranın, vurgulanan satır uygulamanın kendi morunda. "zzz" yazınca boş listenin sözü görünür.
The palette's own words and colours: the field's placeholder and what is written when nothing matches are the caller's, and the highlighted row is in the app's own violet. Type "zzz" to see the words for an empty list.

> Kendi stiliyle
In its own style

> Kendi stiliyle: `CommandPaletteStyle` paletin genişliğini, köşesini ve satırlarını değiştirir. Burada palet en çok 420dp genişlikte, köşeleri orta yuvarlak ve satırları 40dp yüksekliğindedir; verilmeyen her alan temanın stilinden gelir.
In its own style: `CommandPaletteStyle` changes the palette's width, its corners and its rows. Here the palette is at most 420dp wide, its corners are medium round and its rows 40dp high; every field not given comes from the theme's style.

> Bir konsolun paleti
A console's palette

> Bir konsolun paleti. Satırların ucunda kendi parçaları durur (`trailing`): bir hunin etiketi, bir ayarın değeri; bir isteğin yöntemi etiketin önündedir (`leading`) ve bir kimlik kodun yazısıyla yazılır (`monospace`).
A console's palette. Rows have parts of their own at their end (`trailing`): a funnel's tag, a setting's value; a request's method stands before its label (`leading`), and an id is set in the code's type (`monospace`).

> Gruplar `CommandGroup` ile kendi sözlerini alır: "Çökmeler" hâlâ aranıyorsa başlığının altında yer tutucular durur (`loading`), başlığının sonunda kaç eşleşme olduğu yazar (`count`), "Eylemler"in altında bir ikonla bir not durur (`note`, `noteLeading`); başka bir şey listelenirken komutu olmasa da. Listenin altında tuşların ne yaptığı yazar (`footer`). Hiçbir şey eşleşmezse uygulamanın kendi boş yeri, aramayı temizleyen bir düğmeyle görünür (`empty`): "zzz" yaz.
Groups take words of their own with `CommandGroup`: while "Crashes" is still searched, placeholders stand under its heading (`loading`), its heading's end says how many match (`count`), and a note with an icon stands under "Actions" (`note`, `noteLeading`), even with no commands while something else is listed. Under the list, what the keys do is written (`footer`). Where nothing matches, the app's own empty place shows, with a button that clears the search (`empty`): type "zzz".

> Dar pencerede palet bütün ekranı kaplar, alanın yanında temanın "Vazgeç" düğmesi durur (`CommandPalettePresentation.Adaptive`).
In a narrow window the palette fills the screen, with the theme's "Cancel" button beside its field (`CommandPalettePresentation.Adaptive`).

> Uygulamanın bütün komutları tek bir yerde, adlarıyla bulunur ve çalıştırılır: bir düğmenin ya da bir klavyenin Ctrl+K'sının açtığı panel. Bu demo'da da bir klavye bağlıyken her sayfada Ctrl+K bütün sayfaları listeleyen bir palet açar.
Every command of the app in one place, found by its name and run: the panel a button, or a keyboard's Ctrl+K, opens. In this demo too, with a keyboard plugged in, Ctrl+K opens, on every page, a palette that lists all the pages.

> **Modal bir panel.** Bir dialog gibi: arkasında bir scrim, odak içinde; geri, Esc ve scrim'e dokunmak kapatmak ister. Gösterilip gösterilmediği ekranın durumudur (`visible`, `onDismissRequest`); palet kendini kapatmaz. `onRun`, komut işini yapmadan önce paletin kapatıldığı yerdir.
**A modal panel.** As a dialog is: a scrim behind it, the focus inside; back, Esc and a touch on the scrim ask to close. Whether it is shown is the screen's state (`visible`, `onDismissRequest`); the palette does not close itself. `onRun` is where the palette is closed before the command does its work.

> **Üstte durur.** Pencerenin üst kısmında, ortada: yazdıkça liste altında kısalır ve uzar, alan yerinde kalır. Telefonda kenar payları kadar geniştir ve klavyenin üstünde biter.
**It stands at the top.** At the top of the window, in the middle: as you type, the list under it shrinks and grows, and the field stays where it is. On a phone it is as wide as the margins leave, and ends above the keyboard.

> **Komutlar.** Bir `PantrixCommand`'ın `key`'i her dilde aynıdır; `label` okunan adı, `group` altında durduğu başlığı, `icon` önündeki ikonu, `shortcut` sonundaki kısayolu, `keywords` onu bulduran başka sözleri, `supportingText` etiketin altındaki ikinci satırı verir.
**Commands.** A `PantrixCommand`'s `key` is the same in every language; `label` gives the name read, `group` the heading it stands under, `icon` the icon before it, `shortcut` the shortcut at its end, `keywords` other words that find it, and `supportingText` the second line under the label.

> **Arama.** Yazılan her söz etiket, grup, anahtar sözcükler ya da ikinci satırda aranır; büyük küçük harf temanın diline göre karşılaştırılır (Türkçede İ ile i, I ile ı). Grupların sırası korunur, her grubun içinde baştan ve bir sözün başından eşleşenler öne geçer; bulunan harfler kalın yazılır.
**Search.** Each word typed is looked for in the label, the group, the keywords or the second line; capitals and small letters are compared as the theme's language has them (in Turkish İ with i, I with ı). The groups keep their order; inside each group, those matched from the start, and from the start of a word, come first; the letters found are set in bold.

> **Klavye.** Alan odağı tutar; aşağı ve yukarı ok çalıştırılabilen komutlar arasında gider ve uçlarda durur, Page Down ve Page Up bir sayfa atlar, fare üstünden geçtiği satırı vurgular. Enter, klavyenin eylemi ve satıra basmak komutu çalıştırır. Her açılışta alan boştur ve vurgu ilk çalıştırılabilen komuttadır.
**Keyboard.** The field keeps the focus; the down and up arrows go between the commands that can be run and stop at the ends, Page Down and Page Up skip a page, and the mouse highlights the row it passes over. Enter, the keyboard's action and a press on the row run the command. Each time it opens the field is empty and the highlight is on the first command that can be run.

> **Satırın uçları.** `leading` ikonun yerine kendi işaretini, `trailing` etiketin ardına bir etiket ya da kısa bir değer koyar; `monospace` etiketi kodun yazısıyla yazar.
**A row's ends.** `leading` puts a mark of its own in the icon's place, `trailing` a tag or a short value after the label; `monospace` sets the label in the code's type.

> **Grupların sözleri.** `groups` (`CommandGroup`) bir grubun başlığının sonuna bir sayı (`count`), altına yer tutucular (`loading`) ve komutlarının altına bir not (`note`) koyar. Yüklenen ama komutu olmayan grup da görünür.
**The groups' words.** `groups` (`CommandGroup`) puts a count at a group's heading's end (`count`), placeholders under it (`loading`) and a note under its commands (`note`). A group that is loading and has no commands yet shows too.

> **Alt satır ve boş yer.** `footer` listenin altına, `empty` hiçbir şey eşleşmediğinde listenin yerine uygulamanın kendi parçalarını koyar.
**Footer and empty place.** `footer` puts the app's own parts under the list, and `empty` in the list's place where nothing matches.

> **Telefonda.** `presentation = CommandPalettePresentation.FullScreen` paleti bütün pencereye yayar ve alanın yanına temanın "Vazgeç" düğmesini koyar; `Adaptive` bunu dar pencerede yapar.
**On a phone.** `presentation = CommandPalettePresentation.FullScreen` spreads the palette over the whole window and puts the theme's "Cancel" button beside its field; `Adaptive` does so in a narrow window.

> **Devre dışı.** `enabled = false` olan komut listededir, soluk yazılır; oklar onu atlar ve çalışmaz.
**Disabled.** A command with `enabled = false` is listed, written faintly; the arrows pass it by and it is not run.

> **Kısayollar.** `PantrixShortcut` bir tuşu ve onunla basılan Ctrl, Shift ve Alt'ı tutar. Satırın sonunda bir klavyede yazıldığı gibi yazılır: Ctrl+Shift+K. `Modifier.onShortcut` bir kısayolu, `Modifier.commandShortcuts` listedeki her komutun kısayolunu bağlar; pencerenin kökündeki `Modifier.shortcutRoot` hiçbir şey odakta değilken de kısayolların duyulmasını sağlar.
**Shortcuts.** A `PantrixShortcut` holds a key and the Ctrl, Shift and Alt pressed with it. It is written at the row's end as it is written on a keyboard: Ctrl+Shift+K. `Modifier.onShortcut` binds one shortcut and `Modifier.commandShortcuts` every command's in the list; `Modifier.shortcutRoot` on the window's root makes the shortcuts heard while nothing has the focus too.

> **Ekran okuyucu.** Palet açılınca temanın komut listesi adıyla duyurulur. Vurgulanan satır seçilidir, gruplar başlıktır, kısayol satırın durumu olarak okunur; yazdıkça kaç komut kaldığı söylenir.
**Screen reader.** As it opens, the palette is announced by the theme's name for a list of commands. The highlighted row is selected, the groups are headings, the shortcut is read as the row's state; as you type, how many commands are left is said.

> **Ölçüler.** Panel bir dialog'unkidir, en çok 560dp genişliğinde; satırlar bir liste satırının 48dp'sidir.
**Sizes.** The panel is a dialog's, at most 560dp wide; the rows are a list row's 48dp.
