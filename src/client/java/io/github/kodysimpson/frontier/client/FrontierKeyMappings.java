package io.github.kodysimpson.frontier.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.network.QuickDrinkPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

/**
 * Client-only input that asks the logical server to perform survival actions.
 */
public final class FrontierKeyMappings {
	private static final KeyMapping.Category SURVIVAL_CATEGORY = KeyMapping.Category.register(
			Frontier.id("survival")
	);

	private static final KeyMapping QUICK_DRINK = KeyMappingHelper.registerKeyMapping(
			new KeyMapping(
					"key.frontier.quick_drink",
					InputConstants.Type.KEYSYM,
					InputConstants.KEY_V,
					SURVIVAL_CATEGORY
			)
	);

	public static void initialize() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (QUICK_DRINK.consumeClick()) {
				if (ClientPlayNetworking.canSend(QuickDrinkPayload.TYPE)) {
					ClientPlayNetworking.send(QuickDrinkPayload.INSTANCE);
				}
			}
		});

		Frontier.LOGGER.info("Registered the Quick Drink key mapping.");
	}

	private FrontierKeyMappings() {
	}
}
