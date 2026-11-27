# components/container/toolbar/ToolbarItem.kt

> One thing a `PantrixToolbar` holds: a button with words, a button with an icon alone, a button that opens a menu, or a line between two groups.
Bir `PantrixToolbar`'ın tuttuğu bir şey: sözcüklü bir düğme, yalnızca simgeli bir düğme, menü açan bir düğme ya da iki grubun arasındaki bir çizgi.

> Where the bar is too narrow for all of them, the items give way one at a time, the lowest `priority` first and of two alike the later one: a button with words and an icon is drawn as its icon, and where even that has no room it goes into the menu behind the bar's "…" button, before the next item gives up anything. In the menu it is a row with the same words, icon and tag.
Bar hepsine dar geldiğinde öğeler, en düşük `priority`'den başlayarak, eşitlerden sondaki önce, birer birer yer açar: sözcüklü ve simgeli bir düğme simgesiyle çizilir; ona da yer yoksa, bir sonraki öğe bir şey bırakmadan önce barın "…" düğmesinin arkasındaki menüye gider. Menüde aynı sözcükleri, simgesi ve etiketiyle bir satırdır.

> What names the item in the bar and in the menu: the same in every language, one to a bar.
Öğeyi barda ve menüde adlandıran: her dilde aynı, bir barda bir tane.

> How long the item stays in the bar as room runs short: the lowest folds first.
Yer daraldıkça öğenin barda ne kadar kaldığı: en düşüğü önce katlanır.

> The item's automation key where it is to be another than `key`: the item is `Action_<tagKey>`, in the bar and in the menu alike, inside the tag of a bar that has a key, as `Toolbar_document.Action_format`.
Öğenin, `key`'den başka olacaksa, otomasyon anahtarı: öğe barda da menüde de, anahtarı olan bir barın etiketinin içinde `Action_<tagKey>` olur, `Toolbar_document.Action_format` gibi.

> What the button does: its words, and its name for TalkBack.
Düğmenin yaptığı: sözcükleri ve TalkBack için adı.

> Called when the button is pressed, in the bar or in the menu.
Düğmeye barda ya da menüde basılınca çağrılır.

> What stands before the words, and for the button where they have no room; null for a button that is only ever written, which goes into the menu where its words have no room.
Sözcüklerin önünde, sözcüklere yer olmayınca da düğmenin yerine duran; yalnızca yazılan bir düğme için null, sözcüklerine yer olmayınca menüye gider.

> How the button is drawn in the bar: `ButtonVariant.Text` by default; a `ButtonVariant.Destructive` one is drawn in the menu's destructive colour there.
Düğmenin barda nasıl çizildiği: varsayılanı `ButtonVariant.Text`; `ButtonVariant.Destructive` olan menüde menünün yıkıcı renginde çizilir.

> Whether the button can be pressed now.
Düğmeye şimdi basılıp basılamayacağı.

> What TalkBack calls the button, in the bar and as a row of the menu, where its words alone do not say what it does; null for its `label`.
TalkBack'in düğmeyi bar'da ve menünün bir satırı olarak ne diye çağırdığı, sözleri tek başına ne yaptığını söylemediği yerde; null, `label`'ı içindir.

> Whether the button is the one in effect among buttons that each show one view, as a tab is: drawn in `ButtonVariant.Soft`'s pale fill whatever its `variant`, told to TalkBack as selected, and checked as a row of the menu. A button that is not selected is read as any other.
Düğmenin, her biri bir görünümü gösteren düğmeler arasında, bir sekme gibi, geçerli olan olup olmadığı: `variant`'ı ne olursa olsun `ButtonVariant.Soft`'un açık dolgusuyla çizilir, TalkBack'e seçili diye söylenir ve menünün bir satırı olarak işaretlidir. Seçili olmayan bir düğme öteki düğmeler gibi okunur.

