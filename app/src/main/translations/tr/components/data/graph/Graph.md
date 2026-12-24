# components/data/graph/Graph.kt

> Nodes and the links between them, laid out by the graph as a tree or in layers, on a ground that is dragged and zoomed: cards the app draws, chosen, closed and walked with the keys.
Düğümler ve aralarındaki bağlar; grafik onları bir ağaç olarak ya da katmanlara dizer, sürüklenen ve yakınlaştırılan bir zeminde: uygulamanın çizdiği, seçilen, kapatılan ve tuşlarla gezilen kartlar.

> graph, diagram, node graph, tree diagram, org chart, flowchart, mind map, dag, pan and zoom, canvas, links, edges
grafik, diyagram, düğüm grafiği, ağaç diyagramı, organizasyon şeması, akış şeması, zihin haritası, dag, kaydırma ve yakınlaştırma, tuval, bağlar, kenarlar

> Nodes and the links between them, laid out by the graph itself, on a ground that is moved and looked at closer by hand: a document's structure, an organisation, what depends on what.
Düğümler ve aralarındaki bağlar; onları grafik kendisi yerleştirir, elle kaydırılan ve yakınlaştırılan bir zeminde: bir belgenin yapısı, bir örgüt, neyin neye bağlı olduğu.

> **What it draws.** Each node is a card, and what is in the card is `node`'s, drawn for it inside a frame the graph gives it: its fill, its edge, its shadow, the thicker edge of the chosen card and the ring of the one the keys are on. A node that has a `GraphNode.size` is laid out without being composed, and composed only while it is in view, which a graph of thousands of cards needs; one without is measured as large as its content asks, and again as it grows or shrinks. Each link is drawn from the card it comes from to the one it goes to, with its label beside the latter, over the link.
**Ne çizdiği.** Her düğüm bir karttır; kartın içi `node`'undur ve grafiğin verdiği bir çerçevenin içinde çizilir: dolgusu, kenarı, gölgesi, seçili kartın daha kalın kenarı ve tuşların üstünde olduğu kartın halkası. `GraphNode.size`'ı olan bir düğüm kompoze edilmeden yerleşir ve yalnızca görünürken kompoze edilir; binlerce kartlık bir grafik bunu ister. Boyutu olmayan bir düğüm içeriğinin istediği kadar ölçülür, büyüdükçe ya da küçüldükçe yeniden. Her bağ geldiği karttan gittiği karta çizilir; etiketi gittiği kartın yanında, bağın üstündedir.

> **How it is laid out.** Each node stands in a layer after the nodes that link to it, the way `direction` goes: from the start to the end, mirrored in Arabic, or from the top down. Where no node has two links coming to it, the graph is a tree: each parent across from the middle of its children, and each subtree as close to the one before it as their outlines allow. Where one has, the nodes are laid out in layers, in the order across each that crosses the fewest links, a link that passes layers going through them beside their cards. A link that closes a circle is drawn backwards, in dashes, and lays nothing out; the theme's diagnostics report it as `PantrixCheck.GraphCycle`.
**Nasıl yerleştiği.** Her düğüm, kendisine bağlanan düğümlerden sonraki bir katmanda durur, `direction`'ın yönünde: baştan sona, Arapçada aynalanarak, ya da yukarıdan aşağı. Hiçbir düğüme iki bağ gelmiyorsa grafik bir ağaçtır: her ebeveyn çocuklarının ortasının karşısında, her alt ağaç bir öncekine sınırlarının el verdiği kadar yakın. Gelen varsa düğümler katmanlara dizilir, her katmanda bağların en az kesiştiği sırayla; katman atlayan bir bağ o katmanlardan kartlarının yanından geçer. Bir döngüyü kapatan bağ kesik çizgiyle, geriye çizilir ve hiçbir şeyi yerleştirmez; temanın tanılaması onu `PantrixCheck.GraphCycle` olarak bildirir.

