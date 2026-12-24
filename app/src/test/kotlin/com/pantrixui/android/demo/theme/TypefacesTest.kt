package com.pantrixui.android.demo.theme

import android.content.Context
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.test.core.app.ApplicationProvider
import com.pantrixui.android.foundation.token.typography.PantrixFont
import com.pantrixui.android.foundation.token.typography.PantrixTypeface
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.awt.Font
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Bir ailenin listesi her dosyanın ağırlığını ve eğimini elle söyler; dosyanın kendisi başka bir şey olabilir. Compose
 * söylenene inanır: Poppins'in ExtraBold'u bir süre eğik bir dosyaydı ve düz diye çizildi. Bu test listeyi dosyaların
 * kendi adlarıyla karşılaştırır. Dosyadaki ağırlık sayısına bakılmaz: JetBrains Mono Bold'unki 558'dir.
 */
@RunWith(RobolectricTestRunner::class)
class TypefacesTest {
    @Test
    fun every_font_file_is_of_the_weight_and_the_slant_its_typeface_says() {
        val families = mapOf(
            "Plus Jakarta Sans" to PlusJakartaSans,
            "Poppins" to Poppins,
            "JetBrains Mono" to JetBrainsMono
        )
        families.forEach { (family, typeface) ->
            assertEquals(typeface.fonts.map { it.nameIn(family) }, typeface.namesOfItsFiles())
        }
    }

    /** Listenin söylediği fontun tam adı: "Poppins ExtraBold", "JetBrains Mono Italic". */
    private fun PantrixFont.nameIn(family: String): String {
        val slant = "Italic".takeIf { style == FontStyle.Italic }
        val weight = WEIGHTS.getValue(weight).takeUnless { slant != null && weight == FontWeight.Normal }
        return listOfNotNull(family, weight, slant).joinToString(" ")
    }

    /** Dosyaların kendi içlerinde yazan adları. */
    private fun PantrixTypeface.namesOfItsFiles(): List<String> {
        val resources = ApplicationProvider.getApplicationContext<Context>().resources
        return fonts.map { font ->
            resources.openRawResource(font.resource).use { file ->
                Font.createFont(Font.TRUETYPE_FONT, file).getFontName(Locale.ENGLISH)
            }
        }
    }

    private companion object {
        val WEIGHTS = mapOf(
            FontWeight.Thin to "Thin",
            FontWeight.ExtraLight to "ExtraLight",
            FontWeight.Light to "Light",
            FontWeight.Normal to "Regular",
            FontWeight.Medium to "Medium",
            FontWeight.SemiBold to "SemiBold",
            FontWeight.Bold to "Bold",
            FontWeight.ExtraBold to "ExtraBold",
            FontWeight.Black to "Black"
        )
    }
}
