package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.platform.LocalPantrixHaptics
import com.pantrixui.android.foundation.platform.PantrixHaptics
import com.pantrixui.android.foundation.platform.rememberPlatformHaptics
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Dokunsal geri bildirim: bir bileşen titreşim deseni değil, ne söylediğini ister: bir seçim, açılan ya da kapanan bir
 * anahtar, bir başarı, bir hata. Android o anlamın kendi desenini çalar.
 *
 * - **Anlamlar.** `HapticType` söylenenin adıdır: `Selection`, `ToggleOn`, `ToggleOff`, `Success`, `Warning`, `Error`,
 *   `Impact`, `LongPress`, `KeyPress`: sonuncusu uygulamanın kendi çizdiği bir klavyenin tuşudur.
 * - **Cihazın desenleri.** `rememberPlatformHaptics()` cihazın kendi titreşimidir: her anlam Android'in kendi
 *   desenini çalar. Bir test ya da önizleme hiçbir şey çalmayanı alır (`PantrixHaptics.NoOp`).
 * - **Temanın.** `PantrixTheme(haptics = …)` bileşenlerin dokunsallarını başka bir yere verir: bir ayardan kapatmak ya
 *   da bir testte saymak için. `PantrixTheme.haptics` en yakın temanınkidir.
 */
@DemoPage(
    DemoComponent.Haptics,
    api = ["PantrixHaptics", "HapticType", "rememberPlatformHaptics", "LocalPantrixHaptics"]
)
internal object HapticsDemo

/**
 * Bileşenlerin istediği dokunsallar. İçteki tema cihazın desenlerini çalan ama önce adını yazan bir `PantrixHaptics`
 * alır: anahtarı ve onay kutusunu değiştir, alttaki satır bileşenin ne istediğini söyler ve cihaz titrer.
 */
@DemoExample(DemoComponent.Haptics, "Bileşenlerin dokunsalları")
@Composable
internal fun HapticsOfComponents() {
    var last by remember { mutableStateOf<HapticType?>(null) }
    var notify by remember { mutableStateOf(true) }
    var agreed by remember { mutableStateOf(false) }
    val device = rememberPlatformHaptics()
    val telling = remember(device) {
        PantrixHaptics { type ->
            last = type
            device.perform(type)
        }
    }
    PantrixTheme(haptics = telling) {
        PantrixSwitchButton(
            checked = notify,
            onCheckedChange = { notify = it },
            label = "Bildirimler",
            tagKey = "haptic_notify"
        )
        PantrixCheckbox(
            checked = agreed,
            onCheckedChange = { agreed = it },
            label = "Koşulları kabul ediyorum",
            tagKey = "haptic_agree"
        )
    }
    PantrixText(
        text = "Son dokunsal: ${last?.name ?: "yok"}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * Uygulamanın kendi dokunsalı: bir iş bittiğinde ya da bir hata olduğunda uygulama da aynı yerden ister,
 * `LocalPantrixHaptics.current.perform(…)`. Her düğme kendi anlamının desenini çalar.
 */
@DemoExample(DemoComponent.Haptics, "Uygulamanın kendi dokunsalı")
@Composable
internal fun HapticsOfTheApp() {
    val haptics = LocalPantrixHaptics.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        HapticType.entries.forEach { type ->
            PantrixButton(
                text = type.name,
                onClick = { haptics.perform(type) },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Small,
                tagKey = "haptic_${type.name.lowercase()}"
            )
        }
    }
}
