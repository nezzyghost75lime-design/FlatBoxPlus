package com.ghostpvp;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ConfigScreenBuilder {
	private ConfigScreenBuilder() {
	}

	public static Screen build(Screen parent) {
		GhostConfig c = GhostConfig.get();
		GhostConfig d = new GhostConfig();

		ConfigBuilder builder = ConfigBuilder.create()
			.setParentScreen(parent)
			.setTitle(Text.literal("Server Ghost"))
			.setSavingRunnable(GhostConfig::save);
		ConfigEntryBuilder eb = builder.entryBuilder();
		ConfigCategory cat = builder.getOrCreateCategory(Text.literal("Rim light"));

		cat.addEntry(eb.startBooleanToggle(Text.literal("Enabled"), c.enabled)
			.setDefaultValue(d.enabled)
			.setTooltip(Text.literal("Turns the rim light on or off. Default key: J."))
			.setSaveConsumer(v -> c.enabled = v).build());
		cat.addEntry(eb.startIntSlider(Text.literal("Shine strength"), c.strength, 0, 100)
			.setDefaultValue(d.strength).setSaveConsumer(v -> c.strength = v).build());
		cat.addEntry(eb.startIntSlider(Text.literal("Range (blocks)"), c.range, 2, 64)
			.setDefaultValue(d.range).setSaveConsumer(v -> c.range = v).build());
		cat.addEntry(eb.startIntSlider(Text.literal("Thickness"), c.thickness, 1, 6)
			.setDefaultValue(d.thickness).setSaveConsumer(v -> c.thickness = v).build());
		return builder.build();
	}
}
