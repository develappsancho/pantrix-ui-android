# samples/CodeBlockSamples.kt

> Bir kod parçası
A snippet of code

> En yalın hâli: bir kod metni, onu renklendiren parçalar ve dilin adı. Blok dili bilmez; neyin anahtar sözcük, neyin metin, neyin yorum olduğunu `tokens` söyler. Burada onları uygulamanın kendi Kotlin okuyucusu verir.
At its plainest: a text of code, the tokens that colour it, and the language's name. The block knows no language; `tokens` says what is a keyword, what a string and what a comment. Here the app's own reader of Kotlin gives them.

> Anahtar sözcükler temanın `primary`, türler `info`, metinler `success`, sayılar `warning`, `@` ile başlayan adlar `danger` rolünün rengindedir; yorum `textSecondary` ile ve eğik yazılır. Başlıktaki düğme kodun tamamını kopyalar ve iki saniye bir onay işareti gösterir.
Keywords are in the colour of the theme's `primary` role, types in `info`, strings in `success`, numbers in `warning`, and names that start with `@` in `danger`; a comment is written in `textSecondary`, and slanted. The button in the header copies all of the code and shows a tick for two seconds.

> "Kotlin"
"Kotlin"

> "OrderRepository.kt"
"OrderRepository.kt"

> "Jeton burada boş olabilir; `!!` uygulamayı çökertir."
"The token may be null here; `!!` brings the app down."

> "kotlin:S2259"
"kotlin:S2259"

> "Süre sabiti bir ada alınmalı."
"The length of time belongs in a named constant."

> "AuthRepository.kt"
"AuthRepository.kt"

> "Eklendi"
"Added"

> "Çıkarıldı"
"Removed"

> "Greeting.kt"
"Greeting.kt"

> "Uzun satır kendi altında sürsün"
"Let a long line go on under itself"

> "Shell"
"Shell"

> "build.gradle.kts"
"build.gradle.kts"

> "Kod panoya kopyalandı"
"Code copied to the clipboard"

> "Kod panoya kopyalanamadı"
"The code could not be copied"

> "4 satır"
"4 lines"

> "Kurulum"
"Setup"

> "1. İmza"
"1. Signature"

> "2. Durum"
"2. State"

> "3. Çizim"
"3. Drawing"

> "./gradlew :ui:components:testDebugUnitTest --tests 'com.pantrixui.android.components.CodeBlockTest' "
"./gradlew :ui:components:testDebugUnitTest --tests 'com.pantrixui.android.components.CodeBlockTest' "

> "--offline --console=plain"
"--offline --console=plain"

> "Groovy"
"Groovy"

> "# Demoyu cihaza kur"
"# Install the demo on the device"

> "./gradlew :app:installDebug --offline"
"./gradlew :app:installDebug --offline"

> Bir dosya, kendi yüksekliğinde
A file, in a height of its own

> Bir dosya: `title` adını, `icon` başındaki ikonu, `lineNumbers` satır numaralarını verir. Bloğa bir yükseklik verildi: kod onun içinde, yerinde duran başlığın altında kayar ve yalnızca ekrandaki satırlar kurulur.
A file: `title` gives its name, `icon` the icon before it, `lineNumbers` the line numbers. The block was given a height: the code scrolls in it, under a header that stays, and only the lines on the screen are built.

> Sığmayan satır bölünmez. Kodu yana kaydır: satır numaraları yerinde durur, satırlar onların altından geçer. Bir fare bağlıyken bloğun iki kaydırma çubuğu da görünür ve sürüklenir; bir klavyeyle Tab ile satırlara gelince ok tuşları kodu kaydırır.
A line that does not fit is not broken. Scroll the code sideways: the line numbers stay where they are, and the lines pass under them. With a mouse plugged in both of the block's scroll bars show and can be dragged; with a keyboard, once Tab has come to the lines, the arrow keys scroll the code.

> Bir bulgu, ilgili satırın altında
A finding, under the line it is about

