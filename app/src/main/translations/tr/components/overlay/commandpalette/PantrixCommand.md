# components/overlay/commandpalette/PantrixCommand.kt

> One command of a `PantrixCommandPalette`: what the user reads, where it is listed, and what else finds it.
Bir `PantrixCommandPalette`'in bir komutu: kullanıcının okuduğu, altında listelendiği yer ve onu başka neyin bulduğu.

> the command's own key, the same in every language: what `PantrixCommandPalette`'s `onRun` and its `run` event are given, and its row's automation key unless `tagKey` is given. No two commands of a palette have one key.
komutun kendi anahtarı, her dilde aynı: `PantrixCommandPalette`'in `onRun`'ına ve `run` olayına verilen, `tagKey` verilmedikçe de satırının otomasyon anahtarı. Bir paletin iki komutu aynı anahtarı taşımaz.

> what the command does, as the user reads it.
komutun ne yaptığı, kullanıcının okuduğu gibi.

> the heading the command is listed under, or null for one listed under none.
komutun altında listelendiği başlık, ya da hiçbir başlık altında listelenmeyen için null.

> drawn before the label.
etiketten önce çizilir.

> the keys that run the same thing, written at the row's end, a keycap for each. Binding them is `Modifier.commandShortcuts`'s.
aynı şeyi çalıştıran tuşlar; satırın sonunda, her biri için bir tuş kapağıyla yazılır. Onları bağlamak `Modifier.commandShortcuts`'ın işidir.

> other words that find the command: what another app calls it, a word a user types for it.
komutu bulduran başka sözler: başka bir uygulamanın ona dediği, bir kullanıcının onun için yazdığı bir söz.

> whether the command can be run now. One that cannot is listed, faint, and the arrows pass it by.
komutun şimdi çalıştırılıp çalıştırılamayacağı. Çalıştırılamayan listede, soluk durur ve oklar onu atlar.

> a second line under the label, smaller and quieter: what the command opens or where it leads. A screen reader hears it after the label, and a search finds the command by it, as by a keyword.
etiketin altında, daha küçük ve sessiz ikinci bir satır: komutun neyi açtığı ya da nereye götürdüğü. Ekran okuyucu onu etiketten sonra duyar; arama da komutu bir anahtar sözcükle bulduğu gibi onunla bulur.

> whether the command is listed whatever is typed: one the app found itself for what is typed, such as a search of its server's, by what the palette cannot read. It comes first in its group, in the order it was given, and the letters of its label that were typed are marked.
komutun yazılan ne olursa olsun listelenip listelenmediği: uygulamanın yazılan için kendisinin bulduğu, örneğin sunucusunun bir aramasıyla, paletin okuyamadığı bir şeyle. Grubunda ilk, verildiği sırayla gelir; etiketinin yazılan harfleri işaretlenir.

> what stands before the label in place of `icon`: a mark of the app's own, as a request's method on a tag. It is given the label's colour as its content colour, and is a picture to a screen reader unless it says something of its own.
`icon`'un yerine etiketin önünde duran: uygulamanın kendi işareti, bir etiketin üstünde bir isteğin yöntemi gibi. İçerik rengi olarak etiketin rengini alır ve kendisi bir şey söylemedikçe ekran okuyucu için bir resimdir.

> what stands after the label and before the shortcut: a tag of what the command opens, or a short value, as the language a setting is in. It is given the quieter colour and the footnote type, and a screen reader hears it with the row.
etiketin ardında ve kısayolun önünde duran: komutun açtığının etiketi ya da kısa bir değer, bir ayarın dili gibi. Sessiz rengi ve dipnot yazısını alır; ekran okuyucu onu satırla birlikte duyar.

> whether the label is set in the code's type, as an id or a path is, and not the body's.
etiketin gövdenin değil, kodun yazısıyla yazılıp yazılmadığı, bir kimlik ya da bir yol gibi.

> the row's automation key, where it is not `key`.
satırın otomasyon anahtarı, `key` değilse.
