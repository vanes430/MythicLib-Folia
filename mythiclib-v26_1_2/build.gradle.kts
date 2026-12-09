plugins {
    id("org.gradle.java-library")
}

// The single NMS wrapper, for Canvas 26.1.2. Compiled against the Spigot
// 26.1.2 server jar (full server classes incl. Mojang-mapped NMS, which
// neither canvas-api nor paper-api ship); at runtime these classes are
// provided by the Canvas server itself, whose NMS signatures match.
dependencies {
    compileOnly(project(":mythiclib-plugin"))
    compileOnly(libs.spigot.server)
    // Bukkit API + Bungee chat classes live in the shaded spigot-api jar.
    compileOnly("org.spigotmc:spigot-api:26.1.2-R0.1-SNAPSHOT:shaded")
    compileOnly(libs.authlib)
    compileOnly(libs.datafixerupper)
    compileOnly(libs.brigadier)
    compileOnly(libs.netty.all)
}
