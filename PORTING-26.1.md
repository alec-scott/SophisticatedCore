# Sophisticated Core: Fabric 26.1.2 port

Unofficial port of Sophisticated Core (P3pp3rF1y) to Fabric on Minecraft 26.1.2. It starts from upstream's NeoForge
`26.1` branch (release 1.5.44, commit `d2da0dc9`) and lives on branch `26.1-fabric`.

Sophisticated Core, Sophisticated Backpacks and Sophisticated Backpacks Create Integration are All Rights Reserved.
The author gave permission for this port to be published on GitHub for a private modpack launcher only. Do not
publish it anywhere else (no Modrinth or CurseForge) and do not share it beyond that.

Port order: Sophisticated Core, then Sophisticated Backpacks (`Documents/git/SophisticatedBackpacks`), then the
Create integration (`Documents/git/SophisticatedBackpacksCreateIntegration`). Core is published to maven local
(`./gradlew publishToMavenLocal`) for the other two.

## Build

- Loom 1.17.20 (non-remapping), Gradle 9.5.1, Java 25, Fabric Loader 0.20.1, Fabric API 0.155.3+26.1.2.
- Config: Forge Config API Port 26.1.5 (keeps `ModConfigSpec` and the same TOML files).
- Version: `<upstream>+mc26.1.2-fabric.<port build>` (`upstream_version`, `port_build` in `gradle.properties`).
- Datagen is not run; the committed `src/generated/resources` are used (package `data` is excluded from compile).

## NeoForge to Fabric

NeoForge-shaped compatibility layer: `net.p3pp3rf1y.sophisticatedcore.port` (based on the one written for the Extra
Utilities Reborn port). Sophisticated Backpacks and the Create integration use it too.

| NeoForge | Fabric port |
|---|---|

## Compat

| Upstream compat | Fabric 26.1.2 |
|---|---|

## Log

- 2026-11-30: branch created, Gradle build replaced with Loom.

## TODO
