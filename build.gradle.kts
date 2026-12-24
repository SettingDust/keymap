import cloche.standard.*
import earth.terrarium.cloche.api.metadata.CommonMetadata
import earth.terrarium.cloche.api.target.MinecraftTarget
import keymap.*

plugins {
    id("cloche.standard")
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}

base { archivesName.set("keymap") }

// Cloche reselects variants for interface injection without the source set attributes.
abstract class PreferClient : AttributeDisambiguationRule<String> {
    override fun execute(details: MultipleCandidatesDetails<String>) {
        if (details.consumerValue == null && "client" in details.candidateValues) {
            details.closestMatch("client")
        }
    }
}

dependencies.attributesSchema.attribute(Attribute.of("net.neoforged.distribution", String::class.java)) {
    disambiguationRules.add(PreferClient::class.java)
}
repositories {
    exclusiveContent {
        forRepository { maven("https://maven.terraformersmc.com/releases/") }
        filter { includeGroup("com.terraformersmc") }
    }
}

val neoGames = releases.filterNot { it.legacy }.map { it.game }
tasks.withType<JavaExec>().matching { it.name.endsWith("Client") }.configureEach {
    doFirst { workingDir.mkdirs() }
}
val layoutIndex = tasks.register("generateLayoutIndex") {
    val names = fileTree("common/src/main/resources/assets/keymap/layouts") { include("*.json") }
        .files.map { it.name }.sorted()
    inputs.property("names", names)
    val output = layout.buildDirectory.dir("generated/layoutIndex")
    outputs.dir(output)
    doLast {
        require("en_us.json" in names)
        val index = output.get().file("assets/keymap/layouts/layouts.index").asFile
        index.parentFile.mkdirs()
        index.writeText(names.joinToString("\n"))
    }
}

fun MinecraftTarget.configureGame(row: Release, platform: String) {
    minecraftVersion.set(row.game)
    if (row.java < 25) mappings { official() }
    minecraftDefaults(project)
    languageSupport(project, languageLoaderVersion = if (row.legacy) "47" else "4")
    mixinPreapplication.set(false)
    val sources = listOf("common/src/main/java", "$platform/src/main/java") +
        row.adapters().map { "src/compat/$it/java" }
    if (platform == "fabric") {
        sourceSet.java.srcDirs(sources)
        val api = if (row.java == 25) "fabric-mapping" else "fabric-binding"
        sourceSet.java.srcDir("src/compat/$api/java")
    } else {
        // Keep SRG and each NeoForge ABI out of the Fabric class path and each other.
        val relocate = tasks.register<Sync>("prepare${sourceSet.name.replaceFirstChar(Char::uppercase)}Sources") {
            from(sources)
            into(layout.buildDirectory.dir("generated/sources/$platform/${row.id}"))
            filteringCharset = "UTF-8"
            filter { line -> line.replace("com.github.einjerjar.mc.", "com.github.einjerjar.mc.${row.id}.") }
            eachFile { path = path.replace("einjerjar/mc/", "einjerjar/mc/${row.id}/") }
        }
        sourceSet.java.srcDir(relocate)
        if (!row.legacy) sourceSet.java.srcDir("src/bootstrap/java")
    }
    sourceSet.resources.srcDir("common/src/main/resources")
    sourceSet.resources.srcDir(layoutIndex)
    if (platform == "fabric") {
        tasks.named<Jar>(sourceSet.jarTaskName) { from("LICENSE", "NOTICE") }
    }
    if (platform == "neoforge") {
        // Resolve the game libraries for their runtime JDK independently of our bytecode.
        configurations.named(sourceSet.compileClasspathConfigurationName) {
            attributes.attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, row.java)
        }
        configurations.named(sourceSet.runtimeClasspathConfigurationName) {
            attributes.attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, row.java)
        }
    }
    val prefix = "com.github.einjerjar.mc" + if (platform == "fabric") "" else ".${row.id}"
    val config = layout.buildDirectory.file("generated/mixins/keymap.$platform.${row.id}.json")
    val generate = tasks.register("generate${sourceSet.name.replaceFirstChar(Char::uppercase)}Mixins") {
        outputs.file(config)
        val json = linkedMapOf<String, Any>(
            "required" to true, "minVersion" to "0.8",
            "package" to "$prefix.keymap.mixin", "compatibilityLevel" to "JAVA_17",
            "client" to listOf("TitleScreenMixin", "KeyMappingAccessor",
                if (row.legacy) "ControlsOptionsScreenMixin" else "ControlsListMixin",
                if (row.patch < 9) "KeyboardHandlerMixin" else "KeyboardEventMixin"),
            "injectors" to mapOf("defaultRequire" to 1),
        )
        if (platform == "neoforge") json["plugin"] = "com.github.einjerjar.mc.bootstrap.VersionGate"
        val content = com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(json)
        inputs.property("config", content)
        doLast { config.get().asFile.writeText(content) }
    }
    mixins.from(generate)
    tasks.named<JavaCompile>(sourceSet.compileJavaTaskName) {
        // Forge 1.20.1 scans every top-level class, including inactive NeoForge variants.
        options.release.set(if (platform == "fabric") row.java else 17)
        options.encoding = "UTF-8"
    }
    dependencies {
        compileOnly.add("org.projectlombok:lombok:1.18.48")
        annotationProcessor.add("org.projectlombok:lombok:1.18.48")
        compileOnly.add("org.jetbrains:annotations:26.0.2")
    }
}

