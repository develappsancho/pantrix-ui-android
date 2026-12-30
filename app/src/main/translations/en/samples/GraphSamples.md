# samples/GraphSamples.kt

> "level_1"
"level_1"

> "level_2"
"level_2"

> "level_3"
"level_3"

> "level_all"
"level_all"

> Bir belgenin yapısı
A document's structure

> Bir siparişin yapısı, her nesne ve dizi bir kart: başında adı ve sayısı, satırlarında tek satırlık değerleri. İçindeki nesne ve dizi kendi kartıdır, ona anahtarıyla ya da sırasıyla bağlıdır. Seçili kartın başı boyanır; düzey düğmeleri `expandedToLevel` ile açar, kartın oku kapatır.
An order's structure, each object and array a card: its name and its count in its head, its values of one line in its rows. An object or an array inside it is a card of its own, linked to it by its key or its index. The chosen card's head is filled; the level buttons open the cards with `expandedToLevel`, and a card's chevron closes it.

> "Uzaklaştır"
"Zoom out"

> "%${(graph.zoom * 100).roundToInt()}"
"${(graph.zoom * 100).roundToInt()}%"

> "Yakınlaştır"
"Zoom in"

> "%100"
"100%"

> "Sığdır"
"Fit"

> "Rastgele bir karta git"
"Go to a card at random"

> "pantrix"
"pantrix"

> "foundation"
"foundation"

> "components"
"components"

> "Kapat"
"Close"

> "Aç ($children)"
"Open ($children)"

> "%${(this * 100).roundToInt()}"
"${(this * 100).roundToInt()}%"

> "order.json"
"order.json"

> "id"
"id"

> "\"ord_8842\""
"\"ord_8842\""

> "status"
"status"

> "\"shipped\""
"\"shipped\""

> "createdAt"
"createdAt"

> "\"2026-10-28T14:32:00Z\""
"\"2026-10-28T14:32:00Z\""

> "total"
"total"

> "currency"
"currency"

> "\"EUR\""
"\"EUR\""

> "paid"
"paid"

> "true"
"true"

> "coupon"
"coupon"

> "null"
"null"

> "name"
"name"

> "\"Elif Yılmaz\""
"\"Elif Yılmaz\""

> "email"
"email"

> "\"elif@example.com\""
"\"elif@example.com\""

> "accent"
"accent"

> "\"#0F766E\""
"\"#0F766E\""

> "items0"
"items0"

> "items[0]"
"items[0]"

> "sku"
"sku"

> "\"TS-001\""
"\"TS-001\""

> "qty"
"qty"

> "price"
"price"

> "items1"
"items1"

> "items[1]"
"items[1]"

> "\"MG-014\""
"\"MG-014\""

> "method"
"method"

> "\"express\""
"\"express\""

> "eta"
"eta"

> "city"
"city"

> "\"İzmir\""
"\"İzmir\""

> "country"
"country"

> "\"TR\""
"\"TR\""

> "Tümü"
"All"

> "Deniz"
"Deniz"

> "Ürün sorumlusu"
"Product lead"

> "Ece"
"Ece"

> "Tasarım"
"Design"

> "Kerem"
"Kerem"

> "Mobil"
"Mobile"

> "Mert"
"Mert"

> "Sunucu"
"Server"

> "Selin"
"Selin"

> "Arayüz"
"Interface"

> "Bora"
"Bora"

> "Araştırma"
"Research"

> "Aslı"
"Aslı"

> "Android"
"Android"

> "Can"
"Can"

> "Wear OS"
"Wear OS"

> "Defne"
"Defne"

> "API"
"API"

> "code"
"code"

> "Kod"
"Code"

> "build"
"build"

> "Derleme"
"Build"

> "unit"
"unit"

> "Birim testleri"
"Unit tests"

> "Arayüz testleri"
"UI tests"

> "sign"
"sign"

> "İmza"
"Signing"

> "release"
"release"

> "Yayın"
"Release"

> "paket"
"package"

> "Eğri"
"Curve"

> "Dik"
"Elbow"

> "Düz"
"Straight"

> "Kart $it"
"Card $it"

> "k${it / 3}"
"k${it / 3}"

> "k${it + 1}"
"k${it + 1}"

> "testing"
"testing"

> "tokens"
"tokens"

> "a11y"
"a11y"

> "elements"
"elements"

> "data"
"data"

> "chart"
"chart"

> Yukarıdan aşağı, kendi düğmeleriyle
From the top down, with buttons of its own

> Bir ekip yukarıdan aşağı, telefonun dar ekranındaki gibi; yakınlaştırma düğmeleri grafiğin köşesinde değil, ekranın kendi araç çubuğunda: `GraphState` yakınlaştırır, uzaklaştırır, %100'e getirir ve sığdırır.
A team from the top down, as on a phone's narrow screen; the zoom buttons stand in the screen's own toolbar, not in the graph's corner: `GraphState` zooms in, zooms out, goes back to 100% and fits.

> Katmanlar ve oklar
Layers and arrows

> Bir sürümün adımları: kimi adıma iki adımdan bağ gelir, bu yüzden grafik katmanlara dizilir ve uçları oklu bağlarla; derlemeden imzaya giden bağ testlerin katmanından geçer. Bağın biçimi seçilir; yakınlaştırma düğmeleri grafiğin üstündeki `PantrixGraphZoom`'dadır. Döngüyü kapatan bir bağın nasıl çizildiği "Tanılama" sayfasındadır.
A release's steps: some steps have links from two steps, so the graph is laid out in layers, its links with heads at their ends; the link from the build to the signing passes through the tests' layer. The links' shape is chosen; the zoom buttons are the `PantrixGraphZoom` over the graph. How a link that closes a circle is drawn is on the "Diagnostics" page.

