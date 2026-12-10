package com.rimlight;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class RimConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("rim_light.json");
	private static RimConfig instance = new RimConfig();

	/** Bumped every time the settings change, so the effect gets rebuilt. */
	public static volatile int version = 0;

	public boolean enabled = true;
	public int strength = 100;   // how bright the shine is (percent)
	public int range = 24;       // how far away (blocks) things still shine
	public int thickness = 2;    // how thick the shine line is

	public static RimConfig get() {
		return instance;
	}

	public static void load() {
		try {
			if (Files.exists(PATH)) {
				RimConfig loaded = GSON.fromJson(Files.readString(PATH), RimConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			}
		} catch (IOException | RuntimeException e) {
			RimLightClient.LOGGER.warn("Could not read the Rim Light settings, using defaults", e);
		}
		save();
	}

	public static void save() {
		version++;
		try {
			Files.createDirectories(PATH.getParent());
			Files.writeString(PATH, GSON.toJson(instance));
		} catch (IOException e) {
			RimLightClient.LOGGER.warn("Could not save the Rim Light settings", e);
		}
	}
}
