package com.ghostpvp.test;

import com.ghostpvp.GhostConfig;
import com.ghostpvp.GhostState;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

@SuppressWarnings("UnstableApiUsage")
public class GhostTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			world.getServer().runCommand("time set 6000");
			world.getServer().runCommand("difficulty easy");
			world.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ 0 0");
			context.runOnClient(client -> {
				GhostConfig c = GhostConfig.get();
				c.enabled = true;
				c.includeMobs = true;
				c.ghostOpacity = 60;
				GhostConfig.save();
			});
			world.getServer().runCommand("execute at @p run summon minecraft:husk ~-5 ~ ~7 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"mover\"]}");
			world.getServer().runCommand("execute at @p run summon minecraft:husk ~5 ~ ~9 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
			for (int i = 1; i <= 40; i++) {
				world.getServer().runCommand("execute as @e[tag=mover] at @s run tp @s ~0.3 ~ ~");
				context.waitTick();
				if (i % 10 == 0) {
					context.takeScreenshot("ghost-" + (i / 10));
				}
			}
			context.runOnClient(client -> {
				System.out.println("GHOST drawn=" + GhostState.ghostsDrawn);
				if (GhostState.ghostsDrawn < 1) {
					throw new AssertionError("No ghost was ever drawn");
				}
			});
			context.runOnClient(client -> {
				GhostConfig.get().enabled = false;
				GhostConfig.save();
			});
			context.waitTicks(10);
			context.takeScreenshot("ghost-off");
			context.runOnClient(client -> client.setScreen(com.ghostpvp.ConfigScreenBuilder.build(null)));
			context.waitTicks(10);
			context.takeScreenshot("config");
			context.runOnClient(client -> client.setScreen(null));
			System.out.println("GHOST checks passed");
		}
	}
}
