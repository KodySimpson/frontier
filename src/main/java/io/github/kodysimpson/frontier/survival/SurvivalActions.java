package io.github.kodysimpson.frontier.survival;

import io.github.kodysimpson.frontier.component.CanteenContents;
import io.github.kodysimpson.frontier.component.FrontierDataComponents;
import io.github.kodysimpson.frontier.item.FrontierItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Server-authoritative survival actions requested by clients.
 */
public final class SurvivalActions {
	private static final int QUICK_DRINK_HYDRATION = 5;
	private static final int QUICK_DRINK_COOLDOWN_TICKS = 20;

	public static boolean tryQuickDrink(ServerPlayer player) {
		if (player.isCreative() || player.isSpectator()) {
			fail(player, "action.frontier.quick_drink.invalid_gamemode");
			return false;
		}

		int hydrationBefore = SurvivalData.getHydration(player);
		if (hydrationBefore >= SurvivalData.MAX_STAT) {
			fail(player, "action.frontier.quick_drink.full");
			return false;
		}

		if (player.getCooldowns().isOnCooldown(FrontierItems.CANTEEN.getDefaultInstance())) {
			fail(player, "action.frontier.quick_drink.cooldown");
			return false;
		}

		CanteenSearch search = findCanteen(player);
		if (search.filledCanteen().isEmpty()) {
			fail(
					player,
					search.foundCanteen()
							? "action.frontier.quick_drink.empty_canteen"
							: "action.frontier.quick_drink.missing_canteen"
			);
			return false;
		}

		ItemStack canteen = search.filledCanteen();
		CanteenContents contents = getContents(canteen);
		canteen.set(
				FrontierDataComponents.CANTEEN_CONTENTS,
				new CanteenContents(contents.servings() - 1, contents.purified())
		);

		int hydrationAfter = SurvivalData.addHydration(player, QUICK_DRINK_HYDRATION);
		player.getCooldowns().addCooldown(canteen, QUICK_DRINK_COOLDOWN_TICKS);
		player.sendOverlayMessage(Component.translatable(
				"action.frontier.quick_drink.success",
				hydrationAfter - hydrationBefore,
				hydrationAfter
		));
		return true;
	}

	private static CanteenSearch findCanteen(ServerPlayer player) {
		Inventory inventory = player.getInventory();
		boolean foundCanteen = false;

		ItemStack selected = player.getMainHandItem();
		if (isFilledCanteen(selected)) {
			return new CanteenSearch(selected, true);
		}
		foundCanteen = selected.is(FrontierItems.CANTEEN);

		ItemStack offhand = player.getOffhandItem();
		if (isFilledCanteen(offhand)) {
			return new CanteenSearch(offhand, true);
		}
		foundCanteen |= offhand.is(FrontierItems.CANTEEN);

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			if (slot == inventory.getSelectedSlot()) {
				continue;
			}

			ItemStack stack = inventory.getItem(slot);
			if (isFilledCanteen(stack)) {
				return new CanteenSearch(stack, true);
			}
			foundCanteen |= stack.is(FrontierItems.CANTEEN);
		}

		return new CanteenSearch(ItemStack.EMPTY, foundCanteen);
	}

	private static boolean isFilledCanteen(ItemStack stack) {
		return stack.is(FrontierItems.CANTEEN) && getContents(stack).servings() > 0;
	}

	private static CanteenContents getContents(ItemStack stack) {
		return stack.getOrDefault(FrontierDataComponents.CANTEEN_CONTENTS, CanteenContents.EMPTY);
	}

	private static void fail(ServerPlayer player, String translationKey) {
		player.sendOverlayMessage(Component.translatable(translationKey));
	}

	private record CanteenSearch(ItemStack filledCanteen, boolean foundCanteen) {
	}

	private SurvivalActions() {
	}
}
