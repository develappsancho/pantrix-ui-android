# components/data/lazytreeview/TreeViewState.kt

> What a `PantrixLazyTreeView` holds from one composition to the next, for a screen that reads it or moves it: where its rows are scrolled to, and the way to bring a row into view.
Bir `PantrixLazyTreeView`'ün bir kompozisyondan ötekine tuttuğu, onu okuyan ya da kaydıran bir ekran için: satırlarının nereye kaydığı ve bir satırı görünüme getirmenin yolu.

> One state is one tree's: two trees given the same one would scroll each other.
Bir durum bir ağacındır: aynısı verilen iki ağaç birbirini kaydırırdı.

> The state of the list the rows scroll in: how far they are scrolled, and which are in view.
Satırların içinde kaydığı listenin durumu: ne kadar kaydıkları ve hangilerinin görünürde olduğu.

> Brings the row of `key` into view at once, by the shorter way and no further than it has to go: a row above comes to the top, one below to the foot. Nothing happens for a row in view already, and for a node that is not shown: one in a closed branch, or one a filter leaves out.
`key`'in satırını hemen, en kısa yoldan ve gerektiğinden fazla gitmeden görünüme getirir: yukarıdaki bir satır üste, aşağıdaki alta gelir. Zaten görünürdeki bir satır için ve gösterilmeyen bir düğüm için hiçbir şey olmaz: kapalı bir daldaki ya da bir süzmenin dışarıda bıraktığı.

> A row whose branches were opened in the same moment is shown once the tree has been composed with them: a screen brings it into view from an effect of that change, as `LaunchedEffect(key) { state.scrollToKey(key) }`. Which rows are in view is known once the tree has been laid out: a key asked for before that, from the effect of the screen that first shows the tree, waits for the tree to be composed and laid out, and a row in view then stays where it is.
Dalları aynı anda açılan bir satır, ağaç onlarla kompoze edildikten sonra gösterilir: ekran onu o değişikliğin bir efektinden görünüme getirir, `LaunchedEffect(key) { state.scrollToKey(key) }` gibi. Hangi satırların görünürde olduğu ağaç yerleştikten sonra bilinir: ondan önce, ağacı ilk kez gösteren ekranın efektinden istenen bir anahtar ağacın kompoze edilip yerleşmesini bekler, ve o zaman görünürde olan bir satır yerinde kalır.

> A `TreeViewState` that is kept over what a saved state is kept over, as its list's is: a turn of the screen, a visit to another screen and back.
Kaydedilen bir durumun korunduğu her şeyde, listesininki gibi korunan bir `TreeViewState`: ekranın dönmesi, başka bir ekrana gidip dönmek.

> the state of the list the rows scroll in, for a screen that holds that one itself.
satırların içinde kaydığı listenin durumu, onu kendisi tutan bir ekran için.
