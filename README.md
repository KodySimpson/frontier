# Frontier

Frontier is the Survival+ mod built throughout the Minecraft Fabric 26.2 Mega Course.

This branch is the Part 2 checkpoint: **Your First Mod and How Modding Works**. It contains a minimal mod that loads successfully without jumping ahead to Part 3's first custom item.

## Requirements

- Minecraft Java 26.2
- JDK 25
- IntelliJ IDEA 2025.3 or newer (recommended)

The Gradle wrapper downloads the correct Gradle version, so a system Gradle installation is not required.

## Starting from scratch

Use Fabric's [official Template Mod Generator](https://fabricmc.net/develop/template/) to create the initial project. For this checkpoint, choose:

- Mod Name: `Frontier`
- Custom Mod ID: `frontier`
- Package Name: `io.github.kodysimpson.frontier`
- Minecraft Version: `26.2`
- Data Generation: on
- Split client and common sources: on
- Kotlin and Kotlin Build Script: off

Download the ZIP, extract it to a simple development path such as `C:\Projects\frontier`, and open the folder containing `build.gradle` in IntelliJ. Fabric recommends the web generator as the normal creation workflow; cloning `fabric-example-mod` is the manual fallback.

## Useful commands

Run these from the repository root on Windows:

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
.\gradlew.bat runServer
.\gradlew.bat runDatagen
.\gradlew.bat genSources
```

The distributable mod JAR is created in `build/libs/`. Use the shortest JAR name; the `-sources` JAR is for developers and IDEs.

## Part 2 project map

```text
src/
|-- main/
|   |-- java/io/github/kodysimpson/frontier/Frontier.java
|   `-- resources/fabric.mod.json
`-- client/
    |-- java/io/github/kodysimpson/frontier/
    |   |-- client/FrontierClient.java
    |   `-- datagen/FrontierDataGenerator.java
    `-- resources/assets/frontier/lang/en_us.json
```

- `Frontier` is the common entrypoint and must be safe on both client and dedicated server.
- `FrontierClient` is the physical-client entrypoint for future rendering, key mappings, and screens.
- `FrontierDataGenerator` is the build-time entrypoint. Providers arrive in Part 4.
- `fabric.mod.json` tells Fabric Loader what the mod is, which code to call, and which versions it requires.
- `en_us.json` is an intentionally empty client asset ready for Part 3's first translation.

The complete mod will live on `main` when the series is finished. Each episode has a permanent branch such as `part-02-first-mod` or `part-03-items`.
