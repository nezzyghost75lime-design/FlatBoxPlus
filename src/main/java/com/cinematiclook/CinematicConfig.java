package com.cinematiclook;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CinematicConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("cinematic_look.json");
	private static CinematicConfig instance = new CinematicConfig();

	/** Bumped every time the settings change, so the effect gets rebuilt. */
	public static volatile int version = 0;

	public boolean enabled = true;

	// --- Screen effects (all in percent, 0 = off) ---
	public int aberration = 35;       // colour fringes towards the screen edges
	public int vignette = 40;         // dark corners
	public int grain = 25;            // film grain
	public int bloom = 30;            // glow around bright things
	public int bloomThreshold = 80;   // how bright something must be to glow
	public int bloomRadius = 8;       // glow size
	public int saturation = 115;      // 100 = normal
	public int contrast = 105;        // 100 = normal
	public int glintGlow = 60;        // shine on enchantment glints (the purple shimmer)
	public int warmth = 0;            // -50 cool (blue) .. +50 warm (orange)

	// --- Glowing edge ---
	public boolean outline = true;
	public int outlineColor = 0xBFEFFF;
	public int outlineRange = 64;
	public boolean outlineMobs = false;

	public static CinematicConfig get() {
		return instance;
	}

	public static void load() {
		try {
			if (Files.exists(PATH)) {
				CinematicConfig loaded = GSON.fromJson(Files.readString(PATH), CinematicConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			}
		} catch (Exception e) {
			CinematicLookClient.LOGGER.warn("Could not read the config, using defaults", e);
		}
		save();
	}

	public static void save() {
		try {
			Files.createDirectories(PATH.getParent());
			Files.writeString(PATH, GSON.toJson(instance));
		} catch (IOException e) {
			CinematicLookClient.LOGGER.warn("Could not save the config", e);
		}
		version++;
	}

	public static void reset() {
		instance = new CinematicConfig();
		save();
	}
}
