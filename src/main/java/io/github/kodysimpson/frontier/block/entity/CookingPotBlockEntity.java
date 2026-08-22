package io.github.kodysimpson.frontier.block.entity;

import java.util.Objects;

import io.github.kodysimpson.frontier.block.CookingPotBlock;
import io.github.kodysimpson.frontier.menu.CookingPotMenu;
import io.github.kodysimpson.frontier.recipe.CookingPotRecipe;
import io.github.kodysimpson.frontier.recipe.CookingPotRecipeInput;
import io.github.kodysimpson.frontier.recipe.FrontierRecipes;
import io.github.kodysimpson.frontier.tag.FrontierBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Server-owned inventory and scalar state for one placed Cooking Pot.
 *
 * <p>Minecraft 26.2 automatically spills {@link net.minecraft.world.Container} contents from
 * {@code BlockEntity.preRemoveSideEffects}; a manual block-removal drop hook would duplicate them.
 * The rich fields remain server-owned and persistent. Part 16's menu exposes four bounded
 * {@link ContainerData} values to its client replica instead of adding a block-entity packet.</p>
 */
public final class CookingPotBlockEntity extends BaseContainerBlockEntity {
	public static final int MAIN_INGREDIENT_SLOT = 0;
	public static final int ADDITION_SLOT = 1;
	public static final int SERVING_CONTAINER_SLOT = 2;
	public static final int RESULT_SLOT = 3;
	public static final int SLOT_COUNT = 4;
	public static final int MAX_WATER = 4;
	public static final int DEFAULT_COOK_TIME = 200;

	private static final Component DEFAULT_NAME = Component.translatable("container.frontier.cooking_pot");
	private static final String WATER_UNITS_KEY = "water_units";
	private static final String WATER_PURIFIED_KEY = "water_purified";
	private static final String COOK_PROGRESS_KEY = "cook_progress";
	private static final String COOK_TIME_KEY = "cook_time";
	private static final String ACTIVE_RECIPE_KEY = "active_recipe";

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
	private int waterUnits;
	private boolean waterPurified;
	private int cookProgress;
	private int cookTime = DEFAULT_COOK_TIME;
	private @Nullable ResourceKey<Recipe<?>> activeRecipe;
	private final RecipeManager.CachedCheck<CookingPotRecipeInput, CookingPotRecipe> recipeCheck =
			RecipeManager.createCheck(FrontierRecipes.COOKING_POT_TYPE);
	private final ContainerData dataAccess = new ContainerData() {
		@Override
		public int get(int dataId) {
			return switch (dataId) {
				case CookingPotMenu.DATA_COOK_PROGRESS -> cookProgress;
				case CookingPotMenu.DATA_COOK_TIME -> cookTime;
				case CookingPotMenu.DATA_WATER_UNITS -> waterUnits;
				case CookingPotMenu.DATA_WATER_PURIFIED -> waterPurified ? 1 : 0;
				default -> 0;
			};
		}

		@Override
		public void set(int dataId, int value) {
			switch (dataId) {
				case CookingPotMenu.DATA_COOK_PROGRESS -> cookProgress = Mth.clamp(value, 0, cookTime);
				case CookingPotMenu.DATA_COOK_TIME -> cookTime = sanitizeCookTime(value);
				case CookingPotMenu.DATA_WATER_UNITS -> waterUnits = Mth.clamp(value, 0, MAX_WATER);
				case CookingPotMenu.DATA_WATER_PURIFIED -> waterPurified = waterUnits > 0 && value != 0;
				default -> {
				}
			}
		}

		@Override
		public int getCount() {
			return CookingPotMenu.DATA_COUNT;
		}
	};

	public CookingPotBlockEntity(BlockPos pos, BlockState state) {
		super(FrontierBlockEntities.COOKING_POT, pos, state);
	}

	@Override
	protected Component getDefaultName() {
		return DEFAULT_NAME;
	}

