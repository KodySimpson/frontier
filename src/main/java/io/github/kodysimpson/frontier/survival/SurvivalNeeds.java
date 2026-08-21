package io.github.kodysimpson.frontier.survival;

import io.github.kodysimpson.frontier.Frontier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Advances Frontier's survival needs once per logical-server tick.
 */
public final class SurvivalNeeds {
	private static final int HYDRATION_DRAIN_INTERVAL = 1200;
	private static final int SPRINT_DRAIN_INTERVAL = 10;
	private static final int STAMINA_RECOVERY_INTERVAL = 20;
	private static final int DEHYDRATION_DAMAGE_INTERVAL = 200;

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(SurvivalNeeds::tickPlayers);
		Frontier.LOGGER.info("Registered Frontier survival-needs ticker.");
	}

	private static void tickPlayers(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!tracksNeeds(player)) {
				continue;
			}

			int age = player.tickCount;
			int hydration = SurvivalData.getHydration(player);
			if (age > 0 && age % HYDRATION_DRAIN_INTERVAL == 0) {
				hydration = SurvivalData.addHydration(player, -1);
			}

			int stamina = SurvivalData.getStamina(player);
			if (player.isSprinting()) {
				if (age > 0 && age % SPRINT_DRAIN_INTERVAL == 0) {
					stamina = SurvivalData.addStamina(player, -1);
				}

				if (stamina == 0) {
					player.setSprinting(false);
				}
			} else if (hydration > 0 && age > 0 && age % STAMINA_RECOVERY_INTERVAL == 0) {
				SurvivalData.addStamina(player, 1);
			}

			if (hydration == 0) {
				if (age > 0 && age % DEHYDRATION_DAMAGE_INTERVAL == 0) {
					player.hurtServer(player.level(), player.damageSources().starve(), 1.0F);
				}
			}
		}
	}

	private static boolean tracksNeeds(ServerPlayer player) {
		return !player.isCreative() && !player.isSpectator();
	}

	private SurvivalNeeds() {
	}
}
