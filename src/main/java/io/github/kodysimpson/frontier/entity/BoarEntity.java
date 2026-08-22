package io.github.kodysimpson.frontier.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.pig.PigSoundVariant;
import net.minecraft.world.entity.animal.pig.PigSoundVariants;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Frontier's forest and taiga pack animal, huntable for meat and hide.
 */
public final class BoarEntity extends PathfinderMob {
	private static final PigSoundVariant.PigSoundSet SOUND_SET = SoundEvents.PIG_SOUNDS
			.get(PigSoundVariants.SoundSet.CLASSIC)
			.adultSounds();

	public BoarEntity(EntityType<? extends BoarEntity> entityType, Level level) {
		super(entityType, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
	}

	/**
	 * Natural spawn candidates need familiar animal ground and daylight. Commands and
	 * spawn eggs bypass this placement predicate; TRIAL_SPAWNER is the only reason that
	 * reaches it while ignoring the light requirement in Minecraft 26.2.
	 */
	public static boolean checkBoarSpawnRules(
			EntityType<BoarEntity> entityType,
			ServerLevelAccessor level,
			EntitySpawnReason spawnReason,
			BlockPos pos,
			RandomSource random
	) {
		boolean validGround = level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON);
		boolean brightEnough = EntitySpawnReason.ignoresLightRequirements(spawnReason)
				|| level.getRawBrightness(pos, 0) > 8;
		return validGround && brightEnough;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SOUND_SET.ambientSound().value();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SOUND_SET.hurtSound().value();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SOUND_SET.deathSound().value();
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState blockState) {
		this.playSound(SOUND_SET.stepSound().value(), 0.15F, 1.0F);
	}
}
