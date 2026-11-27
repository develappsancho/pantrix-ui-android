# components/container/toolbar/Toolbar.kt

> A row of buttons with words, icons, menus and lines between groups that turns its buttons into their icons and folds them into a "…" menu, one at a time by their priority, where it has no room.
Sözcüklü düğmelerden, simgelerden, menülerden ve gruplar arasındaki çizgilerden bir satır; yeri yetmeyince düğmelerini, önceliklerine göre birer birer, simgelerine indirir ve bir "…" menüsüne katlar.

> toolbar, action bar, overflow menu, more actions, command bar, button row
toolbar, action bar, overflow menu, more actions, command bar, button row

> A row of what a screen or a part of it can do, as a document's: buttons with words, buttons with an icon, buttons that open a menu, and lines between their groups, which keeps what has no room in a menu behind a "…" button at its end.
Bir ekranın ya da bir bölümünün, bir belgeninki gibi, yapabildiklerinden bir satır: sözcüklü düğmeler, simgeli düğmeler, menü açan düğmeler ve gruplarının arasındaki çizgiler; yeri olmayanı sonundaki bir "…" düğmesinin menüsünde tutar.

> `start` stands at the bar's start and `end` at its end, the "…" button after it. Where the bar is too narrow for all of them, the items give way one at a time, the lowest `ToolbarItem.priority` first and of two alike the later one: a button with words and an icon is drawn as its icon, a tooltip and TalkBack saying its words, and where even that has no room it goes into the menu, before the next item gives up anything. An item of a higher priority so keeps its words while one of a lower priority has room to give. In the menu each is a row with its words and icon, in the order the items are given, over `menuItems`, the rows the menu holds whatever the room; a `ToolbarItem.Menu` is one row there, which shows its own rows in the menu's place. Where nothing has folded and the menu has no rows of its own, there is no "…" button. A line between two groups is drawn only where something stands on either side of it.
`start` barın başında, `end` sonunda durur, "…" düğmesi ondan sonra. Bar hepsine dar geldiğinde öğeler, en düşük `ToolbarItem.priority`'den başlayarak, eşitlerden sondaki önce, birer birer yer açar: sözcüklü ve simgeli bir düğme simgesiyle çizilir, sözcüklerini tooltip ve TalkBack söyler; ona da yer yoksa, bir sonraki öğe bir şey bırakmadan önce menüye gider. Önceliği yüksek bir öğe böylece, düşük olanın bırakacak yeri oldukça sözcüklerini korur. Menüde her biri, öğelerin verildiği sırayla, sözcükleri ve simgesiyle bir satırdır; altlarında `menuItems`, menünün yer ne olursa olsun tuttuğu satırlar. Bir `ToolbarItem.Menu` orada tek satırdır ve kendi satırlarını menünün yerinde gösterir. Hiçbir şey katlanmadıysa ve menünün kendi satırı yoksa "…" düğmesi yoktur. İki grubun arasındaki çizgi yalnızca iki yanında bir şey durduğunda çizilir.

> The bar is one stop of Tab: the arrows move between its buttons, the "…" one with them, and Home and End go to the first and the last; Tab comes back to the one last left. TalkBack hears it as one group, named by `contentDescription`.
Bar tek bir Tab durağıdır: oklar düğmeleri arasında, "…" düğmesi de dahil, gezer; Home ve End ilkine ve sonuncusuna gider; Tab en son bırakılana döner. TalkBack onu `contentDescription` adıyla tek bir grup olarak duyar.

> The bar has no fill of its own, and is as tall as its buttons: it stands in a bar or over a pane, which gives it its height and its fill. Where `end` has items it is as wide as it may be; where not, as wide as what it shows.
Barın kendi dolgusu yoktur, düğmeleri kadar uzundur: bir barın içinde ya da bir bölmenin üstünde durur, boyunu ve dolgusunu o verir. `end`'in öğeleri varsa olabildiği kadar geniştir; yoksa gösterdiği kadar.

> the items at the bar's start, in order.
barın başındaki öğeler, sırasıyla.

> the bar's modifier.
barın modifier'ı.

> the items at the bar's end, before the "…" button, in order.
barın sonundaki, "…" düğmesinden önceki öğeler, sırasıyla.

> the rows the "…" menu holds whatever the room, under the items that had none.
"…" menüsünün yer ne olursa olsun tuttuğu satırlar, yeri olmayan öğelerin altında.

> how large the bar's buttons are: `ButtonSize.Medium` by default.
barın düğmelerinin boyu: varsayılanı `ButtonSize.Medium`.

> what TalkBack calls the bar, or null for a bar it hears only the buttons of.
TalkBack'in bara verdiği ad, ya da yalnızca düğmeleri duyulan bir bar için null.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: kapsayan her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this call's own colours, where they are not the theme's.
bu çağrının, temanınkiler olmadığı yerde kendi renkleri.

> the bar's automation key: it is `Toolbar_<tagKey>`, and its items, in the bar and in the menu alike, are `Action_<key>` inside it; its "…" button is `More_actions`.
barın otomasyon anahtarı: bar `Toolbar_<tagKey>` olur, öğeleri barda da menüde de onun içinde `Action_<key>`; "…" düğmesi `More_actions`.
