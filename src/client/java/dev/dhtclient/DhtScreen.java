package dev.dhtclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** Shared look for our screens: dark background and flat buttons. */
public abstract class DhtScreen extends Screen {
	protected static final int ACCENT = 0xFF4FB8FF;
	protected static final int WHITE = 0xFFFFFFFF;

	private record Item(int x, int y, int width, Supplier<String> label, BooleanSupplier on, Runnable action) {
		boolean contains(double mx, double my) {
			return mx >= x && mx < x + width && my >= y && my < y + 20;
		}
	}

	private final List<Item> items = new ArrayList<>();

	protected DhtScreen(String title) {
		super(Component.literal(title));
	}

	@Override
	protected void init() {
		items.clear();
		layout();
	}

	/** Each screen adds its buttons here. */
	protected abstract void layout();

	protected void button(int x, int y, int width, String label, Runnable action) {
		items.add(new Item(x, y, width, () -> label, () -> false, action));
	}

	/** A button whose text changes; it gets a blue stripe while "on" is true. */
	protected void toggle(int x, int y, int width, Supplier<String> label, BooleanSupplier on, Runnable action) {
		items.add(new Item(x, y, width, label, on, action));
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		g.fillGradient(0, 0, width, height, 0xF0101428, 0xF0281440);
		// Slowly falling snow.
		long time = System.currentTimeMillis();
		for (int i = 0; i < 90; i++) {
			int x = (int) Math.floorMod(i * 97L + time / (90 + i % 5 * 20), (long) Math.max(1, width));
			int y = (int) Math.floorMod(i * 53L + time / (25 + i % 7 * 6), (long) Math.max(1, height));
			int size = i % 6 == 0 ? 2 : 1;
			g.fill(x, y, x + size, y + size, 0x90FFFFFF);
		}
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		for (Item item : items) {
			boolean hover = item.contains(mouseX, mouseY);
			g.fill(item.x, item.y, item.x + item.width, item.y + 20, hover ? 0xD0303A5A : 0xB0141828);
			if (item.on.getAsBoolean()) {
				g.fill(item.x, item.y, item.x + 3, item.y + 20, ACCENT);
			}
			String text = item.label.get();
			g.drawString(font, text, item.x + (item.width - font.width(text)) / 2, item.y + 6,
					hover ? ACCENT : WHITE, true);
		}
		super.render(g, mouseX, mouseY, delta);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0) {
			for (Item item : items) {
				if (item.contains(event.x(), event.y())) {
					item.action.run();
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}
}
