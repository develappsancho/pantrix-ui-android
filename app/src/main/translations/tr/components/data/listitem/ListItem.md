# components/data/listitem/ListItem.kt

> A row of a list: a title with an overline, a supporting text and a trailing text, what leads and ends it, a chevron, a press, a selected state and a line under it, at Material 3's list heights.
Bir listenin satırı: üst yazılı bir başlık, bir yardım metni ve bir son yazı, onu başlatan ve bitiren, bir köşeli ok, bir basış, seçili hâli ve altında bir çizgi; Material 3'ün liste yükseklikleriyle.

> list row, list tile, table view cell, settings row, inbox row, two line list, cell
liste satırı, liste öğesi, tablo hücresi, ayar satırı, gelen kutusu satırı, iki satırlı liste, hücre

> A row of a list: a title, with what leads it, what ends it and a line or two under it, as a list of messages, of settings or of results has.
Bir listenin satırı: bir başlık, onu başlatan ve bitiren şeyle ve altında bir iki satırla; mesajların, ayarların ya da sonuçların bir listesindeki gibi.

> See the overload that takes an `AnnotatedString` title for everything the row does: this one writes `headline` as it is.
Satırın yaptığı her şey için `AnnotatedString` başlık alan aşırı yüklemeye bakın: bu, `headline`'ı olduğu gibi yazar.

> what the row is, in a few words: its name for a screen reader.
satırın ne olduğu, birkaç sözle: ekran okuyucu için adı.

> the row's modifier. The row is as wide as it is given, and at least as tall as its style's height for the lines it has.
satırın modifier'ı. Satır kendisine verilen genişlikte ve en az, stilinin taşıdığı satır sayısı için verdiği yükseklikte olur.

> a line or two under the title, in a smaller and quieter type: what the row says more.
başlığın altında daha küçük ve sessiz bir yazıyla bir iki satır: satırın fazladan söylediği.

> a short line over the title, in the theme's caption: a category, a date.
başlığın üstünde, temanın caption yazısıyla kısa bir satır: bir kategori, bir tarih.

> a short text at the end of the title's line, on its baseline, in `trailingTextStyle`: a time, a count, a setting's value.
başlığın satırının sonunda, onun taban çizgisinde, `trailingTextStyle` ile yazılan kısa bir yazı: bir saat, bir sayı, bir ayarın değeri.

> what leads the row: an icon, an avatar, a picture. It is given the row's quiet colour.
satırı başlatan: bir ikon, bir avatar, bir resim. Satırın sessiz rengini alır.

> what ends the row: a badge, a button, a switch. It is given the row's quiet colour.
satırı bitiren: bir rozet, bir düğme, bir anahtar. Satırın sessiz rengini alır.

> whether a chevron ends the row, after `trailing`, for a row that leads on to another screen.
başka bir ekrana götüren bir satır için, `trailing`'den sonra, satırın bir ok başıyla bitip bitmediği.

> what a press on the row does. Null makes it a row that is read and not pressed.
satıra basmanın ne yaptığı. Null onu okunan ama basılmayan bir satır yapar.

> whether the row is the one chosen, as the message shown beside a list is.
satırın seçili olan olup olmadığı, bir listenin yanında gösterilen mesaj gibi.

> whether the row can be pressed. One that cannot is written in the disabled colour.
satırın basılabilip basılamadığı. Basılamayan devre dışı renkle yazılır.

> the line the row draws under itself.
satırın kendi altına çizdiği çizgi.

> how many lines `supportingText` runs to before it is cut.
`supportingText`'in kesilmeden önce kaç satıra uzadığı.

> this call's own style: over every enclosing one and under the density.
bu çağrının kendi stili: çevreleyen her stilin üstünde, yoğunluğun altında.

> this row's own colours, where they are not the theme's.
bu satırın, temanınki olmayan kendi renkleri.

> the type the title is set in: the style's `headlineRole` unless given.
başlığın yazı stili: verilmezse stilin `headlineRole`'ü.

> the type the supporting text is set in: the style's `supportingRole` unless given.
açıklamanın yazı stili: verilmezse stilin `supportingRole`'ü.

> the type `trailingText` is set in: `supportingTextStyle` unless given, as a time beside a message's title is written in the message's own small type.
`trailingText`'in yazı stili: verilmezse `supportingTextStyle`; bir mesajın başlığının yanındaki saat, mesajın kendi küçük yazısıyla yazıldığı gibi.

> how tall the row is at the least: a step of the style's family, Material 3's own row unless told; a row of two or three lines is the step's own taller one.
Satırın en az ne kadar yüksek olduğu: stilin ailesinin bir adımı, başka söylenmedikçe Material 3'ün kendi satırı; iki ya da üç satırlık bir satır, adımın kendi daha uzun satırıdır.

> how many lines the title runs to before it is cut with an ellipsis: as many as it needs unless told, and one for a row that stands as tall as the rows beside it whatever its title.
başlığın üç noktayla kesilmeden önce kaç satıra uzandığı: söylenmedikçe gerektiği kadar; başlığı ne olursa olsun yanındaki satırlar kadar yüksek duran bir satır için bir.

> the row's automation key: the row is `ListItem_<tagKey>`.
satırın otomasyon anahtarı: satır `ListItem_<tagKey>`'dir.

