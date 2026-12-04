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
					loaded.range = Math.clamp(loaded.range, 4, 128);
					return loaded;
				}
			}
		} catch (IOException | RuntimeException e) {
			FlatBoxPlus.LOGGER.warn("Could not read config, using defaults", e);
		}
		return new Config();
	}

	public void save() {
		try {
			Files.writeString(path(), GSON.toJson(this));
		} catch (IOException e) {
			FlatBoxPlus.LOGGER.warn("Could not save config", e);
		}
	}
}
