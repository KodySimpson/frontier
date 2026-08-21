# Frontier

Frontier is the Survival+ mod built throughout the Minecraft Fabric 26.2 Mega Course.

This branch is the Part 5 checkpoint: **Tags**. It builds on Part 4 by replacing a hard-coded recipe ingredient with a reusable item tag and defining the block group that the Flint Knife will interact with in Part 6.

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

## Part 5 tag map

```text
src/
|-- main/
|   |-- java/io/github/kodysimpson/frontier/
|   |   |-- Frontier.java
|   |   `-- item/
|   |       |-- FrontierItemKeys.java
|   |       |-- FrontierItems.java
|   |       `-- FrontierCreativeTabs.java
|   `-- resources/
|       |-- assets/frontier/lang/en_us.json
|       |-- fabric.mod.json
|       `-- data/frontier/
|           |-- advancement/recipes/tools/flint_knife.json
|           |-- recipe/flint_knife.json
|           `-- tags/
|               |-- block/plant_fiber_sources.json
|               `-- item/knife_blade_materials.json
`-- client/
    |-- java/io/github/kodysimpson/frontier/
    |   |-- client/FrontierClient.java
    |   `-- datagen/FrontierDataGenerator.java
    `-- resources/assets/frontier/
        |-- items/flint_knife.json
        |-- models/item/flint_knife.json
        `-- textures/item/flint_knife.png
```

- `FrontierItemKeys` gives each item a registry-specific key such as `frontier:flint_knife`.
- `FrontierItems` constructs and registers the item with Minecraft's item registry.
- `FrontierCreativeTabs` provides a reusable Frontier tab and places the Flint Knife inside it.
- The common `en_us.json` translates the item, creative tab, and item-tag name. Keeping it in `src/main/resources` also makes the tag name visible to dedicated-server integration checks.
- The client item selects the model, the handheld model selects the texture, and the PNG supplies the pixels.
- `knife_blade_materials.json` defines a reusable item group that currently contains flint.
- The Flint Knife recipe and recipe-book unlock both consume that item tag instead of naming flint directly.
- `plant_fiber_sources.json` groups short grass, tall grass, fern, and large fern for the harvesting behavior added in Part 6.
- Item and block tags live in separate folders because they belong to different registries, even when their identifiers use the same namespace.
- The tags, recipe, and advancement remain hand-authored so Part 10 can automate familiar data rather than introduce data generation before it has a purpose.

The Flint Knife remains a basic, unstackable `Item` in Part 5. Part 6 will introduce a custom item class and use `frontier:plant_fiber_sources` from Java when the knife harvests plant fiber.

The complete mod will live on `main` when the series is finished. Each episode has a permanent branch such as `part-04-recipes` or `part-05-tags`.
