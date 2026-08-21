package io.github.kodysimpson.frontier.item;

import io.github.kodysimpson.frontier.component.CanteenContents;
import io.github.kodysimpson.frontier.component.FrontierDataComponents;
import io.github.kodysimpson.frontier.survival.SurvivalActions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * A reusable Canteen that fills from source water and drinks from its stored component.
 */
public final class CanteenItem extends Item {
	private static final CanteenContents FULL_UNTREATED = new CanteenContents(
			CanteenContents.MAX_SERVINGS,
			false
	);

	public CanteenItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack canteen = player.getItemInHand(hand);
		BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);

		if (hitResult.getType() == HitResult.Type.BLOCK) {
			BlockPos pos = hitResult.getBlockPos();
			if (level.getFluidState(pos).is(FluidTags.WATER)) {
				if (!level.mayInteract(player, pos)) {
					return InteractionResult.PASS;
				}

				if (player instanceof ServerPlayer serverPlayer) {
					fillFromSourceWater(level, serverPlayer, canteen, pos);
				}

				return InteractionResult.SUCCESS;
			}
		}

		if (player instanceof ServerPlayer serverPlayer
				&& !SurvivalActions.canDrink(serverPlayer, canteen)) {
			return InteractionResult.FAIL;
		}

		return super.use(level, player, hand);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack canteen, Level level, LivingEntity user) {
		if (user instanceof ServerPlayer serverPlayer) {
			SurvivalActions.tryDrink(serverPlayer, canteen);
		}

		return canteen;
	}

	private void fillFromSourceWater(
			Level level,
			ServerPlayer player,
			ItemStack canteen,
			BlockPos waterPos
	) {
		CanteenContents contents = canteen.getOrDefault(
				FrontierDataComponents.CANTEEN_CONTENTS,
				CanteenContents.EMPTY
		);
		if (contents.servings() == CanteenContents.MAX_SERVINGS) {
			player.sendOverlayMessage(Component.translatable("action.frontier.canteen.fill.full"));
			return;
		}

		canteen.set(FrontierDataComponents.CANTEEN_CONTENTS, FULL_UNTREATED);
		level.playSound(
				null,
				player.getX(),
				player.getY(),
				player.getZ(),
				SoundEvents.BOTTLE_FILL,
				SoundSource.NEUTRAL,
				1.0F,
				1.0F
		);
		level.gameEvent(player, GameEvent.FLUID_PICKUP, waterPos);
		player.awardStat(Stats.ITEM_USED.get(this));
		player.sendOverlayMessage(Component.translatable(
				"action.frontier.canteen.fill.success",
				CanteenContents.MAX_SERVINGS
		));
	}
}
