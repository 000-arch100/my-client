package dev.dhtclient;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

/** A karambit and hand that replace the sword in first person. */
public class Karambit {
	public static boolean enabled = true;

	private static final Identifier WHITE =
			Identifier.fromNamespaceAndPath("dhtclient", "textures/white.png");
	/** One row per triangle: 3 corners (9 numbers), normal (3), color (3). */
	private static final float[][] TRIANGLES = load();

	private static long lastFrame;
	private static long drawStart;
	private static long slashStart;
	private static long inspectStart;
	private static float lastSwing;
	private static boolean backhand;

	public static void inspect() {
		inspectStart = System.nanoTime();
	}

	private static float[][] load() {
		try (InputStream file = Karambit.class.getResourceAsStream("/assets/dhtclient/models/karambit.bin")) {
			DataInputStream in = new DataInputStream(new BufferedInputStream(file));
			float[][] triangles = new float[in.readInt()][15];
			for (float[] t : triangles) {
				for (int i = 0; i < t.length; i++) {
					t[i] = in.readFloat();
				}
			}
			return triangles;
		} catch (IOException e) {
			throw new IllegalStateException("Could not load the knife model", e);
		}
	}

	/** Progress from 0 to 1, or -1 when the animation is not running. */
	private static float progress(long start, float seconds, long now) {
		if (start == 0) {
			return -1;
		}
		float p = (now - start) / (seconds * 1_000_000_000F);
		return p <= 1 ? p : -1;
	}

	private static float ease(float t) {
		t = Math.max(0, Math.min(1, t));
		return t * t * (3 - 2 * t);
	}

	public static void render(PoseStack pose, SubmitNodeCollector collector, int light, float swing) {
		long now = System.nanoTime();
		// Not drawn a moment ago means the knife was just pulled out.
		if (now - lastFrame > 250_000_000L) {
			drawStart = now;
			inspectStart = 0;
		}
		lastFrame = now;
		// The game's swing goes above 0 when you attack: start our slash.
		if (swing > 0 && (lastSwing == 0 || swing < lastSwing)) {
			slashStart = now;
			inspectStart = 0;
			backhand = !backhand;
		}
		lastSwing = swing;

		float x = 0.40F;
		float y = -0.09F + (float) Math.sin(now / 500_000_000.0) * 0.004F;
		float z = -0.75F;
		float yaw = -20;
		float roll = 0;
		float spin = 0;

		float draw = progress(drawStart, 0.8F, now);
		float slash = progress(slashStart, 0.35F, now);
		float inspect = progress(inspectStart, 4F, now);

		if (draw >= 0) {
			y -= (1 - ease(draw * 1.8F)) * 0.55F;
			spin = 720 * ease(draw); // two turns around the finger ring
		}
		if (slash >= 0) {
			float s = (float) Math.sin(slash * Math.PI);
			x -= s * 0.38F;
			y += s * (backhand ? 0.10F : -0.06F);
			z -= s * 0.10F;
			roll = s * (backhand ? -55 : 75);
			yaw -= s * 30;
		} else if (inspect >= 0) {
			float hold = Math.min(1, Math.min(inspect, 1 - inspect) * 6);
			x -= 0.22F * hold;
			y += 0.06F * hold;
			// Show one side, spin on the ring, show the other side, go back.
			yaw += 55 * ease(inspect / 0.2F) - 125 * ease((inspect - 0.55F) / 0.15F)
					+ 70 * ease((inspect - 0.85F) / 0.15F);
			roll = -25 * hold;
			spin = 1080 * ease((inspect - 0.25F) / 0.3F);
		}

		pose.pushPose();
		pose.translate(x, y, z);
		pose.mulPose(Axis.YP.rotationDegrees(yaw));
		pose.mulPose(Axis.ZP.rotationDegrees(roll));

		// The knife turns around the ring, which is the point (0, 0, 0).
		pose.pushPose();
		pose.mulPose(Axis.ZP.rotationDegrees(spin));
		pose.mulPose(Axis.ZP.rotationDegrees(90));
		pose.scale(0.0017F, 0.0017F, 0.0017F);
		collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(WHITE),
				(matrix, consumer) -> knife(matrix, consumer, light));
		pose.popPose();

		hand(pose, collector, light);
		pose.popPose();
	}

	private static void knife(PoseStack.Pose matrix, VertexConsumer consumer, int light) {
		for (float[] t : TRIANGLES) {
			// The game wants 4 corners, so the last one is used twice.
			for (int corner : new int[] {0, 3, 6, 6}) {
				vertex(consumer, matrix, t[corner], t[corner + 1], t[corner + 2],
						(int) t[12], (int) t[13], (int) t[14], light, t[9], t[10], t[11]);
			}
		}
	}

	private static void hand(PoseStack pose, SubmitNodeCollector collector, int light) {
		int skin = 0xD6A080;
		int shade = 0xBE896C;
		box(pose, collector, light, -0.035F, -0.115F, -0.045F, 0.04F, -0.035F, 0.035F, skin);
		for (int finger = 0; finger < 4; finger++) {
			float top = -0.036F - finger * 0.021F;
			box(pose, collector, light, -0.052F, top - 0.017F, -0.03F, -0.02F, top, 0.048F,
					finger % 2 == 0 ? skin : shade);
		}
		pose.pushPose();
		pose.translate(0.01F, -0.08F, 0);
		pose.mulPose(Axis.ZP.rotationDegrees(-132));
		box(pose, collector, light, -0.04F, -0.045F, -0.045F, 0.04F, 0.55F, 0.045F, shade);
		box(pose, collector, light, -0.05F, 0.14F, -0.055F, 0.05F, 0.62F, 0.055F, 0x2B3A55);
		pose.popPose();
	}

	private static void box(PoseStack pose, SubmitNodeCollector collector, int light,
			float x0, float y0, float z0, float x1, float y1, float z1, int color) {
		// Each face: 4 corners (which end of x, y, z), then its direction.
		int[][] faces = {
				{0, 1, 3, 2, -1, 0, 0}, {4, 6, 7, 5, 1, 0, 0}, {0, 4, 5, 1, 0, -1, 0},
				{2, 3, 7, 6, 0, 1, 0}, {0, 2, 6, 4, 0, 0, -1}, {1, 5, 7, 3, 0, 0, 1}};
		collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(WHITE), (matrix, consumer) -> {
			for (int[] face : faces) {
				for (int i = 0; i < 4; i++) {
					int c = face[i];
					vertex(consumer, matrix, (c & 4) == 0 ? x0 : x1, (c & 2) == 0 ? y0 : y1,
							(c & 1) == 0 ? z0 : z1, color >> 16 & 255, color >> 8 & 255, color & 255,
							light, face[4], face[5], face[6]);
				}
			}
		});
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose matrix, float x, float y, float z,
			int red, int green, int blue, int light, float nx, float ny, float nz) {
		consumer.addVertex(matrix, x, y, z)
				.setColor(red, green, blue, 255)
				.setUv(0.5F, 0.5F)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(matrix, nx, ny, nz);
	}
}
