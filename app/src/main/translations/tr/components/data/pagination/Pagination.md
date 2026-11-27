# components/data/pagination/Pagination.kt

> Moves between the pages of a long list: previous, the pages by their numbers with the far ones folded into gaps, and next; fewer numbers, and then previous, "Page 3 of 10" and next, where the row is too narrow.
Uzun bir listenin sayfaları arasında gezinir: önceki, uzak olanları boşluklara katlanmış numaralarıyla sayfalar ve sonraki; satır fazla darsa daha az numara, sonra önceki, kaçıncı sayfada olunduğu ve sonraki.

> pager, page numbers, paging, previous next, page navigation
sayfalama, sayfa numaraları, sayfalayıcı, önceki sonraki, sayfa gezinmesi

> Moves between the pages of a long list or a table.
Uzun bir listenin ya da bir tablonun sayfaları arasında gezdirir.

> A row of numbers has previous, the first and the last `boundaryCount` pages, `siblingCount` pages on each side of the page on screen with the pages between folded into gaps, and next. It has as many items whichever page is on screen, each in the same room, so the row stands still as the page moves; only a number of three digits or more makes its own item wider.
Numaralı bir satırda önceki, ilk ve son `boundaryCount` sayfa, ekrandaki sayfanın iki yanında `siblingCount` sayfa ve sonraki vardır; aradaki sayfalar boşluklara katlanır. Hangi sayfa ekranda olursa olsun satırda aynı sayıda öğe vardır ve her biri aynı yeri tutar: böylece sayfa değiştikçe satır yerinde durur; yalnızca üç ya da daha çok haneli bir numara kendi öğesini genişletir.

> The row fits itself to the room it is given, and not to the window. Where the numbers do not fit as they are asked for, it shows fewer pages beside the page on screen, as many as fit, and then fewer at its ends, down to one. Where no row of numbers fits it is laid out as previous, "Page 3 of 10" and next: the same row on a phone held upright and in a table's narrow foot, and the row of numbers again where there is room. The room is asked for the row as it is on its widest page, so the row is the same on every page. `PaginationStyle.layout` asks for the short row everywhere. In a place narrower than its buttons the short row is drawn smaller, and keeps both whole.
Satır kendini pencereye değil, kendisine verilen yere uydurur. Numaralar istendiği gibi sığmıyorsa önce ekrandaki sayfanın yanında daha az sayfa gösterir, sığdığı kadarını; sonra uçlarda daha az sayfa, bire kadar. Hiçbir numaralı satırın sığmadığı yerde önceki, "Sayfa 3 / 10" ve sonraki olarak dizilir: dik tutulan bir telefonda ve bir tablonun dar ayağında aynı satır böyledir, yeri olan yerde ise yeniden numaralı satırdır. Yer, satırın en geniş olduğu sayfadaki hâli için sorulur: satır her sayfada aynıdır. `PaginationStyle.layout` kısa satırı her yerde ister. Düğmelerinden dar bir yerde kısa satır küçülerek çizilir ve ikisini de bütün tutar.

> A page's number is a button a screen reader calls by what it opens, "Page 4". The page on screen is no button and offers no press: it is said to be the current page. It keeps the focus a keyboard put on it, and is a stop for Tab, so that the row is entered where it is. A button that has taken the row to its end can no longer be pressed, and gives its focus to the page on screen, or to a button of the other side in the short row. A row that stops being `enabled` while a keyboard is on one of its items leaves the focus there, on an item that does nothing, until the row can be pressed again. The gaps say nothing. The row is one group, named a pagination in the theme's language.
Bir sayfanın numarası, ekran okuyucunun açtığı sayfayla adlandırdığı bir düğmedir: "Sayfa 4". Ekrandaki sayfa düğme değildir ve basılmak üzere sunulmaz: geçerli sayfa olduğu söylenir. Klavyenin üstüne koyduğu odağı korur ve Tab'ın bir durağıdır: satıra bulunulan yerden girilir. Satırı sonuna getiren bir düğme artık basılamaz ve odağını ekrandaki sayfaya, kısa satırda ise öteki yandaki bir düğmeye verir. Klavye öğelerinden birinin üstündeyken `enabled` olmaktan çıkan satır, odağı orada, hiçbir şey yapmayan o öğede bırakır; satır yeniden basılabilir olana dek. Boşluklar bir şey söylemez. Satır tek bir gruptur ve temanın dilinde sayfalama diye adlandırılır.

