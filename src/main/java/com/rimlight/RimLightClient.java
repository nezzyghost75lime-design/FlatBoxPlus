package com.rimlight;

import com.rimlight.mixin.GameRendererAccessor;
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

public class RimLightClient implements ClientModInitializer {
	public static final String MOD_ID = "rimlight";
	public static final Logger LOGGER = LoggerFactory.getLogger("Rim Light");

	@Override
	public void onInitializeClient() {
		RimConfig.load();

		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
		KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.rimlight.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, category));
		KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.rimlight.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggle.wasPressed()) {
				RimConfig cfg = RimConfig.get();
				cfg.enabled = !cfg.enabled;
				RimConfig.save();
				if (client.player != null) {
					client.player.sendMessage(Text.literal("Rim Light: " + (cfg.enabled ? "ON" : "OFF")), true);
				}
			}
			while (menu.wasPressed()) {
				client.setScreen(ConfigScreenBuilder.build(client.currentScreen));
			}
			applyPostEffect(client);
		});
		LOGGER.info("Rim Light loaded");
	}

	/** Switches vanilla's post effect slot to ours (or back off) without touching anything vanilla uses. */
	private static void applyPostEffect(MinecraftClient client) {
		if (client.world == null) {
			return;
		}
		GameRendererAccessor gr = (GameRendererAccessor) client.gameRenderer;
		Identifier current = gr.rimlight$getPostProcessorId();
		boolean ours = RimPost.ID.equals(current);
		boolean wanted = RimConfig.get().enabled;
		if (wanted && current == null) {
			gr.rimlight$setPostProcessor(RimPost.ID);
		} else if (!wanted && ours) {
			client.gameRenderer.clearPostProcessor();
		}
	}
}
