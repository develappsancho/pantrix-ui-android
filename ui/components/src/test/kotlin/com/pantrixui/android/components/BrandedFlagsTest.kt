package com.pantrixui.android.components

import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.container.card.CardStyle
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerStyle
import com.pantrixui.android.components.elements.chip.ChipStyle
import com.pantrixui.android.components.elements.switchbutton.SwitchStyle
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.components.navigation.navigationbar.NavigationBarStyle
import com.pantrixui.android.components.navigation.navigationrail.NavigationRailStyle
import com.pantrixui.android.components.navigation.sidebar.SidebarStyle
import com.pantrixui.android.components.overlay.menu.MenuStyle
import com.pantrixui.android.components.overlay.tooltip.TooltipStyle
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import java.io.File
import java.lang.reflect.Method
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** A brand sets what a style turns on or off, and how long it waits, as it sets the style's sizes. */
class BrandedFlagsTest {
    @Test
    fun every_flag_and_time_of_a_style_is_the_brand_s_to_set() {
        KEYS.forEach { key ->
            val fields = key.preset.javaClass.methods.filter { it.isFlag() || it.isTime() }
            assertEquals(true, fields.isNotEmpty(), "${key.name} has no flag and no time")
            fields.forEach { field ->
                val path = "${key.name}.${field.field()}"
                listOf(true, false).forEachIndexed { index, on ->
                    val brand = if (field.isFlag()) {
                        ComponentTokenOverrides(flags = mapOf(path to on))
                    } else {
                        ComponentTokenOverrides(millis = mapOf(path to index))
                    }
                    val told = requireNotNull(key.brandOverride(brand)) { "$path is not read" }
                    assertEquals(if (field.isFlag()) on else index, field.invoke(told), path)
                }
            }
            assertNull(key.brandOverride(ComponentTokenOverrides(flags = mapOf("other.divider" to true))))
        }
    }

    /** A style that gets a flag or a time is in the list above: the sources say which have one. */
    @Test
    fun the_styles_with_a_flag_or_a_time_are_all_looked_at() {
        val sources = File("src/main/kotlin/com/pantrixui/android/components").walkTopDown()
        val found = sources.filter { it.name.endsWith("Style.kt") }
            .flatMap { file ->
                val text = file.readText()
                val named = Regex("""PantrixStyleKey<\w+>\("(\w+)"\)""").find(text)?.groupValues?.get(1)
                val flagged = Regex("""public val \w+: (Boolean|Int)\?""").containsMatchIn(text)
                listOfNotNull(named.takeIf { flagged })
            }
        assertEquals(found.toSortedSet(), KEYS.map { it.name }.toSortedSet())
    }

    private fun Method.isFlag(): Boolean = isGetter() && returnType == Boolean::class.javaObjectType

    private fun Method.isTime(): Boolean = isGetter() && returnType == Int::class.javaObjectType

    private fun Method.isGetter(): Boolean = name.startsWith("get") && parameterCount == 0

    private fun Method.field(): String = name.removePrefix("get").replaceFirstChar(Char::lowercase)

    private companion object {
        val KEYS: List<PantrixStyleKey<*>> = listOf(
            CardStyle,
            ChartStyle,
            ChipStyle,
            ElasticDatePickerStyle,
            FilledTextFieldStyle,
            MenuStyle,
            NavigationBarStyle,
            NavigationRailStyle,
            SidebarStyle,
            SwitchStyle,
            TooltipStyle
        )
    }
}
