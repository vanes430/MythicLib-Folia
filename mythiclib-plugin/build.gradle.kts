description = "A hard dependency for the MMO plugins."

plugins {
    id("org.gradle.java-library")
}

dependencies {
    // Shaded into the dist fat jar (relocated there), as in the old Maven build.
    implementation(libs.hikari) {
        exclude(group = "org.slf4j")
    }
    implementation(libs.bstats.bukkit)
    implementation(libs.gson)
    implementation(libs.crunch)
    implementation(libs.anvilgui)

    // The one and only target platform.
    compileOnly(libs.canvas.api)
    compileOnly(libs.authlib)
    compileOnly(libs.netty.all)

    // Soft dependencies (compile-only, checked at runtime). Transitives are
    // not resolved: several of these plugins use dead/legacy repositories
    // whose POM parents no longer exist.
    compileOnly(libs.placeholderapi) { isTransitive = false }
    // Transitives allowed: the spigot artifact alone carries no API classes.
    compileOnly(libs.packetevents.spigot)
    // Selective MythicMobs API jar extracted from the premium 5.12.1 jar
    // (see tools/extract-mythicmobs-api.py) - compile-only, provided by the
    // MythicMobs plugin itself at runtime.
    compileOnly(files("../libs/mythicmobs-api-slim.jar"))
    compileOnly(libs.profile.api) { isTransitive = false }
    compileOnly(libs.nbt.api.plugin) { isTransitive = false }
    compileOnly(libs.worldguard.bukkit) {
        isTransitive = false
        artifact { classifier = "dist" }
    }
    compileOnly(libs.worldedit.bukkit) {
        isTransitive = false
        artifact { classifier = "dist" }
    }
    compileOnly(libs.glowapi) { isTransitive = false }
    compileOnly(libs.holographicdisplays.api) { isTransitive = false }
    compileOnly(libs.holograms) { isTransitive = false }
    compileOnly(libs.trhologram) { isTransitive = false }
    compileOnly(libs.mcmmo) { isTransitive = false }
    compileOnly(libs.cmi) { isTransitive = false }
    compileOnly(libs.cmilib) { isTransitive = false }
    compileOnly(libs.residence) {
        isTransitive = false
        artifact { classifier = "phoenix" }
    }
    compileOnly(libs.spartan) { isTransitive = false }
    compileOnly(libs.fabled) { isTransitive = false }
    compileOnly(libs.coretools.api) { isTransitive = false }
    compileOnly(libs.realdualwield) { isTransitive = false }
    compileOnly(libs.dualwield) { isTransitive = false }

    testImplementation(libs.canvas.api)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.withType<ProcessResources>().configureEach {
    val pv = version.toString()
    inputs.property("projectVersion", pv)
    filesMatching("plugin.yml") {
        expand("version" to pv, "description" to project.description.toString())
    }
}
