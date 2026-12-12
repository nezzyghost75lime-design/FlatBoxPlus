package com.ghostpvp.test;

import com.ghostpvp.GhostConfig;
import com.ghostpvp.RimPost;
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
			world.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ 0 0");
			world.getServer().runCommand("execute at @p run summon minecraft:zombie ~ ~ ~4 {NoAI:1b,Silent:1b,PersistenceRequired:1b,equipment:{mainhand:{id:\"minecraft:netherite_sword\",count:1}}}");
			world.getServer().runCommand("execute at @p run fill ~5 ~ ~8 ~8 ~2 ~8 minecraft:oak_planks");
			world.getServer().runCommand("give @p minecraft:netherite_sword");
			context.runOnClient(client -> {
				GhostConfig.get().enabled = false;
				GhostConfig.save();
			});
			context.waitTicks(40);
			context.takeScreenshot("1-off");
			context.runOnClient(client -> {
				GhostConfig.get().enabled = true;
				GhostConfig.save();
			});
			context.waitTicks(30);
			context.takeScreenshot("2-rim-on");
			context.runOnClient(client -> {
				System.out.println("RIM builds=" + RimPost.buildCount + " frames=" + RimPost.frames + " error=" + RimPost.lastError);
				if (RimPost.lastError != null || RimPost.frames < 5) {
					throw new AssertionError("Rim light did not render: " + RimPost.lastError);
				}
			});
			context.runOnClient(client -> client.setScreen(com.ghostpvp.ConfigScreenBuilder.build(null)));
			context.waitTicks(10);
			context.takeScreenshot("3-config");
			context.runOnClient(client -> client.setScreen(null));
			System.out.println("RIM checks passed");
		}
	}
}
