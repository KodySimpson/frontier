package io.github.kodysimpson.frontier.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.kodysimpson.frontier.block.FrontierBlocks;
import io.github.kodysimpson.frontier.entity.FrontierEntities;
import io.github.kodysimpson.frontier.item.FrontierCreativeTabs;
import io.github.kodysimpson.frontier.item.FrontierItems;
import io.github.kodysimpson.frontier.tag.FrontierItemTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

/**
 * Generates Frontier's English translations.
 */
public final class FrontierLanguageProvider extends FabricLanguageProvider {
	public FrontierLanguageProvider(
			FabricPackOutput output,
			CompletableFuture<HolderLookup.Provider> registryLookup
	) {
		super(output, registryLookup);
	}

	@Override
	public void generateTranslations(
			HolderLookup.Provider registryLookup,
			TranslationBuilder translations
	) {
		translations.add(FrontierBlocks.ROCK_SALT_ORE, "Rock Salt Ore");
		translations.add(FrontierBlocks.TRAIL_MARKER, "Trail Marker");
		translations.add(FrontierBlocks.COOKING_POT, "Cooking Pot");
		translations.add("container.frontier.cooking_pot", "Cooking Pot");

		translations.add(FrontierItems.BANDAGE, "Bandage");
		translations.add(FrontierItems.CANTEEN, "Canteen");
		translations.add(FrontierItems.FLINT_KNIFE, "Flint Knife");
		translations.add(FrontierItems.HERBAL_TEA, "Herbal Tea");
		translations.add(FrontierItems.HERB_STEW, "Herb Stew");
		translations.add(FrontierItems.PLANT_FIBER, "Plant Fiber");
		translations.add(FrontierItems.ROCK_SALT, "Rock Salt");
		translations.add(FrontierItems.ROPE, "Rope");
		translations.add(FrontierItems.WILD_HERBS, "Wild Herbs");
		translations.add(FrontierItems.BOAR_SPAWN_EGG, "Boar Spawn Egg");
		translations.add(FrontierEntities.BOAR, "Boar");
		translations.add(FrontierItems.RAW_BOAR_MEAT, "Raw Boar Meat");
		translations.add(FrontierItems.COOKED_BOAR_MEAT, "Cooked Boar Meat");
		translations.add(FrontierItems.BOAR_HIDE, "Boar Hide");
		translations.add(FrontierItems.BOAR_STEW, "Boar Stew");

		translations.add(FrontierCreativeTabs.FRONTIER_KEY, "Frontier");
		translations.add(FrontierItemTags.KNIFE_BLADE_MATERIALS, "Knife Blade Materials");

		translations.add("command.frontier.survival.fiber.success", "Received %s Plant Fiber.");
		translations.add(
				"command.frontier.survival.kit.success",
				"Received the Fieldcraft kit: 1 Flint Knife, 16 Plant Fiber, 4 Rope, 4 Wild Herbs, 4 Rock Salt, 2 Bandages, and 8 Trail Markers."
		);
		translations.add("command.frontier.survival.status", "Frontier survival tools are ready.");
		translations.add("command.frontier.survival.stats", "Hydration: %s/20 | Stamina: %s/20");
		translations.add("command.frontier.survival.set.hydration.success", "Set hydration to %s/20.");
		translations.add("command.frontier.survival.set.stamina.success", "Set stamina to %s/20.");
		translations.add("command.frontier.survival.reset.success", "Reset Hydration and Stamina to 20/20.");
		translations.add("command.frontier.survival.canteen.empty", "Canteen updated: Empty.");
		translations.add(
				"command.frontier.survival.canteen.success",
				"Canteen updated: %s/4 servings, %s."
		);
		translations.add(
				"command.frontier.survival.canteen.not_holding",
				"Hold a Canteen in your main hand."
		);

		translations.add("tooltip.frontier.canteen.empty", "Empty");
		translations.add("tooltip.frontier.canteen.water", "Water: %s/4");
		translations.add("tooltip.frontier.canteen.purified", "Purified");
		translations.add("tooltip.frontier.canteen.untreated", "Untreated");

		translations.add("key.category.frontier.survival", "Frontier Survival");
		translations.add("key.frontier.quick_drink", "Quick Drink");

		translations.add("action.frontier.canteen.cooldown", "Your Canteen is cooling down.");
		translations.add("action.frontier.canteen.empty", "Your Canteen is empty.");
		translations.add("action.frontier.canteen.full_hydration", "You are already fully hydrated.");
		translations.add(
				"action.frontier.canteen.invalid_gamemode",
				"Drinking is only available in Survival and Adventure."
		);
		translations.add(
				"action.frontier.canteen.missing",
				"No Canteen found in your hotbar or offhand."
		);
		translations.add(
				"action.frontier.canteen.drink.success",
				"Drank 1 serving: +%s Hydration (%s/20)."
		);
		translations.add(
				"action.frontier.canteen.fill.success",
				"Filled the Canteen with %s servings of untreated water."
		);
		translations.add("action.frontier.canteen.fill.full", "Your Canteen is already full.");
		translations.add(
				"action.frontier.cooking_pot.fill.not_empty",
				"The Cooking Pot already contains water."
		);
		translations.add(
				"action.frontier.cooking_pot.canteen.pot_full",
				"The Cooking Pot is already full."
		);
		translations.add(
				"action.frontier.cooking_pot.canteen.pot_empty",
				"The Cooking Pot has no water to collect."
		);
		translations.add(
				"action.frontier.cooking_pot.canteen.into",
				"Poured %s serving(s) into the Cooking Pot."
		);
		translations.add(
				"action.frontier.cooking_pot.canteen.out",
				"Collected %s serving(s) from the Cooking Pot."
		);
		translations.add("container.frontier.cooking_pot.water", "Water: %s/4");
		translations.add("container.frontier.cooking_pot.purified", "Purified");
		translations.add("container.frontier.cooking_pot.untreated", "Untreated");
		translations.add("container.frontier.cooking_pot.purification_progress", "%s%%");

		translations.add("advancement.frontier.fieldcraft.root.title", "Fieldcraft");
		translations.add(
				"advancement.frontier.fieldcraft.root.description",
				"Turn natural materials into practical survival supplies."
		);
		translations.add("advancement.frontier.fieldcraft.gather_plant_fiber.title", "Gather Plant Fiber");
		translations.add(
				"advancement.frontier.fieldcraft.gather_plant_fiber.description",
				"Cut a fiber source with a Flint Knife."
		);
		translations.add("advancement.frontier.fieldcraft.mark_the_way.title", "Mark the Way");
		translations.add(
				"advancement.frontier.fieldcraft.mark_the_way.description",
				"Craft a Trail Marker to guide the journey home."
		);
		translations.add("advancement.frontier.fieldcraft.salt_of_the_earth.title", "Salt of the Earth");
		translations.add(
				"advancement.frontier.fieldcraft.salt_of_the_earth.description",
				"Mine Rock Salt from beneath the Overworld."
		);
		translations.add("advancement.frontier.fieldcraft.field_medic.title", "Field Medic");
		translations.add(
				"advancement.frontier.fieldcraft.field_medic.description",
				"Craft a Bandage for emergencies on the trail."
		);
	}
}
