package dev.dhtclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

/** The mod starts here. */
public class DhtClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Draw our HUD every frame, on top of the normal one.
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("dhtclient", "hud"), Hud::render);
	}
}
