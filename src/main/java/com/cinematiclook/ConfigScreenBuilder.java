package com.cinematiclook;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.function.Consumer;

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

		ConfigCategory glow = builder.getOrCreateCategory(Text.literal("Glow"));
		slider(glow, eb, "Bloom (glow on bright things)", c.bloom, d.bloom, 0, 100, v -> c.bloom = v);
		slider(glow, eb, "Bloom threshold", c.bloomThreshold, d.bloomThreshold, 0, 100, v -> c.bloomThreshold = v);
		slider(glow, eb, "Bloom size", c.bloomRadius, d.bloomRadius, 1, 30, v -> c.bloomRadius = v);
		slider(glow, eb, "Fire and lava glow", c.fireGlow, d.fireGlow, 0, 100, v -> c.fireGlow = v);

		ConfigCategory color = builder.getOrCreateCategory(Text.literal("Colour"));
		color.addEntry(eb.startEnumSelector(Text.literal("Colour theory shading"), ColorTheme.class, c.theme)
			.setDefaultValue(d.theme)
			.setEnumNameProvider(e -> Text.literal(((ColorTheme) e).label))
			.setTooltip(Text.literal("Tints the dark parts of the world with one colour and the bright parts with another."))
			.setSaveConsumer(v -> c.theme = v).build());
		slider(color, eb, "Shading strength", c.themeStrength, d.themeStrength, 0, 100, v -> c.themeStrength = v);
		color.addEntry(eb.startColorField(Text.literal("Custom: shadow colour"), c.themeShadow)
			.setDefaultValue(d.themeShadow).setSaveConsumer(v -> c.themeShadow = v & 0xFFFFFF).build());
		color.addEntry(eb.startColorField(Text.literal("Custom: highlight colour"), c.themeHighlight)
			.setDefaultValue(d.themeHighlight).setSaveConsumer(v -> c.themeHighlight = v & 0xFFFFFF).build());
		slider(color, eb, "Saturation (%)", c.saturation, d.saturation, 0, 200, v -> c.saturation = v);
		slider(color, eb, "Contrast (%)", c.contrast, d.contrast, 50, 150, v -> c.contrast = v);

		ConfigCategory rimCat = builder.getOrCreateCategory(Text.literal("Rim light"));
		rimCat.addEntry(eb.startBooleanToggle(Text.literal("Rim light"), c.rim)
			.setDefaultValue(d.rim)
			.setTooltip(Text.literal("A thin bright white shine along the edges of things near you, like the cinematic shots."))
			.setSaveConsumer(v -> c.rim = v).build());
		slider(rimCat, eb, "Shine strength", c.rimStrength, d.rimStrength, 0, 100, v -> c.rimStrength = v);
		slider(rimCat, eb, "Range (blocks)", c.rimRange, d.rimRange, 2, 64, v -> c.rimRange = v);
		slider(rimCat, eb, "Thickness", c.rimThickness, d.rimThickness, 1, 6, v -> c.rimThickness = v);

		ConfigCategory blur = builder.getOrCreateCategory(Text.literal("Motion blur"));
		blur.addEntry(eb.startBooleanToggle(Text.literal("Blur the background while moving"), c.motionBlur)
			.setDefaultValue(d.motionBlur)
			.setTooltip(Text.literal("Far away things get soft while you walk or run. Close things, and players near you, stay sharp."))
			.setSaveConsumer(v -> c.motionBlur = v).build());
		slider(blur, eb, "Blur strength", c.blurStrength, d.blurStrength, 0, 100, v -> c.blurStrength = v);
		slider(blur, eb, "Stays sharp up to (blocks)", c.blurStartDistance, d.blurStartDistance, 1, 40, v -> c.blurStartDistance = v);

		ConfigCategory spider = builder.getOrCreateCategory(Text.literal("Spider-Verse"));
		spider.addEntry(eb.startBooleanToggle(Text.literal("Red and blue split"), c.spiderVerse)
			.setDefaultValue(d.spiderVerse)
			.setTooltip(Text.literal("The glitchy red and blue double image from the Spider-Verse movies."))
			.setSaveConsumer(v -> c.spiderVerse = v).build());
		slider(spider, eb, "Split strength", c.spiderStrength, d.spiderStrength, 0, 100, v -> c.spiderStrength = v);

		ConfigCategory edge = builder.getOrCreateCategory(Text.literal("Player glow"));
		edge.addEntry(eb.startBooleanToggle(Text.literal("Glowing edge around players"), c.outline)
			.setDefaultValue(d.outline)
			.setTooltip(Text.literal("A soft edge around the whole player. Only while you can see them, never through walls."))
			.setSaveConsumer(v -> c.outline = v).build());
		edge.addEntry(eb.startColorField(Text.literal("Edge colour"), c.outlineColor)
			.setDefaultValue(d.outlineColor).setSaveConsumer(v -> c.outlineColor = v & 0xFFFFFF).build());
		slider(edge, eb, "Edge range (blocks)", c.outlineRange, d.outlineRange, 8, 128, v -> c.outlineRange = v);
		edge.addEntry(eb.startBooleanToggle(Text.literal("Also glow mobs"), c.outlineMobs)
			.setDefaultValue(d.outlineMobs).setSaveConsumer(v -> c.outlineMobs = v).build());

		return builder.build();
	}

	private static void slider(ConfigCategory cat, ConfigEntryBuilder eb, String name, int value, int def, int min, int max,
							   Consumer<Integer> save) {
		cat.addEntry(eb.startIntSlider(Text.literal(name), value, min, max)
			.setDefaultValue(def).setSaveConsumer(save).build());
	}
}
