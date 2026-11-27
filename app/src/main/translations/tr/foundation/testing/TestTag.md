# foundation/testing/TestTag.kt

> Names a screen or section so tags inside it are qualified: `TestScope("LoginScreen") { ... }`.
Bir ekranı ya da bölümü adlandırır, içindeki etiketler bu adla nitelenir: `TestScope("LoginScreen") { ... }`.

> Nesting concatenates, which is what makes a tag readable in a test failure without the reader having to know where in the tree the component sat.
İç içe bölümler birleşir: bir test düştüğünde etiket, okuyanın bileşenin ağaçta nerede durduğunu bilmesine gerek kalmadan okunur.

> the screen's or the section's name, put before the tags inside it: `LoginScreen.Button_save`.
ekranın ya da bölümün adı; içindeki etiketlerin önüne konur: `LoginScreen.Button_save`.

> the screen or the section, whose components' tags `name` qualifies.
bileşenlerinin etiketlerini `name`'in nitelediği ekran ya da bölüm.

> The enclosing `TestScope` chain, e.g. `Checkout.PaymentForm`.
Dıştaki `TestScope` zinciri, örneğin `Checkout.PaymentForm`.

> Whether components put their automation tags in the semantics tree, where tests and UI automation find them, and what they build a tag from.
Bileşenlerin otomasyon etiketlerini, testlerin ve UI otomasyonunun onları bulduğu semantik ağaca koyup koymadığı ve bir etiketi neyden kurdukları.

> The key — `tagKey`, or the field id in form-bound overloads — then the call-site key.
Anahtar: `tagKey`, ya da forma bağlı biçimlerde alanın kimliği; yoksa çağrının yerinin anahtarı.

> Pantrix puts no tag in the semantics tree. A component still knows its tag, and its analytics events carry it: a release build that keeps its tags out of the tree still tells its events apart. A `Modifier.testTag` the app sets itself is unaffected, which is how a release build keeps the few tags an external tool depends on.
Pantrix semantik ağaca hiçbir etiket koymaz. Bileşen etiketini yine bilir ve analitik olayları onu taşır: etiketlerini ağacın dışında tutan bir yayın sürümü olaylarını yine birbirinden ayırır. Uygulamanın kendisinin koyduğu bir `Modifier.testTag` etkilenmez: bir yayın sürümü, bir dış aracın dayandığı birkaç etiketi böyle korur.

> Whether the components here put their automation tags in the semantics tree: `PantrixTheme(testTagPolicy = …)`. Its readers follow it: a tag's node takes its tag out of the tree, or puts it back, when the policy around it changes.
Buradaki bileşenlerin otomasyon etiketlerini semantik ağaca koyup koymadığı: `PantrixTheme(testTagPolicy = …)`. Okuyanlar onu izler: çevresindeki politika değişince bir etiketin düğümü etiketini ağaçtan çıkarır ya da geri koyar.

> Produces a component's automation tag: `Scope.Component_key`.
Bir bileşenin otomasyon etiketini üretir: `Scope.Component_key`.

> The key is `tagKey` — form-bound overloads pass their field's id — and without one, the call-site key: `Scope.Component#1k3z9`. **Visible text is never a source**: a tag derived from translated text changes when the app runs in another language, which silently breaks every automation suite the moment a second locale ships.
Anahtar `tagKey`'dir (forma bağlı biçimler alanlarının kimliğini verir); verilmezse çağrının yerinin anahtarı: `Scope.Component#1k3z9`. **Görünen yazı hiçbir zaman kaynak değildir**: çevrilen yazıdan türetilen bir etiket uygulama başka bir dilde çalışınca değişir ve ikinci bir dil yayınlandığı an her otomasyon takımını sessizce bozar.

> There is deliberately no parameter for a finished tag. A caller that must match an id an external suite already uses sets it with Compose's own `Modifier.testTag` in the component's `modifier`, which replaces this tag in the semantics tree.
Hazır bir etiket için bilerek bir parametre yoktur. Bir dış takımın zaten kullandığı bir kimliğe uyması gereken çağıran onu bileşenin `modifier`'ında Compose'un kendi `Modifier.testTag`'iyle verir; o, semantik ağaçta bu etiketin yerine geçer.

> The tag is built whatever the `TestTagPolicy`: the component's analytics events carry it either way, and `pantrixTestTag` puts it in the semantics tree only while the policy is `TestTagPolicy.Stable`.
Etiket, `TestTagPolicy` ne olursa olsun kurulur: bileşenin analitik olayları onu iki durumda da taşır; `pantrixTestTag` onu semantik ağaca yalnızca politika `TestTagPolicy.Stable`'ken koyar.

