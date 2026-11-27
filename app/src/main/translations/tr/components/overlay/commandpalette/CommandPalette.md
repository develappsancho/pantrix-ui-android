# components/overlay/commandpalette/CommandPalette.kt

> Every command of the app in a modal panel at the top of the window, found by name as it is typed and run from the keyboard, with their groups and their shortcuts.
Uygulamanın her komutu, pencerenin üstündeki modal bir panelde: yazıldıkça adıyla bulunur ve klavyeden çalıştırılır; gruplarıyla ve kısayollarıyla.

> command menu, spotlight, launcher, ctrl+k, quick open
komut paleti, komut menüsü, başlatıcı, hızlı aç, kısayollar, ctrl+k

> Every command of the app, found by its name and run from the keyboard: what Ctrl+K opens.
Uygulamanın her komutu, adıyla bulunur ve klavyeden çalıştırılır: Ctrl+K'nın açtığı.

> The palette is modal, as a dialog is: a scrim over the app, the focus inside, and back, Escape and a click on the scrim asking to close. Whether it is shown is the caller's: give `visible`, and act on `onDismissRequest` and on `onRun`, which is where the palette is closed before the command does its work. It stands at the top of the window, where its field stays while the list under it grows and shrinks.
Palet bir dialog gibi modaldır: uygulamanın üstünde bir scrim, odak içinde; geri, Escape ve scrim'e tıklama kapatmak ister. Gösterilip gösterilmediği çağıranın işidir: `visible`'ı ver, `onDismissRequest`'e ve `onRun`'a göre davran; `onRun`, komut işini yapmadan önce paletin kapatıldığı yerdir. Pencerenin üst kısmında durur; alanı orada kalır, altındaki liste uzayıp kısalırken.

> **Finding.** The field takes the focus as the palette opens, and keeps it while the list is walked. With nothing typed every command is listed, under its group. What is typed narrows the list to the commands whose label, group or keywords hold each word of it, compared in the theme's language; inside a group those whose label starts with it come first, and the letters found are marked. Each time it opens the field is empty.
**Bulmak.** Alan palet açılırken odağı alır ve liste gezilirken tutar. Hiçbir şey yazılmamışken her komut grubunun altında listelenir. Yazılan, listeyi etiketi, grubu ya da anahtar sözcükleri yazılanın her sözünü tutan komutlara daraltır, temanın dilinde karşılaştırılarak; bir grubun içinde etiketi onunla başlayanlar önce gelir ve bulunan harfler işaretlenir. Her açılışta alan boştur.

> **Running.** One command is highlighted, at first the first that can be run. The arrows down and up move the highlight over the commands that can be run and stop at the ends, Page Down and Page Up a page at a time, and the pointer moves it to the row it passes over. Enter, the keyboard's action and a press on a row run the command. A command that is not `enabled` is listed, faint, and is not run.
**Çalıştırmak.** Bir komut vurgulanır, başta çalıştırılabilen ilki. Aşağı ve yukarı ok vurguyu çalıştırılabilen komutlar üstünde taşır ve uçlarda durur, Page Down ve Page Up bir sayfa atlar, işaretçi de üstünden geçtiği satıra taşır. Enter, klavyenin eylemi ve bir satıra basmak komutu çalıştırır. `enabled` olmayan bir komut listededir, soluktur ve çalıştırılmaz.

> **Shortcuts.** A command's `PantrixCommand.shortcut` is written at its row's end, a keycap for each of its keys. The palette opens by a shortcut of the app's, and the commands run by theirs, with `commandShortcuts` on the window's root.
**Kısayollar.** Bir komutun `PantrixCommand.shortcut`'ı satırının sonunda, her tuşu için bir tuş kapağıyla yazılır. Palet uygulamanın bir kısayoluyla açılır, komutlar da kendilerininkiyle çalışır; pencerenin kökünde `commandShortcuts` ile.

> **To a screen reader** the palette is announced by the theme's name for a list of commands. The highlighted row is selected, the groups are headings, and as what is typed narrows the list, the number of commands left is said.
**Ekran okuyucuya** palet, temanın bir komut listesine verdiği adla duyurulur. Vurgulanan satır seçilidir, gruplar başlıktır ve yazılan listeyi daralttıkça kalan komutların sayısı söylenir.

> whether the palette is shown. It never hides itself.
paletin gösterilip gösterilmediği. Kendini asla gizlemez.

> called for back, Escape and a click on the scrim.
geri, Escape ve scrim'e tıklama için çağrılır.

> every command, in the order they are listed under their groups. No two have one key.
her komut, gruplarının altında listelendikleri sırayla. İkisi aynı anahtarı taşımaz.

> called with the command run, by Enter, the keyboard's action or a press. Close the palette here.
çalıştırılan komutla çağrılır; Enter, klavyenin eylemi ya da bir basışla. Paleti burada kapat.

> the panel's modifier.
panelin modifier'ı.

> what the empty field shows, or null for the theme's words for searching commands.
boş alanın gösterdiği, ya da temanın komut aramak için sözleri için null.

> what stands in the list's place while nothing matches, or null for the theme's words for it.
hiçbir şey eşleşmezken listenin yerinde duran, ya da temanın bunun için sözleri için null.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: çevreleyen her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this palette's own colours, where they are not the theme's: the ones set here, with the theme's for the rest.
bu paletin temanınkiler olmayan kendi renkleri: burada verilenler, geri kalanlar için temanınkiler.

> the palette's automation key: the panel is `CommandPalette_<tagKey>`, its field `CommandPalette_<tagKey>.TextField_query` and a command's row `CommandPalette_<tagKey>.Command_<key>`. What is done is reported as a `CommandPalette` event: `open`, `dismiss` with `via` (`back` or `scrim`), and `run` with the command's key and `via` (`key` or `click`). What is typed is never reported.
paletin otomasyon anahtarı: panel `CommandPalette_<tagKey>`, alanı `CommandPalette_<tagKey>.TextField_query` ve bir komutun satırı `CommandPalette_<tagKey>.Command_<key>` olur. Yapılan bir `CommandPalette` olayı olarak bildirilir: `open`, `via` (`back` ya da `scrim`) ile `dismiss`, ve komutun anahtarı ile `via` (`key` ya da `click`) ile `run`. Yazılan asla bildirilmez.
