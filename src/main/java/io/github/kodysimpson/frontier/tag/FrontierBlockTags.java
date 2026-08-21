package io.github.kodysimpson.frontier.tag;

import io.github.kodysimpson.frontier.Frontier;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * Block tags used by Frontier's code.
 */
public final class FrontierBlockTags {
	public static final TagKey<Block> PLANT_FIBER_SOURCES = TagKey.create(
			Registries.BLOCK,
			Frontier.id("plant_fiber_sources")
	);
	public static final TagKey<Block> WILD_HERB_SOURCES = TagKey.create(
			Registries.BLOCK,
			Frontier.id("wild_herb_sources")
	);

	private FrontierBlockTags() {
	}
}
