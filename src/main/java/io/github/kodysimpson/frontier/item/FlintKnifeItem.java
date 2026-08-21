package io.github.kodysimpson.frontier.item;

import io.github.kodysimpson.frontier.tag.FrontierBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A flint knife that cuts tagged plants into useful fiber.
 */
public final class FlintKnifeItem extends Item {
	public FlintKnifeItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = level.getBlockState(pos);

		if (!state.is(FrontierBlockTags.PLANT_FIBER_SOURCES)) {
			return InteractionResult.PASS;
		}

		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		Player player = context.getPlayer();
		if (player == null || !level.destroyBlock(pos, false, player)) {
			return InteractionResult.FAIL;
		}

		Block.popResource(level, pos, new ItemStack(FrontierItems.PLANT_FIBER));
		if (state.is(FrontierBlockTags.WILD_HERB_SOURCES)) {
			Block.popResource(level, pos, new ItemStack(FrontierItems.WILD_HERBS));
		}
		context.getItemInHand().hurtAndBreak(1, player, context.getHand().asEquipmentSlot());

		return InteractionResult.SUCCESS_SERVER;
	}
}
