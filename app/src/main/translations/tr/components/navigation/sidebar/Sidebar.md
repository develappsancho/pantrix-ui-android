# components/navigation/sidebar/Sidebar.kt

> The column of destinations down the side of an app: groups, sections two levels deep that open in place, a rail of icons it collapses to, by itself where the page is narrow, and what the rail opens.
Bir uygulamanın yanı boyunca hedeflerin sütunu: gruplar, yerinde açılan iki düzey derin bölümler, sayfa dar olunca kendiliğinden katlandığı bir ikon rayı ve rayın açtığı şey.

> drawer, navigation drawer, side menu, side navigation, collapsible menu, sidenav
kenar çubuğu, yan menü, gezinme çekmecesi, çekmece, yan gezinme, katlanır menü

> The column of destinations down the side of an app, with the sections of the app it holds.
Bir uygulamanın yanındaki, uygulamanın bölümlerini de tutan hedefler sütunu.

> A sidebar is two levels deep and no more: sections, and the destinations inside them. A section opens and closes in place, and by default opening one closes whichever was open (`singleExpanded`), so a sidebar of six sections stays the height of six rows and not of everything the app can show. The rows between the header and the pinned destinations scroll when there are more than fit.
Bir sidebar iki düzeydir, daha derini yoktur: bölümler ve içlerindeki hedefler. Bir bölüm yerinde açılır ve kapanır. Varsayılan olarak bir bölümü açmak açık olanı kapatır (`singleExpanded`), böylece altı bölümlü bir sidebar, uygulamanın gösterebileceği her şeyin değil, altı satırın boyunda kalır. Başlıkla sabit hedeflerin arasındaki satırlar, sığmadıklarında kayar.

> `collapsed`, it is a rail of icons. A destination's icon then carries its name, which a tooltip shows, and a section opens what it holds beside the rail (`flyout`): a card, as a mouse rests on the section and at a press without one, or a column of its own that moves the page over. Either goes once a destination in it is chosen, and it is where a row's `SidebarItem.detail` is written. A top-level row without an icon stands on the rail as the first letter of its label: an icon says more.
`collapsed` iken ikonlardan bir raydır. Bir hedefin adını o zaman ikonu taşır ve bir tooltip gösterir; bir bölüm içindekileri rayın yanında açar (`flyout`): bir fare bölümün üstünde beklerken ve faresiz bir basışta açılan bir kartta, ya da sayfayı yana iten kendi sütununda. İkisi de içindeki bir hedef seçilince gider ve bir satırın `SidebarItem.detail`'i orada yazılır. İkonu olmayan bir üst düzey satır rayda etiketinin baş harfiyle durur: bir ikon daha çok şey söyler.

> By default the sidebar takes the rail by itself where its column would crowd the page (`adaptive`): an unfolded foldable, a tablet held upright and a narrow window get the rail, a wide window the column. The header and the footer are told which it is, through `SidebarSlotScope.collapsed`.
Varsayılan olarak sidebar, sütununun sayfayı sıkıştıracağı yerde kendiliğinden raya iner (`adaptive`): açık bir katlanır telefonda, dik tutulan bir tablette ve dar bir pencerede ray, geniş bir pencerede sütun görünür. Başlık ve alt bilgi hangisinin göründüğünü `SidebarSlotScope.collapsed` ile öğrenir.

> Which destination is current and which sections are open are both the caller's state: navigation belongs to the app, and a sidebar that kept its own would fight the back button, a deep link and a restored process.
Hangi hedefte bulunulduğu ve hangi bölümlerin açık olduğu çağıranın durumudur: gezinme uygulamanındır ve kendi durumunu tutan bir sidebar geri tuşuyla, bir bağlantıyla açılan sayfayla ve geri yüklenen bir süreçle çatışırdı.

