package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.elevation.PantrixElevation
import com.pantrixui.android.foundation.token.elevation.rememberPantrixElevation

/**
 * Yükselti ölçeği: bir yüzeyin altındakinden ne kadar ayrıldığı, gölgesiyle. Bir kart, bir menü, bir dialog bu
 * ölçeğin bir adımında durur; uygulamanın kendi yüzeyi de adımını buradan alır.
 *
 * - **Adımlar.** `none` 0, `sm` 1, `md` 2, `lg` 4, `xl` 8dp. `PantrixTheme.elevation` en yakın temanın ölçeğidir.
 * - **Kendi ölçeğin.** `PantrixTheme(elevation = PantrixElevation(…))` adımları değiştirir; verilmeyen adım
 *   varsayılanındadır. `rememberPantrixElevation()` kütüphanenin kendi ölçeğidir.
 * - **Yoğunluk.** Yoğunluk gölgeleri ölçeklemez: sıkı bir ekran daha az havası olan bir ekrandır, gölgesi daha sığ
 *   olan değil.
 */
@DemoPage(DemoComponent.Elevation, api = ["PantrixElevation", "rememberPantrixElevation", "LocalPantrixElevation"])
internal object ElevationDemo

/** Ölçeğin beş adımı: her kare bir adımın yükseltisinde bir `PantrixSurface`'tir. */
@DemoExample(DemoComponent.Elevation, "Beş adım", uses = ["ElevationSwatch"])
@Composable
internal fun ElevationSteps() {
    val elevation = PantrixTheme.elevation
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
    ) {
        ElevationSwatch("none", elevation.none)
        ElevationSwatch("sm", elevation.sm)
        ElevationSwatch("md", elevation.md)
        ElevationSwatch("lg", elevation.lg)
        ElevationSwatch("xl", elevation.xl)
    }
}

/**
 * Aynı iki yüzey iki ölçekle. Yüzeyler yükseltilerini adıyla okur, `md` ve `xl`. Soldakiler kütüphanenin kendi
 * ölçeğindedir (`rememberPantrixElevation()`); sağdaki tema adımları iki katına çıkarır ve yüzeyler daha belirgin
 * ayrılır.
 */
@DemoExample(DemoComponent.Elevation, "Kendi ölçeğin", uses = ["ElevationSwatch"])
@Composable
internal fun ElevationOwnScale() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
    ) {
        PantrixTheme(elevation = rememberPantrixElevation()) {
            ElevationSwatch("md", PantrixTheme.elevation.md)
            ElevationSwatch("xl", PantrixTheme.elevation.xl)
        }
        PantrixTheme(elevation = PantrixElevation(sm = 2.dp, md = 4.dp, lg = 8.dp, xl = 16.dp)) {
            ElevationSwatch("md", PantrixTheme.elevation.md)
            ElevationSwatch("xl", PantrixTheme.elevation.xl)
        }
    }
}

/** Bir yükseltinin örneği: o yükseltide bir yüzey, içinde adımın adı ve ölçüsü. */
@Composable
private fun ElevationSwatch(
    name: String,
    elevation: Dp
) {
    PantrixSurface(modifier = Modifier.size(88.dp), elevation = elevation) {
        PantrixText(
            text = "$name\n${elevation.value.toInt()}dp",
            modifier = Modifier.align(Alignment.Center),
            style = PantrixTheme.typography.footnote
        )
    }
}