	@Override
	public int getContainerSize() {
		return SLOT_COUNT;
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	public ItemStack removeItem(int slot, int count) {
		ItemStack removed = super.removeItem(slot, count);
		if (slot >= MAIN_INGREDIENT_SLOT && slot <= SERVING_CONTAINER_SLOT && !removed.isEmpty()) {
			resetCooking();
		}
		return removed;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		ItemStack previous = getItem(slot).copy();
		super.setItem(slot, stack);
		if (slot >= MAIN_INGREDIENT_SLOT
				&& slot <= SERVING_CONTAINER_SLOT
				&& !ItemStack.matches(previous, getItem(slot))) {
			resetCooking();
		}
	}

	@Override
	public void clearContent() {
		if (!isEmpty()) {
			super.clearContent();
			resetCooking();
			setChanged();
		}
	}

	@Override
	protected CookingPotMenu createMenu(int containerId, Inventory inventory) {
		return new CookingPotMenu(containerId, inventory, this, dataAccess);
	}

	public int getWaterUnits() {
		return waterUnits;
	}

	public boolean isWaterPurified() {
		return waterPurified;
	}

	public int getCookProgress() {
		return cookProgress;
	}

	public int getCookTime() {
		return cookTime;
	}

	public void setWater(int units, boolean purified) {
		int boundedUnits = Mth.clamp(units, 0, MAX_WATER);
		boolean canonicalPurity = boundedUnits > 0 && purified;
		if (waterUnits == boundedUnits && waterPurified == canonicalPurity) {
			return;
		}

		waterUnits = boundedUnits;
		waterPurified = canonicalPurity;
		resetCooking();
		setChanged();
	}

	public void setCookProgress(int progress) {
		int boundedProgress = Mth.clamp(progress, 0, cookTime);
		if (cookProgress != boundedProgress) {
			cookProgress = boundedProgress;
			setChanged();
		}
	}

	public void setCookTime(int time) {
		int boundedTime = sanitizeCookTime(time);
		int boundedProgress = Math.min(cookProgress, boundedTime);
		if (cookTime == boundedTime && cookProgress == boundedProgress) {
			return;
		}

		cookTime = boundedTime;
		cookProgress = boundedProgress;
		setChanged();
	}

	public static void serverTick(
			Level level,
			BlockPos pos,
			BlockState state,
			CookingPotBlockEntity cookingPot
	) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}

		BlockState heatState = level.getBlockState(pos.below());
		boolean active = heatState.is(FrontierBlockTags.COOKING_POT_HEAT_SOURCES)
				&& (!heatState.hasProperty(BlockStateProperties.LIT)
				|| heatState.getValue(BlockStateProperties.LIT));

		if (state.getValue(CookingPotBlock.ACTIVE) != active) {
			level.setBlock(pos, state.setValue(CookingPotBlock.ACTIVE, active), Block.UPDATE_ALL);
		}

		CookingPotRecipeInput input = cookingPot.recipeInput();
		RecipeHolder<CookingPotRecipe> recipe = cookingPot.recipeCheck
				.getRecipeFor(input, serverLevel)
				.orElse(null);
		if (recipe == null) {
			if (cookingPot.hasCookingState()) {
				cookingPot.resetCooking();
				cookingPot.setChanged();
			}
			return;
		}

		boolean recipeChanged = !Objects.equals(cookingPot.activeRecipe, recipe.id())
				|| cookingPot.cookTime != recipe.value().cookingTime();
		if (cookingPot.hasCookingState() && recipeChanged) {
			cookingPot.resetCooking();
			cookingPot.setChanged();
		}

		ItemStack output = recipe.value().assemble(input);
		if (!cookingPot.canAccept(output)) {
			return;
		}

		if (!active) {
			cookingPot.coolProgress();
			return;
		}

		if (recipeChanged) {
			cookingPot.activeRecipe = recipe.id();
			cookingPot.cookTime = recipe.value().cookingTime();
			cookingPot.cookProgress = 0;
		}

