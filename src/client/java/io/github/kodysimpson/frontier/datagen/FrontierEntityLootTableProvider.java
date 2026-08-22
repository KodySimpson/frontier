package io.github.kodysimpson.frontier.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.entity.FrontierEntities;
import io.github.kodysimpson.frontier.item.FrontierItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricEntityLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/**
 * Generates entity rewards using the same ordered count, smelt, and Looting
 * pipeline as current vanilla livestock tables.
 */
public final class FrontierEntityLootTableProvider extends FabricEntityLootSubProvider {
	public FrontierEntityLootTableProvider(
			FabricPackOutput output,
			CompletableFuture<HolderLookup.Provider> registryLookup
	) {
		super(output, registryLookup);
	}

	@Override
	public void generate() {
		add(
				FrontierEntities.BOAR,
				LootTable.lootTable()
						.withPool(
								LootPool.lootPool()
										.setRolls(ConstantValue.exactly(1.0F))
										.add(
												LootItem.lootTableItem(FrontierItems.RAW_BOAR_MEAT)
														.apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
														.apply(SmeltItemFunction.smelted().when(shouldSmeltLoot()))
														.apply(
																EnchantedCountIncreaseFunction.lootingMultiplier(
																		registries,
																		UniformGenerator.between(0.0F, 1.0F)
																)
														)
										)
						)
						.withPool(
								LootPool.lootPool()
										.setRolls(ConstantValue.exactly(1.0F))
										.add(
												LootItem.lootTableItem(FrontierItems.BOAR_HIDE)
														.apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
														.apply(
																EnchantedCountIncreaseFunction.lootingMultiplier(
																		registries,
																		UniformGenerator.between(0.0F, 1.0F)
																)
														)
										)
						)
						.setRandomSequence(Frontier.id("entities/boar"))
		);
	}
}
