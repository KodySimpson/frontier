package io.github.kodysimpson.frontier.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/**
 * Frontier's build-time data generation entrypoint.
 */
public final class FrontierDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

		pack.addProvider(FrontierModelProvider::new);
		pack.addProvider(FrontierLanguageProvider::new);
		pack.addProvider(FrontierBlockTagProvider::new);
		pack.addProvider(FrontierItemTagProvider::new);
		pack.addProvider(FrontierRecipeProvider::new);
		pack.addProvider(FrontierBlockLootTableProvider::new);
		pack.addProvider(FrontierEntityLootTableProvider::new);
		pack.addProvider(FrontierAdvancementProvider::new);
	}
}
