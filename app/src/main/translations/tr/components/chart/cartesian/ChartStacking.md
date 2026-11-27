# components/chart/cartesian/ChartStacking.kt

> How the series of a stack stand on one another in a `PantrixChart`: as their values, or as their shares of what the stack comes to at each place.
Bir `PantrixChart`'ta bir yığının serilerinin birbirinin üstünde nasıl durduğu: değerleri olarak ya da yığının her yerdeki toplamından aldıkları paylar olarak.

> As their values: a stack is as tall as its series' values come to.
Değerleri olarak: bir yığın, serilerinin değerlerinin toplamı kadar yüksektir.

> As their shares: every stack is as tall as every other, a hundred percent, and each series takes its share of it, its value over what the values of its stack come to there, under nought or over it. The axis the stacks are read by writes shares, where it writes nothing of its own; the tooltip writes a value with its share after it, and a label the share. A series in no stack is drawn as its values all the same: read it by the second axis.
Payları olarak: her yığın ötekiler kadar, yüzde yüz yüksektir ve her seri ondan payını alır: değerinin, yığınının o yerdeki değerlerinin toplamına oranı, sıfırın altında ya da üstünde. Yığınların okunduğu eksen, kendi yazımı yoksa pay yazar; tooltip bir değeri ardından payıyla, etiket payı yazar. Hiçbir yığında olmayan seri yine de değerleri olarak çizilir: onu ikinci eksenle oku.
