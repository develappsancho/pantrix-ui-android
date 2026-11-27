# foundation/adaptive/MaxContentWidth.kt

> Keeps the content no wider than `PantrixTheme.layout.maxContentWidth`: on a large tablet on its side a page's text stays a width that is read, and the rest of the room is left beside it. Below the class that bounds it, the content takes all the room it is given.
İçeriği `PantrixTheme.layout.maxContentWidth`'ten geniş tutmaz: yatay tutulan büyük bir tablette sayfanın yazısı okunan bir genişlikte kalır, yerin geri kalanı yanında boş kalır. Onu sınırlayan sınıfın altında içerik verilen bütün yeri alır.

> Where the content is narrower than its room, this takes the room and lays the content in it by `alignment`: at the start, under a title that starts there, or in the middle.
İçerik yerinden darsa bu yeri alır ve içeriği içine `alignment`'a göre koyar: başta, orada başlayan bir başlığın altında, ya da ortada.

> The bound is that of the window in effect, or of a component's own box handed on as the window, and follows the window as its class changes. Without a bounded width to fill, the content is measured as it is.
Sınır yürürlükteki pencereninkidir ya da pencere olarak aktarılan bir bileşen kutusununki; pencerenin sınıfı değiştikçe onu izler. Dolduracağı sınırlı bir genişlik yoksa içerik olduğu gibi ölçülür.

> where the content stands in a room wider than it may be: at the start by default.
içeriğin, olabileceğinden geniş bir yerde nerede durduğu: varsayılan başta.
