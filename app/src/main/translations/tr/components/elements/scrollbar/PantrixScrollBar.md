# components/elements/scrollbar/PantrixScrollBar.kt

> Scrolls this content up and down by `state`, as `Modifier.verticalScroll` does, with Pantrix's scroll bar along its side: a page of text, a form, a settings screen that is taller than its window.
Bu içeriği `state` ile, `Modifier.verticalScroll` gibi aşağı yukarı kaydırır ve yanına Pantrix'in kaydırma çubuğunu koyar: penceresinden uzun bir metin sayfası, bir form, bir ayarlar ekranı.

> The bar is the one Pantrix's own views of documents draw. Its thumb is as long as the share of the content on the screen, and stands where that share is. It shows while the content moves and fades after, since a finger scrolls the content itself; a mouse over it shows it darker, and can drag it. It stands at the end of the content, at the left where the layout is read from the right, and is drawn over the content rather than beside it: the content keeps its width.
Çubuk, Pantrix'in kendi belge görünümlerinin çizdiği çubuktur. Tutamağı içeriğin ekrandaki payı kadar uzundur ve o payın olduğu yerde durur. İçerik kayarken görünür ve sonra solar, çünkü parmak içeriğin kendisini kaydırır; üstündeki bir fare onu koyulaştırır ve sürükleyebilir. İçeriğin sonunda, sağdan sola okunan düzende solda durur ve içeriğin yanına değil üstüne çizilir: içerik genişliğini korur.

> The scroll and the bar come together, so that the bar stands over the window the content scrolls in, not on the content that scrolls under it:
Kaydırma ve çubuk birlikte gelir; böylece çubuk, altında kayan içeriğin üstünde değil, içeriğin içinde kaydığı pencerenin üstünde durur:

> A lazy list scrolls by itself, and takes its bar with `pantrixScrollBar`.
Tembel bir liste kendisi kayar ve çubuğunu `pantrixScrollBar` ile alır.

> how far the content is scrolled, as `rememberScrollState()` gives it.
İçeriğin ne kadar kaydırıldığı, `rememberScrollState()`'in verdiği gibi.

> whether a drag and the bar scroll the content: the bar is drawn either way, while the content moves.
sürüklemenin ve çubuğun içeriği kaydırıp kaydırmadığı: çubuk, içerik kayarken her iki durumda da çizilir.

> what the thumb is drawn in, at a share of its strength: the theme's `textSecondary` where it is not given. On a fill, the colour written on it.
Tutamağın gücünün bir payıyla çizildiği renk: verilmezse temanın `textSecondary`'si. Bir dolgunun üstünde, onun üstüne yazılan renk.

> Pantrix's scroll bar along the side of a lazy list, which scrolls by its own `state`: the one `pantrixVerticalScroll` draws, on the list's own modifier.
Kendi `state`'iyle kayan tembel bir listenin yanındaki Pantrix kaydırma çubuğu: `pantrixVerticalScroll`'un çizdiği çubuk, listenin kendi değiştiricisinde.

> A lazy list knows the rows on the screen and how many there are, not how tall the others are: the thumb takes them to be as tall as the ones it sees, which the rows of a list mostly are. Where they are not, the thumb's length changes a little as they come by.
Tembel bir liste ekrandaki satırları ve kaç satır olduğunu bilir, ötekilerin ne kadar yüksek olduğunu bilmez: tutamak onları gördükleri kadar yüksek sayar; bir listenin satırları çoğunlukla öyledir. Öyle olmadıklarında tutamağın uzunluğu satırlar geçtikçe biraz değişir.

> the list's state, the one the list is given.
Listenin durumu, listeye verilen.

> what the thumb is drawn in, at a share of its strength: the theme's `textSecondary` where it is not given.
Tutamağın gücünün bir payıyla çizildiği renk: verilmezse temanın `textSecondary`'si.
