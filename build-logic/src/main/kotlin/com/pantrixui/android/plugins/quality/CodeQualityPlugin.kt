package com.pantrixui.android.plugins.quality

import org.gradle.api.Plugin
import org.gradle.api.Project

/** The checks every module of the library takes: detekt, ktlint, coverage and screenshot tests. */
class CodeQualityPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply(DetektSetupPlugin::class.java)
        pluginManager.apply(KotlinterSetupPlugin::class.java)
        pluginManager.apply(KoverSetupPlugin::class.java)
        pluginManager.apply(RoborazziSetupPlugin::class.java)
    }
}
