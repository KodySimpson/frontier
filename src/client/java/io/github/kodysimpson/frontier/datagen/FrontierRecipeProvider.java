package io.github.kodysimpson.frontier.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.block.FrontierBlocks;
import io.github.kodysimpson.frontier.item.FrontierItems;
import io.github.kodysimpson.frontier.tag.FrontierItemTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

/**
 * Generates Frontier's crafting recipes and their hidden recipe-book unlock advancements.
 */
public final class FrontierRecipeProvider extends FabricRecipeProvider {
	public FrontierRecipeProvider(
			FabricPackOutput output,
			CompletableFuture<HolderLookup.Provider> registryLookup
	) {
		super(output, registryLookup);
	}

	@Override
	protected RecipeProvider createRecipeProvider(
			HolderLookup.Provider registryLookup,
			RecipeOutput output
	) {
		return new RecipeProvider(registryLookup, output) {
			@Override
			public void buildRecipes() {
				SimpleCookingRecipeBuilder.smelting(
						Ingredient.of(FrontierItems.RAW_BOAR_MEAT),
						RecipeCategory.FOOD,
						CookingBookCategory.FOOD,
						FrontierItems.COOKED_BOAR_MEAT,
						0.35F,
						200
				)
						.unlockedBy("has_raw_boar_meat", has(FrontierItems.RAW_BOAR_MEAT))
						.save(output, Frontier.id("cooked_boar_meat_from_smelting").toString());

				SimpleCookingRecipeBuilder.smoking(
						Ingredient.of(FrontierItems.RAW_BOAR_MEAT),
						RecipeCategory.FOOD,
						FrontierItems.COOKED_BOAR_MEAT,
						0.35F,
						100
				)
						.unlockedBy("has_raw_boar_meat", has(FrontierItems.RAW_BOAR_MEAT))
						.save(output, Frontier.id("cooked_boar_meat_from_smoking").toString());

				shaped(RecipeCategory.MISC, Items.LEATHER)
						.define('#', FrontierItems.BOAR_HIDE)
						.pattern("##")
						.pattern("##")
						.unlockedBy("has_boar_hide", has(FrontierItems.BOAR_HIDE))
						.save(output, Frontier.id("leather_from_boar_hide").toString());

				shaped(RecipeCategory.TOOLS, FrontierItems.CANTEEN)
						.define('L', Items.LEATHER)
						.define('R', FrontierItems.ROPE)
						.pattern("L L")
						.pattern("LRL")
						.pattern(" L ")
						.unlockedBy("has_rope", has(FrontierItems.ROPE))
						.save(output);

				shaped(RecipeCategory.TOOLS, FrontierItems.FLINT_KNIFE)
						.define('F', FrontierItemTags.KNIFE_BLADE_MATERIALS)
						.define('S', Items.STICK)
						.pattern("F")
						.pattern("S")
						.unlockedBy("has_knife_blade_material", has(FrontierItemTags.KNIFE_BLADE_MATERIALS))
						.save(output);

				shapeless(RecipeCategory.MISC, FrontierItems.ROPE)
						.requires(FrontierItems.PLANT_FIBER, 3)
						.unlockedBy("has_plant_fiber", has(FrontierItems.PLANT_FIBER))
						.save(output);

				shaped(RecipeCategory.BUILDING_BLOCKS, FrontierBlocks.TRAIL_MARKER, 4)
						.define('S', Items.STICK)
						.define('R', FrontierItems.ROPE)
						.pattern("S")
						.pattern("R")
						.pattern("S")
						.unlockedBy("has_rope", has(FrontierItems.ROPE))
						.save(withTrailMarkerAdvancementId(output));

				shapeless(RecipeCategory.MISC, FrontierItems.BANDAGE)
						.requires(FrontierItems.ROPE)
						.requires(FrontierItems.WILD_HERBS)
						.requires(FrontierItems.ROCK_SALT)
						.unlockedBy(
								"has_ingredients",
								InventoryChangeTrigger.TriggerInstance.hasItems(
										FrontierItems.ROPE,
										FrontierItems.WILD_HERBS,
										FrontierItems.ROCK_SALT
								)
						)
						.save(output);
			}
		};
	}

	@Override
	public String getName() {
		return "Frontier Recipes";
	}

	private static RecipeOutput withTrailMarkerAdvancementId(RecipeOutput output) {
		// Preserve Part 9's hidden advancement ID while keeping the recipe in the building recipe-book category.
		Identifier advancementId = Frontier.id("recipes/decorations/trail_marker");

		return new RecipeOutput() {
			@Override
			public void accept(
					ResourceKey<Recipe<?>> recipeId,
					Recipe<?> recipe,
					AdvancementHolder advancement
			) {
				AdvancementHolder renamedAdvancement = advancement == null
						? null
						: new AdvancementHolder(advancementId, advancement.value());
				output.accept(recipeId, recipe, renamedAdvancement);
			}

			@Override
			public Advancement.Builder advancement() {
				return output.advancement();
			}

			@Override
			public void includeRootAdvancement() {
				output.includeRootAdvancement();
			}

			@Override
			public Identifier getRecipeIdentifier(Identifier recipeId) {
				return output.getRecipeIdentifier(recipeId);
			}
		};
	}
}
