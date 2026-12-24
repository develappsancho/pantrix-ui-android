import com.pantrixui.android.plugins.licenses.BundleLicensesTask
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.pantrix.lint)
    alias(libs.plugins.pantrix.publish)
    alias(libs.plugins.pantrix.ai)
}

description = "Pantrix UI Android for coding assistants: the library as data and as Markdown, written from its " +
    "sources, and an MCP server that answers from them, which its jar with the classifier `all` runs by itself."

// What an assistant's tools run it on: JDK 17, as for the detekt rules.
kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    // PantrixMcp.server() gives the SDK's Server, so a build that calls it gets the SDK too.
    api(libs.mcp.kotlinSdkServer)
    implementation(libs.kotlinx.serialization.json)
    // The SDK logs through SLF4J, which warns on stderr when it finds no provider: this one says nothing.
    runtimeOnly(libs.slf4j.nop)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.networknt.jsonSchemaValidator)
}

// The commit the server is built from, `-dirty` after it where the tree has changes of its own, which the server says
// to a client beside the library's version (ServerBuild): an old build answering is seen. Outside a repository there
// is none, and the server says none.
val serverCommit = providers.exec {
    // Tags are left out, so that what it says is the commit itself rather than the last release and a count.
    commandLine("git", "describe", "--always", "--dirty", "--abbrev=8", "--exclude=*")
    workingDir(rootProject.layout.projectDirectory)
    // A build reads the repository and writes nothing to it, not even the index's refreshed times.
    environment("GIT_OPTIONAL_LOCKS", "0")
    isIgnoreExitValue = true
}.standardOutput.asText.map { it.trim() }
val writeServerBuild = tasks.register("writeServerBuild") {
    group = "build"
    description = "Writes the commit the MCP server is built from, which it says to a client"
    val commit = serverCommit
    val out = layout.buildDirectory.dir("generated/serverBuild")
    inputs.property("commit", commit)
    outputs.dir(out)
    doLast {
        val file = out.get().file("com/pantrixui/android/mcp/server-build.properties").asFile
        file.parentFile.mkdirs()
        file.writeText("commit=${commit.get()}\n")
    }
}
sourceSets.main { resources.srcDir(writeServerBuild) }

// The licences of what the jar that runs by itself bundles, each in a place of its own, and the notice of them,
// licenses/THIRD-PARTY.md, which the build reads against what the jar bundles.
val bundleLicenses = tasks.register<BundleLicensesTask>("bundleLicenses") {
    group = "build"
    description = "Gathers the licences of what the server's jar bundles, and reads its notice against them"
    val bundled = configurations.runtimeClasspath.flatMap { it.incoming.artifacts.resolvedArtifacts }
    modules = bundled.map { artifacts -> artifacts.map { it.id.componentIdentifier.displayName } }
    jars.from(bundled.map { artifacts -> artifacts.map { it.file } })
    notice = layout.projectDirectory.file("licenses/THIRD-PARTY.md")
    texts.from(fileTree("licenses") { exclude("THIRD-PARTY.md") })
    textsRoot = layout.projectDirectory.dir("licenses")
    root = rootProject.layout.projectDirectory
    output = layout.buildDirectory.dir("licenses")
}

// The server as one jar that runs by itself, which an assistant's settings name: `java -jar mcp-<version>-all.jar`.
// Its META-INF/LICENSE is Pantrix UI Android's; the bundled jars' own licences are under META-INF/licenses.
val allJar = tasks.register<Jar>("allJar") {
    group = "build"
    description = "Puts the MCP server, its documents and everything it runs on into one jar that runs by itself"
    archiveClassifier = "all"
    manifest { attributes("Main-Class" to "com.pantrixui.android.mcp.MainKt") }
    from(sourceSets.main.map { it.output })
    from(rootProject.layout.projectDirectory.file("LICENSE")) { into("META-INF") }
    val runtime = configurations.runtimeClasspath
    // The bundled jars' licences are left out by these patterns, and taken from bundleLicenses instead; their
    // signatures and module descriptors are left out too. Gradle tracks a bundled jar by its file, not by what a
    // pattern takes of it, so the patterns are an input of their own: a change to them makes the jar again.
    val leftOut = listOf(
        "META-INF/*.SF",
        "META-INF/*.DSA",
        "META-INF/*.RSA",
        "module-info.class",
        "META-INF/versions/*/module-info.class"
    )
    inputs.property("bundledLicenses", BundleLicensesTask.LICENSE_FILES)
    inputs.property("leftOut", leftOut)
    from(runtime.map { files -> files.map { if (it.isDirectory) it else zipTree(it) } }) {
        exclude(BundleLicensesTask.LICENSE_FILES)
    }
    from(bundleLicenses)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    exclude(leftOut)
}

tasks.named("assemble") { dependsOn(allJar) }

publishing.publications.withType<MavenPublication>().configureEach { artifact(allJar) }

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    // The protocol's tests run the jar an assistant runs, as a process of its own.
    val jar = allJar.flatMap { it.archiveFile }
    inputs.file(jar).withPropertyName("serverJar").withPathSensitivity(PathSensitivity.NONE)
    jvmArgumentProviders += CommandLineArgumentProvider { listOf("-Dpantrix.mcp.jar=${jar.get().asFile.absolutePath}") }
}
