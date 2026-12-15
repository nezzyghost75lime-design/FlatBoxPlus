package com.flashypvp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class FlashyPvpClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		FlashyConfig.get();
		ClientTickEvents.END_CLIENT_TICK.register(FlashyFx::tick);
	}
}
