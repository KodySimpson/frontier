package io.github.kodysimpson.frontier.item;

import io.github.kodysimpson.frontier.survival.SurvivalActions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * A normal vanilla consumable that restores Frontier needs after consumption succeeds.
 */
public final class RestorativeConsumableItem extends Item {
	private final int hydrationRestoration;
	private final int staminaRestoration;

	public RestorativeConsumableItem(
			Properties properties,
			int hydrationRestoration,
			int staminaRestoration
	) {
		super(properties);
		this.hydrationRestoration = hydrationRestoration;
		this.staminaRestoration = staminaRestoration;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
		ItemStack result = super.finishUsingItem(stack, level, user);
		if (user instanceof ServerPlayer serverPlayer) {
			SurvivalActions.restoreNeeds(serverPlayer, hydrationRestoration, staminaRestoration);
		}
		return result;
	}
}
