# components/overlay/commandpalette/CommandPalette.kt

> Every command of the app in a modal panel at the top of the window, found by name as it is typed and run from the keyboard, with their groups and their shortcuts.
Uygulamanın her komutu, pencerenin üstündeki modal bir panelde: yazıldıkça adıyla bulunur ve klavyeden çalıştırılır; gruplarıyla ve kısayollarıyla.

> command menu, spotlight, launcher, ctrl+k, quick open
komut paleti, komut menüsü, başlatıcı, hızlı aç, kısayollar, ctrl+k

> Every command of the app, found by its name and run from the keyboard: what Ctrl+K opens.
Uygulamanın her komutu, adıyla bulunur ve klavyeden çalıştırılır: Ctrl+K'nın açtığı.

> The palette is modal, as a dialog is: a scrim over the app, the focus inside, and back, Escape and a click on the scrim asking to close. Whether it is shown is the caller's: give `visible`, and act on `onDismissRequest` and on `onRun`, which is where the palette is closed before the command does its work. It stands at the top of the window, where its field stays while the list under it grows and shrinks.
Palet bir dialog gibi modaldır: uygulamanın üstünde bir scrim, odak içinde; geri, Escape ve scrim'e tıklama kapatmak ister. Gösterilip gösterilmediği çağıranın işidir: `visible`'ı ver, `onDismissRequest`'e ve `onRun`'a göre davran; `onRun`, komut işini yapmadan önce paletin kapatıldığı yerdir. Pencerenin üst kısmında durur; alanı orada kalır, altındaki liste uzayıp kısalırken.

> **Finding.** The field takes the focus as the palette opens, and keeps it while the list is walked. With nothing typed every command is listed, under its group. What is typed narrows the list to the commands whose label, group or keywords hold each word of it, compared in the theme's language; inside a group those whose label starts with it come first, and the letters found are marked. What is typed is held in `query`: an app that gives it reads it, to look for more commands where the palette cannot, such as on its server, and gives them as `PantrixCommand.alwaysListed`, which are listed whatever is typed. While `searching` a spinner stands at the field's end, and a list with nothing in it says that it is being searched, not that nothing matches. The palette empties `query` each time it closes, so that it opens empty.
**Bulmak.** Alan palet açılırken odağı alır ve liste gezilirken tutar. Hiçbir şey yazılmamışken her komut grubunun altında listelenir. Yazılan, listeyi etiketi, grubu ya da anahtar sözcükleri yazılanın her sözünü tutan komutlara daraltır, temanın dilinde karşılaştırılarak; bir grubun içinde etiketi onunla başlayanlar önce gelir ve bulunan harfler işaretlenir. Yazılan `query`'de tutulur: onu veren uygulama, paletin bulamadığı komutları başka bir yerde, örneğin sunucusunda aramak için okur ve onları, yazılan ne olursa olsun listelenen `PantrixCommand.alwaysListed` olarak verir. `searching` sürerken alanın sonunda bir spinner durur, boş bir liste de hiçbir şeyin eşleşmediğini değil, arandığını söyler. Palet her kapanışta `query`'yi boşaltır, böylece boş açılır.

> **Running.** One command is highlighted, at first the first that can be run. The arrows down and up move the highlight over the commands that can be run and stop at the ends, Page Down and Page Up a page at a time, and the pointer moves it to the row it passes over. Enter, the keyboard's action and a press on a row run the command. A command that is not `enabled` is listed, faint, and is not run. Typing starts the highlight again at the first command; commands that change while the same text stands, as an app's search answers, leave it where it was moved to, while that command is listed.
**Çalıştırmak.** Bir komut vurgulanır, başta çalıştırılabilen ilki. Aşağı ve yukarı ok vurguyu çalıştırılabilen komutlar üstünde taşır ve uçlarda durur, Page Down ve Page Up bir sayfa atlar, işaretçi de üstünden geçtiği satıra taşır. Enter, klavyenin eylemi ve bir satıra basmak komutu çalıştırır. `enabled` olmayan bir komut listededir, soluktur ve çalıştırılmaz. Yazmak vurguyu yeniden ilk komuta getirir; aynı metin dururken değişen komutlar, bir uygulamanın araması yanıtladığında olduğu gibi, vurguyu taşındığı komutta bırakır, o komut listede kaldıkça.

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

