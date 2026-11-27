package com.pantrixui.android.mcp

import java.io.File
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * What the jar that runs by itself carries of licences: Pantrix UI Android's own, the licences of the code it bundles, each in
 * a place of its own, and the notice that names every bundled module with its version.
 */
class JarLicensesTest {
    private val jar = File(System.getProperty("pantrix.mcp.jar") ?: fail("The test is given no -Dpantrix.mcp.jar"))

    @Test
    fun the_jar_s_licence_is_pantrix_s_and_each_bundled_licence_stands_in_a_place_of_its_own() {
        ZipFile(jar).use { zip ->
            val licence = zip.text("META-INF/LICENSE")
            assertTrue(licence.trimStart().startsWith("Apache License"), licence.take(200))
            assertTrue("Version 2.0, January 2004" in licence)
            assertEquals(listOf("META-INF/LICENSE"), zip.names().filter { LICENSE.matches(it) })
            assertTrue("QOS.ch" in zip.text("META-INF/licenses/org.slf4j/slf4j-api/LICENSE.txt"))
            val sdk = zip.text("META-INF/licenses/io.modelcontextprotocol/kotlin-sdk/LICENSE")
            assertTrue("MIT License" in sdk && "Apache License" in sdk, sdk.take(200))
        }
    }

    @Test
    fun the_notice_lists_every_module_bundled_with_its_version_and_each_text_it_names_is_in_the_jar() {
        ZipFile(jar).use { zip ->
            val notice = zip.text("META-INF/THIRD-PARTY.md")
            val (written, inJar) = notice.split("\n## In this jar\n")
            val bundled = SPAN.findAll(inJar).map { it.groupValues[1] }.toList()
            assertTrue(bundled.any { it.startsWith("io.modelcontextprotocol:kotlin-sdk-server-jvm:") }, inJar)
            assertTrue(bundled.all { it.count { char -> char == ':' } == 2 }, inJar)
            val listed = SPAN.findAll(written).map { it.groupValues[1] }.toSet()
            assertEquals(emptyList(), bundled.map { it.substringBeforeLast(':') }.filter { it !in listed })
            val texts = listed.filter { it.startsWith("META-INF/licenses/") && !it.endsWith("/") }
            assertTrue("META-INF/licenses/io.modelcontextprotocol/kotlin-sdk/LICENSE" in texts, texts.toString())
            assertEquals(emptyList(), texts.filter { it !in zip.names() })
        }
    }

    private fun ZipFile.names(): List<String> = entries().asSequence().map { it.name }.toList()

    private fun ZipFile.text(name: String): String =
        getInputStream(getEntry(name) ?: fail("The jar has no $name")).use { it.readBytes().decodeToString() }

    private companion object {
        /** A licence or a notice of a jar, at its root or in its META-INF. */
        val LICENSE = Regex("""(META-INF/)?(LICENSE|LICENCE|NOTICE|COPYING)[^/]*""")

        val SPAN = Regex("""`([^`]+)`""")
    }
}
