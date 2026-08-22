# Frontier

Frontier is a Fabric survival-expansion mod for Minecraft Java 26.2. It is the finished project built throughout the Minecraft Fabric 26.2 Mega Course: each permanent `part-*` branch preserves one teachable checkpoint, while version 1.0.0 brings those systems together as a playable whole.

## What Frontier adds

- Fieldcraft tools, plant fiber, rope, Trail Markers, bandages, herbs, and rock salt
- Hydration and stamina systems with a synced HUD and a Quick Drink keybind
- A reusable Canteen that stores untreated or purified water
- A four-slot Cooking Pot with heat, water transfer, purification, and custom recipes
- Herbal Tea, Herb Stew, and Boar Stew with survival-stat restoration
- Boars with pack defense, forest and taiga spawning, hunting drops, and food recipes
- Data-generated models, language entries, tags, recipes, loot tables, and advancements
- Focused `/survival` utility and moderation commands

## Requirements

- Minecraft Java 26.2
- Fabric Loader 0.19.3 or newer
- Fabric API 0.157.0+26.2
- Java 25 when building from source

## Install

1. Install Fabric Loader for Minecraft 26.2.
2. Put Fabric API and `frontier-1.0.0.jar` in the instance's `mods` folder.
3. Start Minecraft with that Fabric profile.

The distributable is the shortest JAR name in `build/libs/`. The `-sources` and `-gametest` JARs are development artifacts, not the player mod.

## First steps

1. Craft a Flint Knife with flint above a stick, then use it to clear grass and ferns for Plant Fiber and Wild Herbs.
2. Combine three Plant Fiber into Rope. Rope unlocks the Canteen, Trail Marker, and other early Fieldcraft recipes.
3. Fill a Canteen from a source-water block and press `V` to Quick Drink when hydration falls. Sprinting and jumping consume stamina, while resting with hydration remaining restores it.
4. Place a Cooking Pot above a lit campfire or soul campfire, or above a magma block. Transfer water with a Canteen or water bucket, then use its four slots to cook drinks and stews.
5. Follow the Fieldcraft advancements toward Rock Salt, bandages, trail marking, and hunting Boars in forests and taigas.

## Controls and commands

- **Quick Drink** defaults to `V` and drinks one serving from a Canteen in either hand or the hotbar.
- `/survival` shows the command overview.
- `/survival stats` reports your current hydration and stamina.
- Moderator-only subcommands provide the Fieldcraft kit, materials, Canteen setup, stat controls, and needs reset used throughout the course.

## Known limitations

- Version 1.0.0 targets Minecraft Java 26.2 and its pinned Fabric toolchain; older or newer Minecraft versions are not supported by this release candidate.
- Cooking Pot recipes are custom workstation recipes and intentionally do not appear in the vanilla recipe book.
- Frontier currently ships only the `en_us` localization.
- Automated local and GitHub Actions gates pass, but the course author's final manual visual and gameplay acceptance is still pending before tagging or publishing the release.

## Feedback and source

Report reproducible problems through [GitHub Issues](https://github.com/KodySimpson/frontier/issues), including the Minecraft, Fabric Loader, and Fabric API versions plus relevant logs. The complete course project is available in the [Frontier source repository](https://github.com/KodySimpson/frontier).

## Build and test

Run commands from the repository root. On Windows, use the checked-in Gradle wrapper:

```powershell
.\gradlew.bat test
.\gradlew.bat runGameTest
.\gradlew.bat runProductionClientGameTest
.\gradlew.bat runDatagen
.\gradlew.bat build
```

`test` runs pure component and clamping checks. `runGameTest` runs deterministic server GameTests for the jump mixin, Cooking Pot transaction, and Boar pack behavior. `runProductionClientGameTest` launches the built mod in an automated production client, waits for chunks to render with Fabric's bounded test connection, captures a screenshot, and exits without manual input.

Data generation writes tracked output to `src/main/generated`. A second unchanged datagen run should leave the Git worktree clean.

## Course branch map

Each episode has a permanent branch such as `part-04-recipes`, `part-10-data-generation`, or `part-20-wildlife-hunting`. The final course checkpoint is `part-21-debugging-testing-publishing`; `main` is reserved for the completed mod.

See [CHANGELOG.md](CHANGELOG.md) for the 1.0.0 feature record, [CREDITS.md](CREDITS.md) for acknowledgements, and [RELEASE_CHECKLIST.md](RELEASE_CHECKLIST.md) for the release-candidate verification record.

## Primary development references

- [Fabric documentation](https://docs.fabricmc.net/)
- [Fabric template generator](https://fabricmc.net/develop/template/)
- [Fabric automated testing guide](https://docs.fabricmc.net/develop/automatic-testing)
- [Fabric production run tasks](https://docs.fabricmc.net/develop/loom/production-run-tasks)
