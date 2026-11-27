# foundation/diagnostics/MissingName.kt

> Tells the theme's diagnostics, while they are on, what a screen reader says for `component`: a `name` that stays blank for a second and a half is reported as `PantrixCheck.MissingName`. A name that comes a moment late, as one an app loads after its first frame does, is not. A null name is no name given here, as for a picture that is only decoration or a control that is named by its text, and is not reported; a control that has no other name passes a blank one.
Temanın tanılamasına, açıkken, bir ekran okuyucunun `component` için ne söylediğini söyler: bir buçuk saniye boş kalan bir `name` `PantrixCheck.MissingName` olarak bildirilir. Bir an geç gelen ad, bir uygulamanın ilk karesinden sonra yüklediği bir ad gibi, bildirilmez. Null bir ad burada verilmemiş bir addır, yalnızca süs olan bir resimde ya da yazısıyla adlanan bir kontrolde olduğu gibi, ve bildirilmez; başka adı olmayan bir kontrol adını, boş da olsa, olduğu gibi verir.

> The component's name in a finding, e.g. `IconButton`.
Bileşenin bir bulgudaki adı, örneğin `IconButton`.

> What a screen reader says for it: its `contentDescription`, its `label` or its `title`.
Bir ekran okuyucunun onun için söylediği: `contentDescription`'ı, `label`'ı ya da `title`'ı.