fun Release.adapters() = listOf(
    if (legacy) "controls20" else "controls21",
    if (patch < 9) "keyboard" else "keyboard-event",
    if (patch < 9) "key-string" else "key-category",
    if (game >= "26.3") "key-sdl" else "key-glfw",
    if (game >= "26.2") "screen-gui" else "screen-client",
    when {
        legacy -> "prompt-legacy"
        patch < 11 -> "prompt-resource"
        else -> "prompt-identifier"
    },
    when {
        patch < 6 -> "graphics-immediate"
        java == 21 -> "graphics-deferred"
        else -> "graphics-extract"
    },
    when {
        legacy -> "widget-120"
        java == 21 -> "widget-121"
        game == "26.4" || game == "26.4.1" -> "widget-frame"
        else -> "widget-extract"
    },
    when {
        patch < 9 -> "input-primitive"
        game >= "26.3" -> "input-sdl"
        else -> "input-events"
    },
) + when {
    patch < 2 -> listOf("blit-direct")
    patch < 6 -> listOf("blit-render-type")
    patch < 9 -> emptyList()
    patch < 11 -> listOf("open-resource")
    else -> listOf("open-identifier")
}

cloche {
    metadata {
        modId.set("keymap")
        name.set("keymap")
        author("Einjerjar")
        license.set("Apache-2.0")
        icon.set("assets/keymap/icon.png")
        description.set("Visual key mapping and keyboard layouts")
    }
    common {}
    val fabrics = releases.map { row ->
        fabric("fabric:${row.suffix}") {
            loaderVersion.set(if (row.game == "26.4" || row.game == "26.4.1") "0.20.1" else "0.19.2")
            includedClient()
            configureGame(row, "fabric")
            val keyModule = if (row.java == 25) "fabric-key-mapping-api-v1" else "fabric-key-binding-api-v1"
            val resourceModule = if (row.patch < 9) "fabric-resource-loader-v0" else "fabric-resource-loader-v1"
            dependencies {
                modImplementation.add("net.fabricmc.fabric-api:fabric-api-base:${row.baseApi}")
                modImplementation.add("net.fabricmc.fabric-api:$keyModule:${row.keys}")
                modImplementation.add("net.fabricmc.fabric-api:fabric-lifecycle-events-v1:${row.lifecycle}")
                modRuntimeOnly.add("net.fabricmc.fabric-api:$resourceModule:${row.resources}")
                modCompileOnly.add("com.terraformersmc:modmenu:${row.menu}") { isTransitive = false }
            }
            metadata {
                dependency { modId.set(keyModule) }
                dependency { modId.set("fabric-lifecycle-events-v1") }
                dependency { modId.set(resourceModule) }
                environment.set(CommonMetadata.Environment.Client)
                entrypoint("client", "com.github.einjerjar.mc.keymapfabric.KeymapFabric")
                entrypoint("modmenu", "com.github.einjerjar.mc.keymapfabric.ModMenuIntegration")
            }
            runs { client() }
        }
    }
    val legacy = releases.single { it.legacy }
    val lex = forge("forge:${legacy.suffix}") {
        loaderVersion.set(legacy.forge)
        configureGame(legacy, "forge")
        runs { client() }
    }
    val neo = releases.filterNot { it.legacy }.map { row ->
        neoforge("neoforge:${row.suffix}") {
            loaderVersion.set(row.forge)
            configureGame(row, "neoforge")
            runs { client() }
        }
    }

    packaging {
        val fabricBundle = fabricContainer("fabricBundle") {
            id = "keymap_container"
            minimumLoader = "0.19.2"
            members(*fabrics.toTypedArray())
        }
        val lexBundle = mergeForgeTargets("lexBundle") {
            members(lex)
            metadataSource = lex
            minimumLoader = "47"
            compatibility = MinecraftRange(legacy.game, legacy.game)
        }
        val neoBundle = mergeForgeTargets("neoBundle") {
            members(*neo.toTypedArray())
            metadataSource = neo.first()
            files { target ->
                if (target != neo.first()) exclude("**/bootstrap/**", "assets/**")
            }
            minimumLoader = "4"
            compatibility = MinecraftRange(neoGames.first(), neoGames.last())
        }
        finalJar {
            parts(fabricBundle, lexBundle, neoBundle)
            files { part -> if (part == lexBundle) exclude("assets/**") }
        }
    }
}

