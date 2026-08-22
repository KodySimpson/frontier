package io.github.kodysimpson.frontier.client.entity;

import io.github.kodysimpson.frontier.Frontier;
import net.minecraft.client.model.geom.ModelLayerLocation;

/**
 * Client-only baked model layer identifiers.
 */
public final class FrontierModelLayers {
	public static final ModelLayerLocation BOAR = new ModelLayerLocation(Frontier.id("boar"), "main");

	private FrontierModelLayers() {
	}
}
