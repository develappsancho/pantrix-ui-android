# components/elements/skeleton/Skeleton.kt

> A placeholder shaped like the content that is loading, with a shimmer that keeps still under reduced motion.
Yüklenen içeriğin biçiminde bir yer tutucu; parıltısı azaltılmış hareket ayarında durur.

> placeholder, shimmer, loading placeholder, ghost, content loader
iskelet, yer tutucu, parıltı, yükleme yer tutucusu, içerik yükleniyor

> Placeholder lines for loading prose, the last one shorter so that it reads as text.
Yüklenen bir yazı için yer tutucu satırlar; sonuncusu daha kısadır, böylece yazı gibi okunur.

> placeholder text, loading lines, shimmer text, text placeholder
yazı yer tutucusu, yükleniyor satırları, iskelet yazı, parıltılı yazı

> A placeholder for content still loading: a block in `shape` with a shimmer across it, which keeps still when the system asks for reduced motion. Size it with `modifier`. `colors` are the block's own, where it does not take the theme's. A screen reader hears `contentDescription`, the theme's "loading" string by default; pass null where a parent already announces it. `tagKey` is its automation key: the block is `Skeleton_<tagKey>`, and a test knows the content has arrived when it is gone. Without one it has no tag.
Yüklenmesi süren içeriğin yer tutucusu: `shape` şeklinde bir blok ve üstünden geçen açık bir bant. Sistem hareketin azaltılmasını istediğinde bant durur. Boyutu `modifier` ile verilir. `colors`, temanın renklerini almayan bloğun kendi renkleridir. Ekran okuyucu `contentDescription`'ı okur: varsayılanı temanın "yükleniyor" metnidir. Yüklendiğini onu saran bir öğe zaten duyuruyorsa null verilir. `tagKey` otomasyon anahtarıdır: blok `Skeleton_<tagKey>`'dır ve bir test içeriğin geldiğini onun gitmesinden anlar. Anahtar yoksa etiketi olmaz.

> A placeholder for a paragraph: `lines` skeleton lines `lineHeight` tall, the last one shorter, each in `colors` where they are not the theme's. The column carries one `contentDescription` for all of them.
Bir paragrafın yer tutucusu: her biri `lineHeight` yüksekliğinde, `lines` kadar iskelet satırı. Sonuncusu daha kısadır. Satırlar temanın renklerini almıyorsa her biri `colors` ile verilen renklerdedir. Sütun, hepsi için tek bir `contentDescription` taşır.

> how many lines the placeholder has, one or more.
yer tutucunun kaç satırı olduğu, bir ya da daha çok.

> the column's modifier: its width, above all.
sütunun modifier'ı: her şeyden önce genişliği.

> the column's automation key: it is `SkeletonText_<tagKey>`, and its lines have no tags of their own. Without one it has no tag.
sütunun otomasyon anahtarı: sütun `SkeletonText_<tagKey>`'dır, satırlarının kendi etiketleri yoktur. Anahtar yoksa etiketi olmaz.

> What `PantrixSkeleton` and `PantrixSkeletonText` are painted with, for a placeholder that does not take the theme's: a colour that is set is used, and one that is left out stays the theme's role.
Temanın renklerini almayan bir yer tutucuda `PantrixSkeleton` ve `PantrixSkeletonText`'in boyandığı renkler: verilen renk kullanılır, verilmeyen temanın rolünde kalır.

> The block's own colour, and all of it under reduced motion. The nearest `ProvideSkeletonColors`'s, or the theme's `disabledContent`.
Bloğun kendi rengi, azaltılmış hareketteyse tamamı. En yakın `ProvideSkeletonColors`'un ya da temanın `disabledContent`'i.

> The lighter band that moves across the block. The nearest `ProvideSkeletonColors`'s, or the theme's `divider`.
Bloğun üstünden geçen daha açık şerit. En yakın `ProvideSkeletonColors`'un ya da temanın `divider`'ı.
