import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.jvm.toolchain.JavaLanguageVersion

// MythicLib for exactly one target: Canvas 26.1.2 (Folia/Paper API).
// All pre-26.1.2 version wrapper modules were dropped; the only NMS
// wrapper is mythiclib-v26_1_2. Final output: one fat jar from
// :mythiclib-dist with the same relocations the Maven dist build used
// (plus reactive-streams, a jOOQ transitive the old build got for free).

subprojects {
    version = "1.7.1-SNAPSHOT"
    group = "io.lumine"

    plugins.withId("java-library") {
        extensions.configure<JavaPluginExtension> {
            toolchain {
                languageVersion.set(JavaLanguageVersion.of(25))
            }
        }
        dependencies {
            add("compileOnly", libs.jetbrains.annotations)
        }
        tasks.withType<JavaCompile>().configureEach {
            options.encoding = "UTF-8"
            options.compilerArgs.add("-proc:none")
        }
    }

    repositories {
        mavenCentral()
        maven("https://maven.canvasmc.io/releases")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://libraries.minecraft.net/")
        maven("https://nexus.phoenixdevt.fr/repository/maven-public/")
        maven("https://mvn.lumine.io/repository/maven-public/")
        maven("https://repo.codemc.io/repository/maven-public/")
        maven("https://repo.codemc.org/repository/maven-public/")
        maven("https://maven.citizensnpcs.co/repo")
        maven("https://repo.travja.dev/snapshots") {
            // Fabled's parent POM no longer exists; resolve the jar directly.
            metadataSources { artifact() }
        }
        maven("https://jitpack.io")
        maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
        maven("https://maven.enginehub.org/repo/")
        maven("https://repo.aikar.co/nexus/content/groups/aikar/")
        maven("https://clojars.org/repo/")
        maven("https://mvn.wesjd.net/")
    }

    // Legacy soft-dependencies drag in ancient org.bukkit:bukkit artifacts
    // that provide the same capability as the Canvas API. Always pick Canvas.
    configurations.configureEach {
        resolutionStrategy.capabilitiesResolution {
            withCapability("org.bukkit:bukkit") {
                // The NMS wrapper compiles against the full Spigot server jar
                // (Mojang-mapped classes canvas-api does not ship), so it must
                // not be capability-swapped to canvas-api.
                if (path != ":mythiclib-v26_1_2") {
                    select("io.canvasmc.canvas:canvas-api:26.1.2.build.+")
                }
            }
        }
    }
}
