package com.ghostpvp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class GhostConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("server_ghost.json");
	private static GhostConfig instance = new GhostConfig();

	public boolean enabled = true;
	public int ghostOpacity = 35;   // how visible the faint "old picture" ghost is (percent)
	public boolean smear = true;    // soft blur trail between the ghost and the real player
	public int smearStrength = 60;  // how visible the trail is (percent)
	public boolean includeMobs = false; // also do this for mobs (mostly for testing)

	public static GhostConfig get() {
		return instance;
	}

	public static void load() {
		try {
			if (Files.exists(PATH)) {
				GhostConfig loaded = GSON.fromJson(Files.readString(PATH), GhostConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			}
		} catch (IOException | RuntimeException e) {
			GhostClient.LOGGER.warn("Could not read the Server Ghost settings, using defaults", e);
		}
		save();
	}

	public static void save() {
		try {
			Files.createDirectories(PATH.getParent());
			Files.writeString(PATH, GSON.toJson(instance));
		} catch (IOException e) {
			GhostClient.LOGGER.warn("Could not save the Server Ghost settings", e);
		}
	}
}
