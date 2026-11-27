# samples/SpinnerSamples.kt

> Tek başına
On its own

> En yalın hâli: hiçbir parametre verilmedi. Spinner stilin boyutundadır (18dp) ve TalkBack'e "Yükleniyor" diye duyurulur.
At its plainest: no parameter is given. The spinner is the style's size (18dp), and is announced to TalkBack as "Loading".

> Renk de verilmedi. Örnek temanın zemini üstünde duruyor ve zemin içerik rengi vermiyor: spinner kendi varsayılanında, markanın renginde döner.
No colour is given either. The example stands on the theme's ground, and the ground gives no content colour: the spinner spins in its own default, the brand's colour.

> "Kaydediliyor"
"Saving"

> "Siparişler yükleniyor"
"Loading orders"

> "Üç sipariş yolda."
"Three orders are on their way."

> "Yüklemeyi bitir"
"Finish loading"

> "Yeniden yükle"
"Reload"

> "Değişiklikler kaydediliyor"
"Saving changes"

> Boyutlar
Sizes

> `size` spinner'ın kenarıdır: burada 16, 24, 32 ve 48 dp. Yayın kalınlığı boyutla birlikte büyür, bu yüzden hepsi aynı ağırlıkta okunur.
`size` is the spinner's side: here 16, 24, 32 and 48 dp. The arc's thickness grows with the size, so they all read at the same weight.

> İkincisinin boyutu bir sayı değil, temanın aralık ölçeğinden bir adım: `PantrixTheme.spacing.xl`, 24dp. Ölçekten alınan boyut uygulamanın yoğunluğuyla birlikte ölçeklenir, sayıyla verilen ölçeklenmez.
The second one's size is not a number but a step of the theme's spacing scale: `PantrixTheme.spacing.xl`, 24dp. A size taken from the scale scales with the app's density; one given as a number does not.

> Renkler
Colours

> `color` yayı verilen renkte çizer. Sırayla: temanın `success` ve `danger` rolleri, ikincil yazı rengi ve temanın hiçbir rolünde olmayan, uygulamanın kendi moru.
`color` draws the arc in the colour it is given. In order: the theme's `success` and `danger` roles, the secondary text colour, and the app's own purple, which no role of the theme has.

> Bir dolgunun üstünde
On a fill

> Renk verilmeyen spinner bulunduğu yerin içerik rengini alır. İlk yüzey temanın `primary` renginde: spinner rolün `onColor`'ıyla döner. İkincisi `success` rolünün `container`'ında: spinner `onContainer`'dadır. Hiçbirine `color` verilmedi.
A spinner that is given no colour takes the content colour of where it sits. The first surface is in the theme's `primary` colour: the spinner spins in the role's `onColor`. The second is in the `success` role's `container`: the spinner is in `onContainer`. Neither is given a `color`.

> Düğmenin spinner'ı düğmenin kendisinindir: `loading = true` onu öndeki ikonun yerine, düğmenin içerik renginde koyar.
The button's spinner is the button's own: `loading = true` puts it in place of the leading icon, in the button's content colour.

> Bir sayfa yüklenirken
While a page loads

> İçerik gelene kadar onun yerinde, ortada duran büyük bir spinner: `size = PantrixTheme.spacing.xxl`, 32dp.
A large spinner in the centre, standing in for the content until it arrives: `size = PantrixTheme.spacing.xxl`, 32dp.

> `contentDescription` neyin yüklendiğini söyler: TalkBack "Yükleniyor" yerine "Siparişler yükleniyor" der. `tagKey` de verildi: otomasyon spinner'ı `Spinner_orders_loading` etiketiyle bulur. Düğmeye bas: içerik gelir, spinner kalkar.
`contentDescription` says what is loading: TalkBack says "Loading orders" in place of "Loading". `tagKey` is given too: automation finds the spinner by the tag `Spinner_orders_loading`. Press the button: the content arrives and the spinner goes.

> Yüklendiğini söyleyen bir yazının yanında
Beside a text that says it is loading

> `contentDescription = null` verilen spinner ekran okuyucuya bir şey söylemez. Yanındaki yazı işin sürdüğünü zaten söylüyor: spinner'ın ayrıca söylemesi gerekmez.
A spinner that is given `contentDescription = null` says nothing to a screen reader. The text beside it already says the work is in progress: the spinner need not say it as well.