> Numbers are written in the digits of the theme's language. The row is as wide as its items and one line, as tall as Android's touch target at the least. In a place wider than itself it starts where the place does. What starts there is its first button, the room a press on it has: the arrow stands in the middle of that room, a little inside the edge a text over the row starts at, as an icon does in any button. Drawn at that edge, the button's fill, its ring and half of what a finger presses would lie outside the row.
Sayılar temanın dilinin rakamlarıyla yazılır. Satır öğeleri kadar geniştir ve tek satırdır; en az Android'in dokunma hedefi kadar yüksektir. Kendisinden geniş bir yerde, yerin başladığı kenardan başlar. Orada başlayan, ilk düğmesidir: ona basışın yeri. Ok o yerin ortasında durur; satırın üstündeki bir yazının başladığı kenarın biraz içinde, her düğmedeki ikon gibi. Ok o kenara çizilseydi düğmenin dolgusu, halkası ve parmağın bastığı yerin yarısı satırın dışında kalırdı.

> the page on screen, counted from one, as it is written on the row: a pager's or a carousel's index counts from nought, and is this less one. A number outside the pages is taken as the nearest page.
Ekrandaki sayfa, satırda yazıldığı gibi birden sayılır: bir sayfalayıcının ya da bir carousel'in sırası sıfırdan sayılır ve bunun bir eksiğidir. Sayfaların dışında kalan bir sayı en yakın sayfa sayılır.

> how many pages there are. A list with nothing in it has one page, an empty one: a count under one is taken as one.
Kaç sayfa olduğu. İçinde hiçbir şey olmayan listenin tek, boş bir sayfası vardır: birin altındaki sayı bir sayılır.

> told the page that was asked for, by its number or by a button. The row shows it once `page` says so.
İstenen sayfayla çağrılır: sayfa numarasıyla ya da bir düğmeyle istenmiş olabilir. Satır onu, `page` öyle söylediğinde gösterir.

> applied to the row.
Satıra uygulanır.

> in a row of numbers, how many pages are shown on each side of the page on screen where there is room for them: none or more. More than there are pages is all of them.
Numaralı bir satırda, yeri olduğunda ekrandaki sayfanın her iki yanında kaç sayfanın gösterildiği: sıfır ya da daha çok. Sayfa sayısından büyükse sayfaların hepsi gösterilir.

> in a row of numbers, how many pages are always shown at each end where there is room for them: none or more.
Numaralı bir satırda, yeri olduğunda iki uçta her zaman kaç sayfanın gösterildiği: sıfır ya da daha çok.

> whether the row has, outside previous and next, the two buttons that go to the first page and to the last.
Satırda, önceki ile sonrakinin dışında, ilk sayfaya ve son sayfaya giden iki düğmenin olup olmadığı.

> whether the row can be pressed: one that cannot is drawn in the theme's disabled colours.
Satırın basılıp basılamadığı: basılamayan satır temanın devre dışı renkleriyle çizilir.

> the type the numbers and the words are set in: the theme's `label` unless given. An item that is made larger by the style is not written larger by itself.
Numaraların ve sözlerin yazı stili: verilmezse temanın `label` stili. Stilin büyüttüğü bir öğe kendiliğinden daha büyük yazılmaz.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours. Only the ones it sets change; the rest stay the theme's.
Bu çağrının kendi renkleri. Yalnızca verdikleri değişir, gerisi temanınki kalır.

> a locale-independent key for automation: the row's tag is `Pagination_<tagKey>`, and its parts are named inside it, `Pagination_<tagKey>.Page_<number>`, `Pagination_<tagKey>.Step_previous`, `Pagination_<tagKey>.Step_next`, `Pagination_<tagKey>.Step_first`, `Pagination_<tagKey>.Step_last`, and `Pagination_<tagKey>.Text_position` for the words of a row without numbers.
Otomasyon için dilden bağımsız bir anahtar. Satırın test etiketi `Pagination_<tagKey>` olur ve parçaları onun içinde adlandırılır: `Pagination_<tagKey>.Page_<number>`, `Pagination_<tagKey>.Step_previous`, `Pagination_<tagKey>.Step_next`, `Pagination_<tagKey>.Step_first`, `Pagination_<tagKey>.Step_last` ve numarasız bir satırın sözleri için `Pagination_<tagKey>.Text_position`.
