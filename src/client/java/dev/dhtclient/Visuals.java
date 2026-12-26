package dev.dhtclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** Effects made of particles that only you can see. */
public class Visuals {
	public static boolean wings = true;
	public static final String[] WING_COLOR_NAMES = {"Blue", "White", "Black"};
	public static int wingColor = 0; // 0 = blue, 1 = white, 2 = black
	public static boolean aura = true;
	public static final String[] AURA_COLOR_NAMES = {"Purple", "Blue", "Red", "Gold", "White"};
	public static final int[] AURA_COLORS = {0xB266FF, 0x3FA9FF, 0xFF4455, 0xFFC840, 0xFFFFFF};
	public static int auraColor = 0;
	public static boolean snow = true;
	public static boolean steps = true; // jump rings and footstep dust

	// Change these numbers to change the colors (0xRRGGBB).
	private static final DustParticleOptions RING = new DustParticleOptions(0x4FFFE0, 0.8F);

	private static int age;
	private static boolean wasOnGround = true;
	private static double lastX;
	private static double lastZ;

	/** Runs 20 times a second. */
	public static void tick(Minecraft mc) {
		LocalPlayer player = mc.player;
		ClientLevel level = mc.level;
		if (player == null || level == null || mc.isPaused() || player.isSpectator()) {
			return;
		}
		age++;
		double x = player.getX();
		double y = player.getY();
		double z = player.getZ();

		if (snow) {
			snowfall(level, x, y, z);
		}

		if (steps) {
			// A ring where you jump off the ground.
			if (wasOnGround && !player.onGround() && player.getDeltaMovement().y > 0) {
				for (int i = 0; i < 28; i++) {
					double angle = i * Math.PI * 2 / 28;
					spawn(level, RING, x + Math.cos(angle) * 0.8, y + 0.05, z + Math.sin(angle) * 0.8);
				}
			}
			boolean moved = Math.abs(x - lastX) + Math.abs(z - lastZ) > 0.05;
			if (moved && player.onGround() && age % 3 == 0) {
				spawn(level, ParticleTypes.POOF, x, y + 0.05, z);
			}
		}
		wasOnGround = player.onGround();
		lastX = x;
		lastZ = z;

	}

	/** Snow that drifts with a changing wind and does not fall indoors. */
	private static void snowfall(ClientLevel level, double x, double y, double z) {
		// The wind slowly changes strength and direction.
		double windX = Math.sin(age * 0.008) * 0.06 + Math.sin(age * 0.031) * 0.02;
		double windZ = Math.cos(age * 0.011) * 0.04;

		for (int i = 0; i < 45; i++) {
			double px = x + (Math.random() - 0.5) * 28;
			double py = y + 1 + Math.random() * 9;
			double pz = z + (Math.random() - 0.5) * 28;
			// No open sky above this spot means there is a roof: skip it.
			if (!level.canSeeSky(BlockPos.containing(px, py, pz))) {
				continue;
			}
			// Mostly tiny flakes, with a few bigger ones.
			ParticleOptions flake = Math.random() < 0.75 ? ParticleTypes.WHITE_ASH : ParticleTypes.SNOWFLAKE;
			double fall = -0.06 - Math.random() * 0.05;
			level.addParticle(flake, px, py, pz,
					windX + (Math.random() - 0.5) * 0.02, fall, windZ + (Math.random() - 0.5) * 0.02);
		}
	}

	private static void spawn(ClientLevel level, ParticleOptions type, double x, double y, double z) {
		level.addParticle(type, x, y, z, 0, 0, 0);
	}
}
