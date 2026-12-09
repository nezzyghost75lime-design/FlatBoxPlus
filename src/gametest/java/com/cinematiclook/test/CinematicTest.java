package com.cinematiclook.test;

import com.cinematiclook.CinematicConfig;
import com.cinematiclook.CinematicPost;
import com.cinematiclook.ColorTheme;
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

	private static void built(ClientGameTestContext context, String name) {
		context.runOnClient(client -> {
			System.out.println("CIN " + name + ": builds=" + CinematicPost.buildCount + " frames=" + CinematicPost.frames + " error=" + CinematicPost.lastError);
			check(CinematicPost.lastError == null, name + " built without error: " + CinematicPost.lastError);
		});
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			world.getServer().runCommand("time set 6000");
			world.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ 0 0");
			// A zombie close by, one far away, a wall of planks and a fire.
			world.getServer().runCommand("execute at @p run summon minecraft:zombie ~ ~ ~4 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Fire:32000s,equipment:{mainhand:{id:\"minecraft:netherite_sword\",count:1}}}");
			world.getServer().runCommand("execute at @p run summon minecraft:zombie ~3 ~ ~20 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
			world.getServer().runCommand("execute at @p run fill ~-6 ~ ~12 ~-3 ~3 ~12 minecraft:oak_planks");
			world.getServer().runCommand("execute at @p run fill ~5 ~ ~8 ~8 ~ ~8 minecraft:lava");
			world.getServer().runCommand("execute at @p run setblock ~2 ~ ~3 minecraft:fire");
			world.getServer().runCommand("give @p minecraft:netherite_sword");
			world.getServer().runCommand("execute as @e[type=zombie] at @s anchored eyes run tp @s ~ ~ ~ facing entity @p eyes");
			context.runOnClient(client -> {
				CinematicConfig c = CinematicConfig.get();
				c.enabled = false;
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
			built(context, "default");
			context.runOnClient(client -> check(CinematicPost.frames > 5, "effect rendered, frames=" + CinematicPost.frames));

			// Motion blur: force the fastest level.
			context.runOnClient(client -> CinematicPost.forcedBlurLevel = CinematicPost.BLUR_LEVELS);
			context.waitTicks(20);
			context.takeScreenshot("3-blur-moving");
			built(context, "blur");
			context.runOnClient(client -> CinematicPost.forcedBlurLevel = -1);

			// Colour themes.
			for (ColorTheme theme : new ColorTheme[]{ColorTheme.WARM_COOL, ColorTheme.ORANGE_TEAL, ColorTheme.MAGENTA_CYAN, ColorTheme.PURPLE_GOLD}) {
				context.runOnClient(client -> {
					CinematicConfig c = CinematicConfig.get();
					c.theme = theme;
					c.themeStrength = 70;
					CinematicConfig.save();
				});
				context.waitTicks(15);
				context.takeScreenshot("4-theme-" + theme.name().toLowerCase());
				built(context, "theme " + theme);
			}
			context.runOnClient(client -> {
				CinematicConfig.get().rim = false;
				CinematicConfig.save();
			});
			context.waitTicks(10);
			context.takeScreenshot("4b-rim-off");
			context.runOnClient(client -> {
				CinematicConfig.get().rim = true;
				CinematicConfig.save();
			});
			context.waitTicks(10);
			context.takeScreenshot("4c-rim-on");
			built(context, "rim");
			context.runOnClient(client -> {
				CinematicConfig c = CinematicConfig.get();
				c.theme = ColorTheme.OFF;
				c.spiderVerse = true;
				c.spiderStrength = 60;
				CinematicConfig.save();
			});
			context.waitTicks(15);
			context.takeScreenshot("5-spiderverse");
			built(context, "spiderverse");

			context.runOnClient(client -> {
				CinematicConfig c = CinematicConfig.get();
				c.theme = ColorTheme.PURPLE_GOLD;
				c.themeStrength = 70;
				c.spiderVerse = true;
				CinematicConfig.save();
			});
			context.waitTicks(15);
			context.takeScreenshot("5b-purple-gold-spiderverse");
			context.runOnClient(client -> {
				CinematicConfig c = CinematicConfig.get();
				c.spiderVerse = false;
				c.fireGlow = 0;
				CinematicConfig.save();
			});
			context.waitTicks(15);
			context.takeScreenshot("6-fire-glow-off");
			context.runOnClient(client -> {
				CinematicConfig.get().fireGlow = 100;
				CinematicConfig.save();
			});
			context.waitTicks(15);
			context.takeScreenshot("7-fire-glow-on");
			built(context, "fire");

			context.runOnClient(client -> client.setScreen(com.cinematiclook.ConfigScreenBuilder.build(null)));
			context.waitTicks(10);
			context.takeScreenshot("8-config");
			context.runOnClient(client -> client.setScreen(null));
			System.out.println("CIN checks passed");
		}
	}
}
