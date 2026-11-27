package com.pantrixui.android.plugins.democatalog

import com.android.build.api.variant.AndroidComponentsExtension
import com.pantrixui.android.plugins.quality.LineCoverage
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * The sample app's catalogue, written from sources at every build (`generateDemoCatalog`).
 *
 * The app shows, for each component, examples with their code and the component's parameters with what the library
 * says of them. Neither is typed into the app: [GenerateDemoCatalogTask] reads the examples' code from the
 * composables the app draws and the parameters from the library's own sources, and writes Kotlin that every variant
 * of the app compiles with the rest. A parameter added to a component is on its page at the next build.
 *
 * The app speaks Turkish and English. The library's documentation is English and the app's own pages are Turkish;
 * the other language of each is kept beside the app (`src/main/translations`), and the task writes what the app shows
 * in both, the examples themselves among it: a twin of each file of examples with its words in English.
 *
 * The module that applies it annotates its pages `@DemoPage` and its examples `@DemoExample`, and declares the types
 * the written code builds (`PageContent`, `ExampleContent`, `ApiContent`, `ApiParameter`, `Bilingual`) in [PACKAGE].
 */
class DemoCatalogPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        val generate = tasks.register("generateDemoCatalog", GenerateDemoCatalogTask::class.java) {
            group = "build"
            description = "Writes the sample app's catalogue from its examples and the library's sources"
            samples.from(fileTree("src/main/kotlin") { include("**/*.kt") })
            LIBRARY_SOURCES.forEach { sources -> library.from(rootProject.fileTree(sources) { include("**/*.kt") }) }
            translations.from(fileTree(TRANSLATIONS) { include("**/*${Translations.EXTENSION}") })
            translationsRoot.set(layout.projectDirectory.dir(TRANSLATIONS))
            lineCoverage.set(rootProject.layout.projectDirectory.file(LineCoverage.FILE_NAME))
            packageName.set(PACKAGE)
            componentType.set(COMPONENT_TYPE)
            output.set(layout.buildDirectory.dir("generated/demoCatalog/kotlin"))
            report.set(layout.buildDirectory.dir("reports/demoCatalog/$TRANSLATIONS_REPORT"))
        }

        pluginManager.withPlugin("com.android.application") {
            // Every variant compiles the written code with its own sources, and so runs the task first.
            extensions.getByType(AndroidComponentsExtension::class.java).onVariants { variant ->
                variant.sources.kotlin?.addGeneratedSourceDirectory(generate, GenerateDemoCatalogTask::output)
            }
        }
    }

    private companion object {
        const val PACKAGE = "com.pantrixui.android.demo.catalog"
        const val COMPONENT_TYPE = "com.pantrixui.android.demo.navigation.DemoComponent"

        /**
         * Where the other language of what the app shows is kept, the Turkish of the library's documentation under
         * `tr` and the English of the app's own words under `en`, and where the task writes it as it is to be.
         */
        const val TRANSLATIONS = "src/main/translations"
        const val TRANSLATIONS_REPORT = "translations"
        val LIBRARY_SOURCES = CATALOGUED_MODULES.map { "ui/$it/src/main/kotlin" }
    }
}

/**
 * The library's modules whose code a page of the catalogue documents: what a page names in its `api` is looked up
 * there, and so are the parameters that tell an example's keys from its words ([SampleTwin]).
 */
internal val CATALOGUED_MODULES = listOf("components", "foundation")
