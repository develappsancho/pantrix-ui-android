package com.pantrixui.android.plugins.ai

import com.pantrixui.android.plugins.publish.PANTRIX_PROJECT_URL
import com.pantrixui.android.plugins.publish.pantrixVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.Delete
import org.gradle.kotlin.dsl.named
import org.gradle.language.jvm.tasks.ProcessResources

/**
 * Pantrix UI Android's documents for coding assistants, written from sources at every build (`generateAiDocs`, see
 * [GenerateAiDocsTask]) into `ai/generated` at the root of the repository, where a reader finds them and git does not
 * keep them, and put among the resources of the module that applies it, so that its jar carries them. `clean` takes
 * the folder away with the module's build. docs/guide/ai/AI_GUIDE.md says what each document is and how an assistant is
 * given it.
 *
 * A coding assistant learns the library from them rather than guessing it: which component a screen needs, what its
 * parameters are for, and code that compiles. They are read from what the build already holds, the library's KDoc and
 * the sample app's pages and examples, so a component documented there is documented here, and one that is not stops
 * the build. The guides in `docs/guide` that are written for apps are among them in English, and a guide whose English
 * is missing or is not of its Turkish's shape stops the build too.
 *
 * `-Ppantrix.ai.baseUrl=https://…` writes them for where a site serves them: their links to each other are then
 * absolute.
 */
class AiDocsPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        val root = rootProject.layout.projectDirectory
        val generate = tasks.register("generateAiDocs", GenerateAiDocsTask::class.java) {
            group = "build"
            description = "Writes the documents for coding assistants from the library's and the demo's sources"
            LIBRARY_MODULES.forEach { module ->
                library.from(rootProject.fileTree("ui/$module/src/main/kotlin") { include("**/*.kt") })
            }
            modules.set(LIBRARY_MODULES)
            moduleDescriptions.set(
                provider { LIBRARY_MODULES.associateWith { rootProject.project(":ui:$it").description.orEmpty() } }
            )
            samples.from(rootProject.fileTree("$DEMO/kotlin") { include("**/*.kt") })
            translations.from(rootProject.fileTree("$DEMO/translations/en") { include("**/*.md") })
            translations.from(rootProject.fileTree("$DEMO/translations/tr") { include("**/*.md") })
            translationsRoot.set(root.dir("$DEMO/translations"))
            readme.set(root.file("README.md"))
            changelog.set(root.file("CHANGELOG.md"))
            changelogTurkish.set(root.file("CHANGELOG.tr.md"))
            skills.from(rootProject.fileTree(SKILLS))
            skillsRoot.set(root.dir(SKILLS))
            schema.set(root.file(SCHEMA))
            // Every guide under docs, so that one outside the folder of its key is found too.
            guides.from(rootProject.fileTree(DOCS) { include("**/*_GUIDE.md", "**/*_GUIDE.en.md") })
            linkTargets.from(
                rootProject.fileTree(".") { include("*.md") },
                rootProject.fileTree(DOCS),
                rootProject.fileTree("samples") { include("*/README.md") },
                rootProject.fileTree("config")
            )
            repositoryGuides.set(REPOSITORY_GUIDES)
            repositoryUrl.set("$PANTRIX_PROJECT_URL/blob/$BRANCH/")
            version.set(pantrixVersion())
            artifacts.set(PUBLISHED.map { "${AiJson.GROUP}:$it" })
            tools.set(
                provider {
                    TOOLS.entries.associate { (name, path) ->
                        "${AiJson.GROUP}:$name" to rootProject.project(path).description.orEmpty()
                    }
                }
            )
            // The documents' paths are put after it, so it ends in a slash where a caller left one out.
            baseUrl.set(
                providers.gradleProperty(BASE_URL)
                    .map { if (it.isEmpty() || it.endsWith("/")) it else "$it/" }
                    .orElse("")
            )
            this.root.set(root)
            output.set(root.dir(OUTPUT))
        }
        pluginManager.withPlugin("java") {
            // In a folder of their own in the jar, so that no other jar's resources have their names.
            tasks.named<ProcessResources>("processResources") {
                from(generate) { into(GenerateAiDocsTask.FOLDER) }
            }
            tasks.named<Delete>("clean") { delete(generate.flatMap { it.output }) }
        }
    }

    private companion object {
        /** The library's modules under `ui`, in the order the documents list them: the one an app starts with first. */
        val LIBRARY_MODULES = listOf("components", "foundation", "annotations", "testing", "material3")

        /**
         * The tools published beside the library's modules, by their artifacts' names, with the projects that build
         * them: the detekt rules an app keeps, and the MCP server with its documents.
         */
        val TOOLS = linkedMapOf("detekt-rules" to ":tooling:detekt-rules", "mcp" to ":ai:mcp")

        /** What is published, by its artifact's name. A skill tells an app to depend on these alone. */
        val PUBLISHED = LIBRARY_MODULES + TOOLS.keys

        /** The sample app's sources, where its pages are. */
        const val DEMO = "app/src/main"

        /** Where the documents are written, from the root of the repository: git ignores the folder. */
        const val OUTPUT = "ai/generated"

        /** The skills for coding assistants, written by hand. */
        const val SKILLS = "ai/skills"

        /**
         * The guides, a folder each under `docs/guide`, in Turkish, with the English of those written for apps beside
         * them (CONTRIBUTING.md), and the repository's other documents.
         */
        const val DOCS = "docs"

        /**
         * The guides for the repository's own work, its tools and its checks, which stay Turkish: every other guide is
         * one for apps, and has its English beside it.
         */
        val REPOSITORY_GUIDES = setOf(
            "API_SURFACE_TRACKING_GUIDE",
            "DEVELOPMENT_WORKFLOW_GUIDE",
            "KOTLINTER_GUIDE",
            "KOVER_GUIDE",
            "PARITY_GUIDE",
            "PUBLISHING_GUIDE",
            "ROBORAZZI_GUIDE"
        )

        /** The branch whose files a guide's link to a file of the repository leads to. */
        const val BRANCH = "main"

        /** The JSON Schema of `pantrix-ui-android.json`, written by hand. */
        const val SCHEMA = "ai/schema/pantrix-ui-android.schema.json"

        const val BASE_URL = "pantrix.ai.baseUrl"
    }
}
