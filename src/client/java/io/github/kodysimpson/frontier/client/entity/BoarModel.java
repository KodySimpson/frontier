package io.github.kodysimpson.frontier.client.entity;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

/**
 * A compact six-part quadruped with a broad snout and small tusks.
 */
public final class BoarModel extends QuadrupedModel<BoarRenderState> {
	public BoarModel(ModelPart root) {
		super(root);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = QuadrupedModel.createBodyMesh(6, true, false, CubeDeformation.NONE);
		mesh.getRoot().addOrReplaceChild(
				"head",
				CubeListBuilder.create()
						.texOffs(0, 0)
						.addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F)
						.texOffs(16, 16)
						.addBox(-3.0F, 0.0F, -10.0F, 6.0F, 3.0F, 2.0F)
						.texOffs(48, 0)
						.addBox(-4.0F, 1.0F, -9.5F, 1.0F, 2.0F, 1.0F)
						.addBox(3.0F, 1.0F, -9.5F, 1.0F, 2.0F, 1.0F),
				PartPose.offset(0.0F, 12.0F, -6.0F)
		);
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(BoarRenderState state) {
		super.setupAnim(state);
		if (state.isAggressive) {
			this.head.xRot += 0.35F;
		}
	}
}