> what is typed in the field, hoisted: an app reads it to search for commands of its own as it changes. The palette empties it as it closes; what is put in it before the palette opens is what the field opens with.
alana yazılan, dışarıda tutulan: bir uygulama onu, değiştikçe kendi komutlarını aramak için okur. Palet kapanırken onu boşaltır; palet açılmadan önce içine konan, alanın açıldığı metindir.

> whether the app is searching for commands for what is typed: a spinner stands at the field's end, and a list with nothing in it says the theme's words for a search that has not answered, to the eye and to a screen reader, in place of `emptyText`.
uygulamanın yazılan için komut arayıp aramadığı: alanın sonunda bir spinner durur, boş bir liste de `emptyText`'in yerine temanın yanıtlamamış bir arama için sözlerini söyler, göze de ekran okuyucuya da.

> what the palette says of its groups besides their commands: a count at a heading's end, placeholders while a group's commands are still searched, and a note under them. A group no command names is listed while it is loading. Empty for none.
paletin gruplarının komutları dışında söyledikleri: bir başlığın sonunda bir sayı, bir grubun komutları hâlâ aranırken yer tutucular ve altlarında bir not. Hiçbir komutun adlandırmadığı grup yüklenirken listelenir. Hiçbiri için boş.

> what stands under the list, past a line: the keys that move and run, "↑ ↓ to move", in the quieter colour and the footnote type. Null for nothing there.
listenin altında, bir çizginin ötesinde duran: gezdiren ve çalıştıran tuşlar, "↑ ↓ ile gez", sessiz renkte ve dipnot yazısında. Orada bir şey yoksa null.

> what stands in the list's place while nothing matches and the app is not `searching`, given what is typed: an icon, a title, a line and a button that clears the search, laid out as the app has them. It is given the quieter colour and the body's type, in the middle across. `emptyText` says it where this is null.
hiçbir şey eşleşmezken ve uygulama aramıyorken (`searching`) listenin yerinde duran, yazılan verilerek: bir ikon, bir başlık, bir satır ve aramayı temizleyen bir düğme, uygulamanın dizdiği gibi. Sessiz rengi ve gövdenin yazısını alır, enine ortada. Bu null ise `emptyText` söyler.

> how the palette is shown: a panel near the top of the window, by default; over the whole window with a button beside the field that closes it, as a phone's search; or the one in a narrow window and the other in a wider one. Chosen as the palette opens, it stays until it has closed.
paletin nasıl gösterildiği: varsayılan olarak pencerenin üstüne yakın bir panel; bütün pencerenin üstünde, alanın yanında onu kapatan bir düğmeyle, bir telefonun araması gibi; ya da dar pencerede biri, daha geniş pencerede öteki. Palet açılırken seçilir, kapanana kadar kalır.

> the palette's automation key: the panel is `CommandPalette_<tagKey>`, its field `CommandPalette_<tagKey>.TextField_query`, the field's spinner `CommandPalette_<tagKey>.Spinner_searching` and a command's row `CommandPalette_<tagKey>.Command_<key>`. What is done is reported as a `CommandPalette` event: `open`, `dismiss` with `via` (`back` or `scrim`), and `run` with the command's key and `via` (`key` or `click`). What is typed is never reported.
paletin otomasyon anahtarı: panel `CommandPalette_<tagKey>`, alanı `CommandPalette_<tagKey>.TextField_query`, alanın spinner'ı `CommandPalette_<tagKey>.Spinner_searching` ve bir komutun satırı `CommandPalette_<tagKey>.Command_<key>` olur. Yapılan bir `CommandPalette` olayı olarak bildirilir: `open`, `via` (`back` ya da `scrim`) ile `dismiss`, ve komutun anahtarı ile `via` (`key` ya da `click`) ile `run`. Yazılan asla bildirilmez.
