package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.spacing.PantrixSpacing
import com.pantrixui.android.foundation.token.spacing.rememberPantrixSpacing
import kotlin.math.roundToInt

/**
 * Boşluk ölçeği: bir ekranın aralıkları ve iç boşlukları bu yedi adımdan kurulur. Bileşenlerin kendi boşlukları
 * stillerindedir; ölçek ekranın kendi düzeni içindir: bir kartın iç boşluğu, iki satırın arası, bir sütunun kenarı.
 *
 * - **Adımlar.** `none` 0, `xs` 4, `sm` 8, `md` 12, `lg` 16, `xl` 24, `xxl` 32dp. `PantrixTheme.spacing` en yakın
 *   temanın ölçeğidir.
 * - **Yoğunluk.** Tema ölçeği yoğunlukla çarpar (`scaled`): sıkı yoğunlukta her adım 0,85 katı, geniş yoğunlukta 1,15
 *   katıdır; `none` sıfır kalır.
 * - **Kendi ölçeğin.** `PantrixTheme(spacing = PantrixSpacing(…))` adımların bir kısmını ya da hepsini değiştirir;
 *   verilmeyen adım varsayılanındadır. `rememberPantrixSpacing()` kütüphanenin kendi ölçeğidir.
 */
@DemoPage(DemoComponent.Spacing, api = ["PantrixSpacing", "rememberPantrixSpacing", "LocalPantrixSpacing"])
internal object SpacingDemo

/**
 * Ölçeğin yedi adımı, temanın verdiği gibi: her çubuk bir adımın genişliğindedir. Adımları bir yoğunluk ölçekler;
 * "Yoğunluk" sayfasında sıkı ya da geniş bir temanın içinde aynı çubuklar kısalır ya da uzar.
 */
@DemoExample(DemoComponent.Spacing, "Yedi adım", uses = ["spacingSteps", "written"])
@Composable
internal fun SpacingSteps() {
    val spacing = PantrixTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        spacingSteps(spacing).forEach { (name, step) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                PantrixText(
                    text = "$name · ${step.written()}",
                    modifier = Modifier.width(88.dp),
                    style = PantrixTheme.typography.footnote
                )
                Box(
                    Modifier
                        .size(width = step, height = 12.dp)
                        .background(PantrixTheme.colors.primary.color, PantrixTheme.shapes.xs)
                )
            }
        }
    }
}

/**
 * Aynı kart iki ölçekle. Kartın kendisi yalnızca ölçeğin adımlarını adıyla okur: iç boşluğu `lg`, satır arası `sm`,
 * düğmesinin önü `md`. Soldaki kütüphanenin kendi ölçeğindedir (`rememberPantrixSpacing()`); sağdaki tema iki adımı
 * değiştirir, `PantrixSpacing(sm = 12.dp, lg = 24.dp)`, ve kart başka bir şey yapmadan ferahlar.
 */
@DemoExample(DemoComponent.Spacing, "Kendi ölçeğin", uses = ["SpacedCard", "written"])
@Composable
internal fun SpacingOwnScale() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
    ) {
        PantrixTheme(spacing = rememberPantrixSpacing()) {
            SpacedCard(title = "Kütüphanenin ölçeği", tagKey = "library_scale")
        }
        PantrixTheme(spacing = PantrixSpacing(sm = 12.dp, lg = 24.dp)) {
            SpacedCard(title = "Kendi ölçeğin", tagKey = "own_scale")
        }
    }
}

/** Boşluklarını yalnızca temanın ölçeğinden okuyan bir kart. */
@Composable
private fun SpacedCard(
    title: String,
    tagKey: String
) {
    val spacing = PantrixTheme.spacing
    PantrixSurface(modifier = Modifier.width(220.dp), border = PantrixTheme.colors.divider) {
        Column(
            modifier = Modifier.padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            PantrixText(text = title, style = PantrixTheme.typography.title)
            PantrixText(
                text = "İç boşluk ${spacing.lg.written()}, satır arası ${spacing.sm.written()}",
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
            PantrixButton(
                text = "Aç",
                onClick = {},
                modifier = Modifier.padding(top = spacing.md),
                size = ButtonSize.Small,
                tagKey = tagKey
            )
        }
    }
}

/** Ölçeğin adımları adlarıyla, küçükten büyüğe. */
private fun spacingSteps(spacing: PantrixSpacing): List<Pair<String, Dp>> = listOf(
    "none" to spacing.none,
    "xs" to spacing.xs,
    "sm" to spacing.sm,
    "md" to spacing.md,
    "lg" to spacing.lg,
    "xl" to spacing.xl,
    "xxl" to spacing.xxl
)

/** Bir ölçü, en çok bir ondalıkla: `16dp`, yoğunluk ölçeklediyse `13.6dp`. */
private fun Dp.written(): String {
    val tenths = (value * 10).roundToInt()
    return if (tenths % 10 == 0) "${tenths / 10}dp" else "${tenths / 10}.${tenths % 10}dp"
}
