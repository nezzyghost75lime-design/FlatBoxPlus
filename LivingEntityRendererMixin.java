package com.ghostpvp.mixin;

import com.ghostpvp.GhostState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
	/** The ghost is always drawn see-through. */
	@Inject(method = "getRenderLayer", at = @At("HEAD"), cancellable = true)
	private void ghostpvp$layer(LivingEntityRenderState state, boolean showBody, boolean translucent, boolean showOutline,
								CallbackInfoReturnable<RenderLayer> cir) {
		if (GhostState.current == state) {
			LivingEntityRenderer<?, LivingEntityRenderState, ?> self = (LivingEntityRenderer<?, LivingEntityRenderState, ?>) (Object) this;
			cir.setReturnValue(RenderLayers.itemEntityTranslucentCull(self.getTexture(state)));
		}
	}

	/** Sets how see-through the ghost is. */
	@Inject(method = "getMixColor", at = @At("RETURN"), cancellable = true)
	private void ghostpvp$color(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
		if (GhostState.current == state) {
			cir.setReturnValue((GhostState.alpha << 24) | 0xFFFFFF);
		}
	}

	/** The ghost is just the body, with no armour or held items, to keep it cheap and clean. */
	@Inject(method = "shouldRenderFeatures", at = @At("HEAD"), cancellable = true)
	private void ghostpvp$features(LivingEntityRenderState state, CallbackInfoReturnable<Boolean> cir) {
		if (GhostState.current == state) {
			cir.setReturnValue(false);
		}
	}
}
