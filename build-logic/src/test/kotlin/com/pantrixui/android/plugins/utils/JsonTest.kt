package com.pantrixui.android.plugins.utils

import kotlin.test.Test
import kotlin.test.assertEquals

/** The JSON the build writes: its fields in the order they were put, and its strings escaped as JSON says. */
class JsonTest {
    @Test
    fun an_object_keeps_its_order_and_writes_each_field_on_a_line() {
        val json = jsonObject {
            put("name", "Pantrix UI")
            put("count", 2)
            putStrings("tags", listOf("Button", "Sheet"))
            putStrings("none", emptyList())
            put("composable", true)
        }
        assertEquals(
            """
            {
              "name": "Pantrix UI",
              "count": 2,
              "tags": [
                "Button",
                "Sheet"
              ],
              "none": [],
              "composable": true
            }

            """.trimIndent(),
            json.text()
        )
    }

    @Test
    fun what_says_nothing_is_left_out() {
        val json = jsonObject {
            putIfAny("empty", "")
            putIfAny("missing", null as String?)
            putIfAny("false", false)
            putStringsIfAny("none", emptyList())
            putObjectsIfAny("objects", emptyList<String>()) { jsonObject {} }
        }
        assertEquals("{}\n", json.text())
    }

    @Test
    fun a_string_escapes_its_quotes_its_backslashes_and_its_control_characters() {
        val text = "say \"hi\"\\\n\t" + Char(1) + "ü…"
        assertEquals("{\n  \"text\": \"say \\\"hi\\\"\\\\\\n\\t\\u0001ü…\"\n}\n", jsonObject { put("text", text) }.text())
    }
}
