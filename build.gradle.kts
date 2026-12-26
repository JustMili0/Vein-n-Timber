import net.justmili.dslprops.*

plugins {
    // This plugin applies the correct loom variant based on the Minecraft version
    id("dev.kikugie.loom-back-compat")
    id("dslprops-props")
    alias(libs.plugins.publish)
    alias(libs.plugins.kotlin.jvm)
}

// DO NOT set group = ...!
version = "$modVersion+mc$mcVersion-Fabric"
base.archivesName = baseName

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

// Used for publishing on Modrinth and Curseforge
val compatibleVersions: List<String> = sc.properties.rawOrNull("mod", "mc_releases")?.asList().orEmpty().map { it.toString() }

// Versions before 26.1 are obfuscated (remapped), 26.1+ are not
val obfuscated = sc.current.parsed < "26.1"

repositories {
    /**
     * Restricts dependency search of the given [groups] to the [maven URL][url],
     * improving the setup speed.
     */
    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { groups.forEach(::includeGroup) }
    }
    strictMaven("https://www.cursemaven.com", "CurseForge", "curse.maven")
    strictMaven("https://api.modrinth.com/maven", "Modrinth", "maven.modrinth")
    strictMaven("https://maven.terraformersmc.com/", "TerraformersMC", "com.terraformersmc") // Mod Menu
    strictMaven("https://maven.bawnorton.com/releases", "Bawnorton", "com.github.bawnorton") // MixinSquared

    mavenCentral()
    maven("https://repo.spongepowered.org/repository/maven-public/")
    maven("https://maven.bawnorton.com/releases")
    maven("https://maven.enjarai.dev/mirrors")
    maven("https://maven.lumynitystudios.net/") // Lumynity Studios' mods
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    loomx.applyMojangMappings() // Applies Mojang Mappings on obfuscated versions

    // Use `mod{dependency type}` even on 26.1+ - loom-back-compat converts them
    modImplementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")

    // Mod dependencies go here
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")
    modImplementation("net.fabricmc:fabric-language-kotlin:${property("deps.kotlin")}") // Mostly only for utils and whatnot

    // Other
    modImplementation("com.terraformersmc:modmenu:${property("deps.mod_menu")}")

    // Fabric Loader has MixinExtras built-in since 0.15.0 but not MixinSquared
    val mixinSquared = "com.github.bawnorton.mixinsquared:mixinsquared-fabric:${libs.versions.mixinsquared.get()}"
    if (obfuscated) {
        // Annotation processor is only needed for refmap generation, which only exists on obfuscated versions
        include(implementation(annotationProcessor(mixinSquared)!!)!!)
    } else {
        include(implementation(mixinSquared)!!)
    }
    testImplementation(kotlin("test"))
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json") // Useful for interface injection
    accessWidenerPath = sc.process(
        rootProject.file("src/main/resources/vein_n_timber.accesswidener"),
        "build/processed.accesswidener"
    )

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1") // Adds names to lambdas - useful for mixins
    }

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run") // Shares the run directory between versions
        jvmArguments.add("-Dmixin.debug.export=true") // Exports transformed classes for debugging
    }
}

java {
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    processResources {
        fun MutableMap<String, String>.register(key: String, value: String) {
            inputs.property(key, value)
            set(key, value)
        }

        val props = buildMap {
            register("mod_id", modId)
            register("mod_name", modName)
            register("mod_version", modVersion)
            register("mod_description", modDesc)
            register("mod_authors", modAuthor)
            register("mod_license", modLicense)
            register("minecraft_version_constraint", sc.properties["mod.mc_compat"])
            register("fabric_loader_version", sc.properties["deps.fabric_loader"])
            register("fabric_api_version", sc.properties["deps.fabric_api"])
            register("kotlin_version", sc.properties["deps.kotlin"])
        }

        filesMatching("fabric.mod.json") { expand(props) }

        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        filesMatching("*.mixins.json") { expand("java" to mixinJava) }
    }

    // Includes the license file in the built mod
    withType<Jar> {
        from(rootProject.file("LICENSE")) { rename { it } }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", modVersion)
        // loomx.modJar returns the jar task for the applied loom variant
        from(loomx.modJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/$modVersion"))
    }
}

publishMods {
    file = loomx.modJar.flatMap { it.archiveFile }
    modLoaders.add("fabric")

    changelog = readChangelogFromBranch("origin/fabric", ".Changelogs/$modVersion-Changelog.md")

    modrinth {
        accessToken = providers.gradleProperty("modrinth_token")
        projectId = "sS6j8wrN"

        minecraftVersions.addAll(compatibleVersions)
        environment = SERVER_ONLY_CLIENT_OPTIONAL
        // STABLE, BETA, ALPHA
        type = STABLE

        requires("fabric-api")
    }

    //    curseforge {
    //        accessToken = providers.gradleProperty("curseforge_token")
    //        projectId = "abcdefg"
    //
    //        minecraftVersions.addAll(compatibleVersions)
    //        clientRequired = true
    //        serverRequired = true
    //        // STABLE, BETA, ALPHA
    //        type = STABLE
    //
    //        requires("fabric-api")
    //    }
}