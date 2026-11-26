package com.pantrixui.android.plugins

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import com.android.build.api.variant.HostTestBuilder
import com.pantrixui.android.plugins.utils.alias
import com.pantrixui.android.plugins.utils.debugImplementation
import com.pantrixui.android.plugins.utils.implementation
import com.pantrixui.android.plugins.utils.libs
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidExtension

/**
 * The demo app: an Android app with Compose, on Google's Compose alone, with the SDK levels of the version catalogue.
 *
 * AGP 9.5 makes a Compose Preview task (`generate<Variant>ComposePreviewRunfiles`) for every variant with Compose, with
 * no switch to leave it out, and the task fails as it is created, and Android Studio's sync with it, unless the
 * variant's unit tests are on and include the app's compiled Android resources. AGP turns the unit tests off for every
 * build type but the tested one, release among them, so this plugin turns them on for each variant.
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
            }
        }
        extensions.configure<ApplicationAndroidComponentsExtension> {
            beforeVariants { variant -> variant.hostTests[HostTestBuilder.UNIT_TEST_TYPE]?.enable = true }
        }

        extensions.configure<KotlinAndroidExtension> {
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_21)
            }
        }

        dependencies {
            implementation(platform(libs.androidx.compose.bom))
            debugImplementation(platform(libs.androidx.compose.bom))
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.compose.foundation)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.compose.ui.tooling.preview)
            debugImplementation(libs.androidx.compose.ui.tooling)
        }
    }
}
