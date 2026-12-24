package com.pantrixui.android.plugins

import com.android.build.api.dsl.LibraryExtension
import com.pantrixui.android.plugins.abi.AbiTasks
import com.pantrixui.android.plugins.size.BundleSizeTasks
import com.pantrixui.android.plugins.utils.alias
import com.pantrixui.android.plugins.utils.libraryNamespace
import com.pantrixui.android.plugins.utils.libs
import com.pantrixui.android.plugins.utils.stopOnFindings
import com.pantrixui.android.plugins.utils.testImplementation
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidExtension

/**
 * A module of the library: an Android library with its tests on the JVM and its public API tracked. A module with
 * composables adds `pantrix.android.compose` ([AndroidComposePlugin]); one with none, as `:ui:annotations`, does not,
 * since Compose's compiler stops on a module without Compose's runtime.
 *
 * - **Android:** the namespace from the module's name ([libraryNamespace]), `compileSdk` and `minSdk` from the version
 *   catalogue. Android lint stops the build on what it finds, `NewApi` among it: an API above `minSdk` is never called
 *   without a check.
 * - **Kotlin:** explicit API, because this is a published library and an accidentally public declaration is an
 *   accidental promise; JVM 21.
 * - **Public API:** `checkKotlinAbi` and `updateKotlinAbi`, with the dump in the module's `api/` ([AbiTasks]); the
 *   update first checks that a new parameter went last (`checkParameterOrder`). The parity check (`pantrix.parity`)
 *   compares the dump with Pantrix UI's Compose Multiplatform library's.
 * - **Size:** `checkBundleSize` and `updateBundleSize`, with the release AAR's budget in the module's
 *   `size-budget.txt` ([BundleSizeTasks]), run by hand.
 * - **Tests:** JUnit 4 with Kotlin's assertions; Android's resources are in the tests.
 */
class AndroidLibraryPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.alias(libs.plugins.androidLibrary)

        extensions.configure<LibraryExtension> {
            namespace = libraryNamespace
            compileSdk = libs.versions.android.compileSdk.get().toInt()
            compileSdkMinor = libs.versions.android.compileSdkMinor.get().toInt()
            defaultConfig {
                minSdk = libs.versions.android.minSdk.get().toInt()
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_21
                targetCompatibility = JavaVersion.VERSION_21
            }
            testOptions {
                unitTests.isIncludeAndroidResources = true
            }
            lint {
                stopOnFindings()
                checkDependencies = false
                // The checks a dependency brings for its own API, built against an older lint: lifecycle's, which
                // Compose and the activity bring, are skipped either way, and a library that asked for a newer
                // lifecycle to quiet them would force it on every app.
                disable += "ObsoleteLintCustomCheck"
            }
        }

        extensions.configure<KotlinAndroidExtension> {
            explicitApi()
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_21)
            }
        }
        AbiTasks.register(this)
        BundleSizeTasks.register(this)

        dependencies {
            testImplementation(libs.junit)
            testImplementation(libs.kotlin.test)
            testImplementation(libs.kotlin.test.junit)
        }
    }
}
