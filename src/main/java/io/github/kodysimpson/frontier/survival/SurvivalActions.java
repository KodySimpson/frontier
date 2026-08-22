package io.github.kodysimpson.frontier.survival;

import io.github.kodysimpson.frontier.component.CanteenContents;
import io.github.kodysimpson.frontier.component.FrontierDataComponents;
import io.github.kodysimpson.frontier.item.FrontierItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * The single server-authoritative path for every way a player can drink from a Canteen.
 */
public final class SurvivalActions {
	private static final int UNTREATED_DRINK_HYDRATION = 5;
	private static final int PURIFIED_DRINK_HYDRATION = 6;
	private static final int DRINK_COOLDOWN_TICKS = 20;

	public static boolean tryQuickDrink(ServerPlayer player) {
		if (!validatePlayer(player)) {
			return false;
		}

		CanteenSearch search = findCanteen(player);
		if (!search.foundCanteen()) {
			fail(player, "action.frontier.canteen.missing");
			return false;
		}

		return tryDrink(player, search.canteen());
	}

	/**
	 * Checks whether an ordinary held-item drink may start and reports any rejection.
	 */
	public static boolean canDrink(ServerPlayer player, ItemStack canteen) {
		return validateDrink(player, canteen);
	}

	/**
	 * Revalidates and completes one serving for ordinary use or Quick Drink.
	 */
	public static boolean tryDrink(ServerPlayer player, ItemStack canteen) {
		if (!validateDrink(player, canteen)) {
			return false;
		}

		CanteenContents contents = getContents(canteen);
		canteen.set(
				FrontierDataComponents.CANTEEN_CONTENTS,
				new CanteenContents(contents.servings() - 1, contents.purified())
		);

		NeedsRestoration restoration = restoreNeeds(
				player,
				contents.purified() ? PURIFIED_DRINK_HYDRATION : UNTREATED_DRINK_HYDRATION,
				0
		);
		player.getCooldowns().addCooldown(canteen, DRINK_COOLDOWN_TICKS);
		player.playSound(SoundEvents.GENERIC_DRINK.value(), 0.5F, 1.0F);
		player.gameEvent(GameEvent.DRINK);
		player.awardStat(Stats.ITEM_USED.get(canteen.getItem()));
		player.sendOverlayMessage(Component.translatable(
				"action.frontier.canteen.drink.success",
				restoration.hydrationRestored(),
				restoration.hydrationAfter()
		));
		return true;
	}

	/**
	 * Applies every Camp Cooking needs reward through the existing clamped server data boundary.
	 */
	public static NeedsRestoration restoreNeeds(
			ServerPlayer player,
			int hydrationRestoration,
			int staminaRestoration
	) {
		int hydrationBefore = SurvivalData.getHydration(player);
		int staminaBefore = SurvivalData.getStamina(player);
		int hydrationAfter = SurvivalData.addHydration(player, Math.max(0, hydrationRestoration));
		int staminaAfter = SurvivalData.addStamina(player, Math.max(0, staminaRestoration));
		return new NeedsRestoration(
				hydrationAfter - hydrationBefore,
				staminaAfter - staminaBefore,
				hydrationAfter,
				staminaAfter
		);
	}

	private static boolean validateDrink(ServerPlayer player, ItemStack canteen) {
		if (!validatePlayer(player)) {
			return false;
		}

		if (player.getCooldowns().isOnCooldown(canteen)) {
			fail(player, "action.frontier.canteen.cooldown");
			return false;
		}

		if (!canteen.is(FrontierItems.CANTEEN) || getContents(canteen).servings() == 0) {
			fail(player, "action.frontier.canteen.empty");
			return false;
		}

		return true;
	}

	private static boolean validatePlayer(ServerPlayer player) {
		if (player.isCreative() || player.isSpectator()) {
			fail(player, "action.frontier.canteen.invalid_gamemode");
			return false;
		}

		if (SurvivalData.getHydration(player) >= SurvivalData.MAX_STAT) {
			fail(player, "action.frontier.canteen.full_hydration");
			return false;
		}

		return true;
	}

	private static CanteenSearch findCanteen(ServerPlayer player) {
		Inventory inventory = player.getInventory();
		ItemStack emptyFallback = ItemStack.EMPTY;

		ItemStack selected = player.getMainHandItem();
		if (isFilledCanteen(selected)) {
			return new CanteenSearch(selected, true);
		}
		if (selected.is(FrontierItems.CANTEEN)) {
			emptyFallback = selected;
		}

		ItemStack offhand = player.getOffhandItem();
		if (isFilledCanteen(offhand)) {
			return new CanteenSearch(offhand, true);
		}
		if (emptyFallback.isEmpty() && offhand.is(FrontierItems.CANTEEN)) {
			emptyFallback = offhand;
		}

		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			if (slot == inventory.getSelectedSlot()) {
				continue;
			}

			ItemStack stack = inventory.getItem(slot);
			if (isFilledCanteen(stack)) {
				return new CanteenSearch(stack, true);
			}
			if (emptyFallback.isEmpty() && stack.is(FrontierItems.CANTEEN)) {
				emptyFallback = stack;
			}
		}

		return new CanteenSearch(emptyFallback, !emptyFallback.isEmpty());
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

	private record CanteenSearch(ItemStack canteen, boolean foundCanteen) {
	}

	public record NeedsRestoration(
			int hydrationRestored,
			int staminaRestored,
			int hydrationAfter,
			int staminaAfter
	) {
	}

	private SurvivalActions() {
	}
}
