# components/navigation/sidebar/SidebarItem.kt

> A run of a `PantrixSidebar`'s rows, with a line between it and the next, or its `title` over it.
Bir `PantrixSidebar`'ın satırlarından bir dizi; bir sonrakiyle arasında bir çizgi ya da üstünde `title`'ı durur.

> Groups are how a sidebar says which destinations belong together, what the app is above and what it measures below. A group without a title is set apart by a line alone, and a sidebar of one such group draws no line at all. A group with a title opens with it, in small capitals in the quiet colour, as a documentation's "Getting started" and "Guides" do; a rail has no room for words, and draws the line there instead.
Gruplar, bir sidebar'ın hangi hedeflerin birlikte olduğunu, uygulamanın üstte ne olduğunu ve altta neyi ölçtüğünü söyleme yoludur. Adı olmayan bir grup yalnızca bir çizgiyle ayrılır ve tek böyle gruplu bir sidebar hiç çizgi çizmez. Adı olan bir grup, bir belgelemenin "Başlarken" ve "Rehberler" bölümleri gibi, küçük büyük harflerle ve sessiz renkte yazılan adıyla başlar; rayda sözcüklere yer yoktur ve orada onun yerine çizgi çizilir.

> The group's rows, in order.
Grubun satırları, sırasıyla.

> What the group is called, over its rows in the column, or null for a line alone. It is written in capitals by the rules of the theme's language, and TalkBack hears it as a heading.
Grubun adı: sütunda satırlarının üstünde durur; null verilirse yalnızca bir çizgi olur. Temanın dilinin kurallarıyla büyük harfle yazılır ve TalkBack onu bir başlık olarak duyar.

> One row of a `PantrixSidebar`: a destination, or a section with the destinations inside it.
Bir `PantrixSidebar`'ın bir satırı: bir hedef ya da içinde hedefleri olan bir bölüm.

> What the sidebar's `selected` holds and its `onSelect` reports, and what its `expanded` holds for a section. It is the same in every language, so a translated screen still knows where it is.
Sidebar'ın `selected`'ında tutulan ve `onSelect`'iyle bildirilen, bir bölüm için de `expanded`'ında tutulan değer. Her dilde aynıdır, böylece çevrilmiş bir ekran da nerede olduğunu bilir.

> The visible text, and the row's name for TalkBack.
Görünen yazı ve satırın TalkBack'teki adı.

> Drawn before the label, in the label's colour, or null for none. TalkBack passes over it. On the rail, where the icon is the row, a row without one shows the first letter of its label.
Etiketin önünde, etiketin renginde çizilir; ikon yoksa null. TalkBack üstünden geçer. Satırın ikondan ibaret olduğu rayda ikonu olmayan bir satır etiketinin baş harfini gösterir.

> The destinations inside this row. A row that has any is a section and no destination itself: a press opens and closes it. A sidebar is two levels and no more, so a child's own children are not drawn.
Bu satırın içindeki hedefler. Çocuğu olan satır bir bölümdür, kendisi hedef değildir: basılınca açılır ya da kapanır. Sidebar iki düzeydir, daha derini yoktur. Bu yüzden bir çocuğun kendi çocukları çizilmez.

> A number or a state beside the label, "87 open", "48.2M requests", or null for none. It is drawn in what a rail's section opens, where there is room for it, and nowhere for a destination that is in no section. The column is a list of places to go, and a run of figures down its side would read as data.
Etiketin yanında bir sayı ya da bir durum: "87 açık", "48,2 Mn istek"; yoksa null. Bir rayın bölümünün açtığı kartta ya da sütunda yazılır: orada ona yer vardır; hiçbir bölümde olmayan bir hedefinki hiçbir yerde yazılmaz. Sütun gidilecek yerlerin listesidir, yanından aşağı inen rakamlar veri gibi okunurdu.

> Whether the row can be pressed. One that cannot is written in the disabled text's colour. A section that cannot be pressed stays open or closed as the sidebar's `expanded` has it, and each destination inside it follows its own.
Satıra basılıp basılamadığı. Basılamayan satır devre dışı yazı rengiyle yazılır. Basılamayan bir bölüm, sidebar'ın `expanded`'ı ne diyorsa öyle, açık ya da kapalı kalır, içindeki her hedef de kendi değerine uyar.

> A count or a dot on the row, "Crashes 87", or null for none: at the row's end in the column, and on the icon's corner on a rail. It is drawn as a navigation bar's badge is, and a screen reader hears its `contentDescription` with the row. Unlike `detail` it is a mark to be seen at a glance: what waits for the reader.
Satırdaki bir sayı ya da nokta, "Çökmeler 87"; yoksa null: sütunda satırın sonunda, rayda ikonun köşesinde. Bir gezinme çubuğunun rozeti gibi çizilir ve ekran okuyucu onun `contentDescription`'ını satırla birlikte duyar. `detail`'in tersine bir bakışta görülecek bir işarettir: okuyucuyu bekleyen şey.

> The row's automation key, the same in every language, where it is to be another than `key`: a destination is `Item_<tagKey>` and a section `Section_<tagKey>`, inside the tag of a sidebar that has a key, as `Sidebar_main.Item_crashes`.
Satırın otomasyon anahtarı. Her dilde aynıdır ve `key`'den başka olması istendiğinde verilir: anahtarı olan bir sidebar'ın test etiketinin içinde bir hedef `Item_<tagKey>`, bir bölüm `Section_<tagKey>` olur, `Sidebar_main.Item_crashes` gibi.