> The current destination is told three ways: its fill, a label a step heavier than the others, and its selected state for TalkBack. The section that holds it is written heavier too, and on the rail it has the fill and the bar on the rail's edge: a closed section still says where the app is. A section says to TalkBack whether it is open, and a closed one composes nothing of what it holds. A row is never lower than Android's touch target, and grows with a larger type. Rows that do not fit scroll, with Pantrix's scroll bar along the sidebar's end while they move.
Bulunulan hedef üç yolla söylenir: dolgusu, ötekilerden bir kademe kalın etiketi ve TalkBack için seçili durumu. Onu tutan bölüm de daha kalın yazılır ve rayda dolguyu ve rayın kenarındaki çubuğu taşır: kapalı bir bölüm de uygulamanın nerede olduğunu söyler. Bir bölüm TalkBack'e açık olup olmadığını söyler ve kapalı olan içindekilerden hiçbirini kurmaz. Bir satır Android'in dokunma hedefinden hiç alçak olmaz ve daha büyük bir yazıyla uzar. Sığmayan satırlar kayar; kayarken sidebar'ın sonunda Pantrix'in kaydırma çubuğu durur.

> Each row is a stop of Tab's, and the up and the down arrow take the focus from one row to the next, the pinned ones after the rest, without choosing it: Enter or Space does. What a section of the rail opens is walked the same.
Her satır Tab'ın bir durağıdır; yukarı ve aşağı ok odağı bir satırdan ötekine, sabitlenenlere de ötekilerden sonra, taşır ve onu seçmez: seçen Enter ya da boşluk tuşudur. Rayın bir bölümünün açtığı da aynı gezilir.

> the rows, in groups, in order. A line is drawn between one group and the next.
Satırlar, gruplar hâlinde ve sırasıyla. Bir grupla sonraki arasına bir çizgi çizilir.

> the key of the destination the app is showing, or null where it shows none of them.
Uygulamanın gösterdiği hedefin anahtarı; hiçbirini göstermiyorsa null.

> called with the key of a destination that was pressed. The sidebar changes nothing by itself.
Basılan hedefin anahtarıyla çağrılır. Sidebar kendiliğinden hiçbir şey değiştirmez.

> the keys of the sections that are open in the column. The rail opens a section beside itself and keeps which by itself: nothing of it is the app's to restore.
Sütunda açık olan bölümlerin anahtarları. Ray bir bölümü kendi yanında açar ve hangisini açtığını kendisi tutar: uygulamanın bundan geri yükleyeceği bir şey yoktur.

> called with the keys that are to be open after a section of the column was pressed.
Sütunun bir bölümüne basıldıktan sonra açık olması gereken bölümlerin anahtarlarıyla çağrılır.

> the sidebar's modifier. The sidebar is as wide as its style says, and wider by the `insets` at its sides, and as tall as the room it is given: its rows take what the header, the pinned destinations and the footer leave, and scroll inside it. Where the room has no end, inside a page that scrolls, it needs a height of its own.
Sidebar'ın modifier'ı. Sidebar stilinin söylediği kadar geniştir, yanlarındaki `insets` kadar da genişler. Boyu kendisine verilen yerin boyudur: satırları başlığın, sabit hedeflerin ve alt bilginin bıraktığı yeri alır ve o yerin içinde kayar. Yerin sonu yoksa, yani kayan bir sayfanın içinde, kendi boyu gerekir.

> whether the sidebar is drawn as its rail, at any width. The shape changes at once, and the sidebar's width follows it over the theme's motion, the page beside it moving with it.
Sidebar'ın, genişlik ne olursa olsun, ray olarak çizilip çizilmediği. Biçim hemen değişir, sidebar'ın genişliği temanın hareketiyle onu izler ve yanındaki sayfa onunla birlikte kayar.

