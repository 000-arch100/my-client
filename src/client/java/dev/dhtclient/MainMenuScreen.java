package dev.dhtclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

/** Our own main menu. */
public class MainMenuScreen extends DhtScreen {
	/** Set when you ask for the normal menu, so we stop replacing it. */
	public static boolean useVanilla = false;

	public MainMenuScreen() {
		super("DHT Client");
	}

	@Override
	protected void layout() {
		int x = width / 2 - 90;
		int y = height / 2 - 40;
		button(x, y, 180, "Singleplayer", () -> minecraft.setScreen(new SelectWorldScreen(this)));
		button(x, y + 24, 180, "Multiplayer", () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
		button(x, y + 48, 180, "Options", () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
		button(x, y + 72, 180, "Client settings", () -> minecraft.setScreen(new SettingsScreen(this)));
		button(x, y + 96, 88, "Vanilla menu", () -> {
			useVanilla = true;
			minecraft.setScreen(new TitleScreen());
		});
		button(x + 92, y + 96, 88, "Quit", () -> minecraft.stop());
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		// The title, three times bigger than normal text.
		g.pose().pushMatrix();
		g.pose().translate(width / 2F, height / 2F - 80);
		g.pose().scale(3, 3);
		g.drawString(font, "DHT CLIENT", -font.width("DHT CLIENT") / 2, 0, ACCENT, true);
		g.pose().popMatrix();
		g.drawString(font, "Minecraft 1.21.11", 6, height - 14, WHITE, true);
		super.render(g, mouseX, mouseY, delta);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
