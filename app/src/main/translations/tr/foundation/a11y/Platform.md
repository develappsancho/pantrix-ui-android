# foundation/a11y/Platform.kt

> The conventions of a screen that are accessibility decisions rather than visual ones.
Bir ekranın görsel değil, erişilebilirlik kararı olan kuralları.

> The smallest touch target a control has: the room it takes in the layout and the room a touch reaches it in, both. Android's guideline gives 48dp. `Modifier.minTouchTarget` gives a control this room.
Bir kontrolün en küçük dokunma hedefi: yerleşimde kapladığı yer de, bir dokunuşun ona ulaştığı yer de, ikisi birden. Android'in kılavuzu 48dp verir. `Modifier.minTouchTarget` bir kontrole bu yeri verir.

> Whether the focus ring appears only during keyboard navigation. True by default: a ring that follows a touch is noise, and the people who need it are navigating by keyboard. Kept as a flag because it is a product decision, not a law.
Odak halkasının yalnızca klavyeyle gezinirken görünüp görünmediği. Varsayılan true'dur: bir dokunuşu izleyen bir halka gürültüdür, ona ihtiyacı olanlar da klavyeyle gezinir. Bir yasa değil, bir ürün kararı olduğu için bayrak olarak tutulur.

> Ring thickness. A token rather than a constant because high contrast thickens it.
Halkanın kalınlığı. Sabit değil token'dır, çünkü yüksek kontrast onu kalınlaştırır.

> How far a focus ring reaches past its element: a gap as wide as the ring, and the ring. It is the room what scrolls keeps at its ends for the ring of what stands there, and what a lazy list adds to its content padding and tells its items with `Modifier.scrollPadding`.
Bir odak halkasının öğesinden ne kadar taştığı: halka kadar bir boşluk ve halkanın kendisi. Kayan bir içeriğin, sonlarında duran öğenin halkası için bıraktığı yer budur; lazy bir liste de onu içerik boşluğuna katar ve öğelerine `Modifier.scrollPadding` ile söyler.

> the interface density the theme is given.
temaya verilen arayüz yoğunluğu.

> Density applied to the touch target: Spacious enlarges it, Compact never shrinks it.
Dokunma hedefine uygulanan yoğunluk: Spacious onu büyütür, Compact hiçbir zaman küçültmez.

> The guideline's value is a floor, not a starting point. Compact exists to tighten spacing for pointer users; it must not make the region a finger — or a hand with a tremor — has to hit smaller than the guideline's minimum.
Kılavuzun değeri bir başlangıç noktası değil, bir tabandır. Compact, fare kullananlar için boşlukları sıkıştırmak üzere vardır; bir parmağın, ya da titreyen bir elin, basmak zorunda olduğu bölgeyi kılavuzun en küçük değerinin altına indirmemelidir.

> The conventions of a screen: Android's touch target of 48dp, and a focus ring of 2dp, thickened to 3dp in `highContrast`.
Bir ekranın kuralları: Android'in 48dp'lik dokunma hedefi ve `highContrast`'ta 3dp'ye kalınlaşan 2dp'lik bir odak halkası.

> This device's conventions, with the focus ring thickened while the system is in high contrast, and followed as that changes.
Bu cihazın kuralları: sistem yüksek karşıtlıktayken kalınlaşan odak halkasıyla; bu değiştikçe izlenir.
