# components/elements/link/Link.kt

> A link on its own, outside a sentence: underlined text in the primary colour that runs an action or opens a web page.
Bir cümlenin dışında tek başına duran bağlantı: bir eylemi çalıştıran ya da bir web sayfasını açan, birincil renkte altı çizili yazı.

> hyperlink, anchor, url, web link, href, open browser
bağlantı, köprü, adres, web bağlantısı, tarayıcıda aç

> A link on its own that runs `onClick`: `text` underlined in the primary colour, in a row as tall as the theme's minimum touch target, so that a touch above or under the text reaches it. The click is reported to the theme's analytics as a `Link` `click` event. When it is not `enabled`, it keeps its underline, in the disabled text colour, so that it still reads as a link, and does nothing.
`onClick`'i çalıştıran, tek başına duran bir bağlantı: `text` primary renginde ve altı çizili yazılır, temanın en küçük dokunma hedefi kadar yüksek bir satırda; böylece yazının üstüne ya da altına bir dokunuş da ona ulaşır. Tıklama temanın analitiğine bir `Link` `click` olayı olarak bildirilir. `enabled` değilken hiçbir şey yapmaz. Alt çizgisi devre dışı yazı renginde kalır ki yine bir bağlantı olarak okunsun.

> `color` is the link's own colour where it is not the theme's `primary`: its text, and the tint under the keyboard's focus and a press. A disabled link keeps the theme's disabled text colour whatever is given. `style` is the base text unless given, `LocalPantrixTextStyle`, the type a `PantrixText` has by itself: a link beside a text is as large as the text.
`color`, temanın `primary` renginde olmayan bir bağlantının kendi rengidir: yazısının rengi, bir de klavyenin odağındayken ve basılıyken altında beliren ton. Devre dışı bir bağlantı, ne verilirse verilsin, temanın devre dışı yazı renginde kalır. `style` verilmezse temel yazıdır, `LocalPantrixTextStyle`, yani bir `PantrixText`'in kendiliğinden aldığı yazı stili: bir metnin yanındaki bağlantı o metinle aynı boydadır.

> It is underlined always: told apart from the text around it by colour alone, a link is lost on whoever cannot tell the two colours apart (WCAG 1.4.1), and a finger has no pointer to underline it under.
Altı her zaman çizilidir: çevresindeki metinden yalnızca rengiyle ayrılan bir bağlantı, iki rengi ayırt edemeyen birine ulaşmaz (WCAG 1.4.1); bir parmağın da altını çizdirecek bir işaretçisi yoktur.

> what the link says.
bağlantının söylediği.

> what the link runs when it is pressed.
bağlantıya basılınca çalıştırdığı.

> the link's modifier.
bağlantının modifier'ı.

> the link's type: `LocalPantrixTextStyle` unless given.
bağlantının yazısı: verilmezse `LocalPantrixTextStyle`.

> the link's own colour, where it is not the theme's `primary`.
bağlantının, temanın `primary`'si olmadığı yerde kendi rengi.

> whether the link can be pressed: one that cannot keeps its underline, in the disabled text colour.
bağlantıya basılıp basılamayacağı: basılamayan bağlantı altı çizili kalır, devre dışı yazı renginde.

> the link's automation key: the link is `Link_<tagKey>`, and without one a key of where it is called. Visible text is never the key.
bağlantının otomasyon anahtarı: bağlantı `Link_<tagKey>`'dır, anahtar yoksa çağrıldığı yerden bir anahtar alır. Görünen metin hiçbir zaman anahtar olmaz.

> A link on its own that opens `url` with Compose's `UriHandler`: in the browser, or the app that handles the address.
`url`'i Compose'un `UriHandler`'ıyla açan, tek başına duran bir bağlantı: adres tarayıcıda ya da o adresi karşılayan uygulamada açılır.

> Everything else is the other `PantrixLink`'s. The `click` event says the link is external, never which address it opens.
Gerisi öteki `PantrixLink`'inkiyle aynıdır. `click` olayı bağlantının bir dış bağlantı olduğunu söyler, hangi adresi açtığını hiçbir zaman söylemez.

> An address that nothing on the device can open is let go, as Compose lets go of its own text's links (`TextLinkScope`): the press does nothing, and the app goes on.
Cihazda hiçbir şeyin açamadığı bir adres, Compose'un kendi metnindeki bağlantılarda yaptığı gibi (`TextLinkScope`) bırakılır: basış hiçbir şey yapmaz ve uygulama sürer.

> the address the link opens.
bağlantının açtığı adres.

> the link's type: `LocalPantrixTextStyle` unless given, so that a link beside a text is as large as the text.
bağlantının yazı tipi: verilmezse `LocalPantrixTextStyle`; böylece bir metnin yanındaki bağlantı o metin kadar büyük olur.