// Minecraft 1.21.2–1.21.10 pins ASM 9.6, while Fabric Loader 0.19.2 requires 9.9.
configurations.configureEach {
    if (name.matches(Regex("fabric21([2-9]|10)[A-Z].*"))) {
        resolutionStrategy.force("org.ow2.asm:asm:9.9")
    }
}

tasks.named<Jar>("finalJar") { from("LICENSE", "NOTICE") }

tasks.named<Jar>("finalSourcesJar") {
    from("LICENSE", "NOTICE")
    // Alternative implementations have identical binary names. Preserve their source roots.
    eachFile {
        val source = file.invariantSeparatorsPath
        if ("/src/compat/" in source) path = "compat/" + source.substringAfter("/src/compat/")
    }
}

// The merged metadata DSL exposes a single interval. Express the sparse set as Maven unions.
tasks.named("neoBundleGenerateModsToml") {
    val versions = neoGames.joinToString(",") { "[$it]" }
    val interval = "[${neoGames.first()},${neoGames.last()}]"
    inputs.property("neoGames", versions)
    doLast {
        val toml = outputs.files.singleFile
        val text = toml.readText()
        val oldRange = "versionRange = \"$interval\""
        check(text.contains(oldRange)) { "Missing Minecraft range $interval in $toml" }
        toml.writeText(text.replace(oldRange, oldRange.replace(interval, versions)))
    }
}

tasks.register<Sync>("releaseJar") {
    group = "build"
    from(tasks.named<Jar>("finalJar").flatMap { it.archiveFile })
    into(layout.buildDirectory.dir("release"))
}

tasks.register("releaseMetadata") {
    group = "publishing"
    val games = releases.joinToString(" ") { it.game }
    val output = layout.buildDirectory.file("release-metadata/game-versions.txt")
    inputs.property("games", games)
    outputs.file(output)
    doLast {
        output.get().asFile.writeText(games)
    }
}

publishMods {
    file.set(tasks.named<Jar>("finalJar").flatMap { it.archiveFile })
    type.set(me.modmuss50.mpp.ReleaseType.of(project.version.toString().substringAfter('-', "stable").substringBefore('.')))
    modLoaders.addAll("fabric", "forge", "neoforge")
    changelog.set(providers.gradleProperty("changelog").orElse(
        providers.fileContents(layout.projectDirectory.file("changelog.md")).asText
    ))
    modrinth {
        projectId.set("B5uMasrz")
        accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
        minecraftVersions.addAll(releases.map { it.game })
        environment.set(me.modmuss50.mpp.platforms.modrinth.ModrinthEnvironment.CLIENT_ONLY)
    }
    curseforge {
        projectId.set("1899745")
        accessToken.set(providers.environmentVariable("CURSEFORGE_TOKEN"))
        minecraftVersions.addAll(releases.map { it.game })
        client.set(true)
        server.set(false)
    }
}

tasks.register("publishAll") {
    group = "publishing"
    dependsOn("publishMods")
}
