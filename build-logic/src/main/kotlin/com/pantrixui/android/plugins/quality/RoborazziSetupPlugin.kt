package com.pantrixui.android.plugins.quality

import com.pantrixui.android.plugins.utils.alias
import com.pantrixui.android.plugins.utils.libs
import com.pantrixui.android.plugins.utils.testImplementation
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

/**
 * Screenshot tests with Roborazzi, on Robolectric's JVM, where Android's own renderer draws: `recordRoborazziDebug`
 * writes the images, `verifyRoborazziDebug` compares with them.
 *
 * The images live in the module, under `screenshots/`, light and dark, each scene named as the Compose Multiplatform
 * library names it, so that the parity check can lay one beside the other (docs/JETPACK_COMPOSE_LIBRARY.md, 6).
 */
class RoborazziSetupPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.alias(libs.plugins.roborazzi)

        extensions.configure<RoborazziExtension> {
            outputDir.set(layout.projectDirectory.dir(SCREENSHOTS_DIR))
        }

        dependencies {
            testImplementation(libs.roborazzi)
            testImplementation(libs.roborazzi.compose)
        }

        // A file name given to captureRoboImage lands in the output directory; left to its default, the JVM puts it in
        // the module itself, beside build.gradle.kts.
        tasks.withType<Test>().configureEach {
            systemProperty(FILE_PATH_STRATEGY, FILE_PATH_STRATEGY_OUTPUT_DIR)
        }
    }

    private companion object {
        const val SCREENSHOTS_DIR = "screenshots"
        const val FILE_PATH_STRATEGY = "roborazzi.record.filePathStrategy"
        const val FILE_PATH_STRATEGY_OUTPUT_DIR = "relativePathFromRoborazziContextOutputDirectory"
    }
}
