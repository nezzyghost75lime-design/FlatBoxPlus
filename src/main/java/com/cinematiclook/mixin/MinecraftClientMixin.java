package com.cinematiclook.mixin;

import com.cinematiclook.CinematicConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
	/** Gives other players (and optionally mobs) the soft glowing edge, but only while you can actually see them. */
	@Inject(method = "hasOutline", at = @At("RETURN"), cancellable = true)
	private void cinematiclook$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ()) {
			return;
		}
		CinematicConfig cfg = CinematicConfig.get();
		if (!cfg.enabled || !cfg.outline) {
			return;
		}
		ClientPlayerEntity me = ((MinecraftClient) (Object) this).player;
		if (me == null || entity == me || !(entity instanceof LivingEntity)) {
			return;
		}
		boolean wanted = entity instanceof PlayerEntity || (cfg.outlineMobs && entity.isAlive());
		if (!wanted || entity.isInvisible()) {
			return;
		}
		if (me.squaredDistanceTo(entity) > cfg.outlineRange * cfg.outlineRange) {
			return;
		}
		// No see-through-walls: it only glows when you have a clear line of sight.
		if (me.canSee(entity)) {
			cir.setReturnValue(true);
		}
	}
}
