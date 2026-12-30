plugins {
    id("mod-platform")
    id("maven-publish")
    id("net.neoforged.moddev")
}

stonecutter {
    val (version, loader) = current.project.split('-', limit = 2)
    properties.tags(version, loader)

    replacements.string(current.parsed >= "1.21.11") {
        replace("ResourceLocation", "Identifier")
        replace("location()", "identifier()")
    }
}

val geminiLiveLibVersion = prop("deps.gemini_live_lib_version")
val geminiLiveLibVersionRange = compatibleMajorVersionRange(geminiLiveLibVersion)
// Simple Voice Chat and YACL put the Minecraft version last in their version numbers since Minecraft 26.
val isMinecraft26 = stonecutter.current.parsed >= "26"
val voicechatVersion = if (isMinecraft26) prop("deps.voice_chat_version") else "${prop("deps.minecraft")}-${prop("deps.voice_chat")}"
val yaclVersion = if (isMinecraft26) prop("deps.yacl_mod_version") else prop("deps.yacl_version")

platform {
    loader = "neoforge"
    dependencies {
        required("minecraft") {
            forgeLikeVersionRange = prop("deps.minecraft")
        }
        required("neoforge") {
            forgeLikeVersionRange.set("[1,)")
        }
        required("minecolonies") {
            curseforge = "minecolonies"
            forgeLikeVersionRange = "[${prop("deps.minecolonies_version")},)"
        }
        required("gemini_live_lib") {
            curseforge = "gemini-live-lib"
            forgeLikeVersionRange = geminiLiveLibVersionRange
        }
        required("voicechat") {
            curseforge = "simple-voice-chat"
            forgeLikeVersionRange = "[$voicechatVersion,)"
        }
        required("yet_another_config_lib_v3") {
            curseforge = "yacl"
            forgeLikeVersionRange = "[$yaclVersion,)"
        }
    }
}

// Create the public addon source set before configuring ModDev runs so the normal
// Talking Colonists mod can expose both implementation and API outputs as one mod.
configureAddonApi()

// Dev-only GameTest source set (src/gameTest); never packaged into the release jar.
val gameTestSourceSet = configureGameTests()

neoForge {
    version = prop("deps.neoforge")
    accessTransformers.from(rootProject.file("src/main/resources/aw/${stonecutter.current.version}.cfg"))
    validateAccessTransformers = true

    if (hasProperty("deps.parchment")) parchment {
        val (mc, ver) = prop("deps.parchment").split(':')
        mappingsVersion = ver
        minecraftVersion = mc
    }

    runs {
        register("client") {
            client()
            gameDirectory = file("run/")
            ideName = "NeoForge Client (${stonecutter.current.version})"
            programArgument("--username=Dev")
        }
        register("server") {
            server()
            gameDirectory = file("run/")
            ideName = "NeoForge Server (${stonecutter.current.version})"
        }

        val forceCreateAutoQuitWorld = providers.gradleProperty("mc_talking.forceCreateWorld")
            .map(String::toBoolean)
            .orElse(false)
            .get()
        val autoQuitWorld = if (forceCreateAutoQuitWorld) "" else providers.gradleProperty("mc_talking.world").orElse("").get().let { name ->
            if (name.isNotEmpty()) name
            else file("run/saves").listFiles()
                ?.filter { it.isDirectory }
                ?.map { it.name }
                ?.sorted()
                ?.firstOrNull()
                .orEmpty()
        }

        register("clientAutoQuit") {
            client()
            gameDirectory = file("run/")
            ideName = "NeoForge Client AutoQuit (${stonecutter.current.version})"
            programArgument("--username=Dev")
            if (autoQuitWorld.isNotEmpty()) {
                programArgument("--quickPlaySingleplayer=$autoQuitWorld")
            }
            jvmArgument("-Dmc_talking.autoQuit=true")
            jvmArgument("-Djava.io.tmpdir=${file("run").absolutePath}")
        }

        // Headless server GameTests: ./gradlew :<version>:runGameTestServer
        // Exits with the number of failed required tests (non-zero fails the Gradle task).
        register("gameTestServer") {
            type = "gameTestServer"
            gameDirectory = file("run/gametest/")
            ideName = "NeoForge GameTest Server (${stonecutter.current.version})"
            sourceSet = gameTestSourceSet
            systemProperty("neoforge.enabledGameTestNamespaces", prop("mod.id"))
            jvmArgument("-Djava.awt.headless=true")
        }
    }

    mods {
        register(prop("mod.id")) {
            sourceSet(sourceSets["main"])
            sourceSet(sourceSets["addonApi"])
            sourceSet(gameTestSourceSet)
        }
    }

    addModdingDependenciesTo(sourceSets["test"])
    addModdingDependenciesTo(gameTestSourceSet)

    sourceSets["main"].resources.srcDir("${rootDir}/versions/datagen/${sc.current.version.split("-")[0]}/src/main/generated")
}

