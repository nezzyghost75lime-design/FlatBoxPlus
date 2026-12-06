package com.entityattackindicator;

/** Where on the opponent the indicator is attached. */
public enum IndicatorAnchor implements Labeled {
	EYES("Eyes"),
	ABOVE_HEAD("Above Head"),
	TORSO("Torso"),
	FEET("Feet");

	private final String label;

	IndicatorAnchor(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}

	/** Height above the entity's feet, in blocks. */
	public double heightOn(double entityHeight, double eyeHeight) {
		return switch (this) {
			case EYES -> eyeHeight;
			case ABOVE_HEAD -> entityHeight + 0.35;
			case TORSO -> entityHeight * 0.6;
			case FEET -> 0.1;
		};
	}
}
