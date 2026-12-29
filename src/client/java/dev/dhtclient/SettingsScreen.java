package dev.dhtclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/** Turn features on and off. Opens with Right Shift. */
public class SettingsScreen extends DhtScreen {
	private final Screen parent;

	public SettingsScreen(Screen parent) {
		super("DHT Client settings");
		this.parent = parent;
	}

	@Override
	protected void layout() {
		int left = width / 2 - 154;
		int right = width / 2 + 4;
		int y = 36;

		// Left column: HUD.
		onOff(left, y, "Dynamic Island", () -> Hud.island, () -> Hud.island = !Hud.island);
		onOff(left, y + 22, "Player card", () -> Hud.card, () -> Hud.card = !Hud.card);
		onOff(left, y + 44, "Keystrokes", () -> Hud.keys, () -> Hud.keys = !Hud.keys);
		onOff(left, y + 66, "Armor HUD", () -> Hud.armorHud, () -> Hud.armorHud = !Hud.armorHud);
		onOff(left, y + 88, "Potion HUD", () -> Hud.potionHud, () -> Hud.potionHud = !Hud.potionHud);
		onOff(left, y + 110, "Custom main menu", () -> Config.customMenu,
				() -> Config.customMenu = !Config.customMenu);
		toggle(left, y + 132, 150, () -> "Aspect: " + AspectRatio.NAMES[AspectRatio.selected],
				() -> AspectRatio.selected != 0,
				() -> AspectRatio.selected = (AspectRatio.selected + 1) % AspectRatio.NAMES.length);

		// Right column: visuals.
		onOff(right, y, "Wings", () -> Visuals.wings, () -> Visuals.wings = !Visuals.wings);
		toggle(right, y + 22, 150, () -> "Wing color: " + Visuals.WING_COLOR_NAMES[Visuals.wingColor],
				() -> false,
				() -> Visuals.wingColor = (Visuals.wingColor + 1) % Visuals.WING_COLOR_NAMES.length);
		onOff(right, y + 44, "Aura", () -> Visuals.aura, () -> Visuals.aura = !Visuals.aura);
		toggle(right, y + 66, 150, () -> "Aura color: " + Visuals.AURA_COLOR_NAMES[Visuals.auraColor],
				() -> false,
				() -> Visuals.auraColor = (Visuals.auraColor + 1) % Visuals.AURA_COLORS.length);
		onOff(right, y + 88, "Snow", () -> Visuals.snow, () -> Visuals.snow = !Visuals.snow);
		onOff(right, y + 110, "Jump rings", () -> Visuals.steps, () -> Visuals.steps = !Visuals.steps);
		onOff(right, y + 132, "Karambit", () -> Karambit.enabled, () -> Karambit.enabled = !Karambit.enabled);

		toggle(right, y + 154, 150, () -> "Inspect: " + InspectStyles.NAMES[InspectStyles.selected],
				() -> false,
				() -> InspectStyles.selected = (InspectStyles.selected + 1) % InspectStyles.NAMES.length);

		button(left, y + 154, 150, "Done", this::onClose);
	}

	private void onOff(int x, int y, String name, java.util.function.BooleanSupplier on, Runnable flip) {
		toggle(x, y, 150, () -> name + ": " + (on.getAsBoolean() ? "ON" : "OFF"), on, flip);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		g.drawString(font, "DHT Client settings", (width - font.width("DHT Client settings")) / 2, 18, ACCENT, true);
		super.render(g, mouseX, mouseY, delta);
	}

	@Override
	public void onClose() {
		Config.saveIfChanged();
		minecraft.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
