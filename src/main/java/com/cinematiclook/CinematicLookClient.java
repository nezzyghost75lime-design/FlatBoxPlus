package com.cinematiclook;

import com.cinematiclook.mixin.GameRendererAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CinematicLookClient implements ClientModInitializer {
	public static final String MOD_ID = "cinematiclook";
	public static final Logger LOGGER = LoggerFactory.getLogger("Cinematic Look");

	@Override
	public void onInitializeClient() {
		CinematicConfig.load();

		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
		KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.cinematiclook.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, category));
		KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.cinematiclook.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggle.wasPressed()) {
				CinematicConfig cfg = CinematicConfig.get();
				cfg.enabled = !cfg.enabled;
				CinematicConfig.save();
				if (client.player != null) {
					client.player.sendMessage(Text.literal("Cinematic Look: " + (cfg.enabled ? "ON" : "OFF")), true);
				}
			}
			while (menu.wasPressed()) {
				client.setScreen(ConfigScreenBuilder.build(client.currentScreen));
			}
			applyPostEffect(client);
			updateBlurLevel(client);
		});
		LOGGER.info("Cinematic Look loaded");
	}

	private static double smoothed = 0.0;

	/** Works out how fast you are moving and turns it into a blur level from 0 to 6. */
	private static void updateBlurLevel(MinecraftClient client) {
		double target = 0.0;
		if (client.player != null && client.currentScreen == null) {
			Vec3d v = client.player.getVelocity();
			double horizontal = Math.hypot(v.x, v.z);
			// Walking is about 0.1 blocks per tick, sprinting about 0.13, so blur ramps up quickly.
			target = Math.min(1.0, horizontal / 0.11);
			if (!client.player.isOnGround() || client.player.isGliding()) {
				target = Math.max(target, Math.min(1.0, Math.abs(v.y) / 0.5));
			}
		}
		smoothed += (target - smoothed) * 0.2;
		CinematicPost.blurLevel = (int) Math.round(smoothed * CinematicPost.BLUR_LEVELS);
	}

	/** Switches vanilla's post effect slot to ours (or back off) without touching anything vanilla uses. */
	private static void applyPostEffect(MinecraftClient client) {
		if (client.world == null) {
			return;
		}
		GameRendererAccessor gr = (GameRendererAccessor) client.gameRenderer;
		Identifier current = gr.cinematiclook$getPostProcessorId();
		boolean ours = CinematicPost.ID.equals(current);
		boolean wanted = CinematicConfig.get().enabled;
		if (wanted && current == null) {
			gr.cinematiclook$setPostProcessor(CinematicPost.ID);
		} else if (!wanted && ours) {
			client.gameRenderer.clearPostProcessor();
		}
	}
}
