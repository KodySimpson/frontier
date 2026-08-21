package io.github.kodysimpson.frontier.item;

import java.util.function.Function;

import io.github.kodysimpson.frontier.Frontier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/**
 * Item instances registered by Frontier.
 */
public final class FrontierItems {
	public static final Item FLINT_KNIFE = register(
			FrontierItemKeys.FLINT_KNIFE,
			FlintKnifeItem::new,
			new Item.Properties().durability(64)
	);

	public static final Item PLANT_FIBER = register(
			FrontierItemKeys.PLANT_FIBER,
			Item::new,
			new Item.Properties()
	);

	private static Item register(
			ResourceKey<Item> itemKey,
			Function<Item.Properties, Item> itemFactory,
			Item.Properties properties
	) {
		Item item = itemFactory.apply(properties.setId(itemKey));
		return Registry.register(BuiltInRegistries.ITEM, itemKey, item);
	}

	/**
	 * Loading this class evaluates its static fields and registers every item above.
	 */
	public static void initialize() {
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(FLINT_KNIFE));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(PLANT_FIBER));
	}

	private FrontierItems() {
	}
}
