package io.github.kodysimpson.frontier.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/**
 * Frontier's build-time data generation entrypoint.
 */
public final class FrontierDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		// Part 4 adds providers for models, translations, recipes, loot, tags, and advancements.
		fabricDataGenerator.createPack();
	}
}
