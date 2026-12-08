package com.cinematiclook;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ConfigScreenBuilder {
	private ConfigScreenBuilder() {
	}

	public static Screen build(Screen parent) {
		CinematicConfig c = CinematicConfig.get();
		CinematicConfig d = new CinematicConfig();

		ConfigBuilder builder = ConfigBuilder.create()
			.setParentScreen(parent)
			.setTitle(Text.literal("Cinematic Look"))
			.setSavingRunnable(CinematicConfig::save);
		ConfigEntryBuilder eb = builder.entryBuilder();

		ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));
		general.addEntry(eb.startBooleanToggle(Text.literal("Enabled"), c.enabled)
			.setDefaultValue(d.enabled)
			.setTooltip(Text.literal("Turns every effect on or off. Default key: J."))
			.setSaveConsumer(v -> c.enabled = v).build());

		ConfigCategory fx = builder.getOrCreateCategory(Text.literal("Screen effects"));
		slider(fx, eb, "Bloom (glow)", c.bloom, d.bloom, 0, 100, v -> c.bloom = v);
		slider(fx, eb, "Bloom threshold", c.bloomThreshold, d.bloomThreshold, 0, 100, v -> c.bloomThreshold = v);
		slider(fx, eb, "Bloom size", c.bloomRadius, d.bloomRadius, 1, 30, v -> c.bloomRadius = v);
		slider(fx, eb, "Enchant glint glow", c.glintGlow, d.glintGlow, 0, 100, v -> c.glintGlow = v);
		slider(fx, eb, "Chromatic aberration", c.aberration, d.aberration, 0, 100, v -> c.aberration = v);
		slider(fx, eb, "Vignette", c.vignette, d.vignette, 0, 100, v -> c.vignette = v);
		slider(fx, eb, "Film grain", c.grain, d.grain, 0, 100, v -> c.grain = v);
		slider(fx, eb, "Saturation (%)", c.saturation, d.saturation, 0, 200, v -> c.saturation = v);
		slider(fx, eb, "Contrast (%)", c.contrast, d.contrast, 50, 150, v -> c.contrast = v);
		slider(fx, eb, "Warmth (cool to warm)", c.warmth, d.warmth, -50, 50, v -> c.warmth = v);

		ConfigCategory edge = builder.getOrCreateCategory(Text.literal("Glowing edge"));
		edge.addEntry(eb.startBooleanToggle(Text.literal("Glowing edge on players"), c.outline)
			.setDefaultValue(d.outline)
			.setTooltip(Text.literal("A soft bright edge around other players. Only while you can see them, never through walls."))
			.setSaveConsumer(v -> c.outline = v).build());
		edge.addEntry(eb.startColorField(Text.literal("Edge colour"), c.outlineColor)
			.setDefaultValue(d.outlineColor)
			.setSaveConsumer(v -> c.outlineColor = v & 0xFFFFFF).build());
		slider(edge, eb, "Edge range (blocks)", c.outlineRange, d.outlineRange, 8, 128, v -> c.outlineRange = v);
		edge.addEntry(eb.startBooleanToggle(Text.literal("Also glow mobs"), c.outlineMobs)
			.setDefaultValue(d.outlineMobs)
			.setSaveConsumer(v -> c.outlineMobs = v).build());

		return builder.build();
	}

	private static void slider(ConfigCategory cat, ConfigEntryBuilder eb, String name, int value, int def, int min, int max,
							   java.util.function.Consumer<Integer> save) {
		cat.addEntry(eb.startIntSlider(Text.literal(name), value, min, max)
			.setDefaultValue(def).setSaveConsumer(save).build());
	}
}
