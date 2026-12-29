package dev.dhtclient;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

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

	/** Your own arm, using your skin, holding the knife. */
	private static void hand(PoseStack pose, SubmitNodeCollector collector, int light) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}
		PlayerSkin skin = player.getSkin();
		Identifier texture = skin.body().texturePath();
		// Slim skins have arms 3 pixels wide, the others 4.
		int wide = skin.model() == PlayerModelType.SLIM ? 3 : 4;
		float half = wide * 0.011F;

		pose.pushPose();
		pose.translate(0.01F, -0.08F, 0);
		pose.mulPose(Axis.ZP.rotationDegrees(-132));
		// The arm itself, then the outer layer (sleeve) a tiny bit bigger.
		arm(pose, collector, texture, light, half, 0.044F, 0, wide, 16);
		arm(pose, collector, texture, light, half, 0.044F, 0.004F, wide, 32);
		pose.popPose();
	}

	/**
	 * One arm box. The hand end is at the bottom (y0) and the shoulder at the top (y1).
	 * top is where this layer starts in the skin picture (16 = arm, 32 = sleeve).
	 */
	private static void arm(PoseStack pose, SubmitNodeCollector collector, Identifier texture, int light,
			float halfX, float halfZ, float grow, int wide, int top) {
		float x0 = -halfX - grow;
		float x1 = halfX + grow;
		float z0 = -halfZ - grow;
		float z1 = halfZ + grow;
		float y0 = -0.05F - grow;
		float y1 = 0.60F + grow;
		int side = top + 4;
		int end = top + 16;
		collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(texture), (m, c) -> {
			// front, back, outer side, inner side
			face(m, c, light, x0, y0, y1, z1, x1, z1, 44, 44 + wide, side, end, 0, 0, 1);
			face(m, c, light, x1, y0, y1, z0, x0, z0, 48 + wide, 48 + 2 * wide, side, end, 0, 0, -1);
			face(m, c, light, x1, y0, y1, z1, x1, z0, 40, 44, side, end, 1, 0, 0);
			face(m, c, light, x0, y0, y1, z0, x0, z1, 44 + wide, 48 + wide, side, end, -1, 0, 0);
			// the two ends: hand, then shoulder
			cap(m, c, light, x0, x1, y0, z0, z1, 44 + wide, 44 + 2 * wide, top, side, -1);
			cap(m, c, light, x0, x1, y1, z0, z1, 44, 44 + wide, top, side, 1);
		});
	}

	/** One long side. u and v are pixel positions in the 64x64 skin. */
	private static void face(PoseStack.Pose m, VertexConsumer c, int light, float xa, float y0, float y1,
			float za, float xb, float zb, int u0, int u1, int vTop, int vBottom, float nx, float ny, float nz) {
		point(c, m, light, xa, y1, za, u0, vTop, nx, ny, nz);
		point(c, m, light, xb, y1, zb, u1, vTop, nx, ny, nz);
		point(c, m, light, xb, y0, zb, u1, vBottom, nx, ny, nz);
		point(c, m, light, xa, y0, za, u0, vBottom, nx, ny, nz);
	}

	private static void cap(PoseStack.Pose m, VertexConsumer c, int light, float x0, float x1, float y,
			float z0, float z1, int u0, int u1, int v0, int v1, float ny) {
		point(c, m, light, x0, y, z0, u0, v0, 0, ny, 0);
		point(c, m, light, x1, y, z0, u1, v0, 0, ny, 0);
		point(c, m, light, x1, y, z1, u1, v1, 0, ny, 0);
		point(c, m, light, x0, y, z1, u0, v1, 0, ny, 0);
	}

	private static void point(VertexConsumer c, PoseStack.Pose m, int light, float x, float y, float z,
			int u, int v, float nx, float ny, float nz) {
		c.addVertex(m, x, y, z)
				.setColor(255, 255, 255, 255)
				.setUv(u / 64F, v / 64F)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(m, nx, ny, nz);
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
