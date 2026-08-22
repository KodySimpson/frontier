package io.github.kodysimpson.frontier.client;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.menu.FrontierMenus;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

/**
 * Frontier's physical-client entrypoint.
 */
public final class FrontierClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Frontier.LOGGER.info("Frontier client is initializing.");
		MenuScreens.register(FrontierMenus.COOKING_POT, CookingPotScreen::new);
		FrontierKeyMappings.initialize();
		FrontierSurvivalHud.initialize();
	}
}
