package dev.dhtclient.mixin;

import dev.dhtclient.AspectRatio;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Stretches the 3D world to another screen shape. The HUD and menus stay normal. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(at = @At("RETURN"), method = "getProjectionMatrix")
	private void dhtclient$aspect(float fov, CallbackInfoReturnable<Matrix4f> cir) {
		float wanted = AspectRatio.RATIOS[AspectRatio.selected];
		if (wanted == 0) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		float real = (float) mc.getWindow().getWidth() / mc.getWindow().getHeight();
		Matrix4f matrix = cir.getReturnValue();
		// m00 is the horizontal zoom of the picture.
		matrix.m00(matrix.m00() * real / wanted);
	}
}
