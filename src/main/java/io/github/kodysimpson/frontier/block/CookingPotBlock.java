package io.github.kodysimpson.frontier.block;

import com.mojang.serialization.MapCodec;
import io.github.kodysimpson.frontier.block.entity.CookingPotBlockEntity;
import io.github.kodysimpson.frontier.block.entity.FrontierBlockEntities;
import io.github.kodysimpson.frontier.component.CanteenContents;
import io.github.kodysimpson.frontier.component.FrontierDataComponents;
import io.github.kodysimpson.frontier.item.FrontierItems;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Frontier's placed Cooking Pot and its small, world-visible heat state.
 */
public final class CookingPotBlock extends BaseEntityBlock {
	public static final MapCodec<CookingPotBlock> CODEC = simpleCodec(CookingPotBlock::new);
	public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

	private static final VoxelShape SHAPE = Shapes.or(
			Block.box(3.0, 0.0, 3.0, 13.0, 2.0, 13.0),
			Block.box(3.0, 2.0, 3.0, 13.0, 9.0, 5.0),
			Block.box(3.0, 2.0, 11.0, 13.0, 9.0, 13.0),
			Block.box(3.0, 2.0, 5.0, 5.0, 9.0, 11.0),
			Block.box(11.0, 2.0, 5.0, 13.0, 9.0, 11.0),
			Block.box(1.0, 6.0, 6.0, 3.0, 8.0, 10.0),
			Block.box(13.0, 6.0, 6.0, 15.0, 8.0, 10.0)
	);

	public CookingPotBlock(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(ACTIVE, false));
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CookingPotBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
			Level level,
			BlockState state,
			BlockEntityType<T> type
	) {
		return level instanceof ServerLevel
				? createTickerHelper(type, FrontierBlockEntities.COOKING_POT, CookingPotBlockEntity::serverTick)
				: null;
	}

	@Override
	protected InteractionResult useItemOn(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		if (stack.is(FrontierItems.CANTEEN)) {
			return useCanteenOn(level, pos, player, stack);
		}

		if (!stack.is(Items.WATER_BUCKET)) {
			return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
		}

		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		if (!player.mayBuild()
				|| !(level.getBlockEntity(pos) instanceof CookingPotBlockEntity cookingPot)) {
			return InteractionResult.CONSUME;
		}

		if (cookingPot.getWaterUnits() != 0) {
			player.sendOverlayMessage(Component.translatable("action.frontier.cooking_pot.fill.not_empty"));
			return InteractionResult.CONSUME;
		}

		Item usedItem = stack.getItem();
		cookingPot.setWater(CookingPotBlockEntity.MAX_WATER, false);
		player.setItemInHand(
				hand,
				ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET))
		);
		player.awardStat(Stats.FILL_CAULDRON);
		player.awardStat(Stats.ITEM_USED.get(usedItem));
		level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
		return InteractionResult.SUCCESS;
	}

	private InteractionResult useCanteenOn(
			Level level,
			BlockPos pos,
			Player player,
			ItemStack canteen
	) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.CONSUME;
		}
		if (!player.mayBuild()
				|| !(serverLevel.getBlockEntity(pos) instanceof CookingPotBlockEntity cookingPot)) {
			return InteractionResult.CONSUME;
		}

		CanteenContents contents = canteen.getOrDefault(
				FrontierDataComponents.CANTEEN_CONTENTS,
				CanteenContents.EMPTY
		);
		if (contents.servings() > 0) {
			int moved = Math.min(
					contents.servings(),
					CookingPotBlockEntity.MAX_WATER - cookingPot.getWaterUnits()
			);
			if (moved == 0) {
				player.sendOverlayMessage(Component.translatable(
						"action.frontier.cooking_pot.canteen.pot_full"
				));
				return InteractionResult.CONSUME;
			}

			CanteenContents remaining = new CanteenContents(
					contents.servings() - moved,
					contents.purified()
			);
			cookingPot.addWater(moved, contents.purified());
			canteen.set(FrontierDataComponents.CANTEEN_CONTENTS, remaining);
			completeCanteenTransfer(
					serverLevel,
					pos,
					player,
					canteen,
					SoundEvents.BOTTLE_EMPTY,
					GameEvent.FLUID_PLACE,
					"action.frontier.cooking_pot.canteen.into",
					moved
			);
			return InteractionResult.SUCCESS_SERVER;
		}

		int moved = Math.min(CanteenContents.MAX_SERVINGS, cookingPot.getWaterUnits());
		if (moved == 0) {
			player.sendOverlayMessage(Component.translatable(
					"action.frontier.cooking_pot.canteen.pot_empty"
			));
			return InteractionResult.CONSUME;
		}

		CanteenContents filled = new CanteenContents(moved, cookingPot.isWaterPurified());
		cookingPot.removeWater(moved);
		canteen.set(FrontierDataComponents.CANTEEN_CONTENTS, filled);
		completeCanteenTransfer(
				serverLevel,
				pos,
				player,
				canteen,
				SoundEvents.BOTTLE_FILL,
				GameEvent.FLUID_PICKUP,
				"action.frontier.cooking_pot.canteen.out",
				moved
		);
		return InteractionResult.SUCCESS_SERVER;
	}

	private static void completeCanteenTransfer(
			ServerLevel level,
			BlockPos pos,
			Player player,
			ItemStack canteen,
			net.minecraft.sounds.SoundEvent sound,
			Holder<GameEvent> gameEvent,
			String messageKey,
			int moved
	) {
		level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(player, gameEvent, pos);
		player.awardStat(Stats.ITEM_USED.get(canteen.getItem()));
		player.sendOverlayMessage(Component.translatable(messageKey, moved));
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hitResult
	) {
		if (!level.isClientSide()
				&& level.getBlockEntity(pos) instanceof CookingPotBlockEntity cookingPot) {
			player.openMenu(cookingPot);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected VoxelShape getShape(
			BlockState state,
			BlockGetter level,
			BlockPos pos,
			CollisionContext context
	) {
		return SHAPE;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ACTIVE);
	}
}
