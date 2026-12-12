package com.ghostpvp;

import com.ghostpvp.mixin.GameRendererAccessor;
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

public class GhostClient implements ClientModInitializer {
	public static final String MOD_ID = "ghostpvp";
	public static final Logger LOGGER = LoggerFactory.getLogger("Server Ghost");

	@Override
	public void onInitializeClient() {
		GhostConfig.load();

		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
		KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.ghostpvp.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, category));
		KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.ghostpvp.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggle.wasPressed()) {
				GhostConfig cfg = GhostConfig.get();
				cfg.enabled = !cfg.enabled;
				GhostConfig.save();
				if (client.player != null) {
					client.player.sendMessage(Text.literal("Server Ghost: " + (cfg.enabled ? "ON" : "OFF")), true);
				}
			}
			while (menu.wasPressed()) {
				client.setScreen(ConfigScreenBuilder.build(client.currentScreen));
			}
			applyPostEffect(client);
		});
		LOGGER.info("Server Ghost loaded");
	}

	/** Switches vanilla's post effect slot to ours (or back off) without touching anything vanilla uses. */
	private static void applyPostEffect(MinecraftClient client) {
		if (client.world == null) {
			return;
		}
		GameRendererAccessor gr = (GameRendererAccessor) client.gameRenderer;
		Identifier current = gr.ghostpvp$getPostProcessorId();
		boolean ours = RimPost.ID.equals(current);
		boolean wanted = GhostConfig.get().enabled;
		if (wanted && current == null) {
			gr.ghostpvp$setPostProcessor(RimPost.ID);
		} else if (!wanted && ours) {
			client.gameRenderer.clearPostProcessor();
		}
	}
}
