package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.tag.TagSizeStyle
import com.pantrixui.android.components.data.tag.TagStyle
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.PantrixIconSizes
import com.pantrixui.android.foundation.token.iconsize.rememberPantrixIconSizes
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import kotlin.math.roundToInt

/**
 * İkon boyutu ölçeği: ikonlar bu beş adımda çizilir, bir ekranın kendi çizdikleri de bileşenlerin kendileri de.
 * Bileşenler ikonlarını stillerindeki bir adımla (`IconSizeRole`) ister; tema ölçeği değiştirince hepsi onu izler.
 *
 * - **Adımlar.** `xs` 12, `sm` 14, `md` 16, `lg` 20, `xl` 24dp. `PantrixTheme.iconSizes` en yakın temanın ölçeğidir;
 *   boyutu verilmeyen bir ikon `xl`'dedir.
 * - **Yoğunluk.** Yoğunluk ölçeği değiştirmez: ikon, yazı gibi, bir kontrolün söylediğinin parçasıdır; daha sıkı bir
 *   düzen isteyen daha küçük ikon istememiştir.
 * - **Adım ya da sabit.** Bir stilin ikonu bir adımdır (`IconSizeRole.Medium`) ya da ölçeğin dışında sabit bir boyuttur
 *   (`IconSizeSpec.Fixed(28.dp)`); `toDp()` onu en yakın temanın ölçeğinde okur.
 * - **Kendi ölçeğin.** `PantrixTheme(iconSizes = PantrixIconSizes(…))` adımların bir kısmını ya da hepsini değiştirir;
 *   verilmeyen adım varsayılanındadır. `rememberPantrixIconSizes()` kütüphanenin kendi ölçeğidir.
 */
@DemoPage(
    DemoComponent.IconSizes,
    api = [
        "PantrixIconSizes",
        "rememberPantrixIconSizes",
        "LocalPantrixIconSizes",
        "IconSizeSpec",
        "IconSizeRole",
        "IconSizeSpec.takeOrElse",
        "IconSizeSpec.toDp"
    ]
)
internal object IconSizesDemo

/**
 * Ölçeğin beş adımı, temanın verdiği gibi: her ikon bir adımın boyutundadır. Boyutu verilmeyen bir ikon en büyük
 * adımdadır, `xl`.
 */
@DemoExample(DemoComponent.IconSizes, "Beş adım", uses = ["iconSteps", "written"])
@Composable
internal fun IconSizeSteps() {
    val sizes = PantrixTheme.iconSizes
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        iconSteps(sizes).forEach { (name, size) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
            ) {
                PantrixText(
                    text = "$name · ${size.written()}",
                    modifier = Modifier.width(88.dp),
                    style = PantrixTheme.typography.footnote
                )
                PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, size = size)
            }
        }
    }
}

/**
 * Aynı bileşenler iki ölçekle. Hiçbirine boyut verilmedi: ikon kendi stilinin adımında (`xl`), etiket `sm`'de, küçük
 * ikon düğmesi `lg`'de çizilir. Soldaki kütüphanenin kendi ölçeğindedir (`rememberPantrixIconSizes()`); sağdaki tema üç
 * adımı büyütür, `PantrixIconSizes(sm = 16.dp, lg = 24.dp, xl = 28.dp)`, ve bileşenler başka bir şey yapmadan büyür.
 */
@DemoExample(DemoComponent.IconSizes, "Kendi ölçeğin", uses = ["ScaledParts"])
@Composable
internal fun IconSizesOwnScale() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
    ) {
        PantrixTheme(iconSizes = rememberPantrixIconSizes()) {
            ScaledParts(title = "Kütüphanenin ölçeği", tagKey = "library_scale")
        }
        PantrixTheme(iconSizes = PantrixIconSizes(sm = 16.dp, lg = 24.dp, xl = 28.dp)) {
            ScaledParts(title = "Kendi ölçeğin", tagKey = "own_scale")
        }
    }
}

/** İkonlarını yalnızca temanın ölçeğinden okuyan üç bileşen. */
@Composable
private fun ScaledParts(
    title: String,
    tagKey: String
) {
    PantrixSurface(modifier = Modifier.width(220.dp), border = PantrixTheme.colors.divider) {
        Column(
            modifier = Modifier.padding(PantrixTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        ) {
            PantrixText(text = title, style = PantrixTheme.typography.title)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
            ) {
                PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null)
                PantrixTag(text = "Yeni", icon = PantrixIcons.Star)
                PantrixIconButton(
                    imageVector = PantrixIcons.Star,
                    contentDescription = "Yıldızla",
                    onClick = {},
                    size = ButtonSize.Small,
                    tagKey = tagKey
                )
            }
        }
    }
}

/**
 * Bir stilin ikonu bir adımdır ya da sabit bir boyuttur. İlk etiketin stili ikonunu `md` adımında ister, ikincisi
 * ölçeğin dışında 18dp'de; ekranın kendi ikonu `IconSizeRole.Large.toDp()` ile temanın `lg`'sini okur. Stilin vermediği
 * boyut `IconSizeSpec.Unspecified`'dır: `takeOrElse` onun yerine bir başkasını koyar.
 */
@DemoExample(DemoComponent.IconSizes, "Adım ya da sabit")
@Composable
internal fun IconSizesStepOrFixed() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        val step = TagStyle(medium = TagSizeStyle(iconSize = IconSizeRole.Medium))
        ProvidePantrixStyles(pantrixStyles(TagStyle.override(step))) {
            PantrixTag(text = "Adım", icon = PantrixIcons.Star)
        }
        val fixed = TagStyle(medium = TagSizeStyle(iconSize = IconSizeSpec.Fixed(18.dp)))
        ProvidePantrixStyles(pantrixStyles(TagStyle.override(fixed))) {
            PantrixTag(text = "Sabit", icon = PantrixIcons.Star)
        }
        PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, size = IconSizeRole.Large.toDp())
        val asked = IconSizeSpec.Unspecified.takeOrElse { IconSizeRole.Small }
        PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, size = asked.toDp())
    }
}

/** Ölçeğin adımları adlarıyla, küçükten büyüğe. */
private fun iconSteps(sizes: PantrixIconSizes): List<Pair<String, Dp>> = listOf(
    "xs" to sizes.xs,
    "sm" to sizes.sm,
    "md" to sizes.md,
    "lg" to sizes.lg,
    "xl" to sizes.xl
)

/** Bir ölçü, en çok bir ondalıkla: `16dp`. */
private fun Dp.written(): String {
    val tenths = (value * 10).roundToInt()
    return if (tenths % 10 == 0) "${tenths / 10}dp" else "${tenths / 10}.${tenths % 10}dp"
}
