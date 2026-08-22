package io.github.kodysimpson.frontier.client.entity;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.entity.BoarEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/**
 * Client-only renderer that turns a Boar entity into its model and texture.
 */
public final class BoarRenderer extends MobRenderer<BoarEntity, BoarRenderState, BoarModel> {
	private static final Identifier TEXTURE = Frontier.id("textures/entity/boar.png");

	public BoarRenderer(EntityRendererProvider.Context context) {
		super(context, new BoarModel(context.bakeLayer(FrontierModelLayers.BOAR)), 0.6F);
	}

	@Override
	public BoarRenderState createRenderState() {
		return new BoarRenderState();
	}

	@Override
	public void extractRenderState(BoarEntity entity, BoarRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isAggressive = entity.isAggressive();
	}

	@Override
	public Identifier getTextureLocation(BoarRenderState state) {
		return TEXTURE;
	}
}
