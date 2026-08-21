package io.github.kodysimpson.frontier.item;

import io.github.kodysimpson.frontier.Frontier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/**
 * Registry keys for Frontier's items.
 */
public final class FrontierItemKeys {
	public static final ResourceKey<Item> FLINT_KNIFE = create("flint_knife");
	public static final ResourceKey<Item> PLANT_FIBER = create("plant_fiber");

	private static ResourceKey<Item> create(String path) {
		return ResourceKey.create(Registries.ITEM, Frontier.id(path));
	}

	private FrontierItemKeys() {
	}
}
