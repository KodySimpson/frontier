package io.github.kodysimpson.frontier.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * A field dressing that can only be consumed while the player is injured.
 */
public final class BandageItem extends Item {
	public BandageItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player.getHealth() >= player.getMaxHealth()) {
			return InteractionResult.FAIL;
		}

		return super.use(level, player, hand);
	}
}
