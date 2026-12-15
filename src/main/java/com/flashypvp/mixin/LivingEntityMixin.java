package com.flashypvp.mixin;

import com.flashypvp.FlashyFx;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The client calls this whenever the server tells it an entity took damage. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "handleDamageEvent", at = @At("HEAD"))
	private void flashypvp$onDamage(DamageSource source, CallbackInfo ci) {
		FlashyFx.onDamage((LivingEntity) (Object) this, source);
	}
}
