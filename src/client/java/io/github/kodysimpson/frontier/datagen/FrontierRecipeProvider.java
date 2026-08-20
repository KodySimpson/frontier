package io.github.kodysimpson.frontier.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.kodysimpson.frontier.item.FrontierItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;

/** Generates vanilla-format crafting recipes owned by Frontier. */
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
			RecipeOutput recipeOutput
	) {
		return new RecipeProvider(registryLookup, recipeOutput) {
			@Override
			public void buildRecipes() {
				shaped(RecipeCategory.TOOLS, FrontierItems.FLINT_KNIFE)
						.pattern("F")
						.pattern("S")
						.define('F', Items.FLINT)
						.define('S', Items.STICK)
						.unlockedBy(getHasName(Items.FLINT), has(Items.FLINT))
						.save(output);
			}
		};
	}

	@Override
	public String getName() {
		return "Frontier Recipes";
	}
}
