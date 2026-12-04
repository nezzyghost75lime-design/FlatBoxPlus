package dev.nezzyghost.flatboxplus;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Settings, saved to config/flatboxplus.json. */
public final class Config {
	public boolean enabled = true;
	public boolean players = true;
	public boolean mobs = true;
	public boolean targetOnly = false;
	public int normalColor = 0xFF0000;
	public int targetColor = 0x00FF00;
	public int thickness = 3;
	public int range = 32;
	public int lineOpacity = 100;
	public boolean fill = false;
	public int fillOpacity = 25;
	public boolean corners = false;
	public boolean fade = false;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Config instance;

	public static Config get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("flatboxplus.json");
	}

	private static Config load() {
		try {
			if (Files.exists(path())) {
				Config loaded = GSON.fromJson(Files.readString(path()), Config.class);
				if (loaded != null) {
					loaded.thickness = Math.clamp(loaded.thickness, 1, 10);
					loaded.range = Math.clamp(loaded.range, 3, 64);
					loaded.lineOpacity = Math.clamp(loaded.lineOpacity, 10, 100);
					loaded.fillOpacity = Math.clamp(loaded.fillOpacity, 5, 80);
					return loaded;
				}
			}
		} catch (IOException | RuntimeException e) {
			FlatBoxPlus.LOGGER.warn("Could not read config, using defaults", e);
		}
		return new Config();
	}

	/** An editable copy, so the menu can be cancelled. */
	public Config copy() {
		return GSON.fromJson(GSON.toJson(this), Config.class);
	}

	/** Makes these settings the active ones and saves them. */
	public void apply() {
		instance = this;
		save();
	}

	/** A colour with an opacity given in percent. */
	public static int argb(int rgb, float percent) {
		int alpha = Math.clamp(Math.round(percent * 2.55F), 0, 255);
		return alpha << 24 | (rgb & 0xFFFFFF);
	}

	public void save() {
		try {
			Files.writeString(path(), GSON.toJson(this));
		} catch (IOException e) {
			FlatBoxPlus.LOGGER.warn("Could not save config", e);
		}
	}
}
