package io.github.kodysimpson.frontier.datagen;

import io.github.kodysimpson.frontier.item.FrontierItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;

/** Generates Frontier's block states, block models, item models, and client items. */
public final class FrontierModelProvider extends FabricModelProvider {
	public FrontierModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators blockModelGenerators) {
		// Frontier does not register blocks until Part 7.
	}

	@Override
	public void generateItemModels(ItemModelGenerators itemModelGenerators) {
		itemModelGenerators.generateFlatItem(FrontierItems.FLINT_KNIFE, ModelTemplates.FLAT_HANDHELD_ITEM);
	}

	@Override
	public String getName() {
		return "Frontier Models";
	}
}
