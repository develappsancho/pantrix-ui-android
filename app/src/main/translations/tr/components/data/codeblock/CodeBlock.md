# components/data/codeblock/CodeBlock.kt

> Code set out to be read: coloured by the tokens its caller gives, with line numbers that stay while it scrolls sideways, marks on its lines, a header and a button that copies.
Okunmak için dizilmiş kod: çağıranın verdiği belirteçlerle renklenir; yana kaydırılırken yerinde kalan satır numaraları, satırlarında işaretler, bir üst bölüm ve kopyalayan bir düğmeyle.

> snippet, syntax highlighting, source code, pre, copy code, monospace
kod bloğu, kod parçası, söz dizimi renklendirme, kaynak kod, kodu kopyala, eş aralıklı

> Code set out to be read: in the theme's code type, a line to a line, each run of it in the colour of what it is, and ready to be copied.
Okunmak için dizilmiş kod: temanın kod yazısıyla, her satır kendi satırında, her parçası ne olduğunun renginde ve kopyalanmaya hazır.

> The block does not know the language it shows. What colours the code are the `tokens` its caller gives: the runs of the text and what each is, as whatever read the code found them. Code given none is written in one colour.
Blok gösterdiği dili bilmez. Kodu renklendiren, çağıranın verdiği `tokens`'tır: metnin parçaları ve her birinin ne olduğu, kodu okuyan her neyse onun bulduğu gibi. Parça verilmeyen kod tek renkle yazılır.

> A header stands over the code while there is something to say in it: a `title`, which is a file's name most often, the `language`, an `icon`, what the screen puts in `trailing`. The button that copies stands at its end; a block that has nothing else to put there has no header, and the button stands in a strip of its own over the code. That button copies all of the code, whatever part of it is on the screen, and shows a tick for a moment after. What is on the screen can be selected too, and copied a part at a time.
Kodun üstünde, söyleyecek bir şey oldukça bir başlık durur: çoğu zaman bir dosyanın adı olan `title`, `language`, bir `icon`, ekranın `trailing` ile koyduğu şey. Kopyalama düğmesi başlığın sonunda durur; oraya koyacak başka bir şeyi olmayan bloğun başlığı yoktur ve düğme kodun üstünde, kendi şeridinde durur. O düğme kodun tamamını kopyalar, ekranda hangi parçası olursa olsun, ve ardından kısa bir süre bir onay işareti gösterir. Ekrandaki kod da seçilir ve parça parça kopyalanır.

> A line too long for the block is not broken: the code scrolls sideways, under line numbers that stay where they are. A line of code broken where the room ends loses what its indent says. With `softWrap` a line goes on under itself all the same, for a narrow screen where the words matter more than the columns.
Bloğa sığmayan satır bölünmez: kod, yerinde duran satır numaralarının altında yana kayar. Yerin bittiği yerde bölünen bir kod satırı, girintisinin söylediğini kaybeder. `softWrap` ile satır yine de kendi altında sürer: sütunlardan çok sözcüklerin önemli olduğu dar bir ekran için.

> The block fills the width it is given. Given a height, it scrolls inside it under a header that stays, and only the lines on the screen are built. With no height, in a page that scrolls, it is as tall as its lines where it has no more than three hundred; longer code is no taller there than the window, and scrolls in it. Where it scrolls, a bar at its edge shows how far, and a mouse can drag it.
Blok kendisine verilen genişliği doldurur. Yükseklik verilirse kod onun içinde, yerinde duran başlığın altında kayar ve yalnızca ekrandaki satırlar kurulur. Yükseklik verilmezse, kayan bir sayfada, üç yüz satırı geçmiyorsa satırları kadar yüksektir; daha uzun kod orada pencereden yüksek olmaz ve onun içinde kayar. Kaydığı yerde kenarındaki bir çubuk ne kadar kaydığını gösterir ve fareyle sürüklenir.

> A screen reader reads the code a line at a time, and passes the line numbers.
Ekran okuyucu kodu satır satır okur ve satır numaralarını atlar.