> Binlerce kart
Thousands of cards

> Bin beş yüz kart: yalnızca görünenler ve kenarlarındakiler oluşturulur, yerleşim ana iş parçacığının dışında hesaplanır. Grafik açılırken sığdırılır; düğme rastgele bir kartı seçer ve görünüme getirir.
Fifteen hundred cards: only those in view and at its edges are composed, and the layout is worked out away from the main thread. The graph is fitted as it opens; the button chooses a card at random and brings it into view.

> Bu grafik kayan bir sayfanın içinde: `panning = GraphPanning.TwoFingers` ile üstüne düşen tek parmak sayfayı kaydırır, grafiği iki parmak taşır. Bağlı bir fare ve klavye onu yine tek başına taşır.
This graph is in a page that scrolls: with `panning = GraphPanning.TwoFingers` one finger that lands on it scrolls the page, and two fingers move the graph. A connected mouse and a keyboard still move it on their own.

> Kendi renkleri ve ölçülen kartlar
Its own colours, and cards that are measured

> Kendi renkleri, düz zemini ve dik açılı bağlarıyla bir grafik; kartlarının boyutu verilmemiştir, her biri içeriği kadar ölçülür. Kart kendi kapatma düğmesini `toggle()` ile kurar: kapalıyken kaç çocuğu olduğunu yazar, klavye üstündeyken kenarına bir işaret koyar.
A graph with colours of its own, a plain ground and links at right angles; its cards are given no size, and each is measured as large as its content. A card makes its own button that closes it with `toggle()`: closed, it writes how many children it has, and while the keys are on it, it puts a mark at its side.

> Düğümler ve aralarındaki bağlar, kartlar olarak: bir belgenin yapısı, bir ekip, bir işin adımları. Kartların yerini grafik kendisi bulur; zemin sürüklenir ve yakınlaştırılır.
Nodes and the links between them, as cards: a document's structure, a team, the steps of a job. The graph finds the cards' places itself; the ground is dragged and zoomed.

> **Yerleşim.** Hiçbir düğüme iki bağ gelmiyorsa grafik bir ağaçtır: her ebeveyn çocuklarının ortasında, her alt ağaç bir öncekine sınırlarının el verdiği kadar yakın. Gelen varsa katmanlara dizilir, bağların en az kesiştiği sırayla. Döngüyü kapatan bağ kesik çizgiyle, geriye çizilir ve tanılama onu bildirir.
**Layout.** Where no node has two links coming to it, the graph is a tree: each parent across from the middle of its children, each subtree as close to the one before it as their outlines allow. Where one has, it is laid out in layers, in the order that crosses the fewest links. A link that closes a circle is drawn backwards, in dashes, and the diagnostics report it.

> **Yön.** `GraphDirection.StartToEnd` baştan sona (Arapçada sağdan sola), `TopToBottom` yukarıdan aşağı.
**Direction.** `GraphDirection.StartToEnd` from the start to the end (right to left in Arabic), `TopToBottom` from the top down.

> **Kart.** Çerçeve grafiğin, içi uygulamanın: `GraphNodeScope` kartın seçili, odakta, açık olup olmadığını söyler. Boyutu verilen kart oluşturulmadan yerleşir ve yalnızca görünürken oluşturulur; verilmeyen bir kez ölçülür.
**Card.** The frame is the graph's, the inside the app's: `GraphNodeScope` says whether the card is chosen, focused or open. A card given a size is laid out without being composed, and composed only while in view; one without is measured once.

> **Seçim ve kapama.** Seçili kart ve açık kartlar uygulamanındır (`selectedKey`, `expanded`). `GraphFoldButton` kartı kapatır ve açar; `expandedToLevel` bir düzeye kadar açar. Kartlar yeni yerlerine kayar; basılan kart ekranda yerinde kalır.
**Choosing and closing.** The chosen card and the open ones are the app's (`selectedKey`, `expanded`). `GraphFoldButton` closes a card and opens it; `expandedToLevel` opens the cards to a level. The cards glide to their new places; the card that was pressed stays where it is on the screen.

> **Gezinme.** Sürükleme ve iki parmak; bir fareyle tekerlek, Ctrl ile tekerlek yakınlaştırır. `GraphState` yakınlaştırır, sığdırır ve bir kartı görünüme getirir; `PantrixGraphZoom` aynı düğmeleri ekranın kendi yerine koyar.
**Moving.** A drag and two fingers; with a mouse, the wheel, and the wheel with Ctrl zooms. `GraphState` zooms, fits and brings a card into view; `PantrixGraphZoom` puts the same buttons where the screen wants them.

> **Klavye ve ekran okuyucu.** Oklar grafiğin yönünde karttan karta gider, Enter seçer, + ve − yakınlaştırır, 0 sığdırır. Ekran okuyucu kartı adı, kardeşleri arasındaki yeri ve düzeyiyle, ağacın sırasıyla okur.
**Keyboard and screen reader.** The arrows go from card to card the way the graph goes, Enter chooses, + and − zoom, 0 fits. A screen reader reads a card by its name, its place among its siblings and its level, in the tree's order.

> **Otomasyon.** `tagKey` ile grafik `Graph_<tagKey>`, kartları `Graph_<tagKey>.Node_<anahtar>` olur.
**Automation.** With `tagKey` the graph is `Graph_<tagKey>`, and its cards `Graph_<tagKey>.Node_<key>`.
