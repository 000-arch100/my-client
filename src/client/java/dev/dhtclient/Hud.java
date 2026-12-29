package dev.dhtclient;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Everything DHT Client draws on screen. */
public class Hud {
	// Which parts are shown. Change them in the settings menu.
	public static boolean island = true;
	public static boolean card = true;
	public static boolean keys = true;
	public static boolean armorHud = true;
	public static boolean potionHud = true;

	// Colors are written as 0xAARRGGBB (AA = how solid it is).
	private static final int ACCENT = 0xFF4FB8FF;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int BOX = 0x80000000;
	private static final int PRESSED = 0xC04FB8FF;
	private static final int PANEL = 0xB0101018;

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

		if (island) island(g, mc, player);
		if (card) playerCard(g, mc, player);
		if (keys) keystrokes(g, mc, 4, 56);
		if (armorHud) armor(g, mc, player);
		if (potionHud) potions(g, mc, player);
	}

	/** The bar at the top middle: name, FPS, ping and the real time. */
	private static void island(GuiGraphics g, Minecraft mc, LocalPlayer player) {
		PlayerInfo info = player.connection.getPlayerInfo(player.getUUID());
		int ping = info == null ? 0 : info.getLatency();
		String name = "DHT Client";
		String stats = "  |  " + mc.getFps() + " FPS  |  " + ping + " ms  |  "
				+ LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
		int width = mc.font.width(name) + mc.font.width(stats) + 20;
		int x = (g.guiWidth() - width) / 2;

		roundBox(g, x, 4, width, 18, PANEL);
		g.drawString(mc.font, name, x + 10, 9, ACCENT, true);
		g.drawString(mc.font, stats, x + 10 + mc.font.width(name), 9, WHITE, true);
	}

	/** Your face, name, health, food and position. */
	private static void playerCard(GuiGraphics g, Minecraft mc, LocalPlayer player) {
		roundBox(g, 4, 4, 136, 46, PANEL);
		PlayerFaceRenderer.draw(g, player.getSkin(), 9, 9, 24);
		g.drawString(mc.font, player.getName().getString(), 38, 9, WHITE, true);
		bar(g, 38, 21, player.getHealth() / player.getMaxHealth(), 0xFFFF5566);
		bar(g, 38, 28, player.getFoodData().getFoodLevel() / 20F, 0xFFFFB84F);
		String position = String.format("XYZ %d %d %d",
				player.getBlockX(), player.getBlockY(), player.getBlockZ());
		g.drawString(mc.font, position, 9, 38, ACCENT, true);
	}

	/** A 96 pixel bar; amount goes from 0 (empty) to 1 (full). */
	private static void bar(GuiGraphics g, int x, int y, float amount, int color) {
		int filled = Math.round(96 * Math.max(0, Math.min(1, amount)));
		g.fill(x, y, x + 96, y + 4, BOX);
		g.fill(x, y, x + filled, y + 4, color);
	}

	/** A box with rounded corners. */
	private static void roundBox(GuiGraphics g, int x, int y, int width, int height, int color) {
		g.fill(x + 3, y, x + width - 3, y + 1, color);
		g.fill(x + 1, y + 1, x + width - 1, y + 3, color);
		g.fill(x, y + 3, x + width, y + height - 3, color);
		g.fill(x + 1, y + height - 3, x + width - 1, y + height - 1, color);
		g.fill(x + 3, y + height - 1, x + width - 3, y + height, color);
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
