package com.pantrixui.android.demo

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.demo.samples.SidebarAdaptive
import com.pantrixui.android.demo.theme.AppTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Sidebar sayfasının "Kendiliğinden daralır" örneği. Sayfanın içeriği sidebar'ın sütun olacağı genişliğe ulaşmaz;
 * örnek sidebar'ı genişliği seçilen bir kutuda çizer ki sütun da ray da görülebilsin.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SidebarSamplesTest {
    @Test
    fun the_adaptive_sidebar_is_a_column_in_the_wide_room_and_a_rail_in_the_narrow_one() =
        runSizedComposeUiTest(width = PAGE, height = HEIGHT) {
            setContent { AppTheme { Column { SidebarAdaptive() } } }

            fun sidebar(): Dp = onNodeWithTag("Sidebar_adaptive").getUnclippedBoundsInRoot().run { right - left }

            // Geniş kutu sayfaya sığmaz: yana kayar ve çubuğu çıkar. Sidebar kutunun genişliğine bakar, sütundur.
            assertEquals(COLUMN.dp, sidebar())
            onNodeWithTag(SCROLL_BAR).assertExists()
            onNodeWithTag("SegmentButton_room.Segment_narrow").performClick()
            // Rayın genişliği platformun kendi ölçüsüdür; sütunun yarısından dardır.
            assertTrue(sidebar() < COLUMN.dp / 2, "the rail is ${sidebar()} wide")
            onNodeWithTag(SCROLL_BAR).assertDoesNotExist()
            onNodeWithTag("SegmentButton_room.Segment_wide").performClick()
            assertEquals(COLUMN.dp, sidebar())
        }

    private companion object {
        /** Sayfanın genişliği: dar kutudan (700dp) geniş, geniş kutudan (1200dp) dar. */
        const val PAGE = 900
        const val HEIGHT = 700

        /** Kütüphanenin sütun genişliği (`SidebarStyle`), her platformda aynı. */
        const val COLUMN = 248
        const val SCROLL_BAR = "ScrollBar_adaptive"
    }
}
