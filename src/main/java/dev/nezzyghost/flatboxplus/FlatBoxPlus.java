package dev.nezzyghost.flatboxplus;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FlatBoxPlus implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("flatboxplus");

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("flatboxplus", "main"));
		KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.flatboxplus.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.flatboxplus.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (menu.consumeClick()) {
				client.setScreen(new ConfigScreen(client.screen));
			}
			while (toggle.consumeClick()) {
				Config config = Config.get();
				config.enabled = !config.enabled;
				config.save();
				if (client.player != null) {
					client.player.displayClientMessage(Component.literal("FlatBox+ " + (config.enabled ? "ON" : "OFF")), true);
				}
			}
			Targeting.update(client);
		});

		WorldRenderEvents.END_EXTRACTION.register(context -> {
			// Hand the lines to the level renderer so they are drawn in this frame.
			try (var ignored = context.worldRenderer().collectPerFrameGizmos()) {
				BoxRenderer.draw(Minecraft.getInstance());
			}
		});
	}
}
