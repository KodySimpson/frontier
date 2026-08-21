package io.github.kodysimpson.frontier.block;

import java.util.function.Function;

import io.github.kodysimpson.frontier.Frontier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Block instances and matching block items registered by Frontier.
 */
public final class FrontierBlocks {
	public static final Block TRAIL_MARKER = register(
			FrontierBlockItemIds.TRAIL_MARKER,
			TrailMarkerBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.WOOD)
					.strength(0.8F)
					.sound(SoundType.WOOD)
					.noOcclusion()
	);

	private static Block register(
			BlockItemId id,
			Function<BlockBehaviour.Properties, Block> blockFactory,
			BlockBehaviour.Properties properties
	) {
		Block block = register(id.block(), blockFactory, properties);
		BlockItem blockItem = new BlockItem(
				block,
				new Item.Properties().useBlockDescriptionPrefix().setId(id.item())
		);
		Registry.register(BuiltInRegistries.ITEM, id.item(), blockItem);
		return block;
	}

	private static Block register(
			ResourceKey<Block> blockKey,
			Function<BlockBehaviour.Properties, Block> blockFactory,
			BlockBehaviour.Properties properties
	) {
		Block block = blockFactory.apply(properties.setId(blockKey));
		return Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
	}

	public static void initialize() {
		Frontier.LOGGER.info("Registered block {}.", BuiltInRegistries.BLOCK.getKey(TRAIL_MARKER));
		Frontier.LOGGER.info("Registered block item {}.", BuiltInRegistries.ITEM.getKey(TRAIL_MARKER.asItem()));
	}

	private FrontierBlocks() {
	}
}
