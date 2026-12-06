package com.entityattackindicator;

import net.minecraft.client.gui.DrawContext;

/**
 * Draws indicator shapes with plain GUI fills (no custom render pipeline, so it is not tied to
 * 1.21.11's world-render internals). Each shape is rasterised into row runs, so every pixel is
 * blended exactly once and opacity looks even.
 */
public final class ShapeRenderer {
	private ShapeRenderer() {
	}

	/**
	 * @param s half-size in GUI pixels
	 * @param t line thickness in GUI pixels
	 * @param argb colour including alpha
	 */
	public static void draw(DrawContext g, IndicatorShape shape, int cx, int cy, int s, int t, int argb) {
		int half = s + t + 2;
		for (int y = -half; y <= half; y++) {
			int runStart = Integer.MIN_VALUE;
			for (int x = -half; x <= half + 1; x++) {
				boolean on = x <= half && inside(shape, x, y, s, t);
				if (on && runStart == Integer.MIN_VALUE) {
					runStart = x;
				} else if (!on && runStart != Integer.MIN_VALUE) {
					g.fill(cx + runStart, cy + y, cx + x, cy + y + 1, argb);
					runStart = Integer.MIN_VALUE;
				}
			}
		}
	}

	private static boolean inBar(int v, int t) {
		return v >= -(t / 2) && v < t - t / 2;
	}

	private static boolean inside(IndicatorShape shape, int x, int y, int s, int t) {
		int ax = Math.abs(x);
		int ay = Math.abs(y);
		double d = Math.sqrt((double) x * x + (double) y * y);
		int gap = Math.max(2, s / 3);

		return switch (shape) {
			case DOT -> d <= s;
			case RING -> d <= s && d > s - t;
			case SQUARE -> ax <= s && ay <= s;
			case HOLLOW_SQUARE -> ax <= s && ay <= s && !(ax <= s - t && ay <= s - t);
			case CROSSHAIR -> crosshair(x, y, ax, ay, s, t, gap);
			case CROSSHAIR_DOT -> crosshair(x, y, ax, ay, s, t, gap) || d <= Math.max(1, t);
			case CROSSHAIR_RING -> {
				double ringR = s * 0.7;
				int ringGap = Math.max(2, s / 4);
				boolean ring = d <= ringR && d > ringR - t;
				boolean bars = (inBar(y, t) && ax >= ringGap && ax <= s) || (inBar(x, t) && ay >= ringGap && ay <= s);
				yield ring || bars;
			}
			case PLUS -> (inBar(y, t) && ax <= s) || (inBar(x, t) && ay <= s);
			case X_MARK -> ax <= s && ay <= s && Math.abs(ax - ay) < t / 1.4 + 0.5;
			case TRIANGLE -> triangle(x, y, ax, s);
			case HOLLOW_TRIANGLE -> triangle(x, y, ax, s)
				&& (y < -s + t || ax > (s - y) / 2.0 - t * 1.1);
			case DIAMOND -> ax + ay <= s;
			case HOLLOW_DIAMOND -> ax + ay <= s && ax + ay > s - t * 1.4;
		};
	}

	private static boolean crosshair(int x, int y, int ax, int ay, int s, int t, int gap) {
		return (inBar(y, t) && ax >= gap && ax <= s) || (inBar(x, t) && ay >= gap && ay <= s);
	}

	/** Triangle with a flat top and the tip pointing down (at the opponent). */
	private static boolean triangle(int x, int y, int ax, int s) {
		return y >= -s && y <= s && ax <= (s - y) / 2.0;
	}
}
