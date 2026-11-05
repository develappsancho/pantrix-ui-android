package com.pantrixui.android.plugins.utils

import org.gradle.api.Project

/** The root of every package the library publishes: `com.pantrixui.android.foundation`, `….components`. */
internal const val PACKAGE_ROOT: String = "com.pantrixui.android"

/**
 * A library module's Android namespace, the package of its `R` class: the package root and the module's name, the
 * same as the module's Kotlin package (`:ui:foundation` -> `com.pantrixui.android.foundation`), so that a module needs
 * no wiring of its own.
 */
internal val Project.libraryNamespace: String
    get() = "$PACKAGE_ROOT.${name.replace("-", "")}"
