package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.rememberPantrixShapes
import com.pantrixui.android.foundation.token.style.toShape

/**
 * Şekil ölçeği: köşelerin ne kadar yuvarlak olduğu, kareden tam yuvarlağa. Bir bileşenin stili bir şekil değil, ölçeğin
 * bir adımını söyler (`ShapeRole`); adımın ne kadar yuvarlak olduğunu marka verir.
 *
 * - **Adımlar.** `xs` 2, `sm` 4, `md` 8, `lg` 12, `xl` 16dp; iki uç, `none` (kare) ve `full` (tam yuvarlak), her
 *   markada aynıdır. `PantrixTheme.shapes` en yakın temanın ölçeğidir.
 * - **Hazır ölçekler.** `PantrixShapes.Sharp` her adımı kareler, `PantrixShapes.Pill` her adımı tam yuvarlak yapar.
 *   `rememberPantrixShapes()` kütüphanenin kendi ölçeğidir.
 * - **Rol ve şekil.** `ShapeRole` ölçeğin bir adımıdır; `ShapeSpec.Fixed` ölçeğe uymayan tek bir şekildir. İkisi de bir
 *   `ShapeSpec`'tir ve `toShape()` onu en yakın temanın ölçeğinde bir `Shape`'e çevirir.
 */
@DemoPage(
    DemoComponent.Shapes,
    api = ["PantrixShapes", "ShapeRole", "ShapeSpec", "ShapeSpec.toShape", "rememberPantrixShapes", "LocalPantrixShapes"]
)
internal object ShapesDemo

/** Ölçeğin yedi şekli, temanın verdiği gibi: iki ucun arasında markanın beş adımı. */
@DemoExample(DemoComponent.Shapes, "Ölçek", uses = ["ShapeSwatch"])
@Composable
internal fun ShapesScale() {
    val shapes = PantrixTheme.shapes
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        ShapeSwatch("none", shapes.none)
        ShapeSwatch("xs", shapes.xs)
        ShapeSwatch("sm", shapes.sm)
        ShapeSwatch("md", shapes.md)
        ShapeSwatch("lg", shapes.lg)
        ShapeSwatch("xl", shapes.xl)
        ShapeSwatch("full", shapes.full)
    }
}

/**
 * Aynı üç bileşen üç ölçekle: kütüphanenin kendisi (`rememberPantrixShapes()`), `PantrixShapes.Sharp` ve
 * `PantrixShapes.Pill`. Bileşenler bir şekil almadı: her biri stilinin söylediği adımı temanın ölçeğinden okur. Kart,
 * metin alanı ve etiket bu yüzden markayla birlikte köşelerini değiştirir.
 */
@DemoExample(DemoComponent.Shapes, "Keskin ve hap", uses = ["ShapedParts"])
@Composable
internal fun ShapesPresets() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
    ) {
        PantrixTheme(shapes = rememberPantrixShapes()) { ShapedParts("Varsayılan", "default") }
        PantrixTheme(shapes = PantrixShapes.Sharp) { ShapedParts("Sharp", "sharp") }
        PantrixTheme(shapes = PantrixShapes.Pill) { ShapedParts("Pill", "pill") }
    }
}

/**
 * Uygulamanın kendi kutusu da ölçekten şekil alır. Bir `ShapeRole` adımın adıdır: `ShapeRole.Large.toShape()` en yakın
 * temanın `lg`'sidir ve marka değişince o da değişir. Ölçeğe uymayan bir şekil `ShapeSpec.Fixed` ile verilir: burada
 * köşeleri kesik bir bilet, her markada aynı. İkisi de bir `ShapeSpec`'tir: bir bileşenin stiline de böyle verilir.
 */
@DemoExample(DemoComponent.Shapes, "Bir rolün ve sabit bir şeklin", uses = ["TICKET"])
@Composable
internal fun ShapesRoleAndFixed() {
    val roles: List<Pair<String, ShapeSpec>> = listOf("ShapeRole.Large" to ShapeRole.Large, "ShapeSpec.Fixed" to TICKET)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        roles.forEach { (name, spec) ->
            Box(
                modifier = Modifier
                    .size(width = 160.dp, height = 72.dp)
                    .background(PantrixTheme.colors.info.container, spec.toShape()),
                contentAlignment = Alignment.Center
            ) {
                PantrixText(
                    text = name,
                    style = PantrixTheme.typography.footnote,
                    color = PantrixTheme.colors.info.onContainer
                )
            }
        }
    }
}

/** Bir şeklin örneği: o şekilde dolu bir kare ve adı. */
@Composable
private fun ShapeSwatch(
    name: String,
    shape: Shape
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
    ) {
        Box(Modifier.size(56.dp).background(PantrixTheme.colors.primary.container, shape))
        PantrixText(text = name, style = PantrixTheme.typography.footnote)
    }
}

/** Şekillerini temanın ölçeğinden alan bir kart, bir metin alanı ve bir etiket. */
@Composable
private fun ShapedParts(
    title: String,
    tagKey: String
) {
    PantrixCard(modifier = Modifier.width(200.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixText(text = title, style = PantrixTheme.typography.title)
            PantrixTextField(
                state = rememberTextFieldState(),
                modifier = Modifier.fillMaxWidth(),
                placeholder = "Ara",
                contentDescription = "Ara",
                tagKey = tagKey
            )
            PantrixTag(text = "Yeni", tagKey = tagKey)
        }
    }
}

/** Köşeleri kesik bir bilet: ölçeğe uymayan, her markada aynı bir şekil. */
private val TICKET: ShapeSpec = ShapeSpec.Fixed(CutCornerShape(12.dp))
