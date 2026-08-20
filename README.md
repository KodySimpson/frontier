# Frontier

Frontier is the Survival+ mod built throughout the Minecraft Fabric 26.2 Mega Course.

This branch is the Part 4 checkpoint: **Data Generation**. It builds on Part 3 by replacing the Flint Knife's hand-written resource JSON with repeatable Java providers, then generates its recipe, recipe unlock, item tag, loot table, and first Frontier advancement.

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

## Part 4 datagen map

```text
src/
|-- main/
|   |-- generated/
|   |   |-- assets/frontier/          # Models, client items, and translations
|   |   `-- data/frontier/            # Recipes, advancements, loot tables, and tags
|   |-- java/io/github/kodysimpson/frontier/
|   |   |-- loot/FrontierLootTables.java
|   |   `-- tag/FrontierItemTags.java
|   `-- resources/fabric.mod.json
`-- client/
    |-- java/io/github/kodysimpson/frontier/
    |   |-- client/FrontierClient.java
    |   `-- datagen/
    |       |-- FrontierDataGenerator.java
    |       |-- FrontierModelProvider.java
    |       |-- FrontierEnglishLanguageProvider.java
    |       |-- FrontierRecipeProvider.java
    |       |-- FrontierItemTagProvider.java
    |       |-- FrontierChestLootTableProvider.java
    |       `-- FrontierAdvancementProvider.java
    `-- resources/assets/frontier/textures/item/flint_knife.png
```

- `FrontierDataGenerator` creates one pack and registers each focused provider.
- Client-resource providers generate the Flint Knife's handheld model, client item, and US English translations.
- Server-data providers generate a shaped Flint Knife recipe, its automatic recipe-unlock advancement, the `frontier:fieldcraft_tools` item tag, a `frontier:chests/trail_cache` loot table, and the visible `frontier:fieldcraft/root` advancement.
- The texture remains hand-authored; datagen writes structured data, not pixel art.
- Run `.\gradlew.bat runDatagen` after changing a provider. Commit both provider code and the generated output so the branch works immediately after cloning.

The Trail Cache loot table is deliberately standalone in this checkpoint. Test it with `/loot give @s loot frontier:chests/trail_cache`; a later world-generation part can attach it to a structure container.

The Flint Knife remains a basic, unstackable `Item`. Its custom survival behavior arrives in Part 5.

The complete mod will live on `main` when the series is finished. Each episode has a permanent branch such as `part-03-items` or `part-04-data-generation`.
