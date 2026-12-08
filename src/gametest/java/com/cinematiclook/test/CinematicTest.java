package com.cinematiclook.test;

import com.cinematiclook.CinematicConfig;
import com.cinematiclook.CinematicPost;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

@SuppressWarnings("UnstableApiUsage")
public class CinematicTest implements FabricClientGameTest {
	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("Failed: " + what);
		}
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			world.getServer().runCommand("time set 6000");
			world.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ 0 0");
			world.getServer().runCommand("execute at @p run summon minecraft:zombie ~ ~ ~4 {NoAI:1b,Silent:1b,PersistenceRequired:1b,CustomName:'\"Target\"',equipment:{mainhand:{id:\"minecraft:netherite_sword\",count:1,components:{\"minecraft:enchantment_glint_override\":true}},head:{id:\"minecraft:diamond_helmet\",count:1},chest:{id:\"minecraft:diamond_chestplate\",count:1},legs:{id:\"minecraft:diamond_leggings\",count:1},feet:{id:\"minecraft:diamond_boots\",count:1}}}");
			world.getServer().runCommand("give @p minecraft:netherite_sword[minecraft:enchantments={\"minecraft:sharpness\":5}]");
			world.getServer().runCommand("execute as @e[type=zombie] at @s anchored eyes run tp @s ~ ~ ~ facing entity @p eyes");
			context.runOnClient(client -> {
				CinematicConfig c = CinematicConfig.get();
				c.enabled = false;
				c.outlineMobs = true;
				CinematicConfig.save();
			});
			context.waitTicks(40);
			context.takeScreenshot("1-off");

			context.runOnClient(client -> {
				CinematicConfig.get().enabled = true;
				CinematicConfig.save();
			});
			context.waitTicks(30);
			context.takeScreenshot("2-default");
			context.runOnClient(client -> {
				System.out.println("CIN default: builds=" + CinematicPost.buildCount + " frames=" + CinematicPost.frames + " error=" + CinematicPost.lastError);
				check(CinematicPost.lastError == null, "effect built without error: " + CinematicPost.lastError);
				check(CinematicPost.buildCount >= 1, "effect was built");
				check(CinematicPost.frames > 5, "effect rendered, frames=" + CinematicPost.frames);
			});

			context.runOnClient(client -> {
				CinematicConfig c = CinematicConfig.get();
				c.aberration = 100;
				c.bloom = 100;
				c.vignette = 80;
				c.grain = 60;
				c.warmth = -30;
				CinematicConfig.save();
			});
			context.waitTicks(20);
			context.takeScreenshot("3-heavy");
			context.runOnClient(client -> {
				System.out.println("CIN heavy: builds=" + CinematicPost.buildCount + " error=" + CinematicPost.lastError);
				check(CinematicPost.lastError == null, "heavy settings built");
				check(CinematicPost.buildCount >= 2, "effect rebuilt after the change");
			});

			// Glowing edge off, still fine.
			context.runOnClient(client -> {
				CinematicConfig c = CinematicConfig.get();
				c.aberration = 35; c.bloom = 30; c.vignette = 40; c.grain = 25; c.warmth = 0;
				c.outline = false;
				CinematicConfig.save();
			});
			context.waitTicks(20);
			context.takeScreenshot("4-no-edge");

			// Settings screen.
			context.runOnClient(client -> client.setScreen(com.cinematiclook.ConfigScreenBuilder.build(null)));
			context.waitTicks(10);
			context.takeScreenshot("5-config");
			context.runOnClient(client -> client.setScreen(null));
			System.out.println("CIN checks passed");
		}
	}
}
