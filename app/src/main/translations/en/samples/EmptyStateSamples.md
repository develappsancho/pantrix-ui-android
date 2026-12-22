# samples/EmptyStateSamples.kt

> Henüz boş bir liste
A list that is still empty

> Henüz bir şeyi olmayan bir liste: ikon listenin neyi tuttuğunu, başlık neyin olmadığını, açıklama oraya nasıl bir şey geleceğini söyler. Uzun bir açıklama 360dp'de alt satıra geçer ve ortalı kalır.
A list that has nothing yet: the icon says what the list holds, the title what is not there, and the description what will come there. A long description goes on to a second line at 360dp and stays centred.

> "Henüz bir şey açılmadı"
"Nothing opened yet"

> "Bir belge yapıştırın ya da bir dosya açın; burada, son açılan en üstte tutulur."
"Paste a document or open a file; it is kept here, the last one opened first."

> "kırmızı"
"red"

> "Sipariş 4821"
"Order 4821"

> "Sipariş 4822"
"Order 4822"

> "Sipariş 4823"
"Order 4823"

> "Yeniden ara"
"Search again"

> "Eşleşen sipariş yok"
"No orders match"

> "\"$query\" hiçbir siparişte geçmiyor. Başka bir sözcük deneyin ya da süzgeci temizleyin."
"\"$query\" is in no order. Try another word, or clear the filter."

> "Süzgeci temizle"
"Clear the filter"

> "Bu projenin etkin bir SDK anahtarı yok"
"This project has no active SDK key"

> "Analitikler anahtar başına toplanır. Projede bir anahtar oluşturup uygulamaya ekleyin."
"Analytics are collected per key. Create a key in the project and add it to the app."

> "Projeyi aç"
"Open project"

> "Bildirim yok"
"No notifications"

> "Yeni bir şey olduğunda burada görünür."
"Something new shows here when it comes."

> "Mesaj yok"
"No messages"

> Hiçbir şey bulamayan bir arama
A search that found nothing

> Hiçbir şey bulamayan bir arama: eylem okuru bulunacak bir şeye geri götürür. Düğme uygulamanındır; boş hâl onu açıklamanın altına koyar, etiketini ve basışını uygulama verir. Burada süzgeci temizlemek siparişleri geri getirir, "Yeniden ara" boş hâli yeniden gösterir.
A search that found nothing: the action takes the reader back to something to find. The button is the app's: the empty state puts it under the description, and the app gives its tag and hears its press. Here clearing the filter brings the orders back, and "Search again" shows the empty state again.

> Bir sayfanın durumu
A page's state

> Bir sayfanın durumu: proje yokken bir panonun yerinde duran kart. İkon dairede değil, `iconShape` ile temanın `Medium` köşeli bir kutusunda, uyarının yumuşak renginde durur. Başlık kalın, açıklama temanın `footnote`'uyla daha küçük yazılır.
A page's state: the card that stands in a dashboard's place while there is no project. The icon stands not in a circle but, with `iconShape`, on a tile with the theme's `Medium` corners, in the warning's soft colour. The title is set in extra bold, and the description smaller, in the theme's `footnote`.

> Bir kartın içinde, kendi stili ve renkleriyle
Inside a card, with its own style and colours

> Bir kartın içinde, kartın kendi dolgusunda: daha küçük bir daire ve daha az boşluk (`EmptyStateStyle`), dairesi ve ikonu uygulamanın kendi renginde (`EmptyStateColors`). İkinci kartta yalnızca bir başlık var: daire de açıklama da gerekmez.
Inside a card, on the card's own fill: a smaller circle and less room (`EmptyStateStyle`), and the circle and the icon in the app's own colour (`EmptyStateColors`). The second card has a title alone: neither a circle nor a description is needed.

> Bir yerin gösterecek bir şeyi yokken gösterdiği: ilk öğesinden önceki bir liste, hiçbir şey bulamayan bir arama, bir belge bekleyen bir bölme. Yerin ne için olduğunu ve orada ne yapılacağını söyler, yapmanın yolunu da verir.
What a place shows while it has nothing to show: a list before its first item, a search that found nothing, a pane that waits for a document. It says what the place is for and what to do there, and gives the way to do it.

> **Parçaları.** Temanın nötr dolgusunda bir dairede `icon`, title yazısında `title`, altında callout yazısında `description` ve hepsinin altında `action`: uygulamanın kendi düğmesi, uygulamanın etiketlediği ve basışını duyduğu. Yalnızca başlık gerekir.
**Its parts.** An `icon` in a circle of the theme's neutral fill, a `title` in the title's type, a `description` under it in the callout's type, and an `action` under them all: the app's own button, which the app tags and whose press it hears. Only the title is needed.

> **Kutu ve yazı.** `EmptyStateStyle`'ın `iconShape`'i dairenin yerine köşeli bir kutu verir; `titleRole`, `titleWeight`, `descriptionRole` ve `descriptionWeight` başlığın ve açıklamanın yazısını temanın başka bir basamağına ve kalınlığına taşır.
**A tile and a type.** `EmptyStateStyle`'s `iconShape` gives a tile in place of the circle; `titleRole`, `titleWeight`, `descriptionRole` and `descriptionWeight` move the title's and the description's type to another step of the theme's scale and another weight.

> **Yeri.** Verilen genişliği doldurur ve ortasında durur. Başlıkla açıklama geniş bir yerde stilin `maxTextWidth`'inden, 360dp'den, geniş akmaz: bir tabletin bütün genişliği boyunca akan bir satır okunmaz.
**Its place.** It fills the width it is given and stands in the middle of it. In a wide room the title and the description run no wider than the style's `maxTextWidth`, 360dp: a line that runs across the whole width of a tablet is not read.

> **Ekran okuyucu.** Başlıkla açıklama tek parça okunur, eylem onlardan sonra, düğme olarak. İkon okunmaz: ne gösterdiğini başlık söyler.
**Screen reader.** The title and the description are read as one, the action after them, as a button. The icon is not read: the title says what it shows.

> **Ölçüler.** Daire 64dp, ikon 32dp, iç boşluk 24dp (`EmptyStateStyle`).
**Sizes.** The circle is 64dp, the icon 32dp and the room 24dp (`EmptyStateStyle`).

> **Kendi renkleri.** `EmptyStateColors` dairenin, ikonun, başlığın ve açıklamanın rengini verir; verilmeyen temada kalır.
**Its own colours.** `EmptyStateColors` gives the colours of the circle, the icon, the title and the description; what is not given stays the theme's.

> **Otomasyon.** `tagKey` ile boş hâl `EmptyState_<tagKey>` olur; eylemin düğmesi kendi etiketini taşır.
**Automation.** With `tagKey` the empty state is `EmptyState_<tagKey>`; the action's button carries its own tag.
