package io.github.kodysimpson.frontier.block.entity;

import io.github.kodysimpson.frontier.block.CookingPotBlock;
import io.github.kodysimpson.frontier.tag.FrontierBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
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
 * Part 15 also keeps these rich fields persistence-only. Part 16's menu will own their live client
 * replicas instead of adding an overlapping block-entity packet here.</p>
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

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
	private int waterUnits;
	private boolean waterPurified;
	private int cookProgress;
	private int cookTime = DEFAULT_COOK_TIME;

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
	public void clearContent() {
		if (!isEmpty()) {
			super.clearContent();
			setChanged();
		}
	}

	/**
	 * Temporary bridge for BaseContainerBlockEntity's abstract contract.
	 * Part 16 replaces this with the real synchronized menu.
	 */
	@Override
	protected @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return null;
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
		BlockState heatState = level.getBlockState(pos.below());
		boolean active = heatState.is(FrontierBlockTags.COOKING_POT_HEAT_SOURCES)
				&& (!heatState.hasProperty(BlockStateProperties.LIT)
				|| heatState.getValue(BlockStateProperties.LIT));

		if (state.getValue(CookingPotBlock.ACTIVE) != active) {
			level.setBlock(pos, state.setValue(CookingPotBlock.ACTIVE, active), Block.UPDATE_ALL);
		}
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
	}

	private static int sanitizeCookTime(int time) {
		return time > 0 ? time : DEFAULT_COOK_TIME;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		ContainerHelper.saveAllItems(output, items);
		output.putInt(WATER_UNITS_KEY, waterUnits);
		output.putBoolean(WATER_PURIFIED_KEY, waterPurified);
		output.putInt(COOK_PROGRESS_KEY, cookProgress);
		output.putInt(COOK_TIME_KEY, cookTime);
		super.saveAdditional(output);
	}
}
