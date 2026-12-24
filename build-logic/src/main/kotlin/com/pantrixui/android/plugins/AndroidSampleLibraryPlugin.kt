package com.pantrixui.android.plugins

import com.android.build.api.dsl.LibraryExtension
import com.pantrixui.android.plugins.utils.alias
import com.pantrixui.android.plugins.utils.libs
import com.pantrixui.android.plugins.utils.stopOnFindings
import com.pantrixui.android.plugins.utils.testImplementation
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidExtension

/**
 * A sample's shared code (`samples/<sample>/shared`): an Android library with Compose that the sample's app and the
 * demo depend on, and that is never published. Its tests run as the library's do ([AndroidComposePlugin]).
 *
 * It is the library's module without what a published library keeps: no explicit API, no tracked public API and no
 * size budget. The namespace is the module's own: a sample's name is not a package.
 */
class AndroidSampleLibraryPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.alias(libs.plugins.androidLibrary)

        extensions.configure<LibraryExtension> {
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
                // As in the library: lifecycle's own checks are built against an older lint.
                disable += "ObsoleteLintCustomCheck"
            }
        }

        extensions.configure<KotlinAndroidExtension> {
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_21)
            }
        }
        apply<AndroidComposePlugin>()

        dependencies {
            testImplementation(libs.junit)
            testImplementation(libs.kotlin.test)
            testImplementation(libs.kotlin.test.junit)
        }
    }
}