> **Choosing and closing.** Which card is chosen is the caller's, as a list's selection is: give `selectedKey` and act on `onSelect`. So are the cards that are open: give `expanded` and act on `onExpandedChange`; a closed card hides what its links lead to, unless another open card shows it. Without them every card is open and none closes. A card's `GraphFoldButton` closes and opens it. While the cards that are open change, they glide to their new places with the theme's motion, and the card the change came from, or else the chosen one, stays where it is on the screen.
**Seçmek ve kapatmak.** Hangi kartın seçili olduğu, bir listenin seçimi gibi çağıranındır: `selectedKey`'i verin ve `onSelect`'e göre davranın. Açık kartlar da öyle: `expanded`'ı verin ve `onExpandedChange`'e göre davranın; kapalı bir kart, bağlarının götürdüğünü gizler, onu başka açık bir kart göstermiyorsa. Bunlar verilmezse her kart açıktır ve hiçbiri kapanmaz. Bir kartın `GraphFoldButton`'ı onu kapatır ve açar. Açık kartlar değişirken kartlar temanın hareketiyle yeni yerlerine kayar; değişikliğin geldiği kart, ya da yoksa seçili kart, ekranda yerinde kalır.

> **Moving and looking closer.** A drag takes the ground along, a mouse's and a finger's; a wheel and a trackpad move it, and the page it stands in once it can go no further that way; Ctrl or Meta with a wheel, a trackpad's pinch and two fingers look closer about where they are. The ground goes no further than its edge, with the style's room around the cards, and along a way where it fits the view it does not move. Its `state` holds how close it is looked at and where it is moved to, and looks closer, further off, at all of it or at one card for a screen's own buttons; the graph's own stand in a corner of it unless `zoomButtons` is false, and its cards are fitted over them. In a page that scrolls, a finger that lands on the graph moves the graph and not the page: with `GraphPanning.TwoFingers` one finger is the page's, and two move the graph.
**Taşımak ve yakından bakmak.** Farenin de parmağın da sürüklemesi zemini taşır; tekerlek ve dokunmatik yüzey onu, o yönde gidecek yeri kalmayınca da içinde durduğu sayfayı kaydırır; Ctrl ya da Meta ile tekerlek, dokunmatik yüzeyde iki parmağı açmak ve ekranda iki parmak bulundukları yere yakından bakar. Zemin, kartların çevresinde stilin bıraktığı yerle, kenarından öteye gitmez; görünüme sığdığı yönde de yerinden oynamaz. Ne kadar yakından bakıldığını ve nereye taşındığını `state`'i tutar; bir ekranın kendi düğmeleri için yaklaşır, uzaklaşır, hepsini ya da tek bir kartı gösterir. Grafiğin kendi düğmeleri, `zoomButtons` false olmadıkça bir köşesinde durur ve kartları onların üstüne sığdırılır. Kayan bir sayfada grafiğin üstüne düşen parmak sayfayı değil grafiği taşır: `GraphPanning.TwoFingers` ile tek parmak sayfanındır, grafiği iki parmak taşır.

> **With the keyboard** the graph is one stop for Tab. The keys are on the card they were on last, or else the chosen one or the first. The arrow that points the way the graph goes goes on to a card's first child, opening a closed card first; the one that points back goes to its parent, closing an open card first; the two across go to the cards beside it in its layer. Home and End go to the first and the last card a reader reaches; Enter and Space choose the card; plus and minus look closer and further off, and nought fits the graph to its view. A card the keys go to is brought into view.
**Klavyeyle** grafik Tab için tek bir duraktır. Tuşlar en son üstünde oldukları kartta, yoksa seçili kartta ya da ilk kartta olur. Grafiğin yönünü gösteren ok bir kartın ilk çocuğuna gider, kapalı bir kartı önce açar; geriyi gösteren ok ebeveynine gider, açık bir kartı önce kapatır; çapraz iki ok katmanındaki yanındaki kartlara gider. Home ve End okuyucunun vardığı ilk ve son karta gider; Enter ve Boşluk kartı seçer; artı ve eksi yakınlaştırır ve uzaklaştırır, sıfır grafiği görünümüne sığdırır. Tuşların gittiği kart görünüme getirilir.

