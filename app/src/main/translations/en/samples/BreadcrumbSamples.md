# samples/BreadcrumbSamples.kt

> Klasörlerde gezinme
Navigating folders

> En yalın hâli: izin sayfaları (`items`) ve birine basılınca ne olacağı (`onSelect`). Hangi sayfada olunduğu ekranın durumudur; iz onu tutmaz, yalnızca basılan sayfanın anahtarını bildirir.
At its plainest: the trail's pages (`items`) and what happens when one of them is pressed (`onSelect`). Which page the app is on is the screen's state; the trail does not hold it, and only reports the key of the page that was pressed.

> Üstteki bir klasöre bas: oraya çıkılır ve iz o klasörde biter. "Alt klasöre in" yolu yeniden uzatır. Son sayfa basılmaz: orası zaten bulunulan yerdir.
Press a folder above: the app goes up to it, and the trail ends in that folder. "Go deeper" makes the path longer again. The last page is not pressed: that is where the app already is.

> "Dosyalar"
"Files"

> "Yıldızlılar"
"Starred"

> "Takvim"
"Calendar"

> "Bugün"
"Today"

> "Alt klasöre in"
"Go deeper"

> "Buradasın: ${FOLDERS[depth - 1].label}"
"You are here: ${FOLDERS[depth - 1].label}"

> "Ana sayfa"
"Home"

> "Belgeler"
"Documents"

> "Projeler"
"Projects"

> "Pantrix"
"Pantrix"

> "Tasarım"
"Design"

> "Tasarım sistemleri ve bileşen kitaplıkları"
"Design systems and component libraries"

> "Geniş ve dar pencereler için gezinme"
"Navigation for wide and narrow windows"

> En çok üç sayfa gösteren bir satır
A row that shows three pages at the most

> `maxItems = 3`: satır, yeri olsa da üçten çok sayfa göstermez. İlk sayfa ve son ikisi kalır; aradakiler üç noktalı düğmenin arkasındadır.
`maxItems = 3`: the row shows no more than three pages, even where it has room. The first page and the last two stay; those between them are behind the three-dot button.

> Düğmeye bas: katlanan klasörler izdeki sırayla bir menüde açılır. Menüden seçilen klasör de satırdaki gibi `onSelect` ile bildirilir ve oraya çıkılır. Yol üç sayfaya inince düğme kalkar.
Press the button: the folded folders open as a menu, in the order of the trail. A folder chosen in the menu is reported through `onSelect` as one pressed in the row is, and the app goes up to it. When the path is down to three pages the button goes.

> İkonlar: adın önünde ya da adın yerine
Icons: before the name or in its place

> `icon` sayfanın adından önce durur ve adın rengindedir. İkon ile ad tek bir bağlantıdır: ikona basmak ada basmaktır, klavye için ikinci bir durak ve okuyucu için ikinci bir şey değildir.
`icon` stands before the page's name, in the name's colour. The icon and the name are one link: a press on the icon is a press on the name, and the icon is no second stop for the keyboard and no second thing for a screen reader.

> İlk izde ilk sayfa `iconOnly` ile yalnızca ikonuyla gösterilir: adını ekran okuyucuya söyleyen bir düğmedir. İkonu olmayan sayfa, `iconOnly` ne derse desin adıyla yazılır.
In the first trail the first page is shown by its icon alone, with `iconOnly`: it is a button that says its name to a screen reader. A page without an icon is written by its name whatever `iconOnly` says.

> İkinci izde yalnızca ikonuyla gösterilen iki sayfa katlanmış durumda. Üç noktalı düğmeye bas: menü her sayfanın ikonunun yanına adını da yazar.
In the second trail two pages that are shown by their icons alone are folded away. Press the three-dot button: the menu writes each page's name beside its icon.

> Satıra sığmayan yol kendiliğinden katlanır
A path too long for its row folds by itself

> `maxItems` verilmedi: iz, kendisine kalan genişliğe göre katlanır. Önce ilk sayfadan sonrakiler, gerektiği kadarı, düğmenin arkasına geçer; iz başladığı ilk sayfayı ve bulunduğu son sayfaları tutar. İlk ve son sayfa düğmenin yanına da sığmıyorsa uzun adlar aynı genişliğe kesilir, kısa ad olduğu gibi kalır.
No `maxItems` is given: the trail folds to the width that is left to it. First the pages after the first go behind the button, as few of them as it takes; the trail keeps its first page, where it began, and its last ones, where it is. Where the first page and the last do not fit beside the button either, the long names are cut to one width, and a short one stays as it is.

> Aynı yol üç genişlikte: ilki örneğin genişliğinde, ötekiler en çok 480dp ve 240dp genişliğindeki çerçevelerde. Ortadaki çerçevede aradaki sayfa düğmenin arkasındadır; dar çerçevede son sayfanın adı da kesilir. Telefonu dik tut ya da bölünmüş ekranda pencereyi daralt: ilk iz de aynı sırayla katlanır.
The same path at three widths: the first as wide as the example, the others in frames 480dp and 240dp wide at the most. In the middle frame the page in between is behind the button; in the narrow frame the last page's name is cut as well. Hold the phone upright, or narrow the window in split screen: the first trail folds in the same order.