		if (cookingPot.cookProgress < cookingPot.cookTime) {
			cookingPot.cookProgress++;
		}
		if (cookingPot.cookProgress >= cookingPot.cookTime) {
			cookingPot.tryComplete(serverLevel, recipe.id());
		}
		cookingPot.setChanged();
	}

	private CookingPotRecipeInput recipeInput() {
		return new CookingPotRecipeInput(
				items.get(MAIN_INGREDIENT_SLOT),
				items.get(ADDITION_SLOT),
				items.get(SERVING_CONTAINER_SLOT),
				waterUnits
		);
	}

	private boolean canAccept(ItemStack result) {
		if (result.isEmpty()) {
			return false;
		}

		ItemStack current = items.get(RESULT_SLOT);
		if (current.isEmpty()) {
			return result.getCount() <= result.getMaxStackSize();
		}
		if (!ItemStack.isSameItemSameComponents(current, result)) {
			return false;
		}

		int limit = Math.min(getMaxStackSize(result), result.getMaxStackSize());
		return current.getCount() + result.getCount() <= limit;
	}

	private void coolProgress() {
		if (cookProgress > 0) {
			cookProgress = Math.max(0, cookProgress - 2);
			if (cookProgress == 0) {
				activeRecipe = null;
				cookTime = DEFAULT_COOK_TIME;
			}
			setChanged();
		} else if (activeRecipe != null || cookTime != DEFAULT_COOK_TIME) {
			activeRecipe = null;
			cookTime = DEFAULT_COOK_TIME;
			setChanged();
		}
	}

	private boolean hasCookingState() {
		return cookProgress != 0 || cookTime != DEFAULT_COOK_TIME || activeRecipe != null;
	}

	private void tryComplete(ServerLevel level, ResourceKey<Recipe<?>> expectedRecipe) {
		CookingPotRecipeInput currentInput = recipeInput();
		RecipeHolder<CookingPotRecipe> currentRecipe = recipeCheck
				.getRecipeFor(currentInput, level)
				.orElse(null);
		if (currentRecipe == null || !currentRecipe.id().equals(expectedRecipe)) {
			resetCooking();
			return;
		}

		CookingPotRecipe recipe = currentRecipe.value();
		if (!recipe.matches(currentInput, level)) {
			resetCooking();
			return;
		}

		ItemStack output = recipe.assemble(currentInput);
		if (!canAccept(output)) {
			return;
		}

		items.get(MAIN_INGREDIENT_SLOT).shrink(1);
		if (recipe.addition().isPresent()) {
			items.get(ADDITION_SLOT).shrink(1);
		}
		items.get(SERVING_CONTAINER_SLOT).shrink(1);
		waterUnits -= recipe.water();
		if (waterUnits == 0) {
			waterPurified = false;
		}

		ItemStack resultSlot = items.get(RESULT_SLOT);
		if (resultSlot.isEmpty()) {
			items.set(RESULT_SLOT, output);
		} else {
			resultSlot.grow(output.getCount());
		}

		cookProgress = 0;
		cookTime = DEFAULT_COOK_TIME;
		activeRecipe = null;
	}

	private void resetCooking() {
		cookProgress = 0;
		cookTime = DEFAULT_COOK_TIME;
		activeRecipe = null;
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);

		waterUnits = Mth.clamp(input.getIntOr(WATER_UNITS_KEY, 0), 0, MAX_WATER);
		waterPurified = waterUnits > 0 && input.getBooleanOr(WATER_PURIFIED_KEY, false);
		cookTime = sanitizeCookTime(input.getIntOr(COOK_TIME_KEY, DEFAULT_COOK_TIME));
		cookProgress = Mth.clamp(input.getIntOr(COOK_PROGRESS_KEY, 0), 0, cookTime);
		activeRecipe = input.read(ACTIVE_RECIPE_KEY, Recipe.KEY_CODEC).orElse(null);
		if (cookProgress == 0 || activeRecipe == null) {
			resetCooking();
		}
	}

	private static int sanitizeCookTime(int time) {
		return time > 0 ? Math.min(time, Short.MAX_VALUE) : DEFAULT_COOK_TIME;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		ContainerHelper.saveAllItems(output, items);
		output.putInt(WATER_UNITS_KEY, waterUnits);
		output.putBoolean(WATER_PURIFIED_KEY, waterPurified);
		output.putInt(COOK_PROGRESS_KEY, cookProgress);
		output.putInt(COOK_TIME_KEY, cookTime);
		output.storeNullable(ACTIVE_RECIPE_KEY, Recipe.KEY_CODEC, activeRecipe);
		super.saveAdditional(output);
	}
}
