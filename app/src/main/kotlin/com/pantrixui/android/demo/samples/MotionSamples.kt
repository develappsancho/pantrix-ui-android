package com.pantrixui.android.demo.samples

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.skeleton.PantrixSkeleton
import com.pantrixui.android.components.elements.spinner.PantrixSpinner
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.platform.systemReduceMotion
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixEasing
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.motion.rememberSystemMotion

/**
 * Süreler ve eğriler: bir geçişin ne kadar sürdüğü ve nasıl hızlanıp yavaşladığı. Kütüphanenin her animasyonu süresini
 * buradan alır; uygulamanın kendi animasyonu da alırsa Android'in animasyonları kaldıran ayarına kendiliğinden uyar.
 *
 * - **Süreler.** `fast` 100, `normal` 200, `slow` 350 milisaniye. `PantrixTheme.motion` en yakın temanınkidir.
 * - **Eğriler.** `standardEasing` çoğu geçişin, `emphasizedEasing` fark edilmesi istenen bir geçişin eğrisidir.
 *   `PantrixEasing` üç eğriyi taşır: `Standard`, `Emphasized`, `Linear`; `curve` Compose'un `Easing`'idir.
 * - **Daha az hareket.** `reduceMotion` doğruyken `duration(ms)` sıfır verir: geçişler atlanır, bir spinner ya da bir
 *   iskelet durur. Tema onu sistemden okur (`rememberSystemMotion()`, `systemReduceMotion()`): Erişilebilirlik
 *   ayarlarındaki "Animasyonları kaldır" ya da geliştirici seçeneklerinde sıfıra indirilen animasyon süresi ölçeği.
 */
@DemoPage(
    DemoComponent.Motion,
    api = ["PantrixMotion", "PantrixEasing", "rememberSystemMotion", "systemReduceMotion", "LocalPantrixMotion"]
)
internal object MotionDemo

/**
 * Üç süre ve üç eğri. "Oynat"a bas: üstteki üç nokta aynı eğriyle `fast`, `normal` ve `slow` sürede, alttaki üçü aynı
 * sürede üç eğriyle gider. Süre `duration(…)` ile alınır: sistem animasyonları kaldırmışsa noktalar beklemeden yerine
 * geçer.
 */
@DemoExample(DemoComponent.Motion, "Süreler ve eğriler", uses = ["MovingDot"])
@Composable
internal fun MotionDurationsAndEasings() {
    var moved by remember { mutableStateOf(false) }
    val motion = PantrixTheme.motion
    Column(
        modifier = Modifier.widthIn(max = 320.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        MovingDot("fast · ${motion.fast} ms", moved, motion.duration(motion.fast), motion.standardEasing)
        MovingDot("normal · ${motion.normal} ms", moved, motion.duration(motion.normal), motion.standardEasing)
        MovingDot("slow · ${motion.slow} ms", moved, motion.duration(motion.slow), motion.standardEasing)
        PantrixEasing.entries.forEach { easing ->
            MovingDot("${easing.name} · slow", moved, motion.duration(motion.slow), easing)
        }
        PantrixButton(
            text = if (moved) "Geri getir" else "Oynat",
            onClick = { moved = !moved },
            variant = ButtonVariant.Outline,
            tagKey = "play"
        )
    }
}

/**
 * Daha az hareket. Tema hareketini sistemden okur: `rememberSystemMotion()` Android'in animasyonları kaldırıp
 * kaldırmadığını (`systemReduceMotion()`) `reduceMotion`'a koyar. Anahtar aynı şeyi içteki bir temaya elle verir,
 * `PantrixMotion(reduceMotion = true)`: spinner ve iskelet durur, süreler sıfırlanır.
 */
@DemoExample(DemoComponent.Motion, "Daha az hareket")
@Composable
internal fun MotionReduced() {
    var reduce by remember { mutableStateOf(false) }
    val system = rememberSystemMotion()
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        PantrixText(
            text = "Sistem animasyonları kaldırdı mı: ${if (systemReduceMotion()) "evet" else "hayır"}",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
        PantrixSwitchButton(
            checked = reduce,
            onCheckedChange = { reduce = it },
            label = "Bu bölümde hareketi azalt",
            tagKey = "reduce_motion"
        )
        PantrixTheme(motion = if (reduce) PantrixMotion(reduceMotion = true) else system) {
            val motion = PantrixTheme.motion
            PantrixText(
                text = "normal: ${motion.normal} ms, oynatılan: ${motion.duration(motion.normal)} ms",
                style = PantrixTheme.typography.footnote
            )
            PantrixSpinner()
            PantrixSkeleton(modifier = Modifier.fillMaxWidth().height(16.dp))
        }
    }
}

/** Bir izin üstünde, [moved] olunca sona giden bir nokta: [durationMillis] sürede, [easing] eğrisiyle. */
@Composable
private fun MovingDot(
    label: String,
    moved: Boolean,
    durationMillis: Int,
    easing: PantrixEasing
) {
    val offset by animateDpAsState(
        targetValue = if (moved) TRACK_WIDTH - DOT_SIZE else 0.dp,
        animationSpec = tween(durationMillis = durationMillis, easing = easing.curve),
        label = label
    )
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        PantrixText(text = label, style = PantrixTheme.typography.footnote)
        Box(
            modifier = Modifier
                .size(width = TRACK_WIDTH, height = DOT_SIZE)
                .background(PantrixTheme.colors.neutral.container, PantrixTheme.shapes.full),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                Modifier
                    .offset { IntOffset(x = offset.roundToPx(), y = 0) }
                    .size(DOT_SIZE)
                    .background(PantrixTheme.colors.primary.color, PantrixTheme.shapes.full)
            )
        }
    }
}

private val TRACK_WIDTH = 280.dp
private val DOT_SIZE = 16.dp
