package dev.nezzyghost.flatboxplus;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Draws each hitbox as a hollow upright rectangle that turns to face the camera. */
public final class BoxRenderer {
	private static int lastCount;

	private BoxRenderer() { }

	/** Number of boxes drawn in the last frame. */
	public static int lastCount() {
		return lastCount;
	}

	static void draw(Minecraft client) {
		lastCount = 0;
		Config config = Config.get();
		if (!config.enabled || client.level == null || client.player == null || client.options.hideGui) {
			return;
		}
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		Vec3 camera = client.gameRenderer.getMainCamera().position();
		double maxDistance = (double) config.range * config.range;

		for (Entity entity : client.level.entitiesForRendering()) {
			if (!Targeting.isBoxed(client, entity) || Targeting.isBoxHidden(entity)) {
				continue;
			}
			Vec3 position = entity.getPosition(partial);
			AABB box = entity.getBoundingBox().move(position.subtract(entity.position()));
			// Measured to the nearest edge of the hitbox. The target is already known to be in range.
			if (entity != Targeting.target() && box.distanceToSqr(camera) > maxDistance) {
				continue;
			}
			int color = 0xFF000000 | (entity == Targeting.target() ? config.targetColor : config.normalColor);
			drawFlat(box, camera, color, config.thickness);
			lastCount++;
		}
	}

	private static void drawFlat(AABB box, Vec3 camera, int color, float thickness) {
		double x = (box.minX + box.maxX) / 2;
		double z = (box.minZ + box.maxZ) / 2;
		double dx = x - camera.x;
		double dz = z - camera.z;
		double distance = Math.sqrt(dx * dx + dz * dz);
		if (distance < 0.01) {
			return;
		}
		double half = box.getXsize() / 2;
		Vec3 side = new Vec3(-dz / distance * half, 0, dx / distance * half);

		// Pull the rectangle toward the camera, shrinking it to match, so it looks the
		// same size but the entity's own model does not cover the lines.
		double pull = Math.min(box.getXsize() * 0.8, distance * 0.5);
		double scale = (distance - pull) / distance;

		Vec3 bottomLeft = toward(camera, new Vec3(x, box.minY, z).subtract(side), scale);
		Vec3 bottomRight = toward(camera, new Vec3(x, box.minY, z).add(side), scale);
		Vec3 topRight = toward(camera, new Vec3(x, box.maxY, z).add(side), scale);
		Vec3 topLeft = toward(camera, new Vec3(x, box.maxY, z).subtract(side), scale);

		Gizmos.line(bottomLeft, bottomRight, color, thickness);
		Gizmos.line(bottomRight, topRight, color, thickness);
		Gizmos.line(topRight, topLeft, color, thickness);
		Gizmos.line(topLeft, bottomLeft, color, thickness);
	}

	private static Vec3 toward(Vec3 camera, Vec3 point, double scale) {
		return camera.add(point.subtract(camera).scale(scale));
	}
}
