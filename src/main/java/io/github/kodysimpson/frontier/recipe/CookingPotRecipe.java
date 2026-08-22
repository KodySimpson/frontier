package io.github.kodysimpson.frontier.recipe;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * One data-driven Cooking Pot transaction.
 *
 * <p>The stream codec is required by the 26.2 recipe serializer contract, but Frontier deliberately
 * does not opt this serializer into Fabric recipe synchronization. The server owns matching and
 * cooking; the menu only synchronizes inventory slots and four small integers.</p>
 */
public record CookingPotRecipe(
		Ingredient mainIngredient,
		Optional<Ingredient> addition,
		Ingredient servingContainer,
		int water,
		ItemStackTemplate result,
		int cookingTime
) implements Recipe<CookingPotRecipeInput> {
	public CookingPotRecipe {
		if (water < 1 || water > 4) {
			throw new IllegalArgumentException("Cooking Pot recipe water must be between 1 and 4");
		}
		if (cookingTime < 1 || cookingTime > Short.MAX_VALUE) {
			throw new IllegalArgumentException(
					"Cooking Pot recipe cooking_time must fit the 26.2 ContainerData signed-short transport"
			);
		}
	}

	public static final MapCodec<CookingPotRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC.fieldOf("ingredient").forGetter(CookingPotRecipe::mainIngredient),
			Ingredient.CODEC.optionalFieldOf("addition").forGetter(CookingPotRecipe::addition),
			Ingredient.CODEC.fieldOf("container").forGetter(CookingPotRecipe::servingContainer),
			Codec.intRange(1, 4).fieldOf("water").forGetter(CookingPotRecipe::water),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(CookingPotRecipe::result),
			Codec.intRange(1, Short.MAX_VALUE)
					.optionalFieldOf("cooking_time", 200)
					.forGetter(CookingPotRecipe::cookingTime)
	).apply(instance, CookingPotRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, CookingPotRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC,
			CookingPotRecipe::mainIngredient,
			Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC,
			CookingPotRecipe::addition,
			Ingredient.CONTENTS_STREAM_CODEC,
			CookingPotRecipe::servingContainer,
			ByteBufCodecs.VAR_INT,
			CookingPotRecipe::water,
			ItemStackTemplate.STREAM_CODEC,
			CookingPotRecipe::result,
			ByteBufCodecs.VAR_INT,
			CookingPotRecipe::cookingTime,
			CookingPotRecipe::new
	);

	@Override
	public boolean matches(CookingPotRecipeInput input, Level level) {
		return mainIngredient.test(input.mainIngredient())
				&& Ingredient.testOptionalIngredient(addition, input.addition())
				&& servingContainer.test(input.servingContainer())
				&& input.waterUnits() >= water;
	}

	@Override
	public ItemStack assemble(CookingPotRecipeInput input) {
		return result.create();
	}

	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public boolean showNotification() {
		return false;
	}

	@Override
	public String group() {
		return "";
	}

	@Override
	public RecipeSerializer<CookingPotRecipe> getSerializer() {
		return FrontierRecipes.COOKING_POT_SERIALIZER;
	}

	@Override
	public RecipeType<CookingPotRecipe> getType() {
		return FrontierRecipes.COOKING_POT_TYPE;
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	public List<RecipeDisplay> display() {
		return List.of();
	}

	@Override
	public @Nullable RecipeBookCategory recipeBookCategory() {
		return null;
	}
}
