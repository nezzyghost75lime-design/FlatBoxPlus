package com.cinematiclook;

/** Colour theory shading: one colour for the dark parts of the picture and one for the bright parts. */
public enum ColorTheme {
	OFF("Off", 0x000000, 0x000000),
	WARM_COOL("Warm lights, cool shadows", 0x2A4A9A, 0xFFB060),
	ORANGE_TEAL("Orange and teal", 0x0F6E7A, 0xFF8A3D),
	MAGENTA_CYAN("Magenta and cyan", 0x00B7D4, 0xFF3CA8),
	PURPLE_GOLD("Purple and gold", 0x5B2BA8, 0xFFC93C),
	CUSTOM("Custom colours", 0x000000, 0x000000);

	public record Pair(int shadow, int highlight) {
	}

	public final String label;
	public final int shadow;
	public final int highlight;

	ColorTheme(String label, int shadow, int highlight) {
		this.label = label;
		this.shadow = shadow;
		this.highlight = highlight;
	}
}