> Bir dolgunun üstünde
On a fill

> Temanın zemini olmayan bir dolgunun üstünde iz. Renk verilmedi: dolgu, üstüne ne renkle yazıldığını söyler ve izin tamamı, bağlantılar, ekrandaki sayfa ve işaretler, o renkle yazılır. Temanın bağlantı ve yazı renkleri temanın kendi zeminleri içindir; burada bağlantı, ekrandaki sayfadan altındaki çizgiyle ayrılır.
A trail on a fill that is not one of the theme's grounds. No colour is given: the fill says what is written on it, and all of the trail, its links, the page on screen and the marks, is written in that colour. The theme's link and text colours are for the theme's own grounds; here a link is told from the page on screen by its underline.

> Yazı stili ve ölçüler
Text style and sizes

> `textStyle` adların yazı stilidir: verilmeyen iz temanın `label` stiliyle yazılır. `style` ise ölçüleri verir: `itemGap` bir adla yanındaki işaretin ve bir ikonla adının arası, `separatorSize` işaretin ve katlanmış sayfaların düğmesinin, `iconSize` sayfanın kendi ikonunun boyu. Yalnızca verilen alanlar değişir.
`textStyle` is the type the names are set in: a trail that is given none is written in the theme's `label` style. `style` gives the sizes: `itemGap` is the room between a name and the mark beside it, and between an icon and its name; `separatorSize` is the size of the mark and of the button for the folded pages; `iconSize` is the size of a page's own icon. Only the fields that are set change.

> Ortadaki iz hiçbir şey verilmemiş hâlidir: 16dp'lik işaretler ve ikonlar, adlardan 4dp uzakta. Üstündeki küçük, altındaki büyük yazılmış aynı izdir. Üçünün satırı da en az temanın dokunma hedefi kadar yüksektir.
The middle trail is as it is with nothing given: 16dp marks and icons, 4dp from the names. The one above it is the same trail set small, and the one below it the same trail set large. The rows of all three are at least as tall as the theme's touch target.

> Bir başlığın üstünde, alçak
Over a title, low

> Bir belge sayfasının başlığının üstündeki iz: bir satır yazı kadar alçak. `minHeight` satırın en az yüksekliğidir; verilmezse temanın dokunma hedefidir. Daha alçak bir satırda da bir sayfanın yanına dokunmak ona ulaşır: tema küçük bir hedefe dokunuş için düzende yer kaplamayan bir pay verir.
The trail over a documentation page's title: as low as a line of text. `minHeight` is the row's least height; where it is not given, it is the theme's touch target. In a lower row a touch beside a page still reaches it: the theme gives a small target room for a touch that takes no room in the layout.

> Bağlantıların altı her zaman çizilidir: dokunarak kullanılan bir ekranda bağlantıyı yazıdan ayıran odur.
The links are always underlined: on a screen used by touch, that is what sets a link apart from the text.

> Oklar yerine eğik çizgiler
Slashes in place of arrows

> `separator = BreadcrumbSeparator.Slash`: sayfaların arasında ok yerine, bir yolun yazıldığı gibi eğik çizgi durur. Çizgi izin yazı stiliyle ve işaretlerin renginde yazılır, bir işaretin yerini (`separatorSize`) alır: iz, oklarla katlandığı yerde katlanır. Ekran okuyucu onu da okumaz.
`separator = BreadcrumbSeparator.Slash`: between the pages stands a slash, as a path is written, in place of an arrow. The slash is written in the trail's type and in the marks' colour, and takes a mark's room (`separatorSize`): the trail folds where it folds with arrows. A screen reader does not read it either.

> Üstteki iz varsayılan oklarla, alttaki aynı sayfalarla eğik çizgilerle yazılmış.
The trail above is written with the default arrows, the one below with the same pages and slashes.

> Kendi renkleri, küçük yazı ve küçük işaretlerle
With its own colours, a small type and small marks

> `colors` bağlantıların (`link`), ekrandaki sayfanın (`current`) ve işaretlerin (`separator`) rengini ayrı ayrı alır; verilmeyen temanınki kalır. Burada bağlantılar ve işaretler temanın hiçbir rolünde olmayan, uygulamanın kendi morundadır; ekrandaki sayfa verilmedi ve temanın yazı renginde kaldı.
`colors` takes the colour of the links (`link`), of the page on screen (`current`) and of the marks (`separator`) one by one; one that is left out stays the theme's. Here the links and the marks are in the app's own purple, which is in none of the theme's roles; the page on screen is given no colour, and stays in the theme's text colour.

> Yazı `footnote`, işaretler 12dp ve adlardan 6dp uzakta: renk, yazı stili ve ölçüler birbirinden bağımsız verilir.
The type is `footnote`, and the marks are 12dp and 6dp from the names: the colour, the text style and the sizes are given independently of each other.

