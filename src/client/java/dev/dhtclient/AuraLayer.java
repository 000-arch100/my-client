package dev.dhtclient;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Flames wrapped around your body and a magic circle at your feet. */
public class AuraLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private static final Identifier FLAMES =
			Identifier.fromNamespaceAndPath("dhtclient", "textures/aura.png");
	private static final Identifier CIRCLE =
			Identifier.fromNamespaceAndPath("dhtclient", "textures/circle.png");
	private static final int GLOW = 0xF000F0;
	private static final int SIDES = 24;

	public AuraLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int light,
			AvatarRenderState state, float yRot, float xRot) {
		Minecraft mc = Minecraft.getInstance();
		if (!Visuals.aura || mc.player == null || state.id != mc.player.getId() || state.isInvisible) {
			return;
		}
		int color = Visuals.AURA_COLORS[Visuals.auraColor];
		float time = state.ageInTicks;

		// Two layers of flames that turn in opposite directions.
		flames(pose, collector, color, time * 3, 0.55F, (time * 0.012F) % 0.5F, 210);
		flames(pose, collector, color, -time * 2, 0.70F, (time * 0.020F) % 0.5F, 130);

		// The circle on the ground. In player models the feet are at y = 1.5.
		pose.pushPose();
		pose.translate(0, 1.48F, 0);
		pose.mulPose(Axis.YP.rotationDegrees(time * 2));
		collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(CIRCLE),
				(matrix, consumer) -> {
					vertex(consumer, matrix, -1, 0, -1, 0, 0, color, 255);
					vertex(consumer, matrix, -1, 0, 1, 0, 1, color, 255);
					vertex(consumer, matrix, 1, 0, 1, 1, 1, color, 255);
					vertex(consumer, matrix, 1, 0, -1, 1, 0, color, 255);
				});
		pose.popPose();
	}

	private static void flames(PoseStack pose, SubmitNodeCollector collector, int color,
			float turn, float radius, float scroll, int alpha) {
		pose.pushPose();
		pose.mulPose(Axis.YP.rotationDegrees(turn));
		collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(FLAMES),
				(matrix, consumer) -> {
					// Bottom, middle and top of the tube: height, size, how solid.
					float[] y = {1.5F, 0.6F, -0.8F};
					float[] size = {1.0F, 1.1F, 0.6F};
					int[] solid = {alpha, alpha, 0};
					for (int row = 0; row < 2; row++) {
						// The picture moves upward as time passes.
						float v1 = scroll + (row == 0 ? 0.5F : 0.3F);
						float v2 = scroll + (row == 0 ? 0.3F : 0F);
						for (int i = 0; i < SIDES; i++) {
							float u1 = (float) i / SIDES;
							float u2 = (float) (i + 1) / SIDES;
							double a1 = u1 * Math.PI * 2;
							double a2 = u2 * Math.PI * 2;
							float r1 = radius * size[row];
							float r2 = radius * size[row + 1];
							vertex(consumer, matrix, (float) Math.cos(a1) * r1, y[row],
									(float) Math.sin(a1) * r1, u1, v1, color, solid[row]);
							vertex(consumer, matrix, (float) Math.cos(a2) * r1, y[row],
									(float) Math.sin(a2) * r1, u2, v1, color, solid[row]);
							vertex(consumer, matrix, (float) Math.cos(a2) * r2, y[row + 1],
									(float) Math.sin(a2) * r2, u2, v2, color, solid[row + 1]);
							vertex(consumer, matrix, (float) Math.cos(a1) * r2, y[row + 1],
									(float) Math.sin(a1) * r2, u1, v2, color, solid[row + 1]);
						}
					}
				});
		pose.popPose();
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose matrix, float x, float y, float z,
			float u, float v, int color, int alpha) {
		consumer.addVertex(matrix, x, y, z)
				.setColor(color >> 16 & 255, color >> 8 & 255, color & 255, alpha)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(GLOW)
				.setNormal(matrix, 0, -1, 0);
	}
}
