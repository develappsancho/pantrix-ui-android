package com.pantrixui.android.plugins

import com.android.build.api.dsl.LibraryExtension
import com.pantrixui.android.plugins.abi.AbiTasks
import com.pantrixui.android.plugins.utils.alias
import com.pantrixui.android.plugins.utils.debugImplementation
import com.pantrixui.android.plugins.utils.implementation
import com.pantrixui.android.plugins.utils.libraryNamespace
import com.pantrixui.android.plugins.utils.libs
import com.pantrixui.android.plugins.utils.testImplementation
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidExtension

/**
 * A module of the library: an Android library with Compose, on Google's Compose alone, with its tests on Robolectric's
 * JVM and its public API tracked.
 *
 * - **Android:** the namespace from the module's name ([libraryNamespace]), `compileSdk` and `minSdk` from the version
 *   catalogue. Android lint stops the build on what it finds, `NewApi` among it: an API above `minSdk` is never called
 *   without a check.
 * - **Kotlin:** explicit API, because this is a published library and an accidentally public declaration is an
 *   accidental promise; JVM 21.
 * - **Public API:** `checkKotlinAbi` and `updateKotlinAbi`, with the dump in the module's `api/` ([AbiTasks]). The
 *   parity check (`pantrix.parity`) compares it with Pantrix UI's Compose Multiplatform library's.
 * - **Tests:** JUnit 4 on Robolectric, with Google's `runComposeUiTest`; Android's resources are in the tests, and the
 *   activity a test draws in comes from `ui-test-manifest` in the debug variant, the one the tests run on.
 */
class AndroidLibraryPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.alias(libs.plugins.androidLibrary)
        pluginManager.alias(libs.plugins.composeCompiler)

        extensions.configure<LibraryExtension> {
            namespace = libraryNamespace
            compileSdk = libs.versions.android.compileSdk.get().toInt()
            defaultConfig {
                minSdk = libs.versions.android.minSdk.get().toInt()
            }
            buildFeatures {
                compose = true
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_21
                targetCompatibility = JavaVersion.VERSION_21
            }
            testOptions {
                unitTests.isIncludeAndroidResources = true
            }
            lint {
                abortOnError = true
                warningsAsErrors = true
                checkDependencies = false
            }
        }

        extensions.configure<KotlinAndroidExtension> {
            explicitApi()
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_21)
            }
        }
        AbiTasks.register(this)

        dependencies {
            val bom = platform(libs.androidx.compose.bom)
            implementation(bom)
            testImplementation(bom)
            debugImplementation(bom)
            testImplementation(libs.junit)
            testImplementation(libs.kotlin.test)
            testImplementation(libs.kotlinx.coroutines.test)
            testImplementation(libs.robolectric)
            testImplementation(libs.androidx.compose.ui.test.junit4)
            debugImplementation(libs.androidx.compose.ui.test.manifest)
        }
    }
}
