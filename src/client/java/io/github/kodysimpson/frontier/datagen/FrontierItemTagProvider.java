package io.github.kodysimpson.frontier.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.kodysimpson.frontier.tag.FrontierItemTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Items;

/**
 * Generates Frontier's item tags.
 */
public final class FrontierItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
	public FrontierItemTagProvider(
			FabricPackOutput output,
			CompletableFuture<HolderLookup.Provider> registryLookup
	) {
		super(output, registryLookup);
	}

	@Override
	protected void addTags(HolderLookup.Provider registryLookup) {
		builder(FrontierItemTags.KNIFE_BLADE_MATERIALS).add(
				Items.FLINT.builtInRegistryHolder().key()
		);
	}
}
