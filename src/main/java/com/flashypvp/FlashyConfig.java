package com.flashypvp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Simple JSON config saved in the config folder as flashypvp.json. */
public class FlashyConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public static final String[] COLOR_NAMES = {"Cyan", "Magenta", "Gold", "White", "Red", "Green", "Blue"};
	public static final int[] COLORS = {0x33E6FF, 0xFF33E6, 0xFFC933, 0xFFFFFF, 0xFF3344, 0x44FF66, 0x4466FF};

	public static final String[] QUALITY_NAMES = {"Low", "Medium", "High"};
	/** Max particles this mod may spawn per tick. */
	public static final int[] BUDGET = {24, 48, 96};
	/** Particles in the attack indicator ring. */
	public static final int[] RING = {6, 10, 16};
	/** Rim light particles per player per update. */
	public static final int[] RIM_COUNT = {1, 2, 3};
	/** Only players closer than this (in blocks) get effects. */
	public static final int[] MAX_DIST = {16, 24, 32};

	public boolean enabled = true;
	public boolean eating = true;
	public boolean sprintTrail = true;
	public boolean hitIndicators = true;
	public boolean showOnMyHits = true;
	public boolean landing = true;
	public boolean rimLight = true;
	public boolean actionBarLabel = true;
	public int quality = 1;
	public int rimColor = 0;
	public int sprintColor = 2;

	private static FlashyConfig instance;

	public static FlashyConfig get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("flashypvp.json");
	}

	private static FlashyConfig load() {
		Path path = file();
		if (Files.exists(path)) {
			try {
				FlashyConfig cfg = GSON.fromJson(Files.readString(path), FlashyConfig.class);
				if (cfg != null) {
					cfg.clamp();
					return cfg;
				}
			} catch (Exception ignored) {
				// broken file: fall back to defaults
			}
		}
		FlashyConfig cfg = new FlashyConfig();
		cfg.save();
		return cfg;
	}

	private void clamp() {
		quality = Math.max(0, Math.min(QUALITY_NAMES.length - 1, quality));
		rimColor = Math.max(0, Math.min(COLORS.length - 1, rimColor));
		sprintColor = Math.max(0, Math.min(COLORS.length - 1, sprintColor));
	}

	public void save() {
		try {
			Files.writeString(file(), GSON.toJson(this));
		} catch (IOException ignored) {
			// not fatal
		}
	}
}
