
### Using MythicLib as dependency
Register the PhoenixDev repo
```
<repository>
    <id>phoenix</id>
    <url>https://nexus.phoenixdevt.fr/repository/maven-public/</url>
</repository>
```
Then add MythicLib-dist as dependency
```
<dependency>
    <groupId>io.lumine</groupId>
    <artifactId>MythicLib-dist</artifactId>
    <version>1.7.1-SNAPSHOT</version>
    <scope>provided</scope>
    <optional>true</optional>
</dependency>
```

### Compiling MythicLib

This fork targets exactly one platform: **Canvas 26.1.2** (the Folia-based
Paper fork) on **JDK 25**. All pre-26.1.2 version wrapper modules
(1.14 through 1.21 and 26.1) were removed, along with the Maven build.

Requirements: JDK 25. No BuildTools run is needed anymore — the 26.1.2
wrapper compiles against the Spigot 26.1.2 server jar from the Phoenix
repo, and the plugin module against the Canvas API
(`io.canvasmc.canvas:canvas-api:26.1.2.build.+`, resolved dynamically).

```shell
./gradlew build
```

This builds all modules and runs the unit tests. The deployable fat jar
(plugin + RPG integrations + 26.1.2 NMS wrapper, with the usual
relocations) is written to `target/MythicLib-1.7.1-SNAPSHOT.jar`.

Module layout:

- `mythiclib-plugin` — the plugin itself (compiled against Canvas API)
- `mythiclib-rpg` — optional RPG-plugin integrations (AuraSkills, mcMMO, …)
- `mythiclib-v26_1_2` — the single NMS `VersionWrapper` for 26.1.2
- `mythiclib-dist` — packaging only; produces the fat jar in `target/`

Note: Folia scheduler migration (direct Folia API at call sites) is the
next step after this build conversion — the plugin still uses the legacy
Bukkit scheduler in its skill/timer code paths.
