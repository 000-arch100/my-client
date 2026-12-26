package dev.dhtclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** The mod starts here. */
public class DhtClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Draw our HUD every frame, on top of the normal one.
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("dhtclient", "hud"), Hud::render);

		// Attach the 3D wings to the player model.
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatar) {
				helper.register(new WingsLayer(avatar));
			}
		});

		KeyMapping.Category category =
				KeyMapping.Category.register(Identifier.fromNamespaceAndPath("dhtclient", "main"));
		KeyMapping wings = key("wings", GLFW.GLFW_KEY_U, category);
		KeyMapping aura = key("aura", GLFW.GLFW_KEY_O, category);
		KeyMapping snow = key("snow", GLFW.GLFW_KEY_J, category);
		KeyMapping steps = key("steps", GLFW.GLFW_KEY_H, category);

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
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
