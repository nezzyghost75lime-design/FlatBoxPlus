package dev.nezzyghost.flatboxplus;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/** Draws each hitbox as a hollow upright rectangle that turns to face the camera. */
public final class BoxRenderer {
	/** Corner style: how much of each edge is drawn from every corner. */
	static final double CORNER_WIDTH = 0.28;
	static final double CORNER_HEIGHT = 0.18;
	static final float FADE_SECONDS = 0.25F;

	/** Fade progress (0 to 1) of boxes in target mode. */
	private static final Map<Entity, Float> FADES = new WeakHashMap<>();
	private static long lastFrame;
	private static int lastCount;

	private BoxRenderer() { }

	/** Number of boxes drawn in the last frame. */
	public static int lastCount() {
		return lastCount;
	}

	static void draw(Minecraft client) {
		long now = System.nanoTime();
		float step = Math.min((now - lastFrame) / 1.0e9F, 0.1F) / FADE_SECONDS;
		lastFrame = now;
		lastCount = 0;
		Config config = Config.get();
		boolean fading = config.targetOnly && config.fade;
		if (!fading || !config.enabled) {
			FADES.clear();
		}
		if (!config.enabled || client.level == null || client.player == null || client.options.hideGui) {
			return;
		}
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		Vec3 camera = client.gameRenderer.getMainCamera().position();
		double maxDistance = (double) config.range * config.range;

		for (Entity entity : client.level.entitiesForRendering()) {
			if (!Targeting.isBoxed(client, entity)) {
				continue;
			}
			boolean targeted = entity == Targeting.target();
			float visibility = 1.0F;
			if (fading) {
				float previous = FADES.getOrDefault(entity, 0.0F);
				visibility = targeted ? Math.min(1.0F, previous + step) : Math.max(0.0F, previous - step);
				if (visibility <= 0.0F) {
					FADES.remove(entity);
					continue;
				}
				FADES.put(entity, visibility);
			} else if (Targeting.isBoxHidden(entity)) {
				continue;
			}
			Vec3 position = entity.getPosition(partial);
			AABB box = entity.getBoundingBox().move(position.subtract(entity.position()));
			// Measured to the nearest edge of the hitbox. The target is already known to be in range.
			if (!targeted && !fading && box.distanceToSqr(camera) > maxDistance) {
				continue;
			}
			// A box that is fading out keeps the targeted colour.
			int color = targeted || fading ? config.targetColor : config.normalColor;
			drawFlat(box, camera, color, config, visibility);
			lastCount++;
		}
	}

	/**
	 * Left and right edges of the flat box, measured sideways from the hitbox centre. They follow the
	 * outline of the 3D hitbox as seen from the camera, so the box widens when viewed corner-on.
	 */
	public static double[] edges(AABB box, Vec3 camera) {
		double dx = (box.minX + box.maxX) / 2 - camera.x;
		double dz = (box.minZ + box.maxZ) / 2 - camera.z;
		double distance = Math.sqrt(dx * dx + dz * dz);
		double forwardX = dx / distance;
		double forwardZ = dz / distance;
		double left = 0;
		double right = 0;
		double limit = box.getXsize() + box.getZsize();
		for (int i = 0; i < 4; i++) {
			double x = ((i & 1) == 0 ? -0.5 : 0.5) * box.getXsize();
			double z = ((i & 2) == 0 ? -0.5 : 0.5) * box.getZsize();
			double depth = distance + x * forwardX + z * forwardZ;
			double sideways = -x * forwardZ + z * forwardX;
			// Perspective: nearer corners of the 3D box appear further out.
			double seen = depth > 0.05 ? Math.clamp(sideways * distance / depth, -limit, limit) : sideways;
			left = Math.min(left, seen);
			right = Math.max(right, seen);
		}
		return new double[] {left, right};
	}

	private static void drawFlat(AABB box, Vec3 camera, int rgb, Config config, float visibility) {
		double x = (box.minX + box.maxX) / 2;
		double z = (box.minZ + box.maxZ) / 2;
		double dx = x - camera.x;
		double dz = z - camera.z;
		double distance = Math.sqrt(dx * dx + dz * dz);
		if (distance < 0.01) {
			return;
		}
		Vec3 side = new Vec3(-dz / distance, 0, dx / distance);
		double[] edges = edges(box, camera);

		// Pull the rectangle toward the camera, shrinking it to match, so it looks the
		// same size but the entity's own model does not cover the lines.
		double pull = Math.min(box.getXsize() * 0.8, distance * 0.5);
		double scale = (distance - pull) / distance;

		Vec3 bottomLeft = toward(camera, new Vec3(x, box.minY, z).add(side.scale(edges[0])), scale);
		Vec3 bottomRight = toward(camera, new Vec3(x, box.minY, z).add(side.scale(edges[1])), scale);
		Vec3 topRight = toward(camera, new Vec3(x, box.maxY, z).add(side.scale(edges[1])), scale);
		Vec3 topLeft = toward(camera, new Vec3(x, box.maxY, z).add(side.scale(edges[0])), scale);

		if (config.fill) {
			Gizmos.rect(bottomLeft, bottomRight, topRight, topLeft,
					GizmoStyle.fill(Config.argb(rgb, config.fillOpacity * visibility)));
		}
		int color = Config.argb(rgb, config.lineOpacity * visibility);
		float thickness = config.thickness;
		if (config.corners) {
			corner(bottomLeft, bottomRight, topLeft, color, thickness);
			corner(bottomRight, bottomLeft, topRight, color, thickness);
			corner(topRight, topLeft, bottomRight, color, thickness);
			corner(topLeft, topRight, bottomLeft, color, thickness);
		} else {
			Gizmos.line(bottomLeft, bottomRight, color, thickness);
			Gizmos.line(bottomRight, topRight, color, thickness);
			Gizmos.line(topRight, topLeft, color, thickness);
			Gizmos.line(topLeft, bottomLeft, color, thickness);
		}
	}

	private static void corner(Vec3 at, Vec3 across, Vec3 along, int color, float thickness) {
		Gizmos.line(at, at.lerp(across, CORNER_WIDTH), color, thickness);
		Gizmos.line(at, at.lerp(along, CORNER_HEIGHT), color, thickness);
	}

	private static Vec3 toward(Vec3 camera, Vec3 point, double scale) {
		return camera.add(point.subtract(camera).scale(scale));
	}
}
