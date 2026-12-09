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

	// --- Glow ---
	public int bloom = 30;            // glow around bright things (percent)
	public int bloomThreshold = 80;   // how bright something must be to glow
	public int bloomRadius = 8;       // glow size
	public int fireGlow = 60;         // extra glow on fire and lava (percent)

	// --- Colour ---
	public ColorTheme theme = ColorTheme.OFF;
	public int themeStrength = 50;
	public int themeShadow = 0x2A4A9A;     // used by the "Custom colours" theme
	public int themeHighlight = 0xFFB060;
	public int saturation = 100;      // 100 = normal
	public int contrast = 100;        // 100 = normal

	// --- Spider-Verse split ---
	public boolean spiderVerse = false;
	public int spiderStrength = 50;

	// --- Background blur while moving ---
	public boolean motionBlur = true;
	public int blurStrength = 50;     // percent
	public int blurStartDistance = 8; // blocks: closer than this stays sharp

	// --- Glowing edge around players (old effect, off by default) ---
	public boolean rim = true;
	public int rimStrength = 100;
	public int rimRange = 24;
	public int rimThickness = 2;

	public boolean outline = false;
	public int outlineColor = 0xFFFFFF;
	public int outlineRange = 64;
	public boolean outlineMobs = false;

	public ColorTheme.Pair colours() {
		if (theme == ColorTheme.CUSTOM) {
			return new ColorTheme.Pair(themeShadow, themeHighlight);
		}
		return new ColorTheme.Pair(theme.shadow, theme.highlight);
	}

	public static CinematicConfig get() {
		return instance;
	}

	public static void load() {
		try {
			if (Files.exists(PATH)) {
				CinematicConfig loaded = GSON.fromJson(Files.readString(PATH), CinematicConfig.class);
				if (loaded != null) {
					instance = loaded;
					if (instance.theme == null) {
						instance.theme = ColorTheme.OFF;
					}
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
}