> Bir inceleme: bulgu, hakkında olduğu satırın altında durur. `lines` alan biçimde her satır kendi işaretini taşır; `codeLines` metnin satırlarını verir, ekran istediğini işaretler. Bir işaret satırın arkasına tonunun rolünün yumuşak dolgusunu, sol kenarına rolün renginde bir çubuk çizer; `message` satırın altında, tonun ikonundan sonra yazılır ve `source` sonunda durur.
A review: the finding stands under the line it is about. In the form that takes `lines` each line carries its own mark; `codeLines` gives the lines of the text, and the screen marks the ones it wants. A mark draws the soft fill of its tone's role behind the line and a bar in the role's colour down its left edge; `message` is written under the line, after the tone's icon, and `source` stands at its end.

> İşaretli satır, temanın o dolguyla eşlediği tek renkle yazılır. `firstLineNumber` parçanın dosyada başladığı yeri verir: bulgunun satırı dosyadaki numarasını taşır.
A marked line is written in the one colour the theme pairs with that fill. `firstLineNumber` gives where the part started in its file: the finding's line carries its number in the file.

> Eklenen ve çıkarılan satırlar
Lines added and taken out

> Mesajı olmayan bir işaret yalnızca bir banttır: iki sürümün farkında eklenen satırlar `Success`, çıkarılanlar `Danger` tonunda. Bandın ne demek olduğunu burada satırın başındaki `+` ve `-` de söyler: bir renk, onu göremeyene bir şey söylemez. Ekran okuyucuya satırla birlikte `description` söylenir: "Eklendi", "Çıkarıldı"; ekranda yazmaz.
A mark with no message is a band alone: in the difference of two versions the lines added are in the `Success` tone, the lines taken out in `Danger`. What the band means is said here by the `+` and the `-` at the line's start too: a colour says nothing to one who cannot see it. A screen reader is told the `description` with the line, "Added", "Removed"; it is not written on the screen.

> Bir kılavuzun adımları
The steps of a guide

> İşaretler ekranın verisidir: bir kılavuzun hangi adımında olunduğu değişince başka satırlar öne çıkar. Burada her adım kendi satırlarını `Primary` tonuyla işaretler; adımı değiştir, bant öteki satırlara geçer.
Marks are the screen's data: when the step of a guide changes, other lines stand out. Here each step marks its own lines in the `Primary` tone; change the step, and the band moves to the other lines.

> Bölünen satırlar
Lines that go on under themselves

> Uzun bir komut. `softWrap` ile satır bloğa sığmadığı yerde kendi altında sürer ve blok yana kaymaz; kapalıyken komut tek satırdır ve kod yana kayar. Anahtarı çevir, ikisini karşılaştır.
A long command. With `softWrap` the line goes on under itself where it does not fit the block, and the block does not scroll sideways; without it the command is one line, and the code scrolls sideways. Turn the switch and compare the two.

> Bölünen bir satır girintisini kaybeder: `softWrap` bir komut ya da bir günlük satırı için iyidir, girintisi anlam taşıyan kod için değil.
A line that goes on under itself loses its indent: `softWrap` suits a command or a line of a log, not code whose indent carries meaning.

> Kopyalama ve başlığın sonu
Copying, and the end of the header

> `onCopy` düğmeye basıldıktan sonra, kodun panoya ulaşıp ulaşmadığıyla çağrılır: bunu kendi yoluyla söyleyen ekran burayı dinler. `trailing` başlığın sonuna, kopyalama düğmesinden önce ekranın kendi şeyini koyar: burada satır sayısı.
`onCopy` is called after the button was pressed, with whether the code got to the clipboard: a screen that says so in its own way listens here. `trailing` puts something of the screen's own at the end of the header, before the button that copies: here, the number of lines.

> İkinci blokta `copyable` ve `selectable` kapalı, başlıkta duracak başka bir şey de yok: başlığı yoktur ve kod seçilmez.
In the second block `copyable` and `selectable` are off and nothing else stands in the header: it has no header, and its code is not selected.

> Başlıkta sekmeler
Tabs in the header

> `leading` başlığın başına, ikondan ve başlıktan önce ekranın kendi şeyini koyar: burada aynı satırın iki biçimi arasında seçen iki sekme, bir belgelemenin kurulum adımındaki gibi. Başlığın yazı renginde yazılırlar.
`leading` puts the screen's own thing at the header's start, before the icon and the title: here two tabs that choose between two forms of the same line, as a documentation's setup step does. They are written in the header's text colour.