> Ekrandaki sayfanın üstündeki sayfaların izi: her biri oraya dönen bir bağlantı, sonuncusu ekrandaki sayfanın kendisi. Bir klasör yolunda, bir belgenin bölümlerinde ya da bir katalogda okuyana nerede olduğunu ve bir üste nasıl çıkacağını söyler. Bu sayfanın başındaki satır da bir `PantrixBreadcrumb`'dır.
The trail of pages above the one on screen: each a link back to it, the last the page on screen itself. In a path of folders, in the sections of a document or in a catalogue, it tells the reader where they are and how to go up one. The row at the top of this page is a `PantrixBreadcrumb` too.

> İz tek satırdır ve alt satıra geçmez. Satıra sığmadığında kendiliğinden katlanır: ilk sayfadan sonrakiler, gerektiği kadarı, bir düğmenin arkasına geçer ve düğme onları bir menüde açar.
A trail is one line, and never wraps. When it does not fit its row it folds by itself: the pages after the first go behind a button, as few of them as it takes, and the button opens them as a menu.

> **Bağlantılar ve ekrandaki sayfa.** Üstteki sayfalar altı çizili birer bağlantıdır; birine basılınca `onSelect` anahtarını bildirir. Son sayfa ekrandaki sayfadır: yazıdır, basılmaz ve anahtarı hiç bildirilmez.
**Links and the page on screen.** The pages above are links, each underlined; when one is pressed, `onSelect` reports its key. The last page is the page on screen: it is a text, it is not pressed, and its key is never reported.

> **Kendiliğinden katlanır.** Satır dar geldiğinde iz ilk sayfasını ve son sayfalarını tutar, aradakiler üç noktalı düğmenin açtığı menüye geçer. İlk ve son sayfa düğmenin yanına da sığmıyorsa uzun adlar aynı genişliğe kesilir, kısa ad olduğu gibi kalır.
**It folds by itself.** Where the row is too narrow, the trail keeps its first page and its last ones, and those between them go into the menu that the three-dot button opens. Where the first page and the last do not fit beside the button either, the long names are cut to one width, and a short one stays as it is.

> **En çok kaç sayfa.** `maxItems` verilirse satır, yeri olsa da o kadardan çok sayfa göstermez. En az iki olmalıdır: iz ilk ve son sayfasını her zaman gösterir.
**The most pages.** With `maxItems` the row shows no more pages than that, even where it has room. It has to be at least two: a trail always shows its first page and its last.

> **İkonlar.** `BreadcrumbItem.icon` sayfanın adından önce durur; `iconOnly` ile adının yerine geçer ve sayfa, adını ekran okuyucuya söyleyen bir düğme olur.
**Icons.** `BreadcrumbItem.icon` stands before the page's name; with `iconOnly` it takes the name's place, and the page is a button that says its name to a screen reader.

> **Yazı ve ölçüler.** `textStyle` adların yazı stilidir, verilmezse temanın `label` stili. `BreadcrumbStyle` adlarla işaretlerin arasını, işaretin ve ikonun boyunu verir. `minHeight` satırı dokunma hedefinden alçak kurar. `separator` işaretin ne olduğunu seçer: bir ok ya da bir yolun yazıldığı gibi eğik çizgi.
**Type and sizes.** `textStyle` is the names' type, the theme's `label` where it is not given. `BreadcrumbStyle` gives the room between the names and the marks, and the size of the mark and of the icon. `minHeight` makes the row lower than the touch target. `separator` chooses what the mark is: an arrow, or a slash as a path is written.

> **Renkler.** `BreadcrumbColors` bağlantıları, ekrandaki sayfayı ve işaretleri ayrı ayrı boyar. Bir dolgunun üstünde renk verilmeyen izin tamamı, dolgunun üstüne yazılan renktedir.
**Colours.** `BreadcrumbColors` paints the links, the page on screen and the marks one by one. On a fill, all of a trail that is given no colour is in the colour that is written on the fill.

> **Ekran okuyucu.** Satır "Gezinti yolu" adlı bir gruptur, son sayfa "Geçerli sayfa" durumuyla okunur, aradaki işaretler okunmaz.
**Screen reader.** The row is a group named "Breadcrumb", the last page is read with the state "Current page", and the marks in between are not read.

> **Sağdan sola.** Sağdan sola okunan dillerde iz sağdan başlar ve oklar döner; eğik çizgi her dilde aynıdır.
**Right to left.** In languages read from right to left the trail starts on the right, and the arrows turn round; a slash is the same in every language.

> **Otomasyon.** `tagKey` verilen izin sayfaları ve katlanmış sayfaların düğmesi onun içinde adlandırılır: `Breadcrumb_docs.Item_components`, `Breadcrumb_docs.More_pages`.
**Automation.** In a trail that is given a `tagKey`, the pages and the button for the folded pages are named inside it: `Breadcrumb_docs.Item_components`, `Breadcrumb_docs.More_pages`.
