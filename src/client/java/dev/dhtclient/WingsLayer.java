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

/** Draws the 3D wings on your own back. */
public class WingsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private static final Identifier WHITE =
			Identifier.fromNamespaceAndPath("dhtclient", "textures/white.png");
	private static final int GLOW = 0xF000F0; // full brightness, so they glow at night

	public WingsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int light,
			AvatarRenderState state, float yRot, float xRot) {
		Minecraft mc = Minecraft.getInstance();
		if (!Visuals.wings || mc.player == null || state.id != mc.player.getId() || state.isInvisible) {
			return;
		}
		// Flap: 20 to 55 degrees backwards.
		float flap = 37 + (float) Math.sin(state.ageInTicks * 0.15F) * 18;

		for (int side = -1; side <= 1; side += 2) {
			pose.pushPose();
			getParentModel().body.translateAndRotate(pose); // follows sneaking
			pose.translate(side * 0.08F, 0.25F, 0.16F);
			pose.mulPose(Axis.YP.rotationDegrees(-side * flap));
			int s = side;
			collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(WHITE),
					(matrix, consumer) -> draw(matrix, consumer, s));
			pose.popPose();
		}
	}

	private static void draw(PoseStack.Pose matrix, VertexConsumer consumer, int side) {
		for (float[][] face : WingShape.FACES) {
			for (float[] v : face) {
				int red = (int) v[3];
				int green = (int) v[4];
				int blue = (int) v[5];
				if (Visuals.wingColor != 0) {
					// 0 = darkest part of the blue wing, 1 = lightest. Keeps the feathers visible.
					float shade = Math.max(0, Math.min(1, ((red + green + blue) / 3F - 164) / 91F));
					int grey = Visuals.wingColor == 1
							? (int) (190 + 65 * shade)  // white with light grey tips
							: (int) (65 - 50 * shade);  // black with dark grey tips
					red = green = blue = grey;
				}
				// In player models y points down, so it is flipped here.
				consumer.addVertex(matrix, v[0] * side, -v[1], v[2])
						.setColor(red, green, blue, 255)
						.setUv(0.5F, 0.5F)
						.setOverlay(OverlayTexture.NO_OVERLAY)
						.setLight(GLOW)
						.setNormal(matrix, v[6] * side, -v[7], v[8]);
			}
		}
	}
}
