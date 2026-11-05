package com.pantrixui.android.plugins.size

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BundleSizeTest {
    @Test
    fun `a budget is the size and its headroom, in whole bytes`() {
        assertEquals(110_000, BundleSize.budgetFor(100_000, BundleSize.HEADROOM))
        assertEquals(1_100, BundleSize.budgetFor(1_000, 1.1))
    }

    @Test
    fun `a budget file is read back as the number it was written with`() {
        val text = BundleSize.budgetFile(":ui:foundation", 123_456, BundleSize.HEADROOM)
        assertEquals(123_456, BundleSize.readBudget(text))
        assertTrue("10 percent more" in text, text)
        assertTrue(text.lines().first().startsWith("#"), text)
    }

    @Test
    fun `a file without a number holds no budget`() {
        assertNull(BundleSize.readBudget("# only words\n\n"))
        assertNull(BundleSize.readBudget("# words\nnot a number\n"))
    }

    @Test
    fun `an overrun is said in bytes below a kilobyte and in kilobytes above`() {
        assertEquals("100 bytes", BundleSize.amount(100))
        assertEquals("2.0 KB", BundleSize.amount(2_048))
        val outgrown = BundleSize.outgrown(":ui:foundation", 2_148, 2_048, "ui/foundation/size-budget.txt")
        assertTrue("2.1 KB, past its 2.0 KB budget by 100 bytes" in outgrown, outgrown)
    }
}
