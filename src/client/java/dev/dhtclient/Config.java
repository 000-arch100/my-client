package dev.dhtclient;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Saves your settings to config/dhtclient.properties. */
public class Config {
	public static boolean customMenu = true;
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("dhtclient.properties");
	private static Properties saved = new Properties();

	private static Properties current() {
		Properties p = new Properties();
		p.setProperty("customMenu", String.valueOf(customMenu));
		p.setProperty("island", String.valueOf(Hud.island));
		p.setProperty("card", String.valueOf(Hud.card));
		p.setProperty("keystrokes", String.valueOf(Hud.keys));
		p.setProperty("armor", String.valueOf(Hud.armorHud));
		p.setProperty("potions", String.valueOf(Hud.potionHud));
		p.setProperty("wings", String.valueOf(Visuals.wings));
		p.setProperty("wingColor", String.valueOf(Visuals.wingColor));
		p.setProperty("aura", String.valueOf(Visuals.aura));
		p.setProperty("auraColor", String.valueOf(Visuals.auraColor));
		p.setProperty("snow", String.valueOf(Visuals.snow));
		p.setProperty("steps", String.valueOf(Visuals.steps));
		p.setProperty("karambit", String.valueOf(Karambit.enabled));
		p.setProperty("aspect", String.valueOf(AspectRatio.selected));
		p.setProperty("inspect", String.valueOf(InspectStyles.selected));
		return p;
	}

	public static void load() {
		Properties p = current();
		if (Files.exists(FILE)) {
			try (Reader reader = Files.newBufferedReader(FILE)) {
				p.load(reader);
			} catch (IOException e) {
				System.err.println("DHT Client: could not read settings: " + e);
			}
		}
		customMenu = bool(p, "customMenu");
		Hud.island = bool(p, "island");
		Hud.card = bool(p, "card");
		Hud.keys = bool(p, "keystrokes");
		Hud.armorHud = bool(p, "armor");
		Hud.potionHud = bool(p, "potions");
		Visuals.wings = bool(p, "wings");
		Visuals.wingColor = number(p, "wingColor", Visuals.WING_COLOR_NAMES.length);
		Visuals.aura = bool(p, "aura");
		Visuals.auraColor = number(p, "auraColor", Visuals.AURA_COLORS.length);
		Visuals.snow = bool(p, "snow");
		Visuals.steps = bool(p, "steps");
		Karambit.enabled = bool(p, "karambit");
		AspectRatio.selected = number(p, "aspect", AspectRatio.NAMES.length);
		InspectStyles.selected = number(p, "inspect", InspectStyles.NAMES.length);
		saved = current();
	}

	/** Writes the file only when something has changed. */
	public static void saveIfChanged() {
		Properties now = current();
		if (now.equals(saved)) {
			return;
		}
		saved = now;
		try (Writer writer = Files.newBufferedWriter(FILE)) {
			now.store(writer, "DHT Client");
		} catch (IOException e) {
			System.err.println("DHT Client: could not save settings: " + e);
		}
	}

	private static boolean bool(Properties p, String key) {
		return Boolean.parseBoolean(p.getProperty(key));
	}

	private static int number(Properties p, String key, int limit) {
		try {
			return Math.floorMod(Integer.parseInt(p.getProperty(key)), limit);
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
