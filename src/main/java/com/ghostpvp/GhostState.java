package com.ghostpvp;

import net.minecraft.client.render.entity.state.EntityRenderState;

/** Tells the renderer which copy of a player it is drawing right now. */
public final class GhostState {
	/** The render state being drawn as a faint ghost, or null while drawing the real one. */
	public static EntityRenderState current = null;
	/** Opacity of the copy being drawn, 0 to 255. */
	public static int alpha = 90;
	/** True while we are drawing our own extra copies, so we do not recurse. */
	public static boolean busy = false;
	/** Counters for the tests. */
	public static volatile int ghostsDrawn = 0;

	private GhostState() {
	}
}
