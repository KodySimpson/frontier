package io.github.kodysimpson.frontier.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/**
 * The three item slots and scalar water state a Cooking Pot recipe can inspect.
 */
public record CookingPotRecipeInput(
		ItemStack mainIngredient,
		ItemStack addition,
		ItemStack servingContainer,
		int waterUnits
) implements RecipeInput {
	@Override
	public ItemStack getItem(int index) {
		return switch (index) {
			case 0 -> mainIngredient;
			case 1 -> addition;
			case 2 -> servingContainer;
			default -> ItemStack.EMPTY;
		};
	}

	@Override
	public int size() {
		return 3;
	}
}
