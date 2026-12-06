package com.entityattackindicator;

public enum IndicatorShape implements Labeled {
	DOT("Dot"),
	RING("Ring"),
	SQUARE("Square"),
	HOLLOW_SQUARE("Hollow Square"),
	CROSSHAIR("Crosshair"),
	CROSSHAIR_DOT("Crosshair + Dot"),
	CROSSHAIR_RING("Crosshair + Ring"),
	PLUS("Plus"),
	X_MARK("X Mark"),
	TRIANGLE("Triangle (pointing down)"),
	HOLLOW_TRIANGLE("Hollow Triangle"),
	DIAMOND("Diamond"),
	HOLLOW_DIAMOND("Hollow Diamond");

	private final String label;

	IndicatorShape(String label) {
		this.label = label;
	}

	@Override
	public String label() {
		return label;
	}
}
