package io.github.kodysimpson.frontier.mixin;

import io.github.kodysimpson.frontier.survival.SurvivalData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Charges server-owned stamina after a ground-jump invocation reaches its tail.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityJumpMixin {
	@Inject(method = "jumpFromGround", at = @At("TAIL"))
	private void frontier$chargeStaminaAfterGroundJump(CallbackInfo callbackInfo) {
		if ((Object)this instanceof ServerPlayer player && !player.isCreative() && !player.isSpectator()) {
			SurvivalData.addStamina(player, -2);
		}
	}
}