> **To a screen reader** each card is its node's label, whether it is chosen, its place among its siblings and its level, in the order a reader goes through the graph: depth first from its first root. It is offered to be chosen, and to be opened or closed, which TalkBack reads as whether it is open. A reader that comes to the last card in view is brought the next ones, as a list scrolls on.
**Ekran okuyucu için** her kart düğümünün etiketi, seçili olup olmadığı, kardeşleri arasındaki yeri ve düzeyidir; okuyucunun grafiği dolaştığı sırayla: ilk kökünden derinlemesine. Ona seçilmek, açılmak ya da kapanmak sunulur; TalkBack açık olup olmadığını bundan okur. Görünürdeki son karta varan okuyucuya, bir listenin kayması gibi, sonraki kartlar getirilir.

> the graph's nodes. No two have one key.
grafiğin düğümleri. İkisinin anahtarı aynı olmaz.

> the links between them, by the nodes' keys. A link to a key no node has is refused.
aralarındaki bağlar, düğümlerin anahtarlarıyla. Hiçbir düğümün sahip olmadığı bir anahtara giden bağ reddedilir.

> the graph's modifier. The graph fills the room it is given, which it needs: in a room without a bound it is as large as its cards at the zoom it starts at.
grafiğin modifier'ı. Grafik kendisine verilen alanı doldurur ve buna ihtiyacı vardır: sınırı olmayan bir alanda, başladığı yakınlıkta kartları kadar büyüktür.

> where the graph is moved to and how close it is looked at.
grafiğin nereye kaydırıldığı ve ne kadar yakından bakıldığı.

> which way the graph goes from a node to its children.
grafiğin bir düğümden çocuklarına hangi yöne gittiği.

> the key of the chosen card, or null for none.
seçili kartın anahtarı, ya da hiçbiri için null.

> called with the key of the card a press or a key chose. Null: no card is chosen by the graph.
bir basışın ya da bir tuşun seçtiği kartın anahtarıyla çağrılır. Null: grafik hiçbir kartı seçmez.

> the keys of the open cards, or null for a graph that does not close: every card open.
açık kartların anahtarları, ya da kapanmayan bir grafik için null: her kart açık.

> called with the keys that are to be open after a card was opened or closed. The graph changes nothing by itself.
bir kart açıldıktan ya da kapandıktan sonra açık olacak anahtarlarla çağrılır. Grafik kendiliğinden hiçbir şeyi değiştirmez.

> what the ground shows behind the cards.
zeminin kartların arkasında ne gösterdiği.

> whether the graph's own zoom buttons stand in its lower corner at the end, a `PantrixGraphZoom`.
grafiğin kendi yakınlaştırma düğmelerinin, bir `PantrixGraphZoom`, sondaki alt köşesinde durup durmadığı.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: çevreleyen her stilin üstünde ve yoğunluğun altında. Yalnızca belirlediği alanlar değişir.

> this graph's own colours, where they are not the theme's: the ones set here, with the theme's for the rest.
bu grafiğin, temanınkiler olmadığı yerlerdeki kendi renkleri: burada belirlenenler, gerisi için temanınkiler.

> what moves the graph by touch: one finger, or, in a page that scrolls, two, so that one finger on the graph scrolls the page.
grafiği dokunmayla neyin taşıdığı: tek parmak, ya da kayan bir sayfada iki parmak; o zaman grafiğin üstündeki tek parmak sayfayı kaydırır.

> the graph's automation key: the graph is `Graph_<tagKey>` and a card in it `Graph_<tagKey>.Node_<key>`, by its node's own tag key where it has one. What a press or a key does is reported as a `Graph` event: `select`, `expand` and `collapse` with the node's key, and `zoom` with where the keys took it, `in`, `out` or `fit`.
grafiğin otomasyon anahtarı: grafik `Graph_<tagKey>`, içindeki bir kart `Graph_<tagKey>.Node_<key>` olur; düğümün kendi etiket anahtarı varsa onunla. Bir basışın ya da tuşun yaptığı bir `Graph` olayı olarak bildirilir: düğümün anahtarıyla `select`, `expand` ve `collapse`, tuşların götürdüğü yerle `zoom`: `in`, `out` ya da `fit`.

> what a card shows for its node, inside the frame the graph gives it.
bir kartın düğümü için, grafiğin verdiği çerçevenin içinde ne gösterdiği.
