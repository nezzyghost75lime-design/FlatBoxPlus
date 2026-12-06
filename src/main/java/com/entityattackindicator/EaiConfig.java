package com.entityattackindicator;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class EaiConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("entity_attack_indicator.json");
	private static EaiConfig instance = new EaiConfig();

	// --- General ---
	public boolean enabled = true;
	public boolean targetPlayers = true;
	public boolean targetMobs = false;
	public boolean onlyWhenVisible = true;
	public double maxDistance = 48.0;

	// --- Shape & position ---
	public IndicatorPreset preset = IndicatorPreset.CUSTOM;
	public IndicatorShape shape = IndicatorShape.CROSSHAIR;
	public IndicatorAnchor anchor = IndicatorAnchor.ABOVE_HEAD;
	public double worldOffsetY = 0.0;   // blocks, added on top of the anchor
	public int pixelOffsetX = 0;        // screen pixels
	public int pixelOffsetY = 0;
	public int size = 10;               // half-size in GUI pixels
	public int thickness = 2;           // line thickness in GUI pixels
	public int opacity = 100;           // percent
	public boolean scaleWithDistance = false;
	public double referenceDistance = 8.0;

	// --- Colours ---
	public boolean smoothFade = true;
	public int redColor = 0xFF3030;
	public int orangeColor = 0xFF9A1F;
	public int yellowColor = 0xFFE92E;
	public int greenColor = 0x32F050;

	// --- Aim detection (distances in blocks between their aim line and your hitbox) ---
	public double yellowDistance = 0.5;  // within this: yellow
	public double orangeDistance = 1.5;  // within this: orange (smooth fade: fully orange here)
	public double redDistance = 3.5;     // smooth fade only: fully red at/after this
	public double hitboxMargin = 0.0;    // grow your hitbox for the "green" check

	public static EaiConfig get() {
		return instance;
	}

	public static void load() {
		try {
			if (Files.exists(PATH)) {
				EaiConfig loaded = GSON.fromJson(Files.readString(PATH), EaiConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			}
		} catch (Exception e) {
			EntityAttackIndicatorClient.LOGGER.warn("Could not read config, using defaults", e);
			instance = new EaiConfig();
		}
		instance.sanitize();
		save();
	}

	public static void save() {
		instance.sanitize();
		try {
			Files.writeString(PATH, GSON.toJson(instance));
		} catch (IOException e) {
			EntityAttackIndicatorClient.LOGGER.warn("Could not save config", e);
		}
	}

	private void sanitize() {
		if (preset == null) preset = IndicatorPreset.CUSTOM;
		if (shape == null) shape = IndicatorShape.CROSSHAIR;
		if (anchor == null) anchor = IndicatorAnchor.ABOVE_HEAD;
		size = Math.max(2, Math.min(64, size));
		thickness = Math.max(1, Math.min(12, thickness));
		opacity = Math.max(0, Math.min(100, opacity));
		maxDistance = Math.max(4.0, maxDistance);
		referenceDistance = Math.max(1.0, referenceDistance);
		yellowDistance = Math.max(0.0, yellowDistance);
		orangeDistance = Math.max(yellowDistance, orangeDistance);
		redDistance = Math.max(orangeDistance, redDistance);
		hitboxMargin = Math.max(0.0, hitboxMargin);
	}
}
