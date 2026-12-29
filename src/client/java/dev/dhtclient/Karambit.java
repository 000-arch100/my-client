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

	/**
	 * The inspect animation, copied from how CS2 does it. Each row is:
	 * time (0 to 1), move x, move y, turn (yaw), tilt (roll), knife spin, left hand.
	 */
	private static final float[][] INSPECT = {
			{0.00F, 0, 0, 0, 0, 0, 0},
			{0.14F, -0.08F, -0.08F, 30, -80, 0, 1},   // both hands come up, knife lies flat
			{0.40F, -0.10F, -0.07F, 45, -90, 0, 1},   // hold and look
			{0.52F, 0.02F, 0.08F, -20, -25, 0, 0},    // right hand lifts, left hand leaves
			{0.74F, 0, 0.08F, -55, 10, 1080, 0},      // three spins on the finger
			{0.87F, 0, 0.02F, -10, 15, 1080, 0},
			{1.00F, 0, 0, 0, 0, 1080, 0}};

	private static float key(float time, int column) {
		for (int i = 1; i < INSPECT.length; i++) {
			if (time <= INSPECT[i][0]) {
				float[] a = INSPECT[i - 1];
				float[] b = INSPECT[i];
				return a[column] + (b[column] - a[column]) * ease((time - a[0]) / (b[0] - a[0]));
			}
		}
		return INSPECT[INSPECT.length - 1][column];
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

		// Where the knife hand rests.
		float x = 0.36F;
		float y = -0.05F + (float) Math.sin(now / 500_000_000.0) * 0.004F;
		float z = -0.75F;
		float yaw = -15;
		float roll = 0;
		float spin = 0;
		float leftHand = 0; // 0 = hidden below the screen, 1 = fully shown

		float draw = progress(drawStart, 0.8F, now);
		float slash = progress(slashStart, 0.35F, now);
		float inspect = progress(inspectStart, InspectStyles.seconds(), now);

		if (draw >= 0) {
			y -= (1 - ease(draw * 1.8F)) * 0.6F;
			spin = 720 * ease(draw); // two turns around the finger ring
		}
		if (slash >= 0) {
			float s = (float) Math.sin(slash * Math.PI);
			x -= s * 0.38F;
			y += s * (backhand ? 0.10F : -0.06F);
			z -= s * 0.10F;
			roll = s * (backhand ? -55 : 75);
			yaw -= s * 30;
		} else if (inspect >= 0 && InspectStyles.isCs2()) {
			x += key(inspect, 1);
			y += key(inspect, 2);
			yaw += key(inspect, 3);
			roll += key(inspect, 4);
			spin = key(inspect, 5);
			leftHand = key(inspect, 6);
		}

		pose.pushPose();
		pose.translate(x, y, z);
		// The other inspect styles (not while attacking).
		float style = slash < 0 ? inspect : -1;
		if (style >= 0) InspectStyles.moveHand(pose, style);
		pose.mulPose(Axis.YP.rotationDegrees(yaw));
		pose.mulPose(Axis.ZP.rotationDegrees(roll));

		// The knife turns around the ring, which is the point (0, 0, 0).
		pose.pushPose();
		if (style >= 0) InspectStyles.moveKnife(pose, style);
		pose.mulPose(Axis.ZP.rotationDegrees(spin));
		pose.mulPose(Axis.ZP.rotationDegrees(90));
		pose.scale(0.0022F, 0.0022F, 0.0022F);
		collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(WHITE),
				(matrix, consumer) -> knife(matrix, consumer, light));
		pose.popPose();

		hand(pose, collector, light, false);
		pose.popPose();

		if (leftHand > 0) {
			pose.pushPose();
			pose.translate(-0.30F, -0.30F - (1 - leftHand) * 0.5F, -0.75F);
			hand(pose, collector, light, true);
			pose.popPose();
		}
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

	/** Your own arm, using your skin, as big and square as in normal Minecraft. */
	private static void hand(PoseStack pose, SubmitNodeCollector collector, int light, boolean left) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}
		PlayerSkin skin = player.getSkin();
		Identifier texture = skin.body().texturePath();
		// Slim skins have arms 3 pixels wide, the others 4.
		int wide = skin.model() == PlayerModelType.SLIM ? 3 : 4;
		float half = wide * 0.022F;

		pose.pushPose();
		pose.translate(left ? 0 : 0.02F, -0.14F, -0.12F);
		pose.mulPose(Axis.ZP.rotationDegrees(left ? 140 : -132));
		// Where each layer starts in the skin picture: the arm, then the sleeve.
		int skinU = left ? 32 : 40;
		int skinV = left ? 48 : 16;
		int sleeveU = left ? 48 : 40;
		int sleeveV = left ? 48 : 32;
		arm(pose, collector, texture, light, half, 0.088F, 0, wide, skinU, skinV);
		arm(pose, collector, texture, light, half, 0.088F, 0.006F, wide, sleeveU, sleeveV);
		pose.popPose();
	}

	/**
	 * One arm box. The hand end is at the bottom (y0) and the shoulder at the top (y1).
	 * u and top are where this layer starts in the skin picture.
	 */
	private static void arm(PoseStack pose, SubmitNodeCollector collector, Identifier texture, int light,
			float halfX, float halfZ, float grow, int wide, int u, int top) {
		float x0 = -halfX - grow;
		float x1 = halfX + grow;
		float z0 = -halfZ - grow;
		float z1 = halfZ + grow;
		float y0 = -0.09F - grow;
		float y1 = 0.85F + grow;
		int side = top + 4;
		int end = top + 16;
		collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(texture), (m, c) -> {
			// front, back, outer side, inner side
			face(m, c, light, x0, y0, y1, z1, x1, z1, u + 4, u + 4 + wide, side, end, 0, 0, 1);
			face(m, c, light, x1, y0, y1, z0, x0, z0, u + 8 + wide, u + 8 + 2 * wide, side, end, 0, 0, -1);
			face(m, c, light, x1, y0, y1, z1, x1, z0, u, u + 4, side, end, 1, 0, 0);
			face(m, c, light, x0, y0, y1, z0, x0, z1, u + 4 + wide, u + 8 + wide, side, end, -1, 0, 0);
			// the two ends: hand, then shoulder
			cap(m, c, light, x0, x1, y0, z0, z1, u + 4 + wide, u + 4 + 2 * wide, top, side, -1);
			cap(m, c, light, x0, x1, y1, z0, z1, u + 4, u + 4 + wide, top, side, 1);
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
