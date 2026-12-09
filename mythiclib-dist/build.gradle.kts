import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("org.gradle.java-library")
    id("com.gradleup.shadow") version "9.6.1"
    id("maven-publish")
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = "io.lumine"
            artifactId = "MythicLib-dist"
            version = project.version.toString()
            artifact(tasks.named<ShadowJar>("shadowJar").get().archiveFile) {
                builtBy(tasks.named("shadowJar"))
            }
        }
    }
}

// Packaging-only project, as the old Maven dist module was: merges the
// plugin, RPG integrations and the 26.1.2 NMS wrapper into one fat jar
// with the original relocations.
dependencies {
    implementation(project(":mythiclib-plugin"))
    implementation(project(":mythiclib-rpg"))
    implementation(project(":mythiclib-v26_1_2"))
}

tasks.named<ShadowJar>("shadowJar") {
    archiveBaseName.set("MythicLib")
    archiveClassifier.set("")
    archiveVersion.set(project.version.toString())
    destinationDirectory.set(layout.projectDirectory.dir("../target"))

    relocate("com.google.gson", "io.lumine.mythic.lib.gson")
    relocate("com.zaxxer.hikari", "io.lumine.mythic.lib.sql.hikari")
    relocate("redempt.crunch", "io.lumine.mythic.lib.crunch")
    relocate("org.bstats", "io.lumine.mythic.lib.metrics")
    relocate("net.wesjd.anvilgui", "io.lumine.mythic.lib.anvilgui")
    exclude("META-INF/**", "assets/**")
    dependencies {
        exclude { it.moduleGroup == "org.spigotmc" || it.moduleGroup == "io.canvasmc.canvas" }
    }
}

tasks.named("build") {
    dependsOn("shadowJar")
}

tasks.named<Jar>("jar") {
    enabled = false
}