> whether the sidebar takes the rail by itself where the column would crowd the page: where the width it is offered, less the column's, is under the window's expanded breakpoint, 840dp unless the window's breakpoints say otherwise, below which a page has no room for two panes. False leaves the shape to `collapsed` alone: for a sidebar in a drawer, which covers the page and crowds nothing, or for an app that lets its user pin the column. It measures what it is offered, so it cannot be asked its intrinsic size: turn it off under a parent that is sized by `IntrinsicSize`.
Sütunun sayfayı sıkıştıracağı yerde sidebar'ın kendiliğinden raya inip inmediği: kendisine verilen genişlikten sütunun genişliği çıkınca kalan, pencerenin Expanded sınırının altındaysa iner; pencerenin sınırları başkasını söylemedikçe bu 840dp'dir. O sınırın altında bir sayfada iki bölmeye yer yoktur. Değeri false ise biçimi yalnızca `collapsed` belirler: bu, sayfayı örten ve hiçbir şeyi sıkıştırmayan bir çekmecedeki sidebar ya da kullanıcısının sütunu sabitlemesine izin veren bir uygulama içindir. Kendisine verilen yeri ölçer, bu yüzden intrinsic boyutu sorulamaz: boyutu `IntrinsicSize` ile belirlenen bir üst öğenin altında kapat.

> what a section of the rail opens: `SidebarFlyout.Popup`, a card beside the section, or `SidebarFlyout.Panel`, a column beside the rail that moves the page over. The column opens its sections in place either way.
Rayın bir bölümünün ne açtığı: `SidebarFlyout.Popup` bölümün yanında bir kart, `SidebarFlyout.Panel` rayın yanında, sayfayı yana iten bir sütun açar. Sidebar sütun hâlindeyken bölümlerini iki durumda da yerinde açar.

> whether opening a section of the column closes whichever was open.
Sütunun bir bölümünü açmanın, açık olan bölümü kapatıp kapatmadığı.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this sidebar's own colours, where they are not the theme's: the ones set here, with the theme's for the rest. What a rail's section opens is drawn in them too.
Bu sidebar'ın, temanınkilerden farklı olan kendi renkleri: burada verilenler kullanılır, gerisi temanınki kalır. Bir rayın bölümünün açtığı kart ya da sütun da bu renklerle çizilir.

> what stands above the rows and does not scroll: the app's mark, a workspace switcher. A line sets it off, unless the style's `headerDivider` says no. It lays itself out for the width it has, by `SidebarSlotScope.collapsed`.
Satırların üstünde durur ve kaymaz: uygulamanın işareti, bir çalışma alanı seçici. Stilin `headerDivider`'ı hayır demedikçe bir çizgiyle ayrılır. `SidebarSlotScope.collapsed`'a bakarak elindeki genişliğe göre yerleşir.

> destinations pinned under the rows, below a line: settings, help. They are no sections: one that has children is refused.
Satırların altına, bir çizgiden sonra sabitlenen hedefler: ayarlar, yardım. Bölüm olamazlar: çocuğu olan biri reddedilir.

> what stands at the very bottom and does not scroll, below `footerItems` and a line: an account, a plan. It lays itself out for the width it has, as the header does.
En altta, `footerItems`'ın ve bir çizginin altında durur ve kaymaz: bir hesap, bir plan. Başlık gibi, elindeki genişliğe göre yerleşir.

> the room the sidebar keeps clear at its edges while its fill runs behind it: what a scaffold gives its side bar, so that the rows stand clear of the system bars.
Sidebar'ın kenarlarında boş bıraktığı pay. Dolgusu bu payın arkasına uzanır. Bir scaffold'un yan bar'ına verdiği paydır: böylece satırlar sistem çubuklarının dışında durur.

> the type a row's name is set in, in the column, in a section's and in what a rail's section opens: the theme's `label` unless given. The current destination and the section that holds it are set a step heavier than it. A colour in it is not a row's, which is the row's state's.
bir satırın adının yazı stili; sütunda, bir bölümün içinde ve rayın bir bölümünün açtığında: verilmezse temanın `label` stili. Bulunulan hedef ve onu tutan bölüm ondan bir kademe kalın yazılır. İçindeki bir renk satırın değildir; satırın rengi durumundandır.

