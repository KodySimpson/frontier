package io.github.kodysimpson.frontier.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/**
 * Frontier's build-time data generation entrypoint.
 */
public final class FrontierDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		// A later data generation part adds providers after viewers understand the files by hand.
		fabricDataGenerator.createPack();
	}
}
