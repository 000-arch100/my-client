package dev.dhtclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** Effects made of particles that only you can see. */
public class Visuals {
	public static boolean wings = true;
	public static final String[] WING_COLOR_NAMES = {"Blue", "White", "Black"};
	public static int wingColor = 0; // 0 = blue, 1 = white, 2 = black
	public static boolean aura = true;
	public static boolean snow = true;
	public static boolean steps = true; // jump rings and footstep dust

	// Change these numbers to change the colors (0xRRGGBB).
	private static final DustParticleOptions AURA = new DustParticleOptions(0xB266FF, 0.8F);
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
			for (int i = 0; i < 6; i++) {
				spawn(level, ParticleTypes.SNOWFLAKE,
						x + (Math.random() - 0.5) * 18,
						y + 2 + Math.random() * 5,
						z + (Math.random() - 0.5) * 18);
			}
		}

		if (aura) {
			for (int i = 0; i < 3; i++) {
				double angle = age * 0.25 + i * Math.PI * 2 / 3;
				spawn(level, AURA, x + Math.cos(angle) * 0.9, y + (age % 40) / 20.0,
						z + Math.sin(angle) * 0.9);
			}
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

	private static void spawn(ClientLevel level, ParticleOptions type, double x, double y, double z) {
		level.addParticle(type, x, y, z, 0, 0, 0);
	}
}
