# components/elements/progresscircle/ProgressCircle.kt

> A ring that fills clockwise as a known amount of work gets done, with room in its middle for the share or an icon, read by a screen reader as a progress bar.
Bilinen bir iş yapıldıkça saat yönünde dolan bir halka, ortasında payı ya da bir ikonu için yer; ekran okuyucu onu bir ilerleme çubuğu olarak okur.

> circular progress, progress ring, determinate progress, completion, percent
dairesel ilerleme, ilerleme halkası, belirli ilerleme, tamamlanma, yüzde

> A ring that fills as something gets done: how much of an upload has gone, how many steps of a set-up are behind, how much of a quota is used. It shows a share of a whole that is known; for work whose end is not known there is the spinner.
Bir iş yapıldıkça dolan bir halka: bir yüklemenin ne kadarının gittiği, bir kurulumun kaç adımının geride kaldığı, bir kotanın ne kadarının kullanıldığı. Bilinen bir bütünün payını gösterir; sonu bilinmeyen iş için spinner vardır.

> The ring fills clockwise from twelve o'clock, `value` of `max` of the way round, over a faint ring that shows the whole. A value under nought is nought, and one over `max` is the whole. What is given as `content` stands in the middle of the ring: the share as a number, an icon.
Halka saat on ikiden başlayıp saat yönünde, `value`'nun `max`'e oranı kadar dolar; altında bütünü gösteren soluk bir halka durur. Sıfırın altındaki değer sıfırdır, `max`'in üstündeki bütün. `content` olarak verilen, halkanın ortasında durur: bir sayı olarak pay, bir ikon.

> It is drawn in `color`, or else the content colour of where it stands, as on a filled card, or the primary colour; its track is a faint share of the same colour unless `trackColor` says otherwise. A change of the value moves the ring to it, unless the system asks for reduced motion.
`color` ile çizilir; verilmezse durduğu yerin içerik rengiyle (dolu bir kartın üstünde olduğu gibi), o da yoksa birincil renkle. İzi, `trackColor` başka söylemedikçe, aynı rengin soluk bir payıdır. Değerdeki bir değişiklik halkayı ona götürür; sistem azaltılmış hareket istiyorsa götürmez.

> **To a screen reader** it is a progress bar with `contentDescription` for its name and the share it has reached. What stands in its middle is read too, as whatever it is: a number written there is better hidden from the screen reader, which has the share already.
**Ekran okuyucu için** adı `contentDescription` olan ve ulaştığı payı söyleyen bir ilerleme çubuğudur. Ortasında duran da, ne ise o olarak, okunur: oraya yazılan bir sayıyı, payı zaten bilen ekran okuyucudan gizlemek daha iyidir.

> The ring fills the same way in a language read from the right, as a clock's hand goes.
Halka sağdan okunan bir dilde de aynı yöne dolar, bir saatin kolunun gittiği gibi.

> how much is done, between nought and `max`. What is no number counts as nought.
ne kadarının yapıldığı, sıfır ile `max` arasında. Sayı olmayan şey sıfır sayılır.

> the circle's modifier. A size here is the circle's.
halkanın modifier'ı. Buradaki bir boyut halkanındır.

> how much the whole is: more than nought.
bütünün ne kadar olduğu: sıfırdan büyük.

> the colour of the ring.
halkanın rengi.

> the colour of the ring's track, the whole it fills.
halkanın izinin rengi: doldurduğu bütün.

> what is progressing, in a word or two, for a screen reader.
neyin ilerlediği, bir iki sözcükle, ekran okuyucu için.

> this circle's own geometry: its size and how thick its ring is.
bu halkanın kendi geometrisi: boyu ve halkasının kalınlığı.

> what lets the reader take the circle out of the app as a PNG, an SVG or a PDF: a button over it makes the file of it as it is and hands it over (see `ChartExport`). `null`, it has no such button. What stands in the circle, `content`, is not in the file. It comes before `content`, which stays last.
halkayı uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, böyle bir düğme yoktur. Halkanın içinde duran, `content`, dosyada yoktur. `content`'ten önce gelir; o hep sonda kalır.

> the circle's automation key: the circle is `ProgressCircle_<tagKey>`.
halkanın otomasyon anahtarı: halka `ProgressCircle_<tagKey>` olur.

> what stands in the middle of the ring. It has the room inside the ring.
halkanın ortasında duran. Halkanın içindeki yer onundur.
