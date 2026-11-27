package com.pantrixui.android.demo.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.demo.shell.LocalDemoDarkTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixPalette

/**
 * Örneklerde "uygulamanın kendi rengi": temanın hiçbir rolünde olmayan bir mor. Bir bileşene `colors` verildiğinde
 * neyin değiştiğini göstermek içindir; temanın bir rolü verilseydi, renk bileşenin tonundan mı yoksa parametreden mi
 * geldi, anlaşılmazdı.
 *
 * Basamakları temanın kendi rollerininkiyle aynıdır: açık temada 600 ve üstünde beyaz, koyu temada 400 ve üstünde
 * 950. Böylece renk iki temada da zeminden ayrılır ve üstündeki yazı okunur. Uygulamanın temasına bakar
 * ([LocalDemoDarkTheme]): "Ayarlar"da tema değişince o da değişir.
 */
@Composable
@ReadOnlyComposable
fun ownColors(): PantrixColor = if (LocalDemoDarkTheme.current) DarkOwnColors else LightOwnColors

private val LightOwnColors = PantrixColor(
    color = PantrixPalette.Violet.shade600,
    onColor = Color.White,
    container = PantrixPalette.Violet.shade100,
    onContainer = PantrixPalette.Violet.shade900
)

private val DarkOwnColors = PantrixColor(
    color = PantrixPalette.Violet.shade400,
    onColor = PantrixPalette.Violet.shade950,
    container = PantrixPalette.Violet.shade900,
    onContainer = PantrixPalette.Violet.shade100
)
