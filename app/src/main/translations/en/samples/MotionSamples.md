# samples/MotionSamples.kt

> Süreler ve eğriler
Durations and easings

> Üç süre ve üç eğri. "Oynat"a bas: üstteki üç nokta aynı eğriyle `fast`, `normal` ve `slow` sürede, alttaki üçü aynı sürede üç eğriyle gider. Süre `duration(…)` ile alınır: sistem animasyonları kaldırmışsa noktalar beklemeden yerine geçer.
Three durations and three easings. Press "Play": the upper three dots go with the same easing in `fast`, `normal` and `slow` time, the lower three in the same time with three easings. The duration is taken with `duration(…)`: where the system has removed animations, the dots move to their place without waiting.

> "fast · ${motion.fast} ms"
"fast · ${motion.fast} ms"

> "normal · ${motion.normal} ms"
"normal · ${motion.normal} ms"

> "slow · ${motion.slow} ms"
"slow · ${motion.slow} ms"

> "${easing.name} · slow"
"${easing.name} · slow"

> "Geri getir"
"Bring back"

> "Oynat"
"Play"

> "Sistem animasyonları kaldırdı mı: ${if (systemReduceMotion()) "evet" else "hayır"}"
"Has the system removed animations: ${if (systemReduceMotion()) "yes" else "no"}"

> "Bu bölümde hareketi azalt"
"Reduce motion in this section"

> "normal: ${motion.normal} ms, oynatılan: ${motion.duration(motion.normal)} ms"
"normal: ${motion.normal} ms, played: ${motion.duration(motion.normal)} ms"

> Daha az hareket
Less motion

> Daha az hareket. Tema hareketini sistemden okur: `rememberSystemMotion()` Android'in animasyonları kaldırıp kaldırmadığını (`systemReduceMotion()`) `reduceMotion`'a koyar. Anahtar aynı şeyi içteki bir temaya elle verir, `PantrixMotion(reduceMotion = true)`: spinner ve iskelet durur, süreler sıfırlanır.
Less motion. The theme reads its motion from the system: `rememberSystemMotion()` puts whether Android has removed animations (`systemReduceMotion()`) in `reduceMotion`. The switch gives the same to an inner theme by hand, `PantrixMotion(reduceMotion = true)`: the spinner and the skeleton stop, and the durations go to nought.

> Süreler ve eğriler: bir geçişin ne kadar sürdüğü ve nasıl hızlanıp yavaşladığı. Kütüphanenin her animasyonu süresini buradan alır; uygulamanın kendi animasyonu da alırsa Android'in animasyonları kaldıran ayarına kendiliğinden uyar.
Durations and easings: how long a transition lasts and how it speeds up and slows down. Every animation of the library takes its duration from here; an animation of the app's own that does too follows Android's setting that removes animations by itself.

> **Süreler.** `fast` 100, `normal` 200, `slow` 350 milisaniye. `PantrixTheme.motion` en yakın temanınkidir.
**Durations.** `fast` 100, `normal` 200, `slow` 350 milliseconds. `PantrixTheme.motion` is the nearest theme's.

> **Eğriler.** `standardEasing` çoğu geçişin, `emphasizedEasing` fark edilmesi istenen bir geçişin eğrisidir. `PantrixEasing` üç eğriyi taşır: `Standard`, `Emphasized`, `Linear`; `curve` Compose'un `Easing`'idir.
**Easings.** `standardEasing` is the curve of most transitions, `emphasizedEasing` that of a transition meant to be noticed. `PantrixEasing` carries three curves: `Standard`, `Emphasized`, `Linear`; `curve` is Compose's `Easing`.

> **Daha az hareket.** `reduceMotion` doğruyken `duration(ms)` sıfır verir: geçişler atlanır, bir spinner ya da bir iskelet durur. Tema onu sistemden okur (`rememberSystemMotion()`, `systemReduceMotion()`): Erişilebilirlik ayarlarındaki "Animasyonları kaldır" ya da geliştirici seçeneklerinde sıfıra indirilen animasyon süresi ölçeği.
**Less motion.** While `reduceMotion` is true, `duration(ms)` gives nought: transitions are skipped, a spinner or a skeleton stops. The theme reads it from the system (`rememberSystemMotion()`, `systemReduceMotion()`): "Remove animations" in the accessibility settings, or an animator duration scale set to nought in the developer options.