> A button with words, and an `icon` before them where it has one: the icon alone, its words for a tooltip and TalkBack, where the bar has no room for the words.
Sözcüklü bir düğme, varsa önünde bir `icon`: barda sözcüklere yer olmayınca yalnızca simge, sözcükleri tooltip ve TalkBack için.

> What stands for what the button does.
Düğmenin yaptığının yerine duran.

> What the button does, in a word or two.
Düğmenin yaptığı, bir iki sözcükle.

> A button with an icon alone, its `label` for a tooltip and TalkBack, and the row's words in the menu.
Yalnızca simgeli bir düğme; `label`'ı tooltip ve TalkBack için, menüde de satırın sözcükleri.

> What the button says: the choice in effect, or what the menu is for.
Düğmenin söylediği: geçerli seçim ya da menünün ne için olduğu.

> The rows of its menu, in order.
Menüsünün satırları, sırasıyla.

> What stands for the button where its words have no room; null for a button that goes into the bar's menu then.
Sözcüklerine yer olmayınca düğmenin yerine duran; o zaman barın menüsüne giden bir düğme için null.

> How the button is drawn in the bar: `ButtonVariant.Text` by default.
Düğmenin barda nasıl çizildiği: varsayılanı `ButtonVariant.Text`.

> What TalkBack calls the button, in the bar and as a row of the menu: the choice in effect and what pressing changes, `Format: JSON. Change the format`, where its words say the choice alone; null for its `label`.
TalkBack'in düğmeyi bar'da ve menünün bir satırı olarak ne diye çağırdığı: geçerli seçim ve basmanın neyi değiştirdiği, `Biçim: JSON. Biçimi değiştir`, sözleri yalnızca seçimi söylediği yerde; null, `label`'ı içindir.

> A button that opens a menu of `items`: a choice among several, as a document's format, with a chevron after its words. In the bar's menu it is one row, which shows the items in the menu's place, under a row that goes back.
`items`'tan bir menü açan düğme: birkaçı arasından bir seçim, bir belgenin biçimi gibi; sözcüklerinden sonra bir okla. Barın menüsünde tek satırdır; satırlarını menünün yerinde, geri dönen bir satırın altında gösterir.

> A line between two groups of a bar. It is drawn only where something stands on either side of it, and never goes into the menu.
Bir barın iki grubunun arasındaki çizgi. Yalnızca iki yanında bir şey durduğunda çizilir ve hiç menüye gitmez.

> A row of a menu a `PantrixToolbar` opens: of a `ToolbarItem.Menu`, or of the bar's own "…" menu, which holds it whatever the room.
Bir `PantrixToolbar`'ın açtığı bir menünün satırı: bir `ToolbarItem.Menu`'nün ya da barın, yer ne olursa olsun onu tutan kendi "…" menüsünün.

> What names the row: the same in every language, one to a menu.
Satırı adlandıran: her dilde aynı, bir menüde bir tane.

> What the row does, in a word or two.
Satırın yaptığı, bir iki sözcükle.

> Called when the row is chosen, after the menu has been asked to close.
Satır seçilince, menüden kapanması istendikten sonra çağrılır.

> What stands before the words.
Sözcüklerin önünde duran.

> Whether the row can be chosen now.
Satırın şimdi seçilip seçilemeyeceği.

> Whether the row is the choice in effect among rows that each choose one thing: a check stands at its end, and TalkBack is told it is selected.
Her biri bir şey seçen satırlar arasında satırın geçerli seçim olup olmadığı: sonunda bir onay işareti durur, TalkBack'e seçili olduğu söylenir.

> Whether the row deletes or undoes something that cannot be had back: drawn in the menu's destructive colour.
Satırın geri alınamayan bir şeyi silip silmediği ya da bozup bozmadığı: menünün yıkıcı renginde çizilir.

> The row's automation key where it is to be another than `key`: the row is `MenuItem_<tagKey>` inside the menu's tag.
Satırın, `key`'den başka olacaksa, otomasyon anahtarı: satır menünün etiketinin içinde `MenuItem_<tagKey>` olur.
