package com.pantrixui.android.plugins.quality

import com.pantrixui.android.plugins.utils.alias
import com.pantrixui.android.plugins.utils.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jmailen.gradle.kotlinter.KotlinterExtension
import org.jmailen.gradle.kotlinter.tasks.ConfigurableKtLintTask
import java.io.File

/**
 * ktlint through kotlinter: `lintKotlin` reports what `.editorconfig` forbids, a trailing comma for one, and
 * `formatKotlin` rewrites it.
 *
 * [CodeQualityPlugin] applies it to the library's modules along with the other checks; the demo applies it by itself as
 * `pantrix.lint`, so that no Kotlin file of the project goes unlinted. build-logic cannot apply a plugin it builds, and
 * sets kotlinter up the same way in its own build script.
 */
class KotlinterSetupPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.alias(libs.plugins.kotlinter)

        extensions.configure<KotlinterExtension> {
            reporters = arrayOf("checkstyle", "html")
        }

        tasks.withType<ConfigurableKtLintTask>().configureEach {
            val buildDirSegment = "${File.separator}build${File.separator}"
            exclude { it.file.absolutePath.contains(buildDirSegment) }
        }
    }
}
