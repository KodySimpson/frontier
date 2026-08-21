package io.github.kodysimpson.frontier.block;

import io.github.kodysimpson.frontier.Frontier;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;

/**
 * Paired registry keys for Frontier blocks that also have inventory items.
 */
public final class FrontierBlockItemIds {
	public static final BlockItemId TRAIL_MARKER = create("trail_marker");
	public static final BlockItemId ROCK_SALT_ORE = create("rock_salt_ore");
	public static final BlockItemId COOKING_POT = create("cooking_pot");

	private static BlockItemId create(String path) {
		Identifier id = Frontier.id(path);
		return BlockItemId.create(id, id);
	}

	private FrontierBlockItemIds() {
	}
}
