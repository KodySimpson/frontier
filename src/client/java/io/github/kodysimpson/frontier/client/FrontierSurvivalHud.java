package io.github.kodysimpson.frontier.client;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.survival.FrontierAttachments;
import io.github.kodysimpson.frontier.survival.SurvivalData;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/**
 * Client-only hydration and stamina status bars.
 *
 * <p>The server remains authoritative over both survival stats. This renderer only reads the
 * synchronized attachment replicas and smooths their presentation locally.</p>
 */
public final class FrontierSurvivalHud {
	private static final Identifier STAMINA_BAR_ID = Frontier.id("stamina_bar");
	private static final Identifier HYDRATION_BAR_ID = Frontier.id("hydration_bar");
	private static final Identifier BAR_TEXTURE = Frontier.id("textures/gui/survival_bars.png");

	private static final int BAR_WIDTH = 81;
	private static final int BAR_HEIGHT = 9;
	private static final int STATUS_BAR_HEIGHT = 10;
	private static final int SIDE_WIDTH = 91;
	private static final int TEXTURE_WIDTH = 128;
	private static final int TEXTURE_HEIGHT = 32;
	private static final int STAMINA_TEXTURE_Y = 0;
	private static final int HYDRATION_TEXTURE_Y = 16;
	private static final int EMPTY_TRACK_COLOR = 0x55FFFFFF;

	private static final SmoothedBar STAMINA_BAR = new SmoothedBar();
	private static final SmoothedBar HYDRATION_BAR = new SmoothedBar();

	public static void initialize() {
		HudElementRegistry.attachElementBefore(
				VanillaHudElements.HEALTH_BAR,
				STAMINA_BAR_ID,
				(graphics, deltaTracker) -> renderBar(
						graphics,
						deltaTracker,
						STAMINA_BAR_ID,
						FrontierAttachments.STAMINA,
						STAMINA_TEXTURE_Y,
						true,
						STAMINA_BAR
				)
		);
		HudStatusBarHeightRegistry.addLeft(
				STAMINA_BAR_ID,
				player -> shouldRender(player) ? STATUS_BAR_HEIGHT : 0
		);

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.FOOD_BAR,
				HYDRATION_BAR_ID,
				(graphics, deltaTracker) -> renderBar(
						graphics,
						deltaTracker,
						HYDRATION_BAR_ID,
						FrontierAttachments.HYDRATION,
						HYDRATION_TEXTURE_Y,
						false,
						HYDRATION_BAR
				)
		);
		HudStatusBarHeightRegistry.addRight(
				HYDRATION_BAR_ID,
				player -> shouldRender(player) ? STATUS_BAR_HEIGHT : 0
		);
	}

	private static void renderBar(
			GuiGraphicsExtractor graphics,
			DeltaTracker deltaTracker,
			Identifier id,
			AttachmentType<Integer> attachment,
			int textureY,
			boolean leftSide,
			SmoothedBar smoothedBar
	) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;

		if (!shouldRender(player)) {
			return;
		}

		int value = Mth.clamp(
				player.getAttachedOrElse(attachment, SurvivalData.DEFAULT_STAT),
				SurvivalData.MIN_STAT,
				SurvivalData.MAX_STAT
		);
		float displayedValue = smoothedBar.update(player, value, deltaTracker.getRealtimeDeltaTicks());
		int fillWidth = Mth.clamp(
				Math.round(displayedValue / SurvivalData.MAX_STAT * BAR_WIDTH),
				0,
				BAR_WIDTH
		);

		int centerX = graphics.guiWidth() / 2;
		int x = leftSide ? centerX - SIDE_WIDTH + 5 : centerX + 5;
		int y = graphics.guiHeight() - HudStatusBarHeightRegistry.getHeight(id);

		graphics.blit(
				RenderPipelines.GUI_TEXTURED,
				BAR_TEXTURE,
				x,
				y,
				0,
				textureY,
				BAR_WIDTH,
				BAR_HEIGHT,
				TEXTURE_WIDTH,
				TEXTURE_HEIGHT,
				EMPTY_TRACK_COLOR
		);

		if (fillWidth > 0) {
			graphics.blit(
					RenderPipelines.GUI_TEXTURED,
					BAR_TEXTURE,
					x,
					y,
					0,
					textureY,
					fillWidth,
					BAR_HEIGHT,
					TEXTURE_WIDTH,
					TEXTURE_HEIGHT,
					smoothedBar.fillColor(value)
			);
		}

		String text = value + "/" + SurvivalData.MAX_STAT;
		graphics.text(
				minecraft.font,
				text,
				x + (BAR_WIDTH - minecraft.font.width(text)) / 2,
				y,
				0xFFFFFFFF,
				true
		);
	}

	private static boolean shouldRender(Player player) {
		Minecraft minecraft = Minecraft.getInstance();
		return player != null
				&& !minecraft.gui.hud.isHidden()
				&& !player.isCreative()
				&& !player.isSpectator();
	}

	private static final class SmoothedBar {
		private Player trackedPlayer;
		private float displayedValue = SurvivalData.DEFAULT_STAT;
		private float pulseTime;

		private float update(Player player, int value, float realtimeDeltaTicks) {
			float delta = Mth.clamp(realtimeDeltaTicks, 0.0F, 1.0F);

			if (this.trackedPlayer != player) {
				this.trackedPlayer = player;
				this.displayedValue = value;
				this.pulseTime = 0.0F;
			} else {
				this.displayedValue = Mth.lerp(delta * 0.25F, this.displayedValue, value);
				if (Math.abs(this.displayedValue - value) < 0.01F) {
					this.displayedValue = value;
				}
			}

			if (value <= 5) {
				this.pulseTime += delta;
			} else {
				this.pulseTime = 0.0F;
			}

			return this.displayedValue;
		}

		private int fillColor(int value) {
			if (value > 5) {
				return 0xFFFFFFFF;
			}

			int alpha = 223 + Math.round(Mth.sin(this.pulseTime * 0.35F) * 32.0F);
			return alpha << 24 | 0x00FFFFFF;
		}
	}

	private FrontierSurvivalHud() {
	}
}