> Code is written from left to right in every language, and so are its lines here. The header is laid out as the app is.
Kod her dilde soldan sağa yazılır, burada satırları da öyledir. Başlık uygulamanın yönünde dizilir.

> the code. Its lines end at a line feed, at a carriage return, or at the two together, and the break that ends the text starts no line.
Kod. Satırları bir satır beslemede, bir satır başında ya da ikisi birlikteyken biter; metni bitiren satır sonu yeni bir satır başlatmaz.

> the block's modifier. A height given here is the room the code scrolls in.
Bloğun modifier'ı. Burada verilen yükseklik, kodun içinde kaydığı yerdir.

> the runs of `code` that have a colour, placed by the letters of the whole text. None by default.
`code`'un rengi olan parçaları; yerleri metnin tamamının harfleriyle sayılır. Verilmezse hiçbiri yoktur.

> what the header says first: a file's name, or what the code is. A title too long for the header is cut short.
Başlığın ilk söylediği: bir dosyanın adı ya da kodun ne olduğu. Başlığa sığmayan ad kısaltılır.

> the language's name, written after the title in the header, as it is to be read: `Kotlin`, `TS`. The block keeps no list of languages.
Dilin adı; başlıkta addan sonra, okunacağı gibi yazılır: `Kotlin`, `TS`. Blok bir dil listesi tutmaz.

> an icon before the title.
Adın önündeki ikon.

> whether each line carries its number before the code.
Her satırın, numarasını kodun önünde taşıyıp taşımadığı.

> the number of the first line. A part taken out of a file starts where it started there.
İlk satırın numarası. Bir dosyadan alınmış bir parça, orada başladığı yerden başlar.

> whether a line too long for the block goes on under itself. By default no line does, and the code scrolls sideways.
Bloğa sığmayan satırın kendi altında sürüp sürmediği. Verilmezse hiçbir satır sürmez ve kod yana kayar.

> whether the code can be selected, by a pointer drawn over it or a finger held on it, and copied by the system's own means. What is copied so is what the lines on the screen show, without their numbers and without what is said about them. Code that scrolls in its own height has built the lines on its screen and no others, and "select all" there selects those. The button copies all of it.
Kodun seçilip seçilemediği: üstünde bir imleç sürüklenerek ya da parmak basılı tutularak seçilir ve sistemin kendi yoluyla kopyalanır. Böyle kopyalanan, ekrandaki satırların gösterdiğidir: numaraları ve haklarında söylenen olmadan. Kendi yüksekliğinde kayan kod yalnızca ekranındaki satırları kurmuştur; orada "tümünü seç" de onları seçer. Düğme ise kodun tamamını kopyalar.

> whether the block has the button that copies the code.
Blokta kodu kopyalayan düğmenin olup olmadığı.

> called after that button was pressed, with whether the code got to the clipboard: a screen that says so in its own way listens here. The button itself shows a tick for a moment and tells a screen reader, unless the system shows every copy itself (`PantrixClipboard.traits`): there nothing more is needed.
O düğmeye basıldıktan sonra, kodun panoya ulaşıp ulaşmadığıyla çağrılır: bunu kendi yoluyla söyleyen ekran burayı dinler. Düğmenin kendisi kısa bir süre bir onay işareti gösterir ve ekran okuyucuya söyler; sistem her kopyayı kendisi gösteriyorsa (`PantrixClipboard.traits`) söylemez: orada başka bir şey gerekmez.

> what the screen puts at the header's end, before the button that copies: a count, a button of its own. It is drawn in the block's text colour.
Ekranın başlığın sonuna, kopyalama düğmesinden önce koyduğu şey: bir sayı, kendi düğmesi. Bloğun yazı rengiyle çizilir.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: çevreleyen her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this block's own colours, where they are not the theme's: the ones set here, with the theme's for the rest.
Bu bloğun, temadan gelmeyen kendi renkleri: burada verilenler kullanılır, gerisi temanınki kalır.