repositories {
    mavenCentral()
    strictMaven("https://api.modrinth.com/maven", "maven.modrinth") { name = "Modrinth" }

    exclusiveContent {
        forRepository {
            maven {
                url = uri("https://cursemaven.com")
            }
        }
        filter {
            includeGroup("curse.maven")
        }
    }

    maven {
        name = "henkelmax.public"
        url = uri("https://maven.maxhenkel.de/repository/public")
    }

    maven {
        name = "LDTTeam - Mods Maven"
        url = uri("https://ldtteam.jfrog.io/ldtteam/mods-maven/")
    }

    maven {
        name = "Jared's maven"
        url = uri("https://maven.blamejared.com/")
    }

    maven {
        name = "ModMaven"
        url = uri("https://modmaven.dev")
    }

    exclusiveContent {
        forRepository {
            maven {
                name = "sshcrackRepositoryReleases"
                url = uri("https://maven.sshcrack.me/releases")
            }
        }
        filter {
            includeGroup("me.sshcrack")
        }
    }

    // MineColonies and its libraries have no official Minecraft 26 build. The ZP5 port publishes its
    // jars as GitHub release assets, without Maven metadata.
    if (isMinecraft26) exclusiveContent {
        forRepository {
            ivy {
                name = "ZP5 MineColonies port"
                url = uri("https://github.com/zoom-packers/zp5-mods/releases/download/")
                patternLayout { artifact("colonies-[revision]/[artifact]-[revision].[ext]") }
                metadataSources { artifact() }
            }
        }
        filter { includeGroup("com.ldtteam") }
    }

    maven("https://maven.isxander.dev/releases") {
        name = "Xander Maven"
    }

    maven {
        name = "Kotlin for Forge"
        setUrl("https://thedarkcolour.github.io/KotlinForForge/")
    }
}

var loader = sc.current.component1().split("-")[1];
publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = "me.sshcrack"
            artifactId = prop("mod.id")
            version = "${prop("mod.version")}${prop("mod.channel_tag")}-${prop("deps.minecraft")}-${loader}"

            artifact(tasks.named("jar"))
            tasks.findByName("sourcesJar")?.let { artifact(it) }
        }
    }

    repositories {
        maven {
            name = "sshcrackRepository"
            url = uri("https://maven.sshcrack.me/releases")

            credentials {
                username = (findProperty("sshcrackRepoMavenUser") as String?)
                    ?: System.getenv("sshcrackRepoMavenUser")
                password = (findProperty("sshcrackRepoMavenPassword") as String?)
                    ?: System.getenv("sshcrackRepoMavenPassword")
            }
        }
    }
}

dependencies {
    testImplementation(enforcedPlatform("org.junit:junit-bom:5.14.1"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation(libs.moulberry.mixinconstraints)
    jarJar(libs.moulberry.mixinconstraints)

    implementation("de.maxhenkel.voicechat:voicechat-api:${prop("deps.voicechat_api_version")}")
    runtimeOnly("maven.modrinth:simple-voice-chat:neoforge-$voicechatVersion")
    implementation("me.sshcrack:gemini_live_lib:$geminiLiveLibVersion-${prop("deps.minecraft")}-neoforge")

    implementation("com.ldtteam:minecolonies:${prop("deps.minecolonies_version")}")
    runtimeOnly("com.ldtteam:domum-ornamentum:${prop("deps.domum_version")}")
    // MineColonies 26 exposes Structurize classes in the API used here, so they are needed to compile.
    (if (isMinecraft26) "implementation" else "runtimeOnly")("com.ldtteam:structurize:${prop("deps.structurize_version")}")
    implementation("com.ldtteam:blockui:${prop("deps.blockui_version")}")
    if (isMinecraft26) runtimeOnly("com.ldtteam:multipiston:${prop("deps.multipiston_version")}")

    implementation("dev.isxander:yet-another-config-lib:$yaclVersion+${prop("deps.minecraft")}-neoforge")
}

tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    useJUnitPlatform()
    include("**/*Test.class")
    include("**/*Tests.class")
    include("**/*TestCase.class")
    exclude("**/*\$*.class")
    filter {
        includeTestsMatching("*Test")
        includeTestsMatching("*Tests")
        includeTestsMatching("*TestCase")
        excludeTestsMatching("*\$*")
    }
}

tasks.named("createMinecraftArtifacts") {
    dependsOn(tasks.named("stonecutterGenerate"))
}

// Every GameTest run starts from a fresh world so colonies from a previous run cannot leak in.
tasks.matching { it.name == "runGameTestServer" }.configureEach {
    doFirst {
        val dir = file("run/gametest")
        dir.deleteRecursively()
        dir.mkdirs()
    }
}
