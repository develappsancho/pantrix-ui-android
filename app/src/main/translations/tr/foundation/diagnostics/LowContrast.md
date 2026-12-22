# foundation/diagnostics/LowContrast.kt

> A colour a component draws on another, and how readable it must be there.
Bir bileşenin bir rengin üstüne çizdiği bir renk ve orada ne kadar okunur olması gerektiği.

> The pair's name in a finding, e.g. `label on container`.
Çiftin bir bulgudaki adı, örneğin `label on container`.

> The colour drawn: text, an icon, a mark.
Çizilen renk: bir yazı, bir ikon, bir işaret.

> The colour it is drawn on.
Üstüne çizildiği renk.

> How readable it must be.
Ne kadar okunur olması gerektiği.

> How readable a colour must be on the colour under it, as WCAG 2.2 asks.
Bir rengin altındaki rengin üstünde ne kadar okunur olması gerektiği, WCAG 2.2'nin istediği gibi.

> Text: 4.5:1.
Yazı: 4,5:1.

> Text of 18pt and more, or of 14pt and more in bold: 3:1.
18pt ve üstü yazı ya da kalın 14pt ve üstü yazı: 3:1.

> What shows a control or its state without words, as a checkbox's box, a field's edge or a focus ring: 3:1.
Bir kontrolü ya da durumunu sözsüz gösteren, bir checkbox'ın kutusu, bir alanın kenarı ya da bir odak halkası gibi: 3:1.

> The contrast it needs at the least, as `contrastRatio` measures it.
Gereken en düşük kontrast, `contrastRatio`'nun ölçtüğü gibi.

> Tells the theme's diagnostics, while they are on, which colours `component` draws on which: a pair that reads under what it needs is reported as `PantrixCheck.LowContrast`, once for the component and those colours however many of it show them. `pairs` is called only while the diagnostics are on, and again when they or the theme's colours change.
Temanın tanılamasına, açıkken, `component`'in hangi renkleri hangilerinin üstüne çizdiğini söyler: gerekenin altında okunan bir çift `PantrixCheck.LowContrast` olarak bildirilir; bileşen ve o renkler için bir kez, onları kaç tanesi gösterirse göstersin. `pairs` yalnızca tanılama açıkken çağrılır; tanılama ya da temanın renkleri değişince yeniden.

> A background that lets through what is under it, as that of a button without a fill, is measured over the ground an app's own fill tells (`LocalPantrixGround`), where one does; else on the theme's background and on its surface, where the component stands on one of the theme's own grounds, and the lower of the two counts. On a fill of another colour that tells no ground, which gives what stands on it a content colour of its own, such a pair is not measured: what is under it is not known. Nor is a pair with an unspecified colour.
Altındakini gösteren bir zemin, dolgusu olmayan bir düğmeninki gibi, bir uygulamanın kendi dolgusunun söylediği zemin (`LocalPantrixGround`) varsa onun üstünde ölçülür; yoksa, bileşen temanın kendi zeminlerinden birinin üstünde duruyorsa temanın arka planı ve yüzeyi üstünde ölçülür ve ikisinden düşük olanı sayılır. Zemin söylemeyen ve üstünde durana kendi içerik rengini veren başka renkte bir dolgunun üstünde böyle bir çift ölçülmez: altında ne olduğu bilinmez. Rengi belirtilmemiş bir çift de ölçülmez.

> The component's name in a finding, e.g. `Button`.
Bileşenin bir bulgudaki adı, örneğin `Button`.

> The colours it draws on which, in the state it is in. A disabled component, which no one is asked to read, gives none.
Bulunduğu durumda hangi renkleri hangilerinin üstüne çizdiği. Kimsenin okuması beklenmeyen devre dışı bir bileşen hiçbirini vermez.
