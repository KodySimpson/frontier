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
	public static final ResourceKey<Item> ROPE = create("rope");
	public static final ResourceKey<Item> WILD_HERBS = create("wild_herbs");
	public static final ResourceKey<Item> ROCK_SALT = create("rock_salt");
	public static final ResourceKey<Item> BANDAGE = create("bandage");
	public static final ResourceKey<Item> CANTEEN = create("canteen");
	public static final ResourceKey<Item> HERBAL_TEA = create("herbal_tea");
	public static final ResourceKey<Item> HERB_STEW = create("herb_stew");
	public static final ResourceKey<Item> BOAR_SPAWN_EGG = create("boar_spawn_egg");

	private static ResourceKey<Item> create(String path) {
		return ResourceKey.create(Registries.ITEM, Frontier.id(path));
	}

	private FrontierItemKeys() {
	}
}
