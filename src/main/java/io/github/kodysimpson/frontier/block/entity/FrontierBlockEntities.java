package io.github.kodysimpson.frontier.block.entity;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.block.FrontierBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Block entity types registered by Frontier.
 */
public final class FrontierBlockEntities {
	public static final BlockEntityType<CookingPotBlockEntity> COOKING_POT = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			Frontier.id("cooking_pot"),
			FabricBlockEntityTypeBuilder.create(
					CookingPotBlockEntity::new,
					FrontierBlocks.COOKING_POT
			).build()
	);

	public static void initialize() {
		Frontier.LOGGER.info(
				"Registered block entity type {}.",
				BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(COOKING_POT)
		);
	}

	private FrontierBlockEntities() {
	}
}
