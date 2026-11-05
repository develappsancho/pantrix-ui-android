package com.pantrixui.android.foundation.platform

import androidx.compose.ui.input.pointer.PointerIcon
import kotlin.test.Test
import kotlin.test.assertEquals

/** The resize pointers are the system's double arrows, across and up and down. */
class PantrixPointerIconsTest {
    @Test
    fun the_resize_pointers_are_the_system_s_double_arrows() {
        assertEquals(
            PointerIcon(android.view.PointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW),
            PantrixPointerIcons.ResizeHorizontal
        )
        assertEquals(
            PointerIcon(android.view.PointerIcon.TYPE_VERTICAL_DOUBLE_ARROW),
            PantrixPointerIcons.ResizeVertical
        )
    }
}
