package dev.nezzyghost.flatboxplus;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Works out which player or mob is under the crosshair, within the chosen range. */
public final class Targeting {
	private static Entity target;

	private Targeting() { }

	public static Entity target() {
		return target;
	}

	/** True if this entity should get a box at all (type toggles, visibility). */
	public static boolean isBoxed(Minecraft client, Entity entity) {
		Config config = Config.get();
		if (client.player == null || entity == client.getCameraEntity() || !entity.isAlive()
				|| entity.isSpectator() || entity.isInvisibleTo(client.player)) {
			return false;
		}
		if (entity instanceof Player) {
			return config.players;
		}
		return entity instanceof Mob && config.mobs;
	}

	static void update(Minecraft client) {
		target = null;
		Entity viewer = client.getCameraEntity();
		if (!Config.get().enabled || client.level == null || viewer == null) {
			return;
		}
		Vec3 start = viewer.getEyePosition(1.0F);
		Vec3 end = start.add(viewer.getViewVector(1.0F).scale(Config.get().range));
		// Walls block targeting.
		HitResult wall = client.level.clip(new ClipContext(start, end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, viewer));
		double best = wall.getType() == HitResult.Type.MISS ? start.distanceToSqr(end) : start.distanceToSqr(wall.getLocation());

		for (Entity entity : client.level.entitiesForRendering()) {
			if (!isBoxed(client, entity)) {
				continue;
			}
			if (entity.getBoundingBox().contains(start)) {
				target = entity;
				return;
			}
			Vec3 hit = entity.getBoundingBox().clip(start, end).orElse(null);
			if (hit != null && start.distanceToSqr(hit) < best) {
				best = start.distanceToSqr(hit);
				target = entity;
			}
		}
	}

	/** Target-only mode: while something is targeted, every other entity is hidden. */
	public static boolean isHidden(Entity entity) {
		Config config = Config.get();
		Minecraft client = Minecraft.getInstance();
		return config.enabled && config.targetOnly
				&& target != null && target.isAlive() && target.level() == client.level
				&& entity != target && entity != client.player && entity != client.getCameraEntity();
	}
}
