package com.cinematiclook.mixin;

import com.cinematiclook.CinematicConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
	/** The outline colour. Team colours still win; we only replace the default white. */
	@Inject(method = "getTeamColorValue", at = @At("RETURN"), cancellable = true)
	private void cinematiclook$color(CallbackInfoReturnable<Integer> cir) {
		CinematicConfig cfg = CinematicConfig.get();
		if (cfg.enabled && cfg.outline && cir.getReturnValueI() == 0xFFFFFF && (Object) this instanceof LivingEntity) {
			cir.setReturnValue(cfg.outlineColor & 0xFFFFFF);
		}
	}
}
