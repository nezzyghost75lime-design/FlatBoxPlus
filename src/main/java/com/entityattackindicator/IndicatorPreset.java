package com.entityattackindicator;

/**
 * Ready-made looks. Picking one in the config screen and ticking "Apply preset on save"
 * overwrites shape, anchor, size, thickness and distance scaling (colours and opacity are kept).
 */
public enum IndicatorPreset implements Labeled {
	CUSTOM("Custom (don't change anything)"),
	CLASSIC_DOT("Classic Dot - above head"),
	SNIPER_CROSSHAIR("Crosshair - on eyes"),
	HOLLOW_SQUARE_TORSO("Hollow Square - torso"),
	NEON_RING("Neon Ring - above head"),
	WARNING_TRIANGLE("Warning Triangle - above head"),
	DIAMOND_MARKER("Diamond - above head"),
	MINIMAL_DOT("Minimal Dot - on eyes"),
	BIG_X("Big X - torso");

	private final String label;

	IndicatorPreset(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}

	public void apply(EaiConfig c) {
		switch (this) {
			case CUSTOM -> { }
			case CLASSIC_DOT -> set(c, IndicatorShape.DOT, IndicatorAnchor.ABOVE_HEAD, 6, 2, false);
			case SNIPER_CROSSHAIR -> set(c, IndicatorShape.CROSSHAIR, IndicatorAnchor.EYES, 9, 2, true);
			case HOLLOW_SQUARE_TORSO -> set(c, IndicatorShape.HOLLOW_SQUARE, IndicatorAnchor.TORSO, 10, 2, true);
			case NEON_RING -> set(c, IndicatorShape.RING, IndicatorAnchor.ABOVE_HEAD, 9, 2, false);
			case WARNING_TRIANGLE -> set(c, IndicatorShape.TRIANGLE, IndicatorAnchor.ABOVE_HEAD, 8, 2, false);
			case DIAMOND_MARKER -> set(c, IndicatorShape.DIAMOND, IndicatorAnchor.ABOVE_HEAD, 7, 2, false);
			case MINIMAL_DOT -> set(c, IndicatorShape.DOT, IndicatorAnchor.EYES, 3, 1, true);
			case BIG_X -> set(c, IndicatorShape.X_MARK, IndicatorAnchor.TORSO, 12, 3, true);
		}
	}

	private static void set(EaiConfig c, IndicatorShape shape, IndicatorAnchor anchor,
							int size, int thickness, boolean scaleWithDistance) {
		c.shape = shape;
		c.anchor = anchor;
		c.size = size;
		c.thickness = thickness;
		c.scaleWithDistance = scaleWithDistance;
		c.worldOffsetY = 0.0;
		c.pixelOffsetX = 0;
		c.pixelOffsetY = 0;
	}
}
