# components/overlay/tooltip/Tooltip.kt

> A short label naming the control it is anchored to, shown while a pointer rests on the control, while it has the keyboard's focus, and from a long press on it until the next press.
Bağlı olduğu kontrolü adlandıran kısa bir etiket: bir işaretçi kontrolün üstünde dururken, klavye odağı ondayken ve üstüne uzun basıştan bir sonraki basışa kadar görünür.

> hint, hover text, info tip, hover label, long press label
ipucu, araç ipucu, üzerine gelince yazı, bilgi ipucu, uzun basma etiketi

> A short label that names the control it is anchored to: an icon button's name, a truncated label in full.
Çapalandığı kontrolün adını gösteren kısa bir etiket: bir ikon düğmesinin adı, kesilen bir etiketin tamamı.

> It shows what the control already says. A screen reader reads the control itself and the label is hidden from it: a tooltip is a way of showing a name, not a place for anything new. Give the control the same words, as its `contentDescription` or its text.
Kontrolün zaten söylediğini gösterir. Ekran okuyucu kontrolün kendisini okur ve etiket ondan gizlidir: tooltip bir adı göstermenin yoludur, yeni bir şey söylenecek yer değildir. Kontrole aynı sözcükler verilir: `contentDescription`'ı ya da metni olarak.

> It comes up by itself and takes nothing from the app: no focus and no key, and no press but one on the label itself and the one that is held to ask for it. What it names keeps working while it is up, and so does whatever is pressed to put it away.
Kendiliğinden çıkar ve uygulamadan hiçbir şey almaz: odak almaz, tuş almaz; etiketin kendisine yapılan basış ile onu istemek için tutulan basış dışında hiçbir basışı da almaz. Adını gösterdiği şey o açıkken çalışmaya devam eder, onu kaldırmak için basılan şey de.

> **A pointer** brings it up once it has rested on the control for the style's `pointerRestMillis`, and takes it away as it leaves. It may cross onto the label and rest there: the label stays while the pointer is on either. A mouse button on the control puts it away until the pointer has left and come back.
**İşaretçi**, kontrolün üzerinde stilin `pointerRestMillis` süresi kadar durunca etiketi çıkarır, ayrılınca kaldırır. Etiketin üzerine geçip orada durabilir: işaretçi ikisinden birinin üzerindeyken etiket kalır. Kontrolün üzerinde bir fare düğmesine basmak etiketi kaldırır ve işaretçi ayrılıp geri gelene kadar etiket yeniden çıkmaz.

> **The keyboard's focus** brings it up at once, where a focus ring is drawn, and takes it away as it leaves. Escape puts it away while the control keeps the focus.
**Klavye odağı**, odak halkasının çizildiği durumda, etiketi hemen çıkarır ve ayrılınca kaldırır. Escape etiketi kaldırır, odak kontrolde kalır.

> **A press that is held**, a finger's long press on the control, brings it up, and it stays until something is pressed: one that left with the finger would never be read. That press asked what the control is and presses nothing as it lifts. A tap is the control's alone and brings nothing up, and a press that travels is the start of a scroll.
**Tutulan bir basış**, yani kontrole parmakla uzun basış, etiketi çıkarır ve etiket bir yere basılana kadar kalır: parmakla birlikte giden bir etiket hiç okunamazdı. Bu basış kontrolün ne olduğunu sormuştur ve parmak kalkarken hiçbir şeye basmaz. Kısa dokunuş yalnızca kontrolündür ve hiçbir şey çıkarmaz; yer değiştiren bir basış ise bir kaydırmanın başlangıcıdır.

> `state` is the switch all of these throw, and a screen can throw it too.
`state`, bunların hepsinin çevirdiği anahtardır; onu bir ekran da çevirebilir.

> It sits on `side` of the control, centred on it, on the opposite side where the window has no room for it, and never closer than the style's margin to the window's edges, its system bars or the keyboard. It is put away while its control is under a dialog, a sheet or an open popover, when its control scrolls out of view, and when the window changes size.
Kontrolün `side` ile söylenen yanında durur ve kontrole ortalanır; pencerede oraya yer yoksa karşı yana geçer. Pencerenin kenarlarına, sistem çubuklarına ve klavyeye stilin kenar payından fazla yaklaşmaz. Kontrolü bir dialog'un, bir sheet'in ya da açık bir popover'ın altındayken, kontrolü görünür alandan kayıp çıkınca ve pencerenin boyutu değişince kaldırılır.

> what the control is called: a few words, and the ones the control itself says.
Kontrolün adı: birkaç sözcük, kontrolün kendisinin de söylediği sözcükler.

> applied to the control's place, the box the control is laid out in where the tooltip is called: an alignment or a weight there places the control, and the label goes with it.
Kontrolün yerine uygulanır, ipucunun çağrıldığı yerde kontrolün yerleştiği kutuya: oradaki bir hizalama ya da ağırlık kontrolü yerleştirir, etiket de onunla gider.

> the side of the control the tooltip prefers. `PopoverSide.Start` and `PopoverSide.End` follow the layout direction.
Kontrolün, tooltip'in tercih ettiği yanı. `PopoverSide.Start` ve `PopoverSide.End` yazı yönünü izler.

> false puts it away and keeps it away, for a control whose name is already in view.
Değeri false ise tooltip kaldırılır ve çıkması engellenir: adı zaten görünen bir kontrol için.

> whether the tooltip is up, and the handle that shows and hides it.
Tooltip'in açık olup olmadığı ve onu gösterip gizlemenin yolu.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours. Only the ones it sets change; the rest stay the theme's.
Bu çağrının kendi renkleri. Yalnızca verdikleri değişir, gerisi temanınki kalır.

> a locale-independent key for automation: the label's tag is `Tooltip_<tagKey>`.
Otomasyon için dilden bağımsız bir anahtar: etiketin otomasyon etiketi `Tooltip_<tagKey>`'dir.

> the control the tooltip names, laid out where this is called and as that place asks. A control that is pressed, a button or an icon, or a text that is only read: one with a long press of its own, a text field or text that can be selected, would have that press taken from it on a touch screen.
Tooltip'in adını gösterdiği kontrol; tooltip'in çağrıldığı yerde, o yerin istediği gibi yerleştirilir. Basılan bir kontrol, bir düğme ya da bir ikon, ya da yalnızca okunan bir metin olur: kendi uzun basışı olan bir kontrol, bir metin alanı ya da seçilebilen bir metin, dokunmatik ekranda o basışı tooltip'e kaptırırdı.
