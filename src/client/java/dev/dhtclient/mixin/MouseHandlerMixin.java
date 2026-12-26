package dev.dhtclient.mixin;

import dev.dhtclient.Clicks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Watches mouse clicks so we can show CPS. It never changes or adds clicks. */
@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
	@Inject(at = @At("HEAD"), method = "onButton")
	private void dhtclient$count(long window, MouseButtonInfo button, int action, CallbackInfo ci) {
		// action 1 = pressed; screen == null means no menu is open
		if (action != 1 || Minecraft.getInstance().screen != null) {
			return;
		}
		if (button.button() == 0) {
			Clicks.LEFT.add();
		} else if (button.button() == 1) {
			Clicks.RIGHT.add();
		}
	}
}
