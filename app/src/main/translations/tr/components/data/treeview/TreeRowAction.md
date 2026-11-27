# components/data/treeview/TreeRowAction.kt

> What a row of a `PantrixTreeView` or a `PantrixLazyTreeView` does besides being chosen, for the node it is given: open the link a value holds, show a file in its folder. The tree draws it as an icon button at the row's end, after what stands there.
Bir `PantrixTreeView`'ün ya da `PantrixLazyTreeView`'ün bir satırının, verildiği düğüm için seçilmekten başka yaptığı iş: bir değerin taşıdığı bağlantıyı açmak, bir dosyayı klasöründe göstermek. Ağaç onu satırın sonunda, orada durandan sonra bir simge düğmesi olarak çizer.

> **A press.** A finger or a pointer on the button runs `onClick` and does not choose the row.
**Basış.** Düğmeye bir parmak ya da işaretçi `onClick`'i çalıştırır ve satırı seçmez.

> **A keyboard.** Shift+Enter on the row that has the focus runs it: the tree stays one stop for Tab, and the arrows walk its rows as before.
**Klavye.** Odaktaki satırda Shift+Enter onu çalıştırır: ağaç Tab için tek durak kalır, oklar satırlarda eskisi gibi gezer.

> **A screen reader.** The row offers it as one of its actions, under `label`; the button is not read apart from the row.
**Ekran okuyucu.** Satır onu kendi eylemlerinden biri olarak, `label` adıyla sunar; düğme satırdan ayrı okunmaz.

> What the button draws.
Düğmenin çizdiği.

> What the action is called: the button's name, and the action a screen reader offers on the row.
Eylemin adı: düğmenin adı ve ekran okuyucunun satırda sunduğu eylem.

> What the action does.
Eylemin yaptığı.
