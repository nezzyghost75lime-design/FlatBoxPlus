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
		ConfigCategory cat = builder.getOrCreateCategory(Text.literal("Server Ghost"));

		cat.addEntry(eb.startBooleanToggle(Text.literal("Enabled"), c.enabled)
			.setDefaultValue(d.enabled)
			.setTooltip(Text.literal("The solid player is drawn where the server says they are. The faint ghost is where your game normally shows them. Default key: G."))
			.setSaveConsumer(v -> c.enabled = v).build());
		cat.addEntry(eb.startIntSlider(Text.literal("Ghost opacity"), c.ghostOpacity, 0, 100)
			.setDefaultValue(d.ghostOpacity)
			.setTooltip(Text.literal("Low = a faint ghost. High = it looks like two players."))
			.setSaveConsumer(v -> c.ghostOpacity = v).build());
		cat.addEntry(eb.startBooleanToggle(Text.literal("Blur trail"), c.smear)
			.setDefaultValue(d.smear)
			.setTooltip(Text.literal("A soft trail between the ghost and the real player."))
			.setSaveConsumer(v -> c.smear = v).build());
		cat.addEntry(eb.startIntSlider(Text.literal("Blur trail strength"), c.smearStrength, 0, 100)
			.setDefaultValue(d.smearStrength).setSaveConsumer(v -> c.smearStrength = v).build());
		cat.addEntry(eb.startBooleanToggle(Text.literal("Also do it for mobs"), c.includeMobs)
			.setDefaultValue(d.includeMobs).setSaveConsumer(v -> c.includeMobs = v).build());
		return builder.build();
	}
}
