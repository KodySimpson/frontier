package io.github.kodysimpson.frontier.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.kodysimpson.frontier.block.FrontierBlockItemIds;
import io.github.kodysimpson.frontier.tag.FrontierBlockTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

/**
 * Generates Frontier's block tags and vanilla mining-tool membership.
 */
public final class FrontierBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
	public FrontierBlockTagProvider(
			FabricPackOutput output,
			CompletableFuture<HolderLookup.Provider> registryLookup
	) {
		super(output, registryLookup);
	}

	@Override
	protected void addTags(HolderLookup.Provider registryLookup) {
		builder(FrontierBlockTags.PLANT_FIBER_SOURCES).add(
				Blocks.SHORT_GRASS.builtInRegistryHolder().key(),
				Blocks.TALL_GRASS.builtInRegistryHolder().key(),
				Blocks.FERN.builtInRegistryHolder().key(),
				Blocks.LARGE_FERN.builtInRegistryHolder().key()
		);
		builder(FrontierBlockTags.WILD_HERB_SOURCES).add(
				Blocks.FERN.builtInRegistryHolder().key(),
				Blocks.LARGE_FERN.builtInRegistryHolder().key()
		);
		builder(FrontierBlockTags.COOKING_POT_HEAT_SOURCES).add(
				Blocks.CAMPFIRE.builtInRegistryHolder().key(),
				Blocks.SOUL_CAMPFIRE.builtInRegistryHolder().key(),
				Blocks.MAGMA_BLOCK.builtInRegistryHolder().key()
		);
		builder(BlockTags.MINEABLE_WITH_PICKAXE).add(FrontierBlockItemIds.ROCK_SALT_ORE);
	}
}
