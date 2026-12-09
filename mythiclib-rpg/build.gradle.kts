plugins {
    id("org.gradle.java-library")
}

dependencies {
    compileOnly(project(":mythiclib-plugin"))
    compileOnly(libs.canvas.api)

    // Optional RPG plugin integrations (checked at runtime, no transitives).
    compileOnly(libs.heroes) { isTransitive = false }
    compileOnly(libs.mcmmo) { isTransitive = false }
    compileOnly(libs.mcrpg) { isTransitive = false }
    compileOnly(libs.rpl) { isTransitive = false }
    compileOnly(libs.skillspro) { isTransitive = false }
    compileOnly(libs.battlelevels) { isTransitive = false }
    compileOnly(libs.skillapi) { isTransitive = false }
    compileOnly(libs.racesandclasses) { isTransitive = false }
    compileOnly(libs.aureliumskills) { isTransitive = false }
    compileOnly(libs.fabled) { isTransitive = false }
    // Transitives allowed: AuraSkillsApi lives in the separate
    // auraskills-api artifact that api-bukkit depends on.
    compileOnly(libs.auraskills.api.bukkit) {
        exclude(group = "org.spongepowered")
    }
}
