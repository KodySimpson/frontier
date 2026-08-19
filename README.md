# Frontier

Frontier is the Survival+ mod built throughout the Minecraft Fabric 26.2 Mega Course.

This branch is the Part 3 checkpoint: **Items**. It builds on Part 2 by manually registering Frontier's first item—the Flint Knife—and wiring its translation, creative tab, client item, handheld model, and texture together.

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

## Part 3 item map

```text
src/
|-- main/
|   |-- java/io/github/kodysimpson/frontier/
|   |   |-- Frontier.java
|   |   `-- item/
|   |       |-- FrontierItemKeys.java
|   |       |-- FrontierItems.java
|   |       `-- FrontierCreativeTabs.java
|   `-- resources/fabric.mod.json
`-- client/
    |-- java/io/github/kodysimpson/frontier/
    |   |-- client/FrontierClient.java
    |   `-- datagen/FrontierDataGenerator.java
    `-- resources/assets/frontier/
        |-- items/flint_knife.json
        |-- lang/en_us.json
        |-- models/item/flint_knife.json
        `-- textures/item/flint_knife.png
```

- `FrontierItemKeys` gives each item a registry-specific key such as `frontier:flint_knife`.
- `FrontierItems` constructs and registers the item with Minecraft's item registry.
- `FrontierCreativeTabs` provides a reusable Frontier tab and places the Flint Knife inside it.
- `en_us.json` translates both the item and creative-tab names.
- The client item selects the model, the handheld model selects the texture, and the PNG supplies the pixels.
- These resource files are maintained manually in this checkpoint so Part 4 can show exactly what data generation replaces.

The Flint Knife is intentionally a basic, unstackable `Item` in Part 3. Its custom survival behavior arrives in Part 5.

The complete mod will live on `main` when the series is finished. Each episode has a permanent branch such as `part-02-first-mod` or `part-03-items`.
