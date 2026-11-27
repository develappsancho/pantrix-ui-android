package com.pantrixui.android.demo.samples

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.a11y.PantrixViewConfiguration
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.a11y.rememberFocusRingVisible
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndication
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Uygulamanın kendi kontrolü için erişilebilirlik yardımcıları: kütüphanenin bileşenlerinin kullandıkları.
 *
 * - **Odak halkası.** `Modifier.focusRing(interactionSource, shape, color, width)` öğenin çevresine halkayı çizer;
 *   `rememberFocusRingVisible(interactionSource)` halkanın o an görünüp görünmeyeceğini söyler: öğe odakta, üstünde bir
 *   modal yok ve tema halkayı yalnız klavyede gösteriyorsa odak klavyeden geldi.
 * - **Dokunma alanı.** `Modifier.minTouchTarget(min)` çizilene dokunmadan düzende en az `min` kadar yer ayırır:
 *   24dp'lik bir ikon 48dp'lik bir alanda basılır. Değeri temadan gelir, `PantrixTheme.platform.minTouchTarget`.
 * - **Compose'un payı.** Tema Compose'un dokunma payını kendi dokunma alanına uydurur: `PantrixViewConfiguration` onu
 *   `LocalViewConfiguration`'a verir.
 */
@DemoPage(
    DemoComponent.Accessibility,
    api = ["Modifier.focusRing", "rememberFocusRingVisible", "Modifier.minTouchTarget", "PantrixViewConfiguration"]
)
internal object AccessibilityDemo

/**
 * Kendi kontrolünün odak halkası ve dokunma alanı. Yıldız 24dp'liktir; `minTouchTarget` onu temanın dokunma alanında
 * basılır kılar. Halkayı `focusRing` çizer, temanın `focusRing` renginde ve temanın kalınlığında. Bağlı bir klavyede
 * Tab ile yıldıza gel: halka görünür ve alttaki satır `rememberFocusRingVisible`'ın söylediğini yazar; parmakla
 * basınca halka görünmez.
 */
@DemoExample(DemoComponent.Accessibility, "Kendi kontrolünün odağı ve dokunma alanı")
@Composable
internal fun AccessibilityOwnControl() {
    val interaction = remember { MutableInteractionSource() }
    var starred by remember { mutableStateOf(false) }
    val platform = PantrixTheme.platform
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .minTouchTarget(platform.minTouchTarget)
                .focusRing(
                    interactionSource = interaction,
                    shape = PantrixTheme.shapes.full,
                    color = PantrixTheme.colors.focusRing,
                    width = platform.focusRingWidth
                )
                .toggleable(
                    value = starred,
                    interactionSource = interaction,
                    indication = pantrixPressIndication(),
                    role = Role.Checkbox,
                    onValueChange = { starred = it }
                ),
            contentAlignment = Alignment.Center
        ) {
            PantrixIcon(
                imageVector = PantrixIcons.Star,
                contentDescription = if (starred) "Yıldızlı" else "Yıldızsız",
                size = 24.dp,
                tint = if (starred) PantrixTheme.colors.warning.color else PantrixTheme.colors.textSecondary
            )
        }
        PantrixText(
            text = "Halka görünüyor: ${if (rememberFocusRingVisible(interaction)) "evet" else "hayır"}",
            style = PantrixTheme.typography.footnote
        )
    }
}

/**
 * Compose bir dokunuşu, öğe küçükse çevresindeki payla da o öğeye verir; payı `LocalViewConfiguration` söyler. Tema bu
 * değeri kendi dokunma alanına uydurur: `PantrixViewConfiguration` Compose'un ayarını sarar ve en küçük dokunma
 * alanını temanınkiyle verir. Alttaki satır onu okur.
 */
@DemoExample(DemoComponent.Accessibility, "Compose'un dokunma payı")
@Composable
internal fun AccessibilityViewConfiguration() {
    val configuration = LocalViewConfiguration.current
    val target = configuration.minimumTouchTargetSize
    PantrixText(
        text = "Temanın ayarı mı: ${if (configuration is PantrixViewConfiguration) "evet" else "hayır"} · " +
            "en küçük dokunma alanı ${target.width.value.toInt()} × ${target.height.value.toInt()} dp",
        style = PantrixTheme.typography.footnote
    )
}