> A row of a list whose title has more in it than words: a word marked where a search found it, a part in bold.
Başlığında sözlerden fazlası olan bir liste satırı: bir aramanın bulduğu yerde işaretlenmiş bir söz, kalın yazılmış bir parça.

> The row writes its title over a line or two: an `overline` over it, a `supportingText` under it, a `trailingText` at the end of its line. A mark of the supporting text's own, a state beside a place, stands before it on its line in `supportingLeading`. What `leading` and `trailing` hold stands beside them, in the middle of a row of one or two lines and at the top of a row of three. A `chevron` says the row leads on.
Satır başlığını bir iki satırla yazar: üstünde bir `overline`, altında bir `supportingText`, satırının sonunda bir `trailingText`. Açıklamanın kendi işareti, bir yerin yanındaki bir durum, `supportingLeading` ile onun satırında ondan önce durur. `leading` ile `trailing`'in tuttuğu onların yanında durur; bir ya da iki satırlık bir satırın ortasında, üç satırlık bir satırın üstünde. Bir `chevron` satırın başka bir yere götürdüğünü söyler.

> A row with `onClick` is pressed as one target, at least as tall as Android's touch target: it shows the press, a fill under a pointer and a focus ring inside its edges, and reports a press as a `ListItem` event, `click`, never with its words. A `selected` row is filled in the primary role's container and written in what is paired with it, and says so to a screen reader. A screen reader hears the row as one node: the overline, the title, the trailing text, the words in `supportingLeading` and the supporting text, in that order. What is one thing to hear by itself stays a node of its own, after the row: a tag, and a control in `trailing`, a switch or a button.
`onClick`'i olan satıra tek bir hedef olarak basılır, en az Android'in dokunma hedefi kadar yüksektir: basışı, bir işaretçinin altında bir dolguyu ve kenarlarının içinde bir odak halkasını gösterir ve bir basışı, sözleri olmadan, bir `ListItem` olayı, `click`, olarak bildirir. `selected` bir satır ana rolün container rengiyle dolar, onunla eşlenen renkle yazılır ve bunu ekran okuyucuya söyler. Ekran okuyucu satırı tek bir düğüm olarak duyar: üst satır, başlık, sondaki yazı, `supportingLeading`'deki sözler ve açıklama, bu sırayla. Kendi başına tek bir şey olarak duyulan, satırdan sonra kendi düğümü olarak kalır: bir etiket, ve `trailing`'deki bir denetim, bir anahtar ya da düğme.

> what the row is, with its spans: its name for a screen reader.
satırın ne olduğu, aralıklarıyla: ekran okuyucu için adı.

> whether a chevron ends the row, after `trailing`, for a row that leads on to another screen. It is drawn in the row's quiet colour, turned round where the layout is read from the right, and not read out.
başka bir ekrana götüren bir satır için, `trailing`'den sonra, satırın bir ok başıyla bitip bitmediği. Satırın sessiz renginde çizilir, düzenin sağdan okunduğu yerde döner ve okunmaz.

> whether the row can be pressed. One that cannot takes no press and is written in the disabled colour.
satırın basılabilip basılamadığı. Basılamayan basış almaz ve devre dışı renkle yazılır.

> the line the row draws under itself: none, one across the row, or one from where its text starts.
satırın kendi altına çizdiği çizgi: hiç, satırı boydan boya geçen ya da yazısının başladığı yerden başlayan.

> how many lines `supportingText` runs to before it is cut with an ellipsis.
`supportingText`'in üç noktayla kesilmeden önce kaç satıra uzadığı.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: çevreleyen her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this row's own colours: the ones it sets, with the theme's for the rest.
bu satırın kendi renkleri: verdikleri, geri kalanlar için temanınkilerle.

> the type the title is set in: the style's `headlineRole` unless given. A colour in it is not the title's, which is the row's.
başlığın yazı stili: verilmezse stilin `headlineRole`'ü. İçindeki bir renk başlığın değildir; başlığın rengi satırınkidir.

> The line a `PantrixListItem` draws under itself, which parts it from the row under it.
Bir `PantrixListItem`'ın kendi altına çizdiği, onu altındaki satırdan ayıran çizgi.

> No line: the rows are parted by their room, or by what the list draws between them.
Çizgi yok: satırları aralarındaki boşluk ya da listenin aralarına çizdiği ayırır.

> A line under the whole row, from one side to the other.
Bütün satırın altında, bir yanından öteki yanına bir çizgi.

> A line under the row from where its text starts, past what leads it: the rows' avatars or icons stand in an unbroken column.
Satırın altında, onu başlatanı geçip yazısının başladığı yerden başlayan bir çizgi: satırların avatarları ya da ikonları kesintisiz bir sütunda durur.

> what stands before `supportingText` on its line: a tag, a small icon, a dot. It is given the row's quiet colour and stands in the middle of the text's first line, and where the two have no room it is the text that is cut.
`supportingText`'in satırında ondan önce duran şey: bir etiket, küçük bir ikon, bir nokta. Ona satırın sessiz rengi verilir ve metnin ilk satırının ortasında durur; ikisine yer yetmeyince kesilen metindir.
