# TuTienVN

A Minecraft **1.21.10** mod project using **Minecraft Forge 60.1.18**.

## Requirements

- JDK 21 (64-bit)
- Gradle 9.3.0 (the CI build uses this version)
- Minecraft Forge 60.1.18

## Build

From the repository root:

```bash
gradle build
```

The built mod JAR will be in `build/libs/`.

## Run a development client

```bash
gradle runClient
```

## Current playable slice: cultivation foundation

The first gameplay slice adds server-authoritative, persistent player cultivation data.

- Every player starts in **Luyện Khí** with 0 spiritual Qi.
- Hold **Shift** while standing still on the ground to meditate.
- Meditation grants **1 spiritual Qi every 5 seconds**.
- Run `/tutienvn status` to view your realm, current Qi, and the next breakthrough requirement.
- Run `/tutienvn breakthrough` once you have enough Qi.
- The nine mortal realms are implemented in order: Luyện Khí, Trúc Cơ, Kim Đan, Nguyên Anh, Hóa Thần, Luyện Hư, Hợp Thể, Đại Thừa, Độ Kiếp.
- Cultivation data is stored on the player and copied on death/respawn.

This is an initial gameplay foundation, not the complete RPG. A dedicated cultivation screen, HUD, techniques, combat and world content are subsequent implementation stages.

## Project layout

- `src/main/java/vn/tutienvn/` — Java source
- `src/main/java/vn/tutienvn/cultivation/` — player cultivation data, capability, meditation and commands
- `src/main/resources/META-INF/mods.toml` — Forge mod metadata
- `src/main/resources/pack.mcmeta` — resource pack metadata
- `build.gradle` — ForgeGradle build configuration

## Version configuration

Minecraft and Forge versions are configured in `gradle.properties`.
