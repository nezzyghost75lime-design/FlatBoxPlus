package com.entityattackindicator;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ConfigScreenBuilder {
	private ConfigScreenBuilder() {
	}

	public static Screen build(Screen parent) {
		EaiConfig c = EaiConfig.get();

		// Preset choice is applied after all other fields are saved, so it wins over manual tweaks.
		IndicatorPreset[] chosenPreset = {c.preset};
		boolean[] applyPreset = {false};

		ConfigBuilder builder = ConfigBuilder.create()
			.setParentScreen(parent)
			.setTitle(Text.literal("Entity Attack Indicator"))
			.setSavingRunnable(() -> {
				c.preset = chosenPreset[0];
				if (applyPreset[0] && chosenPreset[0] != IndicatorPreset.CUSTOM) {
					chosenPreset[0].apply(c);
				}
				EaiConfig.save();
			});
		ConfigEntryBuilder eb = builder.entryBuilder();

		// ---------------- General ----------------
		ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));
		general.addEntry(eb.startBooleanToggle(Text.literal("Enabled"), c.enabled)
			.setDefaultValue(true).setSaveConsumer(v -> c.enabled = v).build());
		general.addEntry(eb.startBooleanToggle(Text.literal("Show on players"), c.targetPlayers)
			.setDefaultValue(true).setSaveConsumer(v -> c.targetPlayers = v).build());
		general.addEntry(eb.startBooleanToggle(Text.literal("Show on mobs"), c.targetMobs)
			.setDefaultValue(false).setSaveConsumer(v -> c.targetMobs = v).build());
		general.addEntry(eb.startBooleanToggle(Text.literal("Only when I can see them"), c.onlyWhenVisible)
			.setDefaultValue(true)
			.setTooltip(Text.literal("Hides the indicator for opponents behind walls."))
			.setSaveConsumer(v -> c.onlyWhenVisible = v).build());
		general.addEntry(eb.startDoubleField(Text.literal("Max distance (blocks)"), c.maxDistance)
			.setDefaultValue(48.0).setMin(4.0).setMax(256.0)
			.setSaveConsumer(v -> c.maxDistance = v).build());

		// ---------------- Shape & position ----------------
		ConfigCategory look = builder.getOrCreateCategory(Text.literal("Shape & Position"));
		look.addEntry(eb.startEnumSelector(Text.literal("Preset"), IndicatorPreset.class, c.preset)
			.setDefaultValue(IndicatorPreset.CUSTOM)
			.setEnumNameProvider(e -> Text.literal(((Labeled) e).label()))
			.setSaveConsumer(v -> chosenPreset[0] = v).build());
		look.addEntry(eb.startBooleanToggle(Text.literal("Apply preset on save"), false)
			.setDefaultValue(false)
			.setTooltip(Text.literal("Overwrites shape, position, size, thickness and distance scaling with the preset. Colours and opacity are kept."))
			.setSaveConsumer(v -> applyPreset[0] = v).build());
		look.addEntry(eb.startEnumSelector(Text.literal("Shape"), IndicatorShape.class, c.shape)
			.setDefaultValue(IndicatorShape.CROSSHAIR)
			.setEnumNameProvider(e -> Text.literal(((Labeled) e).label()))
			.setSaveConsumer(v -> c.shape = v).build());
		look.addEntry(eb.startEnumSelector(Text.literal("Attach to"), IndicatorAnchor.class, c.anchor)
			.setDefaultValue(IndicatorAnchor.ABOVE_HEAD)
			.setEnumNameProvider(e -> Text.literal(((Labeled) e).label()))
			.setSaveConsumer(v -> c.anchor = v).build());
		look.addEntry(eb.startDoubleField(Text.literal("Extra height offset (blocks)"), c.worldOffsetY)
			.setDefaultValue(0.0).setMin(-3.0).setMax(3.0)
			.setSaveConsumer(v -> c.worldOffsetY = v).build());
		look.addEntry(eb.startIntSlider(Text.literal("Screen offset X (px)"), c.pixelOffsetX, -100, 100)
			.setDefaultValue(0).setSaveConsumer(v -> c.pixelOffsetX = v).build());
		look.addEntry(eb.startIntSlider(Text.literal("Screen offset Y (px)"), c.pixelOffsetY, -100, 100)
			.setDefaultValue(0).setSaveConsumer(v -> c.pixelOffsetY = v).build());
		look.addEntry(eb.startIntSlider(Text.literal("Size"), c.size, 2, 64)
			.setDefaultValue(10).setSaveConsumer(v -> c.size = v).build());
		look.addEntry(eb.startIntSlider(Text.literal("Line thickness"), c.thickness, 1, 12)
			.setDefaultValue(2).setSaveConsumer(v -> c.thickness = v).build());
		look.addEntry(eb.startIntSlider(Text.literal("Opacity (%)"), c.opacity, 0, 100)
			.setDefaultValue(100).setSaveConsumer(v -> c.opacity = v).build());
		look.addEntry(eb.startBooleanToggle(Text.literal("Shrink with distance"), c.scaleWithDistance)
			.setDefaultValue(false)
			.setTooltip(Text.literal("Size is the on-screen size at the reference distance and scales with distance."))
			.setSaveConsumer(v -> c.scaleWithDistance = v).build());
		look.addEntry(eb.startDoubleField(Text.literal("Reference distance (blocks)"), c.referenceDistance)
			.setDefaultValue(8.0).setMin(1.0).setMax(64.0)
			.setSaveConsumer(v -> c.referenceDistance = v).build());

		// ---------------- Colours ----------------
		ConfigCategory colors = builder.getOrCreateCategory(Text.literal("Colors"));
		colors.addEntry(eb.startBooleanToggle(Text.literal("Smooth color fade"), c.smoothFade)
			.setDefaultValue(true)
			.setTooltip(Text.literal("Fades red -> orange -> yellow smoothly. Green always snaps on the instant their aim is on your hitbox."))
			.setSaveConsumer(v -> c.smoothFade = v).build());
		colors.addEntry(eb.startColorField(Text.literal("Red (not on your hitbox)"), c.redColor & 0xFFFFFF)
			.setDefaultValue(0xFF3030).setSaveConsumer(v -> c.redColor = v & 0xFFFFFF).build());
		colors.addEntry(eb.startColorField(Text.literal("Orange (getting closer)"), c.orangeColor & 0xFFFFFF)
			.setDefaultValue(0xFF9A1F).setSaveConsumer(v -> c.orangeColor = v & 0xFFFFFF).build());
		colors.addEntry(eb.startColorField(Text.literal("Yellow (pretty close)"), c.yellowColor & 0xFFFFFF)
			.setDefaultValue(0xFFE92E).setSaveConsumer(v -> c.yellowColor = v & 0xFFFFFF).build());
		colors.addEntry(eb.startColorField(Text.literal("Green (on your hitbox)"), c.greenColor & 0xFFFFFF)
			.setDefaultValue(0x32F050).setSaveConsumer(v -> c.greenColor = v & 0xFFFFFF).build());

		// ---------------- Aim detection ----------------
		ConfigCategory aim = builder.getOrCreateCategory(Text.literal("Aim Detection"));
		aim.addEntry(eb.startDoubleField(Text.literal("Yellow within (blocks)"), c.yellowDistance)
			.setDefaultValue(0.5).setMin(0.0).setMax(20.0)
			.setTooltip(Text.literal("How far (in blocks) their aim line may pass from your hitbox and still count as yellow."))
			.setSaveConsumer(v -> c.yellowDistance = v).build());
		aim.addEntry(eb.startDoubleField(Text.literal("Orange within (blocks)"), c.orangeDistance)
			.setDefaultValue(1.5).setMin(0.0).setMax(20.0)
			.setSaveConsumer(v -> c.orangeDistance = v).build());
		aim.addEntry(eb.startDoubleField(Text.literal("Fully red at (blocks, fade only)"), c.redDistance)
			.setDefaultValue(3.5).setMin(0.0).setMax(40.0)
			.setSaveConsumer(v -> c.redDistance = v).build());
		aim.addEntry(eb.startDoubleField(Text.literal("Hitbox margin (blocks)"), c.hitboxMargin)
			.setDefaultValue(0.0).setMin(0.0).setMax(1.0)
			.setTooltip(Text.literal("Grows your hitbox for the green check, e.g. to warn slightly early."))
			.setSaveConsumer(v -> c.hitboxMargin = v).build());

		return builder.build();
	}
}
