package io.github.kodysimpson.frontier.datagen;

import java.util.Optional;

import io.github.kodysimpson.frontier.block.CookingPotBlock;
import io.github.kodysimpson.frontier.block.FrontierBlocks;
import io.github.kodysimpson.frontier.item.FrontierItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

/**
 * Generates Frontier's blockstates, client item definitions, and conventional models.
 */
public final class FrontierModelProvider extends FabricModelProvider {
	public FrontierModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators blockModels) {
		blockModels.createTrivialCube(FrontierBlocks.ROCK_SALT_ORE);
		registerBlockItemModel(blockModels, FrontierBlocks.ROCK_SALT_ORE);

		Identifier trailMarkerModel = ModelLocationUtils.getModelLocation(FrontierBlocks.TRAIL_MARKER);
		blockModels.blockStateOutput.accept(
				MultiVariantGenerator.dispatch(
						FrontierBlocks.TRAIL_MARKER,
						BlockModelGenerators.plainVariant(trailMarkerModel)
				).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING)
		);
		registerBlockItemModel(blockModels, FrontierBlocks.TRAIL_MARKER);

		Identifier cookingPotModel = ModelLocationUtils.getModelLocation(FrontierBlocks.COOKING_POT);
		blockModels.blockStateOutput.accept(
				MultiVariantGenerator.dispatch(FrontierBlocks.COOKING_POT).with(
						BlockModelGenerators.createBooleanModelDispatch(
								CookingPotBlock.ACTIVE,
								BlockModelGenerators.plainVariant(cookingPotModel),
								BlockModelGenerators.plainVariant(cookingPotModel)
						)
				)
		);
		registerBlockItemModel(blockModels, FrontierBlocks.COOKING_POT);
	}

	@Override
	public void generateItemModels(ItemModelGenerators itemModels) {
		itemModels.generateFlatItem(FrontierItems.FLINT_KNIFE, ModelTemplates.FLAT_HANDHELD_ITEM);
		itemModels.generateFlatItem(FrontierItems.PLANT_FIBER, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(FrontierItems.ROPE, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(FrontierItems.WILD_HERBS, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(FrontierItems.ROCK_SALT, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(FrontierItems.BANDAGE, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(FrontierItems.CANTEEN, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(FrontierItems.HERBAL_TEA, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(FrontierItems.HERB_STEW, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(FrontierItems.BOAR_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(FrontierItems.RAW_BOAR_MEAT, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(FrontierItems.COOKED_BOAR_MEAT, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(FrontierItems.BOAR_HIDE, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(FrontierItems.BOAR_STEW, ModelTemplates.FLAT_ITEM);
	}

	private static void registerBlockItemModel(BlockModelGenerators blockModels, Block block) {
		Identifier itemModel = new ModelTemplate(
				Optional.of(ModelLocationUtils.getModelLocation(block)),
				Optional.empty()
		).create(
				ModelLocationUtils.getModelLocation(block.asItem()),
				new TextureMapping(),
				blockModels.modelOutput
		);
		blockModels.registerSimpleItemModel(block, itemModel);
	}
}
