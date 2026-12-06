package com.entityattackindicator;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * For every nearby opponent: take the line they are aiming along, measure how close it passes to
 * YOUR hitbox, pick a colour, and draw a shape at the chosen spot on them (projected to screen).
 */
public final class IndicatorHud implements HudElement {

	/** Number of indicators drawn in the last frame, and the colour of the last one (used by the tests). */
	public static volatile int lastCount;
	public static volatile int lastColor = -1;
	public static volatile String lastDebug = "";

	@Override
	public void render(DrawContext context, RenderTickCounter tickCounter) {
		lastCount = 0;
		lastColor = -1;
		EaiConfig cfg = EaiConfig.get();
		MinecraftClient mc = MinecraftClient.getInstance();
		if (!cfg.enabled || mc.player == null || mc.world == null || mc.options.hudHidden) {
			return;
		}
		// The projection below assumes the camera sits at your eyes.
		if (!mc.options.getPerspective().isFirstPerson()) {
			return;
		}

		PlayerEntity me = mc.player;
		float td = tickCounter.getTickProgress(false);

		// My (interpolated) hitbox, optionally grown by the margin setting.
		Box myBox = me.getDimensions(me.getPose()).getBoxAt(me.getLerpedPos(td)).expand(cfg.hitboxMargin);

		// Camera basis (first person: yaw/pitch of the player).
		Vec3d camPos = me.getCameraPosVec(td);
		float yaw = me.getYaw(td);
		float pitch = me.getPitch(td);
		Vec3d forward = me.getRotationVector(pitch, yaw);
		double yawRad = Math.toRadians(yaw);
		Vec3d right = new Vec3d(-Math.cos(yawRad), 0.0, -Math.sin(yawRad));
		Vec3d up = right.crossProduct(forward);

		int sw = context.getScaledWindowWidth();
		int sh = context.getScaledWindowHeight();
		double aspect = (double) mc.getWindow().getFramebufferWidth() / Math.max(1, mc.getWindow().getFramebufferHeight());
		double tanHalfFov = Math.tan(Math.toRadians(mc.options.getFov().getValue() / 2.0));

		int alpha = (int) Math.round(cfg.opacity / 100.0 * 255.0);
		if (alpha <= 0) {
			return;
		}

		for (Entity e : mc.world.getEntities()) {
			if (!(e instanceof LivingEntity target) || e == me || !target.isAlive() || target.isSpectator()) {
				continue;
			}
			if (target instanceof PlayerEntity ? !cfg.targetPlayers : !cfg.targetMobs) {
				continue;
			}
			if (me.distanceTo(target) > cfg.maxDistance) {
				continue;
			}
			if (cfg.onlyWhenVisible && !me.canSee(target)) {
				continue;
			}

			// --- Their aim line ---
			Vec3d feet = target.getLerpedPos(td);
			Vec3d eye = feet.add(0.0, target.getEyeHeight(target.getPose()), 0.0);
			float headYaw = MathHelper.lerpAngleDegrees(td, target.lastHeadYaw, target.getHeadYaw());
			Vec3d aim = target.getRotationVector(target.getLerpedPitch(td), headYaw);
			double length = eye.distanceTo(myBox.getCenter()) + 1.0;

			boolean onHitbox = AimMath.rayHitsBox(eye, aim, length, myBox);
			double distance = onHitbox ? 0.0 : AimMath.rayDistanceToBox(eye, aim, length, myBox);
			int rgb = AimMath.pickColor(cfg, onHitbox, distance);
			lastDebug = "eye=" + eye + " aim=" + aim + " headYaw=" + headYaw + " last=" + target.lastHeadYaw + " now=" + target.getHeadYaw() + " yaw=" + target.getYaw() + " pitch=" + target.getPitch() + " box=" + myBox + " hit=" + onHitbox + " dist=" + distance;
			int argb = (alpha << 24) | rgb;

			// --- Where to draw it ---
			double h = cfg.anchor.heightOn(target.getHeight(), target.getEyeHeight(target.getPose())) + cfg.worldOffsetY;
			Vec3d world = feet.add(0.0, h, 0.0);
			Vec3d rel = world.subtract(camPos);
			double zc = rel.dotProduct(forward);
			if (zc < 0.05) {
				continue; // behind the camera
			}
			double xc = rel.dotProduct(right);
			double yc = rel.dotProduct(up);
			double ndcX = xc / (zc * tanHalfFov * aspect);
			double ndcY = yc / (zc * tanHalfFov);
			int px = (int) Math.round((ndcX * 0.5 + 0.5) * sw) + cfg.pixelOffsetX;
			int py = (int) Math.round((0.5 - ndcY * 0.5) * sh) + cfg.pixelOffsetY;

			int s = cfg.size;
			if (cfg.scaleWithDistance) {
				double scale = MathHelper.clamp(cfg.referenceDistance / zc, 0.4, 3.0);
				s = Math.max(2, (int) Math.round(cfg.size * scale));
			}
			if (px < -s * 2 || px > sw + s * 2 || py < -s * 2 || py > sh + s * 2) {
				continue;
			}

			ShapeRenderer.draw(context, cfg.shape, px, py, s, cfg.thickness, argb);
			lastCount++;
			lastColor = rgb;
		}
	}
}