> `textStyle` kodu temanın `code`'undan başka bir stille yazar: burada `caption` boyunda, kodun ailesiyle, dar bir sütun için. `style`'ın `headerLineWidth`'i başlığın altındaki çizginin kalınlığıdır; `headerHorizontalPadding` başlıktakileri kenara satırlardan daha yakın durdurur.
`textStyle` sets the code in another style than the theme's `code`: here at the size of `caption`, in the code's family, for a narrow column. The `style`'s `headerLineWidth` is the width of the line under the header; `headerHorizontalPadding` keeps what the header holds nearer the side than the lines are.

> Bir kartın içinde, kendi renkleriyle
In a card, in colours of its own

> Bloğun kendi dolgusu ve kenarı vardır: dolgu temanın `surface`'ı, kenar temanın `divider`'ıdır. İkisi de olan bir kartın içinde `colors` ikisini de saydam verir. Verilen renk kullanılır, verilmeyen temanınki kalır.
The block has a fill and an edge of its own: the fill is the theme's `surface`, the edge the theme's `divider`. In a card that has both, `colors` makes both transparent. A colour that is given is used, and one that is not stays the theme's.

> `style` bloğun geometrisini değiştirir; yalnızca verilen alanlar değişir. Burada satırlar kartın iç boşluğunun bittiği yerden başlasın diye `horizontalPadding` sıfır verildi.
`style` changes the block's geometry; only the fields it is given change. Here `horizontalPadding` is zero, so that the lines start where the card's own padding ends.

> Elle yazılan parçalar
Tokens written by hand

> Blok bir dil okuyucusu taşımaz; parçaları uygulama verir. Okuyucusu olmayan kısa bir metnin parçaları elle de yazılır: her `CodeToken` satırdaki bir aralığın (`start`'tan `end`'e) ne olduğudur (`CodeTokenKind`). Burada bir kabuk komutunun satırları doğrudan `CodeLine` olarak kuruldu: yorum `Comment`, komut `Keyword`, görev `StringLiteral`, seçenek `Type`.
The block carries no reader of a language; the app gives the tokens. For a short text with no reader the tokens can be written by hand: each `CodeToken` is what a run of the line is (`CodeTokenKind`), from `start` up to `end`. Here a shell command's lines are built as `CodeLine`s directly: the comment `Comment`, the command `Keyword`, the task `StringLiteral`, the option `Type`.

> Okunmak için dizilmiş kod: temanın kod yazısıyla, her satır kendi satırında, her parçası ne olduğunun renginde ve kopyalanmaya hazır. Bir belgedeki kullanım örneği, incelenen bir dosya, bir komut, iki sürümün farkı böyle gösterilir.
Code set out to be read: in the theme's code type, a line to a line, each part of it in the colour of what it is, and ready to be copied. A usage example in a document, a file under review, a command and the difference between two versions are shown this way.

> Blok gösterdiği dili bilmez. Kodu renklendiren, çağıranın verdiği parçalardır (`tokens`): metnin hangi harflerinin anahtar sözcük, hangilerinin metin, hangilerinin yorum olduğu. Bu sayfada onları uygulamanın kendi Kotlin okuyucusu verir; parça verilmeyen kod tek renkle yazılır.
The block does not know the language it shows. What colours the code are the tokens its caller gives (`tokens`): which letters of the text are a keyword, which a string, which a comment. On this page the app's own reader of Kotlin gives them; code given no tokens is written in one colour.

> **İki biçim.** `code` alan biçim bir metni gösterir. `lines` alan biçim satırları tek tek alır: her satır kendi parçalarını ve kendisi hakkında söyleneni taşır. Bir metnin satırlarını `codeLines` verir; ekran oradan başlar ve istediği satırı işaretler.
**Two forms.** The form that takes `code` shows a text. The form that takes `lines` takes the lines one by one: each line carries its own tokens and what is said about it. `codeLines` gives the lines of a text; a screen starts from there and marks the lines it wants.