> the type a group's title is set in, in capitals: the theme's `caption`, bold, unless given. It is written in the sidebar's quiet colour whatever colour it holds.
bir grubun başlığının büyük harflerle yazıldığı stil: verilmezse temanın `caption` stili, kalın. İçinde hangi renk olursa olsun sidebar'ın sessiz rengiyle yazılır.

> the sidebar's automation key: the sidebar is `Sidebar_<tagKey>`, a destination in it `Sidebar_<tagKey>.Item_<key>` wherever it is shown, and a section `Sidebar_<tagKey>.Section_<key>`; what a rail's section opens is `Sidebar_<tagKey>.Flyout_<key>` or `Sidebar_<tagKey>.Panel_<key>`. A press is reported as a `Sidebar` event: `select` with the destination's key and whether the sidebar was its rail, `expand` and `collapse` with the section's.
Sidebar'ın otomasyon anahtarı: sidebar `Sidebar_<tagKey>`, içindeki bir hedef nerede gösterilirse gösterilsin `Sidebar_<tagKey>.Item_<key>`, bir bölüm `Sidebar_<tagKey>.Section_<key>` olur; bir rayın bölümünün açtığı ise `Sidebar_<tagKey>.Flyout_<key>` ya da `Sidebar_<tagKey>.Panel_<key>`. Bir basış `Sidebar` olayı olarak bildirilir: `select` hedefin anahtarını ve sidebar'ın o sırada ray olup olmadığını, `expand` ile `collapse` bölümün anahtarını taşır.

> What a sidebar's header and its footer are laid out in: a column as wide as the sidebar, which knows the shape the sidebar is drawn in.
Bir sidebar'ın başlığının ve alt bilgisinin içinde yerleştirildiği yer: sidebar kadar geniş, sidebar'ın hangi biçimde çizildiğini bilen bir sütun.

> A header lays itself out for the width it has, a mark alone on the rail and the mark with a name beside it in the column, and a footer does the same with an avatar.
Bir başlık elindeki genişliğe göre yerleşir: rayda yalnızca bir işaret, sütunda işaret ve yanında bir ad. Bir alt bilgi aynısını bir avatarla yapar.

> Whether the sidebar is drawn as its rail: because the caller said so, or because an adaptive sidebar took the rail by itself.
Sidebar'ın ray olarak çizilip çizilmediği: çağıran öyle dediği için ya da adaptive bir sidebar kendiliğinden raya indiği için.

> What a section of a collapsed `PantrixSidebar`, its rail, opens to show its destinations.
Daraltılmış bir `PantrixSidebar`'da, yani rayda, bir bölümün hedeflerini göstermek için açtığı şey.

> A card beside the section, as tall as what it holds. Where there is a mouse it is up while the pointer rests on the section or on the card, so that moving down the rail reads each section in turn; a press without a pointer, a finger's, the keyboard's or TalkBack's, opens it with the keyboard in it, until it is dismissed.
Bölümün yanında, içindekiler kadar yüksek bir kart. Fare olan yerde, imleç bölümün ya da kartın üzerinde durduğu sürece açıktır. Böylece imleç raydan aşağı inerken her bölüm sırayla okunur. Farenin olmadığı bir basış, yani parmağın, klavyenin ya da TalkBack'in basışı, kartı açar ve klavyeyi kartın içine alır, kart da kapatılana kadar açık kalır.

> The section's destinations in a column of their own against the rail, the column's width and the rail's height: a part of the sidebar, which is wider by it, so that the page beside it moves over and is not covered. It opens at a press, and not as a pointer passes. Choosing a destination, pressing the section again and Escape close it, and pressing another section shows that one's.
Bölümün hedefleri, raya bitişik kendi sütunlarında: sütunun genişliğinde ve rayın boyunda. Sidebar'ın bir parçasıdır ve sidebar o kadar genişler. Böylece yanındaki sayfa örtülmez, yana itilir. Bir basışla açılır, imleç geçerken açılmaz. Bir hedef seçmek, bölüme yeniden basmak ve Escape onu kapatır; başka bir bölüme basmak onunkini gösterir.
