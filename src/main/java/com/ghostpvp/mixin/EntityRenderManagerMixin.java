package com.ghostpvp.mixin;

import com.ghostpvp.GhostConfig;
import com.ghostpvp.GhostHolder;
import com.ghostpvp.GhostState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PositionInterpolator;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(EntityRenderManager.class)
public class EntityRenderManagerMixin {
	private static final double MIN_GAP = 0.04;
	private static final double MAX_GAP = 8.0;

	/** Works out how far the real (server) position is from where the game is drawing the entity. */
	@Inject(method = "getAndUpdateRenderState", at = @At("RETURN"))
	private void ghostpvp$mark(Entity entity, float tickProgress, CallbackInfoReturnable<EntityRenderState> cir) {
		EntityRenderState state = cir.getReturnValue();
		if (state == null) {
			return;
		}
		GhostHolder holder = (GhostHolder) state;
		holder.ghostpvp$setDelta(null);
		GhostConfig c = GhostConfig.get();
		if (!c.enabled || entity == MinecraftClient.getInstance().player) {
			return;
		}
		boolean ok = entity instanceof AbstractClientPlayerEntity
			|| (c.includeMobs && entity instanceof LivingEntity && !(entity instanceof ArmorStandEntity));
		if (!ok) {
			return;
		}
		PositionInterpolator interpolator = entity.getInterpolator();
		if (interpolator == null || !interpolator.isInterpolating()) {
			return;
		}
		Vec3d delta = interpolator.getLerpedPos().subtract(state.x, state.y, state.z);
		double len = delta.length();
		if (len >= MIN_GAP && len <= MAX_GAP) {
			holder.ghostpvp$setDelta(delta);
		}
	}

	/**
	 * Draws the solid player at the server position, then a faint ghost (and a soft trail)
	 * at the position the game would normally show.
	 */
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void ghostpvp$render(EntityRenderState state, CameraRenderState cameraState, double ox, double oy, double oz,
								 MatrixStack matrices, OrderedRenderCommandQueue queue, CallbackInfo ci) {
		if (GhostState.busy) {
			return;
		}
		Vec3d d = ((GhostHolder) state).ghostpvp$getDelta();
		if (d == null) {
			return;
		}
		GhostConfig c = GhostConfig.get();
		ci.cancel();
		EntityRenderManager self = (EntityRenderManager) (Object) this;
		GhostState.busy = true;
		try {
			// The real player, at the server position.
			self.render(state, cameraState, ox + d.x, oy + d.y, oz + d.z, matrices, queue);

			// Faint copies: no name tag, shadow or fire, so nothing is doubled.
			var displayName = state.displayName;
			boolean onFire = state.onFire;
			List<EntityRenderState.ShadowPiece> shadows = new ArrayList<>(state.shadowPieces);
			state.displayName = null;
			state.onFire = false;
			state.shadowPieces.clear();
			GhostState.current = state;
			try {
				double ghostAlpha = c.ghostOpacity / 100.0;
				if (c.smear) {
					int steps = 3;
					double strength = c.smearStrength / 100.0;
					for (int i = steps; i >= 1; i--) {
						double t = i / (steps + 1.0);
						GhostState.alpha = alpha(ghostAlpha * strength * (1.0 - t) * 0.9);
						self.render(state, cameraState, ox + d.x * t, oy + d.y * t, oz + d.z * t, matrices, queue);
					}
				}
				GhostState.alpha = alpha(ghostAlpha);
				self.render(state, cameraState, ox, oy, oz, matrices, queue);
				GhostState.ghostsDrawn++;
			} finally {
				GhostState.current = null;
				state.displayName = displayName;
				state.onFire = onFire;
				state.shadowPieces.addAll(shadows);
			}
		} finally {
			GhostState.busy = false;
		}
	}

	private static int alpha(double v) {
		return Math.max(4, Math.min(255, (int) Math.round(v * 255.0)));
	}
}
