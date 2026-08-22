package io.github.kodysimpson.frontier.menu;

import io.github.kodysimpson.frontier.Frontier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;

/**
 * Common menu-type registration. Screen registration remains client-only.
 */
public final class FrontierMenus {
	public static final MenuType<CookingPotMenu> COOKING_POT = Registry.register(
			BuiltInRegistries.MENU,
			Frontier.id("cooking_pot"),
			new MenuType<>(CookingPotMenu::new, FeatureFlagSet.of())
	);

	public static void initialize() {
		Frontier.LOGGER.info("Registered menu {}.", BuiltInRegistries.MENU.getKey(COOKING_POT));
	}

	private FrontierMenus() {
	}
}
