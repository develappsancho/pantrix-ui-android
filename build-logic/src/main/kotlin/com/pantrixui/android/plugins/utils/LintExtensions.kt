package com.pantrixui.android.plugins.utils

import com.android.build.api.dsl.Lint

/**
 * Android lint as every module has it: what it finds stops the build, a warning as an error does.
 *
 * That a dependency has a newer version is told and stops nothing. Lint asks the repositories for it at every run, so a
 * build that has not changed would fail on the day another project makes a release.
 */
internal fun Lint.stopOnFindings() {
    abortOnError = true
    warningsAsErrors = true
    informational += setOf("NewerVersionAvailable", "GradleDependency", "AndroidGradlePluginVersion")
}
