# components/date/elasticdatepicker/TimeWindow.kt

> Elastic UI's time window buttons, beside a picker's field and its button or under a narrow field: ‹ and › move the range back and on by its own length, zoom out widens it by `zoomFactor` of its length and zoom in narrows it by as much, half of it at each end. The range they hand over is of moments, as the quick menu's ‹ and › hand over.
Elastic UI'ın zaman penceresi düğmeleri, bir seçicinin alanının ve düğmesinin yanında ya da dar bir alanın altında: ‹ ve › aralığı kendi uzunluğu kadar geri ve ileri kaydırır, uzaklaştırma onu uzunluğunun `zoomFactor` kadarıyla genişletir, yakınlaştırma aynı kadar daraltır; her uçta yarısı kadar. Verdikleri aralık, hızlı menünün ‹ ve ›'sinin verdiği gibi anlardan oluşur.

> ‹, › and zoom in take nothing while the range has no length, and none of them while its ends are out of order. A range of no length is widened by half a second at each end.
Aralığın uzunluğu yokken ‹, › ve yakınlaştırma hiçbir şey almaz; uçları sırasızken hiçbiri. Uzunluğu olmayan bir aralık her uçta yarım saniye genişletilir.

> `IllegalArgumentException` where `zoomFactor` is not more than nought and at most one.
`IllegalArgumentException`, `zoomFactor` sıfırdan büyük ve en çok bir değilse.

> whether ‹ and › are there.
‹ ve ›'nin olup olmadığı.

> whether zoom out is there.
uzaklaştırmanın olup olmadığı.

> whether zoom in is there: Elastic UI leaves it out unless it is asked for.
yakınlaştırmanın olup olmadığı: Elastic UI istenmedikçe onu koymaz.

> how much of the range's length a zoom adds or takes away, half at each end.
bir yakınlaştırmanın ya da uzaklaştırmanın aralığın uzunluğundan ne kadar ekleyip çıkardığı, her uçta yarısı.
