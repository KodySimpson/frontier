package io.github.kodysimpson.frontier.network;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.survival.SurvivalActions;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/**
 * Frontier's common payload registration and server receivers.
 */
public final class FrontierNetworking {
	public static void initialize() {
		PayloadTypeRegistry.serverboundPlay().register(
				QuickDrinkPayload.TYPE,
				QuickDrinkPayload.STREAM_CODEC
		);
		ServerPlayNetworking.registerGlobalReceiver(
				QuickDrinkPayload.TYPE,
				// Play payload handlers already run on the server thread in Fabric API 26.2.
				(payload, context) -> SurvivalActions.tryQuickDrink(context.player())
		);

		Frontier.LOGGER.info("Registered serverbound payload {}.", QuickDrinkPayload.TYPE.id());
	}

	private FrontierNetworking() {
	}
}
