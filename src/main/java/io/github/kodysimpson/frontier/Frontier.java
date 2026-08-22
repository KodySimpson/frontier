package io.github.kodysimpson.frontier;

import io.github.kodysimpson.frontier.block.FrontierBlocks;
import io.github.kodysimpson.frontier.block.entity.FrontierBlockEntities;
import io.github.kodysimpson.frontier.command.FrontierCommands;
import io.github.kodysimpson.frontier.component.FrontierDataComponents;
import io.github.kodysimpson.frontier.entity.FrontierEntities;
import io.github.kodysimpson.frontier.item.FrontierCreativeTabs;
import io.github.kodysimpson.frontier.item.FrontierItems;
import io.github.kodysimpson.frontier.menu.FrontierMenus;
import io.github.kodysimpson.frontier.network.FrontierNetworking;
import io.github.kodysimpson.frontier.recipe.FrontierRecipes;
import io.github.kodysimpson.frontier.survival.FrontierAttachments;
import io.github.kodysimpson.frontier.survival.SurvivalNeeds;
import io.github.kodysimpson.frontier.worldgen.FrontierWorldGeneration;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Frontier's common entrypoint.
 *
 * <p>Everything referenced here must be safe to load on both a Minecraft client and a
 * dedicated server. Client-only setup belongs in {@code FrontierClient}.</p>
 */
public final class Frontier implements ModInitializer {
	public static final String MOD_ID = "frontier";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Frontier is initializing.");

		FrontierDataComponents.initialize();
		FrontierAttachments.initialize();
		FrontierEntities.initialize();
		FrontierItems.initialize();
		FrontierRecipes.initialize();
		FrontierMenus.initialize();
		FrontierNetworking.initialize();
		FrontierBlocks.initialize();
		FrontierBlockEntities.initialize();
		FrontierWorldGeneration.initialize();
		FrontierCreativeTabs.initialize();
		FrontierCommands.initialize();
		SurvivalNeeds.initialize();

		LOGGER.info("Frontier is ready.");
	}

	/**
	 * Creates a namespaced identifier owned by Frontier.
	 *
	 * @param path the path portion, for example {@code flint_knife}
	 * @return an identifier such as {@code frontier:flint_knife}
	 */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
