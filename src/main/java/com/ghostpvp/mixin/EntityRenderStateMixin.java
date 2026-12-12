package com.ghostpvp.mixin;

import com.ghostpvp.GhostHolder;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements GhostHolder {
	@Unique
	private Vec3d ghostpvp$delta;

	@Override
	public Vec3d ghostpvp$getDelta() {
		return this.ghostpvp$delta;
	}

	@Override
	public void ghostpvp$setDelta(Vec3d delta) {
		this.ghostpvp$delta = delta;
	}
}
