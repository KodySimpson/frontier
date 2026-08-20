package io.github.kodysimpson.frontier.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.kodysimpson.frontier.item.FrontierCreativeTabs;
import io.github.kodysimpson.frontier.item.FrontierItems;
import io.github.kodysimpson.frontier.tag.FrontierItemTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

/** Generates Frontier's default US English language file. */
public final class FrontierEnglishLanguageProvider extends FabricLanguageProvider {
	public FrontierEnglishLanguageProvider(
			FabricPackOutput output,
			CompletableFuture<HolderLookup.Provider> registryLookup
	) {
		super(output, "en_us", registryLookup);
	}

	@Override
	public void generateTranslations(
			HolderLookup.Provider registryLookup,
			TranslationBuilder translationBuilder
	) {
		translationBuilder.add(FrontierItems.FLINT_KNIFE, "Flint Knife");
		translationBuilder.add(FrontierCreativeTabs.FRONTIER_KEY, "Frontier");
		translationBuilder.add(FrontierItemTags.FIELDCRAFT_TOOLS, "Fieldcraft Tools");
		translationBuilder.add("advancements.frontier.fieldcraft.root.title", "Fieldcraft Begins");
		translationBuilder.add(
				"advancements.frontier.fieldcraft.root.description",
				"Craft or find a Flint Knife"
		);
	}
}
