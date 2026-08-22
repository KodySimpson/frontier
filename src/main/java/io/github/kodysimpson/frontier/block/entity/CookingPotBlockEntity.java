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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * The rich fields remain server-owned and persistent. The menu exposes five bounded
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
	public static final int PURIFICATION_TIME = 200;

	private static final int PARTICLE_INTERVAL = 10;
	private static final Component DEFAULT_NAME = Component.translatable("container.frontier.cooking_pot");
	private static final String WATER_UNITS_KEY = "water_units";
	private static final String WATER_PURIFIED_KEY = "water_purified";
	private static final String COOK_PROGRESS_KEY = "cook_progress";
	private static final String COOK_TIME_KEY = "cook_time";
	private static final String ACTIVE_RECIPE_KEY = "active_recipe";
	private static final String PURIFICATION_PROGRESS_KEY = "purification_progress";

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
	private int waterUnits;
	private boolean waterPurified;
	private int cookProgress;
	private int cookTime = DEFAULT_COOK_TIME;
	private int purificationProgress;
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
				case CookingPotMenu.DATA_PURIFICATION_PROGRESS -> purificationProgress;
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
				case CookingPotMenu.DATA_PURIFICATION_PROGRESS ->
						purificationProgress = Mth.clamp(value, 0, PURIFICATION_TIME);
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

	public int getPurificationProgress() {
		return purificationProgress;
	}

	public void setWater(int units, boolean purified) {
		int boundedUnits = Mth.clamp(units, 0, MAX_WATER);
		boolean canonicalPurity = boundedUnits > 0 && purified;
		if (waterUnits == boundedUnits && waterPurified == canonicalPurity) {
			return;
		}

		waterUnits = boundedUnits;
		waterPurified = canonicalPurity;
		purificationProgress = 0;
		resetCooking();
		setChanged();
	}

	/**
	 * Moves as much water as possible into the reservoir and applies the frozen mixing rule.
	 */
	public int addWater(int requestedUnits, boolean incomingPurified) {
		int moved = Math.min(Math.max(0, requestedUnits), MAX_WATER - waterUnits);
		if (moved == 0) {
			return 0;
		}

		boolean wasEmpty = waterUnits == 0;
		waterPurified = wasEmpty ? incomingPurified : waterPurified && incomingPurified;
		waterUnits += moved;
		if (!incomingPurified || waterPurified) {
			purificationProgress = 0;
		}
		resetCooking();
		setChanged();
		return moved;
	}

	/**
	 * Removes a bounded portion while preserving the current purity of both portions.
	 */
	public WaterPortion removeWater(int requestedUnits) {
		int moved = Math.min(Math.max(0, requestedUnits), waterUnits);
		if (moved == 0) {
			return WaterPortion.EMPTY;
		}

		boolean movedPurified = waterPurified;
		waterUnits -= moved;
		if (waterUnits == 0) {
			waterPurified = false;
			purificationProgress = 0;
		}
		resetCooking();
		setChanged();
		return new WaterPortion(moved, movedPurified);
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

		cookingPot.tickCooking(serverLevel, active);
		cookingPot.tickPurification(active);
		if (active
				&& serverLevel.getGameTime() % PARTICLE_INTERVAL == 0
				&& cookingPot.hasActiveWork(serverLevel)) {
			cookingPot.emitWorkParticles(serverLevel);
		}
	}

	private void tickCooking(ServerLevel level, boolean active) {
		CookingPotRecipeInput input = recipeInput();
		RecipeHolder<CookingPotRecipe> recipe = recipeCheck
				.getRecipeFor(input, level)
				.orElse(null);
		if (recipe == null) {
			if (hasCookingState()) {
				resetCooking();
				setChanged();
			}
			return;
		}

		boolean recipeChanged = !Objects.equals(activeRecipe, recipe.id())
				|| cookTime != recipe.value().cookingTime();
		if (hasCookingState() && recipeChanged) {
			resetCooking();
			setChanged();
		}

		ItemStack output = recipe.value().assemble(input);
		if (!canAccept(output)) {
			return;
		}

		if (!active) {
			coolProgress();
			return;
		}

		if (recipeChanged) {
			activeRecipe = recipe.id();
			cookTime = recipe.value().cookingTime();
			cookProgress = 0;
		}

		if (cookProgress < cookTime) {
			cookProgress++;
		}
		if (cookProgress >= cookTime) {
			tryComplete(level, recipe.id());
		}
		setChanged();
	}

	private void tickPurification(boolean active) {
		if (waterUnits == 0 || waterPurified) {
			if (purificationProgress != 0) {
				purificationProgress = 0;
				setChanged();
			}
			return;
		}

		if (!active) {
			if (purificationProgress > 0) {
				purificationProgress = Math.max(0, purificationProgress - 2);
				setChanged();
			}
			return;
		}

		purificationProgress++;
		if (purificationProgress >= PURIFICATION_TIME) {
			purificationProgress = 0;
			waterPurified = true;
		}
		setChanged();
	}

	private boolean hasActiveWork(ServerLevel level) {
		if (waterUnits > 0 && !waterPurified) {
			return true;
		}

		CookingPotRecipeInput input = recipeInput();
		return recipeCheck.getRecipeFor(input, level)
				.map(recipe -> canAccept(recipe.value().assemble(input)))
				.orElse(false);
	}

	private void emitWorkParticles(ServerLevel level) {
		double x = worldPosition.getX() + 0.5;
		double y = worldPosition.getY() + 0.8;
		double z = worldPosition.getZ() + 0.5;
		level.sendParticles(ParticleTypes.BUBBLE_POP, x, y, z, 2, 0.18, 0.05, 0.18, 0.02);
		level.sendParticles(ParticleTypes.SMOKE, x, y + 0.12, z, 1, 0.14, 0.06, 0.14, 0.01);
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
			purificationProgress = 0;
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
		level.playSound(
				null,
				worldPosition,
				SoundEvents.BREWING_STAND_BREW,
				SoundSource.BLOCKS,
				1.0F,
				1.0F
		);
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
		purificationProgress = Mth.clamp(
				input.getIntOr(PURIFICATION_PROGRESS_KEY, 0),
				0,
				PURIFICATION_TIME
		);
		if (waterUnits == 0 || waterPurified) {
			purificationProgress = 0;
		}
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
		output.putInt(PURIFICATION_PROGRESS_KEY, purificationProgress);
		output.putInt(COOK_PROGRESS_KEY, cookProgress);
		output.putInt(COOK_TIME_KEY, cookTime);
		output.storeNullable(ACTIVE_RECIPE_KEY, Recipe.KEY_CODEC, activeRecipe);
		super.saveAdditional(output);
	}

	public record WaterPortion(int units, boolean purified) {
		private static final WaterPortion EMPTY = new WaterPortion(0, false);
	}
}
