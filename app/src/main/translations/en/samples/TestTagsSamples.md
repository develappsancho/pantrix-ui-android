# samples/TestTagsSamples.kt

> Bir bölümdeki düğme
A button in a section

> Bir düğmenin etiketi iki bölümün içinde. Düğmeye yalnızca `tagKey = "pay"` verildi; bölümler (`TestScope`) etiketin başına adlarını koyar. Alttaki satır aynı etiketi `rememberPantrixTestTag("Button", "pay")` ile kurar, bölümü `LocalTestScope`'tan, politikayı `LocalTestTagPolicy`'den okur.
A button's tag inside two sections. The button was given only `tagKey = "pay"`; the sections (`TestScope`) put their names in front of the tag. The line underneath builds the same tag with `rememberPantrixTestTag("Button", "pay")`, and reads the section from `LocalTestScope` and the policy from `LocalTestTagPolicy`.

> "Checkout"
"Checkout"

> "Payment"
"Payment"

> "Öde"
"Pay"

> "Button"
"Button"

> "Etiket: $tag · bölüm: ${LocalTestScope.current} · politika: ${LocalTestTagPolicy.current.name}"
"Tag: $tag · section: ${LocalTestScope.current} · policy: ${LocalTestTagPolicy.current.name}"

> "Toplam"
"Total"

> "1.240 TL"
"TRY 1,240"

> "Olayların etiketi: $tag · ağaçta: yok"
"The events' tag: $tag · in the tree: none"

> "Editor"
"Editor"

> "Taslağı kaydet"
"Save draft"

> "Aranan: $lookedFor · taşınan: $carried"
"Looked for: $lookedFor · carried: $carried"

> "edit"
"edit"

> "Düzenle"
"Edit"

> "Satır: $tag · düğmenin anahtarı: $editKey"
"Row: $tag · the button's key: $editKey"

> Kendi bileşeninin etiketi
Your own component's tag

> Uygulamanın kendi bileşeni de aynı kuralla etiketlenir: `PriceRow` etiketini `rememberPantrixTestTag` ile kurar ve `pantrixTestTag` ile koyar. İçindeki düğme satırın üstüne kurulmuştur: anahtarı `derivedTagKey("total", "edit")`'tir, `total_edit`. Alttaki satır etiketleri yazar.
The app's own component is tagged by the same rule: `PriceRow` builds its tag with `rememberPantrixTestTag` and sets it with `pantrixTestTag`. The button in it is built on the row: its key is `derivedTagKey("total", "edit")`, `total_edit`. The line underneath writes the tags.

> Etiketsiz bir yayın
A release with no tags

> Etiketsiz bir yayın: `TestTagPolicy.Off` verilen tema ağaca hiçbir etiket koymaz. Bileşen etiketini yine bilir ve olayları onunla gider: `rememberPantrixTestTag` etiketi kurar, `Modifier.pantrixTestTag` onu ağaca koymaz. Uygulamanın kendisinin koyduğu bir `Modifier.testTag` yine durur: bir dış aracın beklediği birkaç etiket için.
A release with no tags: a theme given `TestTagPolicy.Off` puts no tag in the tree. A component still knows its tag, and its events go with it: `rememberPantrixTestTag` builds the tag, `Modifier.pantrixTestTag` does not put it in the tree. A `Modifier.testTag` the app sets itself still stays: for the few tags an outside tool expects.

> Testin aradığı etiket
The tag a test looks for

> Bir testin aradığı etiket, ekran kurulmadan: `pantrixTestTagOf("Button", "Save draft", scope = "Editor")`. Anahtar etikete küçük harflerle ve harf ya da rakam olmayanların yerine `_` ile girer: `Editor.Button_save_draft`. Düğmenin ekranda taşıdığı etiket de odur.
The tag a test looks for, without building the screen: `pantrixTestTagOf("Button", "Save draft", scope = "Editor")`. The key goes into the tag in small letters, with `_` in the place of what is not a letter or a digit: `Editor.Button_save_draft`. It is the tag the button carries on the screen too.

> Otomasyonun bir bileşeni bulduğu etiket: `Bölüm.Bileşen_anahtar`. Etiket görünen yazıdan değil, dilden bağımsız bir anahtardan gelir: uygulama başka bir dilde açılınca testler kırılmaz.
The tag automation finds a component by: `Section.Component_key`. The tag comes from a key that is the same in every language, not from the visible text: the tests do not break when the app opens in another language.

> **Anahtar.** Bir bileşenin `tagKey`'i, forma bağlı bir bileşende alanın `id`'si: `PantrixButton(tagKey = "pay")` `Button_pay` olur. Verilmezse çağrının yerinden bir anahtar türetilir.
**Key.** A component's `tagKey`, and in a form-bound component the field's `id`: `PantrixButton(tagKey = "pay")` becomes `Button_pay`. Left out, a key is derived from the place of the call.

> **Bölüm.** `TestScope("Checkout") { … }` içindeki etiketlerin başına bölümün adını koyar; iç içe bölümler birleşir: `Checkout.Payment.Button_pay`. `LocalTestScope` o noktadaki bölümdür.
**Section.** `TestScope("Checkout") { … }` puts the section's name in front of the tags in it; nested sections join: `Checkout.Payment.Button_pay`. `LocalTestScope` is the section at that point.

> **Politika.** `TestTagPolicy.Stable` etiketler, `Off` hiçbir şeyi etiketlemez; `PantrixTheme(testTagPolicy = …)` ya da `LocalTestTagPolicy`.
**Policy.** `TestTagPolicy.Stable` tags, `Off` tags nothing; `PantrixTheme(testTagPolicy = …)` or `LocalTestTagPolicy`.

> **Kendi bileşenin.** `rememberPantrixTestTag(component, tagKey)` aynı kuralla bir etiket verir, `Modifier.pantrixTestTag(tag)` onu koyar. Bir bileşenin üstüne kurulan kontrolün anahtarı `derivedTagKey`'dir.
**Your own component.** `rememberPantrixTestTag(component, tagKey)` gives a tag by the same rule, `Modifier.pantrixTestTag(tag)` sets it. The key of a control built on a component is `derivedTagKey`.

> **Testin aradığı.** `pantrixTestTagOf(component, tagKey, scope)` bir bileşenin bir anahtarla ve bir bölümde taşıdığı etiketi ekran kurulmadan verir: bir Compose testi ya da Maestro bu etiketi arar.
**What a test looks for.** `pantrixTestTagOf(component, tagKey, scope)` gives the tag a component carries with a key and in a section, without building the screen: a Compose test or Maestro looks for this tag.

> **Otomasyona görünmek.** En dıştaki `PantrixTheme` ve Pantrix'in dialog'ları, sheet'leri, menüleri etiketleri UI Automator'ın ve Maestro'nun okuduğu kaynak kimliği olarak da gösterir; uygulamanın kendi açtığı bir pencere bunu `Modifier.pantrixAutomationRoot()` ile yapar.
**Seen by automation.** The outermost `PantrixTheme` and Pantrix's dialogs, sheets and menus show the tags as the resource ids that UI Automator and Maestro read too; a window the app opens itself does so with `Modifier.pantrixAutomationRoot()`.
