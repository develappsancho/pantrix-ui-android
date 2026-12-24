package com.pantrixui.android.plugins.parity

import java.awt.image.BufferedImage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ImageParityTest {
    @Test
    fun `two images of the same pixels are the same`() {
        assertNull(ImageParity.compare(image(), image()))
    }

    @Test
    fun `images of other sizes differ by their size`() {
        assertEquals(ImageDifference.Size(4, 3, 4, 5), ImageParity.compare(image(), image(height = 5)))
    }

    @Test
    fun `pixels that differ are counted, and the box around them is told`() {
        val other = image().apply {
            setRGB(1, 0, RED)
            setRGB(2, 2, RED)
        }
        assertEquals(ImageDifference.Pixels(count = 2, left = 1, top = 0, right = 2, bottom = 2), ImageParity.compare(image(), other))
    }

    @Test
    fun `a difference fails unless a known one accounts for it, and a known one that accounts for none is stale`() {
        val pixels = ImageDifference.Pixels(1, 0, 0, 0, 0)
        val images = mapOf("PantrixLink.png" to pixels, "PantrixLinkDark.png" to pixels, "PantrixButton.png" to null)
        val none = ImageParity.report(images, KnownImageDifferences.parse(""))
        assertTrue(none.fails)
        assertEquals(1, none.same)
        assertEquals(setOf("PantrixLink.png", "PantrixLinkDark.png"), none.unknown.keys)

        val link = ImageParity.report(images, KnownImageDifferences.parse("PantrixLink*.png # Android underlines links"))
        assertFalse(link.fails)
        assertEquals(setOf("PantrixLink.png", "PantrixLinkDark.png"), link.known.keys)

        val stale = ImageParity.report(images, KnownImageDifferences.parse("PantrixChip.png # nothing differs in it"))
        assertTrue(stale.fails)
        assertEquals(listOf("PantrixChip.png # nothing differs in it"), stale.stale.map { it.line })
    }

    @Test
    fun `an image the other library has not is a difference`() {
        val report = ImageParity.report(mapOf("PantrixNew.png" to ImageDifference.Missing), KnownImageDifferences.parse(""))
        assertTrue(report.fails)
        assertTrue(report.text(":ui:components").contains("PantrixNew.png: not in the other library"))
    }

    @Test
    fun `an image that is not drawn here is a difference`() {
        val images = mapOf("PantrixBarUpright.png" to ImageDifference.NotHere, "PantrixBar.png" to null)
        val report = ImageParity.report(images, KnownImageDifferences.parse(""))
        assertTrue(report.fails)
        assertEquals(1, report.same)
        assertTrue(report.text(":ui:components").contains("PantrixBarUpright.png: in the other library, and not here"))
        val known = ImageParity.report(images, KnownImageDifferences.parse("PantrixBarUpright*.png # no upright bar"))
        assertFalse(known.fails)
    }

    @Test
    fun `a known difference says why`() {
        assertFailsWith<IllegalArgumentException> { KnownImageDifferences.parse("PantrixLink.png") }
        val known = KnownImageDifferences.parse("# a comment\n\nPantrixLink*.png # why")
        assertTrue(known.covers("PantrixLinkDark.png"))
        assertFalse(known.covers("PantrixButton.png"))
    }

    private fun image(
        width: Int = 4,
        height: Int = 3
    ): BufferedImage = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB).apply {
        for (y in 0 until height) for (x in 0 until width) setRGB(x, y, WHITE)
    }

    private companion object {
        const val WHITE = -0x1
        const val RED = -0x10000
    }
}