> Stille varsayılan boyut
Default size from the style

> `SpinnerStyle` boyut verilmeyen spinner'ın boyutunu taşır. `ProvidePantrixStyles` onu ağacın bir bölümü için değiştirir; aynı değişiklik `PantrixTheme`'in `styles` parametresiyle uygulamanın tamamına verilir.
`SpinnerStyle` holds the size of a spinner that is given none. `ProvidePantrixStyles` changes it for a part of the tree; the same change is given to the whole app through `PantrixTheme`'s `styles` parameter.

> İlk spinner boyutunu stilden alır: burada 28dp. İkincisine `size` verildi: parametre stilin üstündedir.
The first spinner takes its size from the style: 28dp here. The second is given `size`: the parameter takes precedence over the style.

> Bir işin sürdüğünü söyleyen, dönen bir yay: bir sayfa yüklenirken, bir kayıt sürerken. İşin ne kadarının bittiğini söylemez, bir ilerleme değeri almaz; yalnızca beklenmesi gerektiğini söyler.
A spinning arc that says something is in progress: while a page loads, while a save is under way. It does not say how much of the work is done and takes no progress value; it only says to wait.

> **Boyut.** `size` spinner'ın bir kenarıdır; spinner karedir. Verilmezse stilin boyutudur: 18dp.
**Size.** `size` is one side of the spinner; the spinner is square. If it is not given, it is the style's size: 18dp.

> **Kalınlık boyutla büyür.** Yayın kalınlığı boyutun dokuzda biridir: bir düğmenin içindeki 16dp'lik spinner ile boş bir sayfadaki 48dp'lik aynı ağırlıkta okunur.
**Thickness grows with size.** The arc's thickness is a ninth of the size: a 16dp spinner inside a button and a 48dp one on an empty page read at the same weight.

> **Renk.** `color` verilmezse spinner bulunduğu yerin içerik rengindedir, dolu bir düğmenin içinde olduğu gibi. İçerik rengi yoksa temanın `primary` rengindedir: temanın kendi zeminleri içerik rengi vermez; sayfada, bir surface'te ve bir kartta spinner markanın rengiyle döner.
**Colour.** Without `color`, the spinner is in the content colour of where it sits, as in a solid button. Where there is no content colour it is in the theme's `primary` colour: the theme's own grounds give no content colour, so on the page, on a surface and in a card the spinner spins in the brand's colour.

> **Ekran okuyucu.** `contentDescription` araya girmeyen bir canlı bölge olarak duyurulur (`LiveRegionMode.Polite`). Varsayılanı temanın dilindeki "Yükleniyor"dur.
**Screen reader.** `contentDescription` is announced as a polite live region (`LiveRegionMode.Polite`). Its default is "Loading" in the theme's language.

> **Zaten söyleniyorsa.** Yüklendiğini kendisi söyleyen bir şeyin içinde `contentDescription = null` verilir. `PantrixButton`'ın `loading`'i içine koyduğu spinner'a böyle yapar.
**Where it is already said.** Inside something that says by itself that it is loading, `contentDescription = null` is given. `PantrixButton`'s `loading` does this for the spinner it puts inside the button.

> **Hareketi azalt.** Android animasyonları kaldırdığında yay dönmez, yerinde durur.
**Reduced motion.** When Android has removed animations the arc does not spin; it keeps still.

> **Stil.** `SpinnerStyle` boyut verilmeyen spinner'ın boyutunu taşır. Bir marka `spinner.size` değeriyle, bir tema `styles` ile, ağacın bir bölümü `ProvidePantrixStyles` ile değiştirir. Uygulamanın yoğunluğu onu ölçeklemez.
**Style.** `SpinnerStyle` holds the size of a spinner that is given none. A brand changes it with the `spinner.size` value, a theme with `styles`, and a part of the tree with `ProvidePantrixStyles`. The app's density does not scale it.

> **Otomasyon.** `tagKey` test etiketini kurar: `tagKey = "orders_loading"` verilen spinner'ın etiketi `Spinner_orders_loading`'dir.
**Automation.** `tagKey` builds the test tag: a spinner given `tagKey = "orders_loading"` has the tag `Spinner_orders_loading`.
