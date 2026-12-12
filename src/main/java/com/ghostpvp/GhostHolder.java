package com.ghostpvp;

import net.minecraft.util.math.Vec3d;

/** Lets a render state remember how far the server position is from the drawn position. */
public interface GhostHolder {
	Vec3d ghostpvp$getDelta();

	void ghostpvp$setDelta(Vec3d delta);
}
