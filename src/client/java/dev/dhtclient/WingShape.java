package dev.dhtclient;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the 3D shape of one wing. Units are blocks: x goes out from the back,
 * y goes up, z goes backwards. Each face is 4 corners; each corner is
 * {x, y, z, red, green, blue, normalX, normalY, normalZ}.
 */
public class WingShape {
	public static final List<float[][]> FACES = build();

	private static List<float[][]> build() {
		List<float[][]> faces = new ArrayList<>();
		// Long outer feathers: white at the top, blue toward the tips.
		for (int i = 0; i < 10; i++) {
			float t = i / 9F;
			feather(faces, armX(t), armY(t), -100 + 100 * t,
					0.55F + 0.45F * t, 0.17F, 0.000F + i * 0.004F, 0x3FA9FF);
		}
		// Shorter middle and top layers, each a little further back.
		for (int i = 0; i < 9; i++) {
			float t = i / 8F;
			feather(faces, armX(t), armY(t), -100 + 85 * t, 0.36F + 0.14F * t, 0.16F,
					0.045F + i * 0.003F, 0x9BD8FF);
		}
		for (int i = 0; i < 8; i++) {
			float t = i / 7F;
			feather(faces, armX(t), armY(t), -100 + 70 * t, 0.22F, 0.15F,
					0.080F + i * 0.002F, 0xF2FBFF);
		}
		// The arm bone along the top edge.
		for (int i = 0; i < 8; i++) {
			float a = i / 8F;
			float b = (i + 1) / 8F;
			float thick = 0.07F - 0.04F * a;
			float[][] outline = {
					{armX(a), armY(a) + thick}, {armX(b), armY(b) + thick},
					{armX(b), armY(b) - thick}, {armX(a), armY(a) - thick}};
			prism(faces, outline, 0.03F, 0.12F, 0xDDF4FF, 0xDDF4FF);
		}
		return faces;
	}

	// The curve of the arm: from the back, up, then out to the wing tip.
	private static float armX(float t) {
		return 2 * (1 - t) * t * 0.55F + t * t * 1.25F + 0.04F;
	}

	private static float armY(float t) {
		return 2 * (1 - t) * t * 0.75F + t * t * 0.40F;
	}

	/** One pointed feather. angle: -90 points down, 0 points outward. */
	private static void feather(List<float[][]> faces, float x, float y, float angle,
			float length, float width, float z, int tipColor) {
		float dx = (float) Math.cos(Math.toRadians(angle));
		float dy = (float) Math.sin(Math.toRadians(angle));
		float[][] shape = {{0, 0.3F}, {0.55F, 0.5F}, {0.85F, 0.3F}, {1, 0},
				{0.85F, -0.3F}, {0.55F, -0.5F}, {0, -0.3F}};
		float[][] outline = new float[shape.length][];
		for (int i = 0; i < shape.length; i++) {
			float along = shape[i][0] * length;
			float across = shape[i][1] * width;
			outline[i] = new float[] {x + dx * along - dy * across, y + dy * along + dx * across};
		}
		prism(faces, outline, z, z + 0.025F, 0xFFFFFF, tipColor);
	}

	/** Gives a flat outline some thickness. Color fades from the first corner outward. */
	private static void prism(List<float[][]> faces, float[][] outline, float near, float far,
			int baseColor, int tipColor) {
		int n = outline.length;
		float reach = 0.001F;
		for (float[] p : outline) {
			reach = Math.max(reach, distance(p, outline[0]));
		}
		int[] colors = new int[n];
		for (int i = 0; i < n; i++) {
			colors[i] = mix(baseColor, tipColor, distance(outline[i], outline[0]) / reach);
		}
		// Front and back, as a fan of triangles (the last corner is repeated).
		for (int i = 1; i < n - 1; i++) {
			int[] ids = {0, i, i + 1, i + 1};
			float[][] front = new float[4][];
			float[][] back = new float[4][];
			for (int k = 0; k < 4; k++) {
				int id = ids[k];
				front[k] = corner(outline[id], far, colors[id], 0, 0, 1);
				back[k] = corner(outline[id], near, colors[id], 0, 0, -1);
			}
			faces.add(front);
			faces.add(back);
		}
		// Sides.
		for (int i = 0; i < n; i++) {
			int j = (i + 1) % n;
			float ex = outline[j][0] - outline[i][0];
			float ey = outline[j][1] - outline[i][1];
			float len = Math.max(0.0001F, (float) Math.hypot(ex, ey));
			float nx = -ey / len;
			float ny = ex / len;
			faces.add(new float[][] {
					corner(outline[i], far, colors[i], nx, ny, 0),
					corner(outline[j], far, colors[j], nx, ny, 0),
					corner(outline[j], near, colors[j], nx, ny, 0),
					corner(outline[i], near, colors[i], nx, ny, 0)});
		}
	}

	private static float distance(float[] a, float[] b) {
		return (float) Math.hypot(a[0] - b[0], a[1] - b[1]);
	}

	private static float[] corner(float[] p, float z, int color, float nx, float ny, float nz) {
		return new float[] {p[0], p[1], z, color >> 16 & 255, color >> 8 & 255, color & 255, nx, ny, nz};
	}

	private static int mix(int a, int b, float t) {
		int result = 0;
		for (int shift = 0; shift <= 16; shift += 8) {
			int from = a >> shift & 255;
			int to = b >> shift & 255;
			result |= (int) (from + (to - from) * t) << shift;
		}
		return result;
	}
}
