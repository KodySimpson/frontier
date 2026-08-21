package io.github.kodysimpson.frontier.component;

import io.github.kodysimpson.frontier.Frontier;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * Data component types stored on Frontier item stacks.
 */
public final class FrontierDataComponents {
	public static final DataComponentType<CanteenContents> CANTEEN_CONTENTS = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			Frontier.id("canteen_contents"),
			DataComponentType.<CanteenContents>builder()
					.persistent(CanteenContents.CODEC)
					.networkSynchronized(CanteenContents.STREAM_CODEC)
					.build()
	);

	public static void initialize() {
		ItemComponentTooltipProviderRegistry.addLast(CANTEEN_CONTENTS);
		Frontier.LOGGER.info(
				"Registered data component {}.",
				BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(CANTEEN_CONTENTS)
		);
	}

	private FrontierDataComponents() {
	}
}
