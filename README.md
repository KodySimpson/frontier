# Frontier

Frontier is the Survival+ mod built throughout the Minecraft Fabric 26.2 Mega Course.

This branch is the Part 4 checkpoint: **Recipes**. It builds on Part 3 by manually adding a shaped crafting recipe and recipe-book unlock advancement for the Flint Knife, making the item obtainable in survival without introducing data generation yet.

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

## Part 4 recipe map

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
|       |-- fabric.mod.json
|       `-- data/frontier/
|           |-- advancement/recipes/tools/flint_knife.json
|           `-- recipe/flint_knife.json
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
- `recipe/flint_knife.json` defines the flint-over-stick shaped crafting rule.
- The recipe advancement unlocks that rule in the player's equipment recipe book when they obtain flint.
- The recipe and advancement remain hand-authored so Part 10 can automate familiar data rather than introduce data generation before it has a purpose.

The Flint Knife remains a basic, unstackable `Item` in Part 4. Part 5 introduces tags and Part 6 adds the knife's custom survival behavior.

The complete mod will live on `main` when the series is finished. Each episode has a permanent branch such as `part-03-items` or `part-04-recipes`.
