package io.github.kodysimpson.frontier.tag;

import io.github.kodysimpson.frontier.Frontier;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** Item groups referenced by Frontier recipes, behavior, and integrations. */
public final class FrontierItemTags {
	public static final TagKey<Item> FIELDCRAFT_TOOLS = TagKey.create(
			Registries.ITEM,
			Frontier.id("fieldcraft_tools")
	);

	private FrontierItemTags() {
	}
}
