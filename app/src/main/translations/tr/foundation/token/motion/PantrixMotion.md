# foundation/token/motion/PantrixMotion.kt

> Durations and easings.
Süreler ve eğriler.

> `EnterTransition`/`ExitTransition` are deliberately absent: they cannot honour the `@Immutable` contract's equality requirement, and putting them here would break the stability discipline the library enforces elsewhere.
`EnterTransition`/`ExitTransition` bilerek yoktur: `@Immutable` sözleşmesinin eşitlik koşulunu karşılayamazlar ve onları buraya koymak kütüphanenin başka yerlerde uyguladığı kararlılık disiplinini bozardı.

> A quick transition, in milliseconds: a button's press.
Hızlı bir geçiş, milisaniyeyle: bir düğmenin basılışı.

> The usual transition, in milliseconds.
Olağan geçiş, milisaniyeyle.

> A long transition, in milliseconds.
Uzun bir geçiş, milisaniyeyle.

> The curve most transitions follow: a button's press.
Çoğu geçişin izlediği eğri: bir düğmenin basılışı.

> The curve for a transition meant to be noticed.
Fark edilmesi istenen bir geçişin eğrisi.

> Whether the system's accessibility setting asks for less motion, as `rememberSystemMotion` reads it. `duration` is then 0, and a spinner or a skeleton stops moving.
Sistemin erişilebilirlik ayarının, `rememberSystemMotion`'ın okuduğu gibi, daha az hareket isteyip istemediği. O zaman `duration` 0'dır, bir spinner ya da bir iskelet durur.

> the duration an animation is written with, in milliseconds.
bir animasyonun yazıldığı süre, milisaniye olarak.

> Every animation in the library takes its duration from here, so honouring "reduce motion" is one branch instead of a rule each component has to remember.
Kütüphanedeki her animasyon süresini buradan alır; böylece "hareketi azalt"a uymak, her bileşenin hatırlaması gereken bir kural değil tek bir dal olur.

> Compose's `Easing` is a `fun interface`, so it gives no stable identity and cannot sit in an `@Immutable` data class. Binding the curves to an enum restores equality; call sites use `curve`.
Compose'un `Easing`'i bir `fun interface`'tir; kararlı bir kimliği yoktur ve bir `@Immutable` veri sınıfında duramaz. Eğrileri bir enum'a bağlamak eşitliği geri getirir; çağıranlar `curve`'ü kullanır.

> The curve most transitions follow: quick to start, gentle to stop.
Geçişlerin çoğunun izlediği eğri: başlarken çabuk, dururken yumuşak.

> The curve of a transition meant to be noticed.
Fark edilmesi istenen bir geçişin eğrisi.

> An even pace from start to end: for what moves along with something else, such as a progress bar.
Baştan sona eşit bir hız: bir ilerleme çubuğu gibi başka bir şeyle birlikte ilerleyenler için.

> The Compose easing the entry stands for.
Girdinin karşılığı olan Compose eğrisi.

> Pantrix's motion, with every duration collapsed to zero while the system asks for reduced motion.
Pantrix'in hareketi: sistem daha az hareket isterken her süre sıfıra iner.

> The durations and easings in effect, which `PantrixTheme` provides: what `PantrixTheme.motion` reads. Outside a theme, Pantrix's own.
Geçerli süreler ve yumuşatmalar; `PantrixTheme` sağlar ve `PantrixTheme.motion` bunları okur. Bir temanın dışında Pantrix'in kendileri.