> what the screen puts at the header's start, before the icon and the title, written in the header's colour: the tabs of one file in two forms, as a page of documentation shows a setup for two repositories.
Ekranın başlığın başına, ikondan ve başlıktan önce koyduğu şey; başlığın renginde yazılır: bir belge sayfasının iki depo için bir kurulumu gösterdiği gibi, aynı dosyanın iki biçiminin sekmeleri.

> what the code is set in: the theme's `code` where it is not given, a smaller one on a phone's page.
Kodun yazıldığı stil: verilmezse temanın `code`'u, bir telefonun sayfasında daha küçüğü.

> the block's automation key: the block is `CodeBlock_<tagKey>`, a line of it `CodeBlock_<tagKey>.Line_<number>`, the message under a line `CodeBlock_<tagKey>.Note_<number>`, and the button that copies `CodeBlock_<tagKey>.Button_copy`. A press on that button is reported as a `CodeBlock` `copy` event with whether the code got there. Nothing of the code is reported.
Bloğun otomasyon anahtarı: blok `CodeBlock_<tagKey>`, bir satırı `CodeBlock_<tagKey>.Line_<number>`, bir satırın altındaki mesaj `CodeBlock_<tagKey>.Note_<number>`, kopyalama düğmesi `CodeBlock_<tagKey>.Button_copy` olur. O düğmeye basış, kodun panoya ulaşıp ulaşmadığıyla, bir `CodeBlock` `copy` olayı olarak bildirilir. Koddan hiçbir şey bildirilmez.

> `PantrixCodeBlock` given its lines one by one, each with what is said about it: a band behind a line that is to be looked at, the lines that were added and taken out, a finding with its message under the line it is about.
Satırları tek tek verilen `PantrixCodeBlock`; her satır kendisi hakkında söyleneni taşır: bakılacak bir satırın arkasındaki bant, eklenen ve çıkarılan satırlar, hakkında olduğu satırın altında mesajıyla bir bulgu.

> `codeLines` makes the lines of a text, to be marked from there.
`codeLines` bir metnin satırlarını verir; işaretlemeye oradan başlanır.

> A line with a mark is drawn on the soft fill of its tone's role, and written in the one colour the theme pairs with that fill; a bar in the role's colour runs down its left edge. A mark's message stands under its line, after the tone's icon, in the app's own reading direction, and does not scroll sideways with the code.
İşaretli bir satır, tonunun rolünün yumuşak dolgusu üstüne çizilir ve temanın o dolguyla eşlediği tek renkle yazılır; sol kenarından rolün renginde bir çubuk iner. Bir işaretin mesajı satırının altında, tonun ikonundan sonra, uygulamanın kendi okuma yönünde durur ve kodla birlikte yana kaymaz.

> the lines, in their order. The button copies their texts, a line to a line.
Satırlar, sırasıyla. Düğme onların metinlerini satır satır kopyalar.

> what the header says first: a file's name, or what the code is.
Başlığın ilk söylediği: bir dosyanın adı ya da kodun ne olduğu.

> the language's name, written after the title in the header, as it is to be read.
Dilin adı; başlıkta addan sonra, okunacağı gibi yazılır.

> whether a line too long for the block goes on under itself.
Bloğa sığmayan satırın kendi altında sürüp sürmediği.

> whether the code can be selected and copied by the system's own means.
Kodun seçilip sistemin kendi yoluyla kopyalanıp kopyalanamadığı.

> called after that button was pressed, with whether the code got to the clipboard.
O düğmeye basıldıktan sonra, kodun panoya ulaşıp ulaşmadığıyla çağrılır.

> what the screen puts at the header's end, before the button that copies.
Ekranın başlığın sonuna, kopyalama düğmesinden önce koyduğu şey.

> what the screen puts at the header's start, before the icon and the title: the tabs of a file in two forms, written in the header's colour.
Ekranın başlığın başına, ikondan ve başlıktan önce koyduğu şey: bir dosyanın iki biçiminin sekmeleri, başlığın renginde yazılır.

> what the code is set in: the theme's `code` where it is not given.
Kodun yazıldığı stil: verilmezse temanın `code`'u.

> the block's automation key, as the other overload has it.
Bloğun otomasyon anahtarı; öteki biçimdeki gibi.
