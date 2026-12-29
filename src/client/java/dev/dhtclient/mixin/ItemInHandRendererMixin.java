package dev.dhtclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.dhtclient.Karambit;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** When the main hand holds a sword, draw the karambit instead. */
@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
	@Inject(at = @At("HEAD"), method = "renderArmWithItem", cancellable = true)
	private void dhtclient$karambit(AbstractClientPlayer player, float partialTick, float pitch,
			InteractionHand hand, float swing, ItemStack item, float equip, PoseStack pose,
			SubmitNodeCollector collector, int light, CallbackInfo ci) {
		if (Karambit.enabled && hand == InteractionHand.MAIN_HAND && item.is(ItemTags.SWORDS)) {
			Karambit.render(pose, collector, light, swing);
			ci.cancel();
		}
	}
}
