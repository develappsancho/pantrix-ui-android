# components/overlay/commandpalette/CommandGroup.kt

> What a `PantrixCommandPalette` says of one of its groups besides its commands: a count at its heading's end, whether its commands are still being searched, and a note under them.
Bir `PantrixCommandPalette`'in gruplarından birinin komutları dışında söyledikleri: başlığının sonunda bir sayı, komutlarının hâlâ aranıp aranmadığı ve altlarında bir not.

> A group is the `PantrixCommand.group` its commands name. A group given here that none of the commands listed names is listed too while it is `loading` or has a `note`, after the groups that have commands, in the order the palette is given them: a viewer's Actions, whose note says why nothing is there. It is listed only while the palette lists something else: where nothing at all matches, the palette's empty place says so.
Bir grup, komutlarının adlandırdığı `PantrixCommand.group`'tur. Burada verilen ve listelenen komutlardan hiçbirinin adlandırmadığı grup da, `loading` iken ya da bir `note`'u varken, komutu olan grupların ardından, palete verildikleri sırayla listelenir: notu orada neden bir şey olmadığını söyleyen bir izleyicinin Eylemleri gibi. Yalnızca palet başka bir şey listelerken listelenir: hiçbir şey eşleşmediğinde paletin boş yeri bunu söyler.

> the group, as its commands' `PantrixCommand.group` names it.
grup, komutlarının `PantrixCommand.group`'unun adlandırdığı gibi.

> a line under the group's commands, in the quieter colour and the footnote type: why something is not there, as what a viewer may not do. A screen reader hears it after them.
grubun komutlarının altında, sessiz renkte ve dipnot yazısında bir satır: bir şeyin neden orada olmadığı, bir izleyicinin yapamadığı gibi. Ekran okuyucu onu komutlardan sonra duyar.

> whether the group's commands are still being searched: rows of placeholders stand under its heading, after the commands it has, and a screen reader hears that it is loading.
grubun komutlarının hâlâ aranıp aranmadığı: başlığının altında, olan komutlarının ardından yer tutucu satırlar durur ve ekran okuyucu yüklendiğini duyar.

> what the heading writes at its end, as the app words it, "3 matches": a count the palette cannot make itself, as one a server answered with.
başlığın sonuna yazdığı, uygulamanın sözleriyle, "3 eşleşme": paletin kendisi yapamayacağı bir sayı, bir sunucunun yanıtladığı gibi.

> what stands before the `note`: a mark of the app's own, as a lock. It is given the note's colour as its content colour, and is a picture to a screen reader unless it says something of its own.
`note`'un önünde duran: uygulamanın kendi işareti, bir kilit gibi. İçerik rengi olarak notun rengini alır ve kendisi bir şey söylemedikçe ekran okuyucu için bir resimdir.

> How a `PantrixCommandPalette` is shown.
Bir `PantrixCommandPalette`'in nasıl gösterildiği.

> A panel near the top of the window, over a scrim, within the style's margins. The default.
Pencerenin üstüne yakın, bir scrim'in üstünde, stilin kenar payları içinde bir panel. Varsayılan.

> Over the whole window, the field at its top with a button beside it that closes the palette, in the theme's word for leaving without doing anything: as a phone's search fills its screen.
Bütün pencerenin üstünde, alan tepede ve yanında paleti kapatan, temanın bir şey yapmadan çıkmak için sözünü taşıyan bir düğme: bir telefonun aramasının ekranını doldurduğu gibi.

> `FullScreen` in a narrow window, the `Compact` width class, and a `Panel` in every wider one. The window is asked as the palette opens, and what it is shown as stays until it has closed.
Dar pencerede, `Compact` genişlik sınıfında `FullScreen`, her daha geniş pencerede `Panel`. Pencereye palet açılırken bakılır ve nasıl gösterildiği kapanana kadar kalır.
