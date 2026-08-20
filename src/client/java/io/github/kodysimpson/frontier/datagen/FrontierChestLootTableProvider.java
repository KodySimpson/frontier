package io.github.kodysimpson.frontier.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import io.github.kodysimpson.frontier.item.FrontierItems;
import io.github.kodysimpson.frontier.loot.FrontierLootTables;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/** Generates container loot tables that Frontier can attach to structures later. */
public final class FrontierChestLootTableProvider extends SimpleFabricLootTableSubProvider {
	public FrontierChestLootTableProvider(
			FabricPackOutput output,
			CompletableFuture<HolderLookup.Provider> registryLookup
	) {
		super(output, registryLookup, LootContextParamSets.CHEST);
	}

	@Override
	public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
		output.accept(
				FrontierLootTables.TRAIL_CACHE,
				LootTable.lootTable()
						.withPool(LootPool.lootPool()
								.setRolls(ConstantValue.exactly(1))
								.add(LootItem.lootTableItem(FrontierItems.FLINT_KNIFE)))
						.withPool(LootPool.lootPool()
								.setRolls(UniformGenerator.between(2, 4))
								.add(LootItem.lootTableItem(Items.FLINT))
								.add(LootItem.lootTableItem(Items.STICK)))
		);
	}
}