> **Parçalar.** On tür parça vardır: düz yazı, yorum, anahtar sözcük, tür, metin, sayı, noktalama, bir şeyin başına yazılan adlar (`@Composable`), bir üyenin ya da bir ayarın adı ve bir işaretleme dilinin öğesi (`div`). Renkleri temanın rollerinden gelir; yorum ayrıca eğik yazılır. İki parça aynı harflerin üstündeyse sonra verilen boyar.
**Tokens.** There are ten kinds of token: plain text, comment, keyword, type, string, number, punctuation, the names written before something (`@Composable`), the name of a member or a setting, and an element of a markup (`div`). Their colours come from the theme's roles; a comment is slanted as well. Where two tokens lie over the same letters, the one given later colours them.

> **Başlık.** Kodun üstünde, söyleyecek bir şey oldukça bir başlık durur: `title`, çoğu zaman bir dosyanın adı; `language`, dilin adı; `icon`; ekranın `leading` ile başına, `trailing` ile sonuna koyduğu şey. Kopyalama düğmesi başlığın sonundadır; söyleyecek başka bir şey yoksa başlık da yoktur ve düğme kodun üstünde, kendi şeridinde durur.
**Header.** Over the code a header stands while there is something to say: `title`, mostly a file's name; `language`, the language's name; `icon`; what the screen puts at its start with `leading` and at its end with `trailing`. The copy button is at the header's end; when there is nothing else to say there is no header, and the button stands over the code, in a strip of its own.

> **Kopyalama ve seçme.** Düğme kodun tamamını kopyalar, ekranda hangi parçası görünüyor olursa olsun. Kopyalayınca iki saniye bir onay işareti gösterir ve bunu ekran okuyucuya da söyler; `onCopy` kodun panoya ulaşıp ulaşmadığını bildirir. Ekrandaki satırlar da seçilir, uzun basarak ya da fareyle sürükleyerek. `copyable = false` düğmeyi kaldırır, `selectable = false` seçmeyi kapatır.
**Copying and selecting.** The button copies all of the code, whatever part of it is on the screen. After a copy it shows a tick for two seconds and tells a screen reader too; `onCopy` reports whether the code got to the clipboard. The lines on the screen can be selected as well, by a long press or by dragging a mouse. `copyable = false` takes the button away, and `selectable = false` turns selection off.

> **Satır numaraları.** `lineNumbers` her satırın başına numarasını yazar; `firstLineNumber` ilk satırın numarasını verir: bir dosyadan alınmış bir parça, orada başladığı yerden başlar. Numaralar seçilmez ve ekran okuyucuya okunmaz.
**Line numbers.** `lineNumbers` writes each line's number before it; `firstLineNumber` gives the first line's number: a part taken out of a file starts where it started there. The numbers are not selected and not read to a screen reader.

> **Yana kayma.** Bloğa sığmayan satır bölünmez: kod yana kayar, satır numaraları yerinde durur. Girintisi kaybolan bir kod satırı okunmaz.
**Scrolling sideways.** A line that does not fit the block is not broken: the code scrolls sideways and the line numbers stay where they are. A line of code that has lost its indent cannot be read.

> **Bölünen satırlar.** `softWrap` ile uzun satır kendi altında sürer: sütunlardan çok sözcüklerin önemli olduğu dar bir ekran için.
**Lines that go on under themselves.** With `softWrap` a long line goes on under itself: for a narrow screen where the words matter more than the columns.

> **Yükseklik.** Yükseklik verilen blokta kod o yüksekliğin içinde, yerinde duran başlığın altında kayar ve yalnızca ekrandaki satırlar kurulur. Yükseklik verilmeyen blok, kayan bir sayfada, 300 satırı geçmiyorsa satırları kadar yüksektir; daha uzun kodda pencereden yüksek olmaz ve onun içinde kayar.
**Height.** In a block given a height the code scrolls in that height, under a header that stays, and only the lines on the screen are built. A block given no height is, in a page that scrolls, as tall as its lines where it has no more than 300; with longer code it is no taller than the window, and scrolls in it.

> **Kaydırma çubukları.** Kaydığı yerde bloğun kendi çubuğu vardır: yan kenarında, yana kayan kodda alt kenarında da. Parmağın altında yalnızca kod kayarken görünür; bir fare bağlıyken kayacak bir şey oldukça durur ve fareyle sürüklenir.
**Scroll bars.** Where it scrolls the block has a bar of its own: at its side, and along its foot for code that scrolls sideways. Under a finger it shows only while the code moves; with a mouse plugged in it stays while there is something to scroll, and the mouse drags it.

