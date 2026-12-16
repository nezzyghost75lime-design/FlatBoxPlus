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

	/** Rim light speck size (dust scale). */
	public static final float[] RIM_SIZES = {0.3f, 0.45f, 0.55f, 0.75f, 1.0f, 1.3f};
	public static final String[] RIM_SIZE_NAMES = {"Tiny", "Small", "Normal", "Large", "Huge", "Giant"};
	/** Rim light opacity, in percent (works by how many specks are shown). */
	public static final int[] RIM_OPACITY = {20, 40, 60, 80, 100};
	/** Rim light range in blocks. */
	public static final int[] RIM_RANGE = {4, 8, 12, 16, 24, 32};

	/** Extra volume for attack sounds: Off, Low, Medium, High. */
	public static final String[] LOUD_NAMES = {"Off", "Low", "Medium", "High"};
	public static final float[] LOUD_VOLUME = {0.0f, 0.4f, 0.7f, 1.0f};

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
	public int rimSize = 2;
	public int rimOpacity = 4;
	public int rimRange = 3;
	public int attackVolume = 2;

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
		rimSize = Math.max(0, Math.min(RIM_SIZES.length - 1, rimSize));
		rimOpacity = Math.max(0, Math.min(RIM_OPACITY.length - 1, rimOpacity));
		rimRange = Math.max(0, Math.min(RIM_RANGE.length - 1, rimRange));
		attackVolume = Math.max(0, Math.min(LOUD_NAMES.length - 1, attackVolume));
	}

	public void save() {
		try {
			Files.writeString(file(), GSON.toJson(this));
		} catch (IOException ignored) {
			// not fatal
		}
	}
}
