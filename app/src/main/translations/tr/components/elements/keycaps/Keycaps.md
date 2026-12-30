# components/elements/keycaps/Keycaps.kt

> The keys of a keyboard shortcut, each on a cap of its own, in the order and by the names Android writes them, read as one by a screen reader.
Bir klavye kısayolunun tuşları, her biri kendi kapağında, Android'in yazdığı sırayla ve adlarla; ekran okuyucu onları tek bir şey olarak okur.

> keyboard shortcut, keycap, kbd, hotkey, key combination, accelerator
klavye kısayolu, tuş kapağı, kbd, kısayol tuşu, tuş birleşimi, hızlandırıcı

> The keys of a `shortcut`, each on a cap of its own, as a menu, a list of shortcuts or a hint writes one: `Ctrl` `K`, in the order and by the names Android writes them with a keyboard attached (`PantrixShortcut.keys`).
Bir `shortcut`'ın tuşları, her biri kendi kapağında, bir menünün, bir kısayol listesinin ya da bir ipucunun bir kısayolu yazdığı gibi: `Ctrl` `K`; Android'in, takılı bir klavyeyle, yazdığı sırayla ve adlarla (`PantrixShortcut.keys`).

> The names are those on the keys themselves, in every language; the space bar, which has none on it, is called what the theme's language calls it. A shortcut that is a character, `PantrixShortcut('?')`, is a cap with it.
Adlar her dilde tuşların kendi üstünde yazanlardır; üstünde adı olmayan boşluk tuşu, temanın dilinin ona verdiği adla anılır. Bir karakter olan kısayol, `PantrixShortcut('?')`, üstünde o karakter yazan bir kapaktır.

> A screen reader hears the shortcut once, as it is written (`PantrixShortcut.written`): "Ctrl+K". The caps are not pressed and take no stop of Tab: what the shortcut does is the app's, and the keys run it.
Ekran okuyucu kısayolu bir kez, yazıldığı gibi duyar (`PantrixShortcut.written`): "Ctrl+K". Kapaklar basılmaz ve Tab'ın bir durağı değildir: kısayolun yaptığı uygulamanındır, onu tuşlar çalıştırır.

> The caps stand on the line of the words beside them: their first baseline is their keys', so a row that lines its children up by their baselines (`Modifier.alignByBaseline()`) sets them in a sentence, "or press Ctrl V anywhere". A paragraph that breaks does not take them along.
Kapaklar yanlarındaki yazının çizgisinde durur: ilk taban çizgileri tuşlarınındır, bu yüzden çocuklarını taban çizgilerine göre hizalayan bir satır (`Modifier.alignByBaseline()`) onları bir cümlenin içine koyar, "or press Ctrl V anywhere". Kırılan bir paragraf onları yanına almaz.

> the shortcut whose keys are drawn.
tuşları çizilen kısayol.

> the caps' modifier.
kapakların modifier'ı.

> how large the caps are: `KeycapsSize.Medium`, for the end of a row, by default.
kapakların ne kadar büyük olduğu: varsayılan olarak bir satırın sonu için `KeycapsSize.Medium`.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: kapsayan her stilin üstünde, yoğunluğun altında. Yalnızca ayarladığı alanlar değişir.

> this call's own colours, where they are not the theme's: the ones set here, with the theme's for the rest.
bu çağrının, temanınki olmayan kendi renkleri: burada verilenler, kalanlar için temanınkiler.

> the caps' automation key: they are `Keycaps_<tagKey>`, and are tagged only when given one.
kapakların otomasyon anahtarı: `Keycaps_<tagKey>` olurlar ve yalnızca bir anahtar verilince etiketlenirler.

> How large `PantrixKeycaps` are drawn.
`PantrixKeycaps`'in ne kadar büyük çizildiği.

> In the theme's caption type: at the end of a field or a button that opens what the shortcut opens.
Temanın caption yazısıyla: kısayolun açtığını açan bir alanın ya da düğmenin sonunda.

> In the theme's footnote type: at the end of a row that names the command, as a menu's. The default.
Temanın footnote yazısıyla: komutu adlandıran bir satırın sonunda, bir menününki gibi. Varsayılan.

> What `PantrixKeycaps` are painted with, where they are not the theme's: a colour that is set is used, and one that is left out stays the theme's.
`PantrixKeycaps`'in, temanınki olmadığı yerde, neyle boyandığı: verilen renk kullanılır, verilmeyen temanınki kalır.

> The fill of each cap: the theme's `background`, a step from the `surface` most rows stand on.
Her kapağın dolgusu: temanın `background`'u, çoğu satırın durduğu `surface`'ten bir adım ötede.

> The edge around each cap: the theme's `border`.
Her kapağın çevresindeki kenar: temanın `border`'ı.

> The key's name on the cap: the theme's `textSecondary`, quieter than the words it stands by.
Kapaktaki tuşun adı: temanın `textSecondary`'si, yanında durduğu yazıdan daha sessiz.