> **Klavye.** Bir klavyeyle, kayacak bir şey varken satırlar Tab için bir duraktır. Odak oradayken ok tuşları bir satır ve, yana, bir adım kaydırır; Page Up ve Page Down bir ekran; Home ve End ilk ve son satıra gider.
**Keyboard.** With a keyboard, while there is something to scroll, the lines are a stop for Tab. With the focus there the arrow keys scroll by a line and, sideways, by a step; Page Up and Page Down by a screen; Home and End go to the first line and to the last.

> **Satır işaretleri.** Bir satırın işareti (`CodeMark`) satırın arkasına tonunun rolünün yumuşak dolgusunu, sol kenarına rolün renginde bir çubuk çizer; `message` verilirse mesaj satırın altında durur. Altı ton vardır: `Primary`, `Info`, `Success`, `Warning`, `Danger` ve `Neutral`. İşaretli satırın tamamı, temanın o dolguyla eşlediği tek renkle yazılır.
**Marks on lines.** A line's mark (`CodeMark`) draws the soft fill of its tone's role behind the line and a bar in the role's colour down its left edge; with a `message`, the message stands under the line. There are six tones: `Primary`, `Info`, `Success`, `Warning`, `Danger` and `Neutral`. All of a marked line is written in the one colour the theme pairs with that fill.

> **Kodun yazısı.** `textStyle` kodu temanın `code`'undan başka bir stille yazar: bir telefonun sayfasında daha küçük.
**The code's type.** `textStyle` sets the code in another style than the theme's `code`: smaller on a phone's page.

> **Yazı yönü.** Kod her dilde soldan sağa yazılır; başlık ve bir işaretin mesajı uygulamanın yönündedir.
**Reading direction.** Code is written from left to right in every language; the header and a mark's message follow the app's direction.

> **Renk.** Temanın kendi zeminlerinde her tür parçanın kendi rengi vardır. Temanın bir rol renginin üstünde kodun tamamı orada okunan tek renkle yazılır. `CodeBlockColors` ile verilen renk kullanılır, verilmeyen temanınki kalır.
**Colour.** On the theme's own grounds each kind of token has a colour of its own. On one of the theme's role colours all of the code is written in the one colour that reads there. A colour given with `CodeBlockColors` is used, and one that is not stays the theme's.

> **Satırlar.** Kod satırları sık durur: içlerinde basılan bir şey yoktur. Temanın kod yazısıyla bir satır 20dp'dir ve yazının üstünde ve altında 2dp bırakır. Köşeler kartınkilerdir.
**Lines.** Lines of code stand close: nothing in them is pressed. A line of the theme's code type is 20dp tall and leaves 2dp over and under its words. The corners are the card's.

> **Ekran okuyucu.** Kod satır satır okunur; satır numaraları geçilir. Bir işaretin mesajı satırından sonra, tek bir şey olarak okunur.
**Screen reader.** The code is read a line at a time; the line numbers are passed over. A mark's message is read after its line, as one thing.

> **Otomasyon.** `tagKey` ile blok `CodeBlock_<tagKey>`, bir satırı `CodeBlock_<tagKey>.Line_<number>`, bir satırın altındaki mesaj `CodeBlock_<tagKey>.Note_<number>`, klavyenin kaydırdığı pencere `CodeBlock_<tagKey>.Lines_window`, kopyalama düğmesi `CodeBlock_<tagKey>.Button_copy` olur. Bir kopyalama, panoya ulaşıp ulaşmadığıyla, `copy` olarak bildirilir. Koddan hiçbir şey bildirilmez.
**Automation.** With `tagKey` the block is `CodeBlock_<tagKey>`, a line of it `CodeBlock_<tagKey>.Line_<number>`, the message under a line `CodeBlock_<tagKey>.Note_<number>`, the window a keyboard scrolls `CodeBlock_<tagKey>.Lines_window`, and the button that copies `CodeBlock_<tagKey>.Button_copy`. A copy is reported as `copy`, with whether it got to the clipboard. Nothing of the code is reported.