> component name, e.g. `Button`
bileşenin adı, örneğin `Button`

> a locale-independent developer key, e.g. `save`: written in small letters and digits, of which the tag carries the first `MAX_TAG_KEY_LENGTH`. The key of a control built on this one is made with `derivedTagKey`.
dilden bağımsız bir geliştirici anahtarı, örneğin `save`: küçük harflerle ve rakamlarla yazılır, etiket ilk `MAX_TAG_KEY_LENGTH` karakterini taşır. Bunun üstüne kurulan bir kontrolün anahtarı `derivedTagKey` ile yapılır.

> Sets `tag` as the test tag while the `TestTagPolicy` where it stands is `TestTagPolicy.Stable`, and nothing while it is `TestTagPolicy.Off` or for null: no node at all is added to the semantics tree then.
`tag`'i, durduğu yerdeki `TestTagPolicy` `TestTagPolicy.Stable`'ken test etiketi olarak koyar; `TestTagPolicy.Off`'ken ya da null için hiçbir şey koymaz: semantik ağaca o zaman hiç düğüm eklenmez.

> While the theme's diagnostics are on, a tag that two nodes of the window carry for a second and a half is reported as `PantrixCheck.DuplicateTestTag`: a test that looks for it would find them both. A page transition, which shows the page that goes and the one that comes with the same tags, is over before then.
Temanın tanılaması açıkken, pencerenin iki düğümünün bir buçuk saniye boyunca taşıdığı bir etiket `PantrixCheck.DuplicateTestTag` olarak bildirilir: onu arayan bir test ikisini de bulur. Giden sayfayla gelen sayfayı aynı etiketlerle gösteren bir sayfa geçişi o zamana kadar biter.

> The key of a control that another control is built on: the select of a page size, the menu of a breadcrumb. It is the outer control's own `tagKey` and, after it, `part`, the name of the inner one: `orders` and `page_size` are `orders_page_size`, and the select is tagged `Select_orders_page_size`.
Başka bir kontrolün üstüne kurulan bir kontrolün anahtarı: bir sayfa boyunun select'i, bir breadcrumb'ın menüsü. Dıştaki kontrolün kendi `tagKey`'i ve ardından içtekinin adı `part`'tır: `orders` ve `page_size`, `orders_page_size` olur ve select `Select_orders_page_size` diye etiketlenir.

> A tag carries no more than the first `MAX_TAG_KEY_LENGTH` characters of a key. Joined by hand, a long key would lose the part's name to that cut, and two parts of one control would come to the same key. Here the outer key is what gives way: it is cut as short as leaves `part` whole.
Bir etiket bir anahtarın ilk `MAX_TAG_KEY_LENGTH` karakterinden fazlasını taşımaz. Elle birleştirilen uzun bir anahtar parçanın adını bu kesimde yitirir ve bir kontrolün iki parçası aynı anahtara varırdı. Burada geri çekilen dıştaki anahtardır: `part`'ı bütün bırakacak kadar kısa kesilir.

> the outer control's key, as its caller wrote it.
dıştaki kontrolün anahtarı, çağıranın yazdığı gibi.

> what the inner control is in the outer one, in the letters a key is written in: `page_size`.
içteki kontrolün dıştakinde ne olduğu, bir anahtarın yazıldığı harflerle: `page_size`.

> The automation tag a component given `tagKey` carries inside `scope`: what a test, or a flow of UI automation, finds it by. A `Button` given `save` is `Button_save`, and inside `TestScope("Checkout")` it is `Checkout.Button_save`. `rememberPantrixTestTag` builds a keyed tag with this, so a tag built here is the one the component carries.
`tagKey` verilen bir bileşenin `scope` içinde taşıdığı otomasyon etiketi: bir testin ya da UI otomasyonundaki bir akışın onu bulduğu şey. `save` verilen bir `Button` `Button_save`'dir, `TestScope("Checkout")` içinde `Checkout.Button_save`. `rememberPantrixTestTag` anahtarlı bir etiketi bununla kurar: burada kurulan etiket, bileşenin taşıdığı etikettir.

> the component's name, e.g. `Button`.
bileşenin adı, örneğin `Button`.

> the key the component was given, as its caller wrote it: the tag writes it in small letters and digits, as the component does.
bileşene verilen anahtar, çağıranın yazdığı gibi: etiket onu, bileşenin yaptığı gibi küçük harflerle ve rakamlarla yazar.

> the chain of `TestScope`s the component stands in, e.g. `Checkout.PaymentForm`; null outside one.
bileşenin içinde durduğu `TestScope` zinciri, örneğin `Checkout.PaymentForm`; birinin dışında null.
