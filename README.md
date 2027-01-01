# TuTienVN

A Minecraft **1.21.10** mod project using **Minecraft Forge 60.1.18**.

## Requirements

- JDK 21 (64-bit)
- Gradle 8.14 or a compatible Gradle installation
- Minecraft Forge MDK / ForgeGradle 7.x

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

## Project layout

- `src/main/java/vn/tutienvn/` — Java source
- `src/main/resources/META-INF/mods.toml` — Forge mod metadata
- `src/main/resources/pack.mcmeta` — resource pack metadata
- `build.gradle` — ForgeGradle build configuration

## Version configuration

Minecraft and Forge versions are configured in `gradle.properties`. The initial target is Minecraft 1.21.10 / Forge 60.1.18.

## Note

This repository contains a clean starter scaffold, not a copy of the complete official Forge MDK archive. Generate and commit the Gradle wrapper for your local Gradle installation with `gradle wrapper` if you want a checked-in wrapper.
