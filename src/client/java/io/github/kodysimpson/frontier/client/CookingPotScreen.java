package io.github.kodysimpson.frontier.client;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.menu.CookingPotMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * Client-only view of the four slot and four integer Cooking Pot menu state.
 */
public final class CookingPotScreen extends AbstractContainerScreen<CookingPotMenu> {
	private static final Identifier BACKGROUND = Frontier.id("textures/gui/container/cooking_pot.png");
	private static final int TEXTURE_WIDTH = 176;
	private static final int TEXTURE_HEIGHT = 166;

	public CookingPotScreen(CookingPotMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, TEXTURE_WIDTH, TEXTURE_HEIGHT);
	}

	@Override
	protected void init() {
		super.init();
		titleLabelX = (imageWidth - font.width(title)) / 2;
	}

	@Override
	public void extractBackground(
			GuiGraphicsExtractor graphics,
			int mouseX,
			int mouseY,
			float partialTick
	) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		graphics.blit(
				RenderPipelines.GUI_TEXTURED,
				BACKGROUND,
				leftPos,
				topPos,
				0.0F,
				0.0F,
				imageWidth,
				imageHeight,
				TEXTURE_WIDTH,
				TEXTURE_HEIGHT
		);

		int progressWidth = Mth.ceil(menu.cookProgress() * 24.0F);
		graphics.fill(leftPos + 100, topPos + 39, leftPos + 124, topPos + 45, 0xFF3A281C);
		graphics.fill(leftPos + 101, topPos + 40, leftPos + 101 + progressWidth, topPos + 44, 0xFFE6A23C);

		int purificationWidth = Mth.floor(menu.purificationProgress() * 22.0F);
		graphics.fill(leftPos + 100, topPos + 47, leftPos + 124, topPos + 52, 0xFF26343A);
		graphics.fill(
				leftPos + 101,
				topPos + 48,
				leftPos + 101 + purificationWidth,
				topPos + 51,
				0xFF66D9E8
		);

		int waterHeight = menu.waterUnits() * 3;
		graphics.fill(leftPos + 86, topPos + 36, leftPos + 91, topPos + 50, 0xFF26343A);
		graphics.fill(
				leftPos + 87,
				topPos + 49 - waterHeight,
				leftPos + 90,
				topPos + 49,
				menu.waterPurified() ? 0xFF66D9E8 : 0xFF4A8FB0
		);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractLabels(graphics, mouseX, mouseY);
		graphics.text(
				font,
				Component.translatable("container.frontier.cooking_pot.water", menu.waterUnits()),
				76,
				19,
				0xFF3F3027,
				false
		);
		if (menu.waterUnits() > 0) {
			graphics.text(
					font,
					Component.translatable(
							menu.waterPurified()
									? "container.frontier.cooking_pot.purified"
									: "container.frontier.cooking_pot.untreated"
					),
					76,
					29,
					0xFF5C4637,
					false
			);
			if (!menu.waterPurified()) {
				graphics.text(
						font,
						Component.translatable(
								"container.frontier.cooking_pot.purification_progress",
								menu.purificationPercent()
						),
						102,
						53,
						0xFF3F3027,
						false
				);
			}
		}
	}
}
