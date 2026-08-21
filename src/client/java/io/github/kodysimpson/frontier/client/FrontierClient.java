package io.github.kodysimpson.frontier.client;

import io.github.kodysimpson.frontier.Frontier;
import net.fabricmc.api.ClientModInitializer;

/**
 * Frontier's physical-client entrypoint.
 */
public final class FrontierClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Frontier.LOGGER.info("Frontier client is initializing.");
		FrontierKeyMappings.initialize();
		FrontierSurvivalHud.initialize();
	}
}
