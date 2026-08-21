package io.github.kodysimpson.frontier.tag;

import io.github.kodysimpson.frontier.Frontier;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Item tags generated and consumed by Frontier's data providers.
 */
public final class FrontierItemTags {
	public static final TagKey<Item> KNIFE_BLADE_MATERIALS = TagKey.create(
			Registries.ITEM,
			Frontier.id("knife_blade_materials")
	);

	private FrontierItemTags() {
	}
}
