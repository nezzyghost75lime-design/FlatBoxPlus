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
		});
		LOGGER.info("Cinematic Look loaded");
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
