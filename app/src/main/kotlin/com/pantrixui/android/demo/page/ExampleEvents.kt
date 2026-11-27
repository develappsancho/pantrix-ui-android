package com.pantrixui.android.demo.page

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Bir örneğin, olan biteni kartına bildirdiği yer: basılan düğme, seçilen satır, kapanan dialog. Kart en son
 * bildirileni örneğin altında, "Son olay" satırında yazar.
 *
 * ```
 * val report = LocalExampleEvents.current
 * PantrixButton(text = "Kaydet", onClick = { report("Kaydet'e basıldı") })
 * ```
 *
 * Satır örneğin değil kartındır: her örnek kendi durumunu tutup kendi satırını çizmez, yalnızca ne olduğunu söyler.
 * Kodunda bunu çağıran bir örneğin kartında satır baştan durur ve bir şey bildirilene kadar "henüz yok" yazar.
 * Kartın dışında, bir testte tek başına çizilen bir örnekte bildirilen bir yere yazılmaz.
 */
internal val LocalExampleEvents: ProvidableCompositionLocal<(String) -> Unit> = staticCompositionLocalOf { {} }
