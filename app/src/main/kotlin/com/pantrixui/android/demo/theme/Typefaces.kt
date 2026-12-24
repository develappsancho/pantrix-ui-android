package com.pantrixui.android.demo.theme

import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.pantrixui.android.demo.R
import com.pantrixui.android.foundation.token.typography.PantrixFont
import com.pantrixui.android.foundation.token.typography.PantrixTypeface

/**
 * Uygulamanın kendi dosyalarından Plus Jakarta Sans: yedi ağırlık, her biri ayrı bir dosya.
 *
 * Kütüphanenin kendi yazı tipi de Plus Jakarta Sans'tır, ama tek bir değişken fonttur ([PantrixTypeface.Default]).
 * Bu, bir uygulamanın kendi font dosyalarını nasıl söylediğinin örneğidir: dosyalar bir kez, burada sayılır; aile bu
 * listeden kurulur. Lisansı, SIL Open Font License 1.1, dosyaların yanında: `assets/licenses/plus_jakarta_sans_ofl.txt`.
 */
val PlusJakartaSans: PantrixTypeface = PantrixTypeface(
    PantrixFont(R.font.plusjakartasans_extralight, FontWeight.ExtraLight),
    PantrixFont(R.font.plusjakartasans_light, FontWeight.Light),
    PantrixFont(R.font.plusjakartasans_regular, FontWeight.Normal),
    PantrixFont(R.font.plusjakartasans_medium, FontWeight.Medium),
    PantrixFont(R.font.plusjakartasans_semibold, FontWeight.SemiBold),
    PantrixFont(R.font.plusjakartasans_bold, FontWeight.Bold),
    PantrixFont(R.font.plusjakartasans_extrabold, FontWeight.ExtraBold)
)

/**
 * Uygulamanın kendi dosyalarından Poppins: sekiz ağırlık, her biri ayrı bir dosya. Lisansı, SIL Open Font License 1.1,
 * dosyaların yanında: `assets/licenses/poppins_ofl.txt`.
 */
val Poppins: PantrixTypeface = PantrixTypeface(
    PantrixFont(R.font.poppins_thin, FontWeight.Thin),
    PantrixFont(R.font.poppins_light, FontWeight.Light),
    PantrixFont(R.font.poppins_regular, FontWeight.Normal),
    PantrixFont(R.font.poppins_medium, FontWeight.Medium),
    PantrixFont(R.font.poppins_semibold, FontWeight.SemiBold),
    PantrixFont(R.font.poppins_bold, FontWeight.Bold),
    PantrixFont(R.font.poppins_extra_bold, FontWeight.ExtraBold),
    PantrixFont(R.font.poppins_black, FontWeight.Black)
)

/**
 * Uygulamanın kendi dosyalarından JetBrains Mono: kodun yazı tipi, üç dosya. Temaya `codeTypeface` ile verilir; bir
 * cihazın eş aralıklı yazı tipi üreticiden üreticiye değişir, bu her birinde aynıdır. Yorumlar eğik dosyayla yazılır.
 * Lisansı, SIL Open Font License 1.1, dosyaların yanında: `assets/licenses/jetbrains_mono_ofl.txt`.
 */
val JetBrainsMono: PantrixTypeface = PantrixTypeface(
    PantrixFont(R.font.jetbrainsmono_regular, FontWeight.Normal),
    PantrixFont(R.font.jetbrainsmono_bold, FontWeight.Bold),
    PantrixFont(R.font.jetbrainsmono_italic, FontWeight.Normal, FontStyle.Italic)
)
