package dev.dhtclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** The mod starts here. */
public class DhtClient implements ClientModInitializer {
	private boolean usedLastTick;

	@Override
	public void onInitializeClient() {
		// Draw our HUD every frame, on top of the normal one.
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("dhtclient", "hud"), Hud::render);

		// Attach the 3D wings to the player model.
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatar) {
				helper.register(new WingsLayer(avatar));
				helper.register(new AuraLayer(avatar));
			}
		});

		KeyMapping.Category category =
				KeyMapping.Category.register(Identifier.fromNamespaceAndPath("dhtclient", "main"));
		KeyMapping wings = key("wings", GLFW.GLFW_KEY_U, category);
		KeyMapping aura = key("aura", GLFW.GLFW_KEY_O, category);
		KeyMapping snow = key("snow", GLFW.GLFW_KEY_J, category);
		KeyMapping steps = key("steps", GLFW.GLFW_KEY_H, category);

		KeyMapping wingColor = key("wing_color", GLFW.GLFW_KEY_I, category);

		KeyMapping aspect = key("aspect", GLFW.GLFW_KEY_N, category);

		KeyMapping auraColor = key("aura_color", GLFW.GLFW_KEY_M, category);

		KeyMapping knife = key("knife", GLFW.GLFW_KEY_K, category);
		KeyMapping inspect = key("inspect", GLFW.GLFW_KEY_R, category);

		KeyMapping menu = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT, category);
		Config.load();

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (menu.consumeClick()) {
				if (mc.screen == null) mc.setScreen(new SettingsScreen(null));
			}
			// Swap the normal title screen for ours.
			if (Config.customMenu && !MainMenuScreen.useVanilla
					&& mc.screen != null && mc.screen.getClass() == TitleScreen.class) {
				mc.setScreen(new MainMenuScreen());
			}
			Config.saveIfChanged();
			while (knife.consumeClick()) Karambit.enabled = !Karambit.enabled;
			while (inspect.consumeClick()) {
				// Shift + R picks the next style, R plays it.
				if (mc.options.keyShift.isDown()) {
					InspectStyles.selected = (InspectStyles.selected + 1) % InspectStyles.NAMES.length;
					if (mc.player != null) {
						mc.player.displayClientMessage(Component.literal(
								"Inspect: " + InspectStyles.NAMES[InspectStyles.selected]), true);
					}
				}
				Karambit.inspect();
			}
			// Right click also inspects. Only on the first tick of the press.
			boolean use = mc.screen == null && mc.options.keyUse.isDown();
			if (use && !usedLastTick && mc.player != null
					&& mc.player.getMainHandItem().is(ItemTags.SWORDS)) {
				Karambit.inspect();
			}
			usedLastTick = use;
			while (auraColor.consumeClick()) {
				Visuals.auraColor = (Visuals.auraColor + 1) % Visuals.AURA_COLORS.length;
				if (mc.player != null) {
					mc.player.displayClientMessage(Component.literal(
							"Aura: " + Visuals.AURA_COLOR_NAMES[Visuals.auraColor]), true);
				}
			}
			while (aspect.consumeClick()) {
				AspectRatio.selected = (AspectRatio.selected + 1) % AspectRatio.NAMES.length;
				if (mc.player != null) {
					mc.player.displayClientMessage(Component.literal(
							"Aspect ratio: " + AspectRatio.NAMES[AspectRatio.selected]), true);
				}
			}
			while (wingColor.consumeClick()) {
				Visuals.wingColor = (Visuals.wingColor + 1) % Visuals.WING_COLOR_NAMES.length;
				if (mc.player != null) {
					mc.player.displayClientMessage(Component.literal(
							"Wings: " + Visuals.WING_COLOR_NAMES[Visuals.wingColor]), true);
				}
			}
			while (wings.consumeClick()) Visuals.wings = !Visuals.wings;
			while (aura.consumeClick()) Visuals.aura = !Visuals.aura;
			while (snow.consumeClick()) Visuals.snow = !Visuals.snow;
			while (steps.consumeClick()) Visuals.steps = !Visuals.steps;
			Visuals.tick(mc);
		});
	}

	private static KeyMapping key(String name, int code, KeyMapping.Category category) {
		return KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.dhtclient." + name, InputConstants.Type.KEYSYM, code, category));
	}
}
