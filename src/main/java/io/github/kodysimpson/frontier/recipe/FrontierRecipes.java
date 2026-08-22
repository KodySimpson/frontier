package io.github.kodysimpson.frontier.recipe;

import io.github.kodysimpson.frontier.Frontier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Frontier's server-owned custom recipe type and serializer.
 */
public final class FrontierRecipes {
	public static final RecipeType<CookingPotRecipe> COOKING_POT_TYPE = Registry.register(
			BuiltInRegistries.RECIPE_TYPE,
			Frontier.id("cooking_pot"),
			new RecipeType<>() {
				@Override
				public String toString() {
					return Frontier.id("cooking_pot").toString();
				}
			}
	);

	public static final RecipeSerializer<CookingPotRecipe> COOKING_POT_SERIALIZER = Registry.register(
			BuiltInRegistries.RECIPE_SERIALIZER,
			Frontier.id("cooking_pot"),
			new RecipeSerializer<>(CookingPotRecipe.CODEC, CookingPotRecipe.STREAM_CODEC)
	);

	public static void initialize() {
		Frontier.LOGGER.info(
				"Registered recipe type and serializer {}.",
				BuiltInRegistries.RECIPE_SERIALIZER.getKey(COOKING_POT_SERIALIZER)
		);
	}

	private FrontierRecipes() {
	}
}
