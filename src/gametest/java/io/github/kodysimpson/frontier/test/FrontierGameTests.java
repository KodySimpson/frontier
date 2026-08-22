package io.github.kodysimpson.frontier.test;

import io.github.kodysimpson.frontier.block.FrontierBlocks;
import io.github.kodysimpson.frontier.block.entity.CookingPotBlockEntity;
import io.github.kodysimpson.frontier.entity.BoarEntity;
import io.github.kodysimpson.frontier.entity.FrontierEntities;
import io.github.kodysimpson.frontier.item.FrontierItems;
import io.github.kodysimpson.frontier.survival.SurvivalData;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

@SuppressWarnings("UnstableApiUsage")
public final class FrontierGameTests {
	private static final double ATTRIBUTE_EPSILON = 0.000_001D;

	@GameTest
	public void jumpInvocationChargesOnlySurvivalPlayers(GameTestHelper helper) {
		ServerPlayer survivalPlayer = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		SurvivalData.setStamina(survivalPlayer, 10);
		survivalPlayer.jumpFromGround();
		helper.assertValueEqual(SurvivalData.getStamina(survivalPlayer), 8, "survival stamina");

		ServerPlayer creativePlayer = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
		SurvivalData.setStamina(creativePlayer, 10);
		creativePlayer.jumpFromGround();
		helper.assertValueEqual(SurvivalData.getStamina(creativePlayer), 10, "creative stamina");
		helper.succeed();
	}

	@GameTest(maxTicks = 220)
	public void heatedCookingPotCompletesHerbalTeaTransaction(GameTestHelper helper) {
		BlockPos potPos = new BlockPos(1, 2, 1);
		helper.setBlock(potPos.below(), Blocks.MAGMA_BLOCK);
		helper.setBlock(potPos, FrontierBlocks.COOKING_POT);

		CookingPotBlockEntity pot = helper.getBlockEntity(potPos, CookingPotBlockEntity.class);
		pot.setItem(CookingPotBlockEntity.MAIN_INGREDIENT_SLOT, new ItemStack(FrontierItems.WILD_HERBS));
		pot.setItem(CookingPotBlockEntity.SERVING_CONTAINER_SLOT, new ItemStack(Items.GLASS_BOTTLE));
		pot.setWater(1, false);

		helper.succeedWhen(() -> {
			helper.assertTrue(
					pot.getItem(CookingPotBlockEntity.RESULT_SLOT).is(FrontierItems.HERBAL_TEA),
					"Cooking Pot should produce Herbal Tea"
			);
			helper.assertTrue(
					pot.getItem(CookingPotBlockEntity.MAIN_INGREDIENT_SLOT).isEmpty(),
					"main ingredient should be consumed exactly once"
			);
			helper.assertTrue(
					pot.getItem(CookingPotBlockEntity.SERVING_CONTAINER_SLOT).isEmpty(),
					"serving container should be consumed exactly once"
			);
			helper.assertValueEqual(pot.getWaterUnits(), 0, "remaining water units");
		});
	}

	@GameTest(maxTicks = 40)
	public void hurtBoarAlertsItsPackAndKeepsFinalAttributes(GameTestHelper helper) {
		BoarEntity hurtBoar = helper.spawn(FrontierEntities.BOAR, new BlockPos(1, 1, 1));
		BoarEntity packMate = helper.spawn(FrontierEntities.BOAR, new BlockPos(3, 1, 1));
		Zombie attacker = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(5, 1, 1));

		assertAttribute(helper, hurtBoar, Attributes.MAX_HEALTH, 20.0D, "maximum health");
		assertAttribute(helper, hurtBoar, Attributes.MOVEMENT_SPEED, 0.27D, "movement speed");
		assertAttribute(helper, hurtBoar, Attributes.ATTACK_DAMAGE, 5.0D, "attack damage");
		assertAttribute(helper, hurtBoar, Attributes.FOLLOW_RANGE, 20.0D, "follow range");
		assertAttribute(helper, hurtBoar, Attributes.ATTACK_KNOCKBACK, 0.5D, "attack knockback");

		// HurtByTargetGoal compares the victim's hurt timestamp with its previous
		// observation, so let the newly spawned entities tick before the hit.
		helper.runAfterDelay(1, () ->
				helper.hurt(hurtBoar, helper.getLevel().damageSources().mobAttack(attacker), 1.0F));
		helper.succeedWhen(() -> {
			helper.assertTrue(hurtBoar.getTarget() == attacker, "hurt boar should target its attacker");
			helper.assertTrue(packMate.getTarget() == attacker, "nearby boar should share the target");
		});
	}

	private static void assertAttribute(
			GameTestHelper helper,
			BoarEntity boar,
			net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
			double expected,
			String name
	) {
		double actual = boar.getAttributeValue(attribute);
		helper.assertTrue(Math.abs(actual - expected) < ATTRIBUTE_EPSILON, name + " was " + actual);
	}

	public FrontierGameTests() {
	}
}
