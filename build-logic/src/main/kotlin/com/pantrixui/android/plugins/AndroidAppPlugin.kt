package com.pantrixui.android.plugins

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import com.android.build.api.variant.HostTestBuilder
import com.pantrixui.android.plugins.publish.pantrixVersion
import com.pantrixui.android.plugins.publish.versionCodeOf
import com.pantrixui.android.plugins.utils.alias
import com.pantrixui.android.plugins.utils.debugImplementation
import com.pantrixui.android.plugins.utils.implementation
import com.pantrixui.android.plugins.utils.libs
import com.pantrixui.android.plugins.utils.stopOnFindings
import com.pantrixui.android.plugins.utils.testImplementation
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidExtension

/**
 * An app of the project, the demo or a sample's: an Android app with Compose, on Google's Compose alone, with the SDK
 * levels of the version catalogue.
 *
 * - **Version:** the library's ([pantrixVersion]), since an app of the project shows that library and goes out with it.
 *   Its code grows with it: 1.2.3 is 10203.
 * - **Tests:** as the library's ([AndroidComposePlugin]): Google's `runComposeUiTest` on Robolectric, with coroutines'
 *   test clock, drawn with Android's own renderer, and `java.nio` opened to it. The activity a test draws in comes from
 *   `ui-test-manifest` in the debug variant, and an app's `robolectric.properties` gives the API level and the window
 *   its tests run at.
 * - **Compose Preview:** AGP 9.5 makes a Compose Preview task (`generate<Variant>ComposePreviewRunfiles`) for every
 *   variant with Compose, with no switch to leave it out, and the task fails as it is created, and Android Studio's
 *   sync with it, unless the variant's unit tests are on and include the app's compiled Android resources. AGP turns
 *   the unit tests off for every build type but the tested one, release among them, so this plugin turns them on for
 *   each variant. They are on for that task alone and are run on the debug build: the activity a test draws in is not
 *   in the release one, as it should not be.
 */
class AndroidAppPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.alias(libs.plugins.androidApplication)
        pluginManager.alias(libs.plugins.composeCompiler)

        extensions.configure<ApplicationExtension> {
            compileSdk = libs.versions.android.compileSdk.get().toInt()
            compileSdkMinor = libs.versions.android.compileSdkMinor.get().toInt()
            defaultConfig {
                minSdk = libs.versions.android.minSdk.get().toInt()
                targetSdk = libs.versions.android.targetSdk.get().toInt()
                val version = pantrixVersion().get()
                versionName = version
                versionCode = versionCodeOf(version)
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
                unitTests.all { test ->
                    test.systemProperty(GRAPHICS_MODE, NATIVE)
                    test.jvmArgs(OPEN_NIO)
                }
            }
            lint {
                stopOnFindings()
            }
        }
        extensions.configure<ApplicationAndroidComponentsExtension> {
            beforeVariants { variant -> variant.hostTests[HostTestBuilder.UNIT_TEST_TYPE]?.enable = true }
        }
        tasks.withType<Test>().matching { it.name == RELEASE_TESTS }.configureEach { enabled = false }

        extensions.configure<KotlinAndroidExtension> {
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_21)
            }
        }

        dependencies {
            val bom = platform(libs.androidx.compose.bom)
            implementation(bom)
            debugImplementation(bom)
            testImplementation(bom)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.compose.foundation)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.compose.ui.tooling.preview)
            debugImplementation(libs.androidx.compose.ui.tooling)
            testImplementation(libs.junit)
            testImplementation(libs.kotlin.test)
            testImplementation(libs.kotlin.test.junit)
            testImplementation(libs.kotlinx.coroutines.test)
            testImplementation(libs.robolectric)
            testImplementation(libs.androidx.compose.ui.test.junit4)
            debugImplementation(libs.androidx.compose.ui.test.manifest)
        }
    }

    private companion object {
        const val GRAPHICS_MODE = "robolectric.graphicsMode"
        const val NATIVE = "NATIVE"
        const val RELEASE_TESTS = "testReleaseUnitTest"
        const val OPEN_NIO = "--add-opens=java.base/java.nio=ALL-UNNAMED"
    }
}
