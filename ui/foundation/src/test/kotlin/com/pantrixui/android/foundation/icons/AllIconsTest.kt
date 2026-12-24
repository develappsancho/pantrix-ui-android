package com.pantrixui.android.foundation.icons

import androidx.compose.ui.graphics.vector.ImageVector
import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals

/** The list of every icon holds every icon, each once and by its own name. */
class AllIconsTest {
    @Test
    fun the_list_of_all_holds_every_icon_once() {
        val declared = PantrixIcons::class.java.methods
            .filter { it.returnType == ImageVector::class.java && it.parameterCount == 0 }
            .filter { Modifier.isPublic(it.modifiers) }
            .associate { it.name.removePrefix("get") to it.invoke(PantrixIcons) as ImageVector }
        assertEquals(declared.keys, declared.values.map { it.name }.toSet(), "An icon is called what its property is.")
        assertEquals(declared.keys.sorted(), PantrixIcons.all.map { it.name }.sorted())
    }
}
