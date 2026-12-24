package com.pantrixui.android.plugins.release

import com.pantrixui.android.plugins.publish.versionCodeOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class VersionCodeTest {
    @Test
    fun a_later_version_has_a_larger_code() {
        val versions = listOf("1.0.0", "1.0.1", "1.0.12", "1.1.0", "1.12.0", "2.0.0")
        assertEquals(listOf(10_000, 10_001, 10_012, 10_100, 11_200, 20_000), versions.map(::versionCodeOf))
        assertEquals(versionCodeOf("1.1.0"), versionCodeOf("1.1.0-SNAPSHOT"))
    }

    @Test
    fun a_version_without_its_three_parts_or_with_one_too_large_is_turned_down() {
        listOf("1.0", "1.0.0.1", "1.100.0").forEach { version ->
            assertFailsWith<IllegalArgumentException> { versionCodeOf(version) }
        }
    }
}
