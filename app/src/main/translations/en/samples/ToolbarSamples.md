# samples/ToolbarSamples.kt

> Bir belgenin eylemleri
A document's actions

> Bir belgenin eylemleri, seçilen genişlikte: geniş barda hepsi sözcükleriyle; daraldıkça en düşük öncelikli düğme önce simgesine iner, sonra "…" menüsüne düşer, ardından bir sonraki. Kopyala düğmesi en yüksek öncelikte, en son düşer. Bir telefonda 640dp sayfanın genişliğidir.
A document's actions, at the width chosen: in a wide bar all of them with their words; as it narrows, the button of the lowest priority is drawn as its icon first, then falls into the "…" menu, and then the next one. The copy button is of the highest priority and falls last. On a phone, 640dp is the page's width.

> "640 dp"
"640 dp"

> "360 dp"
"360 dp"

> "200 dp"
"200 dp"

> "Biçimle"
"Format"

> "Küçült"
"Minify"

> "Dönüştür"
"Convert"

> "Geçmiş"
"History"

> "Kopyala"
"Copy"

> "Belge"
"Document"

> "Henüz bir eyleme basılmadı."
"No action pressed yet."

> "Son basılan: $pressed"
"Last pressed: $pressed"

> "json"
"json"

> "Geniş"
"Wide"

> "Dar"
"Narrow"

> "Belgenin biçimi"
"The document's format"

> "Doğrula"
"Validate"

> "Doğrulandı"
"Validated"

> "Belgeyi doğrula"
"Validate the document"

> "Paylaş"
"Share"

> "Paylaşıldı"
"Shared"

> "Belgeyi kapat"
"Close the document"

> "Kapatıldı"
"Closed"

> "Biçim: ${FORMATS.getValue(format)}"
"Format: ${FORMATS.getValue(format)}"

> "tree"
"tree"

> "Geri al"
"Undo"

> "Yinele"
"Redo"

> "Ayarlar"
"Settings"

> "Ağaç"
"Tree"

> "table"
"table"

> "Tablo"
"Table"

> "raw"
"raw"

> "Ham metin"
"Raw text"

> "JSON"
"JSON"

> "yaml"
"yaml"

> "YAML"
"YAML"

> "toml"
"toml"

> "TOML"
"TOML"

> Bir seçimin menüsü ve menünün kendi satırları
A choice's menu, and the menu's own rows

> Bir seçimin menüsü: belgenin biçimi, seçili olan işaretli. Menünün kendi satırları, belgeyi paylaşmak ve kapatmak, her genişlikte "…" düğmesinin arkasındadır; dar barda biçimin düğmesi de oraya düşer ve satırlarını menünün yerinde açar.
A choice's menu: the document's format, the one chosen marked. The menu's own rows, sharing and closing the document, are behind the "…" button at every width; in a narrow bar the format's button falls there too, and opens its rows in the menu's place.

> Biçimin düğmesi yalnızca seçili biçimi yazar, "JSON"; TalkBack onu `contentDescription` ile "Belgenin biçimi" diye okur. "Doğrula" da öyle: barda da "…" menüsünde de "Belgeyi doğrula".
The format's button writes the chosen format alone, "JSON"; TalkBack reads it as "The document's format", by its `contentDescription`. So does "Validate": "Validate the document", in the bar and in the "…" menu alike.

> Gösterilen görünümün düğmesi
The button of the view shown

> Belgenin görünümleri: her biri bir düğme, gösterilen `selected`. Seçili düğme varyantı ne olursa olsun Soft'un açık dolgusuyla çizilir ve TalkBack'e bir sekme gibi seçili olduğu söylenir; dar barda "…" menüsünde işaretli bir satırdır. Seçili olmayan bir düğme ötekiler gibi okunur.
A document's views: each a button, the one shown `selected`. The selected button is drawn in Soft's pale fill whatever its variant, and TalkBack is told it is selected, as a tab is; in a narrow bar it is a checked row of the "…" menu. A button that is not selected is read as the others are.

> Kendi stili ve rengi
Its own style and colour

> Kendi stiliyle: küçük düğmeler, aralarında daha az yer, daha kısa ve uygulamanın renginde bir çizgi.
In its own style: small buttons, less room between them, and a shorter line in the app's colour.

