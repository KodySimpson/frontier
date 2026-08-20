package io.github.kodysimpson.frontier.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.item.FrontierItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Generates Frontier's player-facing advancement tree. */
public final class FrontierAdvancementProvider extends FabricAdvancementProvider {
	public FrontierAdvancementProvider(
			FabricPackOutput output,
			CompletableFuture<HolderLookup.Provider> registryLookup
	) {
		super(output, registryLookup);
	}

	@Override
	public void generateAdvancement(
			HolderLookup.Provider registryLookup,
			Consumer<AdvancementHolder> output
	) {
		Advancement.Builder.advancement()
				.display(
						FrontierItems.FLINT_KNIFE,
						Component.translatable("advancements.frontier.fieldcraft.root.title"),
						Component.translatable("advancements.frontier.fieldcraft.root.description"),
						Identifier.withDefaultNamespace("gui/advancements/backgrounds/adventure"),
						AdvancementType.TASK,
						true,
						true,
						false
				)
				.addCriterion(
						"has_flint_knife",
						InventoryChangeTrigger.TriggerInstance.hasItems(FrontierItems.FLINT_KNIFE)
				)
				.save(output, Frontier.id("fieldcraft/root"));
	}
}
