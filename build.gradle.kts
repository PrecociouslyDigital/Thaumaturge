import com.diffplug.spotless.LineEnding
import org.gradle.external.javadoc.CoreJavadocOptions
import org.gradle.jvm.tasks.Jar
import org.slf4j.event.Level

plugins {
    id("dev.prism")
    id("com.diffplug.spotless") version "8.12.0"
}

fun prop(name: String): String = providers.gradleProperty(name).get()

val minecraftVersion = prop("minecraft_version")

group = prop("mod_group_id")
version = prop("mod_version")

repositories {
    mavenCentral()
}

spotless {
    lineEndings = LineEnding.UNIX
    java {
        target(fileTree("src") { include("**/*.java") })
        palantirJavaFormat("2.96.0")
        trimTrailingWhitespace()
        endWithNewline()
    }
}

prism {
    curseMaven()
    modrinthMaven()
    maven("BlameJared", "https://maven.blamejared.com/")
    maven("IllusiveSoulworks", "https://maven.theillusivec4.top/")
    maven("Sable", "https://maven.ryanhcode.dev/releases")
    maven("FTB", "https://maven.ftb.dev/releases")

    metadata {
        modId = prop("mod_id")
        name = prop("mod_name")
        description = prop("mod_description")
        license = prop("mod_license")
        prop("mod_authors").split(",").forEach { author(it.trim()) }
        expand("minecraft_version_range", prop("minecraft_version_range"))
        expand("forge_version_range", prop("forge_version_range"))
        expand("forge_loader_version_range", prop("forge_loader_version_range"))
    }

    version(minecraftVersion) {
        parchmentMinecraftVersion = prop("parchment_minecraft_version")
        parchmentMappingsVersion = prop("parchment_mappings_version")

        forge {
            loaderVersion = prop("forge_version")

            dependencies {
                modImplementation("maven.modrinth:lithostitched:${prop("lithostitched_version")}")
                modImplementation("maven.modrinth:terrablender:${prop("terrablender_version")}")
                modImplementation("maven.modrinth:apothic-attributes:${prop("apothic_attributes_version")}")
                modImplementation("maven.modrinth:placebo:${prop("placebo_version")}")

                modCompileOnly("mezz.jei:jei-$minecraftVersion-common-api:${prop("jei_version")}")
                modCompileOnly("mezz.jei:jei-$minecraftVersion-forge-api:${prop("jei_version")}")
                modCompileOnly("mezz.jei:jei-$minecraftVersion-forge:${prop("jei_version")}")
                modRuntimeOnly("mezz.jei:jei-$minecraftVersion-forge:${prop("jei_version")}")
                modRuntimeOnly("net.mezzdev.config:mezz_config-$minecraftVersion-forge:0.7.1")
                modRuntimeOnly("net.mezzdev.config:mezz_config_gui-$minecraftVersion-forge:mc$minecraftVersion-0.7.2")

                modCompileOnly("top.theillusivec4.curios:curios-forge:${prop("curios_version")}+$minecraftVersion:api")
                modRuntimeOnly("top.theillusivec4.curios:curios-forge:${prop("curios_version")}+$minecraftVersion")

                modCompileOnly("maven.modrinth:jade:${prop("jade_version")}")
                modRuntimeOnly("maven.modrinth:jade:${prop("jade_version")}")

                modCompileOnly("maven.modrinth:distanthorizons:${prop("distant_horizons_version")}")
                modCompileOnly("maven.modrinth:vdjF5PL5:${prop("dynamic_trees_version")}")
                modCompileOnly("maven.modrinth:oculus:${prop("oculus_version")}")
                modCompileOnly("maven.modrinth:apotheosis:${prop("apotheosis_version")}")
                // -PwithTrickyTrials adds the optional Tricky Trials mod to the runs.
                if (providers.gradleProperty("withTrickyTrials").isPresent) {
                    modRuntimeOnly("maven.modrinth:1.21-update:${prop("tricky_trials_version")}")
                    // Tricky Trials declares GeckoLib optional, but its mod class needs it. l8N3pwg6 is GeckoLib 4.8.6 for Forge 1.20.1.
                    modRuntimeOnly("maven.modrinth:geckolib:l8N3pwg6")
                }
            }

            rawProject {
                val sourceSets = extensions.getByType<SourceSetContainer>()
                val main = sourceSets.getByName("main")
                extensions.configure<JavaPluginExtension> {
                    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
                    withJavadocJar()
                }
                tasks.withType<Javadoc>().configureEach {
                    (options as CoreJavadocOptions).addStringOption("Xdoclint:none", "-quiet")
                    isFailOnError = false
                }
                tasks.withType<Jar>().configureEach {
                    from("LICENSE", "CREDITS.md")
                }
                tasks.withType<JavaCompile>().configureEach {
                    options.compilerArgs.addAll(listOf("-Xmaxerrs", "2000"))
                }
                dependencies {
                    add("compileOnly", "org.jspecify:jspecify:1.0.0")
                    // NeoForge ships MixinExtras. Forge 47 does not, so the jar carries it.
                    add("compileOnly", "io.github.llamalad7:mixinextras-common:0.5.5")
                    add("annotationProcessor", "io.github.llamalad7:mixinextras-common:0.5.5")
                    add("implementation", "io.github.llamalad7:mixinextras-forge:0.5.5")
                    add("jarJar", "io.github.llamalad7:mixinextras-forge:0.5.5")
                    add("compileOnly", "dev.ftb.mods:ftb-library-forge:${prop("ftb_library_version")}") {
                        (this as ExternalModuleDependency).isTransitive = false
                    }
                    add("testImplementation", platform("org.junit:junit-bom:5.11.4"))
                    add("testImplementation", "org.junit.jupiter:junit-jupiter")
                    add("testImplementation", "org.mockito:mockito-core:5.15.2")
                    add("testImplementation", "maven.modrinth:jade:${prop("jade_version")}")
                    add("testImplementation", "mezz.jei:jei-$minecraftVersion-common-api:${prop("jei_version")}")
                    add("testRuntimeOnly", "mezz.jei:jei-$minecraftVersion-forge:${prop("jei_version")}")
                    add("testImplementation", "org.junit.platform:junit-platform-launcher")
                    add("testImplementation", "org.junit.jupiter:junit-jupiter-engine")
                }
                tasks.withType<Test>().configureEach {
                    useJUnitPlatform()
                    systemProperty("thaumaturge.testResourceRoot", file("src/main/resources").absolutePath)
                }
                val syncDynamicTreesTreePack = tasks.register<Sync>("syncDynamicTreesTreePack") {
                    from(main.resources) {
                        include("trees/**")
                        eachFile { relativePath = RelativePath(true, *relativePath.segments.drop(1).toTypedArray()) }
                    }
                    includeEmptyDirs = false
                    into(layout.buildDirectory.dir("classes/java/main/trees"))
                    mustRunAfter(tasks.named("compileJava"))
                }
                tasks.matching {
                    it.name in listOf("runClient", "runServer", "runGameTestServer", "runJunit", "runJunitClient", "runData", "compileTestJava", "javadoc")
                }.configureEach {
                    dependsOn(syncDynamicTreesTreePack)
                }
                val removeDynamicTreesTreePackForJar = tasks.register<Delete>("removeDynamicTreesTreePackForJar") {
                    dependsOn(syncDynamicTreesTreePack)
                    mustRunAfter(tasks.matching {
                        it.name in listOf("runClient", "runServer", "runGameTestServer", "runJunit", "runJunitClient", "runData", "compileTestJava", "javadoc")
                    })
                    delete(layout.buildDirectory.dir("classes/java/main/trees"))
                }
                // The JUnit suite needs a game, so check runs it through runJunit (see JUnitGameTest).
                // The plain test task cannot start Forge. runJunitClient needs a display, so check leaves it out.
                tasks.named("check") {
                    setDependsOn(dependsOn.filterNot { it is Named && it.name == "test" })
                    dependsOn("runJunit")
                }
                tasks.named<Jar>("jar") {
                    dependsOn(removeDynamicTreesTreePackForJar)
                    exclude("com/leclowndu93150/thaumaturge/debug/**")
                }
            }

            rawLegacyForge {
                project.extensions.getByName("legacyForge").withGroovyBuilder {
                    "addModdingDependenciesTo"(project.extensions.getByType<SourceSetContainer>()["test"])
                }
                runs.named("client") { gameDirectory.set(file("run")) }
                runs.named("server") {
                    gameDirectory.set(file("run"))
                    programArgument("--nogui")
                }
                runs.named("data") {
                    programArgument("--existing-mod")
                    programArgument("forge")
                }
                runs.create("gameTestServer") {
                    type.set("gameTestServer")
                    gameDirectory.set(file("run-gametest"))
                }
                // Most tests need a loaded game, so runJunit runs the JUnit suite as a game test (see JUnitGameTest).
                val testSourceSet = project.extensions.getByType<SourceSetContainer>()["test"]
                mods.named(prop("mod_id")) { sourceSet(testSourceSet) }
                // runJunitClient runs the client-only tests (see ClientTest) in a dev client.
                mapOf(
                    "junit" to Triple("gameTestServer", "run-gametest", "results.tsv"),
                    "junitClient" to Triple("client", "run-junit-client", "client-results.tsv"),
                ).forEach { (runName, setup) ->
                    val (runType, directory, reportName) = setup
                    runs.create(runName) {
                        type.set(runType)
                        sourceSet.set(testSourceSet)
                        gameDirectory.set(file(directory))
                        systemProperty("thaumaturge.junit.classes", file("build/classes/java/test").absolutePath)
                        systemProperty("thaumaturge.junit.report", file("build/junit-in-game/$reportName").absolutePath)
                        providers.gradleProperty("junitInclude").orNull?.let { systemProperty("thaumaturge.junit.include", it) }
                        systemProperty("thaumaturge.testResourceRoot", file("src/main/resources").absolutePath)
                    }
                    // Libraries outside the game's module layers must be on the run's legacy classpath to be visible.
                    listOf(
                        project.dependencies.platform("org.junit:junit-bom:5.11.4"),
                        "org.junit.jupiter:junit-jupiter",
                        "org.junit.platform:junit-platform-launcher",
                        "org.mockito:mockito-core:5.15.2",
                    ).forEach { project.dependencies.add("${runName}AdditionalRuntimeClasspath", it) }
                }
                runs.configureEach {
                    systemProperty("forge.enabledGameTestNamespaces", prop("mod_id"))
                    systemProperty("forge.logging.markers", "REGISTRIES")
                    logLevel.set(Level.DEBUG)
                }
            }
        }
    }

    publishing {
        changelogFile = "changelog.md"

        curseforge {
            accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
            projectId = prop("curseforge_id")
        }

        github {
            repository = prop("github_repo")
            tagName = "${prop("mod_version")}-$minecraftVersion"
        }

        maven {
            name = "Leclown"
            url = prop("leclown_maven_url")
            credentialsFromEnv("MAVEN_USER", "MAVEN_PASS")
        }

        dependencies {
            requires("curios")
            requires("lithostitched")
            requires("terrablender")
            requires("apothic-attributes")
            requires("placebo")
            optional("jei")
        }
    }
}