> Bir ekranın ya da bir bölümünün yapabildikleri bir satırda: sözcüklü düğmeler, simge düğmeleri, menü açan düğmeler ve gruplarının arasında çizgiler. Sığmayan, sonundaki "…" düğmesinin menüsüne düşer.
What a screen or a part of it can do, in a row: buttons with words, icon buttons, buttons that open a menu, and lines between their groups. What does not fit falls into the menu of the "…" button at its end.

> **Öğeler.** `ToolbarItem.Button` sözcüklü bir düğmedir, önünde bir simgesi ve bir `ButtonVariant`'ı olabilir; `ToolbarItem.IconButton` yalnızca simgedir; `ToolbarItem.Menu` bir seçimin menüsünü açar; `ToolbarItem.Divider` iki grubun arasındaki çizgidir.
**Items.** `ToolbarItem.Button` is a button with words, which may have an icon before them and a `ButtonVariant`; `ToolbarItem.IconButton` is an icon alone; `ToolbarItem.Menu` opens a choice's menu; `ToolbarItem.Divider` is the line between two groups.

> **Sığmayan.** Öğeler en düşük `priority`'den başlayarak, eşitlerden sondaki önce, birer birer yer açar: simgesi olan sözcüklü düğme simgesine iner, sözcükleri ipucu ve TalkBack'teki adı olur; yine sığmazsa menüye düşer, bir sonraki ancak ondan sonra bir şey bırakır. Önceliği yüksek düğme, düşük olanın bırakacak yeri oldukça sözcüklerini korur.
**What does not fit.** The items make room one at a time, the lowest `priority` first and of two alike the later one: a button with words and an icon is drawn as its icon, its words becoming the tooltip and its name in TalkBack; where it still does not fit it falls into the menu, and only then does the next one give up anything. A button of a higher priority keeps its words while one of a lower priority has room to give.

> **Menü.** "…" menüsünde düşenler verildikleri sırayla, altlarında `menuItems`, menünün her zaman tuttuğu satırlar. Bir `ToolbarItem.Menu` orada tek satırdır; satırlarını menünün yerinde, geri dönen bir satırın altında açar. Düşen olmazsa ve menünün kendi satırı yoksa "…" düğmesi de yoktur.
**Menu.** In the "…" menu what fell stands in the order given, and under it `menuItems`, the rows the menu always holds. A `ToolbarItem.Menu` is one row there; it opens its rows in the menu's place, under a row that goes back. Where nothing fell and the menu has no rows of its own, there is no "…" button either.

> **Başı ve sonu.** `start` barın başında, `end` sonunda, "…" düğmesi en sonda. Bir çizgi yalnızca iki yanında bir şey varken çizilir.
**Start and end.** `start` stands at the bar's start, `end` at its end, the "…" button last. A line is drawn only where something stands on either side of it.

> **Klavye.** Takılı bir klavyede bar tek bir Tab durağıdır: oklar düğmeler arasında gezer, Home ve End uçlara gider; sağdan sola düzende oklar tersine.
**Keyboard.** On a keyboard plugged in the bar is one stop of Tab: the arrows walk between the buttons, Home and End go to the ends; in a right-to-left layout the arrows go the other way.

> **TalkBack.** Bar, `contentDescription` adıyla tek bir gruptur.
**TalkBack.** The bar is one group, by the name `contentDescription` gives it.

> **Otomasyon.** `tagKey` ile bar `Toolbar_<tagKey>`, öğeleri barda da menüde de `Action_<key>`, "…" düğmesi `More_actions` olur.
**Automation.** With `tagKey` the bar is `Toolbar_<tagKey>`, its items `Action_<key>` in the bar and in the menu alike, and the "…" button `More_actions`.

> **Stil ve renk.** `ToolbarStyle` öğeler arasını ve çizginin boyunu, `ToolbarColors` çizginin rengini verir; `buttonSize` düğmelerin boyudur.
**Style and colour.** `ToolbarStyle` gives the room between items and the line's height, `ToolbarColors` the line's colour; `buttonSize` is the buttons' size.
