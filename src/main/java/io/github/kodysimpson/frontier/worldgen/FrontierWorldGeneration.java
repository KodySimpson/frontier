package io.github.kodysimpson.frontier.worldgen;

import io.github.kodysimpson.frontier.Frontier;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Connects Frontier's data-driven placed features to Minecraft biomes.
 */
public final class FrontierWorldGeneration {
	public static final ResourceKey<PlacedFeature> ROCK_SALT_ORE = ResourceKey.create(
			Registries.PLACED_FEATURE,
			Frontier.id("rock_salt_ore")
	);

	public static void initialize() {
		BiomeModifications.addFeature(
				BiomeSelectors.foundInOverworld(),
				GenerationStep.Decoration.UNDERGROUND_ORES,
				ROCK_SALT_ORE
		);
		Frontier.LOGGER.info("Added placed feature {} to Overworld biomes.", ROCK_SALT_ORE.identifier());
	}

	private FrontierWorldGeneration() {
	}
}
