package io.github.kodysimpson.frontier.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.block.FrontierBlocks;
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

/**
 * Generates Frontier's visible Fieldcraft advancement tree.
 */
public final class FrontierAdvancementProvider extends FabricAdvancementProvider {
	private static final Identifier ROOT_BACKGROUND = Identifier.withDefaultNamespace(
			"gui/advancements/backgrounds/adventure"
	);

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
		AdvancementHolder root = builder()
				.display(
						FrontierItems.FLINT_KNIFE,
						Component.translatable("advancement.frontier.fieldcraft.root.title"),
						Component.translatable("advancement.frontier.fieldcraft.root.description"),
						ROOT_BACKGROUND,
						AdvancementType.TASK,
						false,
						false,
						false
				)
				.addCriterion(
						"has_flint_knife",
						InventoryChangeTrigger.TriggerInstance.hasItems(FrontierItems.FLINT_KNIFE)
				)
				.save(output, id("root"));

		AdvancementHolder gatherPlantFiber = builder()
				.parent(root)
				.display(
						FrontierItems.PLANT_FIBER,
						Component.translatable("advancement.frontier.fieldcraft.gather_plant_fiber.title"),
						Component.translatable("advancement.frontier.fieldcraft.gather_plant_fiber.description"),
						null,
						AdvancementType.TASK,
						true,
						true,
						false
				)
				.addCriterion(
						"has_plant_fiber",
						InventoryChangeTrigger.TriggerInstance.hasItems(FrontierItems.PLANT_FIBER)
				)
				.save(output, id("gather_plant_fiber"));

		builder()
				.parent(gatherPlantFiber)
				.display(
						FrontierBlocks.TRAIL_MARKER,
						Component.translatable("advancement.frontier.fieldcraft.mark_the_way.title"),
						Component.translatable("advancement.frontier.fieldcraft.mark_the_way.description"),
						null,
						AdvancementType.TASK,
						true,
						true,
						false
				)
				.addCriterion(
						"has_trail_marker",
						InventoryChangeTrigger.TriggerInstance.hasItems(FrontierBlocks.TRAIL_MARKER)
				)
				.save(output, id("mark_the_way"));

		AdvancementHolder saltOfTheEarth = builder()
				.parent(gatherPlantFiber)
				.display(
						FrontierItems.ROCK_SALT,
						Component.translatable("advancement.frontier.fieldcraft.salt_of_the_earth.title"),
						Component.translatable("advancement.frontier.fieldcraft.salt_of_the_earth.description"),
						null,
						AdvancementType.TASK,
						true,
						true,
						false
				)
				.addCriterion(
						"has_rock_salt",
						InventoryChangeTrigger.TriggerInstance.hasItems(FrontierItems.ROCK_SALT)
				)
				.save(output, id("salt_of_the_earth"));

		builder()
				.parent(saltOfTheEarth)
				.display(
						FrontierItems.BANDAGE,
						Component.translatable("advancement.frontier.fieldcraft.field_medic.title"),
						Component.translatable("advancement.frontier.fieldcraft.field_medic.description"),
						null,
						AdvancementType.GOAL,
						true,
						true,
						false
				)
				.addCriterion(
						"has_bandage",
						InventoryChangeTrigger.TriggerInstance.hasItems(FrontierItems.BANDAGE)
				)
				.save(output, id("field_medic"));
	}

	private static Advancement.Builder builder() {
		// Part 9's handwritten tree intentionally opted out of telemetry.
		return new Advancement.Builder();
	}

	private static String id(String path) {
		return Frontier.id("fieldcraft/" + path).toString();
	}
}
