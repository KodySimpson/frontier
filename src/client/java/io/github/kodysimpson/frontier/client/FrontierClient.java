package io.github.kodysimpson.frontier.client;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.client.entity.BoarModel;
import io.github.kodysimpson.frontier.client.entity.BoarRenderer;
import io.github.kodysimpson.frontier.client.entity.FrontierModelLayers;
import io.github.kodysimpson.frontier.entity.FrontierEntities;
import io.github.kodysimpson.frontier.menu.FrontierMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRenderers;

/**
 * Frontier's physical-client entrypoint.
 */
public final class FrontierClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Frontier.LOGGER.info("Frontier client is initializing.");
		ModelLayerRegistry.registerModelLayer(FrontierModelLayers.BOAR, BoarModel::createBodyLayer);
		EntityRenderers.register(FrontierEntities.BOAR, BoarRenderer::new);
		MenuScreens.register(FrontierMenus.COOKING_POT, CookingPotScreen::new);
		FrontierKeyMappings.initialize();
		FrontierSurvivalHud.initialize();
	}
}
