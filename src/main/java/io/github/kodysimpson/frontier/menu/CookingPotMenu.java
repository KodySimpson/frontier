package io.github.kodysimpson.frontier.menu;

import io.github.kodysimpson.frontier.block.entity.CookingPotBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The synchronized slot and scalar-data bridge between a Cooking Pot and its client screen.
 */
public final class CookingPotMenu extends AbstractContainerMenu {
	public static final int DATA_COOK_PROGRESS = 0;
	public static final int DATA_COOK_TIME = 1;
	public static final int DATA_WATER_UNITS = 2;
	public static final int DATA_WATER_PURIFIED = 3;
	public static final int DATA_PURIFICATION_PROGRESS = 4;
	public static final int DATA_COUNT = 5;

	private static final int MAIN_AND_ADDITION_START = 0;
	private static final int MAIN_AND_ADDITION_END = 2;
	private static final int CONTAINER_START = 2;
	private static final int CONTAINER_END = 3;
	private static final int RESULT_START = 3;
	private static final int RESULT_END = 4;
	private static final int PLAYER_INVENTORY_START = 4;
	private static final int PLAYER_INVENTORY_END = 31;
	private static final int HOTBAR_START = 31;
	private static final int HOTBAR_END = 40;

	private final Container container;
	private final ContainerData data;

	/**
	 * Client constructor. Slot contents and data values are filled by vanilla menu synchronization.
	 */
	public CookingPotMenu(int containerId, Inventory inventory) {
		this(
				containerId,
				inventory,
				new SimpleContainer(CookingPotBlockEntity.SLOT_COUNT),
				new SimpleContainerData(DATA_COUNT)
		);
	}

	/**
	 * Server constructor. The block entity owns both the real inventory and ContainerData.
	 */
	public CookingPotMenu(
			int containerId,
			Inventory inventory,
			Container container,
			ContainerData data
	) {
		super(FrontierMenus.COOKING_POT, containerId);
		checkContainerSize(container, CookingPotBlockEntity.SLOT_COUNT);
		checkContainerDataCount(data, DATA_COUNT);
		this.container = container;
		this.data = data;

		container.startOpen(inventory.player);
		addSlot(new Slot(container, CookingPotBlockEntity.MAIN_INGREDIENT_SLOT, 44, 20));
		addSlot(new Slot(container, CookingPotBlockEntity.ADDITION_SLOT, 44, 52));
		addSlot(new Slot(container, CookingPotBlockEntity.SERVING_CONTAINER_SLOT, 76, 52));
		addSlot(new Slot(container, CookingPotBlockEntity.RESULT_SLOT, 134, 36) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});
		addStandardInventorySlots(inventory, 8, 84);
		addDataSlots(data);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		if (slotIndex < 0 || slotIndex >= slots.size()) {
			return ItemStack.EMPTY;
		}

		Slot slot = slots.get(slotIndex);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = slot.getItem();
		ItemStack clicked = stack.copy();
		if (slotIndex >= RESULT_START && slotIndex < RESULT_END) {
			if (!moveItemStackTo(stack, PLAYER_INVENTORY_START, HOTBAR_END, true)) {
				return ItemStack.EMPTY;
			}
			slot.onQuickCraft(stack, clicked);
		} else if (slotIndex >= MAIN_AND_ADDITION_START && slotIndex < RESULT_START) {
			if (!moveItemStackTo(stack, PLAYER_INVENTORY_START, HOTBAR_END, false)) {
				return ItemStack.EMPTY;
			}
		} else if (stack.is(Items.GLASS_BOTTLE) || stack.is(Items.BOWL)) {
			if (!moveItemStackTo(stack, CONTAINER_START, CONTAINER_END, false)) {
				return ItemStack.EMPTY;
			}
		} else if (slotIndex >= PLAYER_INVENTORY_START && slotIndex < PLAYER_INVENTORY_END) {
			if (!moveItemStackTo(stack, MAIN_AND_ADDITION_START, MAIN_AND_ADDITION_END, false)
					&& !moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)) {
				return ItemStack.EMPTY;
			}
		} else if (slotIndex >= HOTBAR_START && slotIndex < HOTBAR_END) {
			if (!moveItemStackTo(stack, MAIN_AND_ADDITION_START, MAIN_AND_ADDITION_END, false)
					&& !moveItemStackTo(stack, PLAYER_INVENTORY_START, PLAYER_INVENTORY_END, false)) {
				return ItemStack.EMPTY;
			}
		} else {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}

		if (stack.getCount() == clicked.getCount()) {
			return ItemStack.EMPTY;
		}

		slot.onTake(player, stack);
		return clicked;
	}

	@Override
	public boolean stillValid(Player player) {
		return container.stillValid(player);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		container.stopOpen(player);
	}

	public float cookProgress() {
		int total = data.get(DATA_COOK_TIME);
		return total > 0 ? Math.clamp((float)data.get(DATA_COOK_PROGRESS) / total, 0.0F, 1.0F) : 0.0F;
	}

	public int waterUnits() {
		return Math.clamp(data.get(DATA_WATER_UNITS), 0, CookingPotBlockEntity.MAX_WATER);
	}

	public boolean waterPurified() {
		return waterUnits() > 0 && data.get(DATA_WATER_PURIFIED) != 0;
	}

	public float purificationProgress() {
		return Math.clamp(
				(float)data.get(DATA_PURIFICATION_PROGRESS) / CookingPotBlockEntity.PURIFICATION_TIME,
				0.0F,
				1.0F
		);
	}

	public int purificationPercent() {
		return Math.clamp(
				(int)(purificationProgress() * 100.0F),
				0,
				100
		);
	}
}
