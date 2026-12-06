package com.entityattackindicator;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Geometry helpers: how close is an aim ray to a hitbox? */
public final class AimMath {
	private AimMath() {
	}

	/** True when the ray (origin + dir * length) passes through the box. */
	public static boolean rayHitsBox(Vec3d origin, Vec3d dir, double length, Box box) {
		if (box.contains(origin)) {
			return true;
		}
		return box.raycast(origin, origin.add(dir.multiply(length))).isPresent();
	}

	/**
	 * Smallest distance (in blocks) between any point of the ray segment and the box.
	 * Distance to a convex set along a line is convex in t, so a ternary search finds the minimum.
	 */
	public static double rayDistanceToBox(Vec3d origin, Vec3d dir, double length, Box box) {
		double lo = 0.0;
		double hi = length;
		for (int i = 0; i < 40; i++) {
			double m1 = lo + (hi - lo) / 3.0;
			double m2 = hi - (hi - lo) / 3.0;
			if (pointBoxDistance(origin.add(dir.multiply(m1)), box) < pointBoxDistance(origin.add(dir.multiply(m2)), box)) {
				hi = m2;
			} else {
				lo = m1;
			}
		}
		double t = (lo + hi) * 0.5;
		return pointBoxDistance(origin.add(dir.multiply(t)), box);
	}

	public static double pointBoxDistance(Vec3d p, Box b) {
		double dx = Math.max(Math.max(b.minX - p.x, 0.0), p.x - b.maxX);
		double dy = Math.max(Math.max(b.minY - p.y, 0.0), p.y - b.maxY);
		double dz = Math.max(Math.max(b.minZ - p.z, 0.0), p.z - b.maxZ);
		return Math.sqrt(dx * dx + dy * dy + dz * dz);
	}

	/**
	 * Red -> orange -> yellow by distance; green the instant the ray is on the hitbox.
	 * Returns 0xRRGGBB.
	 */
	public static int pickColor(EaiConfig c, boolean onHitbox, double distance) {
		if (onHitbox) {
			return c.greenColor & 0xFFFFFF;
		}
		if (!c.smoothFade) {
			if (distance <= c.yellowDistance) return c.yellowColor & 0xFFFFFF;
			if (distance <= c.orangeDistance) return c.orangeColor & 0xFFFFFF;
			return c.redColor & 0xFFFFFF;
		}
		if (distance <= c.yellowDistance) {
			return c.yellowColor & 0xFFFFFF;
		}
		if (distance <= c.orangeDistance) {
			double t = (distance - c.yellowDistance) / Math.max(1.0E-6, c.orangeDistance - c.yellowDistance);
			return lerpRgb(c.yellowColor, c.orangeColor, t);
		}
		if (distance <= c.redDistance) {
			double t = (distance - c.orangeDistance) / Math.max(1.0E-6, c.redDistance - c.orangeDistance);
			return lerpRgb(c.orangeColor, c.redColor, t);
		}
		return c.redColor & 0xFFFFFF;
	}

	private static int lerpRgb(int a, int b, double t) {
		t = Math.max(0.0, Math.min(1.0, t));
		int r = (int) Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
		int g = (int) Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
		int bl = (int) Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
		return (r << 16) | (g << 8) | bl;
	}
}
