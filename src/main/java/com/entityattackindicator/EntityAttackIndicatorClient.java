package com.entityattackindicator;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EntityAttackIndicatorClient implements ClientModInitializer {
	public static final String MOD_ID = "entityattackindicator";
	public static final Logger LOGGER = LoggerFactory.getLogger("Entity Attack Indicator");

	@Override
	public void onInitializeClient() {
		EaiConfig.load();
		HudElementRegistry.attachElementBefore(
			VanillaHudElements.CHAT,
			Identifier.of(MOD_ID, "indicators"),
			new IndicatorHud()
		);
		LOGGER.info("Entity Attack Indicator loaded");
	}
}
