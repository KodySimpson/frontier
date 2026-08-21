package io.github.kodysimpson.frontier.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.block.FrontierBlocks;
import io.github.kodysimpson.frontier.item.FrontierItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;

/**
 * Generates loot tables for Frontier's blocks.
 */
public final class FrontierBlockLootTableProvider extends FabricBlockLootSubProvider {
	public FrontierBlockLootTableProvider(
			FabricPackOutput output,
			CompletableFuture<HolderLookup.Provider> registryLookup
	) {
		super(output, registryLookup);
	}

	@Override
	public void generate() {
		dropSelf(FrontierBlocks.TRAIL_MARKER);
		add(
				FrontierBlocks.ROCK_SALT_ORE,
				block -> createOreDrop(block, FrontierItems.ROCK_SALT)
						.setRandomSequence(Frontier.id("blocks/rock_salt_ore"))
		);
		dropSelf(FrontierBlocks.COOKING_POT);
	}
}
