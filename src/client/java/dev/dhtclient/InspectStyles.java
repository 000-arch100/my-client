/*
 * The Turn, Toss, Flip and Flourish movements are adapted from
 * "Inspect Animations" by SoundsoftheSun (MIT License).
 * See resources: META-INF/licenses/inspect-animations.txt
 */
package dev.dhtclient;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

/** The different ways to inspect the knife. */
public class InspectStyles {
	public static final String[] NAMES = {"CS2", "Turn", "Toss", "Flip", "Flourish"};
	private static final int CS2 = 0;
	private static final int TURN = 1;
	private static final int TOSS = 2;
	private static final int FLIP = 3;
	private static final int FLOURISH = 4;
	/** How long one loop takes (seconds) and how many loops each style has. */
	private static final float[] LOOP_SECONDS = {4.5F, 0.6F, 0.6F, 0.6F, 0.8F};
	private static final int[] LOOPS = {1, 7, 2, 2, 4};

	public static int selected = 0;

	public static float seconds() {
		return LOOP_SECONDS[selected] * LOOPS[selected];
	}

	public static boolean isCs2() {
		return selected == CS2;
	}

	/** Moves the hand and knife together. progress goes from 0 to 1. */
	public static void moveHand(PoseStack pose, float progress) {
		if (selected != TURN) {
			return;
		}
		float at = progress * LOOPS[TURN];
		int loop = Math.min((int) at, LOOPS[TURN] - 1);
		float t = at - loop;
		if (loop < 1) {
			turn(pose, lerp(0, -5, t), lerp(0, -25, t), lerp(0, 75, t), lerp(0, 0.1F, t));
		} else if (loop < 3) {
			turn(pose, -5, -25, 75, 0.1F);
		} else if (loop < 4) {
			turn(pose, lerp(-5, 0, t), lerp(-25, 55, t), lerp(75, -35, t), 0.1F);
		} else if (loop < 6) {
			turn(pose, 0, 55, -35, 0.1F);
		} else {
			turn(pose, 0, lerp(55, 0, t), lerp(-35, 0, t), lerp(0.1F, 0, t));
		}
	}

	private static void turn(PoseStack pose, float x, float y, float z, float up) {
		pose.mulPose(Axis.XP.rotationDegrees(x));
		pose.mulPose(Axis.YP.rotationDegrees(y));
		pose.mulPose(Axis.ZP.rotationDegrees(z));
		pose.translate(0, up, 0);
	}

	/** Moves only the knife. */
	public static void moveKnife(PoseStack pose, float progress) {
		if (selected == CS2 || selected == TURN) {
			return;
		}
		float at = progress * LOOPS[selected];
		int loop = Math.min((int) at, LOOPS[selected] - 1);
		float t = at - loop;
		float angle = 360 * t;
		if (selected == TOSS) {
			// Up in the first loop, back down in the second.
			pose.translate(0, 0.4F * (loop < 1 ? ease(t) : 1 - ease(t)), 0);
			pose.mulPose(Axis.XP.rotationDegrees(angle));
			pose.mulPose(Axis.YP.rotationDegrees(angle));
		} else if (selected == FLIP) {
			pose.mulPose(Axis.XP.rotationDegrees(angle));
		} else if (selected == FLOURISH) {
			// Out to the side and back while spinning.
			pose.translate(-0.4F * ease(loop % 2 == 0 ? t : 1 - t), 0, 0);
			pose.mulPose(Axis.ZP.rotationDegrees(angle));
		}
	}

	private static float lerp(float from, float to, float t) {
		return from + (to - from) * t;
	}

	private static float ease(float t) {
		return t < 0.5F ? 8 * t * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 4) / 2;
	}
}
