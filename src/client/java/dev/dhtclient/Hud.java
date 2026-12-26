package dev.dhtclient;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Everything DHT Client draws on screen. */
public class Hud {
	// Colors are written as 0xAARRGGBB (AA = how solid it is).
	private static final int ACCENT = 0xFF4FB8FF;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int BOX = 0x80000000;
	private static final int PRESSED = 0xC04FB8FF;

	private static final EquipmentSlot[] ARMOR = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
	};

	public static void render(GuiGraphics g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		// Hide with F1, and stay out of the way of the F3 screen.
		if (player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) {
			return;
		}

		text(g, mc, "DHT Client", 4, 4, ACCENT);
		text(g, mc, "FPS: " + mc.getFps(), 4, 16, WHITE);

		PlayerInfo info = player.connection.getPlayerInfo(player.getUUID());
		if (info != null) {
			text(g, mc, "Ping: " + info.getLatency() + " ms", 4, 28, WHITE);
		}

		keystrokes(g, mc, 4, 44);
		armor(g, mc, player);
		potions(g, mc, player);
	}

	private static void keystrokes(GuiGraphics g, Minecraft mc, int x, int y) {
		key(g, mc, "W", mc.options.keyUp, x + 22, y, 20);
		key(g, mc, "A", mc.options.keyLeft, x, y + 22, 20);
		key(g, mc, "S", mc.options.keyDown, x + 22, y + 22, 20);
		key(g, mc, "D", mc.options.keyRight, x + 44, y + 22, 20);
		key(g, mc, "L " + Clicks.LEFT.perSecond(), mc.options.keyAttack, x, y + 44, 31);
		key(g, mc, "R " + Clicks.RIGHT.perSecond(), mc.options.keyUse, x + 33, y + 44, 31);
		key(g, mc, "SPACE", mc.options.keyJump, x, y + 66, 64);
	}

	private static void key(GuiGraphics g, Minecraft mc, String label, KeyMapping key,
			int x, int y, int width) {
		g.fill(x, y, x + width, y + 20, key.isDown() ? PRESSED : BOX);
		g.drawString(mc.font, label, x + (width - mc.font.width(label)) / 2, y + 6, WHITE, false);
	}

	/** Armor icons with their durability, on the right side. */
	private static void armor(GuiGraphics g, Minecraft mc, LocalPlayer player) {
		int x = g.guiWidth() - 22;
		int y = g.guiHeight() / 2 - 36;
		for (EquipmentSlot slot : ARMOR) {
			ItemStack stack = player.getItemBySlot(slot);
			if (!stack.isEmpty()) {
				g.renderItem(stack, x, y);
				g.renderItemDecorations(mc.font, stack, x, y);
				if (stack.isDamageableItem()) {
					String left = String.valueOf(stack.getMaxDamage() - stack.getDamageValue());
					g.drawString(mc.font, left, x - mc.font.width(left) - 3, y + 4, WHITE, true);
				}
			}
			y += 18;
		}
	}

	/** Active potion effects with the time left, at the bottom left. */
	private static void potions(GuiGraphics g, Minecraft mc, LocalPlayer player) {
		int y = g.guiHeight() - 60;
		for (MobEffectInstance effect : player.getActiveEffects()) {
			String name = effect.getEffect().value().getDisplayName().getString();
			if (effect.getAmplifier() > 0) {
				name += " " + (effect.getAmplifier() + 1);
			}
			int seconds = effect.getDuration() / 20; // 20 ticks = 1 second
			String time = effect.isInfiniteDuration()
					? "--:--" : String.format("%d:%02d", seconds / 60, seconds % 60);
			text(g, mc, name + "  " + time, 4, y, WHITE);
			y -= 12;
		}
	}

	/** Text on a dark box. */
	private static void text(GuiGraphics g, Minecraft mc, String text, int x, int y, int color) {
		g.fill(x - 2, y - 2, x + mc.font.width(text) + 2, y + 10, BOX);
		g.drawString(mc.font, text, x, y, color, true);
	}
}
