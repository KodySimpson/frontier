package io.github.kodysimpson.frontier.item;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.block.FrontierBlocks;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * Creative inventory tabs owned by Frontier.
 */
public final class FrontierCreativeTabs {
	public static final ResourceKey<CreativeModeTab> FRONTIER_KEY = ResourceKey.create(
			BuiltInRegistries.CREATIVE_MODE_TAB.key(),
			Frontier.id("frontier")
	);

	public static final CreativeModeTab FRONTIER = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(FrontierItems.FLINT_KNIFE))
			.title(Component.translatable("creativeTab.frontier"))
			.displayItems((parameters, output) -> {
				output.accept(FrontierItems.FLINT_KNIFE);
				output.accept(FrontierItems.PLANT_FIBER);
				output.accept(FrontierItems.ROPE);
				output.accept(FrontierItems.WILD_HERBS);
				output.accept(FrontierItems.ROCK_SALT);
				output.accept(FrontierItems.BANDAGE);
				output.accept(FrontierItems.CANTEEN);
				output.accept(FrontierItems.HERBAL_TEA);
				output.accept(FrontierItems.HERB_STEW);
				output.accept(FrontierItems.BOAR_SPAWN_EGG);
				output.accept(FrontierItems.RAW_BOAR_MEAT);
				output.accept(FrontierItems.COOKED_BOAR_MEAT);
				output.accept(FrontierItems.BOAR_HIDE);
				output.accept(FrontierItems.BOAR_STEW);
				output.accept(FrontierBlocks.TRAIL_MARKER.asItem());
				output.accept(FrontierBlocks.ROCK_SALT_ORE.asItem());
				output.accept(FrontierBlocks.COOKING_POT.asItem());
			})
			.build();

	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, FRONTIER_KEY, FRONTIER);
		Frontier.LOGGER.info("Registered creative tab {}.", BuiltInRegistries.CREATIVE_MODE_TAB.getKey(FRONTIER));
	}

	private FrontierCreativeTabs() {
	}
}
